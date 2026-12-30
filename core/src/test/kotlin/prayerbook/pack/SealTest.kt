package prayerbook.pack

import org.junit.Assert.*
import org.junit.Test
import prayerbook.devotions.Devotions
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

class SealTest {
    @Test fun distinctBuiltInSymbolsAndStablePersonalChoice() {
        val ids = listOf("ROSARY", "MERCY", "FAMILIAR") + Devotions.albums.map { it.id }
        assertEquals(ids.size, ids.map { Seal.resolve(it) }.toSet().size)
        val album = Devotions.albums.first().copy(id = "family.evening")
        val update = album.copy(titleFil = "Panalangin", version = 7)
        assertEquals(Seal.resolve(album.id), Seal.resolve(update.id))
        assertEquals(Seal.FILIPINO, Seal.resolve(update.id, "filipino"))
    }

    @Test fun automaticPacksStayLegacyReadableAndManualSelectionsRoundTrip() {
        val base = Devotions.albums.first()
        fun archive(album: Album) = ByteArrayOutputStream().apply { Packs.write(album, emptyMap(), this) }.toByteArray()
        val plain = archive(base)
        val header = ZipInputStream(plain.inputStream()).use { it.nextEntry; it.readBytes().decodeToString() }
        assertFalse(header.contains("\"seal\""))
        assertTrue(header.contains("\"format\":1"))
        assertEquals(base, Packs.inspect(plain.inputStream()))
        for (seal in Seal.entries) {
            val chosen = base.copy(seal = seal.key)
            assertEquals(chosen, Packs.inspect(archive(chosen).inputStream()))
        }
        assertThrows(IllegalArgumentException::class.java) { archive(base.copy(seal = "../file")) }
    }
}
