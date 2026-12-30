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
import app.prayerbook.data.PrayerMode
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.model.name
import prayerbook.core.BookletId
import prayerbook.core.BookletSpec
import prayerbook.core.Cue
import prayerbook.core.Language
import prayerbook.core.mysteryReflection

/** Only a bead of the present decade may override its first Hail Mary. */
internal fun List<IntRange>.guidedBead(groups: List<List<Cue>>, index: Int): Int {
    val beads = first { groups[it.first].first().bead == 1 }
    return if (index in beads) index else beads.first
}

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
    onGuide: ((Int) -> Unit)? = null,
    onOrder: (() -> Unit)? = null,
    headerActions: @Composable RowScope.() -> Unit,
) {
    val cue = groups[index].first()
    val rows = remember(item, groups, cue.decade) { item.decadeRows(groups, index) }
    val context = bookletPart?.let { (part, total) ->
        words("Part $part of $total · Holy Rosary", "Bahagi $part sa $total · Santo Rosaryo")
    } ?: run {
        val ordinal = item.language.mysteryTitle(cue.decade)
        val reflection = mysteryReflection(item.id, cue.decade, item.language)
        if (reflection == null) ordinal else "$ordinal · ${reflection.reference}"
    }
    val label = if (cue.decade == 5) words("Closing prayers", "Mga pangwakas na dasal")
        else words("Next mystery", "Susunod na misteryo")
    var expanded by rememberSaveable(item.id, cue.decade) { mutableIntStateOf(-1) }
    val height = when {
        expanded >= 0 -> 0.dp
        bookletId != null -> if (item.language == Language.FIL) 151.dp else 170.dp
        item.language == Language.FIL -> 149.dp
        else -> 173.dp
    }
    fun back() {
        if (expanded >= 0) expanded = -1 else onBack()
    }
    BackHandler(expanded >= 0) { back() }
    RosaryLeaf(cue, label, onPrevious, onNext, header = {
        if (bookletId == null) {
            PhysicalHeader(::back, onMode, onOrder, headerActions)
        } else {
            Header(BookletSpec(bookletId).name(item.language), ::back) {
                RoundAction(R.drawable.ic_devotion, words("Change prayer mode", "Baguhin ang paraan ng pagdarasal"),
                    tonal = false, action = onMode)
                headerActions()
            }
        }
    }, options = {
        SectionAction(words("Reflect on the mystery", "Pagnilayan ang misteryo"), R.drawable.ic_book_open, onReflect)
    }) { content ->
        IllustratedReading(content, height, header = {}, art = {
            val frame = Modifier.widthIn(max = 480.dp).fillMaxSize()
            when {
                expanded >= 0 -> Unit
                bookletId == null -> RosaryPrint(frame)
                bookletId.isShrine -> ShrinePrint(ShrineCover.BLUE, frame.clip(Space.large))
                else -> GravesidePrint(frame.clip(Space.large))
            }
        }) {
            val compact = shortPrayerWindow || enlargedText
            if (expanded < 0) Text(context, Modifier.padding(top = Space.gap), style = Type.label,
                color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            val titleStyle = if (compact || item.language == Language.FIL) Type.compactHero else Type.hero
            Text(cue.mystery.orEmpty(), Modifier.padding(top = Space.small).semantics { heading() },
                style = titleStyle.copy(lineBreak = LineBreak.Heading), textAlign = TextAlign.Center)
            if (expanded < 0) {
                val position = words("Mystery ${cue.decade} of 5", "Misteryo ${cue.decade} sa 5")
                Box(Modifier.semantics { contentDescription = position }) { DecadeProgress(cue.decade) }
            }
            HorizontalDivider(Modifier.padding(top = if (compact) Space.hair else Space.small))
            rows.forEachIndexed { i, range ->
                val saved = cue.bead.takeIf { bookletId != null && it > 0 && index in range }
                DecadeRow(item, groups[range.first], range.count(), saved, expanded == i, bookletId != null) {
                    if (bookletId != null) onOpen(range.first)
                    else expanded = if (expanded == i) -1 else i
                }
                HorizontalDivider()
            }
            if (bookletId == null && (cue.bead > 0 || onGuide != null)) {
                ResumeBeads(cue.bead) { (onGuide ?: onOpen)(rows.guidedBead(groups, index)) }
            }
        }
    }
}

@Composable
private fun PhysicalHeader(
    back: () -> Unit, modes: () -> Unit, order: (() -> Unit)?, actions: @Composable RowScope.() -> Unit,
) {
    val stacked = compactRows || enlargedText
    Column(Modifier.statusBarsPadding().padding(horizontal = Space.small, vertical = Space.hair)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RoundAction(R.drawable.ic_arrow_left, words("Back", "Bumalik"), tonal = false, action = back)
            Box(Modifier.weight(1f)) {
                if (!stacked) RosaryBadge(PrayerMode.CONTEMPLATIVE, modes)
            }
            if (order != null) RoundAction(R.drawable.ic_list, words("Prayer order", "Pagkakasunod ng dasal"),
                tonal = false, action = order)
            actions()
        }
        if (stacked) RosaryBadge(PrayerMode.CONTEMPLATIVE, modes)
    }
}

@Composable
private fun ResumeBeads(bead: Int, resume: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = if (bead > 0) words("Resume bead $bead", "Ituloy sa butil $bead")
        else words("Start guided beads", "Gabay sa mga butil")
    Row(Modifier.padding(top = Space.gap).clip(CircleShape).background(colors.surfaceContainer)
        .press(resume).heightIn(min = Space.touch).padding(start = Space.small, end = Space.gap),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.small)) {
        if (bead > 0) Box(Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp)
            .background(colors.primary, Emblems.rosette).clearAndSetSemantics {},
            contentAlignment = Alignment.Center) {
            Text(bead.toString(), Modifier.padding(Space.hair), style = Type.strong, color = colors.onPrimary)
        } else Symbol(R.drawable.ic_devotion, 20.dp, colors.primary)
        Text(label, Modifier.weight(1f, fill = false), style = Type.action, color = colors.primary)
        Symbol(R.drawable.ic_chevron_right, 18.dp, colors.primary)
    }
}

@Composable
private fun DecadeRow(
    item: Item, group: List<Cue>, count: Int, savedBead: Int?, expanded: Boolean,
    opensReader: Boolean, select: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val requester = remember { BringIntoViewRequester() }
    val angle by animateFloatAsState(if (opensReader) 0f else if (expanded) -90f else 90f,
        MaterialTheme.motionScheme.fastSpatialSpec(), label = "decade row")
    val repetitions = words("Repeat $count times", "Ulitin nang $count beses")
    val actionLabel = when {
        opensReader -> words("Open in reader", "Buksan sa pagbasa")
        expanded -> words("Collapse", "Isara")
        else -> words("Expand", "Buksan")
    }
    val state = if (expanded) words("Expanded", "Nakabukas") else words("Collapsed", "Nakasara")
    Column(Modifier.fillMaxWidth().bringIntoViewRequester(requester)) {
        Row(Modifier.fillMaxWidth().clip(Space.corner).semantics {
            onClick(label = actionLabel, action = null)
            if (!opensReader) stateDescription = state
        }.press(select)
            .heightIn(min = if (shortPrayerWindow || enlargedText) 56.dp else 59.dp)
            .padding(horizontal = Space.gap, vertical = Space.small),
            horizontalArrangement = Arrangement.spacedBy(Space.row),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.sizeIn(minWidth = 38.dp, minHeight = 38.dp).background(colors.surfaceContainer, CircleShape)
                .clearAndSetSemantics { if (count > 1) contentDescription = repetitions },
                contentAlignment = Alignment.Center) {
                Text(count.toString(), Modifier.padding(Space.hair), style = Type.strong, color = colors.onSurface)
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
            Column(Modifier.padding(horizontal = Space.gap).padding(bottom = Space.row)) {
                PrayerVerses(item, group, Space.row, showRoles = false)
            }
        }
    }
}
