package app.prayerbook.model

import app.prayerbook.model.BeadTimer.Phase
import org.junit.Assert.*
import org.junit.Test

class BeadTimerTest {
    @Test fun eachVisibleIntervalAdvancesExactlyOneGroupAndWaitsAfterTen() {
        var timer = BeadTimer(9, 1, 20)
        assertSame(timer, timer.tick(100_000, true, true))
        timer = timer.start(0)
        repeat(10) { i ->
            val end = (i + 1) * 20_000L
            assertEquals(i + 1, timer.bead)
            assertEquals(9 + i, timer.index)
            assertSame(timer, timer.tick(end - 1, true, true))
            timer = timer.tick(end, true, true)
        }
        assertEquals(10, timer.bead)
        assertEquals(18, timer.index)
        assertEquals(1f, timer.progress(200_000), 0f)
        assertEquals(Phase.COMPLETE, timer.phase)
        assertSame(timer, timer.start(250_000).tick(500_000, true, true))
    }

    @Test fun focusLossPausesWithoutConsumingTheRemainingTime() {
        val clock = BeadTimer(30, 5, 8).start(1_000)
        assertEquals(.5f, clock.progress(5_000), 0f)
        val interrupted = clock.tick(5_000, false, true)
        assertEquals(Phase.PAUSED, interrupted.phase)
        assertEquals(4_000L, interrupted.remaining(101_000))
        assertSame(interrupted, interrupted.tick(101_000, true, true))
        val resumed = interrupted.start(101_000)
        assertEquals(5, resumed.tick(104_999, true, true).bead)
        assertEquals(6, resumed.tick(105_000, true, true).bead)
    }

    @Test fun interruptionWinsAtDeadlineAndSlowFramesNeverSkipBeads() {
        val clock = BeadTimer(60, 8, 3).start(500)
        val paused = clock.tick(3_500, false, true)
        assertEquals(Phase.PAUSED, paused.phase)
        assertEquals(3_000L, paused.remaining(50_000))
        val late = clock.tick(90_500, true, true)
        assertEquals(9, late.bead)
        assertEquals(3_000L, late.remaining(90_500))
    }

    @Test fun multiPageResponsesWaitForExplicitStartOnTheNextBead() {
        val next = BeadTimer(3, 3, 12).start(0).tick(12_000, true, false)
        assertEquals(4, next.bead)
        assertEquals(Phase.READY, next.phase)
        assertSame(next, next.tick(50_000, true, false))
    }

    @Test fun calibrationIsRoundedAndBounded() {
        assertEquals(3, BeadTimer.measuredSeconds(100))
        assertEquals(8, BeadTimer.measuredSeconds(8_499))
        assertEquals(9, BeadTimer.measuredSeconds(8_500))
        assertEquals(120, BeadTimer.measuredSeconds(180_000))
    }

    @Test fun restartReplaysTheWholeBeadWhileResumeKeepsTheFractionalRemainder() {
        val paused = BeadTimer(14, 5, 20).start(0).pause(19_999)
        assertEquals(1, paused.pausedSeconds)
        assertEquals(1L, paused.start(24_000).remaining(24_000))
        val restarted = paused.restart(24_000)
        assertEquals(Phase.RUNNING, restarted.phase)
        assertEquals(20_000L, restarted.remaining(24_000))
        assertEquals(14, restarted.index)
        assertEquals(5, restarted.bead)
        assertEquals(6, restarted.tick(44_000, true, true).bead)
    }

    @Test fun waitingAtTenCannotSignalAnAdditionalCompletionOrRestartItself() {
        val last = BeadTimer(18, 10, 8).start(500)
        val paused = last.pause(4_500)
        assertEquals(4, paused.pausedSeconds)
        val complete = paused.start(10_000).tick(14_000, true, true)
        assertEquals(Phase.COMPLETE, complete.phase)
        assertSame(complete, complete.restart(20_000))
        assertSame(complete, complete.tick(28_000, true, true))
    }
}
