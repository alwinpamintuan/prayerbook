package app.prayerbook.ui

import org.junit.Assert.*
import org.junit.Test

class ReaderRepliesTest {
    private val prayer = listOf(
        ReaderLine(20, 60), ReaderLine(60, 100),
        ReaderLine(130, 155, keepUntil = 250), ReaderLine(160, 205), ReaderLine(205, 250),
        ReaderLine(280, 320),
    )

    @Test fun shortResponseMovesWithItsLabelWhenItWouldBeSplit() {
        assertEquals(ReaderLine(0, 100), prayer.visibleWindow(0, 230))
        assertEquals(130, prayer.nextLineOffset(0, 230))
        assertEquals(ReaderLine(0, 230), prayer.visibleWindow(130, 230))
        assertEquals(ReaderLine(0, 250), prayer.visibleWindow(0, 250))
    }

    @Test fun tooTallResponsesUseOrdinaryLineBreaksAndManualScrollingStillWorks() {
        // The next line begins at 160. The five-pixel label gap remains visible.
        assertEquals(ReaderLine(0, 100), prayer.visibleWindow(60, 105))
        assertEquals(130, prayer.nextLineOffset(60, 105))
        assertEquals(ReaderLine(10, 120), prayer.visibleWindow(145, 120))
    }

    @Test fun skipRepeatedContextWhenItWouldForceAnExtraStopBeforeTheResponse() {
        val verse = listOf(
            ReaderLine(20, 60), ReaderLine(60, 100), ReaderLine(100, 140), ReaderLine(140, 180),
            ReaderLine(190, 210, keepUntil = 285), ReaderLine(215, 250), ReaderLine(250, 285),
        )
        // With 150 px of room, the fourth line and the complete reply fit on the second page.
        assertEquals(140, verse.nextLineOffset(0, 150, lastPageOffset = 135))
        assertEquals(ReaderLine(0, 150), verse.visibleWindow(140, 150))
        // A taller viewport has room to repeat the previous line without an extra tap.
        assertEquals(140, verse.nextLineOffset(0, 185, lastPageOffset = 100))
    }

    @Test fun pageTurnsRevealEveryLineAcrossViewportSizes() {
        for (height in 45..320) {
            val last = prayer.last().bottom + 12 - height
            var offset = 0
            val seen = mutableSetOf<ReaderLine>()
            while (true) {
                val visible = prayer.visibleWindow(offset, height)
                seen += prayer.filter { it.top >= offset + visible.top && it.bottom <= offset + visible.bottom }
                if (!hasUnreadContent(last, offset, 12)) break
                val next = prayer.nextLineOffset(offset, height, last - 12) ?: (offset + height * 4 / 5)
                assertTrue(next > offset)
                offset = minOf(next, last)
            }
            assertEquals("Height $height", prayer.toSet(), seen)
        }
    }
}
