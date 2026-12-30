package app.prayerbook.data

import androidx.datastore.preferences.core.*
import org.junit.Assert.assertEquals
import org.junit.Test

class DevotionSettingsTest {
    @Test fun anOpenGuideDraftOnlySavesTheFieldsThatChanged() {
        val opened = GuideOptions()
        val current = opened.copy(mode = GuideMode.LEAD, responseSeconds = 18, sound = 2)
        val edited = opened.copy(speed = 1.2f, gap = 2, between = 1)
        assertEquals(current.copy(speed = 1.2f, gap = 2, between = 1), current.applyEdits(opened, edited))
        assertEquals(current, current.applyEdits(opened, opened))
        assertEquals(edited, opened.applyEdits(opened, edited))
        assertEquals(current, opened.applyEdits(opened, current))
    }

    @Test fun guideSettingsSurviveIndependentlyOfTheFullPlayerAndSilentTimer() {
        val selection = Preferences(
            speed = 1.5f, music = false,
            guide = GuideOptions(GuideMode.LEAD, 1.2f, 18, 2, 1, 2),
            rosary = DevotionOptions(23, PrayerMode.HANDS_FREE, false),
        )
        val store = mutablePreferencesOf()
        store.encode(selection)
        assertEquals(selection, store.decode())
    }

    @Test fun migrationPreservesAnExistingSilentSessionAndRejectsInvalidSettings() {
        val store = mutablePreferencesOf(
            stringPreferencesKey("rosary_mode") to PrayerMode.HANDS_FREE.name,
            intPreferencesKey("guide_response_seconds") to -1,
            floatPreferencesKey("guide_speed") to Float.NaN,
            intPreferencesKey("guide_sound") to 10,
            intPreferencesKey("guide_between") to -1,
            intPreferencesKey("guide_gap") to 7,
        )
        assertEquals(GuideOptions(mode = GuideMode.SILENT), store.decode().guide)
    }

    @Test fun legacyAndUnknownValuesUsePerDevotionDefaults() {
        val store = mutablePreferencesOf()
        assertEquals(Preferences(), store.decode())
        store[stringPreferencesKey("rosary_mode")] = "FUTURE"
        store[intPreferencesKey("rosary_seconds")] = -2
        store[intPreferencesKey("chaplet_seconds")] = 121
        assertEquals(Preferences(), store.decode())
    }

    @Test fun savesSeparatePacesAndModesAcrossRestarts() {
        val store = mutablePreferencesOf()
        val selection = Preferences(
            rosary = DevotionOptions(31, PrayerMode.CONTEMPLATIVE, false),
            chaplet = DevotionOptions(6, PrayerMode.HANDS_FREE, true, countOnly = true),
        )
        store.encode(selection)
        assertEquals(selection, store.decode())
    }
}
