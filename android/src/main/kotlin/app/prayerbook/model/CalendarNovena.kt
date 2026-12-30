package app.prayerbook.model

import prayerbook.core.Language
import prayerbook.core.NovenaPlan
import prayerbook.core.NovenaWindow
import prayerbook.core.PhilippineCalendar
import prayerbook.pack.guideParagraphs
import java.time.LocalDate

/** A suggested home window and the family's position have independent lifetimes. */
internal data class CalendarNovena(
    val window: NovenaWindow,
    val item: Item,
    val active: Boolean,
    val saved: BookletMark?,
    val resumable: Boolean,
) {
    val part = requireNotNull(item.part)

    fun title(language: Language) = window.plan.title(language)
    fun intention(): String = item.novenaIntention()
}

internal fun Item.novenaIntention(): String = calendarPreview().intention

/** A Studio prayer can belong to another nine-day series. Only intercept days in a calendar plan. */
internal fun List<Shelf>.isCalendarNovena(item: Item): Boolean =
    item.part?.series?.length == 9 && NovenaPlan.entries.any { plan ->
        novenaItems(plan).any { it.id == item.id }
    }

internal fun Item.calendarPreview(): DayPreview = when {
    bookletSpec()?.id?.isNovena == true -> dayPreview()
    part?.series == Series.SIMBANG -> {
        // The three parts are the home-prayer notice, reflection and prayer.
        val paragraphs = cues.flatMap { guideParagraphs(it.text) }
        val reflection = if (paragraphs.size == 3) paragraphs[1] else paragraphs.firstOrNull().orEmpty()
        DayPreview(title.substringAfter(" · "), reflection)
    }
    part?.series == Series.MERCY -> mercyPetition().let { DayPreview(it.title, it.paragraphs.firstOrNull().orEmpty()) }
    else -> DayPreview(title, "")
}

internal fun PrayerModel.calendarNovenas(today: LocalDate, shelves: List<Shelf>): List<CalendarNovena> =
    calendarNovenas(today, shelves, prayed, booklets.all(), reading.checkpoint()?.id, reading::canResume)

/** Preview follows the same revision-checked places and earliest unfinished day as the chooser.
 * Never derive a completed day from the clock, even within the traditional nine-day window. */
internal fun calendarNovenas(
    today: LocalDate,
    shelves: List<Shelf>,
    completed: Set<String>,
    marks: List<BookletMark>,
    lastId: String? = null,
    canResume: (Item) -> Boolean = { false },
): List<CalendarNovena> {
    val plans = PhilippineCalendar.novenas(today).mapNotNull { window ->
        val days = shelves.novenaItems(window.plan)
        val series = days.firstOrNull()?.part?.series ?: return@mapNotNull null
        val available = days.filterNot { it.part?.key in completed }
        val saved = available.novenaPlaces(marks)
        val interrupted = available.filter { it.bookletSpec() == null && canResume(it) }
        val current = interrupted.find { it.id == lastId } ?: interrupted.firstOrNull()
            ?: days.suggestedDay(saved, completed)
        val started = saved.isNotEmpty() || interrupted.isNotEmpty() ||
            (available.isNotEmpty() && (1..series.length).any { series.part(it).key in completed })
        val mark = saved[current.part?.number]
        CalendarNovena(window, current, started, mark, mark != null || current in interrupted)
    }
    // Stable sort preserves the date order for the remaining suggestions.
    return plans.sortedWith(compareByDescending<CalendarNovena> { it.active }
        .thenByDescending { it.active && it.item.id == lastId }
        .thenBy { plan -> plan.saved?.let { marks.indexOf(it) } ?: Int.MAX_VALUE })
}
