package prayerbook.studio

import prayerbook.devotions.Devotions
import prayerbook.pack.Album
import prayerbook.pack.Cue
import prayerbook.pack.Entry
import prayerbook.pack.Packs
import prayerbook.pack.checkContent
import prayerbook.pack.checkCueSequence
import prayerbook.pack.creditKeys
import java.io.File
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID

internal data class Published(val album: Album, val file: File)

internal fun starterAlbum(id: String): Album? = Devotions.original(id)

internal fun freshEntry() = Entry(UUID.randomUUID().toString(), "", "")

internal data class Draft(
    val album: Album = Album(
        "family." + UUID.randomUUID().toString().take(10), 1, "", "",
        entries = listOf(freshEntry())
    ),
    val files: Map<String, File> = emptyMap(),
    // The source may be a private export that this Studio has never published.
    val baseRevision: Int = 0
) {
    fun replace(index: Int, entry: Entry) = change(album.copy(
        entries = album.entries.toMutableList().apply { this[index] = entry }
    ))

    fun change(value: Album): Draft {
        val allowed = value.creditKeys()
        return copy(album = value.copy(credits = value.credits.filterKeys { it in allowed }),
            files = files.filterKeys { it in allowed })
    }

    fun move(from: Int, to: Int) = change(album.copy(
        entries = album.entries.toMutableList().apply { add(to, removeAt(from)) }
    ))

    /** Edits after a save advance automatically unless the editor chose a revision explicitly. */
    fun editedAfter(revision: Int): Draft {
        val advance = album.version == revision && revision < Int.MAX_VALUE
        return copy(baseRevision = revision, album = if (advance) album.copy(version = revision + 1) else album)
    }

    fun attach(file: File, update: (String) -> Album): Draft {
        require(file.isFile && file.length() > 0) { "Select a nonempty local file." }
        val path = "assets/" + UUID.randomUUID() + "." + file.extension.lowercase()
        return copy(files = files + (path to file)).change(update(path))
    }

    fun checkForRelease() {
        album.checkContent()
        val floor = maxOf(baseRevision, starterAlbum(album.id)?.version ?: 0)
        require(album.version > floor) {
            "Choose a revision above $floor to preserve the earlier edition."
        }
    }

    fun export(path: File, overwrite: Boolean) {
        checkForRelease()
        require(files.values.none { it.canonicalFile == path.canonicalFile }) { "Choose a different output file." }
        writeAtomic(path, overwrite) { Packs.write(album, files, it) }
    }
}

internal class Library(private val home: File) {
    private val shelf = File(home, "published")
    private val working = File(home, "working")
    fun catalog(): List<Published> = shelf.listFiles().orEmpty().asSequence()
        .filter { it.isFile && it.extension == "prayerbook" }
        .mapNotNull { file ->
            runCatching { Published(Packs.inspect(file.inputStream()), file) }.getOrNull()
        }.groupBy { it.album.id }.values.map { versions -> versions.maxBy { it.album.version } }
        .sortedBy { it.album.titleEn.ifBlank { it.album.titleFil }.lowercase() }

    fun open(file: File): Draft {
        val preview = Packs.inspect(file.inputStream())
        val edition = File(working, preview.version.toString())
        val installed = Packs.install(file.inputStream(), edition, preview)
        val album = installed.album
        val paths = listOfNotNull(album.cover) + album.entries.flatMap {
            listOfNotNull(it.mediaEn, it.mediaFil, it.music)
        }
        return nextDraft(album, paths.associateWith { File(installed.directory, it) })
    }

    /** Begin from the bundled text. Editing a publication uses open(file) instead. */
    fun startCollection(id: String): Draft {
        val source = requireNotNull(starterAlbum(id)) { "This collection is unavailable." }
        return nextDraft(source)
    }

    private fun nextDraft(album: Album, files: Map<String, File> = emptyMap()): Draft {
        val published = catalog().firstOrNull { it.album.id == album.id }?.album
        val latest = maxOf(album.version, published?.version ?: 0, starterAlbum(album.id)?.version ?: 0)
        require(latest < Int.MAX_VALUE) { "This album has reached its last possible revision." }
        // Always retain the selected edition, even when a bundled update has its revision number.
        return Draft(album.copy(version = latest + 1), files, baseRevision = latest)
    }

    @Synchronized fun publish(draft: Draft): Published {
        val album = draft.album
        draft.checkForRelease()
        val current = catalog()
        val previous = current.firstOrNull { it.album.id == album.id }
        require(previous != null || current.size < 200) { "This Studio already has 200 albums." }
        require(previous == null || album.version > previous.album.version) { "Choose a higher revision to update this album." }
        val file = File(shelf, album.id + "-" + album.version + ".prayerbook")
        draft.export(file, overwrite = false)
        return Published(album, file)
    }
}

internal fun writeAtomic(target: File, replace: Boolean = false, write: (OutputStream) -> Unit) {
    val dir = target.absoluteFile.parentFile.toPath()
    Files.createDirectories(dir)
    require(replace || !target.exists()) { "A file with this name already exists." }
    val tmp = Files.createTempFile(dir, ".writing-", ".tmp")
    try {
        Files.newOutputStream(tmp).buffered().use(write)
        if (replace) Files.move(tmp, target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        else Files.move(tmp, target.toPath())
    } finally {
        Files.deleteIfExists(tmp)
    }
}

internal data class LabelRow(
    val start: String, val end: String = "", val speaker: String = "",
    val bead: String = "", val phrase: String = ""
)

internal fun Cue.toRow() = LabelRow(
    (startMs / 1000.0).toString(), endMs?.let { (it / 1000.0).toString() }.orEmpty(),
    speaker, bead?.toString().orEmpty(), text
)

// Keep editor fields separate. Valid published phrases can contain tabs and line breaks.
internal fun List<LabelRow>.toCues(language: String): List<Cue> {
    val cues = mapIndexed { index, row ->
        parseCue(index, listOf(row.start, row.end.ifBlank { row.start }, row.phrase, row.speaker, row.bead))
    }
    checkCueSequence(cues, language) { "Check the time or bead on row $it." }
    return cues
}

/** Accept Audacity labels (seconds, seconds, phrase), plus optional speaker and bead columns. */
internal fun parseCues(source: String): List<Cue> = source.removePrefix("\uFEFF").lineSequence()
    .filter { it.isNotBlank() }
    .mapIndexed { index, line -> parseCue(index, line.split('\t')) }
    .toList()

private fun parseCue(index: Int, fields: List<String>): Cue = try {
    require(fields.size in 3..5)
    val start = secondsToMillis(fields[0].trim())
    val end = secondsToMillis(fields[1].trim())
    require(start >= 0 && end >= start && fields[2].isNotBlank())
    Cue(start, fields[2], end.takeIf { it > start }, fields.getOrNull(3).orEmpty(),
        fields.getOrNull(4)?.takeIf { it.isNotBlank() }?.toInt())
} catch (_: IllegalArgumentException) {
    throw IllegalArgumentException("Check cue row " + (index + 1) +
        ". Use tab-separated start, end and phrase. Speaker and bead are optional.")
}

private val secondsPattern = Regex("""[0-9]{1,5}(?:\.[0-9]{1,9})?""")
private fun secondsToMillis(text: String): Long {
    require(secondsPattern.matches(text))
    return text.toBigDecimal().movePointRight(3).toLong()
}
