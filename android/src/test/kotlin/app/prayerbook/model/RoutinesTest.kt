package app.prayerbook.model

import app.prayerbook.data.Preferences
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers
import prayerbook.pack.Guide
import java.time.LocalDate

class RoutinesTest {
    private val monday = LocalDate.of(2026, 12, 28)
    private val evening = starterRoutines.single { it.id == "evening" }

    private fun catalog(language: Language, day: LocalDate = monday, seasonal: Boolean = false): Map<String, Item> {
        val readings = Prayers.all(language).map { Item(it.id, it.title, language, "", 0, it.cues) }
        val shelves = projectShelves(language, mapOf(Collection.FAMILIAR to readings), emptyList())
        return routineChoices(shelves, Preferences(language = language, seasonal = seasonal), day)
    }

    @Test fun bothEditionsResolveEveryStarterPrayerAndEveryMystery() {
        for (language in Language.entries) {
            val choices = catalog(language)
            for (routine in starterRoutines) {
                val view = routine.resolve(choices, null)
                assertTrue(view.missing.toString(), view.available)
                assertTrue(view.items.all { it.language == language && it.routinePages().isNotEmpty() })
                assertNotEquals(routine.title(Language.EN), routine.title(Language.FIL))
            }
            for (seasonal in listOf(true, false)) for (i in 0L..6L) {
                val date = monday.plusDays(i)
                val current = catalog(language, date, seasonal)
                assertEquals(Prayers.rosary(Prayers.today(date, seasonal), language).id, current.getValue(DAILY_ROSARY).id)
            }
        }
    }

    @Test fun resumeKeepsTheOriginalMysteriesAndBeadAfterMidnightAndChangingLanguage() {
        val fresh = evening.resolve(catalog(Language.EN), null)
        val pages = fresh.items.first().routinePages()
        val page = pages.indexOfFirst { it.first().decade == 2 && it.first().bead == 6 }
        val bookmark = fresh.mark(RoutinePosition(0, page), pages.size)
        val tomorrow = catalog(Language.FIL, monday.plusDays(1))
        val returning = evening.resolve(tomorrow, bookmark)
        assertEquals(Prayers.rosary(Mystery.JOYFUL, Language.FIL).id, returning.items.first().id)
        assertEquals("Dekada 2 · Butil 6 sa 10", returning.progressLabel(Language.FIL))
        assertEquals("Dekada 2 · Butil 6", returning.progressLabel(Language.FIL, compact = true))
        assertEquals("rosary-sorrowful", evening.resolve(tomorrow, null).items.first().id)
    }

    @Test fun reprojectOnlyValidPositionsAndKeepRetiredKeysForRepair() {
        val catalog = catalog(Language.EN)
        val current = evening.resolve(catalog, null)
        val litany = current.items[1]
        val mark = current.mark(RoutinePosition(1, 63), litany.routinePages().size)
        assertEquals(63, evening.resolve(catalog(Language.FIL), mark).saved?.page)
        val revised = catalog + (litany.id to litany.copy(revision = litany.revision + 1))
        assertEquals(0, evening.resolve(revised, mark).saved?.page)
        assertEquals(0, evening.resolve(catalog, mark.copy(pageCount = 4)).saved?.page)
        val missing = evening.resolve(catalog - litany.id, mark)
        assertFalse(missing.available)
        assertEquals(setOf(litany.id), missing.missing)
        assertNull(missing.saved)
        assertNull(evening.resolve(catalog, mark.copy(prayerId = "unknown")).saved)
    }

    @Test fun repairKeepsSlotOrderAndProtectsTheBookmarkWithoutRevealingPrivateTitles() {
        val choices = catalog(Language.EN)
        val routine = evening.copy(ids = listOf("our-father", "hail-mary", "chaplet", "guardian-angel"))
        val current = routine.resolve(choices, null)
        val mark = current.mark(RoutinePosition(1, 0), current.items[1].routinePages().size)
        val changed = current.items.dropLast(1).map { item ->
            if (item.id == mark.prayerId) item.copy(title = "Private title", guide = Guide(privateReading = true))
            else item
        }
        val visible = routineChoices(listOf(Shelf("test", "", 0, changed)), Preferences(), monday)
        val view = routine.resolve(visible, mark)
        assertFalse(view.available)
        assertTrue(view.hasBookmark)
        assertNull(view.saved)
        assertEquals(listOf("our-father", null, "chaplet", null), view.orderedPrayers().map { it?.id })
        assertFalse(view.items.any { it.title == "Private title" })
        assertFalse(routine.resolve(visible, null).hasBookmark)
        assertEquals(mark.position, routine.resolve(choices, mark).saved)
    }

    @Test fun onlyAnIncompatibleReadingExplainsTheRestartAndCompactPositionsUseBothLanguages() {
        val original = catalog(Language.EN)
        val view = evening.resolve(original, null)
        val pageCount = view.items[1].routinePages().size
        val mark = view.mark(RoutinePosition(1, 15), pageCount)
        val current = evening.resolve(original, mark)
        assertFalse(current.revised)
        assertEquals("16 of $pageCount", current.progressLabel(Language.EN, compact = true))
        assertEquals("16 sa $pageCount", current.progressLabel(Language.FIL, compact = true))
        for (changed in listOf(mark.copy(revision = mark.revision + 1), mark.copy(pageCount = pageCount - 1))) {
            val updated = evening.resolve(original, changed)
            assertTrue(updated.revised)
            assertTrue(updated.progressLabel(Language.EN).startsWith("Updated"))
            assertTrue(updated.progressLabel(Language.FIL).startsWith("Binago"))
            assertEquals("16 of $pageCount", updated.progressLabel(Language.EN, compact = true, position = mark.position))
            assertEquals(0, updated.saved?.page)
            assertFalse(evening.resolve(original, updated.mark(updated.saved!!, pageCount)).revised)
        }
        val opening = view.items.first().routinePages().indexOfFirst { it.first().bead == 2 }
        val step = RoutinePosition(0, opening)
        assertEquals("Opening · Bead 2", current.progressLabel(Language.EN, compact = true, position = step))
        assertEquals("Simula · Butil 2", current.progressLabel(Language.FIL, compact = true, position = step))
    }

    @Test fun rejectPrivateGuidesLinksSeriesAndEntriesWithoutWords() {
        val source = catalog(Language.EN).getValue("our-father")
        val entries = listOf(source, source.copy(id = "private", guide = Guide(privateReading = true)),
            source.copy(id = "video", youtube = "link"), source.copy(id = "recording", cues = emptyList()),
            source.copy(id = "novena-1"))
        assertEquals(setOf(source.id), routineChoices(listOf(Shelf("test", "", 0, entries)), Preferences(), monday).keys)
    }
}
