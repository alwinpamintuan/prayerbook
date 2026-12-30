package app.prayerbook.ui

import app.prayerbook.model.readingGroups
import org.junit.Assert.assertEquals
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers

class ReflectionContinuityTest {
    @Test fun reflectionKeepsEveryPrayerUntilAnExplicitRestart() {
        for (language in Language.entries) for (set in Mystery.entries) {
            val pages = readingGroups(Prayers.rosary(set, language).cues)
            // In a booklet the surrounding prayers can supply the signs of the cross.
            for (groups in listOf(pages, pages.drop(1).dropLast(1))) {
                val path = DevotionPath(groups)
                for (decade in 1..5) {
                    val announcement = path.steps.indexOfFirst { it.decade == decade }
                    val father = announcement + 1
                    assertEquals(father, path.afterReflection(announcement))
                    for (index in father until path.afterDecade(announcement)) {
                        assertEquals(index, path.afterReflection(index))
                        assertEquals(father, path.afterReflection(index, restart = true))
                    }
                }
            }
        }
    }
}
