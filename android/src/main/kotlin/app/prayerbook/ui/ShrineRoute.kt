package app.prayerbook.ui

import androidx.compose.runtime.*
import app.prayerbook.model.*
import prayerbook.core.BookletId

@Composable
internal fun ShrineRoute(actions: Actions, shelf: Shelf, shelves: List<Shelf>, stars: Set<String>) {
    val library = remember(shelf, shelves) { ShrineLibrary(shelf, shelves) }
    val model = actions.model
    val places = model.rememberPlaces(shelves).filter { it.id.isShrine }
    fun open(id: BookletId) {
        val item = library.rows[id] ?: return
        val series = item.part?.series
        if (series != null) model.to(Page.Album(item.albumId, series)) else actions.open(item)
    }
    ShrineCollection(actions, shelf, stars, library.rows, library.litanies, library.extras, places, ::open)
}

@Composable
internal fun NovenaRoute(actions: Actions, days: List<Item>, stars: Set<String>) {
    val model = actions.model
    val marks = model.booklets.all()
    val saved = remember(days, marks) { days.novenaPlaces(marks) }
    val pending = days.suggestedDay(saved, model.prayed)
    // A previous preview must never override a newly saved place on the next visit.
    var selectedId by remember(pending.id) { mutableStateOf(pending.id) }
    val selected = days.find { it.id == selectedId } ?: pending
    val mark = saved[requireNotNull(selected.part).number]
    NovenaChooser(actions, days, selected, stars, saved.keys, change = { selectedId = it.id },
        back = model::back, begin = {
            if (mark == null) actions.open(selected) else actions.openBooklet(mark.spec, selected, mark)
        })
}
