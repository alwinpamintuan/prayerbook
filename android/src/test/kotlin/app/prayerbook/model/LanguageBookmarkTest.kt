package app.prayerbook.model

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers
import prayerbook.devotions.Devotions
import prayerbook.pack.Guide
import prayerbook.pack.ReadingLayout

class LanguageBookmarkTest {
    private fun sequences(language: Language) = (
        Mystery.entries.map { Prayers.rosary(it, language) } + Prayers.chaplet(language)
    ).map { Item(it.id, it.title, language, "", 0, it.cues) }

    private val pairs = sequences(Language.EN).zip(sequences(Language.FIL))

    private fun bookPrayers(language: Language): List<Item> =
        Devotions.original("prayerbook.litanies")!!.items(language) +
            Devotions.original("prayerbook.everyday")!!.items(language).single { it.id.endsWith("/angelus") }

    @Test fun litanyInvocationsAndAngelusPagesTransferBothWaysIncludingTheLastPage() {
        for ((en, fil) in bookPrayers(Language.EN).zip(bookPrayers(Language.FIL))) {
            val pages = requireNotNull(en.bookLayout()).pages
            val middle = if (en.id.endsWith("/angelus")) 5 else 13
            for (current in listOf(0, middle, pages.lastIndex)) {
                assertEquals(LanguageBookmark(en, fil, current, 2), matchingBookmark(en, fil, current, 2))
                assertEquals(LanguageBookmark(fil, en, current, null), matchingBookmark(fil, en, current, null))
            }
            assertNull(matchingBookmark(en, fil, pages.size, null))
            assertNull(matchingBookmark(fil, en, -1, null))
            assertNull(requireNotNull(matchingBookmark(en, fil, middle, pages.size)).saved)
        }
    }

    @Test fun bookHandoffRequiresAnAlignedPublicUnrecordedTranslation() {
        val en = bookPrayers(Language.EN).first()
        val fil = bookPrayers(Language.FIL).first()
        val cue = fil.cues.single()
        val shortened = fil.copy(cues = listOf(cue.copy(text = cue.text.substringBeforeLast("\n\n"))))
        assertNull(matchingBookmark(en, shortened, 13, null))
        assertNull(matchingBookmark(en, fil.copy(revision = fil.revision + 1), 13, null))
        assertNull(matchingBookmark(en, fil.copy(guide = Guide(privateReading = true)), 13, null))
        assertNull(matchingBookmark(en, fil.copy(media = "file:///recording"), 13, null))
    }

    @Test fun everyRosaryAndChapletStepHasTheSameManualPositionBothWays() {
        for ((en, fil) in pairs) {
            val pages = en.cues.filter { it.beginsPrayer }
            for (current in pages.indices) {
                val saved = if (current == 0) 1 else current - 1
                assertEquals(LanguageBookmark(en, fil, current, saved), matchingBookmark(en, fil, current, saved))
                assertEquals(LanguageBookmark(fil, en, current, null), matchingBookmark(fil, en, current, null))
            }
            assertNull(matchingBookmark(fil, en, pages.size, null))
            assertNull(matchingBookmark(en, fil, -1, null))
            assertNull(requireNotNull(matchingBookmark(en, fil, 1, pages.size)).saved)
        }
    }

    @Test fun mismatchedBeadsOrGroupBoundariesPreventPositionTransfer() {
        for ((en, fil) in pairs) {
            val step = fil.cues.first { it.decade == 3 && it.bead == 5 }
            for (change in listOf(step.copy(bead = 4), step.copy(decade = 1),
                step.copy(beginsPrayer = false), step.copy(id = "different-prayer"))) {
                val mismatched = fil.copy(cues = fil.cues.map { if (it === step) change else it })
                assertNull(matchingBookmark(en, mismatched, 3, null))
            }
        }
    }

    @Test fun noHandoffAcrossEditionsOrForPrivateRecordedAndStudioContent() {
        val (en, fil) = pairs.first()
        assertNull(matchingBookmark(en, en, 1, null))
        assertNull(matchingBookmark(en, pairs.last().second, 1, null))
        assertNull(matchingBookmark(en, fil.copy(revision = 2), 1, null))
        assertNull(matchingBookmark(en.copy(guide = Guide(privateReading = true)), fil, 1, null))
        assertNull(matchingBookmark(en, fil.copy(guide = Guide(layout = ReadingLayout.STEPS)), 1, null))
        assertNull(matchingBookmark(en.copy(media = "file:///recording"), fil, 1, null))
        assertNull(matchingBookmark(en, fil.copy(youtube = "https://youtu.be/abc12345678"), 1, null))
        assertNull(matchingBookmark(en.copy(id = "pack/test/one"), fil.copy(id = "pack/test/one"), 1, null))
    }
}
