package app.prayerbook.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.BookletId

/** Previewing another day never starts a prayer, updates its bookmark or checks it off. */
@Composable
internal fun NovenaChooser(
    actions: Actions, days: List<Item>, selected: Item, stars: Set<String>, saved: Set<Int>,
    change: (Item) -> Unit, back: () -> Unit, begin: () -> Unit,
) {
    val model = actions.model
    val spec = requireNotNull(selected.bookletSpec())
    val part = requireNotNull(selected.part)
    val series = part.series
    val title = series.displayName()
    val n = part.number
    val dayLabel = words("Day $n", "Araw $n")
    val choices = remember(days) { days.associateBy { requireNotNull(it.part).number } }
    val completed = model.prayed
    val started = saved.isNotEmpty() || (1..series.length).any { series.part(it).key in completed }
    var restarting by rememberSaveable(series.name) { mutableStateOf(false) }
    val restart = if (spec.id == BookletId.PASIYAM) words("Restart Pasiyam", "Simulang muli ang Pasiyam")
        else words("Restart novena", "Simulang muli ang nobena")
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(words("Nine-day prayer", "Siyam na araw na dasal"), back) {
            if (started) RoundAction(R.drawable.ic_refresh_cw, restart, tonal = false) { restarting = true }
        }
        val scroll = rememberScrollState()
        val lines = remember(selected) { ReaderLines() }
        Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = Space.edge, vertical = Space.small)
            .readerLineBounds(scroll, lines).verticalScroll(scroll),
            horizontalAlignment = Alignment.CenterHorizontally) {
            if (!enlargedText) {
                val height = if (shortPrayerWindow || compactRows) 144f else 177f
                val cover = Modifier.fillMaxWidth().aspectRatio(372f / height).clip(Space.large)
                when (spec.id) {
                    BookletId.PASIYAM -> GravesidePrint(cover)
                    BookletId.SANTO_NINO -> ShrinePrint(ShrineCover.CHILD, cover)
                    else -> ShrinePrint(ShrineCover.BLUE, cover)
                }
                Spacer(Modifier.height(Space.row))
            }
            BookletCoverTitle(title)
            Spacer(Modifier.height(Space.row))
            NovenaGrid(choices, part, completed, saved, change)
            Spacer(Modifier.height(Space.row))
            val preview = remember(selected) { selected.dayPreview() }
            val colors = MaterialTheme.colorScheme
            Column(Modifier.fillMaxWidth().readerTextOrigin(lines).background(colors.surfaceContainerLow, Space.corner)
                .padding(horizontal = Space.row).padding(top = Space.hair, bottom = Space.row),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(dayLabel, Modifier.padding(horizontal = Space.touch), style = Type.counter,
                        color = colors.primary, textAlign = TextAlign.Center)
                    Box(Modifier.align(Alignment.CenterEnd)) {
                        Favorite(selected, stars, model, scope = dayLabel)
                    }
                }
                Text(preview.intention, Modifier.readerTextLine(lines, 0).semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                }, onTextLayout = { lines.measure(0, it) }, style = Type.smallHero.copy(lineBreak = LineBreak.Heading), textAlign = TextAlign.Center)
                if (preview.meditation.isNotBlank()) {
                    Spacer(Modifier.height(Space.small))
                    Text(preview.meditation, Modifier.fillMaxWidth().readerTextLine(lines, 1),
                        onTextLayout = { lines.measure(1, it) }, style = Type.supportingPrayer)
                }
                if (part.key in completed) UndoDayMark {
                    if (part.key in model.prayed) model.reading.toggle(part)
                }
            }
        }
        val action = if (n in saved) words("Resume day $n", "Ituloy ang araw $n")
            else words("Pray day $n", "Dasal sa araw $n")
        ReaderActions(action, more = null, advance = begin)
    }
    if (restarting) {
        AlertDialog(onDismissRequest = { restarting = false },
            title = { Text("$restart?") },
            text = { Text(words("This clears your completed days and saved places for $title.",
                "Mabubura ang mga marka at naitalang bahagi ng pagbasa mo sa $title.")) },
            confirmButton = {
                TextButton(onClick = {
                    restarting = false
                    model.reading.restart(series)
                    model.booklets.restartNovena(spec.id)
                    change(choices.getValue(choices.keys.min()))
                }) { Text(words("Restart", "Simulang muli")) }
            },
            dismissButton = {
                TextButton(onClick = { restarting = false }) { Text(words("Cancel", "Kanselahin")) }
            })
    }
}

/** Keep day numbers in place when an edition omits a day. Center the shorter second row. */
@Composable
private fun NovenaGrid(
    choices: Map<Int, Item>, part: Part, completed: Set<String>, saved: Set<Int>, change: (Item) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
        val columns = if (maxWidth >= Space.touch * 5 + Space.small * 4) 5 else 3
        val width = minOf(57.dp, (maxWidth - Space.small * (columns - 1)) / columns)
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.small),
            horizontalAlignment = Alignment.CenterHorizontally) {
            for (row in (1..part.series.length).chunked(columns)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                    for (n in row) {
                        val item = choices[n]
                        val done = part.series.part(n).key in completed
                        NovenaDay(n, part.number == n, done, n in saved, item != null, Modifier.width(width)) {
                            if (item != null) change(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NovenaDay(
    n: Int, active: Boolean, done: Boolean, saved: Boolean, enabled: Boolean, modifier: Modifier, choose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val radius by animateDpAsState(if (active) 18.dp else 32.dp, motion.fastSpatialSpec(), label = "day shape")
    val fill by animateColorAsState(if (active) colors.primary else colors.surfaceContainer,
        motion.fastEffectsSpec(), label = "day surface")
    val ink by animateColorAsState(when {
        active -> colors.onPrimary
        !enabled -> colors.onSurface.copy(alpha = .38f)
        else -> colors.onSurface
    }, motion.fastEffectsSpec(), label = "day number")
    val name = words("Day $n", "Araw $n")
    val status = listOfNotNull(
        if (done) words("Completed", "Natapos na") else null,
        if (saved) words("In progress", "Sinimulan na") else null,
    ).joinToString()
    val height = with(LocalDensity.current) { maxOf(55.dp, Type.strong.lineHeight.toDp() + 30.dp) }
    Box(modifier.heightIn(min = height).clip(RoundedCornerShape(radius)).background(fill)
        .selectable(active, enabled, role = Role.RadioButton, onClick = choose)
        .semantics {
            contentDescription = name
            if (status.isNotEmpty()) stateDescription = status
        }, contentAlignment = Alignment.Center) {
        Text(n.toString(), Modifier.clearAndSetSemantics {}, style = Type.strong, color = ink)
        if (done || saved) Row(Modifier.align(Alignment.BottomCenter).padding(bottom = Space.hair)) {
            if (done) Symbol(R.drawable.ic_check, 13.dp, ink)
            if (saved) Symbol(R.drawable.ic_bookmark, 13.dp, ink)
        }
    }
}
