package prayerbook.core

import org.junit.Assert.assertEquals
import org.junit.Test
import prayerbook.pack.Rhythm
import prayerbook.pack.Rhythm.*
import java.time.LocalDate

class PrayerCalendarTest {
    private fun expect(date: String, vararg extra: Rhythm) {
        val calendar = PrayerCalendar(LocalDate.parse(date))
        assertEquals(date, setOf(DAILY, *extra), Rhythm.entries.filter(calendar::matches).toSet())
    }

    @Test fun seasonsFollowEasterAndMayCoincideWithWeeklyDevotions() {
        expect("2026-03-29", HOLY_WEEK)
        expect("2026-04-03", GOOD_FRIDAY, HOLY_WEEK, FIRST_FRIDAY, FRIDAY)
        expect("2026-04-04", FIRST_SATURDAY, HOLY_WEEK)
        expect("2026-04-05", EASTER)
        expect("2026-05-24", EASTER)
        expect("2026-05-25")
        expect("2027-03-28", EASTER)
    }

    @Test fun weeklyAndAnnualDatesNeedNoOnlineCalendar() {
        expect("2026-11-01", UNDAS)
        expect("2026-11-02", UNDAS)
        expect("2026-11-03")
        expect("2026-12-04", FIRST_FRIDAY, FRIDAY)
        expect("2026-12-11", FRIDAY)
        expect("2026-12-30", WEDNESDAY)
    }
}
