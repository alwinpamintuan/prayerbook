package app.prayerbook.model

import app.prayerbook.data.GuideMode
import app.prayerbook.data.GuideOptions
import kotlin.math.roundToLong
import prayerbook.core.Cue
import prayerbook.core.Language

/** The spoken file has a single source clock. Silent intervals are scaled in media
 * time so the selected response and rest durations stay constant in wall time. */
internal class BeadPlan(val guide: GuideOptions, recording: Item?, cues: List<Cue>, language: Language) {
    private val voice = recording?.takeIf { track ->
        track.language == language && track.id == "hail-mary" && track.media != null &&
            track.times.size == 3 && Timeline.valid(track.times, cues.size) &&
            track.cues.map { it.id } == cues.map { it.id }
    }
    val uri = voice?.media
    val leadOnly = guide.mode == GuideMode.LEAD
    // Unrecorded text follows a reading rhythm. The leader and response remain separate.
    val handoffMs = voice?.times?.get(1) ?: readingTime(cues.first())
    val endMs = voice?.times?.last() ?: (handoffMs + readingTime(cues.last()))
    val answerMs = (guide.responseSeconds * 1000 * guide.speed).roundToLong()
    val restMs = (guide.gapMillis * guide.speed).roundToLong()

    fun responding(part: Int, positionMs: Long) = part > 0 || (!leadOnly && positionMs >= handoffMs)
    fun secondsLeft(part: Int, positionMs: Long) = position(part, positionMs).seconds

    data class Start(val part: Int, val offsetMs: Long, val duration: Int)

    fun position(part: Int, positionMs: Long, duration: Int = guide.responseSeconds): GuidePosition = when {
        part == restPart -> GuidePosition(true, wallTime(positionMs), rest = true)
        leadOnly && part == 1 -> GuidePosition(true, wallTime(positionMs), duration)
        responding(part, positionMs) -> GuidePosition(true, positionMs - handoffMs)
        else -> GuidePosition(elapsedMs = positionMs)
    }

    fun resume(at: GuidePosition): Start {
        val duration = guide.responseSeconds
        return when {
            at.rest -> Start(restPart, mediaTime(at.elapsedMs).coerceAtMost(restMs - 1), duration)
            !at.reply -> Start(0, at.elapsedMs.coerceAtMost(handoffMs - 1), duration)
            leadOnly && at.duration > 0 -> Start(1, mediaTime(at.elapsedMs), at.duration)
            leadOnly -> Start(1, 0, duration)
            at.duration > 0 -> Start(0, handoffMs, duration)
            else -> Start(0, (handoffMs + at.elapsedMs).coerceAtMost(endMs - 1), duration)
        }
    }

    private val restPart get() = if (leadOnly) 2 else 1
    private fun wallTime(ms: Long) = (ms / guide.speed.toDouble()).roundToLong()
    fun mediaTime(ms: Long) = (ms * guide.speed.toDouble()).roundToLong()

    private fun readingTime(cue: Cue) = (cue.text.length * 95L).coerceIn(6000L, 18000L)
}
