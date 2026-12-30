package prayerbook.pack

import kotlinx.serialization.Serializable
import java.io.File
import java.net.URI

/** Album IDs are publisher.album, independent of a translated display title. */
@Serializable
data class Album(
    val id: String,
    val version: Int,
    val titleEn: String,
    val titleFil: String,
    val cover: String? = null,
    val entries: List<Entry>,
    val credits: Map<String, Credit> = emptyMap(),
    // Keep all legacy packs byte-compatible by omitting the field for automatic seals.
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val seal: String? = null
) {
    // A manual preview also binds the digest of its media index to this particular read.
    @kotlinx.serialization.Transient
    internal var previewDigest: String? = null
}

@Serializable
data class Entry(
    val id: String,
    val titleEn: String,
    val titleFil: String,
    val textEn: String = "",
    val textFil: String = "",
    val mediaEn: String? = null,
    val mediaFil: String? = null,
    val youtube: String? = null,
    val cuesEn: List<Cue> = emptyList(),
    val cuesFil: List<Cue> = emptyList(),
    val music: String? = null,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val guide: Guide? = null
)

@Serializable
data class Cue(
    val startMs: Long,
    val text: String,
    val endMs: Long? = null,
    val speaker: String = "",
    val bead: Int? = null
)

@Serializable
data class Credit(
    val source: String = "",
    val attribution: String = "",
    val usage: String = "family"
)

data class InstalledAlbum(val album: Album, val directory: File)

internal val albumPattern = Regex("""[a-z0-9][a-z0-9-]{0,47}\.[a-z0-9][a-z0-9-]{0,47}""")
internal val idPattern = Regex("[a-z0-9][a-z0-9-]{0,63}")
private val filePattern = Regex("""(?:assets/)?[a-z0-9][a-z0-9_-]{0,87}\.[a-z0-9]{2,5}""")
private val windowsReserved = Regex("con|prn|aux|nul|com[1-9]|lpt[1-9]")
private val audio = setOf("mp3", "m4a", "wav", "ogg", "opus", "aac", "flac")
private val video = setOf("mp4", "webm", "mkv", "m4v")
private val images = setOf("png", "jpg", "jpeg", "webp")

internal fun validAlbumId(id: String) = albumPattern.matches(id) &&
    !windowsReserved.matches(id.substringBefore('.'))

private fun String.isReadable(maxChars: Int) =
    length <= maxChars && none { it.isISOControl() && it !in "\n\r\t" }

internal fun checkTitles(en: String, fil: String) {
    require(en.isNotBlank() || fil.isNotBlank()) { "Give the album and each item a title." }
    require(listOf(en, fil).all { it.isReadable(180) && '\n' !in it && '\r' !in it }) {
        "Use one line of up to 180 characters for titles."
    }
}

private fun checkPath(path: String?, extensions: Set<String>) {
    if (path == null) return
    require(filePattern.matches(path) && path.substringAfterLast('.') in extensions &&
        !windowsReserved.matches(path.substringAfterLast('/').substringBefore('.'))) {
        "Invalid file name or unsupported file type."
    }
}

private val videoId = Regex("[A-Za-z0-9_-]{11}")
fun youtubeVideoId(link: String): String? {
    if (link.length > 2048) return null
    val uri = runCatching { URI(link) }.getOrNull() ?: return null
    if (uri.scheme != "https" || uri.rawUserInfo != null || uri.port != -1) return null
    val path = uri.rawPath ?: return null
    val id = when (uri.host?.lowercase()) {
        "youtu.be" -> path.removePrefix("/")
        "www.youtube.com", "youtube.com", "m.youtube.com", "music.youtube.com" -> when {
            path == "/watch" -> uri.rawQuery?.split('&')?.singleOrNull { it.startsWith("v=") }
                ?.removePrefix("v=")
            path.startsWith("/shorts/") -> path.removePrefix("/shorts/")
            path.startsWith("/live/") -> path.removePrefix("/live/")
            else -> null
        }
        else -> null
    }
    return id?.takeIf(videoId::matches)
}

private fun checkCues(cues: List<Cue>, media: String?, language: String) {
    if (cues.isEmpty()) return
    require(media != null) { "Attach a $language recording before adding its cues." }
    checkCueSequence(cues, language) { row ->
        "Check $language cue $row. Use increasing times, non-overlapping ranges and a phrase."
    }
}

/** Shared by publication and the timing editor. Row numbers start at one. */
fun checkCueSequence(cues: List<Cue>, language: String, rowError: (Int) -> String) {
    require(cues.size <= 6_000) { "Too many $language cues." }
    var next = 0L
    for ((index, cue) in cues.withIndex()) {
        require(cue.startMs in next..86_399_999L &&
            (cue.endMs == null || cue.endMs in (cue.startMs + 1)..86_400_000L) &&
            (cue.bead == null || cue.bead in 0..999) &&
            cue.text.isNotBlank() && cue.text.isReadable(4096) &&
            cue.speaker.isReadable(64)) { rowError(index + 1) }
        next = cue.endMs ?: (cue.startMs + 1)
    }
}

internal fun Album.fileNames(): Set<String> = buildSet {
    cover?.let(::add)
    entries.forEach { entry ->
        entry.mediaEn?.let(::add)
        entry.mediaFil?.let(::add)
        entry.music?.let(::add)
    }
}

/** A credit is attached to an individual file or to a language edition of an entry. */
fun Album.creditKeys(): Set<String> = buildSet {
    addAll(fileNames())
    for (entry in entries) {
        if (entry.textEn.isNotBlank() || entry.cuesEn.isNotEmpty()) add(entry.id + ":en")
        if (entry.textFil.isNotBlank() || entry.cuesFil.isNotEmpty()) add(entry.id + ":fil")
        if (entry.youtube != null) add(entry.id + ":link")
    }
}

fun Album.checkContent() {
    require(validAlbumId(id)) { "Use a publisher and album ID such as family.evening." }
    require(version > 0) { "The revision must be a positive whole number." }
    checkTitles(titleEn, titleFil)
    checkPath(cover, images)
    require(seal == null || Seal.entries.any { it.key == seal }) { "Choose a recognized collection symbol." }
    require(entries.size in 1..200) { "An album needs between 1 and 200 items." }
    val ids = mutableSetOf<String>()
    for (entry in entries) with(entry) {
        require(idPattern.matches(id) && ids.add(id)) { "Each item needs a unique lowercase ID." }
        checkTitles(titleEn, titleFil)
        require(textEn.isReadable(200_000) && textFil.isReadable(200_000)) { "Invalid prayer text." }
        require(textEn.isNotBlank() || textFil.isNotBlank() || mediaEn != null ||
            mediaFil != null || youtube != null) { "Add text, a recording or a YouTube link to each item." }
        require(youtube == null || youtubeVideoId(youtube) != null) { "Use a full HTTPS YouTube video link." }
        require(youtube == null || (mediaEn == null && mediaFil == null && textEn.isBlank() && textFil.isBlank())) {
            "Give a YouTube bookmark its own item, separate from text and local recordings."
        }
        checkPath(mediaEn, audio + video)
        checkPath(mediaFil, audio + video)
        checkPath(music, audio)
        require(music == null || mediaEn != null || mediaFil != null) {
            "Background music needs a recording."
        }
        checkCues(cuesEn, mediaEn, "English")
        checkCues(cuesFil, mediaFil, "Filipino")
        checkGuide()
    }
    checkSeries()
    val keys = creditKeys()
    require(credits.all { (key, credit) -> key in keys && credit.source.isReadable(2048) &&
        credit.attribution.isReadable(2048) && credit.usage in setOf("family", "public", "unknown") }) {
        "Invalid source or usage details."
    }
}
