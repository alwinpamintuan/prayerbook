package app.prayerbook.ui

import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.model.*
import prayerbook.core.Observance.*
import prayerbook.core.PhilippineCalendar
import prayerbook.core.Prayers
import prayerbook.core.Season
import prayerbook.pack.Rhythm
import java.time.LocalDate

internal fun Actions.prayWithSaint(item: Item, date: LocalDate) {
    val invocation = item.saintIndex(date) ?: return open(item)
    controller?.pause()
    model.to(Page.Reader(item, invocation))
}

/** A novena may be the cover (Simbang Gabi), a second observance or a dated suggestion. */
private fun Actions.openSuggestion(item: Item, shelves: List<Shelf>, showNovena: (Item) -> Unit) {
    if (shelves.isCalendarNovena(item)) showNovena(item) else open(item)
}

internal fun Actions.openCalendarEvent(
    date: LocalDate, shelves: List<Shelf>, prefs: Preferences, showNovena: (Item) -> Unit,
) {
    val day = PhilippineCalendar.day(date)
    when (day.featured) {
        PEDRO_CALUNGSOD, LORENZO_RUIZ -> model.to(Page.Saint(date))
        else -> shelves.eventPrayer(day, prefs.seasonal)?.let { openSuggestion(it, shelves, showNovena) }
            ?: model.to(Page.Seasonal(date))
    }
}

internal data class CalendarPrayer(
    val title: String, val detail: String, val icon: Int, val open: (Actions) -> Unit,
)

/** The date selects suggestions only. Opening a plan never completes or clears a saved day. */
internal fun calendarPrayers(
    date: LocalDate, shelves: List<Shelf>, prefs: Preferences, showNovena: (Item) -> Unit,
): List<CalendarPrayer> {
    val day = PhilippineCalendar.day(date)
    val lang = prefs.language
    val hero = shelves.eventPrayer(day, prefs.seasonal)
    val seen = mutableSetOf<String>()
    hero?.let { seen.add(it.favoriteKey) }
    val rows = mutableListOf<CalendarPrayer>()
    fun add(
        item: Item, detail: String, icon: Int, title: String = item.title,
        go: (Actions) -> Unit = { it.openSuggestion(item, shelves, showNovena) },
    ) {
        if (item.bookletText && seen.add(item.favoriteKey)) rows.add(CalendarPrayer(title, detail, icon, go))
    }
    val name = when (day.featured) {
        PEDRO_CALUNGSOD -> "Pedro"
        LORENZO_RUIZ -> "Lorenzo"
        else -> null
    }
    if (name != null) {
        val litany = shelves.calendarItem(CalendarText.SAINTS)
        if (litany != null && litany.saintIndex(date) != null) {
            add(litany, lang.pick("Pray with Saint $name", "Manalangin kasama ni San $name"), R.drawable.ic_cross) {
                it.prayWithSaint(litany, date)
            }
        }
    }
    shelves.calendarRosary(Prayers.today(date, prefs.seasonal))?.let {
        add(it, lang.pick("Holy Rosary", "Santo Rosaryo"), R.drawable.ic_devotion)
    }
    for (event in day.events.drop(1)) {
        shelves.eventPrayer(day, prefs.seasonal, event)?.let { add(it, event.title(lang), R.drawable.ic_calendar) }
    }
    val suggested = suggestions(shelves, date)
    fun scheduled(daily: Boolean) {
        for ((shelf, item) in suggested) {
            val rhythm = item.guide?.rhythm ?: continue
            if ((rhythm == Rhythm.DAILY) != daily || item.part != null) continue
            val shrine = shelf.id == SHRINES && " · " in item.title
            val title = if (shrine) item.title.substringAfter(" · ") else item.title
            val detail = if (shrine) item.title.substringBefore(" · ") + " · " + date.calendarLabel(lang, "EEEE")
                else shelf.title
            add(item, detail, R.drawable.ic_heart, title)
            if (daily && rows.size >= 2) return
        }
    }
    scheduled(false)
    for (window in PhilippineCalendar.novenas(date)) {
        val number = window.dayOn(date) ?: continue
        val item = shelves.novenaItems(window.plan).find { it.part?.number == number } ?: continue
        val intention = item.novenaIntention()
        val title = window.plan.title(lang) + " · " + lang.pick("Day $number", "Araw $number")
        add(item, lang.pick("Suggested", "Mungkahi") + " · " + intention, R.drawable.ic_calendar, title)
    }
    if (date.monthValue == 11) shelves.calendarItem(CalendarText.UNDAS)?.let {
        add(it, lang.pick("For the departed", "Para sa mga yumao"), R.drawable.ic_departed, "Undas")
    }
    if (rows.size < 2) {
        val daily = if (day.season == Season.EASTER) CalendarText.REGINA_CAELI else CalendarText.ANGELUS
        shelves.calendarItem(daily)?.let { add(it, lang.pick("Daily prayer", "Pang-araw-araw na dasal"), R.drawable.ic_sun) }
        if (rows.size < 2) scheduled(true)
    }
    if (hero != null && name == null) {
        val focus = date.seasonalFocus()
        rows.add(CalendarPrayer(focus.title(lang), focus.subtitle(lang), R.drawable.ic_book_open) {
            it.model.to(Page.Seasonal(date))
        })
    }
    return rows
}
