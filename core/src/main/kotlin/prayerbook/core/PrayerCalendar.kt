package prayerbook.core

import prayerbook.pack.Rhythm
import java.time.DayOfWeek
import java.time.LocalDate

/** A local date is enough. Reading a prayer never schedules an alarm or moves a bookmark. */
class PrayerCalendar(private val date: LocalDate) {
    private val easter = westernEaster(date.year)
    val easterSeason = date in easter..easter.plusDays(49)

    fun matches(rhythm: Rhythm): Boolean = when (rhythm) {
        Rhythm.DAILY -> true
        Rhythm.WEDNESDAY -> date.dayOfWeek == DayOfWeek.WEDNESDAY
        Rhythm.FRIDAY -> date.dayOfWeek == DayOfWeek.FRIDAY
        Rhythm.FIRST_FRIDAY -> date.monthlyDevotion == Observance.FIRST_FRIDAY
        Rhythm.FIRST_SATURDAY -> date.monthlyDevotion == Observance.FIRST_SATURDAY
        Rhythm.EASTER -> easterSeason
        Rhythm.UNDAS -> date.monthValue == 11 && date.dayOfMonth <= 2
        Rhythm.GOOD_FRIDAY -> date == easter.minusDays(2)
        Rhythm.HOLY_WEEK -> date in easter.minusDays(7)..easter.minusDays(1)
    }
}

internal val LocalDate.monthlyDevotion: Observance?
    get() = when {
        dayOfMonth > 7 -> null
        dayOfWeek == DayOfWeek.FRIDAY -> Observance.FIRST_FRIDAY
        dayOfWeek == DayOfWeek.SATURDAY -> Observance.FIRST_SATURDAY
        else -> null
    }
