package app.prayerbook.data

import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import prayerbook.core.Language

class LibraryTest {
    @get:Rule val temp = TemporaryFolder()
    private val id = "a1b2C3D4_-0"
    private val watch = "https://www.youtube.com/watch?v=$id"

    @Test fun sharedTextBecomesOneCanonicalBookmark() {
        listOf(
            watch,
            "Holy Rosary\nhttps://youtu.be/$id?si=tracking",
            "Watch (https://www.youtube.com/shorts/$id).",
            "<https://m.youtube.com/live/$id>",
            "https://music.youtube.com/watch?list=abc&v=$id&t=30",
            "$watch https://youtu.be/$id",
        ).forEach { assertEquals(it, watch, youtubeLink(it)) }
    }

    @Test fun refuseNonVideoAndAmbiguousShareText() {
        listOf(
            "www.youtube.com/watch?v=$id",
            "http://youtu.be/$id",
            "https://youtu.be.evil.example/$id",
            "https://evil.example/redirect?next=https://youtu.be/$id",
            "https://youtube.com@evil.example/watch?v=$id",
            "https://youtube.com/playlist?list=$id",
            "https://www.youtube.com:8080/watch?v=$id",
            "https://youtu.be/short",
            "$watch&v=$id",
            "$watch https://youtu.be/xxxxxxxxxxx",
        ).forEach { assertNull(it, youtubeLink(it)) }
    }

    @Test fun preferencesRoundTripThroughTypedKeys() {
        assertEquals(Preferences(), emptyPreferences().decode())
        val value = Preferences(Language.FIL, true, true, 0.8f, 0.5f, "studio", true, true, PrayerSize.EXTRA,
            appearance = Appearance.DARK, deviceColors = false)
        val store = mutablePreferencesOf()
        store.encode(value)
        assertEquals(value, store.decode())
        store.encode(Preferences())
        assertEquals(Preferences(), store.decode())
    }

    @Test fun settingsRecoverFromUnknownValues() {
        val store = mutablePreferencesOf(
            stringPreferencesKey("language") to "future-language",
            stringPreferencesKey("appearance") to "unrecognized",
            floatPreferencesKey("speed") to Float.NaN,
            floatPreferencesKey("music_volume") to 2f,
        )
        assertEquals(Preferences(), store.decode())
        assertThrows(IllegalArgumentException::class.java) { store.encode(Preferences(speed = 0f)) }
    }

    @Test fun duplicateFilenamesStillCreateSeparatePrivateCopies() = runBlocking {
        val directory = temp.newFolder()
        val bytes = ByteArray(160_000) { it.toByte() }
        val items = List(2) {
            stageRecording(directory, "Morning\nprayer.mp4", bytes.inputStream(), { true }) {
                it.item(directory)
            }
        }
        assertEquals(2, items.distinctBy { it.id }.size)
        assertEquals(2, items.distinctBy { it.media }.size)
        for (item in items) {
            assertEquals("Morning prayer", item.title)
            assertTrue(item.video)
            assertNull(item.youtube)
            val copy = File(requireNotNull(item.media))
            assertEquals(directory.absoluteFile, copy.parentFile)
            assertArrayEquals(bytes, copy.readBytes())
        }
    }

    @Test fun abortedInsertsAndUnplayableMediaLeaveNoRecording() {
        val directory = temp.newFolder()
        assertThrows(IOException::class.java) {
            runBlocking {
                stageRecording(directory, "test.mp3", "audio".byteInputStream(), { false }) {
                    throw IOException("Storage full")
                }
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                stageRecording(directory, "test.mp3", "".byteInputStream(), { false }) {
                    error("An empty recording must never reach the database.")
                }
            }
        }
        assertThrows(CancellationException::class.java) {
            runBlocking {
                stageRecording(directory, "test.mp3", "audio".byteInputStream(), { throw CancellationException() }) {
                    error("A cancelled recording must never reach the database.")
                }
            }
        }
        assertTrue(directory.listFiles().orEmpty().isEmpty())
    }

    @Test fun storedFilenameCannotReferenceAnotherDirectory() {
        val directory = temp.newFolder()
        for (filename in listOf("", "..", "../out.mp3", "/out.mp3", "folder/out.mp3")) {
            val row = PersonalRow("test", "Song", filename)
            assertThrows(IllegalStateException::class.java) { row.file(directory) }
        }
    }
}
