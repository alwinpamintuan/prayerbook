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
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import prayerbook.core.Language

private val Context.settings by preferencesDataStore(
    name = "prayerbook",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

internal class LibrarySettings(private val store: DataStore<Stored>) {
    constructor(context: Context) : this(context.settings)

    val values: Flow<Preferences> = store.data.catch { failure ->
        if (failure is IOException) emit(emptyPreferences()) else throw failure
    }.map { it.decode() }.distinctUntilChanged()

    suspend fun update(change: (Preferences) -> Preferences) {
        // The screen may still be displaying the snapshot from before another write.
        store.edit { stored -> stored.encode(change(stored.decode())) }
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

private val rosary = DevotionKeys("rosary")
private val chaplet = DevotionKeys("chaplet")
private val guideMode = stringPreferencesKey("guide_mode")
private val guideSpeed = floatPreferencesKey("guide_speed")
private val responseSeconds = intPreferencesKey("guide_response_seconds")
private val prayerGap = intPreferencesKey("guide_gap")
private val mysteryGap = intPreferencesKey("guide_between")
private val guideSound = intPreferencesKey("guide_sound")

private fun Stored.guideOptions(): GuideOptions {
    val defaults = GuideOptions()
    // Existing hands-free users originally chose a silent timer.
    val fallback = if (this[stringPreferencesKey("rosary_mode")] == PrayerMode.HANDS_FREE.name)
        GuideMode.SILENT else defaults.mode
    return GuideOptions(
        mode = GuideMode.entries.find { it.name == this[guideMode] } ?: fallback,
        speed = this[guideSpeed]?.takeIf { it in GuideOptions.speeds } ?: defaults.speed,
        responseSeconds = this[responseSeconds]?.takeIf { it in GuideOptions.responseRange } ?: defaults.responseSeconds,
        gap = this[prayerGap]?.takeIf { it in 0..2 } ?: defaults.gap,
        between = this[mysteryGap]?.takeIf { it in 0..2 } ?: defaults.between,
        sound = this[guideSound]?.takeIf { it in 0..2 } ?: defaults.sound,
    )
}

internal fun Stored.decode(): Preferences {
    val defaults = Preferences()
    return Preferences(
        language = Language.entries.firstOrNull { it.name == this[languageKey] } ?: defaults.language,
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
        rosary = rosary.read(this, defaults.rosary),
        chaplet = chaplet.read(this, defaults.chaplet),
        guide = guideOptions(),
        alphabeticalFavorites = this[alphabeticalFavoritesKey] ?: defaults.alphabeticalFavorites,
        dailyPins = dailyPinKeys.map { key -> this[key]?.takeIf { it.isNotBlank() } },
    )
}

internal fun MutablePreferences.encode(value: Preferences) {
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
    rosary.write(this, value.rosary)
    chaplet.write(this, value.chaplet)
    this[guideMode] = value.guide.mode.name
    this[guideSpeed] = value.guide.speed
    this[responseSeconds] = value.guide.responseSeconds
    this[prayerGap] = value.guide.gap
    this[mysteryGap] = value.guide.between
    this[guideSound] = value.guide.sound
    this[alphabeticalFavoritesKey] = value.alphabeticalFavorites
    dailyPinKeys.forEachIndexed { index, key ->
        val id = value.dailyPins.getOrNull(index)
        if (id.isNullOrBlank()) remove(key) else this[key] = id
    }
}
