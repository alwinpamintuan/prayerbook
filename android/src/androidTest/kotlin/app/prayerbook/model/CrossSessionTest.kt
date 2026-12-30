package app.prayerbook.model

import androidx.test.platform.app.InstrumentationRegistry
import app.prayerbook.data.BookletStore
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.*
import prayerbook.devotions.Devotions
import java.util.UUID

class CrossSessionTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "cross-" + UUID.randomUUID()
    private val booklets get() = BookletStore(context.getSharedPreferences(name, 0))
    private val manual = context.getSharedPreferences("$name-reading", 0)
    private val reading = ReadingProgress(manual)
    private fun library(language: Language) = CrossLibrary(listOf(STATIONS, EUCHARIST).map {
        Shelf(it, it, 0, requireNotNull(Devotions.original(it)).items(language))
    })

    @After fun clean() {
        context.deleteSharedPreferences(name)
        context.deleteSharedPreferences("$name-reading")
    }

    @Test fun oldStationsMigrateByEditionAndFinishWithoutCheckingOffADay() {
        val en = requireNotNull(library(Language.EN).way)
        val fil = requireNotNull(library(Language.FIL).way)
        // Simulate a 0.9.3 station mark whose only revision is in the latest checkpoint.
        val earlier = en.items[1]
        manual.edit().putInt("station", 2).putString("latest", earlier.id + "|EN|1").apply()
        val legacy = ReadingProgress(manual)
        val mark = requireNotNull(fil.legacy(legacy))
        assertEquals(fil.mark(2), mark)
        val replacement = fil.items.map { it.copy(revision = 2) }
        assertNull(requireNotNull(StationOrder.from(replacement)).legacy(legacy))
        assertEquals(0, legacy.stationIn(replacement.take(3)))
        assertFalse(legacy.canResume(replacement[1]))
        val way = BookletSession(mark.spec, booklets, fil.source, mark, way = fil, reading = legacy)
        val sections = mark.spec.sections(Language.FIL, fil.source, way = fil)
        assertEquals(mark.place, way.place)
        assertTrue(legacy.canResume(earlier))
        way.go(sections[14])
        assertEquals(14, legacy.stationIn(en.items))
        assertEquals(en.mark(14), booklets.previous(mark.spec))
        way.go(sections.last())
        assertEquals(0, legacy.station)
        assertEquals("closing", booklets.previous(mark.spec)?.place?.section)
        way.finish()
        assertNull(booklets.previous(mark.spec))
        assertTrue(legacy.prayed.isEmpty())
        assertNull(legacy.checkpoint())
    }

    @Test fun aDirectStationRequestDoesNotOverwriteAnotherPlaceUntilTheReaderChooses() {
        val way = requireNotNull(library(Language.EN).way)
        val spec = BookletSpec(BookletId.WAY)
        val sections = spec.sections(Language.EN, way.source, way = way)
        val first = BookletSession(spec, booklets, way.source, way = way, reading = reading)
        assertEquals(BookletPhase.CHOOSE, first.phase)
        assertNull(reading.latest)
        first.go(sections[8])
        val request = BookletSession(spec, booklets, way.source, way = way, requestedStation = 4, reading = reading)
        assertEquals(way.mark(8), request.previous)
        assertEquals(8, reading.station)
        request.resolvePrevious(true)
        assertEquals(first.place, request.place)
        assertEquals(8, reading.station)
        request.go(sections[4])
        assertEquals(4, ReadingProgress(manual).station)
        assertEquals(way.mark(4), booklets.previous(spec))
    }

    @Test fun holyHourAndShortVisitKeepIndependentPositionsAcrossLanguageChanges() {
        val en = library(Language.EN)
        val fil = library(Language.FIL)
        val source = en.rows.getValue(BookletId.VISIT)
        val translated = fil.rows.getValue(BookletId.VISIT)
        val short = BookletSpec(BookletId.VISIT)
        val hour = BookletSpec(BookletId.HOLY_HOUR)
        val visit = BookletSession(short, booklets, source, reading = reading)
        visit.go(short.sections(Language.EN, source)[2])
        assertEquals(2, reading.index(translated))
        val ceremony = BookletSession(hour, booklets, source, reading = reading)
        assertEquals(BookletPhase.CHOOSE, ceremony.phase)
        assertNull(ceremony.previous)
        val parts = hour.sections(Language.EN, source)
        val pauses = parts.filter { it.minutes == 15 }
        assertEquals(4, pauses.size)
        for (pause in pauses) {
            ceremony.go(pause)
            val mark = requireNotNull(booklets.all().firstOrNull(fil::available))
            assertEquals(hour, mark.spec)
            assertEquals(pause.id, mark.place.section)
            val localized = hour.sections(Language.FIL, translated)
            assertTrue(mark.matches(localized, translated.revision))
            val title = localized.single { it.id == pause.id }.pages.first().first().text
            assertTrue(mark.label(Language.FIL, localized).contains(title))
            assertEquals(2, ReadingProgress(manual).index(translated))
        }
        ceremony.finish()
        assertEquals(short, booklets.all().firstOrNull(fil::available)?.spec)
        val reopened = BookletSession(short, booklets, translated, reading = reading)
        reopened.resolvePrevious(true)
        assertEquals(visit.place, reopened.place)
        reopened.finish()
        assertNull(reading.latest)
        assertNull(booklets.all().firstOrNull(fil::available))
    }
}
