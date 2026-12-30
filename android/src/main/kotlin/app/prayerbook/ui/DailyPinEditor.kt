package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.DAILY_PIN_COUNT
import app.prayerbook.design.*
import app.prayerbook.model.*

/** Keep edits local to the sheet. Dismissing the sheet leaves the old row intact. */
@Composable
internal fun DailyPinEditor(
    choices: DailyChoices,
    pins: List<String?>,
    dismiss: () -> Unit,
    save: (List<String?>) -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf(pins) }
    var position by rememberSaveable { mutableIntStateOf(-1) }
    val visible = remember(choices, draft) { choices.resolve(draft) }
    OptionsSheet(onDismissRequest = dismiss) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding()) {
            val picking = position in visible.indices
            Row(Modifier.fillMaxWidth().padding(start = if (picking) Space.small else Space.edge, end = Space.gap),
                verticalAlignment = Alignment.CenterVertically) {
                if (picking) RoundAction(R.drawable.ic_arrow_left, words("Back", "Bumalik"), tonal = false) {
                    position = -1
                }
                Text(if (picking) words("Choose a prayer", "Pumili ng dasal")
                    else words("My daily prayers", "Aking mga dasal"),
                    Modifier.weight(1f).semantics { heading() }, style = Type.section)
                if (!picking) TextButton(onClick = { save(draft) }) {
                    Text(words("Save", "I-save"), style = Type.action)
                }
            }
            if (picking) {
                PinPicker(choices, visible, position) { choice ->
                    draft = choices.replace(draft, position, choice)
                    position = -1
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = Space.section)) {
                    item {
                        Text(words("Choose a prayer to replace it. Choosing another shortcut swaps their places.",
                            "Pumili ng dasal na papalitan. Kung nakaayos na rito ang ipapalit, magpapalitan sila ng puwesto."),
                            Modifier.padding(horizontal = Space.edge, vertical = Space.gap),
                            style = Type.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    itemsIndexed(visible, key = { _, entry -> entry.item.favoriteKey }) { i, (shelf, item) ->
                        Box(Modifier.animateItem()) {
                            Line(item.title, item.subtitle, leading = { Thumbnail(shelf) },
                                trailing = {
                                    Symbol(R.drawable.ic_edit_pins, 20.dp, MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(Space.gap))
                                }, segment = segmentShape(i, visible.size)) { position = i }
                        }
                    }
                    item {
                        TextButton(
                            onClick = { draft = List(DAILY_PIN_COUNT) { null } },
                            enabled = draft.any { it != null },
                            modifier = Modifier.padding(start = Space.gap, top = Space.small),
                        ) {
                            Symbol(R.drawable.ic_refresh_cw, 18.dp)
                            Spacer(Modifier.width(Space.small))
                            Text(words("Restore defaults", "Ibalik ang mga orihinal"), style = Type.label)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinPicker(
    choices: DailyChoices,
    visible: List<PrayerMatch>,
    position: Int,
    select: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val list = rememberLazyListState()
    val focus = LocalFocusManager.current
    val available = remember(choices) { choices.available.values.map { it.item } }
    val matches = remember(available, query) { searchPrayers(available, query) }
    OutlinedTextField(
        value = query,
        onValueChange = { query = it; list.requestScrollToItem(0) },
        modifier = Modifier.fillMaxWidth().padding(horizontal = Space.edge, vertical = Space.gap),
        shape = Space.corner,
        leadingIcon = { Symbol(R.drawable.ic_search) },
        placeholder = { Text(words("Search prayers", "Maghanap ng dasal")) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
    )
    LazyColumn(state = list, contentPadding = PaddingValues(bottom = Space.section)) {
        if (matches.isEmpty()) item {
            Text(words("No matching prayers", "Walang nakitang dasal"), Modifier.padding(Space.edge), style = Type.body)
        }
        itemsIndexed(matches, key = { _, item -> item.favoriteKey }) { index, item ->
            val id = item.favoriteKey
            val current = visible.indexOfFirst { it.item.favoriteKey == id }
            val summary = when (current) {
                position -> words("Selected", "Napili")
                -1 -> item.subtitle
                else -> words("Swap with prayer ${current + 1}", "Ipagpalit sa dasal ${current + 1}")
            }
            Line(item.title, summary, leading = { Thumbnail(choices.available.getValue(id).shelf) },
                segment = segmentShape(index, matches.size)) {
                focus.clearFocus()
                select(id)
            }
        }
    }
}
