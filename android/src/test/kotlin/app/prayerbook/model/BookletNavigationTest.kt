package app.prayerbook.model

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.*

class BookletNavigationTest {
    @Test fun standaloneTitlesWorkInEitherLanguageWithoutCloningTheCatalog() {
        assertEquals(listOf(BookletId.ROSARY), findBooklets("rosary for the departed"))
        assertEquals(listOf(BookletId.REST), findBooklets("Kapahingahang Walang Hanggan"))
        assertEquals(listOf(BookletId.LITANY), findBooklets("Litanya para sa mga yumao"))
        assertTrue(findBooklets(" ").isEmpty())
    }

    @Test fun everyStepReversesAcrossSectionsAndLanguages() {
        for (mode in UndasMode.entries) for (litany in listOf(true, false)) {
            val spec = BookletSpec(BookletId.UNDAS, mode, includeLitany = litany)
            val english = spec.sections(Language.EN, null)
            val filipino = spec.sections(Language.FIL, null)
            val all = english.flatMap { section -> section.pages.indices.map { BookletPlace(section.id, it) } }
            for ((index, place) in all.withIndex()) {
                assertEquals(all.getOrNull(index + 1), english.adjacent(place, true))
                assertEquals(all.getOrNull(index - 1), filipino.adjacent(place, false))
            }
            assertNull(english.adjacent(BookletPlace("missing"), true))
        }
    }

    @Test fun bookmarksIdentifyTheExactMysteryAndBeadAndRejectStaleEditions() {
        val spec = BookletSpec(BookletId.UNDAS, mystery = Mystery.SORROWFUL, includeLitany = false)
        val sections = spec.sections(Language.EN, null)
        val rosary = sections.single { it.kind == BookletKind.ROSARY }
        val index = rosary.pages.indexOfFirst { it.first().decade == 3 && it.first().bead == 5 }
        val mark = BookletMark(spec, BookletPlace(rosary.id, index), 3, rosary.pages.size)
        assertEquals(mark, BookletMark.decode(mark.encode()))
        val translated = spec.sections(Language.FIL, null)
        assertTrue(mark.matches(translated, 3))
        assertTrue(mark.label(Language.FIL, translated).contains("Butil 5"))
        assertFalse(mark.matches(sections, 4))
        assertFalse(mark.copy(count = 1).matches(sections, 3))
        assertFalse(mark.copy(place = BookletPlace("rosary", -1)).matches(sections, 3))
        assertFalse(mark.copy(place = BookletPlace("missing")).matches(sections, 3))
    }

    @Test fun incompleteOrInvalidBookmarksAreIgnored() {
        for (bad in listOf("", "UNDAS", "PASIYAM|FULL|GLORIOUS|true|10|sign|0|1|1",
            "UNDAS|FULL|GLORIOUS|invalid|1|rosary|0|1|79", "UNDAS|FULL|GLORIOUS|true|1|rosary|x|1|79")) {
            assertNull(BookletMark.decode(bad))
        }
    }

    @Test fun onlyDepartedTextEntriesUseTheBookletReader() {
        val item = Item("pack/prayerbook.departed/undas", "Custom name", Language.EN, "", 0,
            listOf(Cue("text", "", "Custom prayer", Voice.LEAD)))
        val spec = requireNotNull(item.departedSpec())
        val short = spec.copy(mode = UndasMode.SHORT).sections(Language.EN, item)
        assertEquals("Custom prayer", short.single().pages.single().single().text)
        assertNull(item.copy(id = "pack/other/undas").departedSpec())
        assertNull(item.copy(id = "pack/prayerbook.departed/custom").departedSpec())
        assertNull(item.copy(media = "recording").departedSpec())
        assertNull(item.copy(youtube = "url").departedSpec())
        assertNull(item.copy(cues = emptyList()).departedSpec())
    }
}
