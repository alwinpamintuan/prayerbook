package app.prayerbook.ui

import app.prayerbook.data.GuideMode
import app.prayerbook.data.PrayerMode
import app.prayerbook.data.PrayerSize
import app.prayerbook.data.Preferences
import org.junit.Assert.assertEquals
import org.junit.Test
import prayerbook.core.Language

class RosaryDraftTest {
    private val opened = Preferences()

    @Test fun editedFieldsMergeWithoutRestoringTheSnapshot() {
        val current = opened.copy(
            rosary = opened.rosary.copy(vibrate = false, seconds = 23, firstMystery = true),
            prayerSize = PrayerSize.EXTRA,
            guide = opened.guide.copy(speed = 1.1f, sound = 2),
            music = true,
        )
        val edited = opened.copy(
            rosary = opened.rosary.copy(mode = PrayerMode.CONTEMPLATIVE, assist = true),
            guide = opened.guide.copy(mode = GuideMode.LEAD, waitForResponse = true),
        )
        assertEquals(current, current.applyRosaryDraft(opened, opened))
        assertEquals(current.copy(
            rosary = current.rosary.copy(mode = PrayerMode.CONTEMPLATIVE, assist = true),
            guide = current.guide.copy(mode = GuideMode.LEAD, waitForResponse = true),
        ), current.applyRosaryDraft(opened, edited))
    }

    @Test fun timerAndFocusRemainExclusiveAcrossConcurrentChanges() {
        val focused = opened.copy(rosary = opened.rosary.copy(focus = true))
        val timed = opened.copy(rosary = opened.rosary.copy(timed = true))
        assertEquals(focused, timed.applyRosaryDraft(opened, focused))
        assertEquals(timed, focused.applyRosaryDraft(opened, timed))
    }

    @Test fun anOldDraftNeverOverwritesAnotherLanguage() {
        val translated = opened.copy(language = Language.FIL)
        val edited = opened.copy(rosary = opened.rosary.copy(seconds = 30), prayerSize = PrayerSize.LARGE)
        assertEquals(translated, translated.applyRosaryDraft(opened, edited))
        assertEquals(edited, opened.applyRosaryDraft(opened, edited))
    }
}
