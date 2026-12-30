package app.prayerbook.model

import prayerbook.core.Cue

/** A single visit owns this bookmark, never a player. An answer's clock is in wall
 * milliseconds, while spoken offsets are relative to the beginning of each voice. */
internal data class GuidePosition(
    val reply: Boolean = false,
    val elapsedMs: Long = 0,
    val duration: Int = 0,
    val rest: Boolean = false,
    val phrase: Int? = null,
) {
    val seconds get() = (duration - elapsedMs / 1000L).toInt().coerceAtLeast(0)
    fun extend() = if (duration > 0 && !rest) copy(duration = duration + 5) else this
}

internal class GuideSession {
    private var bead = 0
    private var decade = 0
    private var position = GuidePosition()

    fun read(cue: Cue) = if (cue.bead == bead && cue.decade == decade) position else GuidePosition()

    fun save(cue: Cue, at: GuidePosition) {
        bead = cue.bead
        decade = cue.decade
        position = at
    }
}

/** Split at sentence boundaries for manual large-print reading. Keep a short
 * concluding Amen with the preceding line whenever it fits. */
internal fun guidePhrases(cues: List<Cue>): List<Cue> = cues.flatMap { cue ->
    val pieces = mutableListOf<String>()
    for (sentence in cue.text.split(Regex("""(?<=[.!?])\s+"""))) {
        val last = pieces.lastOrNull()
        if (last != null && last.length + sentence.length < 98) {
            pieces[pieces.lastIndex] = "$last $sentence"
        } else pieces += sentence
    }
    pieces.map { cue.copy(text = it) }
}
