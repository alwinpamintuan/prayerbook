package prayerbook.pack

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class GuidesTest {
    private val guide = Guide(listOf(Occasion.FAMILY), Rhythm.DAILY, ReadingLayout.RESPONSES)
    private val prayer = Entry("one", "Together", "Sama-sama", "Lord,\r\nhear us.\r\n  \r\nPeace.\r\nAmen.",
        "Panginoon,\npakinggan Mo kami.\n\nKapayapaan.\nAmen.", guide = guide)
    private val album = Album("family.evening", 1, "Evening", "Gabi", entries = listOf(prayer))

    private fun archive(album: Album) = ByteArrayOutputStream().apply {
        Packs.write(album, emptyMap(), this)
    }.toByteArray()

    private fun header(archive: ByteArray) = ZipInputStream(archive.inputStream()).use {
        assertEquals("manifest.json", it.nextEntry.name)
        it.readBytes().decodeToString()
    }

    @Test fun explicitPresentationIsOptionalAndNeverImpliedByThePrivacyFlag() {
        assertFalse(header(archive(album)).contains("\"presentation\""))
        val choice = guide.copy(presentation = Presentation.LITANY)
        val custom = album.copy(entries = listOf(prayer.copy(guide = choice)))
        val bytes = archive(custom)
        assertTrue(header(bytes).contains("\"format\":4"))
        assertEquals(custom, Packs.inspect(bytes.inputStream()))
        assertThrows(IllegalArgumentException::class.java) {
            prayer.copy(guide = choice.copy(layout = ReadingLayout.PLAIN)).checkGuide()
        }
        assertThrows(IllegalArgumentException::class.java) {
            prayer.copy(guide = Guide(presentation = Presentation.NINE_DAYS)).checkGuide()
        }
        for (privacy in listOf(true, false)) {
            val reflection = Guide(layout = ReadingLayout.STEPS, presentation = Presentation.REFLECTION,
                privateReading = privacy)
            val value = prayer.copy(guide = reflection)
            value.checkGuide()
            val preview = prayerbook.core.passageLayout(value.id, prayerbook.core.Language.EN, value.textEn, reflection)
            assertEquals(prayerbook.core.PassageStyle.EXAMINATION, preview!!.style)
            assertEquals(2, preview.pages.size)
        }
    }

    @Test fun newMetadataAndSymbolsRequireFormatThree() {
        val plain = album.copy(entries = listOf(prayer.copy(guide = null)))
        val legacy = header(archive(plain))
        assertFalse(legacy.contains("\"guide\""))
        assertTrue(legacy.contains("\"format\":1"))
        assertTrue(header(archive(plain.copy(seal = Seal.FAMILY.key))).contains("\"format\":2"))
        for (book in listOf(album, plain.copy(seal = Seal.SHRINES.key))) {
            val pack = archive(book)
            assertEquals(book, Packs.inspect(pack.inputStream()))
            val json = header(pack)
            assertTrue(json.contains("\"format\":3"))
            val changed = ByteArrayOutputStream()
            ZipOutputStream(changed).use {
                it.putNextEntry(ZipEntry("manifest.json"))
                it.write(json.replace("\"format\":3", "\"format\":1").toByteArray())
            }
            assertThrows(IllegalArgumentException::class.java) { Packs.inspect(changed.toByteArray().inputStream()) }
        }
    }

    @Test fun primaryOccasionSurvivesExportAndDuplicateSelectionsFail() {
        val tags = listOf(Occasion.WORK, Occasion.FAMILY)
        fun book(ordered: List<Occasion>) = album.copy(
            entries = listOf(prayer.copy(guide = guide.copy(occasions = ordered))))
        for (order in listOf(tags, tags.reversed())) {
            val restored = Packs.inspect(archive(book(order)).inputStream())
            assertEquals(order, restored.entries.single().guide!!.occasions)
        }
        assertThrows(IllegalArgumentException::class.java) { book(tags + Occasion.WORK).checkContent() }
    }

    @Test fun bothLanguagesNeedTheSameStepsAndCompletePairs() {
        assertEquals(listOf("Lord,\nhear us.", "Peace.\nAmen."), guideParagraphs(prayer.textEn))
        album.checkContent()
        for (bad in listOf(prayer.copy(titleFil = ""), prayer.copy(textFil = ""),
            prayer.copy(textFil = "Isa\nDalawa"), prayer.copy(textEn = "One\n\nTwo"),
            prayer.copy(guide = guide.copy(layout = ReadingLayout.STEPS), textFil = "Isa"))) {
            assertThrows(IllegalArgumentException::class.java) { album.copy(entries = listOf(bad)).checkContent() }
        }
    }

    @Test fun daysCanBeReorderedButNotDuplicatedOmittedOrRenamedIndividually() {
        val first = SeriesDay("family", "Together", "Sama-sama", 1, 2)
        val one = prayer.copy(guide = guide.copy(day = first))
        fun two(day: SeriesDay) = prayer.copy(id = "two", guide = guide.copy(day = day))
        val second = first.copy(number = 2)
        album.copy(entries = listOf(two(second), one)).checkContent()
        for (invalid in listOf(listOf(one), listOf(one, two(first)), listOf(one, two(second.copy(total = 3))),
            listOf(one, two(second.copy(titleFil = "Iba"))))) {
            assertThrows(IllegalArgumentException::class.java) { album.copy(entries = invalid).checkContent() }
        }
    }

    @Test fun privateReadingRejectsMediaAndTrackedDays() {
        val privateGuide = Guide(privateReading = true)
        val entry = prayer.copy(guide = privateGuide)
        entry.checkGuide()
        assertThrows(IllegalArgumentException::class.java) { entry.copy(mediaEn = "prayer.mp3").checkGuide() }
        val series = SeriesDay("family", "Together", "Sama-sama", 1, 2)
        assertThrows(IllegalArgumentException::class.java) {
            entry.copy(guide = privateGuide.copy(day = series)).checkGuide()
        }
    }
}
