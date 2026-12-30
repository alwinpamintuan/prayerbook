package prayerbook.pack

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PacksTest {
    private val temp = Files.createTempDirectory("prayerbook-test").toFile()
    private val root = File(temp, "albums")
    private val recording = File(temp, "lead.mp3").apply { writeText("ID3 sample file") }
    private val entry = Entry(
        "intro", "Thanksgiving", "Pasasalamat",
        textEn = "First line", textFil = "Unang linya", mediaFil = "assets/lead.mp3",
        cuesFil = listOf(Cue(0L, "Una", 1800, "Lead", 1), Cue(2000L, "Ikalawa", 3200, "Response", 1))
    )
    private val album = Album(
        "family.night", 1, "Evening", "Gabi",
        entries = listOf(entry, Entry("link", "Video", "", youtube = "https://youtu.be/AbCd_123-xY"))
    )
    private fun pack(value: Album = album) = ByteArrayOutputStream().also {
        Packs.write(value, mapOf("assets/lead.mp3" to recording), it)
    }.toByteArray()

    @AfterTest fun cleanup() { temp.deleteRecursively() }

    @Test fun previewInstallUpdateAndResume() {
        val first = pack()
        assertEquals(album, Packs.inspect(first.inputStream()))
        assertFails { Packs.install(first.inputStream(), root, album.copy(titleEn = "Changed")) }
        assertTrue(Packs.list(root).isEmpty())
        val installed = Packs.install(first.inputStream(), root, album)
        assertEquals(album, installed.album)
        assertEquals(installed, Packs.install(first.inputStream(), root))
        recording.writeText("ID3 new recording")
        assertFails { Packs.install(pack().inputStream(), root) }
        val updated = Packs.install(pack(album.copy(version = 2)).inputStream(), root)
        assertEquals(2, updated.album.version)
        assertEquals(updated, Packs.install(first.inputStream(), root))
        assertEquals(listOf(updated), Packs.list(root))
        assertEquals(installed, Packs.read(installed.directory))
        assertEquals("ID3 sample file", File(installed.directory, "assets/lead.mp3").readText())
        assertEquals("ID3 new recording", File(updated.directory, "assets/lead.mp3").readText())
    }

    @Test fun validateContent() {
        for (id in listOf("../escape", "a.b/c", "a..b", "x", "con.foo", "a.B"))
            assertFailsWith<IllegalArgumentException> { album.copy(id = id).checkContent() }
        for (bad in listOf(
            entry.copy(mediaFil = "../escape.mp3"),
            entry.copy(mediaFil = """..\escape.mp3"""),
            entry.copy(mediaFil = "assets/CON.mp3"),
            entry.copy(mediaFil = "nul.mp3"),
            entry.copy(mediaFil = "narration.exe"),
            entry.copy(mediaFil = null),
            entry.copy(cuesFil = listOf(Cue(20, "late"), Cue(3, "early"))),
            entry.copy(cuesFil = listOf(Cue(0, "a", 50), Cue(49, "b"))),
            entry.copy(cuesFil = listOf(Cue(0, "a", 0))),
            entry.copy(cuesFil = listOf(Cue(0, ""))),
            entry.copy(youtube = "http://youtube.com/watch?v=AbCd_123-xY"),
            entry.copy(youtube = "https://youtube.com.evil.invalid/watch?v=AbCd_123-xY"),
            entry.copy(youtube = "https://malicious.invalid@youtube.com/watch?v=AbCd_123-xY"),
            entry.copy(youtube = "javascript:alert(1)")
        )) assertFailsWith<IllegalArgumentException> { album.copy(entries = listOf(bad)).checkContent() }
        assertFailsWith<IllegalArgumentException> { album.copy(entries = listOf(entry, entry)).checkContent() }
    }

    @Test fun damagedOrUnsupportedUpdateNeverBecomesVisible() {
        val original = Packs.install(pack().inputStream(), root)
        val revision = pack(album.copy(version = 2))
        val manifest = ZipInputStream(revision.inputStream()).use {
            it.nextEntry
            it.readBytes().decodeToString()
        }
        val media = "assets/lead.mp3" to recording.readBytes()
        fun archive(json: String, vararg files: Pair<String, ByteArray>) =
            ByteArrayOutputStream().also { bytes ->
                ZipOutputStream(bytes).use { zip ->
                    for ((name, content) in listOf("manifest.json" to json.toByteArray()) + files) {
                        zip.putNextEntry(ZipEntry(name))
                        zip.write(content)
                        zip.closeEntry()
                    }
                }
            }.toByteArray()
        for (damaged in listOf(
            revision.copyOf(revision.size - 10),
            archive(manifest),
            archive(manifest, media, "../escape.mp3" to byteArrayOf(0)),
            archive(manifest.replace(media.first, "../escape.mp3"), "../escape.mp3" to media.second),
            archive(manifest.replace("\"format\":1", "\"format\":2"), media),
            archive(manifest, media.first to ByteArray(media.second.size)),
            archive(manifest, media.first to ByteArray(1 shl 20)),
            archive(" ".repeat(4 * 1024 * 1024 + 1), media)
        )) {
            assertFails { Packs.install(ByteArrayInputStream(damaged), root) }
            assertEquals(listOf(original), Packs.list(root))
            assertFalse(root.walkTopDown().any { it.name.startsWith(".incoming") || it.name == "escape.mp3" })
        }
    }

    @Test fun singleLanguageReadableEntryNeedsNoAudio() {
        val text = album.copy(entries = listOf(Entry("read", "", "Gabi", textFil = "Salamat.")))
        val bytes = ByteArrayOutputStream().also { Packs.write(text, emptyMap(), it) }
        assertEquals(text, Packs.install(bytes.toByteArray().inputStream(), root).album)
    }

    @Test fun changedRecordingAfterPreviewIsRejectedEvenWithTheSameTitleAndFilename() {
        val preview = Packs.inspect(pack().inputStream())
        recording.writeText("ID3 changed narration")
        assertFails { Packs.install(pack().inputStream(), root, preview) }
        assertTrue(Packs.list(root).isEmpty())
    }

    @Test fun pairingRejectsRemoteAndMalformedEndpoints() {
        val suffix = "/1/" + "A".repeat(43) + "/" + "B".repeat(43)
        for (host in listOf("8.8.8.8", "example.org", "192.168.1.1@evil", "192.999.0.1"))
            assertFailsWith<IllegalArgumentException> { StudioClient("prayerbook://$host:45388$suffix") }
        assertTrue(runCatching { StudioClient("prayerbook://192.168.0.2:45388$suffix") }.isSuccess)
    }
}
