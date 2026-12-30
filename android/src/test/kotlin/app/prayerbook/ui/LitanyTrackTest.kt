package app.prayerbook.ui

import org.junit.Assert.*
import org.junit.Test

class LitanyTrackTest {
    private val heights = intArrayOf(120, 200, 160)

    @Test fun theHighlightInterpolatesAtTheViewportCenterWhileTheWholeListTravelsTogether() {
        val start = LitanyTrack(heights, 600, 1, 0f)
        val half = LitanyTrack(heights, 600, 1, .5f)
        val end = LitanyTrack(heights, 600, 1, 1f)
        assertArrayEquals(intArrayOf(240, 360, 560), start.top)
        assertArrayEquals(intArrayOf(160, 280, 480), half.top)
        assertArrayEquals(intArrayOf(80, 200, 400), end.top)
        assertEquals(120, start.highlight)
        assertEquals(160, half.highlight)
        assertEquals(200, end.highlight)
        assertEquals(start.scale(0), end.scale(1), 0f)
        assertEquals(half.scale(0), half.scale(1), 0f)
    }

    @Test fun retargetingMidSlideHasNoDiscontinuityEvenWhenTheRowWindowMoves() {
        val forward = LitanyTrack(heights, 600, 2, 1.25f)
        val reversed = LitanyTrack(intArrayOf(200, 160), 600, 0, .25f)
        assertEquals(forward.top[1], reversed.top[0])
        assertEquals(forward.top[2], reversed.top[1])
        assertEquals(forward.highlight, reversed.highlight)
        assertEquals(forward.scale(1), reversed.scale(0), 0f)
    }

    @Test fun oneInvocationCanUseTheFullViewportAndScrollWithoutScalingOrOverlappingNeighbors() {
        val wrapped = intArrayOf(132, 844)
        val closing = LitanyTrack(wrapped, 460, 1, .2f)
        assertTrue(closing.fullPage)
        assertEquals(844, closing.height)
        assertEquals(844, closing.highlight)
        assertEquals(0, closing.top[1])
        assertEquals(1f, closing.scale(1), 0f)
        val previous = LitanyTrack(wrapped, 460, 0, .9f)
        assertFalse(previous.fullPage)
        assertEquals(164, previous.top[0])
        assertEquals(132, previous.highlight)
    }

    @Test fun theOnlyRowAndTheFinalRowAreCenteredWithoutANextRow() {
        val single = LitanyTrack(intArrayOf(140), 500, 0, 0f)
        assertArrayEquals(intArrayOf(180), single.top)
        assertEquals(140, single.highlight)
        val final = LitanyTrack(heights, 500, 2, 2f)
        assertEquals(170, final.top[2])
        assertEquals(160, final.highlight)
    }
}
