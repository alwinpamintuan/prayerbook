package app.prayerbook.model

import android.content.res.AssetManager
import android.net.Uri
import app.prayerbook.R
import app.prayerbook.data.PersonalItem
import org.json.JSONArray
import prayerbook.core.*
import prayerbook.devotions.starterGuide
import prayerbook.pack.Album
import prayerbook.pack.Guide
import prayerbook.pack.ReadingLayout
import prayerbook.pack.guideParagraphs
import java.io.File

fun Language.pick(english: String, filipino: String) =
    if (this == Language.FIL) filipino.ifBlank { english } else english.ifBlank { filipino }

enum class Collection(val artwork: Int, val en: String, val fil: String) {
    ROSARY(R.drawable.mary, "Holy Rosary", "Santo Rosaryo"),
    MERCY(R.drawable.mercy, "Divine Mercy", "Banal na Awa"),
    FAMILIAR(R.drawable.book, "Familiar Prayers", "Mga Karaniwang Dasal");

    fun title(language: Language) = language.pick(en, fil)
}

data class Item(
    val id: String,
    val title: String,
    val language: Language,
    val subtitle: String,
    val artwork: Int,
    val cues: List<Cue> = emptyList(),
    val media: String? = null,
    val times: List<Long> = emptyList(),
    val revision: Int = 1,
    val youtube: String? = null,
    val video: Boolean = false,
    val cover: File? = null,
    val music: String? = null,
    val ends: List<Long?> = emptyList(),
    val guide: Guide? = null,
    val curated: Boolean = false,
    val alternateTitle: String = "",
) {
    val hasGuidePages get() = guide?.layout?.let { it != ReadingLayout.PLAIN } == true
    val guided get() = media != null && times.isNotEmpty()
    fun cueAt(ms: Long): Int = Timeline.index(times, ms).let { index ->
        if (ends.getOrNull(index)?.let { it <= ms } == true) -1 else index
    }
}

/** Text is always safe to open in silence. Media-only entries and links have no reading page. */
internal val Item.opensMediaDirectly: Boolean
    get() = part == null && (youtube != null || (media != null && cues.isEmpty()))

class Catalog(private val assets: AssetManager) {
    // Read only the small timing tables once. Media3 opens the selected audio lazily.
    fun load(language: Language): Map<Collection, List<Item>> {
        val other = if (language == Language.EN) Language.FIL else Language.EN
        val titles = Prayers.all(other).associate { it.id to it.title }
        val groups = mapOf(
            Collection.ROSARY to Mystery.entries.map { Prayers.rosary(it, language) },
            Collection.MERCY to Prayers.mercy(language),
            Collection.FAMILIAR to Prayers.familiar(language)
        )
        return groups.mapValues { (group, prayers) ->
            prayers.map { prayer ->
                val artwork = when (prayer.id) {
                    "rosary-luminous" -> R.drawable.luminous
                    "rosary-sorrowful" -> R.drawable.sorrowful
                    "rosary-glorious" -> R.drawable.glorious
                    else -> group.artwork
                }
                val base = Item(prayer.id, prayer.title, language, group.title(language), artwork, prayer.cues,
                    guide = starterGuide(group.name, prayer.id), alternateTitle = titles[prayer.id].orEmpty())
                if (language == Language.EN && prayer.id == "hail-mary") guide(base.copy(artwork = R.drawable.annunciation)) else base
            }
        }
    }

    private fun guide(item: Item): Item {
        val path = "voices/${item.language.name.lowercase()}/${item.id.removePrefix("rosary-")}"
        // A damaged or absent edition must still be readable.
        return runCatching {
            val json = JSONArray(assets.open("$path.json").bufferedReader().use { it.readText() })
            val times = List(json.length()) { json.getLong(it) }
            require(Timeline.valid(times, item.cues.size))
            assets.open("$path.m4a").use { require(it.read() >= 0) }
            item.copy(media = "asset:///$path.m4a", times = times)
        }.getOrElse { item }
    }
}

fun PersonalItem.item(language: Language) = Item(
    id, title, language, language.pick("My library", "Aking aklatan"), R.drawable.book,
    media = media?.let { Uri.fromFile(File(it)).toString() }, youtube = youtube, video = video
)

internal fun Album.items(language: Language, directory: File? = null): List<Item> = entries.map { entry ->
    fun resolve(path: String?) = path?.let { Uri.fromFile(File(requireNotNull(directory), it)).toString() }
    val fil = language == Language.FIL
    val recording = if (fil) entry.mediaFil else entry.mediaEn
    val localText = if (fil) entry.textFil else entry.textEn
    // Only fall back across languages when that edition has neither text nor audio.
    val media = recording ?: if (localText.isBlank()) entry.mediaEn ?: entry.mediaFil else null
    val marks = when {
        media == null -> emptyList()
        media == entry.mediaFil && (fil || entry.mediaEn == null) -> entry.cuesFil
        else -> entry.cuesEn
    }
    val text = language.pick(entry.textEn, entry.textFil)
    val guide = entry.guide ?: starterGuide(id, entry.id)
    val cues = if (marks.isEmpty()) {
        textCues(entry.id, text, language, guide?.layout ?: ReadingLayout.PLAIN)
    } else marks.mapIndexed { i, c ->
        Cue("$i", c.speaker, c.text, if (c.speaker.equals("response", true)) Voice.RESPONSE else Voice.LEAD,
            bead = c.bead ?: 0)
    }
    Item(
        "pack/$id/${entry.id}", language.pick(entry.titleEn, entry.titleFil), language,
        language.pick(titleEn, titleFil),
        if (id == "prayerbook.novenas" && entry.id.startsWith("mercy-")) R.drawable.mercy else artwork,
        cues, resolve(media), marks.map { it.startMs },
        version, entry.youtube, media?.substringAfterLast('.') in setOf("mp4", "m4v", "mkv", "webm"),
        cover?.let { File(requireNotNull(directory), it) }, if (media != null) resolve(entry.music) else null,
        marks.map { it.endMs }, guide, entry.guide != null,
        if (fil) entry.titleEn else entry.titleFil
    )
}

private fun textCues(id: String, text: String, language: Language, layout: ReadingLayout): List<Cue> {
    if (text.isBlank()) return emptyList()
    if (layout == ReadingLayout.PLAIN) return listOf(Cue(id, "", text, Voice.LEAD))
    val steps = guideParagraphs(text)
    return if (layout == ReadingLayout.STEPS) steps.mapIndexed { i, paragraph ->
        val title = language.pick("Step ${i + 1} of ${steps.size}", "Hakbang ${i + 1} sa ${steps.size}")
        Cue("$id-$i", title, paragraph, Voice.LEAD)
    } else steps.flatMapIndexed { i, pair ->
        listOf(
            Cue("$id-$i-lead", language.pick("Leader", "Namumuno"), pair.substringBefore('\n'), Voice.LEAD),
            Cue("$id-$i-all", language.pick("All", "Lahat"), pair.substringAfter('\n'), Voice.RESPONSE,
                beginsPrayer = false)
        )
    }
}

// Common family search terms that differ from the booklet title in both languages.
private val prayerAliases = mapOf(
    "all souls" to "Undas",
    "all souls day" to "Undas",
    "araw ng mga patay" to "Undas",
    "lamay" to "Sa Burol",
    "vigil" to "At a Wake",
    "ofw" to "Working Abroad",
    "board exam" to "Before an Exam",
    "opera" to "Before Surgery",
    "bagyo" to "Typhoon",
    "santo nino" to "Santo Niño"
)

/** Put a prayer by name ahead of every longer devotion that recites it. Keep shelf order within each rank. */
internal fun searchPrayers(items: List<Item>, query: String): List<Item> {
    val term = query.trim()
    if (term.isEmpty()) return items.distinctBy { it.favoriteKey }
    val alias = prayerAliases[term.lowercase()]
    return items.mapNotNull { item ->
        val priority = when {
            item.title.equals(term, ignoreCase = true) -> 0
            alias != null && (item.title.contains(alias, true) || item.alternateTitle.contains(alias, true)) -> 1
            item.title.startsWith(term, ignoreCase = true) -> 1
            item.title.contains(term, ignoreCase = true) -> 2
            item.alternateTitle.contains(term, ignoreCase = true) -> 3
            item.subtitle.contains(term, ignoreCase = true) -> 4
            item.guide?.occasions?.any {
                it.en.contains(term, ignoreCase = true) || it.fil.contains(term, ignoreCase = true)
            } == true -> 5
            item.cues.any { it.text.contains(term, ignoreCase = true) } -> 6
            else -> return@mapNotNull null
        }
        priority to item
    }.sortedBy { it.first }.map { it.second }.distinctBy { it.favoriteKey }
}
