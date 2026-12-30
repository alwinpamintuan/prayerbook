package app.prayerbook.model

import androidx.test.platform.app.InstrumentationRegistry
import app.prayerbook.data.Checkpoint
import java.util.UUID
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.devotions.Devotions
import prayerbook.pack.Guide

class MercyProgressTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "mercy-" + UUID.randomUUID()
    private fun open() = ReadingProgress(context.getSharedPreferences(name, 0))
    private val days = requireNotNull(Devotions.original("prayerbook.novenas")).items(Language.EN)
    private val second = days.single { it.id.endsWith("/mercy-2") }.copy(revision = 3)

    @After fun clean() {
        context.deleteSharedPreferences(name)
    }

    @Test fun interruptionAndLanguageSwitchPreserveTheEditionAndTheIndependentChaplet() {
        val mercy = Catalog(context.assets).load(Language.FIL).getValue(Collection.MERCY)
        val original = mercy.single { it.id == "novena-2" }
        val chaplet = mercy.single { it.id == "chaplet" }
        open().mark(chaplet, 6)
        open().onOpen(second)
        assertEquals(chaplet.id, open().checkpoint()?.id)
        open().markMercy(second, 0)
        assertEquals(0, open().mercyIndex(original))
        open().markMercy(second, 17)
        assertEquals(Checkpoint(second.id, Language.FIL, 3, 0), open().checkpoint(Language.FIL))
        assertEquals(17, open().mercyIndex(second.copy(revision = 4)))
        assertEquals(17, open().mercyIndex(original))
        assertTrue(open().prayed.isEmpty())
        assertNull(open().mercyIndex(second.copy(guide = Guide(privateReading = true))))
        open().finishMercy(original)
        open().finishMercy(second)
        assertEquals(setOf("MERCY/2"), open().prayed)
        assertNull(open().mercyIndex(second))
        assertNull(open().checkpoint())
        assertEquals(6, open().index(chaplet))
    }

    @Test fun separateCompletionAndUndoLeaveAnotherDayAndStandalonePlaybackAlone() {
        val third = days.single { it.id.endsWith("/mercy-3") }
        val standalone = Catalog(context.assets).load(Language.EN).getValue(Collection.MERCY).first()
        open().markMercy(second, 17)
        open().markMercy(third, 9)
        open().finishMercy(second)
        assertEquals(third.id, open().checkpoint()?.id)
        assertEquals(9, open().mercyIndex(third))
        open().toggle(requireNotNull(second.part))
        assertTrue(open().prayed.isEmpty())
        open().mark(standalone, 2)
        open().mark(standalone, null)
        assertNull(open().checkpoint())
        assertEquals(9, open().mercyIndex(third))
        assertTrue(open().prayed.isEmpty())
        open().onOpen(third)
        assertEquals(third.id, open().checkpoint()?.id)
    }

    @Test fun undoRestoresOnlyTheFreshlyCompletedLinkedPlace() {
        val standalone = Catalog(context.assets).load(Language.FIL).getValue(Collection.MERCY).single { it.id == "chaplet" }
        val day = requireNotNull(second.part)
        open().mark(standalone, 6)
        open().markMercy(second, 17)
        val end = open().finishLinkedDay(second)
        assertTrue(end.newlyMarked)
        assertNull(open().mercyIndex(second))
        assertFalse(open().finishLinkedDay(second).newlyMarked)
        end.restorePlace(open())
        assertNull(open().mercyIndex(second))
        open().toggle(day)
        end.restorePlace(open())
        assertEquals(17, open().mercyIndex(second.copy(language = Language.FIL)))
        assertEquals(Checkpoint(second.id, Language.FIL, 3, 0), open().checkpoint(Language.FIL))
        assertEquals(6, open().index(standalone))
        assertTrue(open().prayed.isEmpty())
    }

    @Test fun aSeparatePrayerDoesNotCreateALinkedBookmarkOnUndo() {
        val other = days.single { it.id.endsWith("/mercy-3") }
        open().markMercy(other, 9)
        val end = open().finishLinkedDay(second)
        open().toggle(requireNotNull(second.part))
        end.restorePlace(open())
        assertNull(open().mercyIndex(second))
        assertEquals(other.id, open().checkpoint()?.id)
        assertEquals(9, open().mercyIndex(other))
    }

    @Test fun restartingClearsAllLinkedPositionsOnlyInThisSeries() {
        val third = days.single { it.id.endsWith("/mercy-3") }
        val joseph = Series.JOSEPH.part(1)
        open().toggle(joseph)
        open().markMercy(second, 17)
        open().markMercy(third, 9)
        open().restart(Series.JUDE)
        assertEquals(9, open().mercyIndex(third))
        open().restart(Series.MERCY)
        assertNull(open().checkpoint())
        assertNull(open().mercyIndex(second))
        assertNull(open().mercyIndex(third))
        assertEquals(setOf(joseph.key), open().prayed)
    }
}
