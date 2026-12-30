package app.prayerbook.model

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.devotions.Devotions
import prayerbook.pack.InstalledAlbum
import java.io.File

class SeriesTest {
    @Test fun positionLabelsUseTheActualSeriesLengthAndSharedTerminology() {
        val day = Series.MERCY.part(2)
        val station = Series.STATIONS.part(3)
        assertEquals("Day 2 of 9", day.positionLabel(Language.EN))
        assertEquals("Araw 2 sa 9", day.positionLabel(Language.FIL))
        assertEquals("Station 3 of 14", station.positionLabel(Language.EN))
        assertEquals("Estasyon 3 sa 14", station.positionLabel(Language.FIL))
    }

    @Test fun aRetiredDayCanStillLeadToTheFirstAvailableUnfinishedDay() {
        val revised = Devotions.original("prayerbook.novenas")!!.items(Language.FIL)
            .filter { it.part?.series == Series.JOSEPH && it.part!!.number in 3..4 }
        val shelves = listOf(Shelf("prayerbook.novenas", "Mga Nobena", 1, revised.reversed()))
        val retired = Series.JOSEPH.part(2).key
        assertEquals(revised.first(), nextReadings(shelves, setOf(retired)).single())
        assertTrue(nextReadings(shelves, setOf(Series.JUDE.part(2).key)).isEmpty())
    }

    @Test fun titleMatchesPrecedePrayersThatReciteThemInBothLanguages() {
        for (language in Language.entries) {
            val rosary = prayerbook.core.Prayers.rosary(prayerbook.core.Mystery.entries.first(), language)
            val hail = prayerbook.core.Prayers.familiar(language).single { it.id == "hail-mary" }
            val items = listOf(rosary, hail, hail).map { Item(it.id, it.title, language, "", 1, it.cues) }
            assertEquals(items.take(2), searchPrayers(items, " "))
            assertEquals(items.take(2).reversed(), searchPrayers(items, "  ${hail.title.lowercase()}  "))
            assertEquals(items[1], searchPrayers(items, hail.title.take(3)).first())
            assertTrue(searchPrayers(items, "zzzx").isEmpty())
        }
    }

    @Test fun englishNarrationNeverOverridesReadableFilipinoText() {
        val album = Devotions.original("prayerbook.novenas")!!
        val day = album.entries.first().copy(mediaEn = "english.m4a",
            cuesEn = listOf(prayerbook.pack.Cue(0, "English cue")))
        val filipino = album.copy(entries = listOf(day)).items(Language.FIL).single()
        assertNull(filipino.media)
        assertTrue(filipino.times.isEmpty())
        assertEquals(day.textFil, filipino.cues.single().text)
    }

    @Test fun daysCanBeCheckedOutOfOrderAndNeverSpillIntoAnotherNovena() {
        val series = Series.JOSEPH
        val checked = (1..9).filterNot { it == 4 }.map { series.part(it).key }.toSet()
        assertEquals(4, series.nextDay(checked))
        assertEquals(1, Series.JUDE.nextDay(checked))
        assertNull(series.nextDay(checked + series.part(4).key))
        assertEquals(Part.of("novena-4"), Part.of("pack/prayerbook.novenas/mercy-4"))
    }

    @Test fun unrelatedStudioLinksAndMalformedDaysAreOrdinaryEntries() {
        for (id in listOf("pack/sample.family/mercy-1", "novena-10", "novena-+3",
            "pack/prayerbook.stations/station-1", "pack/prayerbook.stations/station-15",
            "pack/prayerbook.filipino/simbang-gabi-0")) assertNull(id, Part.of(id))
        for (series in Series.entries) {
            val parts = Devotions.albums.flatMap { it.items(Language.FIL) }
                .mapNotNull { it.part }.filter { it.series == series }
            assertEquals((1..series.length).toList(), parts.map { it.number })
        }
    }

    @Test fun todayOffersOnlyTheFirstUnfinishedDayOfActiveSeries() {
        val shelves = projectShelves(Language.FIL, emptyMap(), emptyList())
        val mercy = Series.MERCY
        val history = setOf(mercy.part(1).key, mercy.part(3).key, Series.SIMBANG.part(1).key)
        val duplicate = shelves.first { it.id == "prayerbook.novenas" }
        assertTrue(nextReadings(shelves, emptySet()).isEmpty())
        val active = nextReadings(shelves + duplicate, history)
        assertEquals(listOf(Series.SIMBANG.part(2), mercy.part(2)), active.map { it.part })
        assertTrue(active.all { it.language == Language.FIL })
        val done = history + (1..9).map { mercy.part(it).key }
        assertEquals(Series.SIMBANG.part(2), nextReadings(shelves, done).single().part)
        assertEquals(4, mercy.nextDay(history, listOf(3, 4, 1)))
    }

    @Test fun onlyNewerEditionsReplaceTheOriginalAndKeepTheirFavoriteIdentity() {
        val en = Language.EN
        val original = Devotions.original("prayerbook.novenas")!!
        val folder = File("unneeded")
        val mercy = mapOf(Collection.MERCY to listOf(Item("novena-1", "Legacy", en, "", 1)))
        fun catalog(version: Int) = projectShelves(en, mercy, listOf(
            InstalledAlbum(original.copy(version = version, titleEn = "Revised"), folder),
            InstalledAlbum(original.copy(id = "family.extra", titleEn = "Personal"), folder)
        ))
        val base = projectShelves(en, mercy, emptyList())
        assertEquals(base, catalog(1).dropLast(1))
        val revised = catalog(2)
        assertEquals(base.map { it.id }, revised.dropLast(1).map { it.id })
        val updated = revised.single { it.id == original.id }
        assertEquals("Revised", updated.title)
        assertEquals(2, updated.items.first().revision)
        assertEquals("novena-1", updated.items.first().favoriteKey)
        assertEquals(updated.items.first(), revised.first().items.single())
        assertEquals("Personal", revised.last().title)
        assertEquals(0, revised.last().items.count { it.part != null })
    }
}
