package app.prayerbook.ui

import app.prayerbook.model.readingGroups

import app.prayerbook.model.Item
import app.prayerbook.playback.NowPlaying
import org.junit.Assert.assertEquals
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers

class ReadingSampleTest {
    private val sample = Prayers.familiar(Language.EN).single { it.id == "hail-mary" }.let {
        Item(it.id, it.title, Language.EN, "", 1, it.cues, media = "file:///sample.m4a",
            times = listOf(0L, 8_000L, 16_000L), ends = listOf(7_500L, null))
    }
    private val active = NowPlaying(item = sample, playing = true)
    private val groups = readingGroups(Prayers.rosary(Mystery.JOYFUL, Language.EN).cues)

    @Test fun allThreeOpeningAndFiftyDecadeBeadsFollowOnlyTheMatchingVoice() {
        val beads = groups.filter { it.first().bead > 0 }
        assertEquals(53, beads.size)
        for (bead in beads) {
            assertEquals(0, active.spokenCue(sample, bead))
            assertEquals(-1, active.copy(position = 7_500L).spokenCue(sample, bead))
            assertEquals(1, active.copy(position = 8_000L).spokenCue(sample, bead))
            assertEquals(-1, active.copy(position = 16_000L).spokenCue(sample, bead))
        }
        for (other in groups.filter { it.first().bead == 0 }) assertEquals(-1, active.spokenCue(sample, other))
    }

    @Test fun silentOrDifferentEditionsCannotHighlightTheReader() {
        val bead = groups.first { it.first().bead == 1 }
        assertEquals(-1, active.spokenCue(null, bead))
        assertEquals(-1, active.spokenCue(sample.copy(revision = 2), bead))
        assertEquals(-1, active.spokenCue(sample.copy(language = Language.FIL), bead))
        assertEquals(-1, active.copy(item = sample.copy(id = "unrelated")).spokenCue(sample, bead))
        assertEquals(-1, active.copy(playing = false).spokenCue(sample, bead))
        assertEquals(-1, active.copy(finished = true).spokenCue(sample, bead))
        assertEquals(-1, active.copy(error = true).spokenCue(sample, bead))
    }
}
