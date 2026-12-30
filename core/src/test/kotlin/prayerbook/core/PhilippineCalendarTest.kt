package prayerbook.core

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language.EN
import prayerbook.core.Language.FIL
import prayerbook.core.Observance.*
import java.time.LocalDate

class PhilippineCalendarTest {
    private fun day(iso: String) = PhilippineCalendar.day(LocalDate.parse(iso))

    private fun expect(iso: String, vararg events: Observance) {
        assertEquals(iso, events.toList(), day(iso).events)
    }

    @Test fun approvedStudyUsesThePhilippineFeastAndKeepsTheWednesdayRosary() {
        val date = day("2026-10-21")
        assertEquals(PEDRO_CALUNGSOD, date.featured)
        assertEquals("San Pedro Calungsod", date.featured?.title(FIL))
        assertEquals("Kapistahan", date.featured?.rank(FIL))
        assertEquals("Week 29 in Ordinary Time", date.seasonLabel(EN))
        assertEquals("Ika-29 na linggo sa Karaniwang Panahon", date.seasonLabel(FIL))
        assertEquals(Mystery.GLORIOUS, Prayers.today(date.date))
        assertEquals(listOf(SIMON_AND_JUDE, ALL_SAINTS), PhilippineCalendar.upcoming(date.date).map { it.featured })
        assertEquals(listOf(2, 3, 7, 18, 21, 28),
            (1..31).filter { PhilippineCalendar.day(date.date.withDayOfMonth(it)).featured != null })
        expect("2026-09-08", NATIVITY_OF_MARY)
        expect("2026-09-28", LORENZO_RUIZ)
        expect("2026-10-07", OUR_LADY_OF_THE_ROSARY)
        expect("2026-10-18", MISSION_SUNDAY)
        expect("2026-11-02", ALL_SOULS)
        expect("2026-12-08", IMMACULATE_CONCEPTION)
    }

    @Test fun easterMovesTheTriduumSundayCelebrationsAndFirstFridayCanCoincide() {
        expect("2026-02-18", ASH_WEDNESDAY)
        expect("2026-03-29", PALM_SUNDAY)
        expect("2026-04-02", HOLY_THURSDAY)
        expect("2026-04-03", GOOD_FRIDAY, FIRST_FRIDAY)
        expect("2026-04-04", HOLY_SATURDAY, FIRST_SATURDAY)
        expect("2026-04-05", EASTER)
        expect("2026-04-12", DIVINE_MERCY)
        expect("2026-05-17", ASCENSION)
        expect("2026-05-24", PENTECOST)
        expect("2026-05-31", TRINITY)
        expect("2026-06-07", CORPUS_CHRISTI)
        expect("2026-06-12", SACRED_HEART)
        expect("2027-03-28", EASTER)
        assertEquals(Season.LENT, day("2026-04-01").season)
        assertEquals(Season.TRIDUUM, day("2026-04-02").season)
        assertEquals(Season.EASTER, day("2026-04-05").season)
        assertEquals(Season.EASTER, day("2026-05-24").season)
        assertEquals(8, day("2026-05-25").ordinaryWeek)
    }

    @Test fun seasonalBoundariesIncludeTheMondayBaptismAndShortFourthWeekOfAdvent() {
        expect("2026-11-22", CHRIST_THE_KING)
        assertEquals(34, day("2026-11-28").ordinaryWeek)
        expect("2026-11-29", ADVENT)
        assertEquals(1, day("2026-11-30").adventWeek)
        assertEquals(4, day("2026-12-24").adventWeek)
        assertEquals(4, day("2023-12-24").adventWeek)
        assertNull(day("2023-12-25").adventWeek)
        expect("2026-12-25", CHRISTMAS)
        expect("2026-12-27", HOLY_FAMILY)
        expect("2022-12-30", HOLY_FAMILY)
        expect("2024-01-07", EPIPHANY)
        expect("2024-01-08", BAPTISM)
        expect("2023-01-09", BAPTISM, NAZARENE)
        assertEquals(Season.CHRISTMAS, day("2024-01-08").season)
        assertEquals(1, day("2024-01-09").ordinaryWeek)
        assertEquals(2, day("2024-01-14").ordinaryWeek)
        expect("2027-01-01", MOTHER_OF_GOD, FIRST_FRIDAY)
        expect("2027-01-03", EPIPHANY)
        expect("2027-01-09", NAZARENE)
        expect("2027-01-10", BAPTISM)
        expect("2027-01-17", SANTO_NINO)
    }

    @Test fun higherRankedDaysOmitFeastsOrMoveSolemnities() {
        expect("2029-10-21", MISSION_SUNDAY)
        expect("2027-10-24", MISSION_SUNDAY)
        expect("2025-09-28")
        expect("2025-11-02", ALL_SOULS)
        expect("2024-12-08")
        expect("2024-12-09", IMMACULATE_CONCEPTION)
        expect("2024-03-25")
        expect("2024-04-08", ANNUNCIATION)
        expect("2008-03-15", JOSEPH)
        expect("2023-03-20", JOSEPH)
        expect("2023-03-19")
        expect("2012-03-26", ANNUNCIATION)
    }

    @Test fun suggestedDatesAreInclusiveAndRollForwardIndividually() {
        val sample = LocalDate.parse("2026-10-21")
        val plans = PhilippineCalendar.novenas(sample)
        assertEquals(listOf(NovenaPlan.JUDE, NovenaPlan.SIMBANG_GABI, NovenaPlan.SANTO_NINO,
            NovenaPlan.JOSEPH, NovenaPlan.MERCY), plans.map { it.plan })
        assertEquals(listOf("2026-10-19", "2026-12-16", "2027-01-07", "2027-03-10", "2027-03-26"),
            plans.map { it.start.toString() })
        assertEquals(3, plans.first().dayOn(sample))
        for (window in plans) {
            assertNull(window.dayOn(window.start.minusDays(1)))
            assertNull(window.dayOn(window.end.plusDays(1)))
            assertEquals(window, PhilippineCalendar.novenas(window.end).single { it.plan == window.plan })
            val next = PhilippineCalendar.novenas(window.end.plusDays(1)).single { it.plan == window.plan }
            assertEquals(window.start.year + 1, next.start.year)
            for (i in 1..9) assertEquals(i, window.dayOn(window.start.plusDays(i - 1L)))
        }
    }

    @Test fun simbangGabiHasNineDatesAndOnlyOneUpcomingInvitation() {
        for (i in 1..9) {
            val day = day("2026-12-${15 + i}")
            assertEquals(SIMBANG_GABI, day.featured)
            assertEquals(i, day.simbangGabiDay)
        }
        val upcoming = PhilippineCalendar.upcoming(LocalDate.parse("2026-12-15"), 4)
        assertEquals(listOf(SIMBANG_GABI, CHRISTMAS, HOLY_FAMILY, MOTHER_OF_GOD), upcoming.map { it.featured })
        assertEquals(LocalDate.parse("2027-01-01"), upcoming.last().date)
        assertNull(day("2026-12-25").simbangGabiDay)
    }

    @Test fun everyFeatureIsReachableWithBothLanguages() {
        val seen = mutableSetOf<Observance>()
        for (year in 2024..2030) {
            var date = LocalDate.of(year, 1, 1)
            while (date.year == year) {
                val day = PhilippineCalendar.day(date)
                seen.addAll(day.events)
                assertEquals(day.season == Season.ADVENT, day.adventWeek in 1..4)
                assertEquals(day.season == Season.ORDINARY, day.ordinaryWeek in 1..34)
                date = date.plusDays(1)
            }
        }
        assertEquals(Observance.entries.toSet(), seen)
        for (lang in Language.entries) {
            assertTrue(seen.all { it.title(lang).isNotBlank() && it.rank(lang).isNotBlank() })
            assertTrue(NovenaPlan.entries.all { it.title(lang).isNotBlank() })
        }
    }
}
