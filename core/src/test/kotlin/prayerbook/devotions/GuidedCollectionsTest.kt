package prayerbook.devotions

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import prayerbook.core.Language
import prayerbook.core.sign
import prayerbook.pack.Entry
import prayerbook.pack.Occasion
import prayerbook.pack.ReadingLayout
import prayerbook.pack.Rhythm
import prayerbook.pack.guideParagraphs

class GuidedCollectionsTest {
    private val albums = listOf(departed(), eucharist(), confession(), shrines(), occasions())
    private val entries = albums.flatMap { it.entries }

    @Test fun allNewPrayersAreBilingualOfflineAndDiscoverable() {
        assertEquals(listOf(13, 5, 3, 14, 8), albums.map { it.entries.size })
        assertTrue(albums.all { album -> album.credits.values.all { it.attribution.isNotBlank() } })
        val allTags = entries.flatMap { requireNotNull(it.guide).occasions }.toSet()
        assertEquals(Occasion.entries.toSet(), allTags)
        for (entry in entries) {
            assertTrue(entry.guide!!.occasions.isNotEmpty(), entry.id)
            assertTrue(entry.titleEn.isNotBlank() && entry.titleFil.isNotBlank(), entry.id)
            assertTrue(entry.mediaEn == null && entry.mediaFil == null && entry.youtube == null, entry.id)
            assertTrue(entry.cuesEn.isEmpty() && entry.cuesFil.isEmpty() && entry.music == null, entry.id)
            assertNotEquals(entry.textEn, entry.textFil, entry.id)
            val en = guideParagraphs(entry.textEn)
            val fil = guideParagraphs(entry.textFil)
            assertTrue(en.size >= 2, entry.id)
            assertEquals(en.size, fil.size, entry.id)
            if (entry.id != "confession-guide") {
                assertTrue(en.last().endsWith("Amen.") && fil.last().endsWith("Amen."), entry.id)
            }
        }
    }

    @Test fun allConfessionEntriesArePrivateAndGuidanceIsOrdered() {
        val privateIds = entries.filter { it.guide!!.privateReading }.map { it.id }
        assertEquals(listOf("examination", "confession-guide", "after-confession"), privateIds)
        assertEquals(confession().entries.map { it.id }, privateIds)
        val steps = entries.filter { it.guide!!.layout == ReadingLayout.STEPS }
        assertEquals(
            mapOf("adoration" to 6, "examination" to 7, "confession-guide" to 6,
                "first-friday" to 4, "first-saturday" to 4),
            steps.associate { it.id to guideParagraphs(it.textEn).size },
        )
    }

    @Test fun weeklyAndMonthlyGuidesStaySeparateFromNineDaySeries() {
        val scheduled = entries.filter { it.guide!!.rhythm != null }
        assertEquals(
            mapOf("undas" to Rhythm.UNDAS, "baclaran" to Rhythm.WEDNESDAY, "quiapo" to Rhythm.FRIDAY,
                "cebu" to Rhythm.FRIDAY, "first-friday" to Rhythm.FIRST_FRIDAY, "first-saturday" to Rhythm.FIRST_SATURDAY),
            scheduled.associate { it.id to it.guide!!.rhythm },
        )
        assertTrue(scheduled.none { it.guide!!.day != null })
        val groups = entries.filter { it.guide!!.day != null }.groupBy { it.guide!!.day!!.id }
        assertEquals(setOf("pasiyam", "santo-nino"), groups.keys)
        for ((id, days) in groups) {
            assertEquals((1..9).map { "$id-$it" }, days.map { it.id })
            assertEquals((1..9).toList(), days.map { it.guide!!.day!!.number })
            for (language in Language.entries) {
                val prayers = days.map { it.pages(language) }
                assertTrue(prayers.all { it.size == 3 })
                assertEquals(9, prayers.map { it[1] }.distinct().size)
                assertEquals(1, prayers.map { it[2] }.distinct().size)
                if (id == "pasiyam") assertTrue(prayers.all { it.first() == sign.cues(language).single().text })
            }
        }
    }

    @Test fun groupPrayersKeepResponsesTogetherInBothLanguages() {
        val groupPrayers = entries.filter { it.guide!!.layout == ReadingLayout.RESPONSES }
        assertEquals(listOf("wake", "baclaran", "quiapo", "cebu"), groupPrayers.map { it.id })
        for (prayer in groupPrayers) {
            for (language in Language.entries) {
                val pages = prayer.pages(language)
                assertTrue(pages.size >= 7, prayer.id)
                assertTrue(pages.all { it.lines().size == 2 && it.lines().all(String::isNotBlank) }, prayer.id)
            }
        }
    }

    private fun Entry.pages(language: Language) =
        guideParagraphs(if (language == Language.EN) textEn else textFil)
}
