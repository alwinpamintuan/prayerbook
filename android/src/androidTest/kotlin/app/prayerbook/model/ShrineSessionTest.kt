package app.prayerbook.model

import androidx.test.platform.app.InstrumentationRegistry
import app.prayerbook.data.BookletStore
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.*
import java.util.UUID

class ShrineSessionTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "shrines-" + UUID.randomUUID()
    private val preferences get() = context.getSharedPreferences(name, 0)
    private val catalog = Catalog(context.assets)

    private fun shelves(lang: Language) = projectShelves(lang, catalog.load(lang), emptyList())
    private fun library(lang: Language): ShrineLibrary {
        val all = shelves(lang)
        return ShrineLibrary(all.single { it.id == SHRINES }, all)
    }

    @After fun clean() { context.deleteSharedPreferences(name) }

    @Test fun firstSaturdayRestoresTheChosenMysteryAndBeadWithoutChangingUndas() {
        val store = BookletStore(preferences)
        val en = library(Language.EN)
        val spec = BookletSpec(BookletId.FIRST_SATURDAY)
        val session = BookletSession(spec, store, requireNotNull(en.source(spec)))
        assertEquals(BookletPhase.CHOOSE, session.phase)
        session.configure(spec.copy(mystery = Mystery.LUMINOUS))
        assertTrue(preferences.all.isEmpty())
        val rosary = session.spec.sections(Language.EN, session.source).single { it.kind == BookletKind.ROSARY }
        val page = rosary.pages.indexOfFirst { it.first().decade == 3 && it.first().bead == 9 }
        session.go(rosary, page)
        val departed = shelves(Language.FIL).first { it.id == DEPARTED }
        val undas = BookletSpec(BookletId.UNDAS)
        val separate = BookletSession(undas, store, departed.sourceFor(undas))
        separate.go(undas.sections(Language.FIL, separate.source).first())
        val restored = BookletStore(preferences)
        val fil = library(Language.FIL)
        val mark = requireNotNull(restored.all().firstOrNull(fil::available))
        assertEquals(Mystery.LUMINOUS, mark.spec.mystery)
        assertEquals(undas, savedBooklets(listOf(departed), Language.FIL, restored.all()).firstOrNull()?.mark?.spec)
        val source = requireNotNull(fil.source(spec))
        val translated = mark.spec.sections(Language.FIL, source)
        assertTrue(mark.matches(translated, source.revision))
        assertTrue(mark.label(Language.FIL, translated).contains("Butil 9"))
        val resumed = BookletSession(spec, restored, source)
        resumed.resolvePrevious(true)
        assertEquals(session.place, resumed.place)
        assertEquals(session.spec, resumed.spec)
        resumed.finish()
        assertNull(restored.all().firstOrNull(fil::available))
        assertEquals(undas, savedBooklets(listOf(departed), Language.FIL, restored.all()).firstOrNull()?.mark?.spec)
    }

    @Test fun restartingANovenaRemovesOnlyThatSeriesAndPreservesTheLitany() {
        val store = BookletStore(preferences)
        val library = library(Language.EN)
        val friday = BookletSpec(BookletId.FIRST_FRIDAY)
        val source = requireNotNull(library.source(friday))
        val linked = requireNotNull(library.linked(friday))
        val session = BookletSession(friday, store, source, litany = linked)
        val litany = friday.sections(Language.EN, source, linked).first { it.kind == BookletKind.LITANY }
        session.go(litany, 3)
        val days = listOf(BookletSpec(BookletId.JUDE, day = 3), BookletSpec(BookletId.JOSEPH, day = 4),
            BookletSpec(BookletId.JOSEPH, day = 7))
        for (spec in days) {
            val day = requireNotNull(library.source(spec))
            val active = BookletSession(spec, store, day)
            assertEquals(BookletPhase.READ, active.phase)
            active.go(spec.sections(Language.EN, day).single { it.id == "day" })
        }
        assertEquals(days.last(), store.all().firstOrNull(library::available)?.spec)
        store.restartNovena(BookletId.JOSEPH)
        val restored = BookletStore(preferences)
        days.drop(1).forEach { assertNull(restored.previous(it)) }
        assertEquals(days.first(), restored.all().firstOrNull(library::available)?.spec)
        val mark = requireNotNull(restored.previous(friday))
        assertEquals(BookletPlace(litany.id, 3), mark.place)
        assertEquals(linked.revision, mark.litanyRevision)
        assertEquals(setOf("places"), preferences.all.keys)
    }
}
