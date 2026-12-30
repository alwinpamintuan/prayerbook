package app.prayerbook.ui

import app.prayerbook.model.readingGroups

import org.junit.Assert.assertEquals
import org.junit.Test
import prayerbook.core.*

class ReadingPagesTest {
    @Test
    fun rosaryAndChapletKeepRepeatedBeadsStillWithoutSkippingAnyText() {
        for (language in Language.entries) {
            val prayers = Mystery.entries.map { Prayers.rosary(it, language) } + Prayers.chaplet(language)
            for (prayer in prayers) {
                val groups = readingGroups(prayer.cues)
                val keys = pageKeys(groups)
                assertEquals(prayer.cues, groups.flatten())
                assertEquals(prayer.cues.count { it.beginsPrayer }, keys.size)
                for (index in 1 until groups.size) {
                    val cue = groups[index].first()
                    assertEquals("${prayer.id} in $language, prayer $index",
                        cue.bead > 1, keys[index] == keys[index - 1])
                }
            }
        }
    }

    @Test
    fun changedResponseNewDecadeOrGapRequiresATurnEvenWithAnIdenticalLead() {
        fun group(bead: Int, response: String = "Answer", decade: Int = 1) = listOf(
            Cue("lead", "Title", "Call", Voice.LEAD, decade, bead),
            Cue("reply", "Title", response, Voice.RESPONSE, decade, bead, beginsPrayer = false)
        )
        val groups = listOf(group(1), group(2), group(3, "New answer"), group(4),
            group(6), group(7, decade = 2), group(8, decade = 2), group(9, decade = 2).take(1))
        assertEquals(listOf(0, 0, 2, 3, 4, 5, 5, 7), pageKeys(groups))
    }

    @Test
    fun standaloneReadingsNeverMerge() {
        assertEquals(emptyList<Int>(), pageKeys(readingGroups(emptyList())))
        val repeated = Cue("amen", "Amen", "Amen.", Voice.RESPONSE)
        assertEquals(listOf(0, 1), pageKeys(readingGroups(listOf(repeated, repeated))))
    }
}
