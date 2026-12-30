package prayerbook.core

import org.junit.Assert.*
import org.junit.Test

class MysteryReflectionsTest {
    @Test fun everyMysteryHasItsOwnBilingualReadingAndTheSameScriptureReference() {
        val all = mutableListOf<MysteryReflection>()
        for (set in Mystery.entries) {
            val rosary = Prayers.rosary(set, Language.EN)
            val announcements = rosary.cues.filter { it.text == it.mystery }
            assertEquals((1..5).toList(), announcements.map { it.decade })
            for (cue in announcements) {
                val pair = Language.entries.map { language ->
                    checkNotNull(mysteryReflection(rosary.id, cue.decade, language))
                }
                val verses = pair.map { it.reference.substringAfterLast(' ') }
                assertTrue(verses.first().matches(Regex("""\d+:\d+(–\d+)?""")))
                assertEquals(verses.first(), verses.last())
                all.addAll(pair)
            }
        }
        val expected = 20 * Language.entries.size
        assertEquals(expected, all.map { it.scene }.distinct().size)
        assertEquals(expected, all.map { it.question }.distinct().size)
        assertEquals(expected, all.map { it.prayer }.distinct().size)
        assertTrue(all.all { it.scene.isNotBlank() && it.question.endsWith('?') && it.prayer.isNotBlank() })
    }

    @Test fun lookupMatchesTheAnnouncementAndDoesNotSpillIntoOtherPrayers() {
        val joyful = Prayers.rosary(Mystery.JOYFUL, Language.EN)
        val first = checkNotNull(mysteryReflection(joyful.id, 1, Language.EN))
        assertEquals("Luke 1:26–38", first.reference)
        assertEquals("What can I entrust to God today?", first.question)
        assertEquals("Lucas 1:26–38", mysteryReflection(joyful.id, 1, Language.FIL)?.reference)
        assertNull(mysteryReflection(joyful.id, 0, Language.EN))
        assertNull(mysteryReflection(joyful.id, 6, Language.EN))
        assertNull(mysteryReflection("rosary-other", 1, Language.FIL))
        assertNull(mysteryReflection("chaplet", 1, Language.EN))
    }
}
