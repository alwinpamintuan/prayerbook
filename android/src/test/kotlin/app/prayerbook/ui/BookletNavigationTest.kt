package app.prayerbook.ui

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.*

class BookletNavigationTest {
    @Test fun theWayNumbersOnlyTheFourteenStations() {
        for (lang in Language.entries) {
            val id = BookletId.WAY
            val way = CrossBooklets.sections(BookletSpec(id), lang)
            val positions = way.mapIndexed { n, section -> section.position(id, 0, n, way.size, lang) }
            assertEquals(BookletPosition(way.first().outlineTitle(lang)), positions.first())
            assertEquals(BookletPosition(way.last().outlineTitle(lang)), positions.last())
            assertEquals((1..14).toList(), positions.filter { it.count == 14 }.map { it.current })
            assertEquals(positions.last().caption, way.last().destination(id, lang))
        }
    }

    @Test fun reflectionAndSilenceShareOneMovementAndClosingIsSeparate() {
        for (lang in Language.entries) {
            val id = BookletId.HOLY_HOUR
            val hour = CrossBooklets.sections(BookletSpec(id), lang)
            val positions = hour.mapIndexed { n, section -> section.position(id, 0, n, hour.size, lang) }
            assertEquals(listOf(1, 1, 2, 2, 3, 3, 4, 4), positions.filter { it.count == 4 }.map { it.current })
            assertEquals(9, positions.map { it.caption }.distinct().size)
            assertEquals(BookletPosition(hour.last().outlineTitle(lang)), positions.last())
            for (next in listOf(2, 4, 6)) {
                assertTrue(hour[next].destination(id, lang).endsWith(hour[next].title))
            }
        }
    }

    @Test fun nestedPrayersUseTheProgressOfTheirOwnResponseOrDecade() {
        val id = BookletId.UNDAS
        val undas = DepartedBooklets.sections(BookletSpec(id), Language.FIL)
        val psalm = undas.first { it.id == "psalm" }
        assertEquals(BookletPosition("Tugon 3 sa 4", 3, 4), psalm.position(id, 2, undas.indexOf(psalm), undas.size, Language.FIL))
        val rosary = undas.first { it.kind == BookletKind.ROSARY }
        fun at(page: Int) = rosary.position(id, page, undas.indexOf(rosary), undas.size, Language.FIL)
        assertEquals("Panimulang dasal", at(0).caption)
        val third = rosary.pages.indexOfFirst { it.first().decade == 3 }
        assertEquals(BookletPosition("Dekada 3 sa 5", 3, 5), at(third))
        assertEquals("Pangwakas na dasal", at(rosary.pages.lastIndex).caption)
    }

    @Test fun onlyLitaniesWithAnActualClosingPrayerAnnounceOne() {
        for (lang in Language.entries) {
            val friday = ShrineBooklets.sections(BookletSpec(BookletId.FIRST_FRIDAY), lang)
            val heart = friday.first { it.kind == BookletKind.LITANY }.pages
            val departed = DepartedBooklets.sections(BookletSpec(BookletId.LITANY), lang).first().pages
            val next = if (lang == Language.EN) "Next invocation" else "Susunod na pagsamo"
            val closing = if (lang == Language.EN) "Closing prayer" else "Pangwakas na dasal"
            assertEquals(next, departed.nextInvocation(departed.lastIndex - 1, lang))
            assertEquals(next, heart.nextInvocation(heart.lastIndex - 2, lang))
            assertEquals(closing, heart.nextInvocation(heart.lastIndex - 1, lang))
        }
    }
}
