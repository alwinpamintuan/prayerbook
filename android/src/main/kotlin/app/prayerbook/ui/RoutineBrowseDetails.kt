package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.*

private enum class Change { DELETE, RESET }

@Composable
internal fun RoutineDetails(actions: Actions, shelves: List<Shelf>, prefs: Preferences, id: String) {
    val model = actions.model
    val store = model.routines
    val view = store.views(shelves, prefs).firstOrNull { it.routine.id == id } ?: return
    val routine = view.routine
    val title = routine.title(prefs.language)
    var menu by remember { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var change by rememberSaveable { mutableStateOf<Change?>(null) }
    var destination by rememberSaveable { mutableStateOf<Int?>(null) }
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoutineBar(model::back) {
            RoundAction(R.drawable.ic_pencil, words("Edit routine", "Baguhin ang debosyon"), tonal = false) {
                editing = true
            }
            Box {
                RoundAction(R.drawable.ic_ellipsis_vertical, words("More options", "Iba pang opsyon"),
                    tonal = false) { menu = true }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    if (view.hasBookmark) DropdownMenuItem(
                        text = { Text(words("Clear progress", "Burahin ang progreso")) },
                        onClick = { menu = false; change = Change.RESET })
                    DropdownMenuItem(
                        text = { Text(words("Delete routine", "Burahin ang debosyon"), color = MaterialTheme.colorScheme.error) },
                        onClick = { menu = false; change = Change.DELETE })
                }
            }
        }
        LazyColumn(Modifier.fillMaxWidth().weight(1f).padding(bottom = Space.row),
            contentPadding = PaddingValues(top = Space.gap, bottom = Space.hair)) {
            item {
                RoutineHeading(view, title)
            }
            if (!view.available) item {
                Text(words("One or more prayers are unavailable. Edit the routine to choose another prayer.",
                    "May dasal na hindi magagamit. Baguhin ang debosyon para pumili ng ibang dasal."),
                    Modifier.padding(horizontal = Space.edge).padding(bottom = Space.gap), style = Type.body)
            }
            itemsIndexed(view.orderedPrayers(), key = { i, _ -> routine.ids[i] }) { i, item ->
                if (item == null) {
                    Line(words("Unavailable prayer", "Hindi magamit na dasal"),
                        icon = R.drawable.ic_pencil, segment = segmentShape(i, routine.ids.size),
                        verticalPadding = Space.gap) { editing = true }
                    return@itemsIndexed
                }
                RoutinePrayer(item, shelves, view, i) {
                    when {
                        !view.available -> editing = true
                        view.saved == null -> actions.beginRoutine(view, i)
                        view.saved.step == i -> actions.beginRoutine(view)
                        else -> destination = i
                    }
                }
            }
        }
        val start = when {
            !view.available -> words("Edit routine", "Baguhin ang debosyon")
            view.saved != null -> words("Resume", "Ipagpatuloy")
            else -> words("Begin routine", "Simulan ang pagdarasal")
        }
        ReaderActions(start, more = null) {
            if (view.available) actions.beginRoutine(view) else editing = true
        }
    }
    if (editing) RoutineEditor(view, store.choices(shelves, prefs), { editing = false }) {
        store.save(it)
        editing = false
    }
    destination?.let { step ->
        if (view.available && view.saved != null && step in view.items.indices) {
            RoutineMoveConfirmation(view, view.saved, step, cancel = { destination = null }) {
                destination = null
                actions.beginRoutine(view, step)
            }
        }
    }
    val pending = change ?: return
    val prompt = when (pending) {
        Change.DELETE -> words("Delete “$title”?", "Burahin ang “$title”?")
        Change.RESET -> words("Clear your place in this routine?", "Burahin ang tanda sa debosyong ito?")
    }
    val label = when (pending) {
        Change.DELETE -> words("Delete", "Burahin")
        Change.RESET -> words("Clear", "Burahin")
    }
    RoutineConfirmation(prompt, label, cancel = { change = null }) {
        change = null
        when (pending) {
            Change.DELETE -> {
                model.back()
                store.remove(id)
            }
            Change.RESET -> store.reset(id)
        }
    }
}

@Composable
internal fun RoutineMoveConfirmation(
    view: RoutineView, from: RoutinePosition, destination: Int, cancel: () -> Unit, confirm: () -> Unit,
) {
    val origin = view.items[from.step]
    val target = view.items[destination]
    val position = view.progressLabel(origin.language, compact = true, position = from)
    RoutineConfirmation(words("Move your bookmark?", "Lumipat sa ibang dasal?"), words("Move", "Lumipat"), cancel,
        detail = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(words("From", "Mula sa"), style = Type.detail)
                Text(origin.title, style = Type.strong)
                if (position != origin.title) Text(position, style = Type.body)
                Spacer(Modifier.height(Space.gap))
                Text(words("To", "Patungo sa"), style = Type.detail)
                Text(target.title, style = Type.strong)
            }
        }, confirm = confirm)
}

@Composable
private fun RoutineHeading(view: RoutineView, title: String) {
    val routine = view.routine
    // Preserve the three family covers. Personal routines follow their first available prayer.
    val first = if (starterRoutines.any { it.id == routine.id }) null else view.items.firstOrNull()
    val art = first?.artwork ?: when (routine.moment) {
        RoutineMoment.MORNING -> R.drawable.everyday
        RoutineMoment.MERCY -> R.drawable.mercy
        RoutineMoment.EVENING -> R.drawable.annunciation
    }
    val bias = when (art) {
        R.drawable.everyday -> -.28f
        R.drawable.mercy -> -.64f
        R.drawable.annunciation -> -.22f
        else -> 0f
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.edge),
        horizontalAlignment = Alignment.CenterHorizontally) {
        val fullHeight = if (art == R.drawable.mercy) 256.dp else 216.dp
        val height = when {
            enlargedText -> 128.dp
            shortPrayerWindow -> fullHeight - Space.edge
            else -> fullHeight
        }
        val frame = Modifier.fillMaxWidth().height(height).clip(Space.large)
        val crop = if (art == R.drawable.annunciation) frame.graphicsLayer {
            scaleX = 1.12f
            scaleY = 1.12f
            transformOrigin = TransformOrigin(1f, .36f)
        } else frame
        Artwork(art, crop, file = first?.cover, alignment = BiasAlignment(0f, bias))
        Text(title, Modifier.padding(top = Space.edge, bottom = Space.small).semantics { heading() },
            style = Type.hero, textAlign = TextAlign.Center)
        Text(prayerCount(routine.ids.size), style = Type.counter, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun RoutinePrayer(item: Item, shelves: List<Shelf>, view: RoutineView, index: Int, open: () -> Unit) {
    val shelf = shelves.firstOrNull { it.items.any { row -> row.id == item.id } }
    val active = view.saved?.step == index
    val id = view.routine.ids[index]
    val title = routinePrayerName(id, item)
    val subtitle = when {
        active && id == DAILY_ROSARY -> view.savedPrayerLabel(item.language)
        active -> view.progressLabel(item.language)
        id == DAILY_ROSARY -> item.title
        else -> null
    }
    val colors = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalContentColor provides if (active) colors.onPrimaryContainer else colors.onSurface) {
        Line(title, subtitle,
            leading = { if (shelf != null) Thumbnail(shelf) },
            segment = segmentShape(index, view.routine.ids.size), verticalPadding = Space.gap,
            container = if (active) colors.primaryContainer else colors.surfaceContainer,
            detailColor = if (active) colors.onPrimaryContainer else colors.onSurfaceVariant,
            trailing = if (active) ({
                Symbol(R.drawable.ic_bookmark, 21.dp, label = words("Saved place", "Huling binasa"))
                Spacer(Modifier.width(Space.gap))
            }) else null,
            action = open)
    }
}
