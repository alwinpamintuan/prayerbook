package prayerbook.core

import prayerbook.core.Observance.*
import java.time.DayOfWeek.SUNDAY
import java.time.LocalDate
import java.time.temporal.ChronoUnit.WEEKS
import java.time.temporal.TemporalAdjusters.*

/** Project the current Philippine calendar rules onto a civil year. Liturgical days with
 * evening boundaries are represented by their daytime observance for home prayer. */
internal class LiturgicalYear(private val year: Int) {
    val easter = westernEaster(year)
    val advent = firstAdvent(year)
    private val christmas = on(12, 25)
    private val holyFamily = if (christmas.dayOfWeek == SUNDAY) on(12, 30) else christmas.with(next(SUNDAY))
    private val epiphany = on(1, 2).with(nextOrSame(SUNDAY))
    private val baptism = if (epiphany.dayOfMonth >= 7) epiphany.plusDays(1) else epiphany.plusWeeks(1)
    val nazarene = on(1, 9)
    private val santoNino = on(1, 1).with(dayOfWeekInMonth(3, SUNDAY))
    private val ashWednesday = easter.minusDays(46)
    private val holyThursday = easter.minusDays(3)
    private val pentecost = easter.plusWeeks(7)
    private val joseph = on(3, 19).let { date ->
        if (date >= easter.minusDays(7)) easter.minusDays(8) else date.transferFromSunday()
    }
    private val simonAndJude = on(10, 28)
    val simbangGabi = NovenaWindow(NovenaPlan.SIMBANG_GABI, christmas.minusDays(9))

    private fun on(month: Int, day: Int) = LocalDate.of(year, month, day)

    private fun LocalDate.transferFromSunday() = if (dayOfWeek == SUNDAY) plusDays(1) else this

    fun window(plan: NovenaPlan): NovenaWindow = when (plan) {
        NovenaPlan.SIMBANG_GABI -> simbangGabi
        // At home, follow Cebu's Thursday opening through Friday before the fiesta.
        NovenaPlan.SANTO_NINO -> NovenaWindow(plan, santoNino.minusDays(10))
        NovenaPlan.JOSEPH -> NovenaWindow(plan, joseph.minusDays(9))
        NovenaPlan.MERCY -> NovenaWindow(plan, easter.minusDays(2))
        NovenaPlan.JUDE -> NovenaWindow(plan, simonAndJude.minusDays(9))
    }

    fun season(date: LocalDate): Season = when {
        date <= baptism || date >= christmas -> Season.CHRISTMAS
        date >= advent -> Season.ADVENT
        date < ashWednesday || date > pentecost -> Season.ORDINARY
        date >= easter -> Season.EASTER
        date >= holyThursday -> Season.TRIDUUM
        else -> Season.LENT
    }

    // Ordinary Time counts forward before Lent and back from week 34 after Pentecost.
    fun ordinaryWeek(date: LocalDate): Int = if (date < easter) {
        1 + WEEKS.between(baptism.with(previousOrSame(SUNDAY)), date).toInt()
    } else {
        34 - WEEKS.between(date, advent.minusDays(1)).toInt()
    }

    fun celebration(date: LocalDate): Observance? = when (date) {
        on(1, 1) -> MOTHER_OF_GOD
        epiphany -> EPIPHANY
        baptism -> BAPTISM
        santoNino -> SANTO_NINO
        on(2, 2) -> PRESENTATION
        ashWednesday -> ASH_WEDNESDAY
        joseph -> JOSEPH
        annunciation() -> ANNUNCIATION
        easter.minusWeeks(1) -> PALM_SUNDAY
        holyThursday -> HOLY_THURSDAY
        easter.minusDays(2) -> GOOD_FRIDAY
        easter.minusDays(1) -> HOLY_SATURDAY
        easter -> EASTER
        easter.plusWeeks(1) -> DIVINE_MERCY
        easter.plusWeeks(6) -> ASCENSION
        pentecost -> PENTECOST
        easter.plusWeeks(8) -> TRINITY
        easter.plusWeeks(9) -> CORPUS_CHRISTI
        easter.plusDays(68) -> SACRED_HEART
        on(8, 15) -> ASSUMPTION
        on(10, 31).with(previousOrSame(SUNDAY)).minusWeeks(1) -> MISSION_SUNDAY
        on(11, 1) -> ALL_SAINTS
        on(11, 2) -> ALL_SOULS
        advent.minusWeeks(1) -> CHRIST_THE_KING
        advent -> ADVENT
        on(12, 8).transferFromSunday() -> IMMACULATE_CONCEPTION
        christmas -> CHRISTMAS
        holyFamily -> HOLY_FAMILY
        else -> if (date.dayOfWeek == SUNDAY) null else weekdayObservance(date)
    }

    private fun annunciation(): LocalDate {
        val date = on(3, 25)
        return if (date in easter.minusWeeks(1)..easter.plusWeeks(1)) easter.plusDays(8)
        else date.transferFromSunday()
    }

    // These feasts of saints and memorials give way to Sunday.
    private fun weekdayObservance(date: LocalDate) = when (date) {
        on(9, 8) -> NATIVITY_OF_MARY
        on(9, 28) -> LORENZO_RUIZ
        on(10, 7) -> OUR_LADY_OF_THE_ROSARY
        on(10, 21) -> PEDRO_CALUNGSOD
        simonAndJude -> SIMON_AND_JUDE
        else -> null
    }
}

// Four Sundays strictly before Christmas. The last Sunday may be Christmas Eve.
internal fun firstAdvent(year: Int): LocalDate =
    LocalDate.of(year, 12, 25).with(previous(SUNDAY)).minusWeeks(3)

/** Gregorian computus (Meeus/Jones/Butcher). All dates here use the civil Gregorian calendar. */
internal fun westernEaster(year: Int): LocalDate {
    val a = year % 19
    val b = year / 100
    val c = year % 100
    val d = b / 4
    val e = b % 4
    val f = (b + 8) / 25
    val g = (b - f + 1) / 3
    val h = (19 * a + b - d - g + 15) % 30
    val i = c / 4
    val k = c % 4
    val l = (32 + 2 * e + 2 * i - h - k) % 7
    val m = (a + 11 * h + 22 * l) / 451
    val offset = h + l - 7 * m + 114
    return LocalDate.of(year, offset / 31, offset % 31 + 1)
}
