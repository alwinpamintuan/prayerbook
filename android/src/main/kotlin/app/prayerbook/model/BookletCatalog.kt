package app.prayerbook.model

import prayerbook.core.*

internal const val DEPARTED = "prayerbook.departed"
internal const val SHRINES = "prayerbook.shrines"
internal const val NOVENAS = "prayerbook.novenas"
internal const val LITANIES = "prayerbook.litanies"
private const val PREFIX = "pack/$DEPARTED/"

/** Booklet sources are pack items. Preserve the owning album when loading another language. */
internal val Item.albumId get() = id.substringAfter("pack/").substringBefore('/')

internal val Item.bookletText get() =
    media == null && youtube == null && cues.isNotEmpty() && guide?.privateReading != true

internal val standaloneDeparted = listOf(BookletId.ROSARY, BookletId.LITANY, BookletId.REST, BookletId.MEMORIAL)

/** Standalone booklets have no Studio item, so search their bilingual titles separately. */
internal fun findBooklets(query: String): List<BookletId> {
    val term = query.trim()
    if (term.isEmpty()) return emptyList()
    return standaloneDeparted.filter { id ->
        Language.entries.any { DepartedBooklets.title(id, it).contains(term, ignoreCase = true) }
    }
}

internal fun Item.departedSpec(): BookletSpec? {
    if (!id.startsWith(PREFIX) || !bookletText) return null
    val key = id.removePrefix(PREFIX)
    if (key.startsWith("pasiyam-")) {
        val day = part ?: return null
        if (day.series.length != 9 || key != "pasiyam-${day.number}") return null
        return BookletSpec(BookletId.PASIYAM, day = day.number)
    }
    if (part != null) return null
    val book = when (key) {
        "undas" -> BookletId.UNDAS
        "wake" -> BookletId.WAKE
        "fortieth-day" -> BookletId.FORTIETH_DAY
        "anniversary" -> BookletId.ANNIVERSARY
        else -> return null
    }
    return BookletSpec(book)
}

internal fun Item.bookletSpec(): BookletSpec? {
    if (id.startsWith(PREFIX)) return departedSpec()
    if (!bookletText) return null
    if (id.startsWith("pack/$EUCHARIST/")) return eucharisticPrayer()?.let { BookletSpec(it) }
    val day = part
    if (day != null) {
        if (day.series.length != 9 || day.number !in 1..9) return null
        val book = when {
            day.series.isSantoNino && id == "pack/$SHRINES/santo-nino-${day.number}" -> BookletId.SANTO_NINO
            day.series == Series.JOSEPH && id == "${Series.JOSEPH.prefix}${day.number}" -> BookletId.JOSEPH
            day.series == Series.JUDE && id == "${Series.JUDE.prefix}${day.number}" -> BookletId.JUDE
            else -> return null
        }
        return BookletSpec(book, day = day.number)
    }
    val book = when (id) {
        "pack/$SHRINES/baclaran" -> BookletId.BACLARAN
        "pack/$SHRINES/quiapo" -> BookletId.QUIAPO
        "pack/$SHRINES/cebu" -> BookletId.CEBU
        "pack/$SHRINES/first-friday" -> BookletId.FIRST_FRIDAY
        "pack/$SHRINES/first-saturday" -> BookletId.FIRST_SATURDAY
        else -> return null
    }
    return BookletSpec(book)
}

internal fun Shelf.sourceFor(spec: BookletSpec) = items.firstOrNull { item ->
    val source = item.bookletSpec()
    source?.id == spec.id && source.day == spec.day
}

internal fun BookletSpec.sections(
    language: Language, item: Item?, litany: Item? = null, way: StationOrder? = null,
) = when {
    id.isCross -> CrossBooklets.sections(this, language, item?.cues.orEmpty(), item?.title, way?.readings.orEmpty())
    id.isShrine -> ShrineBooklets.sections(this, language, item?.cues.orEmpty(),
        litany?.cues.orEmpty(), sourceTitle = item?.title)
    else -> DepartedBooklets.sections(this, language, item?.cues.orEmpty())
}

internal fun BookletSpec.name(language: Language) = when (id) {
    BookletId.UNDAS -> "Undas"
    BookletId.PASIYAM -> language.pick("Pasiyam · Day $day", "Pasiyam · Araw $day")
    else -> when {
        id.isCross -> CrossBooklets.title(id, language)
        id.isShrine -> ShrineBooklets.title(id, language)
        else -> DepartedBooklets.title(id, language)
    }
}

/** Migrate a bookmark only from the exact source edition. Monthly reflections now read
 * as one continuous prayer, so any previous paragraph returns to the whole reflection. */
internal fun Item.legacyBookletMark(spec: BookletSpec, index: Int, litany: Item?): BookletMark? {
    val id = when (spec.id) {
        BookletId.WAKE -> "wake"
        BookletId.BACLARAN, BookletId.QUIAPO, BookletId.CEBU -> "devotion"
        BookletId.FIRST_FRIDAY, BookletId.FIRST_SATURDAY -> "reparation"
        BookletId.VISIT -> "visit-${index + 1}"
        else -> return null
    }
    val section = spec.sections(language, this, litany).firstOrNull { it.id == id } ?: return null
    val page = if (id == "reparation" || spec.id == BookletId.VISIT) 0 else index
    if (page !in section.pages.indices) return null
    return BookletMark(spec, BookletPlace(id, page), revision, section.pages.size, litany?.revision ?: 0)
}

internal fun BookletMark.label(language: Language, sections: List<BookletSection>): String {
    val name = spec.name(language)
    val section = sections.first { it.id == place.section }
    val cue = section.pages[place.page].first()
    val index = place.page + 1
    val count = section.pages.size
    if (section.station > 0) {
        return Series.STATIONS.part(section.station).positionLabel(language) + " · " + section.title
    }
    if (spec.id == BookletId.VISIT) {
        val n = sections.indexOf(section) + 1
        val position = language.pick("$n of ${sections.size}", "$n sa ${sections.size}")
        return listOf(name, section.title, position.replace(' ', '\u00A0')).distinct().joinToString(" · ")
    }
    val step = when {
        spec.id == BookletId.HOLY_HOUR && section.minutes > 0 -> cue.text
        cue.bead > 0 -> language.pick("Bead ${cue.bead}", "Butil ${cue.bead}")
        section.kind == BookletKind.ROSARY -> cue.title
        count > 1 -> language.pick("$index of $count", "$index sa $count").replace(' ', '\u00A0')
        else -> null
    }
    val detail = when {
        spec.id.isNovena -> language.pick("Day ${spec.day}", "Araw ${spec.day}")
        spec.id == BookletId.UNDAS && spec.mode == UndasMode.FAMILY ->
            language.pick("Family prayer", "Panalangin ng pamilya")
        spec.id == BookletId.UNDAS && spec.mode == UndasMode.SHORT ->
            language.pick("Short prayer", "Maikling panalangin")
        sections.any { it.kind == BookletKind.ROSARY } -> spec.mystery.title(language)
        else -> null
    }
    return listOfNotNull(name, detail, cue.mystery ?: section.outlineTitle(language), step)
        .distinct().joinToString(" · ")
}
