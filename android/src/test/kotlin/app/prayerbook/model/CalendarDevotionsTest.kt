package app.prayerbook.model

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.NovenaPlan
import java.time.LocalDate

class CalendarDevotionsTest {
    private val feast = LocalDate.of(2026, 10, 21)
    private fun library(language: Language) = projectShelves(language, emptyMap(), emptyList())

    @Test fun homeDatesNeverAdvanceProgress() {
        for (language in Language.entries) {
            val shelves = library(language)
            val fresh = calendarNovenas(feast, shelves, emptySet(), emptyList())
            assertEquals(NovenaPlan.entries.size, fresh.size)
            assertEquals(NovenaPlan.JUDE, fresh.first().window.plan)
            assertEquals(3, fresh.first().window.dayOn(feast))
            assertTrue(fresh.all { !it.active && it.part.number == 1 && it.intention().isNotBlank() })
            assertTrue(fresh.none { it.resumable })
            for (plan in fresh) {
                val meditation = plan.item.calendarPreview().meditation
                assertTrue(meditation.isNotBlank() && plan.item.cues.any { meditation in it.text })
            }
            val completed = setOf(Series.JUDE.part(1).key, Series.JUDE.part(2).key)
            val november = calendarNovenas(feast.plusMonths(1), shelves, completed, emptyList())
            val inProgress = november.single { it.active }
            assertSame(inProgress, november.first())
            assertEquals(Series.JUDE.part(3), inProgress.part)
            assertFalse(inProgress.resumable)
            assertEquals(language.pick("For those living with illness", "Para sa mga may karamdaman"), inProgress.intention())
            assertEquals(NovenaPlan.SIMBANG_GABI, november[1].window.plan)
        }
    }

    @Test fun interruptedDayTakesPriorityOnlyOnTheSameLiveEdition() {
        val en = library(Language.EN)
        val fil = library(Language.FIL)
        val fifth = en.novenaItems(NovenaPlan.JOSEPH)[4]
        val spec = requireNotNull(fifth.bookletSpec())
        val section = spec.sections(fifth.language, fifth).first { it.id == "day" }
        val mark = BookletMark(spec, BookletPlace(section.id), fifth.revision, section.pages.size)
        val completed = setOf(Series.JUDE.part(1).key)
        val current = calendarNovenas(feast, fil, completed, listOf(mark))
        assertEquals(Series.JOSEPH.part(5), current.first().part)
        assertSame(mark, current.first().saved)
        assertTrue(current.first().resumable)
        assertEquals(Series.JUDE.part(2), current[1].part)
        val stale = calendarNovenas(feast, fil, completed, listOf(mark.copy(revision = mark.revision + 1)))
        assertEquals(Series.JUDE.part(2), stale.single { it.active }.part)
        val linked = en.novenaItems(NovenaPlan.MERCY)[3]
        val latest = calendarNovenas(feast, en, completed, listOf(mark), linked.id) { it == linked }
        assertEquals(linked, latest.first().item)
        assertTrue(latest.first().resumable)
    }

    @Test fun lookingAheadKeepsThePreviousDayAndPartInBothLanguages() {
        val completed = setOf(Series.JUDE.part(1).key, Series.JUDE.part(2).key)
        val third = library(Language.EN).novenaItems(NovenaPlan.JUDE)[2]
        val spec = requireNotNull(third.bookletSpec())
        val section = spec.sections(third.language, third).first { it.id == "day" }
        val mark = BookletMark(spec, BookletPlace(section.id), third.revision, section.pages.size)
        for (language in Language.entries) {
            val shelves = library(language)
            val tomorrow = feast.plusDays(1)
            val plan = calendarNovenas(tomorrow, shelves, completed, listOf(mark)).first()
            val day = requireNotNull(plan.window.dayOn(tomorrow))
            val suggestion = shelves.novenaItems(plan.window.plan).single { it.part?.number == day }
            assertEquals(Series.JUDE.part(4), suggestion.part)
            assertTrue(shelves.isCalendarNovena(suggestion))
            assertNotEquals(plan.intention(), suggestion.calendarPreview().intention)
            assertEquals(Series.JUDE.part(3), plan.part)
            assertSame(mark, plan.saved)
            assertTrue(plan.resumable)
        }
    }

    @Test fun unavailableDaysDisappearAndFinishingDoesNotRestartTheSeries() {
        val days = library(Language.EN).novenaItems(NovenaPlan.JUDE)
        val partial = Shelf(NOVENAS, NOVENAS, 0, listOf(days[3], days[4].copy(media = "recording")))
        val keys = mutableSetOf(Series.JUDE.part(1).key)
        val active = calendarNovenas(feast, listOf(partial), keys, emptyList()).single()
        assertTrue(active.active)
        assertEquals(4, active.part.number)
        keys.add(active.part.key)
        assertFalse(calendarNovenas(feast, listOf(partial), keys, emptyList()).single().active)
        assertFalse(listOf(partial).isCalendarNovena(days[4]))
        assertTrue(listOf(partial).isCalendarNovena(days[3]))
        assertEquals(2, keys.size)
        assertTrue(calendarNovenas(feast, emptyList(), keys, emptyList()).isEmpty())
    }

    @Test fun seasonalSelectionsUseRealLocalTextsAndRespectTheAdventBoundary() {
        val selections = mapOf(
            "2026-02-02" to SeasonalFocus.DAILY,
            "2026-04-03" to SeasonalFocus.LENT,
            "2026-04-05" to SeasonalFocus.EASTER,
            "2026-05-01" to SeasonalFocus.MARIAN,
            "2026-10-21" to SeasonalFocus.ROSARY,
            "2026-11-28" to SeasonalFocus.DEPARTED,
            "2026-11-29" to SeasonalFocus.ADVENT,
            "2026-12-25" to SeasonalFocus.CHRISTMAS,
        )
        val english = library(Language.EN)
        val filipino = library(Language.FIL)
        for ((day, expected) in selections) {
            val focus = LocalDate.parse(day).seasonalFocus()
            assertEquals(expected, focus)
            val ids = focus.readings(english).map { it.id }
            assertEquals(ids, focus.readings(filipino).map { it.id })
            if (!focus.isMarian) assertTrue(ids.isNotEmpty())
            assertTrue(focus.readings(emptyList()).isEmpty())
        }
        assertEquals(4, SeasonalFocus.ADVENT.readings(english).size)
    }
}
