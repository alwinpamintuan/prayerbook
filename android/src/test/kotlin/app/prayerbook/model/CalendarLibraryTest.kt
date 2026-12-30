package app.prayerbook.model

import app.prayerbook.data.Preferences
import app.prayerbook.ui.calendarPrayers
import app.prayerbook.ui.coverAction
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.*
import prayerbook.pack.Guide
import java.time.LocalDate

class CalendarLibraryTest {
    private val pedro = LocalDate.of(2026, 10, 21)
    private val lorenzo = LocalDate.of(2026, 9, 28)

    private fun library(lang: Language): List<Shelf> {
        val rosaries = Mystery.entries.map {
            val p = Prayers.rosary(it, lang)
            Item(p.id, p.title, lang, Collection.ROSARY.title(lang), 0, p.cues)
        }
        return projectShelves(lang, mapOf(Collection.ROSARY to rosaries), emptyList())
    }

    @Test fun coversNameTheirActualDestinationEvenWhenThePrayerIsUnavailable() {
        val souls = PhilippineCalendar.day(LocalDate.of(2026, 11, 2))
        val feast = PhilippineCalendar.day(pedro)
        for (language in Language.entries) {
            val prefs = Preferences(language = language)
            val shelves = library(language)
            assertEquals(language.pick("Read about San Pedro", "Kilalanin si San Pedro"),
                feast.coverAction(prefs, shelves))
            assertTrue(souls.coverAction(prefs, shelves).contains("Undas"))
            assertTrue(souls.coverAction(prefs, emptyList()).contains(SeasonalFocus.DEPARTED.title(language)))
            val ordinary = PhilippineCalendar.day(pedro.plusDays(1))
            assertEquals(language.pick("Pray the Rosary", "Magrosaryo"), ordinary.coverAction(prefs, shelves))
        }
    }

    @Test fun feastOffersAnActualInvocationInBothEditions() {
        val english = library(Language.EN).calendarItem(CalendarText.SAINTS)!!
        val filipino = library(Language.FIL).calendarItem(CalendarText.SAINTS)!!
        for ((date, name) in listOf(pedro to "Pedro Calungsod", lorenzo to "Lorenzo Ruiz")) {
            val position = requireNotNull(english.saintIndex(date))
            assertEquals(position, filipino.saintIndex(date))
            assertNotNull(matchingBookmark(english, filipino, position, null))
            assertTrue(english.saintInvocation(date)!!.first.contains(name))
            assertTrue(filipino.saintInvocation(date)!!.second.contains("ipanalangin", true))
        }
        assertNull(english.saintInvocation(pedro.plusDays(1)))
        val missing = english.copy(cues = english.cues.map { it.copy(text = it.text.replace("Pedro Calungsod", "Paul")) })
        assertNull(missing.saintInvocation(pedro))
    }

    @Test fun wednesdayIncludesSelectedRosaryShrineAndDatedIntention() {
        for (language in Language.entries) {
            val shelves = library(language)
            val rows = calendarPrayers(pedro, shelves, Preferences(language = language)) { fail("Preview on render") }
            assertEquals(shelves.calendarItem(CalendarText.SAINTS)!!.title, rows.first().title)
            assertEquals(Prayers.rosary(Mystery.GLORIOUS, language).title, rows[1].title)
            assertTrue(rows.any { "Baclaran" in it.detail })
            assertTrue(rows.any { it.title.endsWith("3") && it.detail == language.pick(
                "Suggested · For those living with illness", "Mungkahi · Para sa mga may karamdaman") })
            assertEquals(rows.size, rows.distinctBy { it.title }.size)
        }
    }

    @Test fun honorSundayPreferenceAndCurrentSimbangGabiDay() {
        val shelves = library(Language.EN)
        val advent = PhilippineCalendar.day(LocalDate.of(2026, 12, 6))
        assertEquals("rosary-joyful", shelves.eventPrayer(advent, true)?.id)
        assertEquals("rosary-glorious", shelves.eventPrayer(advent, false)?.id)
        for (n in 1..9) {
            val day = PhilippineCalendar.day(LocalDate.of(2026, 12, 15 + n))
            val item = requireNotNull(shelves.eventPrayer(day, true, Observance.SIMBANG_GABI))
            assertEquals(Series.SIMBANG.part(n), item.part)
            assertTrue(shelves.isCalendarNovena(item))
        }
    }

    @Test fun importedOrPrivateContentCannotImpersonateTheSaintsLitany() {
        val litany = library(Language.EN).calendarItem(CalendarText.SAINTS)!!
        val alternatives = listOf(
            litany.copy(id = "pack/family/saints"),
            litany.copy(guide = Guide(privateReading = true)),
            litany.copy(youtube = "https://example.org"),
            litany.copy(media = "test.mp3"),
        )
        val edited = listOf(Shelf(LITANIES, "Litany", 0, alternatives))
        assertNull(edited.calendarItem(CalendarText.SAINTS))
        assertTrue(alternatives.all { it.saintInvocation(pedro) == null })
    }
}
