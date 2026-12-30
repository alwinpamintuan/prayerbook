package app.prayerbook.model

import prayerbook.core.*

/** A bookmark may be offered only if its exact source, linked prayers and page still exist. */
internal data class SavedBooklet(
    val mark: BookletMark,
    val source: Item?,
    val way: StationOrder?,
    val label: String,
) {
    val id get() = mark.spec.id
    val title get() = label.substringBefore(" · ")
    val detail get() = label.substringAfter(" · ", "")
    val item get() = when (id) {
        BookletId.WAY -> way?.items?.find { it.id.substringAfterLast('/') == mark.place.section }
        BookletId.HOLY_HOUR -> null // shares the short visit's source but never its progress
        else -> source
    }
}

/** Same rules for Today, all saved places, and each of the three collections. */
internal fun savedBooklets(
    shelves: List<Shelf>, language: Language, marks: List<BookletMark>, reading: ReadingProgress? = null,
): List<SavedBooklet> {
    if (marks.isEmpty() && (reading?.station ?: 0) == 0) return emptyList()
    val departed = shelves.find { it.id == DEPARTED }
    val shrines by lazy { shelves.find { it.id == SHRINES }?.let { ShrineLibrary(it, shelves) } }
    val cross by lazy { CrossLibrary(shelves) }
    val legacy = if (reading != null && reading.station != 0 && marks.none { it.spec.id == BookletId.WAY })
        cross.way?.legacy(reading) else null
    return (marks + listOfNotNull(legacy)).mapNotNull { mark ->
        val spec = mark.spec
        val id = spec.id
        val item = when {
            id.isCross -> cross.rows[id] ?: return@mapNotNull null
            id.isShrine -> shrines?.source(spec) ?: return@mapNotNull null
            departed == null -> return@mapNotNull null
            id in standaloneDeparted -> null
            else -> departed.sourceFor(spec) ?: return@mapNotNull null
        }
        val linked = if (id == BookletId.FIRST_FRIDAY) shrines?.linked(spec) else null
        val way = if (id == BookletId.WAY) cross.way else null
        val revision = item?.revision ?: 0
        val linkedRevision = linked?.revision ?: 0
        if (revision != mark.revision || linkedRevision != mark.litanyRevision) return@mapNotNull null
        val sections = spec.sections(language, item, linked, way)
        if (!mark.matches(sections, revision, linkedRevision)) return@mapNotNull null
        SavedBooklet(mark, item, way, mark.label(language, sections))
    }
}
