package app.prayerbook.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Cue

/** Days may be prayed out of order. Show checks only on the ones the reader marked. */
@Composable
internal fun DayProgress(day: Part, prayed: Set<String>, next: Int? = null) {
    val colors = MaterialTheme.colorScheme
    val days = 1..day.series.length
    val completed = days.filter { day.series.part(it).key in prayed }
    val status = if (completed.isEmpty()) words("No days completed", "Wala pang natatapos na araw")
        else words("Days completed", "Mga natapos na araw") + " " + completed.joinToString()
    BoxWithConstraints(Modifier.widthIn(max = 380.dp).fillMaxWidth().clearAndSetSemantics {
        contentDescription = status
    }) {
        val size = minOf(32.dp, (maxWidth - 24.dp) / days.last)
        val numbersFit = with(LocalDensity.current) { Type.counter.lineHeight.toDp() <= size }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            for (number in days) {
                val active = number == day.number
                val done = number in completed
                val (background, ink) = when {
                    active -> colors.primary to colors.onPrimary
                    done -> colors.primaryContainer to colors.onPrimaryContainer
                    number == next -> colors.surface to colors.primary
                    else -> colors.surfaceContainer to colors.onSurfaceVariant
                }
                Box(Modifier.size(if (active) size + Space.small else size)
                    .then(if (number == next) Modifier.border(2.dp, colors.primary, CircleShape) else Modifier)
                    .background(background, if (active) Emblems.rosette else CircleShape),
                    contentAlignment = Alignment.Center) {
                    when {
                        done -> Symbol(R.drawable.ic_check, size * .56f, ink)
                        numbersFit -> Text(number.toString(), style = Type.counter, color = ink)
                        else -> Spacer(Modifier.size(6.dp).background(ink, CircleShape))
                    }
                }
            }
        }
    }
}

/** Reaching this page or leaving it unmarked must not check off a day. */
@Composable
internal fun LinkedChapletEnd(
    day: Item, chaplet: Item, cue: Cue, onPrevious: () -> Unit, onFinish: () -> Unit
) {
    val n = requireNotNull(day.part).number
    val colors = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().weight(1f).readingEntrance().verticalScroll(scroll)
                .padding(horizontal = Space.edge, vertical = readerTrailingInset),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.aligned(BiasAlignment.Vertical(-.25f))
        ) {
            Text(chaplet.dayContext(n, chaplet.title), style = Type.label, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
            Text(words("Closing prayer", "Pangwakas na dasal"), Modifier.padding(top = Space.hair),
                style = Type.section, textAlign = TextAlign.Center)
            Spacer(Modifier.height(Space.gap))
            ReadingFlourish()
            Text(cue.title, Modifier.padding(top = Space.section * 1.5f).semantics { heading() },
                style = Type.hero, textAlign = TextAlign.Center)
            Text(cue.text, Modifier.padding(top = Space.section), style = Type.prayer, textAlign = TextAlign.Center)
        }
        Text(words("This completes day $n of your novena.", "Matatapos na ang araw $n ng iyong nobena."),
            Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.gap),
            style = Type.detail, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        ReaderActions(words("Finish day $n", "Tapusin ang araw $n"),
            readMoreAction(scroll), previous = onPrevious, advance = onFinish)
    }
}

@Composable
internal fun UndoDayMark(undo: () -> Unit) {
    TextButton(onClick = undo, modifier = Modifier.heightIn(min = Space.touch)) {
        Text(words("Undo prayed mark", "Alisin ang marka"), style = Type.action, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun DayCompletion(
    actions: Actions, item: Item, shelves: List<Shelf>, onUndo: (() -> Unit)?,
    current: () -> Boolean = { actions.model.stack.lastOrNull() == Page.Reader(item) },
    openDay: (Item) -> Unit = { actions.goToPart(item, it) },
) {
    val model = actions.model
    val day = requireNotNull(item.part)
    // Keep the outgoing sheet still while Undo animates back to the prayer.
    val prayed = remember(day) { model.prayed }
    val next = remember(day, shelves, prayed) {
        nextReadings(shelves, prayed + day.key).firstOrNull { it.part?.series?.name == day.series.name }
    }
    val colors = MaterialTheme.colorScheme
    val n = day.number
    fun active() = current() && day.key in model.prayed

    Column(Modifier.fillMaxSize().systemBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
            .padding(horizontal = Space.edge, vertical = Space.section),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            ReadingFlourish()
            Text("Amen.", Modifier.padding(top = Space.row).semantics { heading() },
                style = Type.amen, textAlign = TextAlign.Center)
            Text(day.series.displayName(), Modifier.padding(top = Space.section * 1.5f),
                style = Type.section, textAlign = TextAlign.Center)
            Text(words("Day $n completed", "Tapos na ang araw $n"),
                Modifier.padding(top = Space.small).semantics { liveRegion = LiveRegionMode.Polite },
                style = Type.body, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(Space.section))
            DayProgress(day, prayed, next?.part?.number)
            Spacer(Modifier.height(Space.section))
            if (next == null) {
                val completion = when {
                    day.series.nextDay(prayed) != null -> words("All available days completed",
                        "Natapos ang lahat ng araw sa edisyong ito")
                    day.series.isNovena -> words("Novena completed", "Natapos ang nobena")
                    else -> words("All nine days completed", "Natapos ang siyam na araw")
                }
                Text(completion, style = Type.strong,
                    color = colors.primary, textAlign = TextAlign.Center)
            } else {
                NextIntention(next, n) { if (active()) openDay(next) }
            }
            if (onUndo != null) {
                Spacer(Modifier.height(Space.small))
                UndoDayMark {
                    if (active()) {
                        model.reading.toggle(day)
                        onUndo()
                    }
                }
            }
        }
        Primary(words("Return to Today", "Bumalik sa Ngayon"), R.drawable.ic_sun,
            Modifier.padding(horizontal = Space.edge).padding(bottom = Space.gap)
                .fillMaxWidth().heightIn(min = 62.dp)) {
            if (active()) {
                model.priorityDay = next?.part?.key
                model.to(Page.Tab.TODAY)
            }
        }
    }
}

@Composable
private fun NextIntention(item: Item, completedDay: Int, open: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val day = requireNotNull(item.part)
    val label = if (day.number < completedDay)
        words("First unfinished day · Day ${day.number}", "Unang di pa natapos · Araw ${day.number}")
    else words("Next", "Susunod") + " · " + day.positionLabel(item.language)
    Row(Modifier.widthIn(max = 380.dp).fillMaxWidth().press(open)
        .background(colors.surfaceContainer, Space.corner).padding(Space.row),
        horizontalArrangement = Arrangement.spacedBy(Space.gap),
        verticalAlignment = Alignment.CenterVertically) {
        if (!compactRows && !enlargedText) {
            Box(Modifier.size(44.dp).background(colors.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center) {
                Symbol(R.drawable.ic_calendar, 22.dp, colors.onPrimaryContainer)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(label, style = Type.label, color = colors.primary)
            Text(item.intentionTitle(), style = Type.strong)
        }
        Symbol(R.drawable.ic_chevron_right, 20.dp, colors.onSurfaceVariant)
    }
}
