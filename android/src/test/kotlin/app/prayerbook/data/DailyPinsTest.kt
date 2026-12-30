package app.prayerbook.data

import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language

class DailyPinsTest {
    @Test fun olderSettingsUseAutomaticDefaultsAndExplicitSlotsRoundTrip() {
        val store = mutablePreferencesOf(stringPreferencesKey("language") to "FIL")
        val original = store.decode()
        assertEquals(Language.FIL, original.language)
        assertEquals(listOf(null, null, null), original.dailyPins)
        val custom = original.copy(dailyPins = listOf("hail-mary", null, "pack/family.evening/blessing"))
        store.encode(custom)
        assertEquals(custom, store.decode())
        store.encode(original)
        assertEquals(original, store.decode())
        assertFalse(store.asMap().keys.any { it.name.startsWith("daily_pin_") })
    }
}
