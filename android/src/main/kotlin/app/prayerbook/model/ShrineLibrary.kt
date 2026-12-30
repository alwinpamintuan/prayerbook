package app.prayerbook.model

import prayerbook.core.BookletId
import prayerbook.core.BookletSpec

/** One view over three installed albums. The original item IDs still own favorites and progress. */
internal class ShrineLibrary(shelf: Shelf, shelves: List<Shelf>) {
    private val candidates = shelf.items + shelves.find { it.id == NOVENAS }?.items.orEmpty()
    private val sources = candidates.mapNotNull { item ->
        item.bookletSpec()?.takeIf { it.id.isShrine }?.let { (it.id to it.day) to item }
    }.toMap()

    val rows = sources.entries.groupBy { it.key.first }.mapValues { (_, entries) ->
        entries.minBy { it.key.second }.value
    }
    private val linkedSeries = rows.values.mapNotNull { it.part?.series?.name }.toSet()

    // If one day is a recording, a link or a new format, keep the whole series accessible
    // through its normal day list. Never hide the other entries of a replacement album.
    val extras = shelf.items.filter { item ->
        item.bookletSpec() == null && item.part?.series?.name !in linkedSeries
    }
    val litanies = shelves.find { it.id == LITANIES }?.items.orEmpty().filter { item ->
        item.id.substringAfterLast('/') in setOf("loreto", "sacred-heart", "saints") &&
            item.guide?.privateReading != true && item.part == null
    }
    private val sacredHeart = shelves.sacredHeartLitany()

    fun source(spec: BookletSpec) = sources[spec.id to spec.day]

    fun linked(spec: BookletSpec) = sacredHeart.takeIf { spec.id == BookletId.FIRST_FRIDAY }

    fun available(mark: BookletMark) = source(mark.spec)?.revision == mark.revision &&
        (linked(mark.spec)?.revision ?: 0) == mark.litanyRevision
}

/** Only a public, text-based Sacred Heart litany can replace the prayer inside First Friday. */
internal fun List<Shelf>.sacredHeartLitany() = find { it.id == LITANIES }?.items?.find {
    it.id == "pack/$LITANIES/sacred-heart" && it.guide?.privateReading != true && it.part == null &&
        it.bookLayout()?.style == BookStyle.LITANY
}

