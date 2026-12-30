package app.prayerbook.model

import prayerbook.core.*
import prayerbook.pack.ReadingLayout
import prayerbook.pack.guideParagraphs

internal const val STATIONS = "prayerbook.stations"
internal const val EUCHARIST = "prayerbook.eucharist"

internal fun Item.eucharisticPrayer(): BookletId? {
    if (!bookletText || part != null || title.isBlank()) return null
    val layout = guide?.layout ?: ReadingLayout.PLAIN
    if (id == "pack/$EUCHARIST/adoration") {
        return BookletId.VISIT.takeIf { layout == ReadingLayout.STEPS }
    }
    if (layout != ReadingLayout.PLAIN) return null
    return when (id) {
        "pack/$EUCHARIST/spiritual-communion" -> BookletId.SPIRITUAL_COMMUNION
        "pack/$EUCHARIST/anima-christi" -> BookletId.ANIMA_CHRISTI
        "pack/$EUCHARIST/before-mass" -> BookletId.BEFORE_MASS
        "pack/$EUCHARIST/thanksgiving" -> BookletId.THANKSGIVING
        else -> null
    }
}

internal val Item.supportsHour get() = eucharisticPrayer() == BookletId.VISIT && cues.size == 6

/** The entire Way must come from one edition. Never patch gaps with bundled stations. */
internal class StationOrder private constructor(val items: List<Item>) {
    val readings = items.map { StationReading(it.title, it.cues) }
    val source get() = items.first()

    fun mark(number: Int): BookletMark {
        val item = items[number - 1]
        return BookletMark(BookletSpec(BookletId.WAY), BookletPlace(item.id.substringAfterLast('/')),
            source.revision, count = 1)
    }

    /** Pre-booklet releases kept one station number. Recover it only in its own edition. */
    fun legacy(reading: ReadingProgress) = reading.stationIn(items).takeIf { it > 0 }?.let(::mark)

    companion object {
        fun from(items: List<Item>): StationOrder? {
            val sorted = items.filter { it.part?.series == Series.STATIONS }.sortedBy { it.part?.number }
            if (sorted.size != Series.STATIONS.length) return null
            val first = sorted.first()
            for ((index, item) in sorted.withIndex()) {
                if (item.part?.number != index + 1 || item.language != first.language ||
                    item.revision != first.revision || !item.bookletText ||
                    (item.guide?.layout ?: ReadingLayout.PLAIN) != ReadingLayout.PLAIN ||
                    item.title.removePrefix("${index + 1}. ").isBlank() ||
                    item.cues.sumOf { guideParagraphs(it.text).size } < 2) return null
            }
            return StationOrder(sorted)
        }
    }
}

/** The longer and shorter visits share a Studio source, with separate booklet identities. */
internal class CrossLibrary(shelves: List<Shelf>) {
    private val prayers = shelves.find { it.id == EUCHARIST }?.items.orEmpty()
    val way = StationOrder.from(shelves.find { it.id == STATIONS }?.items.orEmpty())
    val rows = buildMap {
        way?.let { put(BookletId.WAY, it.source) }
        for (item in prayers) {
            val id = item.eucharisticPrayer() ?: continue
            put(id, item)
            if (item.supportsHour) put(BookletId.HOLY_HOUR, item)
        }
    }
    val extras = prayers.filter { it.eucharisticPrayer() == null }

    fun available(mark: BookletMark) = rows[mark.spec.id]?.revision == mark.revision

    fun findHour(query: String): Item? {
        val term = query.trim()
        return rows[BookletId.HOLY_HOUR]?.takeIf {
            term.isNotEmpty() && Language.entries.any { lang ->
                CrossBooklets.title(BookletId.HOLY_HOUR, lang).contains(term, ignoreCase = true)
            }
        }
    }
}
