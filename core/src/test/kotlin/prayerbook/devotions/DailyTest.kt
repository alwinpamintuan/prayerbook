package prayerbook.devotions

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import prayerbook.core.Language
import prayerbook.core.hailHolyQueen
import prayerbook.core.hailMary
import prayerbook.pack.checkContent

class DailyTest {
    @Test fun collectionsHaveCompleteOfflineReadings() {
        val albums = listOf(everyday(), marian(), filipino())
        assertEquals(
            mapOf("prayerbook.everyday" to 6, "prayerbook.marian" to 4, "prayerbook.filipino" to 12),
            albums.associate { it.id to it.entries.size },
        )
        albums.forEach { album ->
            album.checkContent()
            for (entry in album.entries) {
                assertTrue(entry.titleEn.isNotBlank() && entry.titleFil.isNotBlank(), entry.id)
                assertTrue(entry.textEn.isNotBlank() && entry.textFil.isNotBlank(), entry.id)
                assertNotEquals(entry.textEn, entry.textFil, entry.id)
                assertTrue(entry.mediaEn == null && entry.mediaFil == null && entry.youtube == null)
            }
        }
    }

    @Test fun angelusIncludesAllThreeHailMarysAndMarianUsesRosaryText() {
        val angelus = everyday().entries.single { it.id == "angelus" }
        val queen = marian().entries.single { it.id == "hail-holy-queen" }
        for (lang in Language.entries) {
            val ave = hailMary.cues(lang).joinToString(" ") { it.text }
            val fullText = if (lang == Language.EN) angelus.textEn else angelus.textFil
            assertEquals(3, fullText.split("\n\n").count { it == ave })
            val salve = if (lang == Language.EN) queen.textEn else queen.textFil
            assertEquals(hailHolyQueen.cues(lang).map { it.text }, salve.split("\n\n"))
        }
    }

    @Test fun simbangGabiHasNineSeparatePrivateReflectionsWithPrayers() {
        val days = filipino().entries.filter { it.id.startsWith("simbang-gabi-") }
        assertEquals((1..9).map { "simbang-gabi-$it" }, days.map { it.id })
        for (language in Language.entries) {
            val sections = days.map {
                val text = if (language == Language.EN) it.textEn else it.textFil
                text.split("\n\n")
            }
            val label = if (language == Language.EN) "outside Mass" else "sa labas ng Misa"
            assertTrue(sections.all { it.size == 3 && label in it.first() && it.last().endsWith("Amen.") })
            assertEquals(9, sections.map { it[1] }.distinct().size)
            assertEquals(9, sections.map { it[2] }.distinct().size)
        }
    }
}
