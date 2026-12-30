package app.prayerbook.ui

import app.prayerbook.R
import app.prayerbook.design.illustration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers
import prayerbook.pack.Seal

class MysteryArtTest {
    @Test fun eachMysteryHasAnImageAndEachDecadeKeepsItsImageAcrossLanguages() {
        for (set in Mystery.entries) {
            val byLanguage = Language.entries.map { language ->
                val prayer = Prayers.rosary(set, language)
                (1..5).map { mysteryIllustration(prayer.id, it) }
            }
            val images = byLanguage.distinct().single()
            assertEquals(5, images.distinct().size)
            assertFalse(Seal.ROSARY.illustration in images)
            assertEquals(set == Mystery.JOYFUL, R.drawable.annunciation in images)
        }
    }

    @Test fun chapletKeepsTheMercyPrintForAllFiveDecades() {
        for (decade in 1..5) {
            assertEquals(Seal.MERCY.illustration, mysteryIllustration("chaplet", decade))
        }
    }
}
