package prayerbook.core

import java.time.LocalDate
import java.time.temporal.ChronoUnit.DAYS
import java.time.temporal.ChronoUnit.WEEKS

/** A featured selection for home prayer, projected from the civil date. No access to
 * a clock, user data or remote services. See core/CALENDAR.md for scope and sources. */
object PhilippineCalendar {
    fun day(date: LocalDate): CatholicDay {
        val year = LiturgicalYear(date.year)
        val season = year.season(date)
        val simbangGabi = year.simbangGabi.dayOn(date)
        val events = buildList {
            year.celebration(date)?.let { add(it) }
            // A local shrine or home devotion can coincide with a higher celebration.
            if (date == year.nazarene) add(Observance.NAZARENE)
            if (simbangGabi != null) add(Observance.SIMBANG_GABI)
            date.monthlyDevotion?.let { add(it) }
        }
        return CatholicDay(
            date, season, events, simbangGabi,
            if (season == Season.ADVENT) WEEKS.between(year.advent, date).toInt() + 1 else null,
            if (season == Season.ORDINARY) year.ordinaryWeek(date) else null,
        )
    }

    /** Start strictly after the selected date. Show a single invitation to Simbang Gabi. */
    fun upcoming(after: LocalDate, count: Int = 2): List<CatholicDay> =
        generateSequence(after) { if (it < LocalDate.MAX) it.plusDays(1) else null }
            .drop(1).map(::day)
            .filter { it.featured != null && (it.simbangGabiDay == null || it.simbangGabiDay == 1) }
            .take(count).toList()

    /** Each annual home plan appears once, including the final day of a current plan. */
    fun novenas(from: LocalDate): List<NovenaWindow> {
        val thisYear = LiturgicalYear(from.year)
        val nextYear = LiturgicalYear(from.year + 1)
        return NovenaPlan.entries.map { plan ->
            thisYear.window(plan).takeIf { from <= it.end } ?: nextYear.window(plan)
        }.sortedBy { it.start }
    }
}

data class CatholicDay(
    val date: LocalDate,
    val season: Season,
    val events: List<Observance>,
    val simbangGabiDay: Int?,
    val adventWeek: Int?,
    val ordinaryWeek: Int?,
) {
    val featured: Observance? get() = events.firstOrNull()

    fun seasonLabel(language: Language): String {
        val title = season.title(language)
        val week = ordinaryWeek ?: return title
        return when (language) {
            Language.EN -> "Week $week in $title"
            Language.FIL -> "Ika-$week na linggo sa $title"
        }
    }
}

enum class NovenaPlan(en: String, fil: String) {
    JUDE("Saint Jude", "San Judas Tadeo"),
    SIMBANG_GABI("Simbang Gabi", "Simbang Gabi"),
    SANTO_NINO("Santo Niño de Cebu", "Santo Niño de Cebu"),
    JOSEPH("Saint Joseph", "San Jose"),
    MERCY("Divine Mercy", "Banal na Awa");

    private val nameText = Words(en, fil)
    fun title(language: Language): String = nameText[language]
}

data class NovenaWindow(val plan: NovenaPlan, val start: LocalDate) {
    val end: LocalDate = start.plusDays(8)

    /** Suggested date only. Completion and the reader's own place are independent. */
    fun dayOn(date: LocalDate): Int? =
        if (date in start..end) DAYS.between(start, date).toInt() + 1 else null
}
