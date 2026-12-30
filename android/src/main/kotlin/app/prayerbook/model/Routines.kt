package app.prayerbook.model

import app.prayerbook.data.Preferences
import prayerbook.core.Language
import prayerbook.core.Prayers
import java.time.LocalDate

internal enum class RoutineMoment { MORNING, MERCY, EVENING }

internal data class Routine(
    val id: String,
    val name: String,
    val moment: RoutineMoment,
    val ids: List<String>,
) {
    init {
        require(name.length <= NAME_LIMIT && ids.isNotEmpty() && ids.none { it.isBlank() })
        require(ids.distinct().size == ids.size)
    }

    companion object {
        const val NAME_LIMIT = 60
    }

    fun title(language: Language): String = name.ifBlank {
        when (id) {
            "morning" -> language.pick("Morning Prayer", "Dasal sa Umaga")
            "mercy" -> language.pick("Divine Mercy", "Banal na Awa")
            "evening" -> language.pick("Evening Rosary", "Rosaryo sa Gabi")
            else -> language.pick("My routine", "Debosyon ko")
        }
    }
}

// A daily slot follows the calendar until a session starts. A named mystery is always fixed.
internal const val DAILY_ROSARY = "rosary"

internal val starterRoutines = listOf(
    Routine("morning", "", RoutineMoment.MORNING, listOf(
        "pack/prayerbook.everyday/morning-offering", "our-father", "guardian-angel",
        "pack/prayerbook.family/children"
    )),
    Routine("mercy", "", RoutineMoment.MERCY, listOf(
        "three-oclock", "chaplet", "pack/prayerbook.healing/sick"
    )),
    Routine("evening", "", RoutineMoment.EVENING, listOf(
        DAILY_ROSARY, "pack/prayerbook.litanies/loreto", "pack/prayerbook.family/michael",
        "pack/prayerbook.everyday/night-prayer"
    )),
)

internal data class RoutinePosition(
    val step: Int,
    val page: Int,
    val updatedAt: Long = System.currentTimeMillis(),
)

/** A bookmark is for one routine, even when two routines include the same prayer. */
internal data class RoutineMark(
    val position: RoutinePosition,
    val prayerId: String,
    val revision: Int,
    val pageCount: Int,
    val rosary: String?,
)

internal data class RoutineView(
    val routine: Routine,
    val items: List<Item>,
    val saved: RoutinePosition?,
    val missing: Set<String> = emptySet(),
    val revised: Boolean = false,
    private val blockedBookmark: Boolean = false,
) {
    val available get() = missing.isEmpty() && items.size == routine.ids.size
    // A missing or private entry blocks resume, but its bookmark still needs protection on edit.
    val hasBookmark get() = saved != null || blockedBookmark

    /** Keep unavailable slots in the visible order without loading their original titles. */
    fun orderedPrayers(): List<Item?> {
        if (available) return items
        val availableItems = items.iterator()
        return routine.ids.map { if (it in missing) null else availableItems.next() }
    }

    fun mark(position: RoutinePosition, pageCount: Int): RoutineMark {
        val item = items[position.step]
        return RoutineMark(position, item.id, item.revision, pageCount,
            items.getOrNull(routine.ids.indexOf(DAILY_ROSARY))?.id)
    }

    fun progressLabel(language: Language, compact: Boolean = false, position: RoutinePosition? = null): String {
        // An open session supplies its current position, independent of the bookmark it started from.
        val (step, page) = position ?: saved ?: return ""
        if (position == null && revised)
            return language.pick("Updated · Start from beginning", "Binago · Magsimula sa umpisa")
        val item = items[step]
        val book = item.bookLayout()
        val pages = item.routinePages(book)
        val cue = pages[page].first()
        val decade = cue.decade
        val bead = cue.bead
        return when {
            decade == 0 && bead > 0 -> language.pick("Opening · Bead $bead", "Simula · Butil $bead")
            compact && decade > 0 && bead > 0 -> language.pick(
                "Decade $decade · Bead $bead", "Dekada $decade · Butil $bead")
            decade > 0 && bead > 0 -> language.pick(
                "Decade $decade · Bead $bead of 10", "Dekada $decade · Butil $bead sa 10")
            book?.style == BookStyle.LITANY -> {
                if (compact) language.pick("${page + 1} of ${pages.size}", "${page + 1} sa ${pages.size}")
                else language.invocationLabel(page + 1, pages.size)
            }
            pages.size > 1 -> cue.title.ifBlank { language.pick("Page ${page + 1}", "Pahina ${page + 1}") }
            else -> language.pick("Prayer ${step + 1} of ${items.size}", "Dasal ${step + 1} sa ${items.size}")
        }
    }
}

internal fun routineChoices(shelves: List<Shelf>, prefs: Preferences, date: LocalDate): Map<String, Item> =
    buildMap {
        val today = Prayers.today(date, prefs.seasonal)
        val dailyId = "rosary-${today.name.lowercase()}"
        for (shelf in shelves) for (item in shelf.items) {
            if (!item.canShowOnToday || item.part != null || item.cues.isEmpty()) continue
            if (item.id == dailyId) put(DAILY_ROSARY, item)
            putIfAbsent(item.id, item)
        }
    }

internal fun Routine.resolve(choices: Map<String, Item>, mark: RoutineMark?): RoutineView {
    val missing = mutableSetOf<String>()
    val items = ids.mapNotNull { key ->
        val actual = if (key == DAILY_ROSARY) mark?.rosary ?: key else key
        choices[actual].also { if (it == null) missing.add(key) }
    }
    if (mark == null) return RoutineView(this, items, null, missing)
    val position = mark.position.takeIf {
        missing.isEmpty() && items.getOrNull(it.step)?.id == mark.prayerId
    }
    // Never reinterpret a page number against an edited Studio prayer.
    val revised = if (position != null) {
        val item = items[position.step]
        val count = item.routinePages().size
        item.revision != mark.revision || count != mark.pageCount || position.page !in 0 until count
    } else false
    return RoutineView(this, items, if (revised) position?.copy(page = 0) else position,
        missing, revised, blockedBookmark = position == null)
}
