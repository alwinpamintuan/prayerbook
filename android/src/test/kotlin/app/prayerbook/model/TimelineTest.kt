package app.prayerbook.model

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class TimelineTest {
    @Test fun shippedCueTableMatchesBothPhrases() {
        val times = File("src/main/assets/voices/en/hail-mary.json")
            .readText().trim().removeSurrounding("[", "]").split(',').map { it.trim().toLong() }
        assertTrue(Timeline.valid(times, 2))
        assertEquals(0, Timeline.index(times, 0))
        assertEquals(0, Timeline.index(times, times[1] - 1))
        assertEquals(1, Timeline.index(times, times[1]))
        assertEquals(1, Timeline.index(times, times.last() - 1))
    }

    @Test fun rewindingAndChangingPaceUseMediaTime() {
        val timeline = listOf(0L, 500L, 2000L, 2500L)
        assertEquals(2, Timeline.index(timeline, 2100))
        assertEquals(0, Timeline.index(timeline, 100))
        assertEquals(1, Timeline.index(timeline, (2100 * .8).toLong()))
        assertEquals(-1, Timeline.index(emptyList(), 0))
        assertEquals(-1, Timeline.index(listOf(250L), 10))
    }

    @Test fun rejectOverlapsMissingAudioAndMisalignedTables() {
        assertFalse(Timeline.valid(listOf(0, 1, 1), 2))
        assertFalse(Timeline.valid(listOf(0, 20, 5), 2))
        assertFalse(Timeline.valid(listOf(2, 3), 1))
        assertFalse(Timeline.valid(listOf(0, 1), 2))
    }
}
