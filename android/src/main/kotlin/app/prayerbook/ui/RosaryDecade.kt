package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    val rosary = words("Holy Rosary", "Santo Rosaryo")
    val title = bookletId?.let { BookletSpec(it).name(item.language) } ?: rosary
    val context = bookletPart?.let { (part, total) ->
        words("Part $part of $total", "Bahagi $part sa $total") + " · " + rosary
    } ?: item.title
    val label = if (cue.decade == 5) words("Closing prayers", "Mga pangwakas na dasal")
        else words("Next mystery", "Susunod na misteryo")

    RosaryLeaf(cue, label, onPrevious, onNext, header = { Header(title, onBack, headerActions) },
        options = { DecadeOptions(onMode, onReflect) }) { content ->
        if (bookletId != null) {
            IllustratedReading(content, if (item.language == Language.FIL) 151.dp else 170.dp,
                header = {}, art = {
                    val frame = Modifier.widthIn(max = 480.dp).fillMaxSize().clip(Space.large)
                    if (bookletId.isShrine) ShrinePrint(ShrineCover.BLUE, frame)
                    else GravesidePrint(frame)
                }) {
                DecadeOrder(context, index, groups, rows, onOpen)
            }
        } else {
            Column(content.fillMaxWidth().padding(horizontal = Space.edge),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                ReadingFlourish()
                DecadeOrder(context, index, groups, rows, onOpen)
            }
        }
    }
}

@Composable
private fun DecadeOrder(
    context: String, index: Int, groups: List<List<Cue>>, rows: List<IntRange>, open: (Int) -> Unit,
) {
    val cue = groups[index].first()
    val colors = MaterialTheme.colorScheme
    val compact = shortPrayerWindow || enlargedText
    Text(context, Modifier.padding(top = if (compact) Space.gap else Space.edge),
        style = Type.label, color = colors.primary, textAlign = TextAlign.Center)
    Text(cue.mystery.orEmpty(), Modifier.padding(top = Space.small).semantics { heading() },
        style = (if (compact) Type.compactHero else Type.hero).copy(lineBreak = LineBreak.Heading),
        textAlign = TextAlign.Center)
    DecadeProgress(cue.decade)
    Column(Modifier.padding(top = if (compact) Space.hair else Space.small),
        verticalArrangement = Arrangement.spacedBy(3.dp)) {
        rows.forEachIndexed { i, range ->
            val count = range.last - range.first + 1
            val title = groups[range.first].first().title
            val repetitions = words("Repeat $count times", "Ulitin nang $count beses")
            Row(Modifier.fillMaxWidth().clip(segmentShape(i, rows.size))
                .background(colors.surfaceContainer).press { open(range.first) }
                .heightIn(min = if (compact) 56.dp else 63.dp)
                .padding(horizontal = Space.row, vertical = Space.small),
                horizontalArrangement = Arrangement.spacedBy(Space.gap),
                verticalAlignment = Alignment.CenterVertically) {
                val badge = if (count > 1) Modifier.background(colors.primaryContainer, Emblems.rosette)
                    else Modifier.background(colors.surface, CircleShape)
                Box(Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp).then(badge)
                    .clearAndSetSemantics { if (count > 1) contentDescription = repetitions },
                    contentAlignment = Alignment.Center) {
                    Text(count.toString(), Modifier.padding(Space.hair), style = Type.counter,
                        color = if (count > 1) colors.onPrimaryContainer else colors.onSurfaceVariant)
                }
                Column(Modifier.weight(1f)) {
                    Text(title, style = Type.strong)
                    if (index in range && cue.bead > 0) {
                        val resume = words("Resume at bead ${cue.bead}", "Ituloy sa ika-${cue.bead} na butil")
                        Text(resume, Modifier.semantics { stateDescription = "$context · ${cue.mystery.orEmpty()}" },
                            style = Type.label, color = colors.primary)
                    }
                }
                Symbol(R.drawable.ic_chevron_right, 19.dp, colors.primary)
            }
        }
    }
}

@Composable
private fun DecadeOptions(onMode: () -> Unit, onReflect: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.gap),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(
            if (compactRows) Space.hair else Space.row, Alignment.CenterHorizontally)) {
        val changeMode = words("Change prayer mode", "Baguhin ang paraan ng pagdarasal")
        FilledTonalButton(onClick = onMode, colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = colors.primaryContainer, contentColor = colors.onPrimaryContainer),
            modifier = Modifier.heightIn(min = Space.touch).weight(1.6f, fill = false)
                .semantics { onClick(label = changeMode, action = null) },
            contentPadding = PaddingValues(horizontal = Space.gap, vertical = Space.small)) {
            if (!compactRows) Symbol(R.drawable.ic_contemplate, 19.dp)
            Text(PrayerMode.CONTEMPLATIVE.label(), Modifier.weight(1f, fill = false)
                .padding(horizontal = Space.hair), style = Type.label, textAlign = TextAlign.Center)
            if (!enlargedText) Symbol(R.drawable.ic_chevron_right, 17.dp)
        }
        val reflect = words("Reflect on the mystery", "Pagnilayan ang misteryo")
        TextButton(onClick = onReflect, modifier = Modifier.heightIn(min = Space.touch).weight(1f, fill = false)
            .semantics { onClick(label = reflect, action = null) }) {
            if (!compactRows) Symbol(R.drawable.ic_book_open, 19.dp)
            Text(words("Reflect", "Magnilay"), Modifier.padding(start = Space.hair),
                style = Type.label, textAlign = TextAlign.Center)
        }
    }
}
