package app.prayerbook.ui

import androidx.compose.runtime.*
import app.prayerbook.design.words
import app.prayerbook.model.*

@Composable
internal fun StationControls(
    actions: Actions, item: Item, sequence: List<Item>, more: (() -> Unit)?,
    onFinish: () -> Unit,
    previousPage: (() -> Unit)? = null, nextPage: (() -> Unit)? = null,
) {
    val model = actions.model
    if (sequence.isEmpty()) return
    val current = sequence.indexOfFirst { it.id == item.id }
    if (current < 0) return
    val previous = sequence.getOrNull(current - 1)
    val next = sequence.getOrNull(current + 1)
    val last = nextPage == null && next == null
    ReaderActions(
        label = when {
            last -> words("Finish", "Tapos")
            nextPage != null -> words("Next", "Susunod")
            else -> words("Next station", "Susunod na estasyon")
        },
        more = more,
        previous = previousPage ?: previous?.let { target -> { actions.goToPart(item, target) } },
        finish = last, paired = true
    ) {
        if (nextPage != null) nextPage()
        else if (next != null) actions.goToPart(item, next)
        else onFinish()
    }
}

@Composable
internal fun seriesEdition(model: PrayerModel, item: Item, series: Series, shelves: List<Shelf>): List<Item> {
    val albumId = item.id.removePrefix("pack/").substringBefore('/')
    val current = shelves.find { it.id == albumId }?.items?.takeIf {
        it.firstOrNull()?.let { first -> first.language == item.language && first.revision == item.revision } == true
    }
    val sequence by produceState(current.orEmpty(), current, albumId, item.revision, item.language) {
        value = current ?: model.edition(albumId, item.revision, item.language)
    }
    return remember(sequence, series) {
        sequence.filter { it.part?.series == series }.sortedBy { it.part?.number }
    }
}

internal fun Actions.goToPart(item: Item, target: Item) {
    if (model.stack.lastOrNull() != Page.Reader(item) || item == target) return
    controller?.pause()
    model.reading.onOpen(target)
    model.stack[model.stack.lastIndex] = Page.Reader(target)
}
