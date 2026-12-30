package app.prayerbook.ui

import androidx.compose.runtime.Composable
import app.prayerbook.model.*
import prayerbook.core.BookletId
import prayerbook.core.BookletSpec

@Composable
internal fun DepartedShelfRoute(actions: Actions, shelf: Shelf, stars: Set<String>) {
    val places = actions.model.rememberPlaces(listOf(shelf))
    DepartedCollection(actions, shelf, stars, places,
        open = { actions.openDeparted(shelf, it) }, openItem = actions::open)
}

internal fun Actions.openDeparted(shelf: Shelf, id: BookletId) {
    val spec = BookletSpec(id)
    openBooklet(spec, shelf.sourceFor(spec))
}
