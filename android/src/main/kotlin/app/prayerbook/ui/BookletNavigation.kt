package app.prayerbook.ui

import app.prayerbook.model.Series
import app.prayerbook.model.pick
import prayerbook.core.*

/** Keep the order sheet, progress meter and navigation in the same units.
 * A Holy Hour reflection and the silence that follows form one movement. */
internal data class BookletPosition(val caption: String, val current: Int = 0, val count: Int = 0)

internal fun Language.responseLabel(n: Int, count: Int) = pick("Response $n of $count", "Tugon $n sa $count")

internal fun BookletSection.position(
    book: BookletId, page: Int, number: Int, total: Int, language: Language,
): BookletPosition {
    if (book == BookletId.WAY) {
        if (station == 0) return BookletPosition(outlineTitle(language))
        val way = Series.STATIONS
        return BookletPosition(way.part(station).positionLabel(language), station, way.length)
    }
    if (book == BookletId.HOLY_HOUR) {
        if (number == total - 1) return BookletPosition(outlineTitle(language))
        val n = number / 2 + 1
        val count = total / 2
        val label = if (minutes > 0) language.pick("Silence", "Katahimikan") else language.pick("Reflection", "Pagninilay")
        return BookletPosition(language.pick("$label $n of $count", "$label $n sa $count"), n, count)
    }
    if (kind == BookletKind.ROSARY) {
        val decade = pages[page].first().decade
        if (decade > 0) return BookletPosition(language.pick("Decade $decade of 5", "Dekada $decade sa 5"), decade, 5)
        val opening = page < pages.indexOfFirst { it.first().decade > 0 }
        return BookletPosition(if (opening) language.pick("Opening prayers", "Panimulang dasal")
            else language.pick("Closing prayers", "Pangwakas na dasal"))
    }
    if (pages.size > 1) {
        val n = page + 1
        val count = pages.size
        return BookletPosition(language.responseLabel(n, count), n, count)
    }
    val n = number + 1
    return BookletPosition(language.pick("Part $n of $total", "Bahagi $n sa $total"), n, total)
}

/** Use actual destinations for the bilingual editions. Bound arbitrary Studio titles
 * to a meaningful section name so a long title cannot push the prayer offscreen. */
internal fun BookletSection.destination(book: BookletId, language: Language): String = when {
    kind == BookletKind.ROSARY -> language.pick("Holy Rosary", "Santo Rosaryo")
    kind == BookletKind.STATION -> language.pick("Next station", "Susunod na estasyon")
    book == BookletId.HOLY_HOUR && minutes == 0 && id != "closing" ->
        language.pick("Continue to $title", "Tumuloy sa $title")
    id == "closing" -> outlineTitle(language)
    id == "litany" -> language.pick("Litany", "Litanya")
    id == "petitions" -> language.pick("Family petitions", "Mga kahilingan")
    id == "rest" -> language.pick("Eternal Rest", "Kapahingahan")
    id == "devotion" && title.length > 30 -> language.pick("Shrine prayer", "Dasal sa dambana")
    id == "day" -> language.pick("$subtitle prayer", "Dasal sa $subtitle")
    id == "fortieth-day" || id == "anniversary" || id.startsWith("pasiyam-") ->
        language.pick("Remembrance prayer", "Dasal ng paggunita")
    id.startsWith("visit-") && title.length > 28 -> language.pick("Next prayer", "Susunod na dasal")
    else -> title
}
