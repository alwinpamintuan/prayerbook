package app.prayerbook.model

import app.prayerbook.data.DAILY_PIN_COUNT
import prayerbook.pack.Rhythm
import java.time.LocalDate

internal val Item.canShowOnToday get() = youtube == null && guide?.privateReading != true

/** Index keys are stable across language switches and Studio revisions. A pin picks a specific
 * prayer, so a user may intentionally pin different mysteries or days of the same series. */
internal class DailyChoices(shelves: List<Shelf>, date: LocalDate) {
    val available = buildMap<String, PrayerMatch> {
        for (shelf in shelves) for (item in shelf.items) {
            if (item.canShowOnToday) putIfAbsent(item.favoriteKey, PrayerMatch(shelf, item))
        }
    }
    private val defaults = dailyShortcuts(shelves, date)

    fun resolve(pins: List<String?>): List<PrayerMatch> {
        // Reserve explicit choices first. An unavailable item can return in a future revision.
        val used = mutableSetOf<String>()
        val slots = MutableList(DAILY_PIN_COUNT) { index ->
            pins.getOrNull(index)?.let { available[it] }?.takeIf { used.add(it.item.favoriteKey) }
        }
        fun fill(index: Int, match: PrayerMatch?) {
            if (slots[index] == null && match != null && used.add(match.item.favoriteKey)) slots[index] = match
        }
        slots.indices.forEach { fill(it, defaults.getOrNull(it)) }
        val fallback = (defaults + available.values.filter { it.shelf.id == Collection.FAMILIAR.name })
            .filterNot { it.item.favoriteKey in used }.iterator()
        for (index in slots.indices) if (slots[index] == null && fallback.hasNext()) fill(index, fallback.next())
        return slots.filterNotNull()
    }

    /** Choosing an already visible prayer swaps the two positions. Keep untouched slots automatic. */
    fun replace(pins: List<String?>, position: Int, key: String): List<String?> {
        val shown = resolve(pins)
        if (position !in shown.indices || key !in available) return pins
        val old = shown[position].item.favoriteKey
        if (key == old) return pins
        val other = shown.indexOfFirst { it.item.favoriteKey == key }
        return MutableList(DAILY_PIN_COUNT) { pins.getOrNull(it) }.apply {
            if (other >= 0) this[other] = old
            this[position] = key
        }
    }
}

internal data class Upcoming(val match: PrayerMatch, val continuing: Boolean)

/** An open reading keeps its own edition. A new day or calendar suggestion follows the live catalog.
 * Show a series only once, including when both Divine Mercy shelves carry the same day. */
internal fun upNext(
    shelves: List<Shelf>,
    date: LocalDate,
    completed: Set<String>,
    latest: Item?,
    rosary: Item?,
    shortcuts: List<PrayerMatch>,
    priorityDay: String? = null,
): List<Upcoming> {
    val shown = shortcuts.mapTo(mutableSetOf()) { it.item.favoriteKey }
    if (rosary != null) shown.add(rosary.favoriteKey)
    val queue = linkedMapOf<String, Upcoming>()
    fun offer(match: PrayerMatch, continuing: Boolean) {
        val item = match.item
        if (!item.canShowOnToday || item.part?.key in completed) return
        if (item.favoriteKey in shown) return
        queue.putIfAbsent(match.key, Upcoming(match, continuing))
    }
    fun resume(item: Item) {
        // A revision may retire an entry while its previous edition is still being read.
        val shelf = shelves.firstOrNull { shelf -> shelf.items.any { it.id == item.id } }
            ?: shelves.firstOrNull { item.id.startsWith("pack/${it.id}/") }
            ?: shelves.firstOrNull { shelf ->
                item.canPrayMercyJourney && shelf.items.any { it.favoriteKey == item.favoriteKey }
            }
            ?: return
        if (shelf.items.any { it.favoriteKey == item.favoriteKey && !it.canShowOnToday }) return
        offer(PrayerMatch(shelf, item), continuing = true)
    }
    // Returning after a day promotes only the first unfinished, available day.
    // A bookmark for that exact day still owns its saved edition.
    val next = nextReadings(shelves, completed)
    if (priorityDay != null && latest?.part?.key != priorityDay) {
        next.firstOrNull { it.part?.key == priorityDay }?.let(::resume)
    }
    latest?.let(::resume)
    next.forEach(::resume)
    val calendar = suggestions(shelves, date)
    for (suggestion in calendar) offer(suggestion, continuing = false)

    // Reserve the second visible place for today's observance. Keep the saved day
    // when a recurring devotion is already in progress, and keep every other row.
    val rows = queue.values.toMutableList()
    if (rows.size > 2 && rows.first().continuing) {
        val observance = calendar.firstOrNull {
            it.item.guide?.rhythm != Rhythm.DAILY && it.key in queue
        }
        val position = rows.indexOfFirst { it.match.key == observance?.key }
        if (position > 1) rows.add(1, rows.removeAt(position))
    }
    return rows
}
