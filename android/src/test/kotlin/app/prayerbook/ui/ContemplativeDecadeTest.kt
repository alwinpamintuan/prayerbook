package app.prayerbook.ui

import app.prayerbook.model.readingPages

import app.prayerbook.model.Item
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers

class ContemplativeDecadeTest {
    @Test fun revealingRowsOnlyMovesAsFarAsTheWordsNeed() {
        fun offset(current: Int, height: Int) =
            prayerRevealOffset(current, viewport = 600, top = 400, height = height, pinned = 36)

        assertEquals(0, offset(current = 0, height = 180)) // The whole picture can stay.
        assertEquals(80, offset(current = 0, height = 280)) // Only the last 80 px are hidden.
        assertEquals(95, offset(current = 95, height = 280)) // Don't undo a manual scroll.
        assertEquals(364, offset(current = 395, height = 280)) // Header behind the reference.
        assertEquals(364, offset(current = 0, height = 800)) // Oversize text starts at its title.
    }

    @Test fun allRowsPreserveActualPrayersIncludingEveryRepetitionAndResponse() {
        for (language in Language.entries) {
            val prayers = Mystery.entries.map { Prayers.rosary(it, language) } + Prayers.chaplet(language)
            for (prayer in prayers) {
                val item = Item(prayer.id, prayer.title, language, "", 1, prayer.cues)
                val groups = item.readingPages()
                for (decade in 1..5) {
                    val positions = groups.indices.filter { index ->
                        val cue = groups[index].first()
                        cue.decade == decade && cue.text != cue.mystery
                    }
                    val rows = item.decadeRows(groups, positions.first())
                    val counts = if (item.id == "chaplet") listOf(1, 10) else listOf(1, 10, 1, 1)
                    assertEquals(counts, rows.map { it.count() })
                    assertEquals(positions, rows.flatMap { it.toList() })
                    // A single expandable row may stand in for ten only when its words,
                    // titles and speaker changes match the whole sequence.
                    val repeated = rows[1]
                    assertEquals((1..10).toList(), repeated.map { groups[it].first().bead })
                    for (index in repeated) {
                        val group = groups[index].map { it.copy(bead = 1) }
                        assertEquals(groups[repeated.first], group)
                    }
                    // A chooser jump into the middle or end must open exactly one row.
                    for (target in positions) {
                        val selected = item.decadeRows(groups, target)
                        assertEquals(rows, selected)
                        assertEquals(1, selected.count { target in it })
                    }
                }
            }
        }
    }
}
