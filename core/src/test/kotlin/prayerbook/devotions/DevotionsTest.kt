package prayerbook.devotions

import java.io.ByteArrayOutputStream
import org.junit.Assert.*
import org.junit.Test
import prayerbook.pack.Packs
import prayerbook.pack.creditKeys

class DevotionsTest {
    @Test fun allStarterDocumentsRoundTripWithCreditsAndStableIds() {
        val albums = Devotions.albums
        assertEquals(14, albums.size)
        assertEquals(125, albums.sumOf { it.entries.size })
        assertEquals(albums.size, albums.map { it.id }.distinct().size)
        for (album in albums) {
            assertEquals(if (album.id == "prayerbook.litanies") 2 else 1, album.version)
            assertEquals(album.creditKeys(), album.credits.keys)
            assertTrue(album.credits.values.all { it.source.isNotBlank() && it.usage == "family" })
            val bytes = ByteArrayOutputStream().apply { Packs.write(album, emptyMap(), this) }.toByteArray()
            assertEquals(album, Packs.inspect(bytes.inputStream()))
        }
    }

    @Test fun intentionsAndSeasonsHaveParallelCompletePrayers() {
        val albums = listOf(healing(), family(), seasons())
        assertEquals(listOf(4, 4, 8), albums.map { it.entries.size })
        for (entry in albums.flatMap { it.entries }) {
            assertTrue(entry.titleEn.isNotBlank() && entry.titleFil.isNotBlank())
            assertNotEquals(entry.textEn, entry.textFil)
            for (text in listOf(entry.textEn, entry.textFil)) {
                assertTrue(text.length > 110 && text.endsWith("Amen."))
                assertEquals(text.trim(), text)
            }
        }
    }
}
