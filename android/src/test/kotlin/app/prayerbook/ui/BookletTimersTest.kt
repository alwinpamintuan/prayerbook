package app.prayerbook.ui

import org.junit.Assert.*
import org.junit.Test

class BookletTimersTest {
    @Test fun switchingMeditationsPausesEachClockUntilExplicitlyResumedOrReset() {
        val timers = BookletTimers()
        timers.toggle("adoration", 15, 2_000)
        timers.pause(12_300)
        assertEquals(889_700L, timers.clock("adoration", 15).remaining(61_000))
        assertNull(timers.clock("adoration", 15).deadline)
        timers.toggle("thanks", 15, 62_000)
        timers.pause(92_000)
        assertEquals(870_000L, timers.clock("thanks", 15).remaining(93_000))
        timers.toggle("adoration", 15, 93_000)
        assertEquals(887_700L, timers.clock("adoration", 15).remaining(95_000))
        timers.reset("adoration")
        assertEquals(900_000L, timers.clock("adoration", 15).remaining(95_000))
        assertEquals(870_000L, timers.clock("thanks", 15).remaining(95_000))
    }

    @Test fun elapsedSilenceRemainsFinishedWhenRevisited() {
        val timers = BookletTimers()
        timers.toggle("saturday", 15, 1_000)
        timers.pause(910_000)
        assertEquals(0L, timers.clock("saturday", 15).remaining(920_000))
        timers.toggle("saturday", 15, 921_000)
        assertEquals(899_000L, timers.clock("saturday", 15).remaining(922_000))
    }
}
