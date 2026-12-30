package app.prayerbook.model

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.pack.*
import java.io.File
import java.time.LocalDate

class OccasionIndexTest {
    private fun shelves(language: Language, vararg albums: Album) =
        projectShelves(language, emptyMap(), albums.map { InstalledAlbum(it, File(".")) })

    @Test fun allIntentionsAreAvailableInBothLanguagesWithSeriesCollapsed() {
        val en = occasionIndex(shelves(Language.EN))
        val fil = occasionIndex(shelves(Language.FIL))
        assertEquals(Occasion.entries.toSet(), en.keys)
        assertEquals(en.keys, fil.keys)
        for ((occasion, matches) in en) {
            val ids = matches.map { it.key }
            assertEquals(ids.size, ids.distinct().size)
            assertEquals(ids, fil.getValue(occasion).map { it.key })
        }
        val departed = en.getValue(Occasion.DEPARTED)
        assertEquals("At a Wake", departed.first().item.title)
        assertEquals(9, departed.single { it.series != null }.series?.length)
        assertEquals("Sa Burol", fil.getValue(Occasion.DEPARTED).first().item.title)
        assertTrue(en.getValue(Occasion.FORGIVENESS).first().item.guide!!.privateReading)
        assertEquals("Looking for Work", en.getValue(Occasion.WORK).first().item.title)
    }

    @Test fun installedEditionControlsItsMembershipAndScheduleWithoutAppChanges() {
        val date = LocalDate.of(2026, 12, 30)
        fun edition(version: Int, guide: Guide) = Album("family.school", version, "School", "Paaralan",
            entries = listOf(Entry("one", "Start", "Simula", "Reading", "Pagbasa", guide = guide)))
        val first = edition(1, Guide(listOf(Occasion.WORK), Rhythm.WEDNESDAY))
        val old = shelves(Language.FIL, first)
        assertTrue(occasionIndex(old).getValue(Occasion.WORK).any { it.item.title == "Simula" })
        assertTrue(suggestions(old, date).any { it.shelf.id == first.id })
        val update = edition(2, Guide(listOf(Occasion.GRATITUDE), Rhythm.FRIDAY))
        val current = shelves(Language.FIL, update)
        val index = occasionIndex(current)
        assertFalse(index.getValue(Occasion.WORK).any { it.shelf.id == first.id })
        assertEquals(2, index.getValue(Occasion.GRATITUDE).single { it.shelf.id == first.id }.item.revision)
        assertFalse(suggestions(current, date).any { it.shelf.id == first.id })
        assertTrue(suggestions(current, date.plusDays(2)).any { it.shelf.id == first.id })
    }

    @Test fun onlyOneSeasonalDailyPrayerAndAppropriateLocalSuggestions() {
        val all = shelves(Language.EN)
        fun daily(date: String) = dailyShortcuts(all, LocalDate.parse(date)).map { it.item.id.substringAfterLast('/') }
        fun today(date: String) = suggestions(all, LocalDate.parse(date)).map { it.item.id.substringAfterLast('/') }
        assertEquals(listOf("regina-caeli", "memorare"), daily("2026-05-24"))
        assertEquals(listOf("angelus", "memorare"), daily("2026-05-25"))
        assertEquals("mercy-1", today("2026-04-03").first())
        assertEquals(listOf("baclaran"), today("2026-12-30"))
        assertEquals(listOf("first-friday", "quiapo", "cebu"), today("2026-12-04"))
        assertEquals(listOf("first-saturday"), today("2026-12-05"))
        assertEquals(listOf("undas"), today("2026-11-02"))
    }

    @Test fun searchUsesBothTitlesAndCommonLocalTerms() {
        for (language in Language.entries) {
            val all = shelves(language).flatMap { it.items }
            for (term in listOf("Sa Burol", "At a Wake", "lamay")) {
                assertEquals("pack/prayerbook.departed/wake", searchPrayers(all, term).first().id)
            }
            assertEquals("pack/prayerbook.occasions/abroad", searchPrayers(all, "OFW").first().id)
        }
    }
}
