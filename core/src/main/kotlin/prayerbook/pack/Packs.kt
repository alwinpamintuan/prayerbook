package prayerbook.pack

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

@Serializable
private data class Asset(val bytes: Long, val sha256: String)

@Serializable
private data class Manifest(val format: Int, val album: Album, val files: Map<String, Asset>)

// Plain and symbol-only editions stay readable on earlier family installations.
private val Album.formatVersion: Int get() = when {
    entries.any { (it.guide?.presentation ?: Presentation.AUTOMATIC) != Presentation.AUTOMATIC } -> 4
    entries.any { it.guide != null } || Seal.entries.any { it.key == seal && it.sinceFormat == 3 } -> 3
    seal != null -> 2
    else -> 1
}

private const val MAX_MANIFEST = 4 * 1024 * 1024
private const val MAX_MEDIA = 1024L * 1024 * 1024
private const val MAX_FILES = 601
private const val MANIFEST = "manifest.json"
private val shaPattern = Regex("[0-9a-f]{64}")
internal const val MAX_ARCHIVE = MAX_MEDIA + (8L * 1024 * 1024)

/** All methods are blocking. Run on a worker thread. Use a private, dedicated root. */
object Packs {
    private val json = Json { encodeDefaults = true }

    /** Writes an archive in a deterministic entry order. Leaves the caller's stream open. */
    fun write(album: Album, files: Map<String, File>, output: OutputStream) {
        album.checkContent()
        require(files.keys == album.fileNames()) { "Check all referenced files before export." }
        require(files.values.all { it.isFile && it.length() in 1..MAX_MEDIA } &&
            files.values.sumOf { it.length() } <= MAX_MEDIA) { "An album can hold up to 1 GiB of files." }
        val assets = files.toSortedMap().mapValues { (_, file) ->
            file.inputStream().use { copyAsset(it, null, file.length()) }
        }
        val manifest = Manifest(album.formatVersion, album, assets)
        manifest.validate()
        val bytes = json.encodeToString(Manifest.serializer(), manifest).toByteArray()
        require(bytes.size <= MAX_MANIFEST) { "Shorten the text or split this album." }
        ZipOutputStream(object : OutputStream() {
            override fun write(b: Int) = output.write(b)
            override fun write(b: ByteArray, off: Int, len: Int) = output.write(b, off, len)
        }).use { zip ->
            zip.putNextEntry(ZipEntry(MANIFEST))
            zip.write(bytes)
            zip.closeEntry()
            zip.setLevel(0) // Audio, video and cover art are already compressed.
            for ((path, asset) in assets) {
                zip.putNextEntry(ZipEntry(path))
                val actual = files.getValue(path).inputStream().use { copyAsset(it, zip, asset.bytes) }
                require(actual == asset) { "A recording changed during export. Try again." }
                zip.closeEntry()
            }
        }
    }

    /** Reads only the first entry. This preview is never trusted by the installer. */
    fun inspect(input: InputStream): Album = ZipInputStream(input.buffered()).use { zip ->
        val first = zip.nextEntry
        require(first?.name == MANIFEST) { "Select a Prayerbook album file." }
        parse(zip.readLimited(MAX_MANIFEST)).album
    }

    /** Validate the complete ZIP including its directory before committing any changes. */
    fun install(input: InputStream, root: File): InstalledAlbum = installChecked(input, root) {}

    /** Do not accept changed metadata from a provider after a manual import preview. */
    fun install(input: InputStream, root: File, expected: Album): InstalledAlbum =
        installChecked(input, root) {
            require(it == expected && (expected.previewDigest == null || it.previewDigest == expected.previewDigest)) {
                "The album changed after preview. Select the file again."
            }
        }

    internal fun installChecked(input: InputStream, root: File, checkAlbum: (Album) -> Unit): InstalledAlbum = input.use {
        Files.createDirectories(root.toPath())
        val staging = Files.createTempDirectory(root.toPath(), ".incoming-").toFile()
        try {
            val archive = File(staging, "archive")
            archive.outputStream().buffered().use { out ->
                it.copyLimited(out, MAX_ARCHIVE)
            }
            val pending = File(staging, "album")
            check(pending.mkdir()) { "Cannot create album folder." }
            val manifest = ZipFile(archive).use { zip -> unpack(zip, pending) }
            checkAlbum(manifest.album)
            commit(root, pending, manifest)
        } finally {
            staging.deleteRecursively()
        }
    }

    private fun unpack(zip: ZipFile, pending: File): Manifest {
        require(zip.size() in 1..MAX_FILES + 1) { "Too many files in this album." }
        val all = zip.entries().asSequence().toList()
        val first = all.first()
        require(first.name == MANIFEST && first.size in 1..MAX_MANIFEST.toLong()) {
            "Missing or oversized album details."
        }
        val bytes = zip.getInputStream(first).use { it.readLimited(MAX_MANIFEST) }
        require(bytes.size.toLong() == first.size && CRC32().apply { update(bytes) }.value == first.crc) {
            "Album details are incomplete or damaged."
        }
        val manifest = parse(bytes)
        val expected = manifest.files.keys + MANIFEST
        require(all.size == expected.size && all.map { it.name }.toSet() == expected) {
            "Missing, duplicate or unexpected album files."
        }
        val free = pending.usableSpace
        require(free == 0L || free >= manifest.files.values.sumOf { it.bytes } + bytes.size) {
            "Free up space on this device before trying again."
        }
        File(pending, MANIFEST).writeBytes(bytes)
        for (entry in all.drop(1)) {
            // No archive-specified destination is used before strict name and membership checks.
            val expectedAsset = manifest.files.getValue(entry.name)
            require(entry.size == expectedAsset.bytes) { "A media file has the wrong size." }
            val destination = File(pending, entry.name)
            destination.parentFile!!.mkdirs()
            val actual = zip.getInputStream(entry).use { source ->
                destination.outputStream().buffered().use { dest -> copyAsset(source, dest, entry.size) }
            }
            require(actual == expectedAsset) { "The file " + entry.name + " is damaged." }
        }
        return manifest
    }

    /** Serialize only the directory switch. Playback may keep old immutable editions open. */
    @Synchronized
    private fun commit(root: File, pending: File, manifest: Manifest): InstalledAlbum {
        val album = manifest.album
        val parent = File(root, album.id)
        val latest = newest(parent)
        if (latest != null && latest.album.version >= album.version) {
            if (latest.album.version == album.version) {
                require(readManifest(latest.directory) == manifest) {
                    "This revision already exists with different contents. Publish a newer revision."
                }
            }
            return latest
        }
        Files.createDirectories(parent.toPath())
        val destination = File(parent, album.version.toString())
        check(!destination.exists()) { "This revision already exists. Publish a newer revision." }
        Files.move(pending.toPath(), destination.toPath(), StandardCopyOption.ATOMIC_MOVE)
        return InstalledAlbum(album, destination)
    }

    /** Startup checks the structure and file sizes. Import already verified all file hashes. */
    fun read(directory: File): InstalledAlbum {
        val manifest = readManifest(directory)
        require(directory.name == manifest.album.version.toString() &&
            directory.parentFile?.name == manifest.album.id) { "Album identity does not match its location." }
        for ((name, asset) in manifest.files) {
            val file = File(directory, name)
            require(file.isFile && file.length() == asset.bytes) { "Missing or damaged media." }
        }
        return InstalledAlbum(manifest.album, directory)
    }

    fun list(root: File): List<InstalledAlbum> =
        root.listFiles().orEmpty().filter { it.isDirectory && validAlbumId(it.name) }
            .sortedBy { it.name }.mapNotNull { newest(it) }

    private fun newest(parent: File): InstalledAlbum? {
        val versions = parent.listFiles().orEmpty().filter { it.isDirectory && it.name.toIntOrNull() != null }
        for (dir in versions.sortedByDescending { it.name.toInt() }) {
            try {
                return read(dir)
            } catch (_: Exception) {
                // A missing or damaged revision must not prevent access to a previous good copy.
            }
        }
        return null
    }

    private fun readManifest(directory: File) =
        File(directory, MANIFEST).inputStream().use { parse(it.readLimited(MAX_MANIFEST)) }

    private fun parse(bytes: ByteArray): Manifest {
        val manifest = try {
            json.decodeFromString(Manifest.serializer(), bytes.decodeToString(throwOnInvalidSequence = true))
        } catch (_: IllegalArgumentException) {
            throw IllegalArgumentException("This album is damaged or requires a newer Prayerbook.")
        }
        manifest.validate()
        manifest.album.previewDigest = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()
        return manifest
    }

    private fun Manifest.validate() {
        require(format == album.formatVersion) {
            "This album needs a different version of Prayerbook."
        }
        album.checkContent()
        require(files.keys == album.fileNames()) { "The file list does not match this album." }
        require(files.values.all { it.bytes in 1..MAX_MEDIA && shaPattern.matches(it.sha256) } &&
            files.values.sumOf { it.bytes } <= MAX_MEDIA) { "Invalid media sizes or recording IDs." }
        album.cover?.let { require(files.getValue(it).bytes <= 12 * 1024 * 1024) { "Cover art exceeds 12 MiB." } }
    }
}

private fun copyAsset(source: InputStream, out: OutputStream?, expected: Long): Asset {
    val digest = MessageDigest.getInstance("SHA-256")
    val size = source.copyLimited(out, expected, digest)
    require(size == expected) { "Incomplete media file." }
    return Asset(size, digest.digest().toHexString())
}

private fun InputStream.readLimited(limit: Int): ByteArray =
    java.io.ByteArrayOutputStream().also { copyLimited(it, limit.toLong()) }.toByteArray()

private fun InputStream.copyLimited(out: OutputStream?, max: Long, digest: MessageDigest? = null): Long {
    val buffer = ByteArray(64 * 1024)
    var count = 0L
    while (true) {
        val n = read(buffer)
        if (n == -1) break
        count += n
        require(count <= max) { "This file exceeds the album size limit." }
        digest?.update(buffer, 0, n)
        out?.write(buffer, 0, n)
    }
    return count
}
