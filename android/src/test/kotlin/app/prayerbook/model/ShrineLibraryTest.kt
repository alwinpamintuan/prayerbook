package app.prayerbook.model

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.*
import prayerbook.devotions.Devotions

class ShrineLibraryTest {
    private fun shelf(id: String, language: Language = Language.EN) =
        Shelf(id, id, 0, requireNotNull(Devotions.original(id)).items(language))

    @Test fun threeAlbumsProvideEightBookletsWithoutCopyingTheirDays() {
        Language.entries.forEach { language ->
            val shrines = shelf(SHRINES, language)
            val novenas = shelf(NOVENAS, language)
            val library = ShrineLibrary(shrines, listOf(shrines, novenas, shelf(LITANIES, language)))
            assertEquals(BookletId.entries.filter { it.isShrine }.toSet(), library.rows.keys)
            assertEquals(3, library.litanies.size)
            assertTrue(library.extras.isEmpty())
            assertNull(library.rows.getValue(BookletId.CEBU).part)
            for (id in listOf(BookletId.SANTO_NINO, BookletId.JOSEPH, BookletId.JUDE)) {
                val series = requireNotNull(library.rows.getValue(id).part).series
                val album = if (id == BookletId.SANTO_NINO) shrines else novenas
                val days = album.novenaDays(series)
                assertEquals((1..9).toList(), days.map { it.part?.number })
                for ((i, item) in days.withIndex()) {
                    val spec = BookletSpec(id, day = i + 1)
                    assertSame(item, library.source(spec))
                    assertEquals(album.id, item.albumId)
                    assertEquals(series.part(i + 1).key, item.part?.key)
                    assertEquals(4, spec.sections(language, item).size)
                }
            }
            assertTrue(novenas.novenaDays(Series.MERCY).isEmpty())
        }
    }

    @Test fun preserveStudioRecordingsAndUnrecognizedEntriesAndSupportPartialSeries() {
        val album = shelf(SHRINES)
        val weekly = album.items.first { it.id.endsWith("/quiapo") }
        val extra = weekly.copy(id = "pack/$SHRINES/extra")
        val recording = weekly.copy(media = "own.mp3")
        val link = weekly.copy(youtube = "video")
        assertNull(link.bookletSpec())
        assertNull(weekly.copy(id = "pack/another.shelf/quiapo").bookletSpec())
        assertNull(weekly.copy(cues = emptyList()).bookletSpec())
        val days = album.items.filter { it.part != null }.take(3)
        val series = requireNotNull(days.first().part).series
        val partial = album.copy(items = days.reversed() + extra + recording)
        assertEquals(days, partial.novenaDays(series))
        val library = ShrineLibrary(partial, emptyList())
        assertEquals(setOf(BookletId.SANTO_NINO), library.rows.keys)
        assertEquals(listOf(extra, recording), library.extras)
        val mixed = partial.copy(items = days.drop(1) + days.first().copy(media = "day1.mp3"))
        assertTrue(mixed.novenaDays(series).isEmpty())
    }

    @Test fun weeklyProgressUsesTheSameResponseInBothLanguagesAndKeepsOldUndasMarks() {
        val spec = BookletSpec(BookletId.QUIAPO)
        val source = requireNotNull(shelf(SHRINES).sourceFor(spec))
        val mark = requireNotNull(source.legacyBookletMark(spec, 1, null))
        assertEquals(BookletPlace("devotion", 1), mark.place)
        val fil = shelf(SHRINES, Language.FIL).sourceFor(spec)
        val sections = spec.sections(Language.FIL, fil)
        assertTrue(mark.matches(sections, source.revision))
        assertFalse(mark.matches(sections, source.revision + 1))
        assertTrue(mark.label(Language.FIL, sections).endsWith("2\u00A0sa\u00A07"))
        assertNull(source.legacyBookletMark(spec, 7, null))
        val old = requireNotNull(BookletMark.decode("UNDAS|FULL|GLORIOUS|true|1|psalm|1|1|4"))
        assertEquals(0, old.litanyRevision)
        assertEquals(old, BookletMark.decode(old.encode()))
    }

    @Test fun replacingTheLitanyInvalidatesFirstFridayOnly() {
        val shrines = shelf(SHRINES)
        val original = shelf(LITANIES)
        val library = ShrineLibrary(shrines, listOf(original))
        val friday = BookletSpec(BookletId.FIRST_FRIDAY)
        val linked = requireNotNull(library.linked(friday))
        val source = requireNotNull(library.source(friday))
        val mark = requireNotNull(source.legacyBookletMark(friday, 0, linked))
        assertTrue(library.available(mark))
        assertEquals(mark, BookletMark.decode(mark.encode()))
        val revised = original.copy(items = listOf(linked.copy(revision = linked.revision + 1)))
        assertFalse(ShrineLibrary(shrines, listOf(revised)).available(mark))
        assertFalse(ShrineLibrary(shrines, emptyList()).available(mark))
        assertNull(library.linked(BookletSpec(BookletId.FIRST_SATURDAY)))
    }
}
