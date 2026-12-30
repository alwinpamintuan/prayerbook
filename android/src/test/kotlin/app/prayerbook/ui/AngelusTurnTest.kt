package app.prayerbook.ui

import app.prayerbook.model.bookLayout
import app.prayerbook.model.items
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import prayerbook.core.Language
import prayerbook.devotions.Devotions

class AngelusTurnTest {
    private fun edition(language: Language) = Devotions.albums.flatMap { it.items(language) }
        .single { it.id == "pack/prayerbook.everyday/angelus" }

    @Test fun theRoleSelectorKeepsItsIdentityOnlyAcrossEditionsOfTheSameRevision() {
        val english = edition(Language.EN)
        val filipino = edition(Language.FIL)
        assertEquals(english.readerKey(), filipino.readerKey())
        assertNotEquals(english.readerKey(), filipino.copy(revision = filipino.revision + 1).readerKey())
    }

    @Test fun eachPagePairsLeaderAndAllWithoutMovingBookmarksOrRepeatingTheInvitation() {
        for (language in Language.entries) {
            val item = edition(language)
            val book = requireNotNull(item.bookLayout())
            val turns = book.pages.indices.map(book::angelusTurns)
            assertEquals(8, turns.size)
            for (page in turns) assertEquals(listOf(false, true), page.map { it.response })
            assertEquals(book.pages.last().single().title, turns.last().first().text)
            assertEquals(item.cues.single().text.trim().replace(Regex("\\s+"), " "),
                turns.flatten().joinToString(" ") { it.text })
        }
    }

    @Test fun unsplitEditedTextStaysIntactWithoutInferringASpeakerBreak() {
        val source = edition(Language.EN)
        val cue = source.cues.single()
        val edited = source.copy(cues = listOf(cue.copy(text = cue.text.replaceFirst("Hail Mary", "Revised greeting"))))
        val original = requireNotNull(source.bookLayout())
        val modified = requireNotNull(edited.bookLayout())
        val changed = modified.angelusTurns(1).single()
        assertEquals(false, changed.response)
        assertEquals(original.angelusTurns(1).joinToString(" ") { it.text }.replaceFirst("Hail Mary", "Revised greeting"),
            changed.text)
        assertEquals(original.angelusTurns(3), modified.angelusTurns(3))
    }
}
