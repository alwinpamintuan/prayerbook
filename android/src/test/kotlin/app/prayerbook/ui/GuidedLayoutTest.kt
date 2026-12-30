package app.prayerbook.ui

import app.prayerbook.model.readingGroups

import app.prayerbook.model.Item
import app.prayerbook.model.items
import app.prayerbook.model.pick
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers
import prayerbook.devotions.Devotions

class GuidedLayoutTest {
    @Test fun thirdMysteryAndPrayerNameStaySeparateAcrossTheFullDecade() {
        for (language in Language.entries) {
            val prayer = Prayers.rosary(Mystery.GLORIOUS, language)
            val item = Item(prayer.id, prayer.title, language, "", 1, prayer.cues)
            val pages = readingGroups(item.cues)
            val third = pages.indices.filter { pages[it].first().decade == 3 }
            val announcement = pages[third.first()].first()
            val mystery = language.pick("The Descent of the Holy Spirit", "Ang Pagbaba ng Espiritu Santo")
            val title = language.pick("Third mystery", "Ikatlong misteryo")
            assertEquals(ReaderHeading(title, null, mystery), item.readerHeading(announcement, third.first(), pages.size))
            val expected = ReaderHeading(title, mystery, language.pick("Hail Mary", "Aba Ginoong Maria"))
            val beads = third.filter { pages[it].first().bead > 0 }
            assertEquals((1..10).toList(), beads.map { pages[it].first().bead })
            for (index in beads) {
                val cue = pages[index].first()
                assertEquals(10, cue.beadCount)
                assertEquals(expected, item.readerHeading(cue, index, pages.size))
            }
            assertEquals(3, pages.count { it.first().beadCount == 3 })
        }
    }

    @Test fun chapletUsesDecadesAndFiftyBeadsWithoutInventingAMystery() {
        for (language in Language.entries) {
            val prayer = Prayers.chaplet(language)
            val item = Item(prayer.id, prayer.title, language, "", 1, prayer.cues)
            val pages = readingGroups(item.cues)
            assertEquals(50, pages.count { it.first().beadCount == 10 })
            for ((index, page) in pages.withIndex()) {
                val cue = page.first()
                val heading = item.readerHeading(cue, index, pages.size)
                assertNull(heading.subject)
                assertEquals(cue.title, heading.prayer)
                if (cue.bead == 0) assertEquals(0, cue.beadCount)
            }
        }
    }

    @Test fun baclaranTitlesSeparateLocationDevotionAndPrayerWithoutLosingStudioEdits() {
        for (language in Language.entries) {
            val book = Devotions.original("prayerbook.shrines")!!
            val prayer = book.items(language).single { it.id.endsWith("/baclaran") }
            val pages = readingGroups(prayer.cues)
            val lead = pages.first().first()
            assertEquals("Baclaran", prayer.shrineTitle)
            val expected = ReaderHeading(
                language.pick("Wednesday devotion", "Debosyon tuwing Miyerkules"),
                language.pick("Our Mother of Perpetual Help", "Ina ng Laging Saklolo"),
                language.pick("Prayer and response", "Dasal at tugon")
            )
            assertEquals(expected, prayer.readerHeading(lead, 0, pages.size))
            val renamed = prayer.copy(title = "Family", revision = prayer.revision + 1)
            assertNull(renamed.shrineTitle)
            assertEquals("Family", renamed.readerHeading(lead, 0, pages.size).prayer)
        }
    }

    @Test fun markerFollowsTheSameThreadAsTheCirclesAtEveryWidth() {
        for (count in listOf(3, 10)) for (width in listOf(280f, 372f, 640f)) {
            val arc = BeadArc(count, width, 24f, 10f, 31f)
            assertEquals(24f, arc.point(1f).x, .001f)
            assertEquals(width - 24f, arc.point(count.toFloat()).x, .001f)
            val halfway = arc.point((count + 1) / 2f)
            assertEquals(width / 2f, halfway.x, .001f)
            assertEquals(41f, halfway.y, .001f)
            for (i in 1..count) {
                assertEquals(arc.point(i.toFloat()).y, arc.point(count + 1f - i).y, .001f)
            }
            assertEquals(arc.point(1f), arc.point(.95f))
            assertEquals(arc.point(count.toFloat()), arc.point(count + .05f))
        }
    }
}
