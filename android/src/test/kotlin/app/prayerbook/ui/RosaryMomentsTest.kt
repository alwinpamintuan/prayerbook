package app.prayerbook.ui

import app.prayerbook.model.Item
import app.prayerbook.model.readingPages
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers

class RosaryMomentsTest {
    @Test fun ownRosaryStartsAtTheFirstAnnouncementAndKeepsTheOpeningAvailable() {
        for (language in Language.entries) for (set in Mystery.entries) {
            val prayer = Prayers.rosary(set, language)
            val item = Item(prayer.id, prayer.title, language, "", 0, prayer.cues)
            val first = requireNotNull(item.physicalRosaryStart())
            val path = DevotionPath(item.readingPages())
            assertTrue(first > 0)
            assertTrue(path.steps.take(first).all { it.decade == 0 })
            assertEquals(1, path.steps[first].decade)
            assertEquals(path.steps[first].mystery, path.steps[first].text)
            assertEquals(DevotionPage.DECADE, path.contemplativePage(first, DecadeView.ORDER))
            assertEquals(DevotionPage.MYSTERY, path.contemplativePage(first, DecadeView.REFLECTION))
        }
    }

    @Test fun silenceCountsEveryPartialSecondBeforeShowingZero() {
        for (minutes in listOf(1, 3, 5)) {
            val timer = MeditationTimer(minutes * 60_000L).toggle(1_000L)
            assertEquals("0$minutes:00", meditationClock(timer.remaining(1_999L)))
            val end = requireNotNull(timer.deadline)
            assertEquals("00:01", meditationClock(timer.remaining(end - 1)))
            assertEquals("00:00", meditationClock(timer.remaining(end)))
        }
    }
}
