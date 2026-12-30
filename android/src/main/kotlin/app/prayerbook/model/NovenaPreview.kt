package app.prayerbook.model

import prayerbook.core.BookletId
import prayerbook.pack.ReadingLayout

/** Only replace the normal series list if every available day has a readable preview.
 * Missing days stay disabled in the grid. A recording, custom layout or mixed edition
 * keeps its own list so the original Studio material always remains accessible. */
internal fun Shelf.novenaDays(series: Series): List<Item> {
    val days = items.filter { it.part?.series?.name == series.name }
    val first = days.firstOrNull() ?: return emptyList()
    val book = first.bookletSpec()?.id ?: return emptyList()
    if (!book.isNovena && book != BookletId.PASIYAM) return emptyList()
    for (item in days) {
        if (item.bookletSpec()?.id != book || item.revision != first.revision ||
            (item.guide?.layout ?: ReadingLayout.PLAIN) != ReadingLayout.PLAIN) return emptyList()
    }
    return days.sortedBy { it.part?.number }
}

/** Keep the store's recency order and only offer one-tap resume for a matching edition. */
internal fun List<Item>.novenaPlaces(marks: List<BookletMark>): Map<Int, BookletMark> = buildMap {
    for (mark in marks) {
        val item = this@novenaPlaces.find { it.part?.number == mark.spec.day } ?: continue
        if (item.bookletSpec()?.id != mark.spec.id || item.revision != mark.revision) continue
        if (mark.matches(mark.spec.sections(item.language, item), item.revision)) {
            put(mark.spec.day, mark)
        }
    }
}

/** A preview is transient. Prefer the interrupted day to the earliest missed one. */
internal fun List<Item>.suggestedDay(saved: Map<Int, BookletMark>, completed: Set<String>): Item {
    val recent = saved.keys.firstOrNull()
    return find { it.part?.number == recent } ?: find { it.part?.key !in completed } ?: first()
}

internal data class DayPreview(val intention: String, val meditation: String)

internal fun Item.dayPreview(): DayPreview {
    val spec = requireNotNull(bookletSpec())
    val pasiyam = spec.id == BookletId.PASIYAM
    val key = if (pasiyam) "pasiyam-${spec.day}" else "day"
    val day = spec.sections(language, this).firstOrNull { it.id == key }
    val intention = if (pasiyam) title.substringAfter(" · ") else requireNotNull(day).title
    val lines = day?.pages?.first().orEmpty()
    val meditation = if (spec.id == BookletId.SANTO_NINO) lines.getOrNull(1) else null
    return DayPreview(intention, (meditation ?: lines.firstOrNull())?.text.orEmpty())
}
