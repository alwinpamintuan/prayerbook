package app.prayerbook.ui

import app.prayerbook.model.*
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Prayers
import prayerbook.core.Voice
import prayerbook.devotions.Devotions
import prayerbook.pack.Album
import prayerbook.pack.Entry
import prayerbook.pack.Guide
import prayerbook.pack.Presentation
import prayerbook.pack.ReadingLayout

class BookLayoutTest {
    private fun catalog(language: Language) = Devotions.albums.flatMap { it.items(language) }
    private fun String.normalize() = trim().replace(Regex("\\s+"), " ")

    @Test fun previewEndsAtAClauseOrWholeWordInBothLanguages() {
        val text = "Our Father, who art in heaven, hallowed be thy name. Thy kingdom come."
        assertEquals("Our Father, who art in heaven,", text.readingSample())
        assertEquals("Ipanalangin mo kami.", "Ipanalangin mo kami.".readingSample())
        val long = "Mahabang talata na may mga salita at walang tuldok sa unang linya"
        val sample = long.readingSample()
        assertTrue(long.startsWith(sample.removeSuffix("…") + " "))
    }

    @Test fun familiarPagesKeepAllOriginalCuesForListeningAndSharedReading() {
        for (language in Language.entries) for (prayer in Prayers.familiar(language)) {
            val item = Item(prayer.id, prayer.title, language, "", 0, prayer.cues)
            val book = requireNotNull(item.bookLayout())
            assertEquals(BookStyle.FAMILIAR, book.style)
            assertEquals(prayer.cues, book.pages.single())
        }
    }

    @Test fun bothEditionsPreserveEveryWordIncludingTheAngelusClosingInvitation() {
        for (language in Language.entries) {
            val items = catalog(language)
            val layouts = items.mapNotNull { item -> item.bookLayout()?.also { layout ->
                val rendered = layout.pages.flatMapIndexed { index, cues ->
                    val invitation = if (layout.style == BookStyle.ANGELUS && index == layout.pages.lastIndex)
                        listOf(cues.first().title) else emptyList()
                    invitation + cues.map { it.text }
                }
                assertEquals(item.id, item.cues.single().text.normalize(), rendered.joinToString(" ").normalize())
            } }
            val angelus = layouts.single { it.style == BookStyle.ANGELUS }
            assertEquals(listOf(0, 0, 1, 1, 2, 2, 3, 3), angelus.pages.indices.map(angelus::chapter))
            val labels = angelus.contents(language).map { it.first().text }
            assertEquals(labels.size, labels.distinct().size)
            for (index in 0..6) {
                assertEquals("Page $index ($language)", listOf(Voice.LEAD, Voice.RESPONSE),
                    angelus.pages[index].map { it.voice }.distinct())
            }
            val litanies = layouts.filter { it.style == BookStyle.LITANY }
            assertEquals(3, litanies.size)
            assertEquals(208, litanies.sumOf { it.pages.size })
            assertTrue(litanies.flatMap { it.pages }.all { it.size == 2 && it.last().voice == Voice.RESPONSE })
            assertEquals(14, layouts.count { it.style == BookStyle.STATION })
            assertEquals(5, layouts.single { it.style == BookStyle.EXAMINATION }.pages.size)
            assertTrue(items.single { it.id.endsWith("/examination-of-conscience") }.guide!!.privateReading)
        }
    }

    @Test fun aStationChangesContentWithoutChangingItsReaderOrSharingAnotherEdition() {
        for (language in Language.entries) {
            val items = catalog(language)
            val stations = items.filter { it.part?.series == Series.STATIONS }
            val key = stations.first().readerKey()
            assertTrue(stations.all { it.readerKey() == key })
            assertNotEquals(key, stations.first().copy(revision = 2).readerKey())
            assertNotEquals(key, stations.first().copy(language = Language.entries.first { it != language }).readerKey())
            val days = items.filter { it.id.contains("/santo-nino-") }
            assertEquals(9, days.size)
            assertTrue(days.all { it.bookLayout()?.style == BookStyle.NOVENA })
            assertEquals(1, days.map { it.readerKey() }.distinct().size)
            assertNotEquals(key, days.first().readerKey())
            assertTrue(items.filter { it.part?.series == Series.MERCY }.all { it.bookLayout() == null })
        }
    }

    @Test fun onlyTheLastMissingDayCanOfferNovenaCompletion() {
        val items = catalog(Language.EN)
        val day = items.single { it.id.endsWith("/santo-nino-9") }
        val layout = requireNotNull(day.bookLayout())
        val prior = (1..8).map { day.part!!.series.part(it).key }.toSet()
        assertEquals("Finish day 9", layout.nextTitle(day, 0, prior.drop(1).toSet()))
        assertEquals("Finish novena", layout.nextTitle(day, 0, prior))
        assertEquals("Finish", layout.nextTitle(day, 0, prior + day.part!!.key))
        val joseph = items.single { it.id.endsWith("/joseph-1") }
        assertEquals("For a listening heart", joseph.intentionTitle())
        assertEquals("Mary’s heart", items.single { it.id.endsWith("/santo-nino-3") }.intentionTitle())
    }

    @Test fun contentsPairRepeatedInvocationsWithTheirResponsesAndUseRealDayNumbers() {
        for (language in Language.entries) {
            val items = catalog(language)
            val litany = items.first { it.id.startsWith("pack/prayerbook.litanies/") && it.bookLayout()?.pages?.size == 67 }
            val book = requireNotNull(litany.bookLayout())
            val rows = book.indexRows(litany, emptyList(), emptySet())
            assertEquals(1, rows.slice(62..64).map { it.title }.distinct().size)
            assertEquals(3, rows.slice(62..64).map { it.detail }.distinct().size)
            assertEquals(7, rows.count { it.section != null })
            val stations = items.filter { it.part?.series == Series.STATIONS }
            val station = stations.first()
            val index = station.bookLayout()!!.indexRows(station, stations, emptySet())
            assertEquals((1..14).toList(), index.map { it.number })
            assertTrue(index.none { it.title.startsWith("${it.number}. ") })
            val days = items.filter { it.part?.series?.isSantoNino == true }.take(3).drop(1)
            val third = days.last()
            val contents = third.bookLayout()!!.indexRows(third, days, setOf(third.part!!.key))
            assertEquals(2, contents.size)
            assertEquals(language.pick("Day 3 · Prayed", "Araw 3 · Naidasal"), contents.last().detail)
            assertEquals(third.intentionTitle(), contents.last().title)
        }
    }

    @Test fun studioPresentationsUseTheirOwnBilingualContentWithoutImplyingPrivacy() {
        val album = Album("studio.test", 1, "Prayers", "Mga Dasal", entries = listOf(
            Entry("one", "Litany", "Litanya", textEn = "One\nUs\n\nTwo\nAll", textFil = "Isa\nKami\n\nDalawa\nLahat",
                guide = Guide(layout = ReadingLayout.RESPONSES, presentation = Presentation.LITANY)),
            Entry("two", "Reflection", "Pagninilay", textEn = "Pray\n\nPause", textFil = "Dasal\n\nSandali",
                guide = Guide(layout = ReadingLayout.STEPS, presentation = Presentation.REFLECTION)),
        ))
        for (language in Language.entries) {
            val (litany, reflection) = album.items(language)
            assertEquals(BookStyle.LITANY, litany.bookLayout()?.style)
            assertEquals(BookStyle.EXAMINATION, reflection.bookLayout()?.style)
            assertTrue(reflection.canShowOnToday)
            for (item in listOf(litany, reflection)) {
                val pages = requireNotNull(item.bookLayout()).pages
                assertEquals(2, pages.size)
                assertEquals(item.cues.map { it.text }, pages.flatten().map { it.text })
            }
        }
    }

    @Test fun unexpectedStudioEditsAndMediaKeepTheirOwnReaders() {
        val item = catalog(Language.EN).single { it.id.endsWith("/angelus") }
        val cue = item.cues.single()
        assertNull(item.copy(cues = listOf(cue.copy(text = "A new prayer"))).bookLayout())
        assertNull(item.copy(media = "file:///audio.m4a").bookLayout())
        assertNull(item.copy(youtube = "https://youtu.be/example").bookLayout())
        val edited = item.copy(cues = listOf(cue.copy(text = cue.text.replaceFirst("Hail Mary", "Edited greeting"))))
        assertTrue(edited.bookLayout()!!.pages[1].first().text.startsWith("Edited greeting"))
    }
}
