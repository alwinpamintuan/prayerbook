package prayerbook.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import prayerbook.core.DepartedBooklets.sections
import prayerbook.devotions.Devotions
import prayerbook.pack.guideParagraphs

class DepartedBookletsTest {
    private val full = BookletSpec(BookletId.UNDAS)
    private val family = full.copy(mode = UndasMode.FAMILY)
    private val short = full.copy(mode = UndasMode.SHORT)

    @Test fun changingLanguagePreservesEverySectionAndPage() {
        val specs = BookletId.entries.filterNot { it.isShrine || it.isCross }.map { BookletSpec(it) } +
            listOf(short, family, full.copy(includeLitany = false)) +
            (2..9).map { BookletSpec(BookletId.PASIYAM, day = it) }
        for (spec in specs) {
            val english = sections(spec, Language.EN)
            val filipino = sections(spec, Language.FIL)
            assertEquals(english.size, english.distinctBy { it.id }.size)
            assertEquals(english.map { it.id }, filipino.map { it.id })
            for ((en, fil) in english.zip(filipino)) {
                assertEquals(en.kind, fil.kind)
                assertEquals(en.reader, fil.reader)
                assertEquals(en.art, fil.art)
                assertEquals(en.pages.size, fil.pages.size)
                assertTrue(en.title.isNotBlank() && fil.title.isNotBlank())
                assertEquals(en.subtitle.isBlank(), fil.subtitle.isBlank())
                for ((page, translated) in en.pages.zip(fil.pages)) {
                    assertEquals(page.map { it.id }, translated.map { it.id })
                    assertEquals(page.map { it.voice }, translated.map { it.voice })
                    assertTrue((page + translated).all { it.text.isNotBlank() })
                    if (en.kind == BookletKind.RESPONSE || en.kind == BookletKind.LITANY) {
                        assertEquals(listOf(Voice.LEAD, Voice.RESPONSE), page.map { it.voice })
                        assertEquals(listOf(true, false), page.map { it.beginsPrayer })
                    }
                }
            }
        }
    }

    @Test fun modesShareReadingsAndOnlyFullUndasCanIncludeTheLitany() {
        for (language in Language.entries) {
            val visit = sections(short, language).single()
            assertEquals("undas", visit.id)
            assertEquals(2, visit.pages.single().size)
            val home = sections(family, language)
            assertEquals(
                listOf("sign", "remembrance", "psalm", "gospel", "memory", "our-father", "petitions", "rest", "closing"),
                home.map { it.id },
            )
            assertEquals(16, home.sumOf { it.pages.size })
            assertEquals(home, sections(family.copy(includeLitany = false), language))
            assertEquals(listOf("remembrance", "memory"), home.filter { it.kind == BookletKind.PAUSE }.map { it.id })
            assertEquals("psalm", home.single { it.reader }.id)
            assertEquals(4, home.single { it.reader }.pages.size)
            assertEquals(ourFather.cues(language), home[5].pages.single())

            val complete = sections(full, language)
            assertEquals(home.take(5), complete.take(5))
            assertEquals(home.takeLast(2), complete.takeLast(2))
            assertEquals(100, complete.sumOf { it.pages.size })
            val petitions = sections(full.copy(includeLitany = false), language)
            assertEquals(94, petitions.sumOf { it.pages.size })
            assertEquals(home.takeLast(3), petitions.takeLast(3))
        }
    }

    @Test fun rosaryRetainsEveryBeadAndOmitsOnlyTheTwoSignsWhenEmbedded() {
        for (language in Language.entries) for (mystery in Mystery.entries) {
            val prayer = Prayers.rosary(mystery, language)
            val rosary = sections(BookletSpec(BookletId.ROSARY, mystery = mystery), language)
            assertEquals(listOf("remembrance", "rosary", "rest"), rosary.map { it.id })
            val standalone = rosary[1]
            assertEquals(81, standalone.pages.size)
            assertEquals(prayer.cues, standalone.pages.flatten())
            assertEquals(prayer.title, standalone.title)
            val undas = sections(full.copy(mystery = mystery), language)
            val embedded = undas.single { it.kind == BookletKind.ROSARY }
            assertEquals(79, embedded.pages.size)
            assertEquals(standalone.pages.subList(1, 80), embedded.pages)
            assertEquals(1, undas.flatMap { it.pages }.count { it == sign.cues(language) })
            for (decade in 1..5) {
                val beads = embedded.pages.map { it.first() }.filter { it.decade == decade && it.bead > 0 }
                assertEquals((1..10).toList(), beads.map { it.bead })
            }
        }
    }

    @Test fun standaloneAndEmbeddedLitanyUseTheSameTenInvocationsAndTwoRestPages() {
        for (language in Language.entries) {
            val litany = sections(BookletSpec(BookletId.LITANY), language)
            assertEquals(litany, sections(full, language).takeLast(3).dropLast(1))
            val replies = litany.first().pages.map { it.last().text }
            assertEquals(10, replies.size)
            assertEquals(List(4) { replies.first() } + List(6) { replies.last() }, replies)
            assertNotEquals(replies.first(), replies.last())
            val rest = sections(BookletSpec(BookletId.REST), language).single()
            assertEquals(litany.last(), rest)
            assertEquals(2, rest.pages.size)
            assertEquals("Amen.", rest.pages.last().last().text)
        }
    }

    @Test fun pasiyamEachDayKeepsItsOwnMeditationAndReplacesOnlyKnownWrappers() {
        val entries = requireNotNull(Devotions.original("prayerbook.departed")).entries
        for (language in Language.entries) for (day in 1..9) {
            val spec = BookletSpec(BookletId.PASIYAM, day = day)
            val entry = entries.single { it.id == "pasiyam-$day" }
            val original = guideParagraphs(Words(entry.textEn, entry.textFil)[language])
            val main = sections(spec, language).single { it.id == entry.id }
            assertEquals(original[1], main.pages.single().single().text)
            assertEquals(Words("Day $day", "Araw $day")[language], main.subtitle)
            val edited = listOf(original.first(), "A", "B", original.last()).joinToString("\n\n")
            val source = listOf(Cue(entry.id, "", edited, Voice.LEAD))
            val updated = sections(spec, language, source).single { it.id == entry.id }
            assertEquals(listOf("A", "B"), updated.pages.single().map { it.text })
            val justTheOpening = sections(spec, language, sign.cues(language))
            assertEquals(1, justTheOpening.flatMap { it.pages }.flatten().count { it.text == original.first() })
        }
    }

    @Test fun studioEditsAreRetainedEvenIfTheirStructureChanged() {
        val custom = listOf(Cue("custom", "", "First.\n\nSecond.\n\nLast.", Voice.LEAD))
        val cases = mapOf(
            short to "undas",
            BookletSpec(BookletId.FORTIETH_DAY) to "fortieth-day",
            BookletSpec(BookletId.ANNIVERSARY) to "anniversary",
            BookletSpec(BookletId.PASIYAM) to "pasiyam-1",
            BookletSpec(BookletId.WAKE) to "wake",
        )
        for ((spec, key) in cases) {
            val main = sections(spec, Language.EN, custom).single { it.id == key }
            assertEquals(BookletKind.PRAYER, main.kind)
            assertEquals(custom.single().text, main.pages.single().joinToString("\n\n") { it.text })
        }
        val spec = BookletSpec(BookletId.WAKE)
        val wake = sections(spec, Language.EN).first()
        assertEquals(9, wake.pages.size)
        val edited = wake.pages[2].map { it.copy(text = "Edited ${it.text}") }
        assertEquals(edited, sections(spec, Language.EN, edited).first().pages.single())
    }
}
