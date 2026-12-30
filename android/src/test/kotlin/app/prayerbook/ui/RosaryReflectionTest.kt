package app.prayerbook.ui

import app.prayerbook.model.Item
import app.prayerbook.model.readingPages
import org.junit.Assert.assertEquals
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers

class RosaryReflectionTest {
    @Test fun guidanceStartsAtFirstHailMaryOrReturnsToTheSavedBead() {
        for (language in Language.entries) for (set in Mystery.entries) {
            val prayer = Prayers.rosary(set, language)
            val item = Item(prayer.id, prayer.title, language, "", 0, prayer.cues)
            val groups = item.readingPages()
            for (decade in 1..5) {
                val opening = groups.indexOfFirst { it.first().decade == decade }
                val first = groups.indexOfFirst { it.first().decade == decade && it.first().bead == 1 }
                val rows = item.decadeRows(groups, opening)
                assertEquals(first, rows.guidedBead(groups, opening))
                for (index in first until first + 10) {
                    assertEquals(index, rows.guidedBead(groups, index))
                }
            }
        }
    }

    @Test fun silenceOnlyOffersDurationChoicesBeforeTheFirstStart() {
        val timer = MeditationTimer(60_000L)
        assertEquals(SilencePhase.UNTIMED, MeditationTimer(0L).silencePhase(0L))
        assertEquals(SilencePhase.READY, timer.silencePhase(timer.duration))
        val playing = timer.toggle(100L)
        assertEquals(SilencePhase.RUNNING, playing.silencePhase(playing.remaining(100L)))
        val paused = playing.toggle(1_100L)
        assertEquals(SilencePhase.PAUSED, paused.silencePhase(paused.remaining(200_000L)))
        val resumed = paused.toggle(200_000L)
        assertEquals(SilencePhase.RUNNING, resumed.silencePhase(resumed.remaining(258_999L)))
        assertEquals(SilencePhase.FINISHED, resumed.silencePhase(resumed.remaining(259_000L)))
    }
}
