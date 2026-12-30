package app.prayerbook.model

import androidx.compose.runtime.*
import app.prayerbook.data.BookletStore
import app.prayerbook.data.PrayerMode
import prayerbook.core.*

/** The section ID, unlike a flattened page number, survives a change of language. */
internal data class BookletPlace(val section: String, val page: Int = 0)

internal data class BookletMark(
    val spec: BookletSpec,
    val place: BookletPlace,
    val revision: Int,
    val count: Int,
    val litanyRevision: Int = 0,
) {
    fun matches(sections: List<BookletSection>, edition: Int, linkedRevision: Int = 0): Boolean {
        val pages = sections.find { it.id == place.section }?.pages ?: return false
        return edition == revision && linkedRevision == litanyRevision &&
            count == pages.size && place.page in pages.indices
    }

    // Only closed identifiers and positions. No text, names or timestamps are stored.
    fun encode() = listOf(spec.id, spec.mode, spec.mystery, spec.includeLitany, spec.day,
        place.section, place.page, revision, count, litanyRevision).joinToString("|")

    companion object {
        fun decode(value: String): BookletMark? {
            val parts = value.split('|')
            // 0.9.2 had no linked album. Keep all of its saved places readable.
            if (parts.size !in 9..10) return null
            return try {
                val spec = BookletSpec(BookletId.valueOf(parts[0]), UndasMode.valueOf(parts[1]),
                    Mystery.valueOf(parts[2]), parts[3].toBooleanStrict(), parts[4].toInt())
                BookletMark(spec, BookletPlace(parts[5], parts[6].toInt()), parts[7].toInt(), parts[8].toInt(),
                    parts.getOrNull(9)?.toInt() ?: 0)
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }
}

internal enum class BookletPhase { CHOOSE, READ, AMEN }

internal class BookletSession(
    initial: BookletSpec,
    private val store: BookletStore,
    val source: Item?,
    resume: BookletMark? = null,
    val litany: Item? = null,
    val way: StationOrder? = null,
    val requestedStation: Int? = null,
    private val reading: ReadingProgress? = null,
    legacy: BookletMark? = null,
) {
    var spec by mutableStateOf(initial)
        private set
    val hasOutline = when (initial.id) {
        BookletId.UNDAS, BookletId.WAY, BookletId.HOLY_HOUR, BookletId.WAKE, BookletId.FORTIETH_DAY,
        BookletId.ANNIVERSARY, BookletId.MEMORIAL, BookletId.ROSARY -> true
        else -> initial.id.isShrine && !initial.id.isNovena
    }
    var phase by mutableStateOf(if (hasOutline && resume == null && requestedStation == null)
        BookletPhase.CHOOSE else BookletPhase.READ)
        private set
    // Retain an in-session return point when visiting a different part of the same booklet.
    private var rosaryReturn by mutableStateOf<Pair<BookletSpec, BookletPlace>?>(null)
    val rosaryPlace get() = rosaryReturn?.takeIf { it.first == spec }?.second
    var rosaryMode by mutableStateOf(PrayerMode.CONTEMPLATIVE)

    var place by mutableStateOf(resume?.place)
        private set
    var previous by mutableStateOf(if (resume == null) store.previous(initial) ?: legacy else null)
        private set
    var markedDay by mutableStateOf(false)
        private set

    init {
        if (resume != null) {
            rememberRosary(resume.place)
            save(resume)
        }
    }

    /** Keep Today and Search on the same source item as the booklet. A Holy Hour
     * shares its text with the visit but must never move the visit's bookmark. */
    private fun save(mark: BookletMark?) {
        store.update(spec, mark)
        if (reading == null || source == null) return
        when {
            way != null -> {
                val item = way.items.find { it.id.substringAfterLast('/') == mark?.place?.section }
                if (item != null) reading.mark(item, 0)
                else if (reading.station != 0) reading.mark(source, null)
            }
            spec.id == BookletId.VISIT -> {
                val step = mark?.place?.section?.removePrefix("visit-")?.toIntOrNull()
                reading.mark(source, step?.minus(1))
            }
            // Keep a pre-booklet place until a new position has actually been chosen.
            spec.id != BookletId.HOLY_HOUR && reading.started(source) -> reading.mark(source, null)
        }
    }

    fun resolvePrevious(continueReading: Boolean) {
        val mark = previous ?: return
        previous = null
        if (continueReading) {
            spec = mark.spec
            place = mark.place
            rememberRosary(mark.place)
            phase = BookletPhase.READ
            save(mark)
        }
    }

    private var readingSpec by mutableStateOf<BookletSpec?>(null)
    val inspecting get() = readingSpec != null

    /** Only selecting a passage or starting a new sequence changes the stored place. */
    fun inspectOutline() {
        if (hasOutline && phase == BookletPhase.READ) {
            readingSpec = spec
            phase = BookletPhase.CHOOSE
        }
    }

    fun returnToPrayer() {
        spec = readingSpec ?: return
        readingSpec = null
        phase = BookletPhase.READ
    }

    fun configure(choice: BookletSpec) {
        require(choice.id == spec.id && choice.day == spec.day)
        if (phase == BookletPhase.CHOOSE) spec = choice
    }

    private fun rememberRosary(target: BookletPlace) {
        if (target.section == "rosary") rosaryReturn = spec to target
    }

    fun go(section: BookletSection, page: Int = 0) {
        if (page !in section.pages.indices) return
        readingSpec = null
        val target = BookletPlace(section.id, page)
        rememberRosary(target)
        place = target
        phase = BookletPhase.READ
        save(BookletMark(spec, target, source?.revision ?: 0, section.pages.size, litany?.revision ?: 0))
    }

    fun finish(marked: Boolean = false) {
        markedDay = marked
        rosaryReturn = null
        phase = BookletPhase.AMEN
        save(null)
    }
}

internal fun List<BookletSection>.adjacent(place: BookletPlace, forward: Boolean): BookletPlace? {
    val index = indexOfFirst { it.id == place.section }
    val section = getOrNull(index) ?: return null
    val delta = if (forward) 1 else -1
    if (place.page + delta in section.pages.indices) return place.copy(page = place.page + delta)
    val next = getOrNull(index + delta) ?: return null
    return BookletPlace(next.id, if (forward) 0 else next.pages.lastIndex)
}
