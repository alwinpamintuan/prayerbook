package app.prayerbook.model

import java.io.File
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers
import prayerbook.pack.Album
import prayerbook.pack.Entry
import prayerbook.pack.InstalledAlbum

class PrayerIndexTest {
    private fun catalog(lang: Language, packs: List<InstalledAlbum> = emptyList()): List<Shelf> {
        val primary = mapOf(
            Collection.ROSARY to Mystery.entries.map { Prayers.rosary(it, lang) },
            Collection.MERCY to Prayers.mercy(lang),
            Collection.FAMILIAR to Prayers.familiar(lang)
        ).mapValues { (shelf, prayers) ->
            prayers.map { Item(it.id, it.title, lang, shelf.title(lang), shelf.artwork, it.cues) }
        }
        return projectShelves(lang, primary, packs)
    }

    @Test fun allMysteriesAndDaysRemainSeparateWhileMercyAppearsOnce() {
        for (language in Language.entries) {
            val groups = prayerIndex(catalog(language), language)
            val entries = groups.values.flatten()
            val books = entries.filterIsInstance<IndexEntry.Booklet>()
            assertEquals(standaloneDeparted.toSet() + prayerbook.core.BookletId.HOLY_HOUR, books.map { it.spec.id }.toSet())
            assertEquals(entries.size, entries.distinctBy { it.key }.size)
            val prayers = entries.filterIsInstance<IndexEntry.Prayer>().map { it.item }
            assertEquals(138, prayers.size)
            assertEquals(prayers.size, prayers.distinctBy { it.favoriteKey }.size)
            assertEquals(4, prayers.count { it.id.startsWith("rosary-") })
            assertEquals(9, prayers.count { it.part?.series == Series.MERCY })
            assertEquals(14, prayers.count { it.part?.series == Series.STATIONS })
            val privatePrayers = prayers.filter { it.guide?.privateReading == true }
            assertEquals(4, privatePrayers.size)
            assertTrue(privatePrayers.any { it.id.endsWith("/examination-of-conscience") })
            val letter = if (language == Language.FIL) "H" else "J"
            assertTrue(groups.getValue(letter).filterIsInstance<IndexEntry.Prayer>().any { it.item.id.endsWith("/station-01") })
            assertFalse(groups.keys.any { it.first().isDigit() })
        }
    }

    @Test fun anImportedEntryUsesItsLiveTitleAndRevisionInBothLanguages() {
        fun edition(version: Int, en: String, fil: String) = InstalledAlbum(
            Album("family.home", version, "Home", "Tahanan",
                entries = listOf(Entry("evening", en, fil, "Peace", "Kapayapaan"))),
            File(".")
        )
        val original = edition(1, "Evening", "Gabi")
        val updated = edition(2, "Rest", "Pahinga")
        for (lang in Language.entries) {
            val old = prayerIndex(catalog(lang, listOf(original)), lang)
            val next = prayerIndex(catalog(lang, listOf(updated)), lang)
            val key = "pack/family.home/evening"
            assertEquals(139, next.values.flatten().filterIsInstance<IndexEntry.Prayer>().size)
            val first = if (lang == Language.FIL) "G" else "E"
            val second = if (lang == Language.FIL) "P" else "R"
            assertTrue(old.getValue(first).filterIsInstance<IndexEntry.Prayer>().any { it.item.id == key })
            assertFalse(next[first].orEmpty().filterIsInstance<IndexEntry.Prayer>().any { it.item.id == key })
            assertEquals(2, next.getValue(second).filterIsInstance<IndexEntry.Prayer>().single { it.item.id == key }.item.revision)
        }
    }

    @Test fun titleOrderIgnoresStationOrdinalsAndComparesDayNumbersNaturally() {
        for (lang in Language.entries) {
            val order = prayerTitleOrder(lang)
            val first = listOf("9. A prayer", "Day 2", "Day 10", "Day 100", "1. Thanksgiving")
            assertEquals(first, first.reversed().sortedWith(order))
            assertEquals(0, order.compare("NOVENA", "novena"))
        }
    }
}
