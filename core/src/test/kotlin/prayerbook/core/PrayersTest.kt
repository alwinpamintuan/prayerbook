package prayerbook.core

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayersTest {
    @Test fun weeklyCycleStartsWithJoyfulOnMonday() {
        val monday = LocalDate.of(2026, 3, 2) // within Lent
        val expected = listOf(
            Mystery.JOYFUL, Mystery.SORROWFUL, Mystery.GLORIOUS, Mystery.LUMINOUS,
            Mystery.SORROWFUL, Mystery.JOYFUL, Mystery.GLORIOUS,
        )
        expected.forEachIndexed { index, mystery ->
            assertEquals(mystery, Prayers.today(monday.plusDays(index.toLong())))
        }
    }

    @Test fun seasonalSundaysFollowLentAndEndAtEaster() {
        // Earliest and latest possible Gregorian Easter, a leap year and a century exception.
        for (easter in listOf("1818-03-22", "1943-04-25", "2024-03-31", "2026-04-05", "2100-03-28")) {
            val sunday = LocalDate.parse(easter)
            assertEquals(DayOfWeek.SUNDAY, sunday.dayOfWeek)
            assertEquals(Mystery.GLORIOUS, Prayers.today(sunday.minusWeeks(7), seasonal = true))
            for (week in 1L..6L) {
                assertEquals(Mystery.SORROWFUL, Prayers.today(sunday.minusWeeks(week), seasonal = true))
            }
            assertEquals(Mystery.GLORIOUS, Prayers.today(sunday, seasonal = true))
        }
    }

    @Test fun seasonalAdventUsesFourSundaysStrictlyBeforeChristmas() {
        // Christmas on Monday (Advent IV on Christmas Eve) and Sunday (Christmas itself excluded).
        for (first in listOf(LocalDate.of(2023, 12, 3), LocalDate.of(2022, 11, 27))) {
            assertEquals(Mystery.GLORIOUS, Prayers.today(first.minusWeeks(1), seasonal = true))
            for (week in 0L..3L) {
                val day = first.plusWeeks(week)
                assertEquals(Mystery.JOYFUL, Prayers.today(day, seasonal = true))
                assertEquals(Mystery.GLORIOUS, Prayers.today(day))
            }
            assertEquals(Mystery.GLORIOUS, Prayers.today(first.plusWeeks(4), seasonal = true))
        }
    }

    @Test fun seasonalOptionChangesExactlyTenSundaysPerYearAndNoWeekdays() {
        for (year in 2000..2100) {
            val first = LocalDate.of(year, 1, 1)
            val changes = (0L until first.lengthOfYear().toLong()).map(first::plusDays).filter {
                Prayers.today(it) != Prayers.today(it, seasonal = true)
            }
            assertTrue(changes.all { it.dayOfWeek == DayOfWeek.SUNDAY })
            assertEquals(4, changes.count { Prayers.today(it, seasonal = true) == Mystery.JOYFUL })
            assertEquals(6, changes.count { Prayers.today(it, seasonal = true) == Mystery.SORROWFUL })
        }
    }

    @Test fun eachLanguageHasTheSameUniquePrayerAndClipIds() {
        val en = Prayers.all(Language.EN)
        val fil = Prayers.all(Language.FIL)
        assertEquals(22, en.map { it.id }.distinct().size)
        assertEquals(en.size, en.distinctBy { it.id }.size)
        assertEquals(en.map { it.id }, fil.map { it.id })
        en.zip(fil).forEach { (english, filipino) ->
            assertNotEquals(english.title, filipino.title)
            assertTrue(english.cues.isNotEmpty())
            assertEquals(english.cues.map { it.id }, filipino.cues.map { it.id })
            english.cues.zip(filipino.cues).forEach { (a, b) ->
                assertEquals(a.voice, b.voice)
                assertEquals(a.decade, b.decade)
                assertEquals(a.bead, b.bead)
                assertNotEquals(a.text, b.text)
            }
        }
    }

    @Test fun aClipAlwaysRepresentsTheSameTextAndVoiceWithinItsLanguage() {
        val slug = Regex("[a-z0-9]+(?:-[a-z0-9]+)*")
        Language.entries.forEach { language ->
            val clips = Prayers.all(language).flatMap { it.cues }.groupBy { it.id }
            clips.forEach { (id, occurrences) ->
                assertTrue(id, id.matches(slug))
                assertTrue(id, occurrences.all { it.title.isNotBlank() && it.text.isNotBlank() })
                assertEquals(id, 1, occurrences.distinctBy { it.voice to it.text }.size)
            }
        }
    }

    @Test fun eachRosaryHasAllFiveMysteriesAndFiftyThreeHailMarys() {
        Language.entries.forEach { language ->
            val announcements = mutableSetOf<String>()
            for (set in Mystery.entries) {
                val prayer = Prayers.rosary(set, language)
                val cues = prayer.cues
                assertEquals("rosary-${set.name.lowercase()}", prayer.id)
                assertEquals("sign-lead", cues.first().id)
                assertEquals("creed-lead", cues[1].id)
                assertEquals(6, cues.count { it.id == "our-father-lead" })
                assertEquals(6, cues.count { it.id == "glory-lead" })
                assertEquals(53, cues.count { it.id == "hail-mary-lead" })
                assertEquals(1, cues.count { it.id == "hail-holy-queen-lead" })
                assertEquals("sign-lead", cues.last().id)
                val opening = cues.takeWhile { it.decade == 0 }
                assertEquals(listOf(1, 2, 3), opening.filter { it.id == "hail-mary-lead" }.map { it.bead })
                for (number in 1..5) {
                    val decade = cues.filter { it.decade == number }
                    val subject = decade.first().text
                    assertTrue(announcements.add(subject))
                    assertTrue(decade.all { it.mystery == subject })
                    assertEquals("our-father-lead", decade[1].id)
                    checkBeads(decade, "hail-mary")
                    assertEquals("glory-lead", decade[decade.size - 4].id)
                    assertEquals("fatima-response", decade.last().id)
                }
            }
            assertEquals(20, announcements.size)
        }
    }

    @Test fun chapletOpensInOrderAndEndsWithThreeHolyGods() {
        Language.entries.forEach { language ->
            val cues = Prayers.chaplet(language).cues
            val opening = cues.takeWhile { it.decade == 0 }
            assertEquals(
                listOf("sign-lead", "our-father-lead", "our-father-response", "hail-mary-lead",
                    "hail-mary-response", "creed-lead", "creed-lead-2", "creed-lead-3", "creed-response"),
                opening.map { it.id },
            )
            for (number in 1..5) {
                val decade = cues.filter { it.decade == number }
                assertEquals(listOf("eternal-father-lead", "eternal-father-response"), decade.take(2).map { it.id })
                checkBeads(decade, "passion")
                assertTrue(decade.all { it.mystery == null })
            }
            assertEquals(
                List(3) { listOf("holy-god-lead", "holy-god-response") }.flatten() + "sign-lead",
                cues.takeLastWhile { it.decade == 0 }.map { it.id },
            )
        }
    }

    @Test fun allNovenaDaysHaveSeparateIntentionsAndOneSharedChaplet() {
        Language.entries.forEach { language ->
            val prayers = Prayers.mercy(language)
            assertEquals(Prayers.chaplet(language), prayers.first())
            assertEquals("three-oclock", prayers[1].id)
            val days = prayers.drop(2)
            assertEquals((1..9).map { "novena-$it" }, days.map { it.id })
            assertEquals(9, days.distinctBy { it.cues.first().text }.size)
        }
    }

    @Test fun familiarPrayersShareSpokenClipsWithTheRosary() {
        Language.entries.forEach { language ->
            val readings = Prayers.familiar(language)
            val rosary = Prayers.rosary(Mystery.JOYFUL, language).cues.associateBy { it.id }
            assertEquals(
                listOf("sign", "our-father", "hail-mary", "glory", "creed", "contrition", "guardian-angel"),
                readings.map { it.id },
            )
            readings.take(5).flatMap { it.cues }.forEach { cue ->
                val spoken = rosary.getValue(cue.id)
                assertEquals(spoken.text, cue.text)
                assertEquals(spoken.voice, cue.voice)
            }
        }
    }

    @Test fun narrationScriptsPreserveEveryOccurrenceInOrder() {
        Language.entries.forEach { language ->
            for (guide in Prayers.all(language)) {
                val script = guide.script()
                assertTrue(script.endsWith("\n"))
                val fields = script.removeSuffix("\n").split('\n').map { it.split('\t') }
                assertEquals(guide.cues.map { listOf(it.id, it.voice.name, it.text) }, fields)
            }
        }
    }

    @Test fun readerGroupsEachRepetitionWithoutDependingOnSpeakerOrBeadChanges() {
        fun Prayer.groups(): List<List<Cue>> {
            val groups = mutableListOf<MutableList<Cue>>()
            cues.forEach { cue ->
                if (cue.beginsPrayer) groups.add(mutableListOf())
                groups.last().add(cue)
            }
            return groups
        }

        fun List<List<Cue>>.pairCount(name: String) = count { group ->
            group.map { it.id } == listOf("$name-lead", "$name-response")
        }

        Language.entries.forEach { language ->
            Mystery.entries.forEach { mystery ->
                val groups = Prayers.rosary(mystery, language).groups()
                assertEquals(53, groups.pairCount("hail-mary"))
                assertEquals(5, groups.count { it.first().mystery != null && it.size == 1 })
            }
            val chaplet = Prayers.chaplet(language).groups()
            assertEquals(50, chaplet.pairCount("passion"))
            assertEquals(3, chaplet.pairCount("holy-god"))
            Prayers.familiar(language).forEach { assertEquals(1, it.groups().size) }
        }
    }

    private fun checkBeads(decade: List<Cue>, prayerId: String) {
        val pairs = decade.filter { it.bead != 0 }.chunked(2)
        assertEquals(10, pairs.size)
        pairs.forEachIndexed { index, pair ->
            assertEquals(listOf(index + 1, index + 1), pair.map { it.bead })
            assertEquals(listOf(Voice.LEAD, Voice.RESPONSE), pair.map { it.voice })
            assertEquals(listOf("$prayerId-lead", "$prayerId-response"), pair.map { it.id })
        }
    }
}
