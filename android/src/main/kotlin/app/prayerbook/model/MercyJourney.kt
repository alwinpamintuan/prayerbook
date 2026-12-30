package app.prayerbook.model

import prayerbook.pack.guideParagraphs

/** Only text petitions in the two built-in Mercy series use the connected reader.
 * Studio's recordings, links, structured guides and private entries keep their own readers. */
internal val Item.canPrayMercyJourney: Boolean
    get() = part?.series == Series.MERCY && media == null && youtube == null &&
        !hasGuidePages && cues.isNotEmpty()

/** The original booklet has two cues. The editable edition stores both as one paragraph pair. */
internal data class MercyPetition(val title: String, val paragraphs: List<String>)

internal fun Item.mercyPetition(): MercyPetition {
    val number = requireNotNull(part).number
    val suffix = language.pick(" · Day $number", " · Araw $number")
    return MercyPetition(
        title.removeSuffix(suffix),
        cues.flatMap { guideParagraphs(it.text) }
    )
}

/** Keep the linked place only while the completion is visible. Repeating a day
 * must not offer to remove a check earned on an earlier visit. */
internal class LinkedDayEnd(
    private val item: Item,
    val newlyMarked: Boolean,
    private val position: Int?,
) {
    fun restorePlace(reading: ReadingProgress) {
        // The shared day action removes the check first. Never displace a newer reading.
        if (newlyMarked && position != null && reading.latest == null && item.part?.key !in reading.prayed) {
            reading.markMercy(item, position)
        }
    }
}

internal fun ReadingProgress.finishLinkedDay(item: Item): LinkedDayEnd {
    val end = LinkedDayEnd(item, requireNotNull(item.part).key !in prayed, mercyIndex(item))
    finishMercy(item)
    return end
}
