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

// Common family search terms that differ from the booklet title in both languages.
private val prayerAliases = mapOf(
    "all souls" to "Undas",
    "all souls day" to "Undas",
    "araw ng mga patay" to "Undas",
    "lamay" to "Sa Burol",
    "vigil" to "At a Wake",
    "ofw" to "Working Abroad",
    "board exam" to "Before an Exam",
    "opera" to "Before Surgery",
    "bagyo" to "Typhoon",
    "santo nino" to "Santo Niño"
)

/** Put a prayer by name ahead of every longer devotion that recites it. Keep shelf order within each rank. */
internal fun searchPrayers(items: List<Item>, query: String): List<Item> {
    val term = query.trim()
    if (term.isEmpty()) return items.distinctBy { it.favoriteKey }
    val alias = prayerAliases[term.lowercase()]
    return items.mapNotNull { item ->
        val priority = when {
            item.title.equals(term, ignoreCase = true) -> 0
            alias != null && (item.title.contains(alias, true) || item.alternateTitle.contains(alias, true)) -> 1
            item.title.startsWith(term, ignoreCase = true) -> 1
            item.title.contains(term, ignoreCase = true) -> 2
            item.alternateTitle.contains(term, ignoreCase = true) -> 3
            item.subtitle.contains(term, ignoreCase = true) -> 4
            item.guide?.occasions?.any {
                it.en.contains(term, ignoreCase = true) || it.fil.contains(term, ignoreCase = true)
            } == true -> 5
            item.cues.any { it.text.contains(term, ignoreCase = true) } -> 6
            else -> return@mapNotNull null
        }
        priority to item
    }.sortedBy { it.first }.map { it.second }.distinctBy { it.favoriteKey }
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
