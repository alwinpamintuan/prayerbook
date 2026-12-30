package app.prayerbook.ui

import app.prayerbook.data.Preferences
import app.prayerbook.model.Page
import app.prayerbook.model.openCalendarRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Observance
import prayerbook.core.PhilippineCalendar
import prayerbook.core.title
import java.time.LocalDate
import java.time.YearMonth

class CalendarDateTest {
    @Test fun browsingNovemberRevealsUndasAndReturningToCurrentMonthSelectsToday() {
        val today = LocalDate.of(2026, 10, 21)
        val november = YearMonth.from(today).plusMonths(1)
        val start = november.browseFrom(today)
        assertEquals(Observance.ALL_SAINTS, PhilippineCalendar.day(start).featured)
        assertEquals(Observance.ALL_SOULS, PhilippineCalendar.upcoming(start).first().featured)
        assertEquals(today, november.minusMonths(1).browseFrom(today))
        assertEquals(LocalDate.of(2027, 1, 1), november.plusMonths(2).browseFrom(today))
    }

    @Test fun backPreservesGridButCalendarActionReplacesItWithTheDateBeingRead() {
        val october = Page.Calendar(LocalDate.of(2026, 10, 21))
        val next = Page.Day(LocalDate.of(2026, 11, 1))
        val stack = mutableListOf<Page>(Page.Tab.TODAY, october)
        stack.openCalendarRoute(next)
        stack.removeAt(stack.lastIndex)
        assertSame(october, stack.last())
        stack.openCalendarRoute(next)
        stack.openCalendarRoute(Page.Seasonal(next.date))
        stack.openCalendarRoute(Page.Calendar(next.date))
        assertEquals(2, stack.size)
        assertEquals(next.date, (stack.last() as Page.Calendar).date)
        // The grid may have moved to another month since it was opened with this same date.
        val oldGrid = stack.last()
        stack.openCalendarRoute(next)
        stack.openCalendarRoute(Page.Calendar(next.date))
        assertNotSame(oldGrid, stack.last())
        assertEquals(2, stack.size)
    }

    @Test fun sundayFirstGridKeepsEveryDayExactlyOnceIncludingLeapDay() {
        val months = mapOf(YearMonth.of(2026, 2) to 4, YearMonth.of(2028, 2) to 5, YearMonth.of(2026, 8) to 6)
        for ((month, rowCount) in months) {
            val weeks = month.calendarWeeks()
            assertEquals(rowCount, weeks.size)
            assertEquals((1..month.lengthOfMonth()).map(month::atDay), weeks.flatten().mapNotNull { it?.date })
            for (week in weeks) week.forEachIndexed { column, day ->
                if (day != null) assertEquals(column, day.date.dayOfWeek.value % 7)
            }
        }
    }

    @Test fun feastAndDayHeadingFollowPrayerLanguage() {
        val date = LocalDate.of(2026, 10, 21)
        val day = PhilippineCalendar.day(date)
        assertEquals("Wednesday, October 21", date.calendarLabel(Language.EN))
        assertEquals("Miyerkules, Oktubre 21", date.calendarLabel(Language.FIL))
        assertEquals("San Pedro Calungsod", day.calendarTitle(Preferences()))
        assertEquals("Feast", day.calendarDetail(Language.EN))
        assertEquals("Kapistahan", day.calendarDetail(Language.FIL))
    }

    @Test fun ordinaryCardUsesSundayChoiceAndSimbangGabiShowsSuggestedPosition() {
        val sunday = PhilippineCalendar.day(LocalDate.of(2026, 12, 13))
        for (language in Language.entries) {
            val prefs = Preferences(language = language)
            assertEquals(Mystery.GLORIOUS.title(language), sunday.calendarTitle(prefs))
            assertEquals(Mystery.JOYFUL.title(language), sunday.calendarTitle(prefs.copy(seasonal = true)))
        }
        val dawn = PhilippineCalendar.day(LocalDate.of(2026, 12, 24))
        assertEquals("Day 9 of 9", dawn.calendarDetail(Language.EN))
        assertEquals("Araw 9 sa 9", dawn.calendarDetail(Language.FIL))
    }
}
