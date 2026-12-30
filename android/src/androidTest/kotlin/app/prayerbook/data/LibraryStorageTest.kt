package app.prayerbook.data

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import prayerbook.core.Language

/** Use independent databases and test-only directories. Never clear the user's library. */
class LibraryStorageTest {
    private val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun roomSurvivesReopenAndNeverRestoresReferencesToRemovedItems() = runBlocking {
        val dbName = "library-test-${UUID.randomUUID()}.db"
        fun open() = Room.databaseBuilder(context, LibraryDatabase::class.java, dbName).build()
        val mark = Checkpoint("rosary-joyful", Language.FIL, 4, 92_755)
        val bookmark = PersonalRow(
            id = "${PERSONAL_PREFIX}youtube-abc12345678",
            title = "A favorite",
            youtube = "https://www.youtube.com/watch?v=abc12345678",
        )
        try {
            withTimeout(30_000) {
                val first = open()
                try {
                    val dao = first.library()
                    assertNull(dao.checkpoint().first())
                    dao.save(ResumeRow(mark))
                    dao.toggleFavorite(mark.id)
                    dao.addOrGet(bookmark)
                    dao.rename(bookmark.id, "Personal title")
                    dao.addOrGet(bookmark)
                    dao.toggleFavorite(bookmark.id)
                } finally {
                    first.close()
                }

                val second = open()
                try {
                    val dao = second.library()
                    assertEquals(mark, dao.checkpoint().first())
                    assertEquals("Personal title", dao.items().first().single().title)
                    assertEquals(setOf(mark.id, bookmark.id), dao.favorites().first().toSet())
                    assertTrue(dao.toggleFavorite(bookmark.id))
                    dao.restoreFavorite(bookmark.id)
                    dao.restoreFavorite(bookmark.id)
                    assertTrue(bookmark.id in dao.favorites().first())
                    dao.remove(bookmark.id)
                    dao.restoreFavorite(bookmark.id)
                    assertTrue(dao.items().first().isEmpty())
                    assertEquals(mark, dao.checkpoint().first())
                    assertEquals(listOf(mark.id), dao.favorites().first())

                    val recording = PersonalRow("${PERSONAL_PREFIX}local", "Local prayer", "test.wav")
                    val resume = ResumeRow(mark.copy(id = recording.id, revision = 1))
                    dao.insert(recording)
                    dao.save(resume)
                    assertEquals(resume.value, dao.checkpoint().first())
                    dao.remove(recording.id)
                    dao.save(resume) // Simulate a late callback from the player.
                    assertNull(dao.checkpoint().first())
                    dao.toggleFavorite(mark.id)
                    assertTrue(dao.favorites().first().isEmpty())
                } finally {
                    second.close()
                }
            }
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test fun failedFileRemovalLeavesTheRecordingAndReferencesAvailableForRetry() = runBlocking {
        val name = "remove-${UUID.randomUUID()}"
        val folder = File(context.cacheDir, name)
        val db = Room.databaseBuilder(context, LibraryDatabase::class.java, name).build()
        val row = PersonalRow("${PERSONAL_PREFIX}test", "Fixture", "test.wav")
        val path = File(folder, "test.wav")
        val mark = Checkpoint(row.id, Language.EN, 1, 1000)
        try {
            val dao = db.library()
            dao.insert(row)
            dao.toggleFavorite(row.id)
            dao.save(ResumeRow(mark))
            // A directory at the expected filename cannot be removed as a recording.
            assertTrue(path.mkdirs())
            val failure = runCatching { db.removePersonalItem(row.id, folder) }.exceptionOrNull()
            assertTrue(failure is java.io.IOException)
            assertEquals(row, dao.items().first().single())
            assertEquals(listOf(row.id), dao.favorites().first())
            assertEquals(mark, dao.checkpoint().first())
            assertTrue(path.delete())
            path.writeText("test")
            db.removePersonalItem(row.id, folder)
            assertFalse(path.exists())
            assertTrue(dao.items().first().isEmpty())
            assertTrue(dao.favorites().first().isEmpty())
            assertNull(dao.checkpoint().first())
        } finally {
            db.close()
            context.deleteDatabase(name)
            path.delete()
            folder.delete()
        }
        Unit
    }

    @Test fun queuedChangesKeepTheSelectedVoiceWhenBeginningARosary() = runBlocking {
        val file = File(context.cacheDir, "${UUID.randomUUID()}.preferences_pb")
        val job = SupervisorJob()
        try {
            withTimeout(15_000) {
                val store = PreferenceDataStoreFactory.create(
                    scope = CoroutineScope(Dispatchers.IO + job),
                    produceFile = { file },
                )
                val settings = LibrarySettings(store)
                val initial = Preferences(language = Language.FIL, music = true)
                store.edit { it.encode(initial) }
                // Submit all intents from one displayed state without waiting for a UI refresh.
                coroutineScope {
                    launch { settings.update { it.copy(guide = it.guide.copy(mode = GuideMode.LEAD)) } }
                    launch { settings.update { it.copy(rosary = it.rosary.copy(mode = PrayerMode.HANDS_FREE)) } }
                    launch { settings.update { it.copy(rosary = it.rosary.copy(countOnly = true)) } }
                    launch { settings.update { it.copy(pairing = "test-pair") } }
                }
                assertEquals(initial.copy(
                    guide = initial.guide.copy(mode = GuideMode.LEAD),
                    rosary = initial.rosary.copy(mode = PrayerMode.HANDS_FREE, countOnly = true),
                    pairing = "test-pair",
                ), settings.values.first())
            }
        } finally {
            job.cancelAndJoin()
            file.delete()
        }
    }

    @Test fun dataStoreRestoresSettingsAfterReopen() = runBlocking {
        val file = File(context.cacheDir, "${UUID.randomUUID()}.preferences_pb")
        val chosen = Preferences(Language.FIL, true, true, 0.8f, 0.45f, "test-pair", true, true, PrayerSize.LARGE,
            appearance = Appearance.LIGHT, deviceColors = false, alphabeticalFavorites = true, keepAwake = true, groupReading = false,
            dailyPins = listOf("hail-mary", null, "chaplet"))
        try {
            repeat(2) { index ->
                val job = SupervisorJob()
                try {
                    val store = PreferenceDataStoreFactory.create(
                        scope = CoroutineScope(Dispatchers.IO + job),
                        produceFile = { file },
                    )
                    if (index == 0) store.edit { it.encode(chosen) }
                    assertEquals(chosen, withTimeout(15_000) { store.data.first().decode() })
                } finally {
                    job.cancelAndJoin()
                }
            }
        } finally {
            file.delete()
        }
    }

    @Test fun deviceRecognizesAnImportedAudioTrackEvenIfTheExtensionIsWrong() = runBlocking {
        val directory = File(context.cacheDir, "audio-test-${UUID.randomUUID()}")
        try {
            // One second of silence, 8 kHz mono 16-bit PCM. No external media or provider required.
            val wave = ByteBuffer.allocate(44 + 16_000).order(ByteOrder.LITTLE_ENDIAN)
                .put("RIFF".toByteArray()).putInt(16_036).put("WAVEfmt ".toByteArray()).putInt(16)
                .putShort(1).putShort(1).putInt(8_000).putInt(16_000).putShort(2).putShort(16)
                .put("data".toByteArray()).putInt(16_000).array()
            val item = stageRecording(directory, "Morning.mp4", wave.inputStream(), ::inspectVideo) {
                it.item(directory)
            }
            assertFalse(item.video)
            val path = requireNotNull(item.media)
            assertEquals(wave.size.toLong(), File(path).length())
            assertEquals(1_000L, durationOfLocalFile(path))
            assertEquals(1_000L, durationOfLocalFile(File(path).toURI().toString()))
            assertNull(durationOfLocalFile("https://example.invalid/prayer.mp3"))
            assertNull(durationOfLocalFile("$path-missing"))
        } finally {
            directory.listFiles()?.forEach { it.delete() }
            directory.delete()
        }
    }
}
