package app.prayerbook.model

import prayerbook.core.CatholicDay
import prayerbook.core.NovenaPlan
import prayerbook.core.Observance
import prayerbook.core.Observance.*
import prayerbook.core.Prayers

/** One destination for a calendar card. Unavailable text falls back to the seasonal collection. */
internal fun List<Shelf>.eventPrayer(
    day: CatholicDay,
    seasonal: Boolean,
    event: Observance? = day.featured,
): Item? {
    val text = when (event) {
        MOTHER_OF_GOD, ASSUMPTION, NATIVITY_OF_MARY, IMMACULATE_CONCEPTION -> CalendarText.MEMORARE
        ANNUNCIATION, PRESENTATION -> CalendarText.ANGELUS
        ALL_SAINTS, MISSION_SUNDAY, SIMON_AND_JUDE -> CalendarText.SAINTS
        FIRST_FRIDAY -> CalendarText.FIRST_FRIDAY
        FIRST_SATURDAY -> CalendarText.FIRST_SATURDAY
        ALL_SOULS -> CalendarText.UNDAS
        NAZARENE -> CalendarText.NAZARENE
        SANTO_NINO -> CalendarText.SANTO_NINO
        JOSEPH -> return novenaItems(NovenaPlan.JOSEPH).firstOrNull()
        ASH_WEDNESDAY -> CalendarText.LENT
        HOLY_THURSDAY, CORPUS_CHRISTI -> CalendarText.COMMUNION
        GOOD_FRIDAY -> return calendarEntry("pack/prayerbook.stations/station-01")
        PALM_SUNDAY, HOLY_SATURDAY -> CalendarText.HOLY_WEEK
        EASTER -> CalendarText.EASTER
        DIVINE_MERCY -> CalendarText.CHAPLET
        SACRED_HEART -> CalendarText.SACRED_HEART
        ADVENT -> return calendarEntry("pack/prayerbook.seasons/advent-${day.adventWeek}")
        CHRISTMAS, EPIPHANY, HOLY_FAMILY -> CalendarText.CHRISTMAS
        SIMBANG_GABI -> return novenaItems(NovenaPlan.SIMBANG_GABI).find { it.part?.number == day.simbangGabiDay }
        BAPTISM, PENTECOST, ASCENSION, TRINITY, CHRIST_THE_KING, null ->
            return calendarRosary(Prayers.today(day.date, seasonal))
        PEDRO_CALUNGSOD, LORENZO_RUIZ, OUR_LADY_OF_THE_ROSARY -> return null
    }
    return calendarItem(text)
}
