package app.prayerbook.model

import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.core.Prayers
import prayerbook.devotions.Devotions
import prayerbook.pack.Guide
import prayerbook.pack.ReadingLayout
import prayerbook.pack.SeriesDay

class MercyJourneyTest {
    private val album = requireNotNull(Devotions.original("prayerbook.novenas"))

    @Test fun eachLanguageAndShelfPreserveTheEntirePetitionAndResponse() {
        for (language in Language.entries) {
            val days = album.items(language).filter { it.canPrayMercyJourney }
            assertEquals(9, days.size)
            for (prayer in Prayers.mercy(language).filter { it.id.startsWith("novena-") }) {
                val original = Item(prayer.id, prayer.title, language, "", 1, prayer.cues)
                val published = days.single { it.part == original.part }
                assertTrue(original.canPrayMercyJourney)
                assertEquals(original.favoriteKey, published.favoriteKey)
                assertEquals(original.mercyPetition(), published.mercyPetition())
                assertEquals(prayer.cues.map { it.text }, published.mercyPetition().paragraphs)
                assertEquals(language.pick("Divine Mercy Novena", "Nobena sa Banal na Awa"),
                    published.mercyPetition().title)
            }
        }
    }

    @Test fun aRevisedTextKeepsItsOwnHeadingAndAllParagraphs() {
        val day = album.items(Language.EN).first()
        val updated = day.copy(revision = 4, title = "Family · Petition",
            cues = listOf(day.cues.single().copy(text = "One\r\n\r\nTwo\n\nThree")))
        assertTrue(updated.canPrayMercyJourney)
        assertEquals(MercyPetition("Family · Petition", listOf("One", "Two", "Three")),
            updated.mercyPetition())
    }

    @Test fun unrelatedContentAndSpecializedReadersAreNeverRerouted() {
        val day = album.items(Language.FIL).first()
        for (item in listOf(
            day.copy(id = "pack/other.family/mercy-1"),
            day.copy(id = "pack/prayerbook.novenas/joseph-1"),
            day.copy(id = "chaplet"),
            day.copy(cues = emptyList()),
            day.copy(media = "file:///prayer.m4a"),
            day.copy(youtube = "video"),
            day.copy(guide = Guide(privateReading = true)),
            day.copy(guide = Guide(layout = ReadingLayout.STEPS)),
            day.copy(guide = Guide(day = SeriesDay("mercy", "Mercy", "Awa", 1, 9)))
        )) assertFalse(item.id, item.canPrayMercyJourney)
    }
}
