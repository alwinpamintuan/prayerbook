package app.prayerbook.ui

import app.prayerbook.data.PrayerMode
import app.prayerbook.model.readingGroups
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers

class FocusPrayerTest {
    @Test fun focusRunsFromOurFatherThroughFatimaInBothEditionsAndBooklets() {
        for (language in Language.entries) for (set in Mystery.entries) {
            val full = readingGroups(Prayers.rosary(set, language).cues)
            for (groups in listOf(full, full.drop(1).dropLast(1))) {
                val path = DevotionPath(groups)
                val expected = (1..5).flatMap { n ->
                    val firstBead = path.steps.indexOfFirst { it.decade == n && it.bead == 1 }
                    (firstBead - 1)..(firstBead + 11)
                }
                for (mode in PrayerMode.entries) {
                    val focused = path.steps.indices.filter { index ->
                        val page = if (mode == PrayerMode.CONTEMPLATIVE) {
                            assertFalse(path.canFocus(index, DevotionPage.DECADE, mode))
                            assertFalse(path.canFocus(index, DevotionPage.MYSTERY, mode))
                            path.contemplativePage(index, DecadeView.TEXT)
                        } else path.page(index, mode)
                        path.canFocus(index, page, mode)
                    }
                    assertEquals(if (mode == PrayerMode.HANDS_FREE) emptyList() else expected, focused)
                }
            }
        }
    }

    @Test fun chapletNeverShowsRosaryFocus() {
        for (language in Language.entries) {
            val path = DevotionPath(readingGroups(Prayers.chaplet(language).cues))
            for (mode in PrayerMode.entries) for (index in path.steps.indices) {
                assertFalse(path.canFocus(index, path.page(index, mode), mode))
            }
        }
    }
}
