package app.prayerbook.data

import androidx.datastore.preferences.core.*
import org.junit.Assert.assertEquals
import org.junit.Test

class DevotionSettingsTest {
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
