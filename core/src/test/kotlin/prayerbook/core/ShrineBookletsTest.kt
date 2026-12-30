package prayerbook.core

import org.junit.Test
import prayerbook.core.ShrineBooklets.sections
import prayerbook.devotions.Devotions
import prayerbook.pack.guideParagraphs
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ShrineBookletsTest {
    private val weekly = mapOf(BookletId.BACLARAN to 8, BookletId.QUIAPO to 7, BookletId.CEBU to 7)
    private val series = listOf(BookletId.SANTO_NINO, BookletId.JOSEPH, BookletId.JUDE)

    @Test fun everyBookmarkHasTheSameSectionAndPageInEitherLanguage() {
        val specs = weekly.keys.map { BookletSpec(it) } +
            series.flatMap { id -> (1..9).map { BookletSpec(id, day = it) } } +
            BookletSpec(BookletId.FIRST_FRIDAY) +
            Mystery.entries.map { BookletSpec(BookletId.FIRST_SATURDAY, mystery = it) }
        assertEquals(BookletId.entries.filter { it.isShrine }.toSet(), specs.map { it.id }.toSet())
        assertEquals(series.toSet(), BookletId.entries.filter { it.isNovena }.toSet())
        for (spec in specs) {
            val english = sections(spec, Language.EN)
            val filipino = sections(spec, Language.FIL)
            assertEquals(english.size, english.distinctBy { it.id }.size)
            assertEquals(english.map { it.id }, filipino.map { it.id })
            for ((en, fil) in english.zip(filipino)) {
                assertEquals(en.kind, fil.kind)
                assertEquals(en.art, fil.art)
                assertEquals(en.minutes, fil.minutes)
                assertEquals(en.pages.map { page -> page.map { it.id } }, fil.pages.map { page -> page.map { it.id } })
                assertTrue(en.title.isNotBlank() && fil.title.isNotBlank())
                assertTrue((en.pages + fil.pages).flatten().all { it.text.isNotBlank() })
            }
        }
    }

    @Test fun weeklyDevotionsKeepTheCompleteResponseOrder() {
        for ((id, count) in weekly) for (language in Language.entries) {
            val order = sections(BookletSpec(id), language)
            assertEquals(listOf("sign", "intentions", "devotion", "thanksgiving", "closing"), order.map { it.id })
            assertEquals(sign.cues(language), order.first().pages.single())
            assertEquals(order.first().pages, order.last().pages)
            assertEquals(Words("Opening prayer", "Panimulang panalangin")[language], order.first().outlineTitle(language))
            assertEquals(Words("Closing prayer", "Pangwakas na panalangin")[language], order.last().outlineTitle(language))
            val devotion = order[2]
            assertEquals(BookletKind.RESPONSE, devotion.kind)
            assertEquals(count, devotion.pages.size)
            assertEquals(Words("$count responses", "$count tugon")[language], devotion.responseCountLabel(language))
            for (page in devotion.pages) {
                assertEquals(listOf(Voice.LEAD, Voice.RESPONSE), page.map { it.voice })
                assertEquals(listOf(true, false), page.map { it.beginsPrayer })
            }
            assertTrue(order.all { it.minutes == 0 })
        }
        val quiapo = sections(BookletSpec(BookletId.QUIAPO), Language.EN)[2]
        assertEquals("Jesus Nazareno", quiapo.title)
        assertEquals("We lay before You the burden we carry today.", quiapo.pages[1].last().text)
    }

    @Test fun eachNovenaDayUsesItsOwnHeadingAndKeepsEveryParagraph() {
        for (id in series) {
            for (invalid in listOf(0, 10)) {
                assertFailsWith<IllegalArgumentException> { BookletSpec(id, day = invalid) }
            }
            val child = id == BookletId.SANTO_NINO
            val album = requireNotNull(Devotions.original(if (child) "prayerbook.shrines" else "prayerbook.novenas"))
            val prefix = if (child) "santo-nino" else id.name.lowercase()
            for (language in Language.entries) for (day in 1..9) {
                val spec = BookletSpec(id, day = day)
                val order = sections(spec, language)
                assertEquals(listOf("sign", "day", "intention", "closing"), order.map { it.id })
                val entry = album.entries.single { it.id == "$prefix-$day" }
                val text = Words(entry.textEn, entry.textFil)[language]
                val title = Words(entry.titleEn, entry.titleFil)[language]
                val parts = guideParagraphs(text)
                val reading = order[1]
                assertEquals(if (child) title.substringAfter(" · ") else parts.first(), reading.title)
                assertEquals(Words("Day $day", "Araw $day")[language], reading.subtitle)
                assertEquals(if (child) parts else parts.drop(1), reading.pages.single().map { it.text })
                val source = listOf(Cue(entry.id, "", text, Voice.LEAD))
                assertEquals(order, sections(spec, language, source, sourceTitle = title))
            }
        }
    }

    @Test fun firstFridayUsesTheSameSacredHeartLitanyAsTheStandaloneReader() {
        val spec = BookletSpec(BookletId.FIRST_FRIDAY)
        val litany = requireNotNull(Devotions.original("prayerbook.litanies")).entries.single { it.id == "sacred-heart" }
        for (language in Language.entries) {
            val text = Words(litany.textEn, litany.textFil)[language]
            val source = listOf(Cue(litany.id, "", text, Voice.LEAD))
            val order = sections(spec, language, litany = source)
            assertEquals(sections(spec, language), order)
            assertEquals(listOf("reparation", "litany", "silence"), order.map { it.id })
            assertEquals(Words("A moment of reparation", "Sandali ng pagbabayad-puri")[language], order.first().title)
            val expected = requireNotNull(passageLayout("pack/prayerbook.litanies/sacred-heart", language, text, null))
            assertEquals(BookletKind.LITANY, order[1].kind)
            val count = expected.pages.size
            assertEquals(Words("$count invocations", "$count pagsamo")[language], order[1].responseCountLabel(language))
            assertEquals(expected.pages.map { it.map(Cue::text) }, order[1].pages.map { it.map(Cue::text) })
            assertEquals(BookletArt.HOST, order.last().art)
            assertEquals(0, order.last().minutes)
            assertTrue(order.last().pages.single().single().text != order.first().title)
        }
    }

    @Test fun firstSaturdayIncludesBothRosarySignsAndTheOnlyTimedPause() {
        for (language in Language.entries) for (mystery in Mystery.entries) {
            val spec = BookletSpec(BookletId.FIRST_SATURDAY, mystery = mystery)
            val order = sections(spec, language)
            assertEquals(listOf("reparation", "rosary", "with-mary"), order.map { it.id })
            val rosary = Prayers.rosary(mystery, language)
            assertEquals(rosary.cues, order[1].pages.flatten())
            assertEquals(rosary.title, mystery.title(language))
            assertEquals(rosary.cues.firstNotNullOf { it.mystery }, mystery.firstSubject(language))
            assertTrue(order.last().pages.single().single().text.contains(rosary.title))
            assertEquals(BookletKind.PAUSE, order.last().kind)
            assertEquals(listOf(0, 0, 15), order.map { it.minutes })
            assertFailsWith<IllegalArgumentException> { order.first().copy(minutes = 15) }
        }
    }

    @Test fun installedEditionsRetainTheirPrayerTextAndVoiceBoundaries() {
        val language = Language.EN
        val edited = listOf(Cue("a", "", "First.\n\nLast.", Voice.LEAD))
        val spec = BookletSpec(BookletId.JOSEPH)
        val day = sections(spec, language, edited, sourceTitle = "A new intention")[1]
        assertEquals("A new intention", day.title)
        assertEquals(listOf("First.", "Last."), day.pages.single().map { it.text })
        val weekly = BookletSpec(BookletId.CEBU)
        val plain = sections(weekly, language, edited)[2]
        assertEquals(BookletKind.PRAYER, plain.kind)
        assertEquals(null, plain.responseCountLabel(language))
        assertEquals(day.pages.single().map { it.text }, plain.pages.single().map { it.text })
        val pairs = listOf(Cue("a", "", "Call.", Voice.LEAD), Cue("b", "", "Reply.", Voice.RESPONSE, beginsPrayer = false))
        assertEquals(listOf(pairs), sections(weekly, language, pairs)[2].pages)
        val friday = BookletSpec(BookletId.FIRST_FRIDAY)
        assertEquals("An offering", sections(friday, language, edited, sourceTitle = "An offering").first().title)
        assertEquals(listOf(pairs), sections(friday, language, litany = pairs)[1].pages)
        assertEquals("1 invocation", sections(friday, language, litany = pairs)[1].responseCountLabel(language))
        assertEquals(BookletKind.PRAYER, sections(friday, language, litany = edited)[1].kind)
    }
}
