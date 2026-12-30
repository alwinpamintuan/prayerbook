package app.prayerbook.ui

import app.prayerbook.data.Preferences
import app.prayerbook.model.*
import app.prayerbook.model.Collection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import prayerbook.core.BookletId
import prayerbook.core.BookletSpec
import prayerbook.core.Language
import prayerbook.core.Prayers
import java.time.LocalDate

class RoutineSuggestionsTest {
    private val prayer = Prayers.familiar(Language.FIL).single { it.id == "our-father" }.let {
        Item(it.id, it.title, Language.FIL, "", 0, it.cues)
    }

    private fun view(moment: RoutineMoment, id: String = moment.name): RoutineView {
        val routine = Routine(id, id, moment, listOf(prayer.id))
        return RoutineView(routine, listOf(prayer), saved = null)
    }

    private val morning = view(RoutineMoment.MORNING)
    private val mercy = view(RoutineMoment.MERCY)
    private val evening = view(RoutineMoment.EVENING)

    @Test fun savedPlacesRespectTheLastKindAndOpenTheExactSavedPrayer() {
        val earlier = morning.copy(saved = RoutinePosition(0, 0, updatedAt = 10))
        val latest = evening.copy(saved = RoutinePosition(0, 0, updatedAt = 20))
        val blocked = latest.copy(items = emptyList(), missing = setOf(prayer.id))
        val mark = BookletMark(BookletSpec(BookletId.JUDE, day = 3), BookletPlace("opening"), 0, 1)
        val book = SavedBooklet(mark, null, null, "San Judas Tadeo · Araw 3 · Panimulang panalangin")
        val books = mutableListOf<SavedBooklet>()
        val routines = mutableListOf<RoutineView>()
        fun rows(routineFirst: Boolean) = todayPlaces(listOf(book), listOf(earlier, mercy, blocked, latest),
            Language.FIL, routineFirst, { books.add(it) }, { routines.add(it) })

        val recentBook = rows(false)
        assertEquals(3, recentBook.size)
        assertEquals("San Judas Tadeo · Araw 3", recentBook.first().title)
        assertEquals("Panimulang panalangin", recentBook.first().detail)
        val recentRoutine = rows(true)
        assertTrue(books.isEmpty() && routines.isEmpty())
        recentBook.first().open()
        recentRoutine.first().open()
        assertSame(book, books.single())
        assertSame(latest, routines.single())
        assertEquals(recentBook.first().key, recentRoutine.last().key)
    }

    @Test fun mysteryHeadingUsesTheBrowsedDateWithoutCallingItToday() {
        val day = LocalDate.of(2026, 10, 21)
        assertEquals("Today · Wednesday", mysteryHeading(day, day, Language.EN))
        assertEquals("For Thursday, Oct 22", mysteryHeading(day.plusDays(1), day, Language.EN))
        assertTrue(mysteryHeading(day, day, Language.FIL).startsWith("Ngayon · "))
        assertTrue(mysteryHeading(day.plusDays(1), day, Language.FIL).startsWith("Para sa "))
    }

    @Test fun localHourSelectsTheTimeSlotRegardlessOfListOrder() {
        val views = listOf(evening, morning, mercy)
        for (hour in 0..13) assertSame("Hour $hour", morning, routineSuggestions(views, hour).single())
        for (hour in 14..16) assertSame("Hour $hour", mercy, routineSuggestions(views, hour).single())
        for (hour in 17..23) assertSame("Hour $hour", evening, routineSuggestions(views, hour).single())
    }

    @Test fun personalOrderBreaksTiesAndSuppliesTheFallbackForADeletedSlot() {
        val custom = view(RoutineMoment.MORNING, "family")
        assertSame(custom, routineSuggestions(listOf(evening, custom, morning), 8).single())
        assertSame(morning, routineSuggestions(listOf(evening, morning, custom), 8).single())
        assertSame(evening, routineSuggestions(listOf(evening, custom), 15).single())
    }

    @Test fun latestAvailableInterruptionOutranksTimeOfDayAndListOrder() {
        val earlier = morning.copy(saved = RoutinePosition(0, 0, updatedAt = 10))
        val latest = evening.copy(saved = RoutinePosition(0, 0, updatedAt = 20))
        val views = listOf(earlier, mercy, latest)
        assertEquals(listOf(latest, earlier), routineSuggestions(views, 8))
        assertEquals(listOf(latest, mercy), routineSuggestions(views.reversed(), 15))
        assertEquals(listOf(latest), routineSuggestions(views, 21))
        assertEquals(listOf(latest), routineSuggestions(listOf(latest, earlier), 15))
    }

    @Test fun missingPrayersAndAnEmptyListNeverOfferAnUnusableShortcut() {
        val missing = morning.copy(items = emptyList(), missing = setOf(prayer.id))
        assertSame(mercy, routineSuggestions(listOf(missing, mercy), 8).single())
        assertTrue(routineSuggestions(listOf(missing), 8).isEmpty())
        assertTrue(routineSuggestions(emptyList(), 8).isEmpty())
    }

    @Test fun resumeNamesTheMysteriesAndTheLitanyInBothLanguages() {
        val monday = LocalDate.of(2026, 12, 28)
        val routine = starterRoutines.single { it.id == "evening" }
        for (language in Language.entries) {
            val entries = Prayers.all(language).map { Item(it.id, it.title, language, "", 0, it.cues) }
            val shelves = projectShelves(language, mapOf(Collection.FAMILIAR to entries), emptyList())
            val choices = routineChoices(shelves, Preferences(language = language), monday)
            val view = routine.resolve(choices, null)
            val rosary = view.items.first()
            val bead = rosary.routinePages().indexOfFirst { it.first().decade == 2 && it.first().bead == 6 }
            val place = language.pick("Decade 2 · Bead 6", "Dekada 2 · Butil 6")
            val saved = view.copy(saved = RoutinePosition(0, bead))
            assertEquals("${rosary.title} · $place", saved.savedPrayerLabel(language))
            val litany = view.copy(saved = RoutinePosition(1, 0))
            val invocation = language.pick("1 of 67", "1 sa 67")
            assertEquals("${view.items[1].title} · $invocation", litany.savedPrayerLabel(language))
            val updated = litany.copy(revised = true)
            assertTrue(updated.savedPrayerLabel(language)!!.contains(language.pick("Updated", "Binago")))
        }
    }
}
