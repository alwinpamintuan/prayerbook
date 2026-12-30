package app.prayerbook.model

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.*
import prayerbook.devotions.Devotions
import prayerbook.pack.ReadingLayout

class CrossLibraryTest {
    private fun shelf(id: String, language: Language = Language.EN) =
        Shelf(id, id, 0, requireNotNull(Devotions.original(id)).items(language))

    @Test fun twoAlbumsServeSevenBookletsAndBothSearchLanguages() {
        for (language in Language.entries) {
            val way = shelf(STATIONS, language)
            val eucharist = shelf(EUCHARIST, language)
            val library = CrossLibrary(listOf(way, eucharist))
            assertEquals(BookletId.entries.filter { it.isCross }.toSet(), library.rows.keys)
            assertTrue(library.extras.isEmpty())
            val visit = library.rows.getValue(BookletId.VISIT)
            assertSame(visit, library.rows[BookletId.HOLY_HOUR])
            assertSame(visit, library.findHour("holy hour"))
            assertSame(visit, library.findHour(" BANAL NA ORAS "))
            assertNull(library.findHour("  "))
            assertNull(library.findHour("Stations"))
            val sections = library.rows.mapValues { (book, source) ->
                BookletSpec(book).sections(language, source, way = library.way)
            }
            assertEquals(16, sections.getValue(BookletId.WAY).size)
            assertEquals(9, sections.getValue(BookletId.HOLY_HOUR).size)
            assertEquals(6, sections.getValue(BookletId.VISIT).size)
            for (entry in eucharist.items) {
                val spec = requireNotNull(entry.bookletSpec())
                assertSame(entry, library.rows[spec.id])
                assertSame(entry, eucharist.sourceFor(spec))
            }
        }
    }

    @Test fun stationOrderRequiresOneCompleteEditionAndReordersByStableId() {
        val entries = shelf(STATIONS).items
        val first = entries.first()
        val sorted = requireNotNull(StationOrder.from(entries.reversed()))
        assertEquals(entries, sorted.items)
        assertEquals(BookletPlace("station-02"), sorted.mark(2).place)
        val rest = entries.drop(1)
        assertNull(StationOrder.from(rest))
        assertNull(StationOrder.from(rest + rest.first()))
        for (replacement in listOf(
            first.copy(revision = 991), first.copy(language = Language.FIL),
            first.copy(guide = shelf(EUCHARIST).items.last().guide),
            first.copy(media = "test.mp3"), first.copy(youtube = "test"), first.copy(cues = emptyList()),
            first.copy(title = "1. "), first.copy(cues = listOf(first.cues.first().copy(text = "One paragraph."))),
        )) assertNull(StationOrder.from(rest + replacement))
        val extra = first.copy(id = "pack/$STATIONS/extra")
        assertEquals(entries, StationOrder.from(entries + extra)?.items)
    }

    @Test fun studioAdditionsAndRecordingsAreReachableAndAnEditedVisitCanStandAlone() {
        val album = shelf(EUCHARIST)
        val visit = album.items.single { it.id.endsWith("/adoration") }
        val partial = visit.copy(cues = visit.cues.dropLast(1))
        val more = listOf(visit.copy(id = "pack/$EUCHARIST/extra"), visit.copy(media = "local.m4a"),
            visit.copy(youtube = "video"), visit.copy(cues = emptyList()), visit.copy(guide = null))
        val library = CrossLibrary(listOf(album.copy(items = listOf(partial) + more)))
        assertSame(partial, library.rows[BookletId.VISIT])
        assertEquals(more, library.extras)
        assertNull(library.findHour("Holy Hour"))
        assertEquals(setOf(BookletId.VISIT), library.rows.keys)
        assertNull(visit.copy(id = "pack/another/adoration").bookletSpec())
        val other = album.items.first()
        assertNull(other.copy(guide = requireNotNull(visit.guide).copy(layout = ReadingLayout.STEPS)).bookletSpec())
    }

    @Test fun visitStepTwoMigratesAcrossLanguagesButNeverBecomesAnHourBookmark() {
        val en = CrossLibrary(listOf(shelf(EUCHARIST)))
        val item = en.rows.getValue(BookletId.VISIT)
        val visit = requireNotNull(item.bookletSpec())
        val mark = requireNotNull(item.legacyBookletMark(visit, 1, null))
        assertEquals(BookletPlace("visit-2"), mark.place)
        assertNull(item.legacyBookletMark(visit, 6, null))
        assertNull(item.legacyBookletMark(BookletSpec(BookletId.HOLY_HOUR), 1, null))
        val fil = CrossLibrary(listOf(shelf(EUCHARIST, Language.FIL)))
        val translated = fil.rows.getValue(visit.id)
        assertTrue(fil.available(mark))
        val sections = visit.sections(Language.FIL, translated)
        assertTrue(mark.matches(sections, translated.revision))
        assertTrue(mark.label(Language.FIL, sections).endsWith("2\u00A0sa\u00A06"))
        val update = shelf(EUCHARIST).copy(items = listOf(item.copy(revision = item.revision + 1)))
        assertFalse(CrossLibrary(listOf(update)).available(mark))
    }
}
