package app.prayerbook.ui

import app.prayerbook.data.PrayerMode
import app.prayerbook.model.Item
import app.prayerbook.model.pick
import prayerbook.core.Cue
import prayerbook.core.Language

/** The closing petitions have no small-bead number, but are separate bookmarks. */
internal fun List<Cue>.holyGodOrdinal(index: Int): Int? =
    if (this[index].id == "holy-god-lead") index - indexOfFirst { it.id == "holy-god-lead" } + 1
    else null

/** In a physical decade both the reflection and a prayer can be opened without losing the count. */
internal enum class DecadeView { ORDER, REFLECTION, TEXT }

internal enum class DevotionPage { PRAYER, MYSTERY, DECADE, TIMED, LINKED_END }

internal data class Advance(val index: Int, val pause: Boolean = false)

/** A position always counts a whole prayer in the original edition. Changing modes
 * changes the visible page, never the bookmark or the number of prayers in a decade. */
internal class DevotionPath(val groups: List<List<Cue>>) {
    val steps = groups.map { it.first() }
    private val turns = pageKeys(groups)
    private val decades = steps.indices.filter { steps[it].decade > 0 }.groupBy { steps[it].decade }

    fun page(index: Int, mode: PrayerMode, linked: Boolean = false): DevotionPage {
        val cue = steps[index]
        return when {
            linked && index == steps.lastIndex -> DevotionPage.LINKED_END
            cue.decade == 0 -> DevotionPage.PRAYER
            cue.text == cue.mystery -> DevotionPage.MYSTERY
            mode == PrayerMode.CONTEMPLATIVE -> DevotionPage.DECADE
            mode == PrayerMode.HANDS_FREE && cue.bead in 1..10 -> DevotionPage.TIMED
            else -> DevotionPage.PRAYER
        }
    }

    /** The initial announcement is always manual. Only later mysteries follow the chosen pause. */
    fun advance(index: Int, handsFree: Boolean, pauseMillis: Long?): Advance {
        val target = index + 1
        val next = steps.getOrNull(target)
        if (!handsFree || steps[index].decade <= 0 || next == null || next.text != next.mystery)
            return Advance(target)
        return when (pauseMillis) {
            null -> Advance(target)
            0L -> Advance(target + 1)
            else -> Advance(target, pause = true)
        }
    }

    fun contemplativePage(index: Int, view: DecadeView) = when (view) {
        DecadeView.ORDER -> DevotionPage.DECADE
        DecadeView.REFLECTION -> DevotionPage.MYSTERY
        DecadeView.TEXT -> page(index, PrayerMode.GUIDED)
    }

    /** Focus belongs to the whole spoken mystery, including its opening and closing prayers.
     * The silent timer, reflection and order keep their own controls. */
    fun canFocus(index: Int, page: DevotionPage, mode: PrayerMode): Boolean =
        page == DevotionPage.PRAYER && mode != PrayerMode.HANDS_FREE && steps[index].mystery != null

    /** The single Hail Mary row represents ten distinct positions, including the saved one. */
    fun openRow(index: Int, first: Int): Int {
        val current = steps[index]
        val row = steps[first]
        return if (row.bead == 1 && current.bead > 0 && row.decade == current.decade) index else first
    }

    fun closingCount(index: Int) = steps.holyGodOrdinal(index)

    fun savedPlace(index: Int, item: Item): String {
        val step = steps[index]
        val count = closingCount(index)
        return when {
            count != null -> step.title + item.language.pick(" · $count of 3", " · $count sa 3")
            step.bead > 0 -> item.placeLabel(index)
            step.decade > 0 -> item.placeLabel(index) + " · " +
                (if (step.text == step.mystery) step.text else step.title)
            index == steps.lastIndex -> item.language.pick("Closing", "Pangwakas") + " · " + step.title
            else -> step.title
        }
    }

    /** Only actual repetitions are offered for physical-bead correction. */
    fun smallBeads(index: Int): IntRange {
        val decade = decades.getValue(steps[index].decade)
        return decade.first { steps[it].bead == 1 }..decade.last { steps[it].bead == 10 }
    }

    /** Derive the destination from the next group, keeping already-localized prayer titles. */
    fun destination(index: Int, language: Language): String? {
        val current = steps[index]
        val next = steps.getOrNull(index + 1) ?: return null
        return when {
            next.bead > 0 -> null // The reader already names first and repeated beads.
            next.mystery == next.text -> language.pick("Next mystery", "Susunod na misteryo")
            current.decade > 0 && next.decade > current.decade ->
                language.pick("Next decade", "Susunod na dekada")
            current.id == next.id -> language.pick("Repeat", "Ulitin")
            current.decade > 0 && next.decade == 0 && current.mystery != null ->
                language.pick("Closing prayers", "Pangwakas na dasal")
            else -> next.title
        }
    }

    /** One physical decade at a time. For the Rosary return to its reflection.
     * The Chaplet has no announcements, so return to the previous decade's first prayer. */
    fun beforeDecade(index: Int): Int {
        val start = decades.getValue(steps[index].decade).first()
        if (steps[start].text == steps[start].mystery) return start
        val previous = (start - 1).coerceAtLeast(0)
        return decades[steps[previous].decade]?.first() ?: previous
    }

    fun afterDecade(index: Int) = decades.getValue(steps[index].decade).last() + 1

    /** Reflect is an overlay on an existing prayer. Only a fresh announcement advances. */
    fun afterReflection(index: Int, restart: Boolean = false): Int {
        val firstPrayer = beforeDecade(index) + 1
        return if (restart) firstPrayer else maxOf(index, firstPrayer)
    }

    // Keep the timer and scroll container mounted within a decade. The words of
    // identical beads do not slide, only the marker on the strand travels.
    fun motionKey(index: Int, page: DevotionPage) = page to when (page) {
        DevotionPage.TIMED, DevotionPage.DECADE -> steps[index].decade
        DevotionPage.PRAYER -> closingCount(index)?.let { index - it + 1 } ?: turns[index]
        else -> turns[index]
    }
}
