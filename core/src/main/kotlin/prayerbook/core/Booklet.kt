package prayerbook.core

import prayerbook.pack.Entry
import prayerbook.pack.guideParagraphs

/** A booklet is a reading sequence over existing prayers. It has no separate album or audio IDs. */
enum class BookletId {
    UNDAS, ROSARY, LITANY, REST, WAKE, FORTIETH_DAY, ANNIVERSARY, MEMORIAL, PASIYAM,
    BACLARAN, QUIAPO, CEBU, SANTO_NINO, JOSEPH, JUDE, FIRST_FRIDAY, FIRST_SATURDAY,
    WAY, HOLY_HOUR, VISIT, SPIRITUAL_COMMUNION, ANIMA_CHRISTI, BEFORE_MASS, THANKSGIVING;

    val isNovena get() = this == SANTO_NINO || this == JOSEPH || this == JUDE
    val isShrine get() = when (this) {
        BACLARAN, QUIAPO, CEBU, FIRST_FRIDAY, FIRST_SATURDAY -> true
        else -> isNovena
    }
    val isCross get() = when (this) {
        WAY, HOLY_HOUR, VISIT, SPIRITUAL_COMMUNION, ANIMA_CHRISTI, BEFORE_MASS, THANKSGIVING -> true
        else -> false
    }
}

enum class UndasMode { SHORT, FAMILY, FULL }

data class BookletSpec(
    val id: BookletId,
    val mode: UndasMode = UndasMode.FULL,
    val mystery: Mystery = Mystery.GLORIOUS,
    val includeLitany: Boolean = true,
    val day: Int = 1,
) {
    init {
        if (id == BookletId.PASIYAM || id.isNovena) require(day in 1..9) { "Choose a day from 1 to 9." }
    }
}

enum class BookletKind { PRAYER, PAUSE, RESPONSE, ROSARY, LITANY, STATION }

enum class BookletArt { CROSS, CANDLE, LILY, DOVE, HOST, WAY }

/** The section ID and page position identify the same moment in both languages. */
data class BookletSection(
    val id: String,
    val title: String,
    val kind: BookletKind,
    val pages: List<List<Cue>>,
    val subtitle: String = "",
    val reader: Boolean = false,
    val art: BookletArt? = null,
    val minutes: Int = 0,
    val station: Int = 0,
) {
    init {
        require(pages.isNotEmpty() && pages.none { it.isEmpty() })
        require(minutes == 0 || (kind == BookletKind.PAUSE && minutes > 0))
        require(if (kind == BookletKind.STATION) station in 1..14 else station == 0)
    }
}

/** Name the role of the two bookends in navigation. Keep the prayer's own title in the reader. */
fun BookletSection.outlineTitle(language: Language): String = when (id) {
    "sign", "opening" -> Words("Opening prayer", "Panimulang panalangin")[language]
    "closing" -> Words("Closing prayer", "Pangwakas na panalangin")[language]
    else -> title
}

/** Only paired sections carry response counts. A Studio edition may replace one with plain prose. */
fun BookletSection.responseCountLabel(language: Language): String? {
    val count = pages.size
    return when (kind) {
        BookletKind.LITANY -> Words(if (count == 1) "1 invocation" else "$count invocations", "$count pagsamo")[language]
        BookletKind.RESPONSE -> if (count > 1) Words("$count responses", "$count tugon")[language] else null
        else -> null
    }
}

/** Keep a prayer's spoken parts together, including repeated prayers with identical clip IDs. */
fun List<Cue>.prayerGroups(): List<List<Cue>> {
    val groups = mutableListOf<MutableList<Cue>>()
    for (cue in this) {
        if (cue.beginsPrayer || groups.isEmpty()) groups.add(mutableListOf())
        groups.last().add(cue)
    }
    return groups
}

internal fun Prayer.section(kind: BookletKind) = BookletSection(id, title, kind, listOf(cues))

internal fun bookletSign(language: Language, id: String = "sign"): BookletSection =
    sign.prayer(language).section(BookletKind.PRAYER).copy(id = id, art = BookletArt.CROSS)

internal fun bookletRosary(mystery: Mystery, language: Language, embedded: Boolean): BookletSection {
    val prayer = Prayers.rosary(mystery, language)
    val groups = prayer.cues.prayerGroups()
    // Only Undas supplies its own opening and closing signs.
    val pages = if (embedded) groups.drop(1).dropLast(1) else groups
    return BookletSection("rosary", prayer.title, BookletKind.ROSARY, pages)
}

internal fun Entry.bookletParts(language: Language, source: List<Cue> = emptyList()): List<String> =
    source.flatMap { guideParagraphs(it.text) }.ifEmpty { guideParagraphs(Words(textEn, textFil)[language]) }

internal fun bookletPrayer(
    id: String, title: String, parts: List<String>, subtitle: String = "", art: BookletArt? = null,
): BookletSection {
    val page = parts.mapIndexed { i, text -> Cue("$id-$i", title, text, Voice.LEAD, beginsPrayer = i == 0) }
    return BookletSection(id, title, BookletKind.PRAYER, listOf(page), subtitle, art = art)
}

/** Structured Studio responses already carry voice boundaries. A traditional litany may
 * arrive as one plain-text cue with a two-line paragraph for every invocation. */
internal fun Entry.bookletResponses(
    id: String, title: String, language: Language, source: List<Cue>, kind: BookletKind = BookletKind.RESPONSE,
): BookletSection {
    val pages = source.prayerGroups()
    val paired = pages.isNotEmpty() && pages.all { page ->
        page.size == 2 && page.first().voice == Voice.LEAD && page.last().voice == Voice.RESPONSE
    }
    if (paired) return BookletSection(id, title, kind, pages)
    val parts = bookletParts(language, source)
    if ((source.isNotEmpty() && kind != BookletKind.LITANY) || parts.any { it.count { c -> c == '\n' } != 1 }) {
        return bookletPrayer(id, title, parts)
    }
    val pairs = parts.mapIndexed { i, part ->
        listOf(
            Cue("$id-$i-lead", title, part.substringBefore('\n'), Voice.LEAD),
            Cue("$id-$i-all", title, part.substringAfter('\n'), Voice.RESPONSE, beginsPrayer = false),
        )
    }
    return BookletSection(id, title, kind, pairs)
}
