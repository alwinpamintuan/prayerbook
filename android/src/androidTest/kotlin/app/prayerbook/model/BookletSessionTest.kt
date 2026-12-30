package app.prayerbook.model

import androidx.test.platform.app.InstrumentationRegistry
import app.prayerbook.data.BookletStore
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.*
import java.util.UUID

class BookletSessionTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "booklets-" + UUID.randomUUID()
    private val storage get() = context.getSharedPreferences(name, 0)
    private val catalog = Catalog(context.assets)
    private fun shelf(language: Language) =
        projectShelves(language, catalog.load(language), emptyList()).single { it.id == DEPARTED }

    private fun BookletStore.latest(shelf: Shelf) =
        savedBooklets(listOf(shelf), shelf.items.first().language, all()).firstOrNull()?.mark

    @After fun clean() { context.deleteSharedPreferences(name) }

    @Test fun resumeRestoresTheBeadAndDismissedChoicesNeverOverwriteIt() {
        val shelf = shelf(Language.EN)
        val spec = BookletSpec(BookletId.UNDAS, mystery = Mystery.JOYFUL, includeLitany = false)
        val source = requireNotNull(shelf.sourceFor(spec))
        val store = BookletStore(storage)
        val section = spec.sections(Language.EN, source).single { it.kind == BookletKind.ROSARY }
        val bead = section.pages.indexOfFirst { it.first().decade == 4 && it.first().bead == 8 }
        val reading = BookletSession(spec, store, source)
        assertEquals(BookletPhase.CHOOSE, reading.phase)
        assertNull(store.latest(shelf))
        reading.go(section, bead)
        val fil = shelf(Language.FIL)
        val reloaded = BookletStore(storage)
        val mark = requireNotNull(reloaded.latest(fil))
        val translated = spec.sections(Language.FIL, fil.sourceFor(spec))
        assertTrue(mark.label(Language.FIL, translated).contains("Butil 8"))
        assertEquals(setOf("places"), storage.all.keys)
        assertFalse(storage.all.values.toString().contains("Hail Mary"))
        val again = BookletSession(BookletSpec(BookletId.UNDAS), reloaded, fil.sourceFor(spec))
        assertEquals(mark, again.previous)
        again.resolvePrevious(true)
        assertEquals(BookletPhase.READ, again.phase)
        assertEquals(spec, again.spec)
        assertEquals(mark.place, again.place)
        assertNull(store.latest(fil.copy(items = fil.items.map { it.copy(revision = it.revision + 1) })))
    }

    @Test fun leavingTheRosaryRetainsItsExactBeadOnlyWithinThatVisit() {
        val shelf = shelf(Language.EN)
        val spec = BookletSpec(BookletId.UNDAS, UndasMode.FULL)
        val source = shelf.sourceFor(spec)
        val sections = spec.sections(Language.EN, source)
        val rosary = sections.single { it.kind == BookletKind.ROSARY }
        val litany = sections.first { it.kind == BookletKind.LITANY }
        val bead = rosary.pages.indexOfFirst { it.first().decade == 2 && it.first().bead == 7 }
        val store = BookletStore(storage)
        val session = BookletSession(spec, store, source)
        session.go(rosary, bead)
        val bookmark = requireNotNull(store.latest(shelf))
        val resumed = BookletSession(spec, store, source, bookmark)
        resumed.go(litany, 1)
        assertEquals(BookletPlace(rosary.id, bead), resumed.rosaryPlace)
        assertEquals(BookletPlace(litany.id, 1), store.latest(shelf)?.place)
        val fil = shelf(Language.FIL)
        val translated = spec.sections(Language.FIL, fil.sourceFor(spec)).single { it.id == rosary.id }
        val target = requireNotNull(resumed.rosaryPlace)
        resumed.go(translated, target.page)
        assertEquals(7, translated.pages[requireNotNull(resumed.place).page].first().bead)
        resumed.finish()
        assertNull(resumed.rosaryPlace)
        assertNull(store.latest(shelf))
    }

    @Test fun completingAnotherBookletRevealsTheEarlierPlace() {
        val shelf = shelf(Language.EN)
        val store = BookletStore(storage)
        val reading = BookletSpec(BookletId.UNDAS, UndasMode.FAMILY)
        val first = BookletSession(reading, store, shelf.sourceFor(reading))
        first.go(reading.sections(Language.EN, first.source).first { it.id == "psalm" }, 2)
        val litany = BookletSpec(BookletId.LITANY)
        val second = BookletSession(litany, store, null)
        second.go(litany.sections(Language.EN, null).first(), 3)
        assertEquals(litany, BookletStore(storage).latest(shelf)?.spec)
        second.finish()
        assertEquals(BookletPhase.AMEN, second.phase)
        assertEquals(BookletPlace("psalm", 2), BookletStore(storage).latest(shelf)?.place)
    }

    @Test fun inspectingAnotherVisitAndPreviewingAnAnniversaryPreserveEveryPlace() {
        val shelf = shelf(Language.EN)
        val store = BookletStore(storage)
        val spec = BookletSpec(BookletId.UNDAS, UndasMode.FAMILY)
        val current = BookletSession(spec, store, shelf.sourceFor(spec))
        current.go(spec.sections(Language.EN, current.source).first { it.id == "psalm" }, 2)
        val place = current.place
        current.inspectOutline()
        current.configure(spec.copy(mode = UndasMode.FULL))
        assertEquals(BookletPhase.CHOOSE, current.phase)
        assertEquals(spec, store.latest(shelf)?.spec)
        current.returnToPrayer()
        assertEquals(spec, current.spec)
        assertEquals(place, current.place)
        assertEquals(BookletPhase.READ, current.phase)
        val pasiyam = BookletSpec(BookletId.PASIYAM, day = 2)
        val second = BookletSession(pasiyam, store, shelf.sourceFor(pasiyam))
        second.go(pasiyam.sections(Language.EN, second.source).single { it.id == "pasiyam-2" })
        val anniversary = BookletSpec(BookletId.ANNIVERSARY)
        val preview = BookletSession(anniversary, store, shelf.sourceFor(anniversary))
        assertEquals(BookletPhase.CHOOSE, preview.phase)
        val fil = savedBooklets(listOf(shelf(Language.FIL)), Language.FIL, BookletStore(storage).all())
        assertEquals(listOf(pasiyam, spec), fil.map { it.mark.spec })
        assertTrue(fil.first().detail.contains("Araw 2"))
        assertTrue(fil.last().detail.contains("pamilya"))
        store.restartNovena(BookletId.PASIYAM)
        assertEquals(place, BookletStore(storage).latest(shelf)?.place)
    }

    @Test fun allThirteenCatalogEntriesHaveBilingualBookletsAndTheOriginalDayKeys() {
        for (language in Language.entries) {
            val shelf = shelf(language)
            assertEquals(13, shelf.items.size)
            for (item in shelf.items) {
                val spec = requireNotNull(item.departedSpec()) { item.id }
                assertEquals(item, shelf.sourceFor(spec))
                val sections = spec.sections(language, item)
                if (spec.id == BookletId.PASIYAM) {
                    assertEquals(spec.day, item.part?.number)
                    assertTrue(sections.any { it.id == "pasiyam-" + spec.day })
                }
                if (spec.id == BookletId.WAKE) assertEquals(9, sections.first().pages.size)
            }
        }
    }
}
