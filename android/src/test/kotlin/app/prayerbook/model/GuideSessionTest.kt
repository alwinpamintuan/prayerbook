package app.prayerbook.model

import app.prayerbook.data.GuideMode
import app.prayerbook.data.GuideOptions
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.*

class GuideSessionTest {
    private val lines = Prayers.familiar(Language.EN).first { it.id == "hail-mary" }.cues
    private val lead = GuideOptions(GuideMode.LEAD)
    private fun plan(options: GuideOptions) = BeadPlan(options, null, lines, Language.EN)

    @Test fun aPausedAnswerKeepsItsWallClockAfterEditingSpeedDelayAndGap() {
        val initial = plan(lead)
        val paused = initial.position(1, 1800L)
        for (speed in GuideOptions.speeds) {
            val edited = plan(lead.copy(speed = speed, responseSeconds = 5, gap = 0))
            val start = edited.resume(paused)
            val back = edited.position(start.part, start.offsetMs, start.duration)
            assertEquals(8, back.seconds)
            assertEquals(10, back.duration)
            assertTrue(back.reply)
            assertEquals(5, edited.resume(GuidePosition()).duration)
        }
    }

    @Test fun extensionIsLocalAndChangingRespondentDoesNotReplayTheLeader() {
        val initial = plan(lead)
        val extended = initial.position(1, 1800L).extend()
        val start = initial.resume(extended)
        assertEquals(13, initial.position(start.part, start.offsetMs, start.duration).seconds)
        assertEquals(10, initial.resume(GuidePosition()).duration)
        val together = plan(lead.copy(mode = GuideMode.TOGETHER))
        assertEquals(together.handoffMs, together.resume(extended).offsetMs)
        val response = together.position(0, together.handoffMs + 500)
        assertEquals(1, initial.resume(response).part)
    }

    @Test fun newBeadAndNewDecadeClearTheTurn() {
        val session = GuideSession()
        val bead = lines.first().copy(bead = 5, decade = 1)
        val point = plan(lead).position(1, 1800L)
        session.save(bead, point)
        assertEquals(point, session.read(bead))
        assertFalse(session.read(bead.copy(bead = 6)).reply)
        assertFalse(session.read(bead.copy(decade = 2)).reply)
    }

    @Test fun phrasesKeepAllWordsAndNeverMixSpeakers() {
        for (language in listOf(Language.EN, Language.FIL)) {
            val original = Prayers.familiar(language).first { it.id == "hail-mary" }.cues
            val phrases = guidePhrases(original)
            assertTrue(phrases.size > 2)
            assertEquals(original.joinToString(" ") { it.text }, phrases.joinToString(" ") { it.text })
            assertEquals(original.map { it.voice }, phrases.map { it.voice }.distinct())
        }
    }
}
