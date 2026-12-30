package app.prayerbook.model

import android.content.SharedPreferences
import androidx.test.platform.app.InstrumentationRegistry
import app.prayerbook.data.Preferences
import app.prayerbook.data.RoutineStore
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import java.util.UUID

class RoutineSessionTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "routines-" + UUID.randomUUID()
    private val storage: SharedPreferences get() = context.getSharedPreferences(name, 0)
    private val store = RoutineStore(storage)
    private val catalog = Catalog(context.assets)
    private val english = projectShelves(Language.EN, catalog.load(Language.EN), emptyList())
    private fun RoutineStore.views() = views(english, Preferences())

    @After fun removeTemporaryPreferences() {
        context.deleteSharedPreferences(name)
    }

    @Test fun reloadingKeepsEachBeadAndLanguageButNoIntention() {
        val morning = RoutineSession(store.views().first(), store, null)
        morning.begin(Intention.PERSONAL)
        morning.move(1, 0)
        val evening = RoutineSession(store.views().last(), store, null)
        evening.begin(Intention.HEALING)
        val page = evening.view.items.first().routinePages().indexOfFirst {
            it.first().decade == 3 && it.first().bead == 7
        }
        assertTrue(page > 0)
        evening.move(0, page)
        assertEquals(setOf("position/morning", "position/evening"), storage.all.keys)
        assertFalse(storage.all.toString().contains("HEALING"))
        val restored = RoutineStore(storage)
        val prefs = Preferences(language = Language.FIL)
        val filipino = projectShelves(prefs.language, catalog.load(prefs.language), emptyList())
        val reading = RoutineSession(restored.views(filipino, prefs).last(), restored, null)
        assertNull(reading.intention)
        assertEquals(RoutinePhase.FOCUS, reading.phase)
        assertEquals(page, reading.position.page)
        assertEquals("Dekada 3 · Butil 7", reading.view.progressLabel(Language.FIL, compact = true))
        assertEquals(1, restored.views().first().saved?.step)
    }

    @Test fun aHandoffWaitsForConsentAndFinishingOnlyClearsThisRoutine() {
        val evening = RoutineSession(store.views().last(), store, null)
        assertTrue(storage.all.isEmpty())
        evening.begin(Intention.FAMILY)
        evening.pause()
        assertEquals(RoutinePhase.FOCUS, evening.phase)
        val last = evening.view.items.first().routinePages().lastIndex
        evening.move(0, last)
        evening.pause()
        assertEquals(RoutinePhase.SILENCE, evening.phase)
        assertEquals(last, RoutineStore(storage).views().last().saved?.page)
        evening.returnToPrayer()
        assertEquals(last, evening.position.page)
        evening.pause()
        evening.continueAfterPause(skip = false)
        assertEquals(1, evening.position.step)
        assertEquals(0, evening.position.page)
        evening.move(1, evening.view.items[1].routinePages().lastIndex)
        evening.pause()
        evening.continueAfterPause(skip = true)
        assertEquals(3, evening.position.step)
        evening.finish()
        assertEquals(RoutinePhase.AMEN, evening.phase)
        assertNull(store.views().last().saved)
        assertEquals(Intention.FAMILY, evening.intention)
        evening.repeat()
        assertNull(evening.intention)
        assertEquals(RoutinePhase.OFFERING, evening.phase)
        assertEquals(0, evening.position.step)
        assertTrue(storage.all.isEmpty())
    }

    @Test fun aClearedOfferingAndAnAccidentalFinishLeaveNoPrivateHistory() {
        val view = store.views().first()
        val last = view.items.lastIndex
        val morning = RoutineSession(view, store, last)
        morning.selectIntention(Intention.FAMILY)
        assertEquals(Intention.FAMILY, morning.intention)
        morning.selectIntention(null)
        assertNull(morning.intention)
        assertTrue(storage.all.isEmpty())
        morning.begin(Intention.PERSONAL)
        morning.finish()
        assertTrue(storage.all.isEmpty())
        morning.returnToPrayer()
        assertEquals(RoutinePhase.FOCUS, morning.phase)
        assertEquals(Intention.PERSONAL, morning.intention)
        assertEquals(last, store.views().first().saved?.step)
        assertNull(RoutineSession(store.views().first(), store, null).intention)
        morning.finish()
        assertTrue(storage.all.isEmpty())
    }

    @Test fun editingAndOrderingAreDurableAndOnlyChangingTheSequenceResetsProgress() {
        store.save(Routine("", "Sunday · Linggo", RoutineMoment.MORNING, listOf("our-father", "hail-mary")))
        val view = store.views().last()
        val id = view.routine.id
        assertTrue(id.isNotEmpty())
        RoutineSession(view, store, 1).begin(null)
        val sorted = store.views().map { it.routine.id }.reversed()
        store.reorder(sorted)
        store.save(view.routine.copy(moment = RoutineMoment.EVENING, name = "Family"))
        val after = RoutineStore(storage).views()
        assertEquals(sorted, after.map { it.routine.id })
        assertEquals(1, after.first().saved?.step)
        assertEquals("Family", after.first().routine.name)
        store.save(view.routine.copy(ids = view.routine.ids.reversed()))
        assertNull(RoutineStore(storage).views().first().saved)
        sorted.forEach(store::remove)
        assertTrue(RoutineStore(storage).views().isEmpty())
    }
}
