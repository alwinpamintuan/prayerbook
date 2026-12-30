package app.prayerbook.model

import androidx.annotation.DrawableRes
import app.prayerbook.R
import prayerbook.core.Language
import prayerbook.core.PhilippineCalendar
import prayerbook.core.Season
import java.time.LocalDate
import java.time.Month

/** A devotional collection can span a month without replacing the liturgical season. */
internal enum class SeasonalFocus(
    @DrawableRes val artwork: Int,
    private val en: String, private val fil: String,
    private val detailEn: String, private val detailFil: String,
) {
    ROSARY(R.drawable.marian, "Month of the Rosary", "Buwan ng Rosaryo",
        "October devotions", "Mga debosyon sa Oktubre"),
    MARIAN(R.drawable.marian, "Month of Mary", "Buwan ni Maria",
        "May devotions", "Mga debosyon sa Mayo"),
    DEPARTED(R.drawable.print_departed, "For the departed", "Para sa mga yumao",
        "November devotions", "Mga debosyon sa Nobyembre"),
    ADVENT(R.drawable.seasons, "Advent", "Adbiyento", "Advent wreath prayers", "Mga dasal sa korona ng Adbiyento"),
    CHRISTMAS(R.drawable.family, "Christmas", "Pasko", "At the Christmas crib", "Sa harap ng belen"),
    LENT(R.drawable.stations, "The Passion of Jesus", "Ang Pagpapakasakit ni Hesus",
        "Lent and Holy Week", "Kuwaresma at Mahal na Araw"),
    EASTER(R.drawable.glorious, "Easter", "Muling Pagkabuhay", "Easter prayers", "Mga dasal sa Pasko ng Pagkabuhay"),
    DAILY(R.drawable.everyday, "Daily devotions", "Mga debosyon sa araw-araw",
        "From morning to evening", "Mula umaga hanggang gabi");

    fun title(language: Language) = language.pick(en, fil)
    fun subtitle(language: Language) = language.pick(detailEn, detailFil)
    val isMarian get() = this == ROSARY || this == MARIAN
}

internal fun LocalDate.seasonalFocus() = when {
    month == Month.OCTOBER -> SeasonalFocus.ROSARY
    month == Month.MAY -> SeasonalFocus.MARIAN
    else -> when (PhilippineCalendar.day(this).season) {
        Season.ADVENT -> SeasonalFocus.ADVENT
        Season.CHRISTMAS -> SeasonalFocus.CHRISTMAS
        Season.LENT, Season.TRIDUUM -> SeasonalFocus.LENT
        Season.EASTER -> SeasonalFocus.EASTER
        Season.ORDINARY -> if (month == Month.NOVEMBER) SeasonalFocus.DEPARTED else SeasonalFocus.DAILY
    }
}

/** Resolve links in the installed edition, omitting retired and private entries. */
internal fun SeasonalFocus.readings(shelves: List<Shelf>): List<Item> {
    fun find(text: CalendarText) = shelves.calendarItem(text)
    fun album(id: String) = shelves.find { it.id == id }?.items.orEmpty().filter {
        it.bookletText && it.part == null
    }
    return when (this) {
        SeasonalFocus.ADVENT -> (1..4).mapNotNull { shelves.calendarEntry("pack/prayerbook.seasons/advent-$it") }
        SeasonalFocus.CHRISTMAS -> listOfNotNull(find(CalendarText.CHRISTMAS),
            find(CalendarText.SANTO_NINO))
        SeasonalFocus.LENT -> listOfNotNull(find(CalendarText.LENT), find(CalendarText.HOLY_WEEK),
            shelves.calendarEntry(Series.STATIONS.prefix + "01"))
        SeasonalFocus.EASTER -> listOfNotNull(find(CalendarText.EASTER), find(CalendarText.REGINA_CAELI))
        SeasonalFocus.DEPARTED -> album(DEPARTED)
        SeasonalFocus.DAILY -> album("prayerbook.everyday")
        SeasonalFocus.ROSARY, SeasonalFocus.MARIAN -> emptyList()
    }
}
