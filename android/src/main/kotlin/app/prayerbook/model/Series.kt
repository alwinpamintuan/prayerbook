package app.prayerbook.model

import prayerbook.core.Language
import prayerbook.pack.SeriesDay

/**
 * The five original sequences use their historical bookmark names. Studio sequences
 * use an album-scoped ID. Their translated titles can change without losing a day.
 */
@ConsistentCopyVisibility
data class Series private constructor(
    val name: String,
    private val en: String,
    private val fil: String,
    val length: Int,
    internal val prefix: String = "",
) {
    val fromStudio get() = prefix.isEmpty()
    internal val isSantoNino get() = name == "pack/prayerbook.shrines/santo-nino"

    fun title(language: Language) = language.pick(en, fil)
    fun part(number: Int) = Part(this, number)
    fun nextDay(completed: Set<String>, available: List<Int> = (1..length).toList()): Int? =
        available.asSequence().filterNot { part(it).key in completed }.minOrNull()

    companion object {
        val MERCY = Series("MERCY", "Divine Mercy", "Banal na Awa", 9, "pack/prayerbook.novenas/mercy-")
        val JOSEPH = Series("JOSEPH", "Saint Joseph", "San Jose", 9, "pack/prayerbook.novenas/joseph-")
        val JUDE = Series("JUDE", "Saint Jude", "San Judas Tadeo", 9, "pack/prayerbook.novenas/jude-")
        val SIMBANG = Series("SIMBANG", "Simbang Gabi", "Simbang Gabi", 9, "pack/prayerbook.filipino/simbang-gabi-")
        val STATIONS = Series("STATIONS", "Stations of the Cross", "Daan ng Krus", 14, "pack/prayerbook.stations/station-")
        val entries = listOf(MERCY, JOSEPH, JUDE, SIMBANG, STATIONS)

        internal fun studio(itemId: String, day: SeriesDay): Series {
            val album = itemId.substringBeforeLast('/')
            return Series("$album/${day.id}", day.titleEn, day.titleFil, day.total)
        }
    }
}

data class Part(val series: Series, val number: Int) {
    val key = "${series.name}/$number"

    internal fun positionLabel(language: Language) = when (series) {
        Series.STATIONS -> language.pick("Station $number of ${series.length}", "Estasyon $number sa ${series.length}")
        else -> language.pick("Day $number of ${series.length}", "Araw $number sa ${series.length}")
    }

    companion object {
        fun of(id: String): Part? {
            val original = id.startsWith("novena-")
            val series = if (original) Series.MERCY else Series.entries.find { id.startsWith(it.prefix) }
                ?: return null
            val suffix = id.removePrefix(if (original) "novena-" else series.prefix)
            val number = suffix.toIntOrNull()?.takeIf { it in 1..series.length } ?: return null
            val width = if (series == Series.STATIONS) 2 else 1
            return if (number.toString().padStart(width, '0') == suffix) series.part(number) else null
        }
    }
}

val Item.part: Part? get() {
    if (guide?.privateReading == true) return null
    val day = guide?.day ?: return Part.of(id)
    return Series.studio(id, day).part(day.number)
}

// Studio revisions of older collections can contain a subset of the original days.
internal fun Shelf.parts(series: Series) = items.mapNotNull { it.part }.filter { it.series.name == series.name }

internal fun Shelf.nextDay(series: Series, prayed: Set<String>) =
    series.nextDay(prayed, parts(series).map { it.number })

// The nine Mercy days have been favoritable since the first family build.
val Item.favoriteKey: String get() = part?.takeIf { it.series == Series.MERCY }?.let { "novena-${it.number}" } ?: id

/** A missed day stays next. Switching languages or visiting Mercy from two shelves never adds a second row. */
internal fun nextReadings(shelves: List<Shelf>, completed: Set<String>): List<Item> {
    if (completed.isEmpty()) return emptyList()
    // Studio can retire the day just finished or rename its series without changing its ID.
    val active = completed.mapTo(mutableSetOf()) { it.substringBeforeLast('/') }
    val readings = shelves.flatMap { it.items }.mapNotNull { item ->
        item.part?.takeIf { it.series != Series.STATIONS && it.series.name in active }?.let { it to item }
    }.toMap()
    return readings.keys.groupBy { it.series }.mapNotNull { (series, days) ->
        val next = series.nextDay(completed, days.map { it.number }) ?: return@mapNotNull null
        readings[series.part(next)]
    }
}
