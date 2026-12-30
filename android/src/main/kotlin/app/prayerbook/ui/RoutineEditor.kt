package app.prayerbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import app.prayerbook.model.Collection
import prayerbook.core.Language

@Composable
internal fun RoutineConfirmation(
    prompt: String, label: String, cancel: () -> Unit, detail: (@Composable () -> Unit)? = null, confirm: () -> Unit,
) {
    AlertDialog(onDismissRequest = cancel,
        title = { Text(prompt, Modifier.verticalScroll(rememberScrollState()), style = Type.section) },
        text = detail,
        confirmButton = { TextButton(onClick = confirm) { Text(label) } },
        dismissButton = { Cancel(cancel) })
}

@Composable
private fun EditSheet(
    dirty: Boolean, dismiss: () -> Unit, content: @Composable ColumnScope.(close: () -> Unit) -> Unit,
) {
    var discard by rememberSaveable { mutableStateOf(false) }
    fun canDismiss(): Boolean {
        if (dirty) discard = true
        return !dirty
    }
    val close = { if (canDismiss()) dismiss() }
    OptionsSheet(onDismissRequest = close, confirmDismiss = ::canDismiss) { content(close) }
    if (discard) RoutineConfirmation(
        words("Discard changes?", "Lumabas nang hindi sine-save ang mga pagbabago?"),
        words("Discard", "Huwag i-save"), cancel = { discard = false }, confirm = dismiss)
}

@Composable
internal fun RoutineSort(views: List<RoutineView>, dismiss: () -> Unit, save: (List<String>) -> Unit) {
    val byId = views.associateBy { it.routine.id }
    val initial = views.map { it.routine.id }
    var ids by rememberSaveable { mutableStateOf(initial) }
    EditSheet(ids != initial, dismiss) { close ->
        EditHeader(words("Reorder routines", "Ayusin ang mga debosyon"), close, true) { save(ids) }
        LazyColumn(Modifier.navigationBarsPadding(), contentPadding = PaddingValues(bottom = Space.section)) {
            item {
                Text(words("Today suggests the first routine for each time of day.",
                    "Ang unang debosyon para sa bawat oras ang imumungkahi sa Ngayon."),
                    Modifier.padding(horizontal = Space.edge, vertical = Space.gap),
                    style = Type.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            itemsIndexed(ids, key = { _, id -> id }) { i, id ->
                val view = byId[id] ?: return@itemsIndexed
                OrderedRow(view.routine.title(LocalLanguage.current), ids, i, Modifier.animateItem(), { ids = it })
            }
        }
    }
}

@Composable
internal fun RoutineEditor(view: RoutineView?, choices: Map<String, Item>, dismiss: () -> Unit, save: (Routine) -> Unit) {
    val original = view?.routine
    val language = LocalLanguage.current
    val initialName = original?.title(language).orEmpty()
    val initialMoment = original?.moment ?: RoutineMoment.MORNING
    var name by rememberSaveable { mutableStateOf(initialName) }
    var moment by rememberSaveable { mutableStateOf(initialMoment) }
    var ids by rememberSaveable { mutableStateOf(original?.ids.orEmpty()) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    val nameValid = name.isNotBlank() && name.trim().length <= Routine.NAME_LIMIT
    val valid = nameValid && ids.isNotEmpty() && ids.all { it in choices }
    val sequenceChanged = ids != original?.ids.orEmpty()
    val dirty = sequenceChanged || name.trim() != initialName || moment != initialMoment
    val submit = {
        // Leave the translated built-in name intact when only the order or moment changes.
        val storedName = if (original != null && name.trim() == initialName) original.name else name.trim()
        save(Routine(original?.id.orEmpty(), storedName, moment, ids))
    }
    val title = if (view == null) words("New routine", "Bagong debosyon")
        else words("Edit routine", "Baguhin ang debosyon")
    val order = rememberLazyListState()
    EditSheet(dirty, dismiss) { close ->
        Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding()) {
            if (picking) {
                BackHandler { picking = false }
                EditHeader(words("Add a prayer", "Magdagdag ng dasal"), { picking = false })
                PrayerPicker(choices, ids) { id ->
                    ids = ids + id
                    order.requestScrollToItem(ids.size)
                    picking = false
                }
            } else {
                EditHeader(title, close, valid) {
                    if (view?.hasBookmark == true && sequenceChanged) confirm = true else submit()
                }
                LazyColumn(state = order, contentPadding = PaddingValues(bottom = Space.section)) {
                    item {
                        Column(Modifier.padding(horizontal = Space.edge, vertical = Space.gap),
                            verticalArrangement = Arrangement.spacedBy(Space.gap)) {
                            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), singleLine = true,
                                label = { Text(words("Routine name", "Pangalan ng debosyon")) },
                                isError = name.isNotEmpty() && !nameValid, shape = Space.corner)
                            if (name.trim().length > Routine.NAME_LIMIT) Text(words(
                                "Use up to ${Routine.NAME_LIMIT} characters.", "Hanggang ${Routine.NAME_LIMIT} karakter lamang."),
                                style = Type.detail, color = MaterialTheme.colorScheme.error)
                            Text(words("Time of day", "Oras"), style = Type.strong)
                            ChoiceGrid(RoutineMoment.entries, 108.dp, moment, { option ->
                                when (option) {
                                    RoutineMoment.MORNING -> words("Morning", "Umaga")
                                    RoutineMoment.MERCY -> words("3 PM", "Alas tres")
                                    RoutineMoment.EVENING -> words("Evening", "Gabi")
                                }
                            }) { moment = it }
                            Text(words("Prayer order", "Pagkakasunod ng mga dasal"), style = Type.strong)
                            if (ids.isEmpty()) Text(words("Add at least one prayer.", "Magdagdag ng kahit isang dasal."),
                                style = Type.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    itemsIndexed(ids, key = { _, id -> id }) { i, id ->
                        val prayer = choices[id]
                        val label = if (prayer == null) words("Unavailable prayer", "Hindi magamit na dasal")
                            else routinePrayerName(id, prayer)
                        OrderedRow(label, ids, i, Modifier.animateItem(), { ids = it }) { ids = ids - id }
                    }
                    item {
                        if (choices.keys.any { it !in ids }) {
                            TextButton(onClick = { picking = true }, modifier = Modifier.padding(start = Space.gap, top = Space.small)) {
                                Symbol(R.drawable.ic_pace_plus)
                                Spacer(Modifier.width(Space.small))
                                Text(words("Add a prayer", "Magdagdag ng dasal"), style = Type.action)
                            }
                        }
                        if (ids.any { it !in choices }) {
                            Text(words("Remove unavailable prayers to save.", "Alisin ang mga dasal na hindi magamit para ma-save."),
                                Modifier.padding(Space.edge), style = Type.detail, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
    if (confirm) RoutineConfirmation(
        words("Changing the prayers will clear your place. Save changes?",
            "Mawawala ang tanda ng huli mong binasa sa debosyon. I-save ang mga pagbabago?"),
        words("Save changes", "I-save"), { confirm = false }) {
        confirm = false
        if (valid) submit()
    }
}

@Composable
private fun EditHeader(title: String, back: () -> Unit, enabled: Boolean = false, save: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.small), verticalAlignment = Alignment.CenterVertically) {
        RoundAction(R.drawable.ic_arrow_left, words("Back", "Bumalik"), tonal = false, action = back)
        Text(title, Modifier.weight(1f).semantics { heading() }, style = if (enlargedText) Type.strong else Type.section)
        if (save != null) TextButton(onClick = save, enabled = enabled) { Text(words("Save", "I-save"), style = Type.action) }
    }
}

internal fun routinePrayerName(id: String, item: Item) =
    if (id == DAILY_ROSARY) Collection.ROSARY.title(item.language) else item.title

@Composable
private fun PrayerPicker(choices: Map<String, Item>, selected: List<String>, choose: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val list = rememberLazyListState()
    val focus = LocalFocusManager.current
    // The rotating Rosary and today's fixed mystery share the same catalog item. Assign
    // the rotating choice its own identity before search deduplicates the results.
    val available = remember(choices, selected) {
        choices.filterKeys { it !in selected }.map { (id, item) ->
            if (id == DAILY_ROSARY) item.copy(id = id, title = Collection.ROSARY.title(item.language),
                alternateTitle = Collection.ROSARY.title(if (item.language == Language.EN) Language.FIL else Language.EN)) else item
        }
    }
    val matches = remember(available, query) { searchPrayers(available, query) }
    OutlinedTextField(query, { query = it; list.requestScrollToItem(0) },
        modifier = Modifier.fillMaxWidth().padding(horizontal = Space.edge, vertical = Space.gap),
        singleLine = true, shape = Space.corner,
        leadingIcon = { Symbol(R.drawable.ic_search) },
        placeholder = { Text(words("Search prayers", "Maghanap ng dasal")) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }))
    LazyColumn(state = list, contentPadding = PaddingValues(bottom = Space.section)) {
        if (matches.isEmpty()) item {
            Text(words("No matching prayers", "Walang nakitang dasal"), Modifier.padding(Space.edge), style = Type.body)
        }
        itemsIndexed(matches, key = { _, item -> item.id }) { index, item ->
            val subtitle = if (item.id == DAILY_ROSARY) words("Today's mysteries", "Mga misteryo ngayon") else item.subtitle
            Line(item.title, subtitle,
                trailing = {
                    Symbol(R.drawable.ic_pace_plus, 20.dp, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(Space.gap))
                }, segment = segmentShape(index, matches.size)) {
                focus.clearFocus()
                choose(item.id)
            }
        }
    }
}

/** Buttons keep every operation available to TalkBack and keyboard users. */
@Composable
private fun OrderedRow(
    title: String, ids: List<String>, index: Int, modifier: Modifier,
    move: (List<String>) -> Unit, remove: (() -> Unit)? = null,
) {
    val label = "${index + 1}. $title"
    val row = modifier.fillMaxWidth().padding(horizontal = Space.edge, vertical = 2.dp)
        .background(MaterialTheme.colorScheme.surfaceContainer, segmentShape(index, ids.size))
        .padding(start = Space.row, end = Space.hair, top = Space.small, bottom = Space.small)
    val controls: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            for (delta in listOf(-1, 1)) {
                val target = index + delta
                val action = if (delta < 0) words("Move $title up", "Itaas ang $title")
                    else words("Move $title down", "Ibaba ang $title")
                IconButton(onClick = { move(ids.toMutableList().apply { add(target, removeAt(index)) }) },
                    enabled = target in ids.indices, modifier = Modifier.size(Space.touch).rotate(90f * delta)) {
                    Symbol(R.drawable.ic_chevron_right, label = action)
                }
            }
            if (remove != null) RoundAction(R.drawable.ic_x, words("Remove $title", "Alisin ang $title"),
                tonal = false, action = remove)
        }
    }
    if (compactRows) Column(row) {
        Text(label, Modifier.padding(end = Space.gap), style = Type.strong)
        controls()
    } else Row(row, verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = Type.strong)
        controls()
    }
}
