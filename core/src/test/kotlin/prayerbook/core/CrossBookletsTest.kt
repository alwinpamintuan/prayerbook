package prayerbook.core

import org.junit.Test
import prayerbook.core.CrossBooklets.sections
import prayerbook.devotions.Devotions
import prayerbook.pack.guideParagraphs
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CrossBookletsTest {
    private val way = BookletSpec(BookletId.WAY)
    private val hour = BookletSpec(BookletId.HOLY_HOUR)
    private val visit = BookletSpec(BookletId.VISIT)
    private val prayers = mapOf(
        BookletId.SPIRITUAL_COMMUNION to "spiritual-communion",
        BookletId.ANIMA_CHRISTI to "anima-christi",
        BookletId.BEFORE_MASS to "before-mass",
        BookletId.THANKSGIVING to "thanksgiving",
    )
    private val eucharist = requireNotNull(Devotions.original("prayerbook.eucharist")).entries.associateBy { it.id }
    private fun cue(text: String) = Cue("editor", "Reading", text, Voice.LEAD)
    private fun BookletSection.texts() = pages.single().map { it.text }

    @Test fun bothLanguagesUseTheSameOrderedSectionsAndCueIdentities() {
        val ids = prayers.keys + setOf(way.id, hour.id, visit.id)
        assertEquals(ids, BookletId.entries.filter { it.isCross }.toSet())
        for (id in ids) {
            val en = sections(BookletSpec(id), Language.EN)
            val fil = sections(BookletSpec(id), Language.FIL)
            assertEquals(en.size, en.distinctBy { it.id }.size)
            assertEquals(en.map { it.id }, fil.map { it.id })
            for ((first, second) in en.zip(fil)) {
                assertEquals(first.kind, second.kind)
                assertEquals(first.station, second.station)
                assertEquals(first.art, second.art)
                assertEquals(first.minutes, second.minutes)
                assertEquals(first.pages.single().map { it.id to it.voice }, second.pages.single().map { it.id to it.voice })
                assertTrue(first.title.isNotBlank() && second.title.isNotBlank())
                assertTrue((first.texts() + second.texts()).all { it.isNotBlank() })
            }
        }
    }

    @Test fun allFourteenStationsKeepTheExchangeAndTheOriginalMeditationsAndPrayers() {
        val originals = requireNotNull(Devotions.original("prayerbook.stations")).entries
        for (language in Language.entries) {
            val order = sections(way, language)
            assertEquals(listOf("opening") + originals.map { it.id } + "closing", order.map { it.id })
            assertEquals(BookletArt.WAY, order.first().art)
            assertEquals(BookletArt.DOVE, order.last().art)
            assertEquals(Words("Opening prayer", "Panimulang panalangin")[language], order.first().outlineTitle(language))
            assertEquals(Words("Closing prayer", "Pangwakas na panalangin")[language], order.last().outlineTitle(language))
            assertEquals(listOf(0) + (1..14).toList() + 0, order.map { it.station })
            val exchange = order[1].texts().take(2)
            for ((i, original) in originals.withIndex()) {
                val station = order[i + 1]
                assertEquals(BookletKind.STATION, station.kind)
                assertEquals(Words(original.titleEn, original.titleFil)[language].substringAfter(". "), station.title)
                assertEquals(exchange, station.texts().take(2))
                assertEquals(guideParagraphs(Words(original.textEn, original.textFil)[language]), station.texts().drop(2))
                assertEquals(listOf(Voice.LEAD, Voice.RESPONSE, Voice.LEAD, Voice.RESPONSE),
                    station.pages.single().map { it.voice })
            }
        }
    }

    @Test fun stationEditsKeepEveryParagraphAndCannotBeMixedWithBundledText() {
        val readings = (1..14).map { n ->
            StationReading("$n. At $n", listOf(cue("Reflection $n"), cue("Prayer $n\n\nAmen.")))
        }
        val order = sections(way, Language.EN, stations = readings)
        for (n in 1..14) {
            assertEquals("At $n", order[n].title)
            assertEquals(listOf("Reflection $n", "Prayer $n", "Amen."), order[n].texts().drop(2))
        }
        assertFailsWith<IllegalArgumentException> { sections(way, Language.EN, stations = readings.dropLast(1)) }
        val empty = readings.last().copy(cues = emptyList())
        assertFailsWith<IllegalArgumentException> { sections(way, Language.EN, stations = readings.dropLast(1) + empty) }
    }

    @Test fun theHourAlternatesEachMeditationAndItsOwnSilentPauseBeforeTheClosingPrayer() {
        for (language in Language.entries) {
            val parts = eucharist.getValue("adoration").bookletParts(language)
            val short = sections(visit, language)
            assertEquals(parts, short.map { it.texts().single() })
            assertTrue(short.all { it.minutes == 0 && it.art == BookletArt.HOST })
            val order = sections(hour, language)
            assertEquals(9, order.size)
            assertEquals(60, order.sumOf { it.minutes })
            assertEquals(parts.drop(1), order.filter { it.kind == BookletKind.PRAYER }.map { it.texts().single() })
            val titles = if (language == Language.EN) listOf("Adoration", "Thanksgiving", "Listening", "Intercession")
                else listOf("Pagsamba", "Pasasalamat", "Pakikinig", "Pagsamo")
            for ((i, title) in titles.withIndex()) {
                assertEquals(title, order[2 * i].title)
                val pause = order[2 * i + 1]
                assertEquals(BookletKind.PAUSE, pause.kind)
                assertEquals(BookletArt.HOST, pause.art)
                assertEquals(15, pause.minutes)
                assertEquals(title, pause.texts().single())
            }
            assertEquals("closing", order.last().id)
            assertEquals(Words("Closing prayer", "Pangwakas na panalangin")[language], order.last().outlineTitle(language))
            assertEquals(BookletArt.LILY, order.last().art)
            assertEquals(order.filter { it.minutes == 0 }.map { it.title }, short.drop(1).map { it.title })
            assertEquals((1..6).map { "visit-$it" }, short.map { it.id })
        }
    }

    @Test fun onlyASixPartVisitCanSupplyTheHour() {
        val source = (1..6).map { cue("Part $it") }
        val order = sections(hour, Language.EN, source)
        assertEquals(source.drop(1).map { it.text }, order.filter { it.minutes == 0 }.map { it.texts().single() })
        val revised = listOf(cue("Welcome\n\nReflect\n\nGoodbye"))
        val short = sections(visit, Language.EN, revised, "My visit")
        assertEquals("My visit", short.first().title)
        assertEquals(listOf("Part 2", "Part 3"), short.drop(1).map { it.title })
        assertEquals(listOf("Welcome", "Reflect", "Goodbye"), short.map { it.texts().single() })
        assertFailsWith<IllegalArgumentException> { sections(hour, Language.EN, revised) }
        assertFailsWith<IllegalArgumentException> { sections(hour, Language.EN, source + cue("Extra")) }
    }

    @Test fun individualEucharisticPrayersKeepTheirParagraphsAndEditedTitles() {
        for ((id, slug) in prayers) for (language in Language.entries) {
            val original = eucharist.getValue(slug)
            val prayer = sections(BookletSpec(id), language).single()
            assertEquals(Words(original.titleEn, original.titleFil)[language], prayer.title)
            assertEquals(guideParagraphs(Words(original.textEn, original.textFil)[language]), prayer.texts())
            assertEquals(if (id == BookletId.SPIRITUAL_COMMUNION) BookletArt.HOST else BookletArt.CROSS, prayer.art)
            val edited = sections(BookletSpec(id), language, listOf(cue("New\n\nWords")), "Edition").single()
            assertEquals("Edition", edited.title)
            assertEquals(listOf("New", "Words"), edited.texts())
        }
    }
}
