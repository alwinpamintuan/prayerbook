package app.prayerbook.model

import prayerbook.core.PrayerCalendar
import prayerbook.pack.Occasion
import prayerbook.pack.Rhythm
import java.time.LocalDate

/** An index holds references to the live edition. A series occupies a single place in the results. */
internal data class PrayerMatch(val shelf: Shelf, val item: Item) {
    val series = item.part?.series
    val key = when {
        shelf.id == Collection.ROSARY.name -> "rosary"
        series != null -> "series/${series.name}"
        else -> item.favoriteKey
    }
}

internal fun occasionIndex(shelves: List<Shelf>): Map<Occasion, List<PrayerMatch>> {
    val groups = mutableMapOf<Occasion, MutableMap<String, PrayerMatch>>()
    for (shelf in shelves) {
        for (item in shelf.items) {
            val guide = item.guide ?: continue
            val match = PrayerMatch(shelf, item)
            for (occasion in guide.occasions) {
                groups.getOrPut(occasion) { linkedMapOf() }.putIfAbsent(match.key, match)
            }
        }
    }
    return groups.mapValues { (occasion, group) ->
        // A first choice in Studio is a stronger match than a related intention.
        // Preserve shelf order within a rank, e.g. wake, Pasiyam, 40th day, anniversary.
        group.values.sortedBy { match ->
            val primary = match.item.guide?.occasions?.firstOrNull() == occasion
            when {
                primary && match.item.curated -> 0
                primary -> 1
                match.item.curated -> 2
                else -> 3
            }
        }
    }
}

internal fun dailyShortcuts(shelves: List<Shelf>, date: LocalDate): List<PrayerMatch> {
    fun find(id: String): PrayerMatch? {
        for (shelf in shelves) {
            val item = shelf.items.find { it.id == id && it.canShowOnToday } ?: continue
            return PrayerMatch(shelf, item)
        }
        return null
    }
    val seasonal = if (PrayerCalendar(date).easterSeason) find("pack/prayerbook.marian/regina-caeli") else null
    return listOfNotNull(find("chaplet"), seasonal ?: find("pack/prayerbook.everyday/angelus"),
        find("pack/prayerbook.marian/memorare"))
}

internal fun suggestions(shelves: List<Shelf>, date: LocalDate): List<PrayerMatch> {
    val calendar = PrayerCalendar(date)
    return shelves.flatMap { shelf ->
        shelf.items.mapNotNull { item ->
            if (!item.canShowOnToday) return@mapNotNull null
            val rhythm = item.guide?.rhythm ?: return@mapNotNull null
            if (calendar.matches(rhythm)) PrayerMatch(shelf, item) else null
        }
    }.distinctBy { it.key }.sortedBy { match ->
        when (match.item.guide?.rhythm) {
            Rhythm.GOOD_FRIDAY, Rhythm.UNDAS -> 0
            Rhythm.FIRST_FRIDAY, Rhythm.FIRST_SATURDAY -> 1
            Rhythm.WEDNESDAY, Rhythm.FRIDAY -> 2
            Rhythm.HOLY_WEEK, Rhythm.EASTER -> 3
            else -> 4
        }
    }
}

internal enum class OccasionSection { NOW, CONTINUE, DAYS, REMEMBRANCE, SCHEDULED }

// Older collections predate Studio schedules. Keep only their stable editorial exceptions here.
private val memorials = setOf("pack/prayerbook.departed/fortieth-day", "pack/prayerbook.departed/anniversary")

/** Preserve Studio's order within each section. A new unclassified item is always available now. */
internal fun occasionSections(
    occasion: Occasion,
    matches: List<PrayerMatch>,
    prayed: Set<String>,
): Map<OccasionSection, List<PrayerMatch>> {
    val sections = matches.groupBy { match ->
        val series = match.series
        val rhythm = match.item.guide?.rhythm
        when {
            series != null && series != Series.STATIONS -> {
                val parts = match.shelf.parts(series)
                if (parts.any { it.key in prayed } && parts.any { it.key !in prayed }) OccasionSection.CONTINUE
                else OccasionSection.DAYS
            }
            occasion == Occasion.DEPARTED && (rhythm == Rhythm.UNDAS || match.item.id in memorials) ->
                OccasionSection.REMEMBRANCE
            rhythm != null && rhythm != Rhythm.DAILY -> OccasionSection.SCHEDULED
            else -> OccasionSection.NOW
        }
    }
    return sections.toSortedMap()
}
