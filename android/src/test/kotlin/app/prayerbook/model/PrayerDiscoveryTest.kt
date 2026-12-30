package app.prayerbook.model

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.pack.Guide
import prayerbook.pack.Occasion
import prayerbook.pack.Rhythm
import prayerbook.pack.SeriesDay

class PrayerDiscoveryTest {
    private fun catalog(language: Language) = projectShelves(language, emptyMap(), emptyList())

    @Test fun groupedNovenaResumesFirstMissedDayAndExactSearchStillOpensOneDay() {
        for (language in Language.entries) {
            val items = catalog(language).flatMap { it.items }
            val mercy = Series.MERCY
            val shared = items.filter { it.part?.series == mercy }
            val results = groupedSearch(shared + items, "mercy")
            assertEquals(results.size, results.distinctBy { it.key }.size)
            val novena = results.filterIsInstance<SearchResult.Sequence>().single { it.series == mercy }
            assertEquals((1..9).toList(), novena.days.map { it.part?.number })
            assertEquals(2, novena.next(setOf(mercy.part(1).key, mercy.part(3).key), 0)?.part?.number)
            assertNull(novena.next((1..9).map { mercy.part(it).key }.toSet(), 0))
            for (query in listOf("Divine Mercy Day 5", "Nobena sa Banal na Awa · Araw 5", "araw 5 Banal na Awa")) {
                val prayer = groupedSearch(shared + items, query).single() as SearchResult.Prayer
                assertEquals(mercy.part(5), prayer.item.part)
                assertEquals(language, prayer.item.language)
            }
        }
    }

    @Test fun studioSeriesWithReflectionTitlesAndSimilarDayNumbersAreSearchable() {
        val days = (1..12).map { day ->
            Item("pack/home.week/prayer-$day", "Intention $day", Language.EN, "Home", 0,
                guide = Guide(day = SeriesDay("days", "Family prayers", "Dasal ng pamilya", day, 12)))
        }
        val family = groupedSearch(days.reversed(), "Dasal ng pamilya").single() as SearchResult.Sequence
        assertEquals(days, family.days)
        assertEquals(days.first(), (groupedSearch(days, "Family prayers Day 1").single() as SearchResult.Prayer).item)
        assertEquals(days[9], (groupedSearch(days, "Araw 10").single() as SearchResult.Prayer).item)
        assertEquals(days[4], (groupedSearch(days, "Intention 5").single() as SearchResult.Prayer).item)
        assertTrue(groupedSearch(days, "Day 13").isEmpty())
    }

    @Test fun stationSearchUsesTheActualBookmarkAndOnlyAvailableEntries() {
        val items = catalog(Language.FIL).flatMap { it.items }.filter { it.part?.series == Series.STATIONS }
        val stations = groupedSearch(items, "Stations of the Cross").single() as SearchResult.Sequence
        assertEquals(1, stations.next(emptySet(), 0)?.part?.number)
        assertEquals(7, stations.next(emptySet(), 7)?.part?.number)
        val exact = groupedSearch(items, "Estasyon 11").single() as SearchResult.Prayer
        assertEquals(11, exact.item.part?.number)
    }

    @Test fun wakeAndAnniversaryStaySeparateFromTheUnfinishedPasiyam() {
        for (language in Language.entries) {
            val occasion = Occasion.DEPARTED
            val matches = occasionIndex(catalog(language)).getValue(occasion)
            val pasiyam = requireNotNull(matches.single { it.series != null }.series)
            val initial = occasionSections(occasion, matches, emptySet())
            assertEquals(listOf(OccasionSection.NOW, OccasionSection.DAYS, OccasionSection.REMEMBRANCE),
                initial.keys.toList())
            val active = occasionSections(occasion, matches, setOf(pasiyam.part(1).key))
            assertEquals(listOf(OccasionSection.NOW, OccasionSection.CONTINUE, OccasionSection.REMEMBRANCE),
                active.keys.toList())
            assertEquals("wake", active.getValue(OccasionSection.NOW).first().item.id.substringAfterLast('/'))
            assertEquals(pasiyam, active.getValue(OccasionSection.CONTINUE).single().series)
            assertEquals(listOf("fortieth-day", "anniversary", "undas"),
                active.getValue(OccasionSection.REMEMBRANCE).map { it.item.id.substringAfterLast('/') })
            assertEquals(matches.size, active.values.flatten().size)
            val complete = (1..pasiyam.length).map { pasiyam.part(it).key }.toSet()
            assertEquals(initial.keys, occasionSections(occasion, matches, complete).keys)
        }
    }

    @Test fun studioOccasionsUseStableTagsAndKeepPrivateEntriesStandalone() {
        val occasion = Occasion.DEPARTED
        val now = Item("pack/other.home/anniversary", "Today", Language.EN, "Home", 0,
            guide = Guide(listOf(occasion), privateReading = true))
        val scheduled = now.copy(id = "pack/other.home/visit", guide = Guide(listOf(occasion), Rhythm.UNDAS))
        val shelf = Shelf("other.home", "Home", 0, listOf(now, scheduled))
        val matches = occasionIndex(listOf(shelf)).getValue(occasion)
        val sections = occasionSections(occasion, matches, emptySet())
        assertEquals(now, sections.getValue(OccasionSection.NOW).single().item)
        assertEquals(scheduled, sections.getValue(OccasionSection.REMEMBRANCE).single().item)
        assertTrue(groupedSearch(shelf.items, "").all { it is SearchResult.Prayer })
    }

    @Test fun everyAlphabetJumpTargetsTheVisibleLetterHeading() {
        for (language in Language.entries) {
            val index = prayerIndex(catalog(language), language)
            val positions = letterPositions(index)
            val rows = index.flatMap { (letter, matches) -> listOf(letter) + matches.map { it.key } }
            assertEquals(index.keys, positions.keys)
            for ((letter, offset) in positions) assertEquals(letter, rows[offset])
        }
    }
}
