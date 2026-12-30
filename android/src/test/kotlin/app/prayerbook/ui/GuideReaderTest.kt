package app.prayerbook.ui

import app.prayerbook.model.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers
import prayerbook.core.Voice
import prayerbook.devotions.Devotions
import prayerbook.pack.Album
import prayerbook.pack.Entry
import prayerbook.pack.Guide
import prayerbook.pack.SeriesDay

class GuideReaderTest {
    private fun album(id: String, language: Language) = Devotions.original("prayerbook.$id")!!.items(language)

    @Test fun mixedStudioAlbumsKeepOrderAndProgressAcrossRenamesAndLanguages() {
        fun shelf(id: String, language: Language, revision: Int): Shelf {
            fun day(key: String, n: Int): Entry {
                val en = if (revision == 1) "Hope" else "Days of Hope"
                val group = SeriesDay("hope", en, "Pag-asa", n, 3)
                return Entry(key, "Psalm $n · Trust", "Awit $n · Tiwala", "Amen.", "Amen.", guide = Guide(day = group))
            }
            val entries = listOf(day("c", 3), Entry("plain", "Peace", "Kapayapaan", "Amen.", "Amen."),
                day("a", 1), day("b", 2))
            val album = Album(id, revision, "Family", "Pamilya", entries = entries)
            return Shelf(id, album.titleEn, 1, album.items(language))
        }
        val original = shelf("family.first", Language.EN, 1)
        val menu = original.sections(null)
        assertEquals("pack/family.first/plain", menu.rows.single().id)
        val series = menu.links.single()
        assertEquals("Hope", series.title(Language.EN))
        assertEquals(3, series.length)
        val originalDays = original.sections(series).rows
        assertEquals(listOf("a", "b", "c"), originalDays.map { it.id.substringAfterLast('/') })
        assertEquals("Day 2 of 3", originalDays[1].chapter(null, 0, 1))
        assertEquals("Psalm 2 · Trust", originalDays[1].heading(null, false))

        val revised = shelf("family.first", Language.FIL, 2)
        val other = shelf("family.second", Language.FIL, 2)
        val revisedDays = revised.sections(series)
        val active = requireNotNull(revisedDays.selected)
        assertEquals("Days of Hope", active.title(Language.EN))
        assertEquals("Pag-asa", active.title(Language.FIL))
        assertEquals("Araw 2 sa 3", revisedDays.rows[1].chapter(null, 0, 1))
        assertNull(other.sections(series).selected)
        val history = setOf(series.part(2).key)
        val shelves = listOf(other, revised)
        assertEquals(1, revised.nextDay(active, history))
        assertEquals(revisedDays.rows.first(), nextReadings(shelves, history).single())
        assertEquals(revisedDays.rows.last(), nextReadings(shelves, history + series.part(1).key).single())
        assertTrue(nextReadings(shelves, history + series.part(1).key + series.part(3).key).isEmpty())
    }

    @Test fun numberedCollectionTitlesKeepOnlyTheReflectionInTheReader() {
        for (language in Language.entries) {
            for (id in listOf("departed", "shrines")) {
                val days = album(id, language).filter { it.part != null }
                assertEquals(9, days.size)
                for (day in days) {
                    val title = day.heading(null, false)
                    assertNotEquals(day.title, title)
                    assertEquals(day.title.substringAfter(" · "), title)
                }
            }
        }
    }

    @Test fun wakePagesPairEachLeaderWithTheReplyAndTurnTogether() {
        for (language in Language.entries) {
            val wake = album("departed", language).single { it.id.endsWith("/wake") }
            val pages = readingGroups(wake.cues)
            assertTrue(pages.size > 1)
            assertEquals(wake.cues, pages.flatten())
            assertEquals(pages.indices.toList(), pageKeys(pages))
            for ((index, page) in pages.withIndex()) {
                assertEquals(listOf(Voice.LEAD, Voice.RESPONSE), page.map { it.voice })
                assertEquals(language.pick("Leader", "Namumuno"), page.first().title)
                assertEquals(language.pick("All", "Lahat"), page.last().title)
                assertEquals(wake.title, wake.heading(page.first(), true))
                assertNull(wake.chapter(page.first(), index, pages.size))
            }
        }
    }

    @Test fun confessionOffersContritionPrivatelyOnTheInvitationAndAtTheEnd() {
        val date = LocalDate.of(2026, 12, 28)
        for (language in Language.entries) {
            val guide = album("confession", language).single { it.id.endsWith("/confession-guide") }
            val pages = readingGroups(guide.cues)
            assertEquals(6, pages.size)
            assertTrue(pages.all { it.size == 1 })
            assertEquals(pages.indices.toList(), pageKeys(pages))
            assertEquals(listOf(4, 5), pages.indices.filter { guide.offerFollowUp(it, pages.size) })
            assertFalse(guide.copy(revision = 2).offerFollowUp(4, pages.size))
            val prayer = Prayers.familiar(language).single { it.id == "contrition" }
            val ordinary = Item(prayer.id, prayer.title, language, "", 1, prayer.cues)
            val shelves = listOf(Shelf("FAMILIAR", "Family", 1, listOf(ordinary)))
            val linked = requireNotNull(guide.followUp(shelves, date, false))
            assertEquals(ordinary.cues, linked.cues)
            assertTrue(linked.guide?.privateReading == true)
            assertNull(ordinary.guide)
            assertNull(guide.followUp(emptyList(), date, false))
        }
    }

    @Test fun relatedPrayersRespectLanguageAndTheChosenSundaySchedule() {
        val lent = LocalDate.of(2026, 3, 1)
        val rosary = Language.entries.flatMap { language ->
            Mystery.entries.map { mystery ->
                val prayer = Prayers.rosary(mystery, language)
                Item(prayer.id, prayer.title, language, "", 1, prayer.cues)
            }
        }
        for (language in Language.entries) {
            val shrines = album("shrines", language)
            val wake = album("departed", language).single { it.id.endsWith("/wake") }
            val saturday = shrines.single { it.id.endsWith("/first-saturday") }
            val friday = shrines.single { it.id.endsWith("/first-friday") }
            val targets = listOf(Shelf("ROSARY", "Rosary", 1, rosary),
                Shelf("prayerbook.litanies", "Litanies", 1, album("litanies", language)))
            for (guide in listOf(wake, saturday)) {
                assertEquals("rosary-glorious", guide.followUp(targets, lent, false)?.id)
                assertEquals("rosary-sorrowful", guide.followUp(targets, lent, true)?.id)
                assertEquals(language, guide.followUp(targets, lent, true)?.language)
            }
            assertEquals("pack/prayerbook.litanies/sacred-heart", friday.followUp(targets, lent, false)?.id)
        }
    }
}
