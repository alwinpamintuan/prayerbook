package app.prayerbook.model

import prayerbook.core.Mystery
import prayerbook.core.NovenaPlan
import prayerbook.core.Observance
import prayerbook.core.PhilippineCalendar
import java.time.LocalDate

/** Only advertise text from the current public, offline edition. Never link by translated title. */
internal enum class CalendarText(val id: String) {
    LORETO("pack/$LITANIES/loreto"), MEMORARE("pack/prayerbook.marian/memorare"),
    SAINTS("pack/$LITANIES/saints"), ANGELUS("pack/prayerbook.everyday/angelus"),
    UNDAS("pack/$DEPARTED/undas"), BACLARAN("pack/$SHRINES/baclaran"),
    NAZARENE("pack/$SHRINES/quiapo"), SANTO_NINO("pack/prayerbook.filipino/santo-nino"),
    FIRST_FRIDAY("pack/$SHRINES/first-friday"), FIRST_SATURDAY("pack/$SHRINES/first-saturday"),
    SACRED_HEART("pack/$LITANIES/sacred-heart"), CHAPLET("chaplet"),
    COMMUNION("pack/prayerbook.eucharist/spiritual-communion"),
    HOLY_WEEK("pack/prayerbook.seasons/holy-week"), CHRISTMAS("pack/prayerbook.seasons/christmas"),
    EASTER("pack/prayerbook.seasons/easter"), LENT("pack/prayerbook.seasons/lent"),
    REGINA_CAELI("pack/prayerbook.marian/regina-caeli")
}

internal fun List<Shelf>.calendarItem(text: CalendarText) = calendarEntry(text.id)
internal fun List<Shelf>.calendarRosary(set: Mystery) = calendarEntry("rosary-${set.name.lowercase()}")

internal fun List<Shelf>.calendarEntry(id: String): Item? = firstNotNullOfOrNull { shelf ->
    shelf.items.firstOrNull { it.id == id && it.bookletText }
}

internal fun List<Shelf>.novenaItems(plan: NovenaPlan): List<Item> {
    val album = when (plan) {
        NovenaPlan.SANTO_NINO -> SHRINES
        NovenaPlan.SIMBANG_GABI -> "prayerbook.filipino"
        else -> NOVENAS
    }
    return find { it.id == album }?.items.orEmpty().filter { item ->
        val day = item.part ?: return@filter false
        item.bookletText && day.series.length == 9 && when (plan) {
            NovenaPlan.JUDE -> day.series == Series.JUDE
            NovenaPlan.JOSEPH -> day.series == Series.JOSEPH
            NovenaPlan.SIMBANG_GABI -> day.series == Series.SIMBANG
            NovenaPlan.MERCY -> day.series == Series.MERCY
            NovenaPlan.SANTO_NINO -> day.series.isSantoNino
        }
    }.sortedBy { it.part?.number }
}

internal fun Item.saintIndex(date: LocalDate): Int? {
    if (id != CalendarText.SAINTS.id || !bookletText) return null
    val name = when (PhilippineCalendar.day(date).featured) {
        Observance.PEDRO_CALUNGSOD -> "Pedro Calungsod"
        Observance.LORENZO_RUIZ -> "Lorenzo Ruiz"
        else -> return null
    }
    val book = bookLayout()?.takeIf { it.style == BookStyle.LITANY } ?: return null
    // An updated album may reorder or remove an invocation. The saint's name is shared by both editions.
    return book.pages.indexOfFirst { it.size == 2 && it.first().text.contains(name, ignoreCase = true) }
        .takeIf { it >= 0 }
}

internal fun Item.saintInvocation(date: LocalDate): Pair<String, String>? {
    val index = saintIndex(date) ?: return null
    val page = bookLayout()?.pages?.get(index) ?: return null
    return page.first().text to page.last().text
}
