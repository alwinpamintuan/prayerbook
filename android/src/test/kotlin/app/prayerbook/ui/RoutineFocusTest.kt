package app.prayerbook.ui

import app.prayerbook.model.*
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.*
import prayerbook.devotions.Devotions

class RoutineFocusTest {
    private fun Prayer.item(language: Language) = Item(id, title, language, "", 0, cues)

    @Test fun everyBeadKeepsItsOwnPageAndOnlyTheStrandMovesForAnIdenticalResponse() {
        for (language in Language.entries) {
            val prayers = Mystery.entries.map { Prayers.rosary(it, language) } + Prayers.chaplet(language)
            for (prayer in prayers) {
                val reading = RoutineReading(prayer.item(language))
                assertEquals(prayer.cues, reading.pages.flatten())
                val smallBeads = reading.pages.indices.filter { reading.pages[it].first().bead > 0 }
                assertEquals(if (prayer.id == "chaplet") 50 else 53, smallBeads.size)
                for (i in smallBeads) {
                    val cue = reading.pages[i].first()
                    assertEquals(cue.bead > 1, reading.turn(i - 1) == reading.turn(i))
                    val expected = if (cue.bead == 1) language.pick("First bead", "Unang butil")
                        else language.pick("Next bead", "Susunod na butil")
                    assertEquals(expected, reading.nextLabel(i - 1, null, compact = false))
                }
            }
        }
    }

    @Test fun signLeadsToTheFirstInvocationAndOnlyTheEndOfTheRoutineOffersFinish() {
        for (language in Language.entries) {
            val loreto = Devotions.albums.flatMap { it.items(language) }.single { it.id.endsWith("/loreto") }
            val rosary = RoutineReading(Prayers.rosary(Mystery.JOYFUL, language).item(language))
            val last = rosary.pages.lastIndex
            assertEquals("sign-lead", rosary.pages[last].first().id)
            assertEquals(loreto.title, rosary.nextLabel(last, loreto, compact = false))
            val next = language.pick("Next prayer", "Susunod na dasal")
            assertEquals(next, rosary.nextLabel(last, loreto, compact = true))

            val litany = RoutineReading(loreto)
            assertTrue(litany.litany)
            assertEquals(67, litany.pages.size)
            assertEquals(language.pick("Next invocation", "Susunod na pagsamo"),
                litany.nextLabel(0, null, compact = false))
            val father = Prayers.familiar(language).single { it.id == "our-father" }.item(language)
            assertEquals(father.title, litany.nextLabel(litany.pages.lastIndex, father, compact = false))
            assertEquals(next, litany.nextLabel(litany.pages.lastIndex, father, compact = true))
            assertEquals(father.cues, RoutineReading(father).pages.single())
            assertEquals(loreto.title, RoutineReading(father).nextLabel(0, loreto, compact = false))
            assertEquals(language.pick("Finish", "Tapos"), RoutineReading(father).nextLabel(0, null, compact = false))
        }
    }

    @Test fun optionalReflectionAndTimerNeverChangeTheRoutinePageOrder() {
        for (language in Language.entries) {
            val prayers = Mystery.entries.map { Prayers.rosary(it, language) } + Prayers.chaplet(language)
            for (prayer in prayers) {
                val reading = RoutineReading(prayer.item(language))
                val timed = reading.pages.indices.filter { reading.page(it, handsFree = true) == DevotionPage.TIMED }
                assertEquals(50, timed.size)
                for (i in timed) {
                    assertEquals(DevotionPage.PRAYER, reading.page(i, handsFree = false))
                    assertTrue(reading.pages[i].first().decade > 0)
                    assertTrue(i > 0 && i < reading.pages.lastIndex)
                }
                val scenes = reading.pages.indices.filter { reading.page(it, handsFree = false) == DevotionPage.MYSTERY }
                assertEquals(if (prayer.id == "chaplet") 0 else 5, scenes.size)
                for (i in scenes) {
                    assertEquals(DevotionPage.MYSTERY, reading.page(i, handsFree = true))
                    assertNotNull(mysteryReflection(prayer.id, reading.pages[i].first().decade, language))
                    assertEquals(DevotionPage.PRAYER, reading.page(i + 1, handsFree = true))
                }
            }
        }
    }
}
