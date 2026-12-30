package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import app.prayerbook.model.Collection
import prayerbook.core.Language

private enum class BrowseView(val en: String, val fil: String, val width: Float) {
    COLLECTIONS("Collections", "Koleksiyon", 1.09f),
    OCCASIONS("Occasions", "Okasyon", 1.04f),
    ALL("All prayers", "Lahat", 1f),
}

@Composable
fun Collections(actions: Actions, shelves: List<Shelf>, stars: Set<String>) {
    var view by rememberSaveable { mutableStateOf(BrowseView.COLLECTIONS) }
    // Hold each position outside the transition. Switching views and opening a prayer both keep it.
    val albums = rememberLazyGridState()
    val occasions = rememberLazyListState()
    val all = rememberLazyListState()
    var alphabet by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeading(words("Prayers", "Mga dasal"),
            Modifier.padding(horizontal = Space.edge).padding(bottom = Space.row)) {
            if (view == BrowseView.ALL) {
                val label = words("Jump to a letter", "Pumili ng titik")
                FilledTonalButton(onClick = { alphabet = true }, modifier = Modifier.heightIn(min = Space.touch),
                    contentPadding = PaddingValues(horizontal = Space.row)) {
                    Text("A–Z", Modifier.clearAndSetSemantics { contentDescription = label }, style = Type.action)
                }
            }
            SearchButton(actions)
        }
        BrowseSelector(view) { view = it }
        MotionContent(view, Modifier.weight(1f).fillMaxWidth(), label = "browse prayers",
            transitionSpec = { screenChange(back = targetState < initialState, player = false) }) { current ->
            when (current) {
                BrowseView.COLLECTIONS -> AlbumGrid(shelves, albums, actions::openCollection)
                BrowseView.OCCASIONS -> OccasionChoices(shelves, occasions) {
                    actions.model.to(Page.Occasions(it))
                }
                BrowseView.ALL -> AllPrayers(actions, shelves, stars, all, alphabet) { alphabet = false }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BrowseSelector(view: BrowseView, select: (BrowseView) -> Unit) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.row)) {
        val available = maxWidth / LocalDensity.current.fontScale
        if (available < 260.dp) {
            // At large type, leave room to read the results and show all three full labels on request.
            var open by rememberSaveable { mutableStateOf(false) }
            FilledTonalButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth().heightIn(min = Space.touch)) {
                Symbol(R.drawable.ic_list)
                Spacer(Modifier.width(Space.small))
                Text(words(view.en, view.fil), style = Type.action)
            }
            if (open) OptionsSheet(onDismissRequest = { open = false }) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(Space.edge)) {
                    ChoiceGrid(BrowseView.entries, 140.dp, view, { words(it.en, it.fil) }) {
                        select(it)
                        open = false
                    }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(Space.hair)) {
                for (option in BrowseView.entries) {
                    val active = option == view
                    ToggleButton(
                        checked = active, onCheckedChange = { select(option) },
                        modifier = Modifier.weight(option.width).heightIn(min = Space.touch).semantics {
                            selected = active
                            role = Role.Tab
                        },
                        shapes = when (option) {
                            BrowseView.COLLECTIONS -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            BrowseView.OCCASIONS -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            BrowseView.ALL -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        },
                        colors = ToggleButtonDefaults.colors(
                            containerColor = colors.surfaceContainer, contentColor = colors.onSurfaceVariant,
                            checkedContainerColor = colors.primary, checkedContentColor = colors.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = Space.hair, vertical = Space.small)
                    ) {
                        if (active && available >= 314.dp) {
                            Symbol(R.drawable.ic_check, 17.dp)
                            Spacer(Modifier.width(Space.hair))
                        }
                        Text(words(option.en, option.fil), style = if (active) Type.action else Type.label)
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumGrid(shelves: List<Shelf>, state: LazyGridState, open: (Shelf) -> Unit) {
    val minSize = if (LocalDensity.current.fontScale > 1.3f) 230.dp else 130.dp
    LazyVerticalGrid(
        state = state, columns = GridCells.Adaptive(minSize), modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Space.edge, end = Space.edge, bottom = Space.section),
        verticalArrangement = Arrangement.spacedBy(Space.edge),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(shelves, key = { it.id }) { shelf ->
            Box(Modifier.animateItem()) { AlbumTile(shelf) { open(shelf) } }
        }
    }
}

@Composable
internal fun AlbumCover(shelf: Shelf, modifier: Modifier) {
    if (shelf.cover != null) Artwork(shelf.art, modifier, shelf.cover, BiasAlignment(.53f, -.58f))
    else AlbumPrint(shelf.seal, modifier)
}

@Composable
private fun AlbumTile(shelf: Shelf, open: () -> Unit) {
    // Reserve more space for the longer Filipino captions without truncating them.
    val aspect = if (LocalLanguage.current == Language.FIL) 1.6f else 1.38f
    Column(Modifier.fillMaxWidth().press(open)) {
        AlbumCover(shelf, Modifier.fillMaxWidth().aspectRatio(aspect)
            .sharedArtwork("album/${shelf.id}").clip(Space.corner))
        val cross = shelf.id == EUCHARIST && shelf.items.any { it.eucharisticPrayer() != null }
        Text(if (cross) crossTitle() else shelf.title, style = Type.strong, modifier = Modifier.padding(top = Space.small))
        val detail = if (cross) words("Stations, Mass and prayer", "Krus, Misa at panalangin") else countLabel(shelf)
        Text(detail, Modifier.padding(top = 2.dp), style = Type.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun countLabel(shelf: Shelf): String {
    val count = shelf.items.size
    return when (shelf.id) {
        Collection.ROSARY.name -> words("$count sets of mysteries", "$count na hanay ng misteryo")
        "prayerbook.stations" -> words("$count stations", "$count na istasyon")
        else -> {
            val mixed = shelf.items.any { it.youtube != null || it.video || (it.cues.isEmpty() && it.media != null) }
            if (mixed) words(if (count == 1) "1 item" else "$count items", "$count na nilalaman")
            else words(if (count == 1) "1 prayer" else "$count prayers", "$count na dasal")
        }
    }
}
