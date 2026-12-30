package app.prayerbook.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences as Stored
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import prayerbook.core.Language

private val Context.settings by preferencesDataStore(
    name = "prayerbook",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

internal class LibrarySettings(private val store: DataStore<Stored>) {
    constructor(context: Context) : this(context.settings)

    val values: Flow<Preferences> = store.data.map { it.decode() }.retrySettingsReads()

    suspend fun update(change: (Preferences) -> Preferences) {
        // The screen may still be displaying the snapshot from before another write.
        store.edit { stored ->
            val current = stored.decode()
            // A language change must leave the destination's Rosary profile untouched.
            stored.encode(change(current), current.language)
        }
    }
}

private val languageKey = stringPreferencesKey("language")
private val seasonalKey = booleanPreferencesKey("seasonal")
private val musicKey = booleanPreferencesKey("music")
private val speedKey = floatPreferencesKey("speed")
private val volumeKey = floatPreferencesKey("music_volume")
private val pairingKey = stringPreferencesKey("pairing")
private val contrastKey = booleanPreferencesKey("high_contrast")
private val clearTypeKey = booleanPreferencesKey("clear_type")
private val prayerSizeKey = stringPreferencesKey("prayer_size")
private val appearanceKey = stringPreferencesKey("appearance")
private val deviceColorsKey = booleanPreferencesKey("device_colors")
private val groupReadingKey = booleanPreferencesKey("familiar_group_reading")
private val keepAwakeKey = booleanPreferencesKey("keep_awake_while_reading")
private val alphabeticalFavoritesKey = booleanPreferencesKey("alphabetical_favorites")
private val dailyPinKeys = List(DAILY_PIN_COUNT) { stringPreferencesKey("daily_pin_$it") }

private class DevotionKeys(prefix: String) {
    private val mode = stringPreferencesKey("${prefix}_mode")
    private val duration = intPreferencesKey("${prefix}_seconds")
    private val countOnly = booleanPreferencesKey("${prefix}_count_only")
    private val vibrate = booleanPreferencesKey("${prefix}_vibrate")

    fun read(store: Stored, fallback: DevotionOptions) = DevotionOptions(
        seconds = store[duration]?.takeIf { it in DevotionOptions.allowedSeconds } ?: fallback.seconds,
        mode = PrayerMode.entries.find { it.name == store[mode] } ?: fallback.mode,
        vibrate = store[vibrate] ?: fallback.vibrate,
        countOnly = store[countOnly] ?: fallback.countOnly,
    )

    fun write(store: MutablePreferences, value: DevotionOptions) {
        store[mode] = value.mode.name
        store[duration] = value.seconds
        store[vibrate] = value.vibrate
        store[countOnly] = value.countOnly
    }
}

private val chaplet = DevotionKeys("chaplet")

/** The original keys remain a read-only fallback until each edition has its own settings. */
private class RosaryKeys(prefix: String) {
    private val devotion = DevotionKeys(prefix + "rosary")
    private val mode = stringPreferencesKey(prefix + "rosary_mode")
    private val timed = booleanPreferencesKey(prefix + "rosary_timed")
    private val assist = booleanPreferencesKey(prefix + "rosary_assist")
    private val focus = booleanPreferencesKey(prefix + "rosary_focus")
    private val first = booleanPreferencesKey(prefix + "rosary_first_mystery")
    private val guideMode = stringPreferencesKey(prefix + "guide_mode")
    private val speed = floatPreferencesKey(prefix + "guide_speed")
    private val response = intPreferencesKey(prefix + "guide_response_seconds")
    private val gap = intPreferencesKey(prefix + "guide_gap")
    private val between = intPreferencesKey(prefix + "guide_between")
    private val sound = intPreferencesKey(prefix + "guide_sound")
    private val wait = booleanPreferencesKey(prefix + "guide_wait")

    fun present(store: Stored) = store.contains(mode)

    fun reading(store: Stored, fallback: DevotionOptions): DevotionOptions {
        val prefs = devotion.read(store, fallback)
        val silent = store[mode] == PrayerMode.HANDS_FREE.name &&
            (store[guideMode] == null || store[guideMode] == "SILENT")
        return prefs.copy(
            mode = if (silent) PrayerMode.GUIDED else prefs.mode,
            timed = silent || store[timed] == true,
            assist = store[assist] == true,
            focus = store[focus] == true,
            firstMystery = store[first] == true,
        )
    }

    fun guide(store: Stored): GuideOptions {
        val defaults = GuideOptions()
        return GuideOptions(
            mode = if (store[guideMode] == GuideMode.LEAD.name) GuideMode.LEAD else defaults.mode,
            speed = store[speed]?.takeIf { it in GuideOptions.speeds } ?: defaults.speed,
            responseSeconds = store[response]?.takeIf { it in GuideOptions.responseRange } ?: defaults.responseSeconds,
            gap = store[gap]?.takeIf { it in 0..2 } ?: defaults.gap,
            between = store[between]?.takeIf { it in 0..2 } ?: defaults.between,
            sound = store[sound]?.takeIf { it in 0..2 } ?: defaults.sound,
            waitForResponse = store[wait] == true,
        )
    }

    fun write(store: MutablePreferences, reader: DevotionOptions, guide: GuideOptions) {
        devotion.write(store, reader)
        store[timed] = reader.timed
        store[assist] = reader.assist
        store[focus] = reader.focus
        store[first] = reader.firstMystery
        store[guideMode] = guide.mode.name
        store[speed] = guide.speed
        store[response] = guide.responseSeconds
        store[gap] = guide.gap
        store[between] = guide.between
        store[sound] = guide.sound
        store[wait] = guide.waitForResponse
    }
}

private val legacyRosary = RosaryKeys("")
private val editions = Language.entries.associateWith { RosaryKeys(it.name + "_") }

internal fun Stored.decode(): Preferences {
    val defaults = Preferences()
    val language = Language.entries.firstOrNull { it.name == this[languageKey] } ?: defaults.language
    val rosary = editions.getValue(language).takeIf { it.present(this) } ?: legacyRosary
    return Preferences(
        language = language,
        seasonal = this[seasonalKey] ?: defaults.seasonal,
        music = this[musicKey] ?: defaults.music,
        speed = this[speedKey]?.takeIf { it.isFinite() && it > 0 } ?: defaults.speed,
        musicVolume = this[volumeKey]?.takeIf { it in 0f..1f } ?: defaults.musicVolume,
        pairing = this[pairingKey] ?: defaults.pairing,
        highContrast = this[contrastKey] ?: defaults.highContrast,
        clearType = this[clearTypeKey] ?: defaults.clearType,
        prayerSize = PrayerSize.entries.firstOrNull { it.name == this[prayerSizeKey] } ?: defaults.prayerSize,
        appearance = Appearance.entries.firstOrNull { it.name == this[appearanceKey] } ?: defaults.appearance,
        deviceColors = this[deviceColorsKey] ?: defaults.deviceColors,
        groupReading = this[groupReadingKey] ?: defaults.groupReading,
        keepAwake = this[keepAwakeKey] ?: defaults.keepAwake,
        rosary = rosary.reading(this, defaults.rosary),
        chaplet = chaplet.read(this, defaults.chaplet),
        guide = rosary.guide(this),
        alphabeticalFavorites = this[alphabeticalFavoritesKey] ?: defaults.alphabeticalFavorites,
        dailyPins = dailyPinKeys.map { key -> this[key]?.takeIf { it.isNotBlank() } },
    )
}

internal fun MutablePreferences.encode(value: Preferences, edition: Language = value.language) {
    require(value.speed.isFinite() && value.speed > 0) { "Invalid playback speed." }
    require(value.musicVolume in 0f..1f) { "Invalid music volume." }
    this[languageKey] = value.language.name
    this[seasonalKey] = value.seasonal
    this[musicKey] = value.music
    this[speedKey] = value.speed
    this[volumeKey] = value.musicVolume
    this[pairingKey] = value.pairing
    this[contrastKey] = value.highContrast
    this[clearTypeKey] = value.clearType
    this[prayerSizeKey] = value.prayerSize.name
    this[appearanceKey] = value.appearance.name
    this[deviceColorsKey] = value.deviceColors
    this[groupReadingKey] = value.groupReading
    this[keepAwakeKey] = value.keepAwake
    editions.getValue(edition).write(this, value.rosary, value.guide)
    chaplet.write(this, value.chaplet)
    this[alphabeticalFavoritesKey] = value.alphabeticalFavorites
    dailyPinKeys.forEachIndexed { index, key ->
        val id = value.dailyPins.getOrNull(index)
        if (id.isNullOrBlank()) remove(key) else this[key] = id
    }
}
