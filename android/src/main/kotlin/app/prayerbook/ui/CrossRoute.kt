package app.prayerbook.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import app.prayerbook.model.*
import prayerbook.core.BookletId
import prayerbook.core.BookletSpec

/** Leave mixed Studio albums on the standard shelf, where all additions remain reachable. */
internal fun Actions.openCollection(shelf: Shelf) {
    if (shelf.id == STATIONS && shelf.items.size == Series.STATIONS.length) {
        StationOrder.from(shelf.items)?.let { return openWay(it) }
    }
    model.to(Page.Album(shelf.id))
}

/** An individual station from a favorite, search, or Today opens at that station. */
internal fun Actions.openStation(item: Item): Boolean {
    val shelf = model.shelves.value.find { it.id == STATIONS } ?: return false
    val way = StationOrder.from(shelf.items) ?: return false
    if (item.revision != way.source.revision || item.language != way.source.language) return false
    openWay(way, requested = item.part?.number)
    return true
}

private fun Actions.openWay(way: StationOrder, requested: Int? = null) {
    val spec = BookletSpec(BookletId.WAY)
    val store = model.booklets
    if (store.previous(spec) == null) {
        way.legacy(model.reading)?.let { store.update(spec, it) }
    }
    // A direct link to the current station already expresses the intent to resume.
    val same = requested?.let(way::mark)?.takeIf { it == store.previous(spec) }
    openBooklet(spec, way.source, same, way, requested)
}

@Composable
internal fun CrossRoute(actions: Actions, shelf: Shelf, shelves: List<Shelf>, stars: Set<String>) {
    val library = remember(shelves) { CrossLibrary(shelves) }
    val places = actions.model.rememberPlaces(shelves).filter { it.id.isCross }
    fun open(id: BookletId) {
        val item = library.rows[id] ?: return
        when (id) {
            BookletId.WAY -> actions.openWay(requireNotNull(library.way))
            else -> actions.openBooklet(BookletSpec(id), item)
        }
    }
    CrossCollection(actions, shelf, stars, library.rows, library.extras, places, ::open)
}
