package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.prayerbook.design.*
import app.prayerbook.model.*

@Composable
internal fun AllPrayers(
    actions: Actions,
    shelves: List<Shelf>,
    stars: Set<String>,
    state: LazyListState,
    alphabet: Boolean,
    dismiss: () -> Unit,
) {
    val language = LocalLanguage.current
    val sections = remember(shelves, language) { prayerIndex(shelves, language) }
    if (alphabet) {
        val positions = remember(sections) { letterPositions(sections) }
        val current = remember(positions, state) {
            positions.entries.lastOrNull { it.value <= state.firstVisibleItemIndex }?.key
        }
        OptionsSheet(onDismissRequest = dismiss) {
            Section(words("Jump to a letter", "Pumili ng titik"))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(60.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)),
                modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                contentPadding = PaddingValues(start = Space.edge, end = Space.edge, bottom = Space.section),
                horizontalArrangement = Arrangement.spacedBy(Space.small),
                verticalArrangement = Arrangement.spacedBy(Space.small),
            ) {
                items(positions.keys.toList(), key = { it }) { letter ->
                    Choice(letter, current == letter, Modifier.fillMaxWidth()) {
                        state.requestScrollToItem(positions.getValue(letter))
                        dismiss()
                    }
                }
            }
        }
    }
    LazyColumn(state = state, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Space.section)) {
        sections.forEach { (initial, matches) ->
            item(key = "heading:$initial", contentType = "initial") {
                Text(initial, Modifier.padding(horizontal = Space.edge, vertical = Space.gap).semantics { heading() },
                    style = Type.section, color = MaterialTheme.colorScheme.primary)
            }
            items(matches, key = { it.key }) { entry ->
                when (entry) {
                    is IndexEntry.Prayer -> ItemLine(actions, entry.item, stars, entry.shelf.title, shelf = entry.shelf)
                    is IndexEntry.Booklet -> Line(entry.title, entry.shelf.title, leading = { Thumbnail(entry.shelf) }) {
                        actions.openBooklet(entry.spec, entry.source)
                    }
                }
                HorizontalDivider(Modifier.padding(horizontal = Space.edge))
            }
        }
    }
}
