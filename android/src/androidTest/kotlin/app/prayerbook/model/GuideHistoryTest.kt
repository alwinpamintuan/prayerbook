package app.prayerbook.model

import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.devotions.Devotions
import prayerbook.pack.Guide
import prayerbook.pack.SeriesDay

class GuideHistoryTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun privateReadingNeverWritesOrClearsAnExistingBookmark() {
        val name = "guide-" + UUID.randomUUID()
        try {
            val preferences = context.getSharedPreferences(name, 0)
            val reading = ReadingProgress(preferences)
            val rosary = Catalog(context.assets).load(Language.EN).getValue(Collection.ROSARY).first()
            reading.mark(rosary, 8)
            val before = preferences.all
            for (language in Language.entries) {
                val examination = Devotions.original("prayerbook.everyday")!!.items(language)
                    .single { it.id.endsWith("/examination-of-conscience") }
                val guides = Devotions.original("prayerbook.confession")!!.items(language) + examination
                assertTrue(guides.isNotEmpty())
                for (guide in guides) {
                    reading.onOpen(guide)
                    reading.mark(guide, 2)
                    assertFalse(reading.started(guide))
                    assertFalse(reading.canResume(guide))
                    assertEquals(0, reading.index(guide))
                    reading.mark(guide, null)
                    assertEquals(before, preferences.all)
                }
            }
            val restored = ReadingProgress(preferences)
            assertEquals(rosary.id, restored.checkpoint()?.id)
            assertEquals(8, restored.index(rosary))
        } finally {
            context.deleteSharedPreferences(name)
        }
    }

    @Test fun aBilingualGuideResumesOnTheSameStepAfterChangingLanguages() {
        val name = "guide-" + UUID.randomUUID()
        try {
            fun open() = ReadingProgress(context.getSharedPreferences(name, 0))
            val album = Devotions.original("prayerbook.departed")!!
            fun wake(language: Language) = album.items(language).single { it.id.endsWith("/wake") }
            val fil = wake(Language.FIL)
            val en = wake(Language.EN)
            open().mark(fil, 3)
            assertEquals(Language.EN, open().checkpoint(Language.EN)?.language)
            assertTrue(open().canResume(en))
            assertEquals(3, open().index(en))
            assertEquals(0, open().index(en.copy(revision = en.revision + 1)))
            open().mark(en, null)
            assertNull(open().checkpoint(Language.FIL))
            assertFalse(open().started(fil))
        } finally {
            context.deleteSharedPreferences(name)
        }
    }

    @Test fun resumeRecognizesTheSharedStationAndLinkedChapletAcrossEditions() {
        val name = "shared-" + UUID.randomUUID()
        try {
            fun open() = ReadingProgress(context.getSharedPreferences(name, 0))
            fun part(album: String, language: Language, id: String) =
                Devotions.original(album)!!.items(language).single { it.id.endsWith("/$id") }
            open().onOpen(part("prayerbook.stations", Language.EN, "station-02"))
            assertTrue(open().canResume(part("prayerbook.stations", Language.FIL, "station-02")))
            assertFalse(open().canResume(part("prayerbook.stations", Language.FIL, "station-03")))
            open().markMercy(part("prayerbook.novenas", Language.FIL, "mercy-2"), 17)
            assertTrue(open().canResume(part("prayerbook.novenas", Language.EN, "mercy-2")))
            assertFalse(open().canResume(part("prayerbook.novenas", Language.EN, "mercy-3")))
        } finally {
            context.deleteSharedPreferences(name)
        }
    }

    @Test fun languageSwitchPreservesBothBookmarksUntilTheReaderChooses() {
        val name = "language-" + UUID.randomUUID()
        try {
            val preferences = context.getSharedPreferences(name, 0)
            fun open() = ReadingProgress(preferences)
            fun checkPlaces(from: Item, to: Item, page: Int, saved: Int) {
                open().mark(from, page)
                assertTrue(open().canResume(from))
                assertFalse(open().canResume(to))
                open().mark(to, saved)
                open().mark(from, page)
                val before = preferences.all
                val choice = requireNotNull(matchingBookmark(from, to, open().index(from), open().index(to)))
                assertEquals(before, preferences.all)
                assertEquals(saved, choice.saved)
                open().mark(to, choice.saved)
                assertEquals(saved, open().index(to))
                assertEquals(page, open().index(from))
                open().mark(to, choice.current)
                assertTrue(open().canResume(to))
                assertEquals(page, open().index(to))
                assertEquals(page, open().index(from))
                assertEquals(Language.FIL, open().checkpoint()?.language)
                open().mark(to, null)
                open().onOpen(to)
                assertNull(open().checkpoint())
                open().onOpen(from)
                assertEquals(Language.EN, open().checkpoint()?.language)
                assertEquals(page, open().index(from))
                assertFalse(open().started(to))
            }
            val catalog = Catalog(context.assets)
            val english = catalog.load(Language.EN).values.flatten()
            val filipino = catalog.load(Language.FIL).values.flatten()
            for (id in listOf("rosary-sorrowful", "chaplet")) {
                val from = english.single { it.id == id }
                val to = filipino.single { it.id == id }
                val fifth = from.cues.filter { it.beginsPrayer }.indexOfFirst { it.decade == 1 && it.bead == 5 }
                assertTrue(fifth > 0)
                checkPlaces(from, to, fifth + 1, fifth)
            }
            for ((album, id, page) in listOf(
                Triple("prayerbook.litanies", "loreto", 13), Triple("prayerbook.everyday", "angelus", 5)
            )) {
                fun item(language: Language) = Devotions.original(album)!!.items(language).single { it.id.endsWith("/$id") }
                checkPlaces(item(Language.EN), item(Language.FIL), page, 1)
            }
        } finally {
            context.deleteSharedPreferences(name)
        }
    }

    @Test fun restartingOneStudioSequenceClearsRetiredDaysAndKeepsOthers() {
        val name = "series-" + UUID.randomUUID()
        try {
            fun open() = ReadingProgress(context.getSharedPreferences(name, 0))
            fun series(album: String, count: Int) = Item(
                "pack/$album/petition", "Petition", Language.EN, "Family", 1,
                guide = Guide(day = SeriesDay("hope", "Hope", "Pag-asa", 1, count))
            ).part!!.series
            val first = series("sample.one", 12)
            val second = series("sample.two", 3)
            val reading = open()
            reading.toggle(first.part(12))
            reading.toggle(first.part(1))
            reading.toggle(second.part(1))
            reading.toggle(Series.MERCY.part(1))
            assertEquals(2, first.nextDay(open().prayed))
            open().restart(series("sample.one", 3))
            val restored = open().prayed
            assertEquals(setOf(second.part(1).key, Series.MERCY.part(1).key), restored)
        } finally {
            context.deleteSharedPreferences(name)
        }
    }
}
