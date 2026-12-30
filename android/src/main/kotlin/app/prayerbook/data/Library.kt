package app.prayerbook.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import prayerbook.core.Language
import prayerbook.pack.youtubeVideoId

enum class PrayerSize { COMPACT, STANDARD, LARGE, EXTRA }
enum class Appearance { SYSTEM, LIGHT, DARK }
enum class PrayerMode { GUIDED, CONTEMPLATIVE, HANDS_FREE }

/** Timing belongs to a repeated prayer. Audio speed has an independent setting. */
data class DevotionOptions(
    val seconds: Int,
    val mode: PrayerMode = PrayerMode.GUIDED,
    val vibrate: Boolean = true,
    val countOnly: Boolean = false,
    val timed: Boolean = false,
    val assist: Boolean = false,
    val focus: Boolean = false,
    val firstMystery: Boolean = false,
) {
    init { require(seconds in allowedSeconds) }
    companion object { val allowedSeconds = 3..120 }
}

internal const val DAILY_PIN_COUNT = 3

data class Preferences(
    val language: Language = Language.EN,
    val seasonal: Boolean = false,
    val music: Boolean = false,
    val speed: Float = 1f,
    val musicVolume: Float = 0.20f,
    val pairing: String = "",
    val highContrast: Boolean = false,
    val clearType: Boolean = false,
    val prayerSize: PrayerSize = PrayerSize.STANDARD,
    val appearance: Appearance = Appearance.SYSTEM,
    val deviceColors: Boolean = true,
    val alphabeticalFavorites: Boolean = false,
    // A null slot follows the calendar. Explicit choices use the same stable IDs as favorites.
    val dailyPins: List<String?> = List(DAILY_PIN_COUNT) { null },
    val keepAwake: Boolean = false,
    val groupReading: Boolean = true,
    val rosary: DevotionOptions = DevotionOptions(seconds = 20, mode = PrayerMode.HANDS_FREE),
    val chaplet: DevotionOptions = DevotionOptions(seconds = 8),
    val guide: GuideOptions = GuideOptions(),
)

data class PersonalItem(
    val id: String,
    val title: String,
    val media: String? = null,
    val youtube: String? = null,
    val video: Boolean = false,
)

data class Checkpoint(val id: String, val language: Language, val revision: Int, val positionMs: Long)

/** Application-scoped personal data. Studio imports never write to these tables or files. */
class Library(context: Context) {
    private val app = context.applicationContext
    private val database = LibraryDatabase.open(app)
    private val dao = database.library()
    private val recordings = File(app.noBackupFilesDir, "recordings")
    private val settings = LibrarySettings(app)

    val preferences: Flow<Preferences> = settings.values
    val favorites: Flow<Set<String>> = dao.favorites().map { it.toSet() }.distinctUntilChanged()
    val checkpoint: Flow<Checkpoint?> = dao.checkpoint().distinctUntilChanged()
    val personal: Flow<List<PersonalItem>> = dao.items()
        .map { rows -> rows.map { it.item(recordings) } }
        .distinctUntilChanged()

    suspend fun updatePreferences(change: (Preferences) -> Preferences) = settings.update(change)

    suspend fun toggleFavorite(id: String): Boolean {
        require(id.isNotBlank()) { "Choose an item to favorite." }
        return dao.toggleFavorite(id)
    }

    internal suspend fun restoreFavorite(id: String) = dao.restoreFavorite(id)

    suspend fun saveCheckpoint(value: Checkpoint?) {
        if (value == null) {
            dao.clearCheckpoint()
        } else {
            require(value.id.isNotBlank() && value.positionMs >= 0) { "Invalid playback position." }
            dao.save(ResumeRow(value))
        }
    }

    suspend fun addLink(title: String, url: String): PersonalItem {
        val link = requireNotNull(youtubeLink(url)) { "Choose a YouTube video link." }
        val videoId = link.substringAfter("v=")
        val row = PersonalRow(
            id = "${PERSONAL_PREFIX}youtube-$videoId",
            title = title.cleanTitle().ifBlank { "YouTube · $videoId" },
            youtube = link,
        )
        return dao.addOrGet(row).item(recordings)
    }

    suspend fun importMedia(uri: Uri): PersonalItem = withContext(Dispatchers.IO) {
        importRecording(app.contentResolver, uri, recordings) { row ->
            dao.insert(row)
            row.item(recordings)
        }
    }

    suspend fun remove(item: PersonalItem) = withContext(Dispatchers.IO + NonCancellable) {
        database.removePersonalItem(item.id, recordings)
    }

    suspend fun rename(item: PersonalItem, title: String) {
        val name = title.cleanTitle()
        require(name.isNotEmpty()) { "Enter a title." }
        check(dao.rename(item.id, name) == 1) { "This item is no longer in your library." }
    }
}

/** Only remove the stored basename. A failed unlink rolls back the row, heart and position.
 * An already missing file is safe to retry if the previous commit was interrupted. */
internal suspend fun LibraryDatabase.removePersonalItem(id: String, recordings: File) {
    withTransaction {
        val file = library().remove(id)?.file(recordings) ?: return@withTransaction
        if (file.isDirectory) throw IOException("Expected a recording file.")
        Files.deleteIfExists(file.toPath())
    }
}

private val titleBreak = Regex("[\\s\\p{Cc}]+")

internal fun String.cleanTitle(): String = trim().replace(titleBreak, " ").take(180)
    .trimEnd { it.isWhitespace() || it.isHighSurrogate() }

private val sharedUrl = Regex("""(?:^|[\s<({\["'“‘])(https://[^\s<>"'“”‘’]+)""")

/** Extract a single video from Android share text. Drop tracking parameters and playlist context. */
fun youtubeLink(input: String): String? {
    val id = sharedUrl.findAll(input).mapNotNull { token ->
        val link = token.groupValues[1].trimEnd('.', ',', ';', ':', ')', ']', '}', '!', '?')
        youtubeVideoId(link)
    }.distinct().singleOrNull() ?: return null
    return "https://www.youtube.com/watch?v=$id"
}
