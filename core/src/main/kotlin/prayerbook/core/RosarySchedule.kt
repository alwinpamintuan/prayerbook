package prayerbook.core

import java.time.DayOfWeek
import java.time.LocalDate

internal object RosarySchedule {
    fun forDate(date: LocalDate, seasonal: Boolean): Mystery = when (date.dayOfWeek) {
        DayOfWeek.MONDAY, DayOfWeek.SATURDAY -> Mystery.JOYFUL
        DayOfWeek.TUESDAY, DayOfWeek.FRIDAY -> Mystery.SORROWFUL
        DayOfWeek.WEDNESDAY -> Mystery.GLORIOUS
        DayOfWeek.THURSDAY -> Mystery.LUMINOUS
        DayOfWeek.SUNDAY -> if (seasonal) sunday(date) else Mystery.GLORIOUS
    }

    private fun sunday(date: LocalDate): Mystery {
        val advent = firstAdvent(date.year)
        if (date in advent..advent.plusWeeks(3)) return Mystery.JOYFUL

        val easter = westernEaster(date.year)
        return if (date in easter.minusWeeks(6)..easter.minusWeeks(1)) Mystery.SORROWFUL else Mystery.GLORIOUS
    }
}
