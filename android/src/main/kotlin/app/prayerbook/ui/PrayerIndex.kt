package app.prayerbook.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.model.pick
import prayerbook.core.Cue

internal val Item.isBeadDevotion get() = id.startsWith("rosary-") || id == "chaplet"

internal fun Item.navigationTitle(): String = when {
    id.startsWith("rosary-") -> language.pick("Go to a bead", "Pumili ng butil")
    id == "chaplet" -> language.pick("Go to a prayer", "Pumili ng dasal")
    hasGuidePages -> language.pick("Choose a step", "Pumili ng hakbang")
    else -> language.pick("Contents", "Mga nilalaman")
}

/** Contiguous ranges keep exact positions for bookmarks, including repeated closing prayers. */
internal data class PrayerChapter(val title: String, val mystery: String?, val rows: List<IntRange>) {
    operator fun contains(position: Int) = position in rows.first().first..rows.last().last
}

internal fun Item.prayerChapters(steps: List<Cue>): List<PrayerChapter> = buildList {
    val rows = mutableListOf<IntRange>()
    var start = 0
    while (start < steps.size) {
        var end = start
        while (end < steps.lastIndex && steps[end].bead > 0 &&
            steps[end + 1].decade == steps[start].decade && steps[end + 1].bead == steps[end].bead + 1) {
            end++
        }
        rows.add(start..end)
        if (steps.getOrNull(end + 1)?.decade != steps[start].decade) {
            val first = rows.first().first
            val cue = steps[first]
            add(PrayerChapter(chapter(cue, first, steps.size) ?: title, cue.mystery, rows.toList()))
            rows.clear()
        }
        start = end + 1
    }
}

@Composable
internal fun PrayerIndex(
    groups: List<List<Cue>>,
    index: Int,
    item: Item,
    close: () -> Unit,
    jump: (Int) -> Unit,
    favorite: (@Composable () -> Unit)? = null,
    rows: List<ContentsRow>? = null,
    offerBeginning: Boolean = false,
    restartDecade: Int? = null,
) {
    val steps = remember(groups) { groups.map { it.first() } }
    fun select(position: Int) {
        jump(position)
        close()
    }
    OptionsSheet(onDismissRequest = close) {
        Row(Modifier.fillMaxWidth().padding(start = Space.edge, end = Space.small, bottom = Space.gap),
            verticalAlignment = Alignment.CenterVertically) {
            Text(item.navigationTitle(), Modifier.weight(1f).semantics { heading() }, style = Type.section)
            favorite?.invoke()
            RoundAction(R.drawable.ic_x, words("Close", "Isara"), tonal = false, action = close)
        }
        if (restartDecade != null) {
            SectionAction(words("Restart this decade", "Ulitin ang dekadang ito"), R.drawable.ic_refresh_cw) {
                select(restartDecade)
            }
        }
        if (offerBeginning && index > 0) {
            FilledTonalButton(onClick = { select(0) }, modifier = Modifier.padding(horizontal = Space.edge)
                .padding(bottom = Space.small)
                .fillMaxWidth().heightIn(min = Space.touch)) {
                Text(words("From the beginning", "Mula sa simula"), style = Type.action)
            }
        }
        if (item.isBeadDevotion) DevotionIndex(item, steps, index, ::select)
        else GuideIndex(rows ?: steps.mapIndexed { i, cue -> ContentsRow(i + 1, cue.text) }, index, ::select)
    }
}

@Composable
private fun DevotionIndex(item: Item, steps: List<Cue>, index: Int, select: (Int) -> Unit) {
    val chapters = remember(item, steps) { item.prayerChapters(steps) }
    val current = chapters.indexOfFirst { index in it }
    var expanded by rememberSaveable(index) { mutableIntStateOf(current) }
    // Leave a preceding chapter visible so the opening prayers are easy to discover.
    val contextRows = if (enlargedText) 0 else 1
    val list = rememberLazyListState(initialFirstVisibleItemIndex = (current - contextRows).coerceAtLeast(0))
    LaunchedEffect(expanded, contextRows) {
        val anchor = (expanded - contextRows).coerceAtLeast(0)
        if (expanded >= 0 && anchor != list.firstVisibleItemIndex) list.animateScrollToItem(anchor)
    }
    val colors = MaterialTheme.colorScheme
    LazyColumn(state = list, modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        contentPadding = PaddingValues(start = Space.edge, end = Space.edge, bottom = Space.section),
        verticalArrangement = Arrangement.spacedBy(Space.hair)) {
        itemsIndexed(chapters) { i, chapter ->
            val open = i == expanded
            val active = i == current
            val ink = if (active) colors.onPrimaryContainer else colors.onSurface
            val chevron by animateFloatAsState(if (open) 270f else 90f,
                MaterialTheme.motionScheme.fastSpatialSpec(), label = "expand prayers")
            val expandLabel = if (open) words("Collapse", "Isara") else words("Expand", "Buksan")
            Column(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().semantics {
                    selected = active
                    onClick(label = expandLabel, action = null)
                }.press { expanded = if (open) -1 else i }
                    .background(if (active) colors.primaryContainer else colors.surfaceContainer,
                        segmentShape(i, chapters.size))
                    .heightIn(min = Space.touch).padding(horizontal = Space.row, vertical = Space.gap),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                    Column(Modifier.weight(1f)) {
                        Text(chapter.title, style = if (chapter.mystery == null) Type.strong else Type.label,
                            color = ink, modifier = Modifier.semantics { heading() })
                        if (chapter.mystery != null) Text(chapter.mystery, style = Type.strong, color = ink)
                    }
                    if (active) Symbol(R.drawable.ic_check, 18.dp, ink, words("Current", "Kasalukuyan"))
                    Box(Modifier.rotate(chevron)) { Symbol(R.drawable.ic_chevron_right, 19.dp, ink) }
                }
                AnimatedVisibility(open) {
                    Column(Modifier.fillMaxWidth().padding(vertical = Space.small)) {
                        for (range in chapter.rows) {
                            if (range.first == range.last) {
                                PrayerLink(steps, range.first, index, select)
                            } else {
                                BeadSelector(range, steps, item, index, select)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerLink(steps: List<Cue>, position: Int, index: Int, select: (Int) -> Unit) {
    val cue = steps[position]
    val repetition = steps.holyGodOrdinal(position)
    val title = when {
        cue.text == cue.mystery -> words("Announce the mystery", "Ipahayag ang misteryo")
        repetition != null -> "${cue.title} · $repetition / 3"
        else -> cue.title
    }
    val active = position == index
    Row(Modifier.fillMaxWidth().semantics { selected = active }.press { select(position) }
        .heightIn(min = Space.touch).padding(horizontal = Space.row, vertical = Space.small),
        verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = if (active) Type.strong else Type.body)
        if (active) Symbol(R.drawable.ic_check, color = MaterialTheme.colorScheme.primary,
            label = words("Current prayer", "Kasalukuyang dasal"))
    }
}

/** Guide steps share the same role labels. Preview their opening words instead. */
@Composable
private fun GuideIndex(steps: List<ContentsRow>, index: Int, select: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val context = if (enlargedText) 0 else 1
    val list = rememberLazyListState(initialFirstVisibleItemIndex = (index - context).coerceAtLeast(0))
    val numbers = rememberTextMeasurer().measure((steps.lastOrNull()?.number ?: steps.size).toString(), style = Type.counter)
    val numberWidth = with(LocalDensity.current) { numbers.size.width.toDp() }
    LazyColumn(state = list, modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        contentPadding = PaddingValues(start = Space.edge, end = Space.edge, bottom = Space.section),
        verticalArrangement = Arrangement.spacedBy(Space.hair)) {
        itemsIndexed(steps) { i, entry ->
            val current = i == index
            entry.section?.let { heading ->
                Text(heading, Modifier.padding(top = if (i == 0) 0.dp else Space.row, bottom = Space.small)
                    .semantics { heading() }, style = Type.strong, color = colors.primary)
            }
            Row(Modifier.fillMaxWidth().semantics { selected = current }.press { select(i) }
                .background(if (current) colors.secondaryContainer else colors.surfaceContainer,
                    segmentShape(i, steps.size))
                .heightIn(min = Space.touch).padding(horizontal = Space.row, vertical = Space.gap),
                horizontalArrangement = Arrangement.spacedBy(Space.gap),
                verticalAlignment = Alignment.CenterVertically) {
                val ink = if (current) colors.onSecondaryContainer else colors.onSurface
                entry.number?.let { number ->
                    Text(number.toString(), Modifier.widthIn(min = numberWidth), textAlign = TextAlign.End,
                        style = Type.counter, color = ink)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.hair)) {
                    Text(entry.title, style = if (current) Type.strong else Type.body, color = ink)
                    entry.detail?.let {
                        Text(it, style = Type.action, color = if (current) ink else colors.primary)
                    }
                }
                if (current) Symbol(R.drawable.ic_check, color = ink)
            }
        }
    }
}

@Composable
internal fun BeadSelector(
    range: IntRange,
    steps: List<Cue>,
    item: Item,
    index: Int,
    select: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.padding(Space.small), verticalArrangement = Arrangement.spacedBy(Space.small)) {
        Text(steps[range.first].title, Modifier.padding(start = Space.small), style = Type.strong)
        range.chunked(5).forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.hair)) {
                for (position in group) {
                    val number = steps[position].bead
                    val cue = steps[position]
                    val title = listOfNotNull(
                        item.chapter(cue, position, steps.size), cue.mystery,
                        item.language.pick("Bead $number", "Butil $number")
                    ).joinToString(", ")
                    val selected = index == position
                    Button(
                        onClick = { select(position) },
                        modifier = Modifier.weight(1f).heightIn(min = Space.touch)
                            .semantics { this.selected = selected },
                        colors = if (selected) ButtonDefaults.buttonColors() else
                            ButtonDefaults.buttonColors(colors.surfaceContainerHighest, colors.onSurface),
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text(number.toString(), style = Type.strong,
                            modifier = Modifier.clearAndSetSemantics { contentDescription = title })
                    }
                }
            }
        }
    }
}
