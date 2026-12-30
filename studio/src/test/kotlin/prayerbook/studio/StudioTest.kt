package prayerbook.studio

import kotlinx.coroutines.joinAll
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import prayerbook.devotions.Devotions
import prayerbook.pack.Album
import prayerbook.pack.Credit
import prayerbook.pack.Cue
import prayerbook.pack.Entry
import prayerbook.pack.Guide
import prayerbook.pack.Occasion
import prayerbook.pack.Packs
import prayerbook.pack.Presentation
import prayerbook.pack.ReadingLayout
import prayerbook.pack.Rhythm
import prayerbook.pack.Seal
import prayerbook.pack.SeriesDay
import prayerbook.pack.StudioClient
import java.io.File
import java.net.InetAddress
import java.nio.file.Files
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class StudioTest {
    private val home = Files.createTempDirectory("studio-tests").toFile()
    private val phone = File(home, "phone")
    private val library = Library(home)
    private val draft = Draft(
        Album("studio.evening", 1, "Evening", "Gabi", entries = listOf(
            Entry("one", "Thanksgiving", "Pasasalamat", textEn = "Thank you", textFil = "Salamat"),
            Entry("two", "Reflection", "Pagninilay", textFil = "Salamat")
        ))
    )

    @AfterTest fun cleanup() { home.deleteRecursively() }

    @Test fun guideEditingKeepsBothLanguagesAndSupportsClearingStarterDefaults() {
        val starter = library.startCollection("prayerbook.everyday").album
        val original = starter.entries.single { it.id == "night-prayer" }
        val suggested = requireNotNull(starter.guideFor(original))
        assertEquals(original, original.withGuide(starter, suggested))
        val cleared = original.withGuide(starter, Guide())
        assertEquals(Guide(), starter.guideFor(cleared))
        val revision = Draft(starter).replace(starter.entries.indexOf(original), cleared)
        val copy = library.open(library.publish(revision).file).album
        assertEquals(cleared, copy.entries.single { it.id == original.id })

        val local = draft.album.entries.first()
        val personal = Guide(listOf(Occasion.PEACE), layout = ReadingLayout.STEPS, privateReading = true)
        val guided = local.withGuide(draft.album, personal)
        assertEquals(local.copy(guide = personal), guided)
        assertFailsWith<IllegalArgumentException> {
            guided.copy(textFil = "").withGuide(draft.album, personal)
        }
        assertEquals(local, guided.withGuide(draft.album, Guide()))
        assertTrue(personal.summary(true).contains(Occasion.PEACE.fil))
        assertTrue(personal.summary(false).contains(ReadingLayout.STEPS.en))
        assertFailsWith<IllegalArgumentException> {
            local.withGuide(draft.album, Guide(layout = ReadingLayout.RESPONSES))
        }
    }

    @Test fun publishingAndReopeningAnExplicitPresentationKeepsTheBilingualGuide() {
        val local = draft.album.entries.first()
        val choice = Guide(layout = ReadingLayout.STEPS, presentation = Presentation.REFLECTION)
        val entry = local.withGuide(draft.album, choice)
        val edited = draft.replace(0, entry)
        val reopened = library.open(library.publish(edited).file).album
        assertEquals(entry, reopened.entries.first())
        assertEquals(choice, reopened.guideFor(entry))
        assertEquals(local, entry.withGuide(reopened, Guide()))
    }

    @Test fun multiDayGuidesOfferUnusedNumbersAndRequireEveryDayBeforePublication() {
        val first = draft.album.entries.first()
        val last = draft.album.entries.last().copy(textEn = "Thank you")
        val day = SeriesDay("gratitude", "Gratitude", "Pasasalamat", 2, 2)
        val guide = Guide(listOf(Occasion.FAMILY, Occasion.GRATITUDE), Rhythm.FRIDAY, day = day)
        val pending = draft.replace(0, first.withGuide(draft.album, guide))
        assertFailsWith<IllegalArgumentException> { library.publish(pending) }
        assertTrue(library.catalog().isEmpty())
        val offered = pending.album.availableDays(last).single()
        assertEquals(day.copy(number = 1), offered)
        val complete = pending.replace(1, last.withGuide(pending.album, guide.copy(day = offered))).move(1, 0)
        assertTrue(complete.album.availableDays(freshEntry()).isEmpty())
        assertEquals(listOf(day), complete.album.availableDays(first))
        val restored = library.open(library.publish(complete).file)
        assertEquals(complete.album.copy(version = 2), restored.album)
        assertEquals(listOf(1, 2), restored.album.entries.map { requireNotNull(it.guide?.day).number })
    }

    @Test fun symbolSurvivesCoverReplacementUntilAutomaticIsChosen() {
        val chosen = draft.change(draft.album.copy(seal = Seal.ROSARY.key))
        val image = File(home, "cover.webp").apply {
            writeBytes(requireNotNull(StudioTest::class.java.getResourceAsStream("/book.webp")).use { it.readBytes() })
        }
        val withCover = chosen.attach(image) { chosen.album.copy(cover = it) }
        val reopened = library.open(library.publish(withCover).file)
        assertTrue(reopened.files.getValue(requireNotNull(reopened.album.cover)).isFile)
        val withoutCover = reopened.change(reopened.album.copy(cover = null))
        assertTrue(withoutCover.files.isEmpty() && image.exists())
        assertEquals(Seal.ROSARY.key, withoutCover.album.seal)
        val automatic = withoutCover.change(withoutCover.album.copy(seal = null))
        val published = library.publish(automatic)
        assertEquals(draft.album.copy(version = 2), Packs.inspect(published.file.inputStream()))
    }

    @Test fun everyStarterEditsAnIndependentRevisionWithTheSameIdentity() {
        assertEquals(Devotions.albums.size, Devotions.albums.map { it.id }.distinct().size)
        for (starter in Devotions.albums) {
            assertEquals(if (starter.id == "prayerbook.litanies") 2 else 1, starter.version)
            val fresh = library.startCollection(starter.id)
            assertEquals(starter.copy(version = starter.version + 1), fresh.album)
            assertTrue(fresh.files.isEmpty())
            assertFails { library.publish(Draft(starter)) }
            // Keep bilingual page counts and response pairs intact when editing a guided starter.
            val first = fresh.album.entries.first()
            val changed = fresh.replace(0, first.copy(textFil = "Pagninilay · " + first.textFil))
            val published = library.publish(changed.change(changed.album.copy(version = 5)))
            val original = library.startCollection(starter.id)
            val edited = library.open(published.file)
            assertEquals(starter.copy(version = 6), original.album)
            assertEquals("Pagninilay · " + first.textFil, edited.album.entries.first().textFil)
            assertEquals(6, edited.album.version)
            assertEquals(starter.entries.map { it.id }, edited.album.entries.map { it.id })
            assertEquals(published.album, Packs.inspect(published.file.inputStream()))
        }
    }

    @Test fun familyLitanySurvivesTheBundledRevisionTwoUpdate() {
        // Simulate a publication made in 0.2, before revision 2 became reserved for the new text.
        val asset = "assets/voice.mp3"
        val voice = File(home, "sample.mp3").apply { writeText("ID3 test data") }
        val family = Album("prayerbook.litanies", 2, "Family Litanies", "Mga Litanya",
            entries = listOf(Entry("loreto", "Loreto", "Loreto", textEn = "Private family wording",
                textFil = "Panalangin ng pamilya", mediaFil = asset, cuesFil = listOf(Cue(0, "Panalangin")))),
            credits = mapOf(asset to Credit("Family", "Original speaker", "family")))
        val file = File(home, "published/prayerbook.litanies-2.prayerbook")
        file.parentFile.mkdirs()
        file.outputStream().use { Packs.write(family, mapOf(asset to voice), it) }
        val originalBytes = file.readBytes()
        val publication = library.catalog().single()
        val restored = library.open(publication.file)
        assertEquals(family.copy(version = 3), restored.album)
        assertContentEquals(voice.readBytes(), restored.files.getValue(asset).readBytes())
        val bundled = library.startCollection(family.id)
        assertEquals(requireNotNull(Devotions.original(family.id)).copy(version = 3), bundled.album)
        assertTrue(bundled.files.isEmpty())
        val reused = restored.change(family)
        assertFailsWith<IllegalArgumentException> { reused.export(file, overwrite = true) }
        assertFailsWith<IllegalArgumentException> { library.publish(reused) }
        val release = library.publish(restored)
        assertFailsWith<IllegalArgumentException> { library.publish(bundled) }
        assertEquals(family.copy(version = 3), library.catalog().single().album)
        assertEquals(family.copy(version = 4), library.open(release.file).album)
        assertEquals(family.copy(version = 4), library.open(file).album)
        assertContentEquals(originalBytes, file.readBytes())
    }

    @Test fun aPrivateExportCannotReuseItsRevisionAfterOpeningOrEditing() {
        val source = requireNotNull(Devotions.original("prayerbook.litanies")).copy(version = 7)
        val file = File(home, "private.prayerbook")
        Draft(source).export(file, overwrite = false)
        val opened = library.open(file)
        assertEquals(8, opened.album.version)
        val edited = opened.replace(0, opened.album.entries.first().copy(textEn = "Family wording"))
        val collision = edited.change(edited.album.copy(version = 7))
        assertFailsWith<IllegalArgumentException> { collision.export(file, overwrite = true) }
        assertFailsWith<IllegalArgumentException> { library.publish(collision) }
        assertEquals(source, Packs.inspect(file.inputStream()))
        val continued = edited.editedAfter(8)
        assertEquals(9, continued.album.version)
        assertFailsWith<IllegalArgumentException> { continued.change(edited.album).checkForRelease() }
        assertTrue(library.catalog().isEmpty())
    }

    @Test fun switchingToAStarterProtectsAnUnsavedAlbum() = runBlocking {
        val state = StudioState(home, this)
        val first = Devotions.albums.first()
        state.edit(draft)
        state.browsingStarters = true
        state.startCollection(first.id, previewFilipino = true)
        assertTrue(state.confirmLeave != null)
        assertEquals(draft, state.draft)
        state.confirmLeave = null
        assertTrue(state.dirty && state.browsingStarters)
        state.startCollection(first.id, previewFilipino = true)
        val proceed = requireNotNull(state.confirmLeave)
        state.confirmLeave = null
        proceed()
        coroutineContext.job.children.toList().joinAll()
        assertEquals(first.copy(version = first.version + 1), state.album)
        assertTrue(state.idLocked && state.filipino && !state.dirty && !state.browsingStarters)
        assertEquals(Section.Entries, state.section)
    }

    @Test fun openingAFileProtectsEditsMadeWhileItLoads() = runBlocking {
        val file = library.publish(draft).file
        val state = StudioState(home, this)
        val edited = state.draft.change(state.album.copy(titleEn = "Still editing"))
        state.open(file, previewFilipino = true)
        // The UI continuation cannot apply the result before this coroutine yields.
        assertTrue(state.busy)
        state.edit(edited)
        coroutineContext.job.children.toList().joinAll()
        assertEquals(edited, state.draft)
        assertTrue(state.dirty && !state.busy && !state.filipino)
        assertEquals(Section.Details, state.section)

        val discard = requireNotNull(state.confirmLeave)
        state.confirmLeave = null
        discard()
        assertEquals(draft.album.copy(version = 2), state.album)
        assertTrue(state.idLocked && state.filipino && !state.dirty)
        assertEquals(Section.Entries, state.section)
    }

    @Test fun earlierDiscardConfirmationDoesNotCoverLaterEdits() = runBlocking {
        val state = StudioState(home, this)
        state.edit(draft)
        state.startCollection(Devotions.albums.first().id, previewFilipino = true)
        val proceed = requireNotNull(state.confirmLeave)
        state.confirmLeave = null
        proceed()
        val edited = draft.change(draft.album.copy(titleEn = "Changed again"))
        state.edit(edited)
        coroutineContext.job.children.toList().joinAll()
        assertTrue(state.confirmLeave != null)
        state.confirmLeave = null
        assertEquals(edited, state.draft)
        assertTrue(state.dirty && !state.busy && !state.filipino)
    }

    @Test fun editingReorderingAndPublishing() {
        val recording = File(home, "Filipino voice.MP3").apply { writeText("ID3 recording") }
        val attached = draft.attach(recording) { asset ->
            draft.replace(0, draft.album.entries.first().copy(
                mediaFil = asset, cuesFil = listOf(Cue(0, "Salamat", 1000, "Lead", 2))
            )).album
        }
        val credited = attached.change(attached.album.copy(
            credits = mapOf("one:fil" to Credit("Family", "Narrator", "family"))
        )).move(0, 1)
        val release = library.publish(credited)
        assertFails { library.publish(credited) }
        val reopened = library.open(release.file)
        assertEquals(credited.album.copy(version = 2), reopened.album)
        assertEquals("ID3 recording", reopened.files.values.single().readText())
        assertEquals("two", reopened.album.entries.first().id)
        library.publish(reopened)
        assertEquals(2, library.catalog().single().album.version)
    }

    private fun cueText(cues: List<Cue>) = cues.joinToString("\n") { cue ->
        listOf(
            (cue.startMs / 1000.0).toString(),
            ((cue.endMs ?: cue.startMs) / 1000.0).toString(),
            cue.text.replace('\n', ' ').replace('\t', ' '),
            cue.speaker, cue.bead?.toString().orEmpty()
        ).joinToString("\t")
    }

    @Test fun labelRoundTrip() {
        val values = listOf(Cue(50, "First line", 1250, "Lead", 2), Cue(1300, "Response"))
        assertEquals(values, parseCues(cueText(values)))
        assertEquals(Cue(1200, "Una", 2200), parseCues("1.200000\t2.200000\tUna").single())
        assertFails { parseCues("1\t0\tBad") }
    }

    @Test fun timingEditorPreservesPointLabelsAndEmbeddedSeparators() {
        val cues = listOf(Cue(1, "Una\nIkalawa\tIkatlo", speaker = "Lead\t1"),
            Cue(86_399_999, "x".repeat(4096), 86_400_000, "s".repeat(64), 999))
        val rows = cues.map { it.toRow() }
        assertEquals("", rows.first().end)
        assertEquals(cues, rows.toCues("Filipino"))
        assertTrue(emptyList<LabelRow>().toCues("English").isEmpty())
    }

    @Test fun timingEditorEnforcesPublicationLimitsBeforeSaving() {
        val row = LabelRow("0", "1", phrase = "Prayer")
        for (bad in listOf(row.copy(start = "86400", end = ""), row.copy(end = "86400.001"),
            row.copy(phrase = "x".repeat(4097)), row.copy(speaker = "s".repeat(65)),
            row.copy(bead = "1000"), row.copy(phrase = "a\u0000b"))) {
            assertFailsWith<IllegalArgumentException> { listOf(bad).toCues("English") }
        }
        val overlap = assertFailsWith<IllegalArgumentException> {
            listOf(row, row.copy(start = "0.999")).toCues("English")
        }
        assertEquals("Check the time or bead on row 2.", overlap.message)
        val many = List(6001) { row.copy(start = it.toString(), end = "") }
        assertFailsWith<IllegalArgumentException> { many.toCues("English") }
    }

    @Test fun failedTransferRetainsThePreviousEditionAndCanRetry() {
        val address = InetAddress.getByName("127.0.0.1")
        val first = library.publish(draft)
        Packs.install(first.file.inputStream(), phone)
        val second = library.publish(draft.change(draft.album.copy(version = 2)))
        val listing = AtomicReference(second.copy(file = first.file))
        Sharing(home, address, 0) { listOf(listing.get()) }.use { share ->
            val client = StudioClient(share.code)
            assertFails { client.sync(phone) }
            val incomplete = File(home, "incomplete.prayerbook").apply {
                writeBytes(second.file.readBytes().copyOf(64))
            }
            listing.set(second.copy(file = incomplete))
            assertFails { client.sync(phone) }
            assertEquals(1, Packs.list(phone).single().album.version)
            listing.set(second)
            assertEquals(2, client.sync(phone).single().album.version)
        }
    }

    @Test fun pairedSyncChecksBothCredentialsAndSurvivesReopen() {
        val address = InetAddress.getByName("127.0.0.1")
        library.publish(draft)
        library.publish(draft.change(draft.album.copy(id = "studio.morning")))
        val firstCode = Sharing(home, address, 0, library::catalog).use { share ->
            val code = share.code
            fun changeChar(index: Int) = code.replaceRange(index, index + 1, if (code[index] == 'A') "B" else "A")
            assertFails { StudioClient(changeChar(code.lastIndexOf('/') + 1)).sync(phone) }
            assertFails { StudioClient(changeChar(code.indexOf("/1/") + 3)).sync(phone) }
            assertTrue(Packs.list(phone).isEmpty())
            val client = StudioClient(code)
            assertEquals(2, client.sync(phone).size)
            assertTrue(client.sync(phone).isEmpty())
            library.publish(draft.change(draft.album.copy(version = 2, titleEn = "Evening prayer")))
            assertEquals(2, client.sync(phone).single().album.version)
            val old = Packs.read(File(phone, "studio.evening/1"))
            assertEquals("Evening", old.album.titleEn)
            code
        }
        Sharing(home, address, 0, library::catalog).use { share ->
            assertEquals(firstCode.substringAfter("/1/"), share.code.substringAfter("/1/"))
            assertTrue(StudioClient(share.code).sync(phone).isEmpty())
        }
        forgetDevices(home)
        Sharing(home, address, 0, library::catalog).use { share ->
            val stale = share.code.substringBefore("/1/") + "/1/" + firstCode.substringAfter("/1/")
            assertFails { StudioClient(stale).sync(phone) }
            assertTrue(StudioClient(share.code).sync(phone).isEmpty())
        }
    }
}
