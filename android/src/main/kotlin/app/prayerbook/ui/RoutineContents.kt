package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.RoutinePosition
import app.prayerbook.model.RoutineView

/** Opening the order or inspecting the current prayer never moves the routine bookmark. */
@Composable
internal fun RoutineContents(
    view: RoutineView, position: RoutinePosition, reading: RoutineReading,
    dismiss: () -> Unit, choose: () -> Unit, move: (Int) -> Unit,
) {
    val step = position.step
    val language = reading.item.language
    val multiple = reading.pages.size > 1
    val progress = remember(view, position) { view.progressLabel(language, position = position) }
    val action = when {
        !multiple -> null
        reading.litany -> words("Choose an invocation", "Pumili ng pagsamo")
        else -> reading.item.navigationTitle()
    }
    val activeDetail = listOfNotNull(progress, action).joinToString(" · ")
    var destination by remember(position) { mutableStateOf<Int?>(null) }
    val list = rememberLazyListState(initialFirstVisibleItemIndex = (step - 1).coerceAtLeast(0))
    val colors = MaterialTheme.colorScheme
    OptionsSheet(onDismissRequest = dismiss) {
        Row(Modifier.fillMaxWidth().padding(start = Space.edge, end = Space.small, bottom = Space.gap),
            verticalAlignment = Alignment.CenterVertically) {
            Text(view.routine.title(language), Modifier.weight(1f).semantics { heading() }, style = Type.section)
            RoundAction(R.drawable.ic_x, words("Close", "Isara"), tonal = false, action = dismiss)
        }
        LazyColumn(Modifier.fillMaxWidth().navigationBarsPadding(), state = list,
            contentPadding = PaddingValues(bottom = Space.section)) {
            itemsIndexed(view.items) { index, item ->
                val active = index == step
                val ink = if (active) colors.onPrimaryContainer else colors.onSurface
                CompositionLocalProvider(LocalContentColor provides ink) {
                    Line("${index + 1}. ${item.title}", detail = activeDetail.takeIf { active },
                        detailColor = ink, segment = segmentShape(index, view.items.size),
                        container = if (active) colors.primaryContainer else colors.surfaceContainer,
                        trailing = {
                            if (active) Symbol(R.drawable.ic_bookmark, color = ink,
                                label = words("Current prayer", "Kasalukuyang dasal"))
                            if (!active || multiple) Symbol(R.drawable.ic_chevron_right, color = ink)
                            Spacer(Modifier.width(Space.small))
                        }) {
                        when {
                            !active -> destination = index
                            multiple -> choose()
                            else -> dismiss()
                        }
                    }
                }
            }
        }
        destination?.let { target ->
            RoutineMoveConfirmation(view, position, target, cancel = { destination = null }) { move(target) }
        }
    }
}
