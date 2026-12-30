package app.prayerbook.model

import prayerbook.core.Language

/** Keep the selected edition on each result. Series are grouped by stable identity, never by title. */
internal sealed interface SearchResult {
    val key: String

    data class Prayer(val item: Item) : SearchResult {
        override val key = "item/" + item.favoriteKey
    }

    data class Sequence(val series: Series, val days: List<Item>) : SearchResult {
        override val key = "series/" + series.name

        fun next(prayed: Set<String>, station: Int): Item? = if (series == Series.STATIONS) {
            days.firstOrNull { it.part?.number == station } ?: days.first()
        } else {
            days.firstOrNull { it.part?.key !in prayed }
        }
    }
}

private val dayQuery = Regex("""\b(day|araw|station|estasyon)\s*(\d+)\b""", RegexOption.IGNORE_CASE)
private val punctuation = Regex("""[^\p{L}\p{N}]+""")
private fun String.searchTerm() = lowercase().replace(punctuation, " ").trim()

/** Match either language even when Studio uses reflection titles with no day number. */
private fun Item.matchesDay(day: Int, station: Boolean, name: String): Boolean {
    val part = part ?: return false
    if (part.number != day || (part.series == Series.STATIONS) != station) return false
    return name.isEmpty() || title.searchTerm().contains(name) || alternateTitle.searchTerm().contains(name) ||
        Language.entries.any { part.series.title(it).searchTerm().contains(name) }
}

internal fun groupedSearch(items: List<Item>, query: String): List<SearchResult> {
    val ranked = searchPrayers(items, query)
    val specific = dayQuery.find(query)
    if (specific != null) {
        val day = specific.groupValues[2].toIntOrNull()
        val name = query.removeRange(specific.range).searchTerm()
        val station = specific.groupValues[1].lowercase() in setOf("station", "estasyon")
        val exact = items.filter { day != null && it.matchesDay(day, station, name) }
        // Avoid prefix matches such as Day 10 when someone explicitly requests Day 1.
        return (exact + ranked.filter { it.part == null }).distinctBy { it.favoriteKey }.map { SearchResult.Prayer(it) }
    }

    val sequences = items.distinctBy { it.favoriteKey }.mapNotNull { item ->
        item.part?.let { it.series to item }
    }.groupBy({ it.first }, { it.second })
    val hitKeys = ranked.mapTo(hashSetOf()) { it.favoriteKey }
    val names = sequences.keys.filter { series ->
        query.isNotBlank() && Language.entries.any { series.title(it).contains(query.trim(), ignoreCase = true) }
    }.toSet()

    // A query for the words of a particular day must still lead directly to that reading.
    val grouped = sequences.filter { (series, days) ->
        days.size > 1 && (series in names || days.all { it.favoriteKey in hitKeys })
    }
    val shown = mutableSetOf<String>()
    return buildList {
        val extra = names.map { sequences.getValue(it).first() }.filterNot { it.favoriteKey in hitKeys }
        for (item in ranked + extra) {
            val series = item.part?.series
            val days = series?.let { grouped[it] }
            if (series != null && days != null) {
                if (shown.add(series.name)) add(SearchResult.Sequence(series, days.sortedBy { it.part?.number }))
            } else {
                add(SearchResult.Prayer(item))
            }
        }
    }
}
