package app.prayerbook.model

import prayerbook.core.Language

/** A favorite is a reference into the current edition. Personal imports have no album. */
internal data class LibraryFavorite(val item: Item, val shelf: Shelf?)

internal fun libraryFavorites(
    shelves: List<Shelf>,
    personal: List<Item>,
    stars: Set<String>,
    language: Language,
    alphabetical: Boolean,
): List<LibraryFavorite> {
    if (stars.isEmpty()) return emptyList()
    val unique = linkedMapOf<String, LibraryFavorite>()
    fun include(item: Item, shelf: Shelf?) {
        if (item.guide?.privateReading == true) return
        val key = item.favoriteKey
        if (key in stars) unique.putIfAbsent(key, LibraryFavorite(item, shelf))
    }
    shelves.forEach { shelf -> shelf.items.forEach { include(it, shelf) } }
    personal.forEach { include(it, null) }
    val favorites = unique.values.toList()
    return if (alphabetical) favorites.sortedWith(compareBy(prayerTitleOrder(language)) { it.item.title })
    else favorites
}
