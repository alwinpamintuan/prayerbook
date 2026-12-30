package app.prayerbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.model.name
import prayerbook.core.BookletId
import prayerbook.core.BookletSpec
import prayerbook.core.Cue
import prayerbook.core.Language
import prayerbook.core.mysteryReflection

/** Count physical beads without losing access to the text or the surrounding booklet. */
@Composable
internal fun RosaryDecade(
    item: Item,
    groups: List<List<Cue>>,
    index: Int,
    onBack: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpen: (Int) -> Unit,
    onReflect: () -> Unit,
    onMode: () -> Unit,
    bookletPart: Pair<Int, Int>? = null,
    bookletId: BookletId? = null,
    headerActions: @Composable RowScope.() -> Unit,
) {
    val cue = groups[index].first()
    val rows = remember(item, groups, cue.decade) { item.decadeRows(groups, index) }
    val title = bookletId?.let { BookletSpec(it).name(item.language) }
        ?: words("Physical rosary", "Gamit ang rosaryo")
    val context = bookletPart?.let { (part, total) ->
        words("Part $part of $total · Holy Rosary", "Bahagi $part sa $total · Santo Rosaryo")
    } ?: run {
        val ordinal = item.language.mysteryTitle(cue.decade)
        val reflection = mysteryReflection(item.id, cue.decade, item.language)
        if (reflection == null) ordinal else "$ordinal · ${reflection.reference}"
    }
    val label = if (cue.decade == 5) words("Closing prayers", "Mga pangwakas na dasal")
        else words("Next mystery", "Susunod na misteryo")
    val height = when {
        bookletId != null -> if (item.language == Language.FIL) 151.dp else 170.dp
        item.language == Language.FIL -> 190.dp
        else -> 221.dp
    }
    var expanded by rememberSaveable(item.id, cue.decade) { mutableIntStateOf(-1) }
    fun back() {
        if (expanded >= 0) expanded = -1 else onBack()
    }
    BackHandler(expanded >= 0) { back() }
    RosaryLeaf(cue, label, onPrevious, onNext, header = {
        Header(title, ::back) {
            RoundAction(R.drawable.ic_contemplate, words("Change prayer mode", "Baguhin ang paraan ng pagdarasal"),
                tonal = false, action = onMode)
            headerActions()
        }
    }, options = {
        SectionAction(words("Reflect on the mystery", "Pagnilayan ang misteryo"), R.drawable.ic_book_open, onReflect)
    }) { content ->
        IllustratedReading(content, height, header = {}, art = {
            val frame = Modifier.widthIn(max = 480.dp).fillMaxSize()
            when {
                bookletId == null -> RosaryPrint(frame)
                bookletId.isShrine -> ShrinePrint(ShrineCover.BLUE, frame.clip(Space.large))
                else -> GravesidePrint(frame.clip(Space.large))
            }
        }) {
            val compact = shortPrayerWindow || enlargedText
            Text(context, Modifier.padding(top = Space.gap), style = Type.label,
                color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            val titleStyle = if (compact || item.language == Language.FIL) Type.compactHero else Type.hero
            Text(cue.mystery.orEmpty(), Modifier.padding(top = Space.small).semantics { heading() },
                style = titleStyle.copy(lineBreak = LineBreak.Heading), textAlign = TextAlign.Center)
            DecadeProgress(cue.decade)
            HorizontalDivider(Modifier.padding(top = if (compact) Space.hair else Space.small))
            rows.forEachIndexed { i, range ->
                val savedBead = cue.bead.takeIf { it > 0 && index in range }
                // A saved bead and a booklet retain their direct links into the reader.
                // Peeking at a prayer while using one's own beads leaves the place intact.
                val toggle: (() -> Unit)? = if (bookletId != null || savedBead != null) null
                    else ({ expanded = if (expanded == i) -1 else i })
                DecadeRow(item, groups[range.first], range.count(), savedBead,
                    expanded = expanded == i, toggle = toggle, read = { onOpen(range.first) })
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun DecadeRow(
    item: Item, group: List<Cue>, count: Int, savedBead: Int?, expanded: Boolean,
    toggle: (() -> Unit)?, read: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val requester = remember { BringIntoViewRequester() }
    val angle by animateFloatAsState(if (expanded) 90f else 0f,
        MaterialTheme.motionScheme.fastSpatialSpec(), label = "decade row")
    val repetitions = words("Repeat $count times", "Ulitin nang $count beses")
    val readLabel = words("Open in reader", "Buksan sa pagbasa")
    val actionLabel = when {
        toggle == null -> readLabel
        expanded -> words("Collapse", "Isara")
        else -> words("Expand", "Buksan")
    }
    val state = if (expanded) words("Expanded", "Nakabukas") else words("Collapsed", "Nakasara")
    Column(Modifier.fillMaxWidth().bringIntoViewRequester(requester)) {
        Row(Modifier.fillMaxWidth().clip(Space.corner).semantics {
            onClick(label = actionLabel, action = null)
            if (toggle != null) stateDescription = state
        }.press(toggle ?: read)
            .heightIn(min = if (shortPrayerWindow || enlargedText) 56.dp else 65.dp)
            .padding(horizontal = Space.gap, vertical = Space.small),
            horizontalArrangement = Arrangement.spacedBy(Space.row),
            verticalAlignment = Alignment.CenterVertically) {
            val badge = if (count > 1) Modifier.background(colors.primaryContainer, Emblems.rosette)
                else Modifier.background(colors.surfaceContainer, CircleShape)
            Box(Modifier.sizeIn(minWidth = 38.dp, minHeight = 38.dp).then(badge)
                .clearAndSetSemantics { if (count > 1) contentDescription = repetitions },
                contentAlignment = Alignment.Center) {
                Text(count.toString(), Modifier.padding(Space.hair), style = Type.strong,
                    color = if (count > 1) colors.onPrimaryContainer else colors.onSurface)
            }
            Column(Modifier.weight(1f)) {
                Text(group.first().title, style = Type.strong)
                if (savedBead != null) {
                    Text(words("Resume at bead $savedBead", "Ituloy sa ika-$savedBead na butil"),
                        style = Type.label, color = colors.primary)
                }
            }
            Box(Modifier.rotate(angle)) { Symbol(R.drawable.ic_chevron_right, 19.dp, colors.primary) }
        }
        if (expanded) {
            LaunchedEffect(requester) { requester.bringIntoView() }
            Column(Modifier.padding(horizontal = Space.gap)) {
                PrayerVerses(item, group, Space.row, showRoles = false)
                SectionAction(readLabel, R.drawable.ic_book_open, read)
            }
        }
    }
}
