package app.prayerbook.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Item
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import prayerbook.core.Cue
import prayerbook.core.Voice
import prayerbook.core.mysteryReflection

/** Keep the same group indices as the chooser. The mystery already has its own page. */
internal fun Item.decadeRows(groups: List<List<Cue>>, index: Int): List<IntRange> {
    val steps = groups.map { it.first() }
    val chapter = prayerChapters(steps).first { index in it }
    return chapter.rows.filterNot { range ->
        val cue = steps[range.first]
        cue.text == cue.mystery
    }
}

private val prayerRowHeight = 52.dp
private enum class Reveal { DIRECT, TAP }

/** Find the nearest offset that exposes the words. For longer prayers, start at the title. */
internal fun prayerRevealOffset(current: Int, viewport: Int, top: Int, height: Int, pinned: Int): Int {
    val latest = (top - pinned).coerceAtLeast(0)
    val earliest = (top + height - viewport).coerceIn(0, latest)
    return current.coerceIn(earliest, latest)
}

/** Opening a prayer is a request for its words, never a claim about a physical bead. */
@Composable
internal fun ContemplativeDecade(
    item: Item,
    groups: List<List<Cue>>,
    index: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    reveal: Int? = null,
    linkedDay: Int? = null,
) {
    val cue = groups[index].first()
    val chaplet = item.id == "chaplet"
    val rows = remember(item, groups, cue.decade) { item.decadeRows(groups, index) }
    var open by rememberSaveable(item.id, cue.decade, reveal) {
        mutableIntStateOf(rows.indexOfFirst { reveal != null && reveal in it })
    }
    var pending by rememberSaveable(item.id, cue.decade, reveal) {
        mutableStateOf(if (open >= 0) Reveal.DIRECT else null)
    }
    val lines = remember(open, rows) { ReaderLines() }
    val scroll = rememberScrollState()
    var headingHeight by remember { mutableIntStateOf(0) }
    val pinned by remember(scroll) { derivedStateOf { headingHeight > 0 && scroll.value >= headingHeight } }
    val referenceHeight = with(LocalDensity.current) { Type.label.lineHeight.roundToPx() + 2 * Space.small.roundToPx() }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().readingEntrance()) {
            val rowHeight = if (chaplet) 64.dp else prayerRowHeight
            val bottom = if (chaplet) 42.dp else Space.section
            val available = (maxHeight - rowHeight * rows.size - bottom).coerceAtLeast(0.dp)
            // A decade has two to four rows and only one open text. Measure them together so
            // even a direct jump can reveal the words without first scrolling past the picture.
            Column(Modifier.fillMaxSize().readerLineBounds(scroll, lines, if (pinned) referenceHeight else 0)
                .verticalScroll(scroll).padding(bottom = bottom)) {
                IllustratedReading(Modifier.heightIn(min = available), if (chaplet) 220.dp else 236.dp,
                    header = {
                        Box(Modifier.onSizeChanged { headingHeight = it.height }) {
                            DevotionHeading(item, cue, linkedDay)
                        }
                    }, art = { MysteryArt(item.id, cue.decade) }, alignToHeading = true) {
                    DecadePrayer(item, cue, groups[rows.first { it.first < it.last }.first])
                }
                rows.forEachIndexed { i, range ->
                    val group = groups[range.first]
                    val expanded = i == open
                    Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge).onGloballyPositioned { row ->
                        val request = pending
                        if (expanded && open == i && request != null) {
                            pending = null
                            val offset = prayerRevealOffset(scroll.value, scroll.viewportSize,
                                row.positionInParent().y.roundToInt(), row.size.height, referenceHeight)
                            if (offset != scroll.value) scope.launch {
                                if (request == Reveal.DIRECT) scroll.scrollTo(offset)
                                else scroll.animateScrollTo(offset)
                            }
                        }
                    }) {
                        PrayerRow(group.first().title, range.count(), index in range, expanded,
                            i > 0, i < rows.lastIndex, Modifier.heightIn(min = rowHeight)) {
                            open = if (expanded) -1 else i
                            pending = if (expanded) null else Reveal.TAP
                        }
                        if (expanded) {
                            Column(Modifier.fillMaxWidth().padding(top = Space.small, bottom = Space.section)
                                .onPlaced { text ->
                                    // Verse lines are local to this column, one level inside the row.
                                    val row = text.parentLayoutCoordinates ?: return@onPlaced
                                    lines.origin = (row.positionInParent().y + text.positionInParent().y).roundToInt()
                                }) {
                                PrayerVerses(item, group, Space.row, lines = lines)
                            }
                        }
                    }
                }
            }
            if (pinned) {
                val reference = cue.mystery ?: item.decadeName(cue, linkedDay = linkedDay)
                val compact = when {
                    !enlargedText -> reference
                    !chaplet -> item.language.mysteryTitle(cue.decade)
                    linkedDay != null -> words("Day $linkedDay · Decade ${cue.decade}", "Araw $linkedDay · Dekada ${cue.decade}")
                    else -> reference
                }
                Text(compact,
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = Space.edge, vertical = Space.small)
                        .clearAndSetSemantics { heading(); contentDescription = reference },
                    style = Type.label, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        val label = when {
            cue.decade == 5 -> words("Closing prayers", "Pangwakas na dasal")
            chaplet -> words("Next decade", "Susunod na dekada")
            else -> words("Next mystery", "Susunod na misteryo")
        }
        ReaderActions(label, more = null, previous = onPrevious, advance = onNext)
    }
}

@Composable
private fun DecadePrayer(item: Item, cue: Cue, repeated: List<Cue>) {
    val reflection = mysteryReflection(item.id, cue.decade, item.language)
    val colors = MaterialTheme.colorScheme
    val style = if (reflection != null) Type.coverEmphasis
        else Type.response.toSpanStyle().copy(color = colors.primary)
    val text = buildAnnotatedString {
        if (reflection != null) {
            withStyle(style) { append(reflection.prayer) }
        } else {
            repeated.forEachIndexed { index, line ->
                if (index > 0) append(' ')
                if (line.voice == Voice.RESPONSE) withStyle(style) { append(line.text) } else append(line.text)
            }
        }
    }
    Text(text, Modifier.widthIn(max = 364.dp).padding(top = if (reflection == null) 38.dp else Space.edge),
        style = Type.prayer.copy(lineBreak = LineBreak.Heading), textAlign = TextAlign.Center)
}

@Composable
private fun PrayerRow(
    title: String,
    count: Int,
    current: Boolean,
    expanded: Boolean,
    preceding: Boolean,
    following: Boolean,
    modifier: Modifier,
    toggle: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val expandLabel = if (expanded) words("Collapse", "Isara") else words("Expand", "Buksan")
    val disclosure = if (expanded) words("Expanded", "Nakabukas") else words("Collapsed", "Nakasara")
    val rotation by animateFloatAsState(if (expanded) -90f else 90f,
        MaterialTheme.motionScheme.fastSpatialSpec(), label = "prayer disclosure")
    Row(Modifier.fillMaxWidth().semantics {
        selected = current
        stateDescription = disclosure
        onClick(label = expandLabel, action = null)
    }.press(toggle).then(modifier).drawBehind {
        val x = 15.dp.toPx()
        val gap = if (current) 12.dp.toPx() else 10.dp.toPx()
        val ink = colors.outlineVariant
        if (preceding) drawLine(ink, Offset(x, 0f), Offset(x, center.y - gap), 1.5.dp.toPx())
        if (following) drawLine(ink, Offset(x, center.y + gap), Offset(x, size.height), 1.5.dp.toPx())
    }.padding(end = Space.small, top = Space.hair, bottom = Space.hair),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
        Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
            if (current) Box(Modifier.size(22.dp).background(colors.primary, Emblems.rosette))
            else Box(Modifier.size(14.dp).border(2.dp, colors.primary, CircleShape))
        }
        Text(title, Modifier.weight(1f), style = Type.strong)
        if (count > 1) {
            val repeats = words("Repeat $count times", "Ulitin nang $count beses")
            Text("× $count", Modifier.clearAndSetSemantics { contentDescription = repeats }
                .background(colors.primaryContainer, CircleShape)
                .padding(horizontal = Space.gap, vertical = Space.hair),
                style = Type.counter, color = colors.onPrimaryContainer)
        }
        Box(Modifier.rotate(rotation)) {
            Symbol(R.drawable.ic_chevron_right, 20.dp, colors.onSurfaceVariant)
        }
    }
}
