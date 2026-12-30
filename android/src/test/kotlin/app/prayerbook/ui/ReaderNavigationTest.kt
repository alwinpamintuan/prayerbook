package app.prayerbook.ui

import app.prayerbook.model.*
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers

class ReaderNavigationTest {
    @Test fun visibleResponseNeverConsumesAnExtraTapForTrailingPadding() {
        // The 0.6 Filipino layout left roughly 3 dp of a 12 dp bottom inset off screen.
        for (density in 1..4) {
            val gap = 12 * density
            assertFalse(hasUnreadContent(3 * density, 0, gap))
            assertFalse(hasUnreadContent(900, 900 - gap, gap))
            assertTrue(hasUnreadContent(900, 900 - gap - 1, gap))
            assertFalse(hasUnreadContent(900, 900, gap))
            assertTrue(hasUnreadContent(1, 0, 0))
        }
    }

    @Test fun everyMysteryAndPrayerHasExactlyOneReachablePosition() {
        for (language in Language.entries) {
            val prayers = Mystery.entries.map { Prayers.rosary(it, language) } + Prayers.chaplet(language)
            for (prayer in prayers) {
                val item = Item(prayer.id, prayer.title, language, "", 1, prayer.cues)
                val steps = readingGroups(prayer.cues).map { it.first() }
                val chapters = item.prayerChapters(steps)
                assertEquals(7, chapters.size)
                assertEquals(steps.indices.toList(), chapters.flatMap { chapter ->
                    chapter.rows.flatMap { it.toList() }
                })
                assertEquals(language.pick("Opening prayers", "Panimulang dasal"), chapters.first().title)
                assertEquals(language.pick("Closing prayers", "Pangwakas na dasal"), chapters.last().title)
                for (decade in 1..5) {
                    val chapter = chapters[decade]
                    val ten = chapter.rows.single { it.first < it.last }
                    assertEquals((1..10).toList(), ten.map { steps[it].bead })
                    assertEquals(ten.first + 4, steps.indexOfFirst { it.decade == decade && it.bead == 5 })
                    assertEquals(chapter, chapters.single { ten.first + 4 in it })
                    assertEquals(steps[ten.first].mystery, chapter.mystery)
                }
                if (item.id == "chaplet") {
                    assertEquals(language.pick("Go to a prayer", "Pumili ng dasal"), item.navigationTitle())
                    assertEquals(4, chapters.last().rows.size)
                } else {
                    assertEquals(language.pick("Go to a bead", "Pumili ng butil"), item.navigationTitle())
                    assertEquals(3, chapters.first().rows.single { it.first < it.last }.count())
                }
            }
        }
    }

    @Test fun timingMarksNeverSplitASpokenExchangeInTheSilentReader() {
        val prayer = Prayers.familiar(Language.EN).single { it.id == "hail-mary" }
        val fragments = prayer.cues.map { it.copy(beginsPrayer = true) }
        val recorded = Item(prayer.id, prayer.title, Language.EN, "", 1, fragments,
            media = "file:///recording.m4a")
        assertTrue(fragments.size > 1)
        assertEquals(fragments, recorded.readingPages().single())
        assertEquals(fragments.size, recorded.copy(media = null).readingPages().size)

        val mediaOnlyDay = recorded.copy(id = "novena-1", cues = emptyList())
        assertTrue(mediaOnlyDay.readingPages().single().isEmpty())
        assertTrue(mediaOnlyDay.copy(media = null, youtube = "youtube").readingPages().single().isEmpty())
    }

    @Test fun endingShowsAnAvailableSkippedDayAndDoesNotAssumeTomorrow() {
        val series = Series.MERCY
        val readings = (1..3).map { Item("novena-$it", "Day $it", Language.EN, "", 1) }
        val shelves = listOf(Shelf("mercy", "Divine Mercy", 1, readings))
        val first = series.part(1)
        val second = series.part(2)
        val third = series.part(3)
        assertEquals(2, first.nextAfterPrayer(shelves, emptySet()))
        assertEquals(1, second.nextAfterPrayer(shelves, emptySet()))
        assertEquals(2, third.nextAfterPrayer(shelves, setOf(first.key)))
        assertNull(third.nextAfterPrayer(shelves, setOf(first.key, second.key)))
    }
}
