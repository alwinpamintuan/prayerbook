package app.prayerbook.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MeditationTimerTest {
    private val duration = 15 * 60_000L
    private val ready = MeditationTimer(duration)

    @Test fun waitsForAnExplicitStartAndTracksTimeAcrossSleep() {
        assertEquals(duration, ready.remaining(9_999_999L))
        val running = ready.toggle(3_000L)
        assertEquals(duration - 500_500L, running.remaining(503_500L))
        assertEquals(1L, running.remaining(3_000L + duration - 1L))
        assertEquals(0L, running.remaining(3_000L + duration))
        assertEquals(0L, running.remaining(9_999_999L))
    }

    @Test fun pauseAndResumePreserveFractionalSeconds() {
        val paused = ready.toggle(1_000L).toggle(2_234L)
        assertNull(paused.deadline)
        assertEquals(duration - 1_234L, paused.remaining(4_000_000L))
        val resumed = paused.toggle(4_000_000L)
        assertEquals(duration - 2_000L, resumed.remaining(4_000_766L))
    }

    @Test fun restartingAnExpiredTimerStartsAFullInterval() {
        val expired = ready.toggle(2_000L)
        val restart = expired.toggle(1_000_000L)
        assertEquals(duration, restart.remaining(1_000_000L))
        assertEquals(duration - 1L, restart.remaining(1_000_001L))
    }
}
