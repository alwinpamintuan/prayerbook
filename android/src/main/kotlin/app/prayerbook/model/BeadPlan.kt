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
    fun secondsLeft(part: Int, positionMs: Long): Int {
        if (!leadOnly || part != 1) return 0
        val second = answerMs / guide.responseSeconds
        return ((answerMs - positionMs + second - 1) / second).toInt().coerceIn(0, guide.responseSeconds)
    }

    private fun readingTime(cue: Cue) = (cue.text.length * 95L).coerceIn(6000L, 18000L)
}
