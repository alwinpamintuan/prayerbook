package app.prayerbook.pack

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import prayerbook.pack.Album
import prayerbook.pack.Cue
import prayerbook.pack.Entry
import prayerbook.pack.Packs
import prayerbook.pack.StudioClient
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files

/** Run only with the disposable PairedFixture and an adb reverse on localhost:45796. */
class StudioTransferTest {
    @Test fun receiveUpdateAndReopenPreviousEdition() {
        val file = InstrumentationRegistry.getArguments().getString("studioFixture").orEmpty()
        assumeTrue("Requires a local Studio fixture", file.matches(Regex("studio-test-[0-9a-f]{32}")))
        val cache = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        val pairing = File(cache, file)
        val root = Files.createTempDirectory(cache.toPath(), "test-sync-").toFile()
        try {
            val code = pairing.readText().trim()
            require(code.startsWith("prayerbook://127.0.0.1:45796/1/"))
            val client = StudioClient(code)
            val old = Album("test.loopback", 1, "Previous", "", entries = listOf(
                Entry("quiet", "Silence", "", textEn = "Previous text")
            ))
            val bytes = ByteArrayOutputStream().also { Packs.write(old, emptyMap(), it) }
            val previous = Packs.install(bytes.toByteArray().inputStream(), root)
            val installed = client.sync(root).single()
            assertEquals("test.loopback", installed.album.id)
            assertEquals(2, installed.album.version)
            val item = installed.album.entries.single()
            assertEquals("Katahimikan", item.titleFil)
            assertEquals(listOf(prayerbook.pack.Occasion.FAMILY), item.guide?.occasions)
            assertEquals(Cue(0, "Sandali", 100, "Lead", 1), item.cuesFil.single())
            assertEquals(1644L, File(installed.directory, requireNotNull(item.mediaFil)).length())
            assertTrue(client.sync(root).isEmpty())
            assertEquals(installed, Packs.list(root).single())
            assertEquals(old, Packs.read(previous.directory).album)
        } finally {
            pairing.delete()
            root.deleteRecursively()
        }
    }
}
