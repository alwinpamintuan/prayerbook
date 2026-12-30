package prayerbook.devotions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Prayers
import prayerbook.pack.checkContent

class SeriesTest {
    @Test fun threeAlbumsPassPackChecksAndHaveBothLanguagesWithoutMedia() {
        val albums = listOf(stations(), novenas(), litanies())
        assertEquals(listOf("prayerbook.stations", "prayerbook.novenas", "prayerbook.litanies"), albums.map { it.id })
        for (album in albums) {
            album.checkContent()
            for (entry in album.entries) {
                assertTrue(entry.titleEn.isNotBlank() && entry.titleFil.isNotBlank())
                assertTrue(entry.textEn.isNotBlank() && entry.textFil.isNotBlank())
                assertNotEquals(entry.textEn, entry.textFil)
                assertTrue(entry.mediaEn == null && entry.mediaFil == null && entry.youtube == null)
                assertTrue(entry.cuesEn.isEmpty() && entry.cuesFil.isEmpty())
            }
        }
    }

    @Test fun fourteenStationsHaveAReflectionAndPrayerInSequence() {
        val entries = stations().entries
        assertEquals((1..14).map { "station-${it.toString().padStart(2, '0')}" }, entries.map { it.id })
        assertTrue(entries[2].titleEn.contains("first time"))
        assertTrue(entries[6].titleEn.contains("second time"))
        assertTrue(entries[8].titleEn.contains("third time"))
        assertTrue(entries[11].titleEn.contains("dies"))
        assertTrue(entries.last().titleEn.contains("tomb"))
        for (text in entries.flatMap { listOf(it.textEn, it.textFil) }) {
            assertEquals(2, text.split("\n\n").size)
            assertTrue(text.endsWith("Amen."))
        }
    }

    @Test fun threeNovenasHaveNineDistinctIntentionsEach() {
        val entries = novenas().entries
        val ids = listOf("mercy", "joseph", "jude").flatMap { slug -> (1..9).map { "$slug-$it" } }
        assertEquals(ids, entries.map { it.id })
        for (series in entries.chunked(9)) {
            assertEquals(9, series.distinctBy { it.textEn.substringBefore("\n") }.size)
            assertEquals(9, series.distinctBy { it.textFil.substringBefore("\n") }.size)
        }
        for (language in Language.entries) {
            val source = Prayers.mercy(language).drop(2).map { prayer ->
                prayer.cues.joinToString("\n\n") { it.text }
            }
            val selected = entries.take(9).map { if (language == Language.EN) it.textEn else it.textFil }
            assertEquals(source, selected)
        }
    }

    @Test fun expandedLitaniesKeepTheirIdsAndPresentBilingualCallAndResponseUnits() {
        val album = litanies()
        assertEquals(2, album.version)
        assertEquals(1, stations().version)
        assertEquals(1, novenas().version)
        assertEquals(listOf("loreto", "sacred-heart", "saints"), album.entries.map { it.id })
        for (entry in album.entries) {
            assertFalse("Short form" in entry.titleEn)
            assertFalse("Maikling anyo" in entry.titleFil)
            val en = entry.textEn.split("\n\n")
            val fil = entry.textFil.split("\n\n")
            assertEquals(en.size, fil.size)
            for (unit in en + fil) {
                assertEquals(unit, 2, unit.lines().size)
                assertTrue(unit.lines().all { it.isNotBlank() && it == it.trim() })
            }
            for (units in listOf(en, fil)) {
                assertEquals(units[0], units[2])
                assertNotEquals(units[0], units[1])
                assertTrue(units.last().endsWith("\nAmen."))
            }
        }
    }

    @Test fun loretoIncludesTheFiftyFourTitlesAndPlacesTheThreeNewTitlesInOrder() {
        val entry = litanies().entries.single { it.id == "loreto" }
        val en = entry.textEn.split("\n\n")
        val fil = entry.textFil.split("\n\n")
        val titles = en.drop(8).dropLast(5)
        val mgaTawag = fil.drop(8).dropLast(5)
        assertEquals(54, titles.size)
        assertEquals(54, titles.distinct().size)
        assertEquals(54, mgaTawag.distinct().size)
        assertTrue(titles.all { it.endsWith("\npray for us.") })
        assertTrue(mgaTawag.all { it.endsWith("\nipanalangin mo kami.") })
        assertTrue(titles[5].startsWith("Mother of mercy,"))
        assertTrue(titles[7].startsWith("Mother of hope,"))
        assertTrue(titles[38].startsWith("Comfort of migrants,"))
        assertTrue(mgaTawag[5].startsWith("Ina ng awa,"))
        assertTrue(mgaTawag[7].startsWith("Ina ng pag-asa,"))
        assertTrue(mgaTawag[38].startsWith("Aliw ng mga nandarayuhan,"))
        assertTrue(titles.last().startsWith("Queen of peace,"))
        assertTrue(en[en.lastIndex - 1].startsWith("Pray for us, holy Mother of God."))
    }

    @Test fun allThirtyThreeSacredHeartInvocationsAskJesusForMercy() {
        val entry = litanies().entries.single { it.id == "sacred-heart" }
        val en = entry.textEn.split("\n\n").drop(8).dropLast(5)
        val fil = entry.textFil.split("\n\n").drop(8).dropLast(5)
        assertEquals(33, en.size)
        assertEquals(33, en.distinct().size)
        assertEquals(33, fil.distinct().size)
        assertTrue(en.all { it.startsWith("Heart of Jesus,") && it.endsWith("\nhave mercy on us.") })
        assertTrue(fil.all { it.startsWith("Puso ni Hesus,") && it.endsWith("\nmaawa Ka sa amin.") })
        assertTrue(en.first().contains("Son of the everlasting Father"))
        assertTrue(en.last().contains("joy of all the saints"))
    }

    @Test fun bothTraditionalLitaniesIncludeThreeDistinctLambOfGodResponses() {
        for (entry in litanies().entries.filter { it.id != "saints" }) {
            for (text in listOf(entry.textEn, entry.textFil)) {
                val verses = text.split("\n\n").takeLast(5).take(3)
                val lamb = if (text == entry.textEn) "Lamb of God," else "Kordero ng Diyos"
                assertTrue(verses.all { it.startsWith(lamb) })
                assertEquals(3, verses.map { it.substringAfter('\n') }.distinct().size)
            }
        }
    }

    @Test fun saintsInvokePhilippineMartyrsBeforeTurningToChristForDeliveranceAndPetitions() {
        val entry = litanies().entries.single { it.id == "saints" }
        val en = entry.textEn.split("\n\n").drop(3).dropLast(2)
        val fil = entry.textFil.split("\n\n").drop(3).dropLast(2)
        val calls = en.takeWhile { it.endsWith("\npray for us.") }
        assertEquals(58, calls.size)
        assertEquals(58, calls.distinct().size)
        assertTrue(calls.first().startsWith("Holy Mary, Mother of God"))
        assertTrue(calls.last().startsWith("All holy men and women of God"))
        for (name in listOf("Lorenzo Ruiz", "Pedro Calungsod")) {
            val index = calls.indexOf("Saint $name,\npray for us.")
            assertTrue(index in 0 until calls.indexOf("All holy martyrs,\npray for us."))
            assertEquals("San $name,\nipanalangin mo kami.", fil[index])
        }
        assertTrue(fil.contains("San Pedro at San Pablo,\nipanalangin ninyo kami."))
        val deliverances = en.drop(calls.size).takeWhile { it.endsWith("\ndeliver us, O Lord.") }
        assertEquals(15, deliverances.size)
        assertTrue(fil.drop(calls.size).take(15).all { it.endsWith("\niligtas Mo kami, Panginoon.") })
        val petitions = en.drop(calls.size + deliverances.size)
        assertEquals(17, petitions.size)
        assertTrue(petitions.all { it.endsWith("\nwe ask You, hear our prayer.") })
        assertTrue(fil.takeLast(17).all { it.endsWith("\nisinasamo naming dinggin Mo kami.") })
    }
}
