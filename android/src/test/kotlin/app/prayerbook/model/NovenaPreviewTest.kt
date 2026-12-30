package app.prayerbook.model

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.BookletId
import prayerbook.core.Language
import prayerbook.devotions.Devotions
import prayerbook.pack.ReadingLayout

class NovenaPreviewTest {
    private fun shelf(id: String, language: Language = Language.EN) =
        Shelf(id, id, 0, requireNotNull(Devotions.original(id)).items(language))

    private fun Shelf.days(id: BookletId) =
        novenaDays(requireNotNull(items.first { it.bookletSpec()?.id == id }.part).series)

    private fun Item.mark(): BookletMark {
        val spec = requireNotNull(bookletSpec())
        val section = spec.sections(language, this).first { it.id == "day" || it.id.startsWith("pasiyam-") }
        return BookletMark(spec, BookletPlace(section.id), revision, section.pages.size)
    }

    @Test fun eachInstalledDayShowsItsOwnBilingualIntentionAndPrayer() {
        for (language in Language.entries) {
            val novenas = shelf(NOVENAS, language)
            val all = listOf(
                novenas.days(BookletId.JOSEPH), novenas.days(BookletId.JUDE),
                shelf(SHRINES, language).days(BookletId.SANTO_NINO),
                shelf(DEPARTED, language).days(BookletId.PASIYAM),
            )
            for (days in all) {
                assertEquals(9, days.size)
                assertEquals(9, days.map { it.dayPreview().intention }.distinct().size)
                days.forEach { day ->
                    val preview = day.dayPreview()
                    assertTrue(preview.meditation.isNotBlank())
                    assertTrue(day.cues.any { preview.meditation in it.text })
                }
            }
            val gift = all.last()[1].dayPreview()
            assertEquals(language.pick("A gift we received", "Isang kaloob sa amin"), gift.intention)
            assertTrue(gift.meditation.startsWith(language.pick("We remember", "Naaalala namin")))
        }
    }

    @Test fun interruptionPrecedesMissingDaysAndNeverCrossesSeriesOrEditions() {
        val album = shelf(NOVENAS)
        val days = album.days(BookletId.JOSEPH)
        val saved = days[3].mark()
        val newest = listOf(
            album.days(BookletId.JUDE)[1].mark(), days[2].mark().copy(revision = 99),
            days[5].mark().copy(count = 2), saved, days.first().mark(),
        )
        val other = shelf(NOVENAS, Language.FIL).days(BookletId.JOSEPH)
        val places = other.novenaPlaces(newest)
        assertEquals(listOf(4, 1), places.keys.toList())
        assertSame(other[3], other.suggestedDay(places, emptySet()))
        val first = requireNotNull(other.first().part).key
        assertSame(other[1], other.suggestedDay(emptyMap(), setOf(first)))
        assertSame(other.first(), other.suggestedDay(emptyMap(), other.map { requireNotNull(it.part).key }.toSet()))
    }

    @Test fun pasiyamUsesInstalledTextAndFallsBackToTheListForCustomDays() {
        val album = shelf(DEPARTED)
        val days = album.days(BookletId.PASIYAM)
        val day = days[1]
        val series = requireNotNull(day.part).series
        val edit = day.copy(title = "Remembering", cues = listOf(day.cues.single().copy(text = "From the family.")))
        val partial = album.copy(items = listOf(days[3], edit))
        assertEquals(listOf(edit, days[3]), partial.novenaDays(series))
        assertEquals(DayPreview("Remembering", "From the family."), edit.dayPreview())
        val fil = shelf(DEPARTED, Language.FIL).days(BookletId.PASIYAM)
        assertEquals(day.mark(), fil.novenaPlaces(listOf(day.mark()))[2])
        for (replacement in listOf(day.copy(media = "audio.mp3"), day.copy(youtube = "video"),
            day.copy(guide = requireNotNull(day.guide).copy(layout = ReadingLayout.STEPS)), day.copy(revision = 2))) {
            assertTrue(album.copy(items = listOf(days.first(), replacement)).novenaDays(series).isEmpty())
        }
    }
}
