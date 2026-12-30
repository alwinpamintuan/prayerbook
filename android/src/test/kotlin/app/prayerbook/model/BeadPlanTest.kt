package app.prayerbook.model

import app.prayerbook.data.GuideMode
import app.prayerbook.data.GuideOptions
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.*

class BeadPlanTest {
    private val lines = Prayers.familiar(Language.EN).first { it.id == "hail-mary" }.cues
    private val recording = Item("hail-mary", "", Language.EN, "", 0, lines,
        "asset:///voices/en/hail-mary.m4a", listOf(0L, 11447L, 19338L))

    @Test fun allMysteriesFollowTheRecordedBoundaryOnEveryBead() {
        for (set in Mystery.entries) {
            val groups = readingGroups(Prayers.rosary(set, Language.EN).cues)
                .filter { it.first().decade > 0 && it.first().bead > 0 }
            assertEquals(50, groups.size)
            for (group in groups) {
                val plan = BeadPlan(GuideOptions(), recording, group, Language.EN)
                assertEquals(recording.media, plan.uri)
                assertFalse(plan.responding(0, 11446))
                assertTrue(plan.responding(0, 11447))
                assertEquals(19338L, plan.endMs)
            }
        }
    }

    @Test fun slowerSpeechDoesNotExtendTheAnswerOrTheRest() {
        for (speed in GuideOptions.speeds) {
            val settings = GuideOptions(GuideMode.LEAD, speed, 10)
            val plan = BeadPlan(settings, recording, lines, Language.EN)
            assertEquals(11447L, plan.handoffMs)
            assertFalse(plan.responding(0, 11446))
            assertTrue(plan.responding(1, 0))
            assertEquals(10, plan.secondsLeft(1, 0))
            assertEquals(5, plan.secondsLeft(1, plan.answerMs / 2))
            assertEquals(0, plan.secondsLeft(2, 0))
            assertEquals(10000.0, plan.answerMs / speed.toDouble(), 0.01)
            assertEquals(1150.0, plan.restMs / speed.toDouble(), 0.01)
        }
    }

    @Test fun neverBorrowAVoiceFromAnotherEditionOrAnUnmatchedCue() {
        val fil = Prayers.familiar(Language.FIL).first { it.id == "hail-mary" }.cues
        val silent = BeadPlan(GuideOptions(), recording, fil, Language.FIL)
        assertNull(silent.uri)
        assertTrue(silent.endMs > silent.handoffMs)
        assertNull(BeadPlan(GuideOptions(), recording, lines.reversed(), Language.EN).uri)
        assertNull(BeadPlan(GuideOptions(), recording.copy(times = listOf(0, 0, 1)), lines, Language.EN).uri)
    }
}
