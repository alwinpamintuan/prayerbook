package app.prayerbook.model

import app.prayerbook.data.DevotionOptions
import kotlin.math.roundToInt

/**
 * One interval of silent guidance. Only a visible, uninterrupted reader may tick.
 * Positions refer to prayer groups, never individual speaker lines or Media3 times.
 * This state is intentionally transient. Only the actual bookmark is persisted.
 */
internal data class BeadTimer(
    val index: Int,
    val bead: Int,
    val seconds: Int,
    val phase: Phase = Phase.READY,
    private val elapsed: Long = 0,
    private val started: Long = 0,
) {
    enum class Phase { READY, RUNNING, PAUSED, COMPLETE }

    init {
        require(seconds in allowedSeconds && bead in 1..10 && index >= 0)
    }

    private val duration get() = seconds * 1_000L
    val running get() = phase == Phase.RUNNING

    fun remaining(now: Long): Long {
        val delta = if (running) (now - started).coerceAtLeast(0L) else 0L
        return (duration - elapsed - delta).coerceAtLeast(0L)
    }

    fun progress(now: Long): Float = 1f - remaining(now).toFloat() / duration

    /** Round up for display. A paused, resumable bead must never say zero seconds. */
    val pausedSeconds: Int
        get() {
            check(phase == Phase.PAUSED)
            return ((duration - elapsed + 999L) / 1_000L).toInt()
        }

    /** Start the same bead from its first word without touching the bookmark. */
    fun restart(now: Long): BeadTimer =
        if (phase == Phase.PAUSED) copy(phase = Phase.RUNNING, elapsed = 0, started = now) else this

    fun start(now: Long): BeadTimer = when (phase) {
        Phase.PAUSED, Phase.READY -> copy(phase = Phase.RUNNING, started = now)
        else -> this
    }

    fun pause(now: Long): BeadTimer {
        if (!running) return this
        // If the deadline and an interruption coincide, repeat this bead on resume.
        val left = remaining(now)
        return copy(phase = Phase.PAUSED, elapsed = if (left == 0L) 0 else duration - left)
    }

    /** Never catch up a backlog. A slow frame cannot skip two or more beads. */
    fun tick(now: Long, visible: Boolean, fitsPage: Boolean): BeadTimer = when {
        !running -> this
        !visible -> pause(now)
        remaining(now) > 0 -> this
        bead == 10 -> copy(phase = Phase.COMPLETE, elapsed = duration)
        else -> BeadTimer(index + 1, bead + 1, seconds).let { if (fitsPage) it.start(now) else it }
    }

    companion object {
        val allowedSeconds = DevotionOptions.allowedSeconds

        /** Timing a practice prayer requires no microphone and never changes the bookmark. */
        fun measuredSeconds(elapsedMillis: Long): Int =
            (elapsedMillis / 1_000.0).roundToInt().coerceIn(allowedSeconds)
    }
}
