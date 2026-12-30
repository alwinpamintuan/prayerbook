package app.prayerbook.ui

import org.junit.Assert.*
import org.junit.Test

class ReaderLinesTest {
    private val lines = listOf(
        ReaderLine(50, 75), ReaderLine(75, 125), ReaderLine(125, 175),
        ReaderLine(200, 225), ReaderLine(225, 275), ReaderLine(275, 325),
    )

    @Test fun onlyPartialLinesAreHiddenAndTheLastCompleteLineRepeats() {
        assertEquals(ReaderLine(0, 125), lines.visibleWindow(0, 150))
        assertEquals(75, lines.nextLineOffset(0, 150))
        assertEquals(ReaderLine(0, 150), lines.visibleWindow(75, 150))
        assertEquals(200, lines.nextLineOffset(75, 150))
        assertEquals(ReaderLine(15, 120), lines.visibleWindow(60, 120))
        assertEquals(125, lines.nextLineOffset(60, 120))
    }

    @Test fun oneLinePagesAndShortWindowsAlwaysPermitForwardProgress() {
        assertEquals(125, lines.nextLineOffset(75, 50))
        assertEquals(125, lines.nextLineOffset(75, 55))
        assertEquals(ReaderLine(0, 20), lines.visibleWindow(80, 20))
        assertNull(lines.nextLineOffset(80, 20))
        assertNull(emptyList<ReaderLine>().nextLineOffset(0, 100))
        assertEquals(ReaderLine(0, 100), emptyList<ReaderLine>().visibleWindow(0, 100))
    }

    @Test fun varyingReadingHeightsRevealEveryLineBeforeOfferingTheNextPrayer() {
        val inset = 12
        for (height in 50..230) {
            val max = lines.last().bottom + inset - height
            var position = 0
            val seen = mutableSetOf<ReaderLine>()
            while (true) {
                val window = lines.visibleWindow(position, height)
                seen += lines.filter { it.top >= position + window.top && it.bottom <= position + window.bottom }
                if (!hasUnreadContent(max, position, inset)) break
                val next = lines.nextLineOffset(position, height) ?: (position + height * 4 / 5)
                assertTrue(next > position)
                position = next.coerceAtMost(max)
            }
            assertEquals("Height $height", lines.toSet(), seen)
        }
    }
}
