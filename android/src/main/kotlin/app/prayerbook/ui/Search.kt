package app.prayerbook.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import app.prayerbook.R
import app.prayerbook.data.PersonalItem
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.DepartedBooklets
import prayerbook.core.BookletId
import prayerbook.core.BookletSpec
import prayerbook.core.CrossBooklets

@Composable
fun Search(actions: Actions, shelves: List<Shelf>, stars: Set<String>, items: List<PersonalItem>) {
    var query by rememberSaveable { mutableStateOf("") }
    val language = LocalLanguage.current
    val results = rememberLazyListState()
    val input = remember { FocusRequester() }
    val focus = LocalFocusManager.current
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(input) { if (query.isEmpty()) input.requestFocus() }
    val catalog = remember(shelves) {
        buildMap<String, Shelf> {
            for (shelf in shelves) for (item in shelf.items) putIfAbsent(item.favoriteKey, shelf)
        }
    }
    val prayers = remember(shelves, items, language) {
        shelves.flatMap { it.items } + items.map { it.item(language) }
    }
    val matches = remember(prayers, query) { groupedSearch(prayers, query) }
    val departed = shelves.find { it.id == DEPARTED }
    val booklets = remember(query) { findBooklets(query) }
    val cross = remember(shelves) { CrossLibrary(shelves) }
    val hour = cross.findHour(query)
    fun change(value: String) {
        query = value
        expanded = null
        // A keyed list otherwise anchors the old first row and hides higher-ranked matches.
        results.requestScrollToItem(0)
    }
    Column(Modifier.navigationBarsPadding().imePadding()) {
        Header(words("Search", "Maghanap"), actions.model::back)
        OutlinedTextField(query, ::change, Modifier.padding(horizontal = Space.edge).fillMaxWidth().focusRequester(input),
            singleLine = true, shape = Space.corner, leadingIcon = { Symbol(R.drawable.ic_search) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
            trailingIcon = if (query.isEmpty()) null else {
                { RoundAction(R.drawable.ic_x, words("Clear search", "Burahin ang paghahanap"), false) {
                    change("")
                    input.requestFocus()
                } }
            },
            placeholder = { Text(words("Title or words of a prayer", "Pamagat o mga salita sa dasal")) })
        Spacer(Modifier.height(Space.row))
        LazyColumn(state = results, contentPadding = PaddingValues(bottom = Space.edge)) {
            if (matches.isEmpty() && hour == null && (booklets.isEmpty() || departed == null)) item {
                Text(words("Try a shorter title or a few words of the prayer.",
                    "Subukan ang mas maikling pamagat o ilang salita ng dasal."),
                    Modifier.padding(Space.edge), style = Type.body)
            }
            if (hour != null) item {
                Line(CrossBooklets.title(BookletId.HOLY_HOUR, language), crossTitle(), R.drawable.ic_pace_clock,
                    segment = Space.corner) {
                    focus.clearFocus()
                    actions.openBooklet(BookletSpec(BookletId.HOLY_HOUR), hour)
                }
            }
            if (departed != null) itemsIndexed(booklets) { index, id ->
                Line(DepartedBooklets.title(id, language), departed.title, R.drawable.ic_departed,
                    segment = segmentShape(index, booklets.size)) {
                    focus.clearFocus()
                    actions.openDeparted(departed, id)
                }
            }
            matches.forEachIndexed { index, hit ->
                val open = hit.key == expanded
                item(key = hit.key) {
                    val segment = segmentShape(index == 0, index == matches.lastIndex && !open)
                    when (hit) {
                        is SearchResult.Prayer -> ItemLine(actions, hit.item, stars, hit.item.subtitle,
                            segment, catalog[hit.item.favoriteKey]) {
                            if (hit.item.guide?.privateReading == true) {
                                focus.clearFocus()
                                change("")
                            }
                            actions.open(hit.item)
                        }
                        is SearchResult.Sequence -> SequenceResult(
                            hit, catalog[hit.days.first().favoriteKey], actions, segment, open
                        ) {
                            focus.clearFocus()
                            expanded = if (open) null else hit.key
                        }
                    }
                }
                if (open && hit is SearchResult.Sequence) {
                    val next = hit.next(actions.model.prayed, actions.model.reading.stationIn(hit.days))?.part?.number
                    itemsIndexed(hit.days, key = { _, day -> "expanded/" + day.favoriteKey }) { i, day ->
                        Box(Modifier.animateItem()) {
                            SeriesDayRow(actions, day, requireNotNull(day.part), stars, next,
                                segmentShape(false, i == hit.days.lastIndex && index == matches.lastIndex))
                        }
                    }
                }
            }
        }
    }
}

/** Tapping the title resumes the sequence. The separate button discloses each available day. */
@Composable
private fun SequenceResult(
    hit: SearchResult.Sequence,
    shelf: Shelf?,
    actions: Actions,
    segment: RoundedCornerShape,
    expanded: Boolean,
    toggle: () -> Unit,
) {
    val series = hit.series
    val reading = actions.model.reading
    val days = remember(shelf, series) { shelf?.novenaDays(series).orEmpty() }
    val next = if (days.isEmpty()) hit.next(actions.model.prayed, reading.stationIn(hit.days))
        else days.suggestedDay(days.novenaPlaces(actions.model.booklets.all()), actions.model.prayed)
    val detail = next?.part?.positionLabel(LocalLanguage.current) ?: words("Completed", "Natapos na")
    val name = series.displayName()
    Line(name, detail, segment = segment,
        leading = if (shelf == null) null else ({ Thumbnail(shelf) }),
        trailing = {
            val angle by animateFloatAsState(if (expanded) -90f else 90f,
                MaterialTheme.motionScheme.fastSpatialSpec(), label = "series disclosure")
            val label = if (expanded) words("Collapse $name", "Isara ang $name")
                else words("Show all of $name", "Ipakita ang lahat sa $name")
            val status = if (expanded) words("Expanded", "Bukas") else words("Collapsed", "Sarado")
            IconButton(onClick = toggle, modifier = Modifier.size(Space.touch).semantics { stateDescription = status }) {
                Box(Modifier.rotate(angle)) { Symbol(R.drawable.ic_chevron_right, label = label) }
            }
        }) {
        if (series == Series.STATIONS && shelf != null) actions.openCollection(shelf)
        else if (days.isNotEmpty() && shelf != null) actions.model.to(Page.Album(shelf.id, series))
        else if (next == null) toggle() else actions.open(next)
    }
}
