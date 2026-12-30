package app.prayerbook.model

import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import app.prayerbook.data.decode
import app.prayerbook.data.encode
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language
import prayerbook.pack.Guide

class LibraryFavoritesTest {
    @Test fun sortChoiceDefaultsToCollectionOrderAndPersists() {
        val old = emptyPreferences().decode()
        assertFalse(old.alphabeticalFavorites)
        val store = mutablePreferencesOf()
        store.encode(old.copy(alphabeticalFavorites = true))
        assertTrue(store.decode().alphabeticalFavorites)
        store.encode(old)
        assertFalse(store.decode().alphabeticalFavorites)
    }

    @Test fun onlyDistinctNonprivateReferencesFollowTheCurrentLanguage() {
        val stars = setOf("novena-2", "pack/prayerbook.confession/examination", "retired", "personal-a")
        for (language in Language.entries) {
            val shelves = projectShelves(language, emptyMap(), emptyList())
            val novena = shelves.first { it.id == "prayerbook.novenas" }
            val duplicate = novena.items.single { it.favoriteKey == "novena-2" }
            val other = Item("personal-a", "A song", language, "My library", 0)
            val favorites = libraryFavorites(shelves + novena, listOf(other), stars, language, alphabetical = false)
            assertEquals(listOf(duplicate, other), favorites.map { it.item })
            assertEquals(novena, favorites.first().shelf)
            assertNull(favorites.last().shelf)
            assertTrue(libraryFavorites(shelves,
                listOf(other.copy(guide = Guide(privateReading = true))), setOf(other.id), language, true).isEmpty())
        }
    }

    @Test fun switchingSortNeverChangesTheStoredKeys() {
        val personal = listOf("Voice 12", "Ave", "Voice 3").map { name ->
            Item("personal-$name", name, Language.EN, "", 0)
        }
        val stars = personal.map { it.id }.toSet()
        fun order(sorted: Boolean) = libraryFavorites(emptyList(), personal, stars, Language.EN, sorted).map { it.item.title }
        assertEquals(listOf("Ave", "Voice 3", "Voice 12"), order(true))
        assertEquals(personal.map { it.title }, order(false))
    }
}
