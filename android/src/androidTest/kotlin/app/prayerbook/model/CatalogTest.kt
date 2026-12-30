package app.prayerbook.model

import androidx.test.platform.app.InstrumentationRegistry
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.devotions.Devotions
import prayerbook.pack.Packs
import prayerbook.pack.Seal

class CatalogTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun onlyTheMatchingBuiltInHailMaryCanNarrateARosary() {
        val catalog = Catalog(context.assets)
        for (language in Language.entries) {
            val originals = catalog.load(language)
            val shelves = projectShelves(language, originals, emptyList())
            val voice = shelves.hailMaryRecording(language)
            assertEquals(language == Language.EN, voice != null)
            for (rosary in originals.getValue(Collection.ROSARY)) {
                val first = rosary.readingPages().first { it.first().decade == 1 && it.first().bead == 1 }
                val plan = BeadPlan(app.prayerbook.data.GuideOptions(), voice, first, language)
                if (language == Language.EN) {
                    assertEquals("asset:///voices/en/hail-mary.m4a", plan.uri)
                    assertEquals(11447L, plan.handoffMs)
                } else assertNull(plan.uri)
            }
        }
        for (file in listOf("chapel-air.ogg", "chapel.m4a")) {
            context.assets.open(file).use { assertTrue(it.read() >= 0) }
        }
    }

    @Test fun aFamilyLitanyFromStudio02SurvivesTheBundledRevisionCollision() {
        val bundled = Devotions.original("prayerbook.litanies")!!
        val folder = File(context.cacheDir, "litany-" + UUID.randomUUID())
        val lang = Language.FIL
        try {
            assertEquals(2, bundled.version)
            assertTrue(acceptsEdition(bundled.id, 2))
            assertFalse(acceptsEdition(bundled.id, 1))
            val readings = readEdition(folder, bundled.id, 2, lang)
            assertEquals(3, readings.size)
            val personal = bundled.copy(titleFil = "Litanya ng aming pamilya")
            val archive = ByteArrayOutputStream().apply { Packs.write(personal, emptyMap(), this) }
            Packs.install(archive.toByteArray().inputStream(), folder)
            val shelf = projectShelves(lang, emptyMap(), Packs.list(folder)).single { it.id == bundled.id }
            assertEquals(personal.titleFil, shelf.title)
            assertEquals(readings.map { it.favoriteKey }, shelf.items.map { it.favoriteKey })
            assertEquals(shelf.items, readEdition(folder, bundled.id, 2, lang))
        } finally {
            folder.deleteRecursively()
        }
    }

    @Test fun newerStationsDoNotReplaceAnOpenWalk() {
        val original = Devotions.original("prayerbook.stations")!!
        val folder = File(context.cacheDir, "editions-" + UUID.randomUUID())
        try {
            for (version in 2..3) {
                val next = original.copy(version = version, titleFil = "Edisyon $version")
                val archive = ByteArrayOutputStream().apply { Packs.write(next, emptyMap(), this) }
                Packs.install(archive.toByteArray().inputStream(), folder)
            }
            assertEquals(3, Packs.list(folder).single().album.version)
            for (version in 1..3) {
                val walk = readEdition(folder, original.id, version, Language.FIL)
                assertEquals(14, walk.size)
                assertTrue(walk.all { it.revision == version && it.language == Language.FIL })
                assertEquals(Series.STATIONS.part(4), walk[3].part)
            }
            assertTrue(readEdition(folder, original.id, 4, Language.EN).isEmpty())
        } finally {
            folder.deleteRecursively()
        }
    }

    @Test fun progressSurvivesReopenAndResetsOnlyTheSelectedSeries() {
        val name = "progress-" + UUID.randomUUID()
        fun open() = ReadingProgress(context.getSharedPreferences(name, 0))
        try {
            val progress = open()
            val rosary = Catalog(context.assets).load(Language.EN).getValue(Collection.ROSARY).first()
            progress.mark(rosary, 10)
            for (day in 1..9) progress.toggle(Series.MERCY.part(day))
            progress.toggle(Series.JOSEPH.part(1))
            val last = Devotions.original("prayerbook.stations")!!.items(Language.FIL).last()
            progress.mark(last, 0)
            val restored = open()
            assertEquals(14, restored.station)
            assertEquals(last.id, restored.checkpoint()?.id)
            assertEquals(Language.FIL, restored.checkpoint()?.language)
            assertEquals(10, restored.index(rosary))
            assertNull(Series.MERCY.nextDay(restored.prayed))
            restored.mark(last, null)
            restored.restart(Series.MERCY)
            val cleared = open()
            assertEquals(0, cleared.station)
            assertNull(cleared.checkpoint())
            assertEquals(1, Series.MERCY.nextDay(cleared.prayed))
            assertEquals(2, Series.JOSEPH.nextDay(cleared.prayed))
            assertTrue(cleared.started(rosary))
            assertFalse(cleared.started(rosary.copy(language = Language.FIL)))
            assertFalse(cleared.started(rosary.copy(revision = 2)))
        } finally {
            context.deleteSharedPreferences(name)
        }
    }

    @Test fun completeLibraryLoadsFromApkWithoutInstalledPacks() {
        for (lang in Language.entries) {
            val shelves = projectShelves(lang, Catalog(context.assets).load(lang), emptyList())
            assertEquals(17, shelves.map { it.id }.distinct().size)
            assertEquals(17, shelves.map { it.seal }.distinct().size)
            assertEquals(17, shelves.map { it.art }.distinct().size)
            for (shelf in shelves) {
                assertNotNull(context.getDrawable(shelf.art))
                assertTrue(shelf.items.isNotEmpty())
                assertTrue(shelf.items.all { it.cues.isNotEmpty() && it.language == lang })
            }
            val prayers = shelves.flatMap { it.items }.distinctBy { it.favoriteKey }
            assertEquals(138, prayers.size)
            assertEquals(if (lang == Language.EN) listOf("hail-mary") else emptyList(),
                prayers.filter { it.media != null }.map { it.id })
        }
    }

    @Test fun installedStudioUpdateKeepsTheBundledSlotArtworkAndEntryKeys() {
        val lang = Language.FIL
        val primary = Catalog(context.assets).load(lang)
        val original = Devotions.original("prayerbook.everyday")!!
        val edition = original.copy(version = 2, titleFil = "Mga Dasal ng Pamilya", seal = Seal.FAMILY.key)
        val bytes = ByteArrayOutputStream().apply { Packs.write(edition, emptyMap(), this) }.toByteArray()
        val root = File(context.cacheDir, "catalog-" + UUID.randomUUID())
        try {
            val before = projectShelves(lang, primary, emptyList())
            Packs.install(bytes.inputStream(), root)
            val after = projectShelves(lang, primary, Packs.list(root))
            assertEquals(before.map { it.id }, after.map { it.id })
            val updated = after.single { it.id == edition.id }
            assertEquals(edition.titleFil, updated.title)
            assertEquals(Seal.EVERYDAY, before[3].seal)
            assertEquals(Seal.FAMILY, updated.seal)
            assertEquals(before[3].art, updated.art)
            assertEquals(before[3].items.map { it.favoriteKey }, updated.items.map { it.favoriteKey })
            assertTrue(updated.items.all { it.revision == 2 })
        } finally {
            root.deleteRecursively()
        }
    }
}
