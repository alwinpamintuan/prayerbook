package app.prayerbook.ui

import app.prayerbook.model.readingGroups
import app.prayerbook.model.readingPages

import app.prayerbook.data.PrayerMode
import app.prayerbook.data.PrayerMode.*
import app.prayerbook.model.Item
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers

class DevotionPathTest {
    private fun forEachDevotion(check: (DevotionPath, Boolean) -> Unit) {
        for (language in Language.entries) {
            for (set in Mystery.entries) {
                check(DevotionPath(readingGroups(Prayers.rosary(set, language).cues)), true)
            }
            check(DevotionPath(readingGroups(Prayers.chaplet(language).cues)), false)
        }
    }

    @Test fun openingARepeatedPrayerPreservesEveryBeadInBothRosaryEditions() {
        for (language in Language.entries) for (set in Mystery.entries) {
            val full = readingGroups(Prayers.rosary(set, language).cues)
            for (groups in listOf(full, full.drop(1).dropLast(1))) {
                val path = DevotionPath(groups)
                for (i in path.steps.indices) {
                    val step = path.steps[i]
                    if (step.decade == 0 || step.bead == 0) continue
                    val first = path.smallBeads(i).first
                    assertEquals(i, path.openRow(i, first))
                    assertEquals(first - 1, path.openRow(i, first - 1))
                    assertEquals(DevotionPage.DECADE, path.contemplativePage(i, DecadeView.ORDER))
                    assertEquals(DevotionPage.MYSTERY, path.contemplativePage(i, DecadeView.REFLECTION))
                    assertEquals(DevotionPage.PRAYER, path.contemplativePage(i, DecadeView.TEXT))
                }
            }
        }
    }

    @Test fun onlyHandsFreeTransitionsBetweenMysteriesCanSkipOrPause() = forEachDevotion { path, rosary ->
        val announcements = path.steps.indices.filter {
            path.page(it, GUIDED) == DevotionPage.MYSTERY
        }
        val boundaries = announcements.drop(1)
        assertEquals(if (rosary) 4 else 0, boundaries.size)
        for (target in 1..path.steps.lastIndex) {
            val from = target - 1
            assertEquals(Advance(target), path.advance(from, handsFree = false, pauseMillis = 0L))
            assertEquals(Advance(target), path.advance(from, handsFree = true, pauseMillis = null))
            val crossing = target in boundaries
            assertEquals(Advance(target, pause = crossing), path.advance(from, handsFree = true, pauseMillis = 5000L))
            assertEquals(Advance(if (crossing) target + 1 else target),
                path.advance(from, handsFree = true, pauseMillis = 0L))
        }
    }

    @Test fun onlyTenSmallBeadsPerDecadeCanBeTimed() = forEachDevotion { path, rosary ->
        val steps = path.steps
        val timed = steps.indices.filter { path.page(it, HANDS_FREE) == DevotionPage.TIMED }
        assertEquals(50, timed.size)
        assertEquals(if (rosary) 5 else 0, steps.indices.count { path.page(it, GUIDED) == DevotionPage.MYSTERY })
        for (decade in 1..5) {
            val block = timed.filter { steps[it].decade == decade }
            assertEquals((1..10).toList(), block.map { steps[it].bead })
            assertEquals((block.first()..block.last()).toList(), block)
            assertEquals(DevotionPage.PRAYER, path.page(block.last() + 1, HANDS_FREE))
            for (mode in listOf(GUIDED, HANDS_FREE, CONTEMPLATIVE)) {
                assertEquals(1, block.map { path.motionKey(it, path.page(it, mode)) }.distinct().size)
            }
        }
    }

    @Test fun physicalBeadsPreserveTheLastConfirmedPlaceUntilLeavingTheDecade() = forEachDevotion { path, rosary ->
        val steps = path.steps
        val last = steps.lastIndex
        for (index in steps.indices) {
            val cue = steps[index]
            when {
                cue.decade == 0 -> for (mode in PrayerMode.entries) {
                    assertEquals(DevotionPage.PRAYER, path.page(index, mode))
                }
                cue.mystery == cue.text -> for (mode in PrayerMode.entries) {
                    assertEquals(DevotionPage.MYSTERY, path.page(index, mode))
                }
                else -> {
                    assertEquals(DevotionPage.DECADE, path.page(index, CONTEMPLATIVE))
                    assertEquals(DevotionPage.PRAYER, path.page(index, GUIDED))
                    val before = path.beforeDecade(index)
                    val after = path.afterDecade(index)
                    assertEquals(if (rosary) cue.decade else cue.decade - 1, steps[before].decade)
                    assertEquals(if (cue.decade == 5) 0 else cue.decade + 1, steps[after].decade)
                    assertTrue(before < index && after > index)
                    assertEquals(0, steps[after].bead)
                    if (rosary) assertEquals(DevotionPage.MYSTERY, path.page(before, CONTEMPLATIVE))
                }
            }
        }
        if (!rosary) for (mode in PrayerMode.entries) {
            assertEquals(DevotionPage.LINKED_END, path.page(last, mode, linked = true))
            assertEquals(DevotionPage.PRAYER, path.page(last, mode, linked = false))
        }
    }

    @Test fun aCorrectionNeverChangesTheDecadeOrSelectsALargeBead() = forEachDevotion { path, _ ->
        for (i in path.steps.indices.filter { path.page(it, CONTEMPLATIVE) == DevotionPage.DECADE }) {
            val beads = path.smallBeads(i).map(path.steps::get)
            assertEquals((1..10).toList(), beads.map { it.bead })
            assertTrue(beads.all { it.decade == path.steps[i].decade })
        }
    }

    @Test fun lastBeadNamesTheActualDestinationInBothEditions() = forEachDevotion { path, rosary ->
        for ((index, cue) in path.steps.withIndex()) {
            if (cue.bead != 10) continue
            if (rosary || cue.decade == 5) {
                assertEquals(path.steps[index + 1].title, path.destination(index, Language.EN))
            } else {
                assertEquals("Next decade", path.destination(index, Language.EN))
                assertEquals("Susunod na dekada", path.destination(index, Language.FIL))
            }
        }
    }

    @Test fun linkedDaysAndAllThreeClosingRepetitionsAreUnambiguous() {
        for (language in Language.entries) {
            val prayer = Prayers.chaplet(language)
            val item = Item(prayer.id, prayer.title, language, "", 0, prayer.cues)
            val path = DevotionPath(item.readingPages())
            val closing = path.steps.indices.filter { path.closingCount(it) != null }
            assertEquals(listOf(1, 2, 3), closing.map(path::closingCount))
            assertEquals(1, closing.map { path.motionKey(it, DevotionPage.PRAYER) }.distinct().size)
            val second = path.savedPlace(closing[1], item)
            assertTrue(second.endsWith(if (language == Language.EN) "2 of 3" else "2 sa 3"))
            assertEquals(if (language == Language.EN) "Day 2 of 9 · $second" else "Araw 2 sa 9 · $second",
                item.dayContext(2, second))
            assertEquals(second, item.dayContext(null, second))
            assertEquals(path.steps.last().title, path.destination(closing.last(), language))
            assertNull(path.destination(path.steps.lastIndex, language))
        }
    }
}
