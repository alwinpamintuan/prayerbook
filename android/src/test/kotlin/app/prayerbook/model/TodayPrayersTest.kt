package app.prayerbook.model

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.pack.Guide
import prayerbook.pack.Rhythm

class TodayPrayersTest {
    private val wednesday = LocalDate.of(2027, 1, 6)
    private val angelus = "pack/prayerbook.everyday/angelus"
    private val memorare = "pack/prayerbook.marian/memorare"
    private val regina = "pack/prayerbook.marian/regina-caeli"
    private val children = "pack/prayerbook.family/children"
    private val feast = "pack/prayerbook.shrines/baclaran"
    private val automatic = listOf<String?>(null, null, null)

    private fun shelves(lang: Language = Language.EN): List<Shelf> {
        fun item(id: String) = Item(id, id, lang, "Prayer", 0)
        val builtIns = mapOf(
            Collection.MERCY to listOf(item("chaplet")) + (1..9).map { item("novena-$it") },
            Collection.FAMILIAR to listOf(item("hail-mary")),
            Collection.ROSARY to listOf(item("rosary-glorious")),
        )
        return projectShelves(lang, builtIns, emptyList())
    }

    @Test fun restoringAnEditableMercyPetitionKeepsTheLegacyBookmarkReachable() {
        val library = shelves()
        val current = library.flatMap { it.items }.first { it.id == "pack/prayerbook.novenas/mercy-2" }
        val legacy = current.copy(id = "novena-2")
        val restored = library.map { shelf -> shelf.copy(items = shelf.items.filter { it.id != legacy.id }) }
        val first = upNext(restored, wednesday, emptySet(), legacy, null, emptyList()).first()
        assertTrue(first.continuing)
        assertSame(legacy, first.match.item)
    }

    private fun List<PrayerMatch>.ids() = map { it.item.favoriteKey }

    @Test fun returningToTodayPromotesTheFirstUnfinishedDayWithoutChangingTheQueue() {
        for (language in Language.entries) {
            val all = shelves(language)
            val choices = DailyChoices(all, wednesday)
            val saved = choices.available.getValue(children).item
            val santo = choices.available.getValue("pack/prayerbook.shrines/santo-nino-3").item.part!!.series
            val completed = setOf(Series.MERCY.part(1).key, santo.part(3).key)
            val pins = choices.resolve(automatic)
            fun rows(priority: String?) = upNext(all, wednesday, completed, saved, null, pins, priority)
            val usual = rows(null)
            val returned = rows(santo.part(1).key)
            assertEquals(santo.part(1), returned.first().match.item.part)
            assertEquals(language, returned.first().match.item.language)
            assertEquals(feast, returned[1].match.item.id)
            assertSame(saved, returned.single { it.match.item.id == children }.match.item)
            assertEquals(usual.map { it.match.key }.sorted(), returned.map { it.match.key }.sorted())
            assertEquals(usual, rows(santo.part(2).key))
            assertEquals(usual, rows(santo.part(3).key))
            assertEquals(usual, rows(null))
        }
    }

    @Test fun promotionKeepsAResumedMercyEditionAndDoesNotDuplicateAPinnedDay() {
        val all = shelves()
        val choices = DailyChoices(all, wednesday)
        val saved = choices.available.getValue("novena-2").item.copy(title = "Earlier edition")
        val key = Series.MERCY.part(2).key
        val done = setOf(Series.MERCY.part(1).key)
        fun offered(pins: List<String?>) = upNext(all, wednesday, done, saved, null, choices.resolve(pins), key)
            .filter { it.match.series == Series.MERCY }
        assertSame(saved, offered(automatic).single().match.item)
        assertTrue(offered(listOf("novena-2", null, null)).isEmpty())
    }

    @Test fun calendarFollowsUnchangedSlotsAndSelectionsSurviveLanguageChanges() {
        val normal = DailyChoices(shelves(), wednesday)
        assertEquals(listOf("chaplet", angelus, memorare), normal.resolve(automatic).ids())
        val chosen = normal.replace(automatic, 2, children)
        assertEquals(listOf(null, null, children), chosen)
        val easter = DailyChoices(shelves(Language.FIL), LocalDate.of(2027, 3, 28))
        val pins = easter.resolve(chosen)
        assertEquals(listOf("chaplet", regina, children), pins.ids())
        assertEquals("Para sa Aming mga Anak", pins.last().item.title)
        assertEquals(listOf(children, regina, "chaplet"),
            easter.resolve(easter.replace(chosen, 0, children)).ids())
        val fixed = easter.replace(chosen, 1, angelus)
        assertEquals(angelus, easter.resolve(fixed)[1].item.id)
    }

    @Test fun duplicateAndRetiredPinsRecoverWithoutOverwritingValidChoices() {
        val normal = DailyChoices(shelves(), wednesday)
        assertEquals(listOf(memorare, angelus, "chaplet"),
            normal.resolve(listOf(memorare, "retired", memorare)).ids())
        assertEquals(1, normal.available.values.count { it.item.favoriteKey == "novena-3" })
        assertSame(automatic, normal.replace(automatic, 0, "missing"))
    }

    @Test fun updatedPrivacyAndOnlineItemsNeverSurfaceOnToday() {
        val earlier = shelves()
        val old = earlier.flatMap { it.items }.single { it.id == angelus }
        val rows = listOf(old.copy(guide = Guide(rhythm = Rhythm.DAILY, privateReading = true)),
            old.copy(id = "link", youtube = "https://youtu.be/a1b2C3D4_-0", guide = Guide(rhythm = Rhythm.DAILY)))
        val current = earlier.map { if (it.id == "prayerbook.everyday") it.copy(items = rows) else it }
        val options = DailyChoices(current, wednesday)
        assertFalse(options.available.containsKey(angelus))
        assertFalse(options.available.containsKey("link"))
        val pins = options.resolve(listOf(angelus, "link", memorare))
        assertEquals(3, pins.size)
        assertFalse(pins.any { it.item.id == angelus || it.item.id == "link" })
        val next = upNext(current, wednesday, emptySet(), old, null, pins)
        assertEquals(listOf(feast), next.map { it.match.item.id })
    }

    @Test fun wednesdayIncludesPasiyamBeforeBaclaranAndOmitsTheHeroAndPins() {
        val all = shelves()
        val options = DailyChoices(all, wednesday)
        val pasiyam = options.available.getValue("pack/prayerbook.departed/pasiyam-1").item.part!!.series
        val rosary = options.available.getValue("rosary-glorious").item
        val days = (1..3).map { pasiyam.part(it).key }.toSet()
        val next = upNext(all, wednesday, days, rosary, rosary, options.resolve(automatic))
        assertEquals(listOf("pack/prayerbook.departed/pasiyam-4", feast), next.map { it.match.item.id })
        assertEquals(listOf(true, false), next.map { it.continuing })
        val shortcuts = options.resolve(listOf(feast, null, null))
        assertEquals(next.take(1), upNext(all, wednesday, days, null, rosary, shortcuts))
    }

    @Test fun sharedDaysAndLatestEditionEachHaveOnePlace() {
        val all = shelves()
        val date = LocalDate.of(2026, 4, 3)
        val older = DailyChoices(all, date).available.getValue(children).item.copy(title = "Saved edition")
        val rows = upNext(all, date, setOf(Series.MERCY.part(1).key), older, null, emptyList())
        assertSame(older, rows.first().match.item)
        val retired = all.map { shelf -> shelf.copy(items = shelf.items.filterNot { it.id == children }) }
        assertSame(older, upNext(retired, date, emptySet(), older, null, emptyList()).first().match.item)
        val mercy = rows.single { it.match.series == Series.MERCY }
        assertEquals(2, mercy.match.item.part!!.number)
        val completed = (1..9).map { Series.MERCY.part(it).key }.toSet()
        assertTrue(upNext(all, date, completed, null, null, emptyList()).none { it.match.series == Series.MERCY })
    }

    @Test fun aWeekdayDevotionKeepsOneSlotAmongSeveralContinuations() {
        for (language in Language.entries) {
            val all = shelves(language)
            val choices = DailyChoices(all, wednesday)
            val saved = choices.available.getValue(children).item
            val completed = setOf(Series.MERCY.part(1).key, Series.JOSEPH.part(1).key)
            val pins = choices.resolve(automatic)
            fun rows(date: LocalDate) = upNext(all, date, completed, saved, null, pins)
            val wednesdayRows = rows(wednesday)
            assertEquals(listOf(children, feast), wednesdayRows.take(2).map { it.match.item.id })
            assertEquals(listOf(true, false), wednesdayRows.take(2).map { it.continuing })
            assertEquals(rows(wednesday.minusDays(1)), wednesdayRows.filterNot { it.match.item.id == feast })
            assertEquals(setOf(Series.MERCY, Series.JOSEPH), wednesdayRows.mapNotNull { it.match.series }.toSet())
            assertEquals(1, wednesdayRows.count { it.match.item.id == feast })
            val pinned = choices.resolve(listOf(feast, null, null))
            assertTrue(upNext(all, wednesday, completed, saved, null, pinned).none { it.match.item.id == feast })
        }
    }

    @Test fun anEverydaySuggestionYieldsToTwoActivePrayers() {
        val date = wednesday.minusDays(1)
        val all = shelves()
        val item = DailyChoices(all, date).available.getValue(children).item
        val daily = item.copy(id = "daily", guide = Guide(rhythm = Rhythm.DAILY))
        val library = all + all.first().copy(id = "studio", items = listOf(daily))
        val done = setOf(Series.MERCY.part(1).key, Series.JOSEPH.part(1).key)
        val rows = upNext(library, date, done, null, null, emptyList())
        assertTrue(rows.take(2).all { it.continuing })
        assertSame(daily, rows.single { it.match.item.id == "daily" }.match.item)
    }
}
