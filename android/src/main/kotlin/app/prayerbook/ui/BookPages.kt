package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*

@Composable
internal fun ReaderTitle(text: String, compact: Boolean = false) {
    Text(text, Modifier.fillMaxWidth().semantics { heading() }, textAlign = TextAlign.Center,
        style = (if (compact) Type.compactHero else Type.hero).copy(lineBreak = LineBreak.Heading))
}

/** Aim for one or two balanced lines. Only step down from medium when it saves a line. */
@Composable
internal fun BookletCoverTitle(text: String) {
    if (enlargedText) {
        ReaderTitle(text, compact = true)
        return
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val measure = rememberTextMeasurer()
        fun lines(style: TextStyle) = measure.measure(text, style = style.copy(lineBreak = LineBreak.Heading),
            constraints = constraints, maxLines = 3).lineCount
        val style = when {
            lines(Type.hero) == 1 -> Type.hero
            lines(Type.smallHero) < lines(Type.compactHero) -> Type.smallHero
            else -> Type.compactHero
        }
        Text(text, Modifier.fillMaxWidth().semantics { heading() }, textAlign = TextAlign.Center,
            style = style.copy(lineBreak = LineBreak.Heading))
    }
}

@Composable
internal fun PageCaption(text: String) {
    Text(text, style = Type.counter, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun ReadingFlourish() {
    Icon(painterResource(R.drawable.reader_flourish), null,
        Modifier.size(125.dp, 31.dp), tint = MaterialTheme.colorScheme.primary)
}

/** The current position belongs to the reader, outside both turning pages. */
@Composable
internal fun StationPosition(item: Item) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = Space.edge)) {
        // Leave the prayer and its actions the vertical space on a short display.
        val short = maxHeight < 620.dp || enlargedText
        Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        }, horizontalAlignment = Alignment.CenterHorizontally) {
            val day = requireNotNull(item.part)
            if (!short) {
                Spacer(Modifier.height(Space.gap))
                StationPath(day)
                Spacer(Modifier.height(Space.small))
            }
            PageCaption(day.positionLabel(item.language))
        }
    }
}

@Composable
internal fun FamiliarPage(frame: BookFrame, compact: Boolean, quiet: Boolean, spoken: Int) {
    val gap = if (compact) Space.gap else Space.edge
    if (!quiet) {
        RadiantCross(Modifier.size(if (compact) 92.dp else 175.dp, if (compact) 60.dp else 116.dp))
        Spacer(Modifier.height(gap))
    }
    ReaderTitle(frame.item.title, compact)
    if (quiet) {
        Spacer(Modifier.height(Space.row))
        ReadingFlourish()
    }
    Spacer(Modifier.height(if (compact) Space.row else 32.dp))
    PrayerVerses(frame.item, frame.page, gap, compact, frame.leaf.lines, spoken, showRoles = !quiet, quiet = quiet)
}

@Composable
internal fun ExaminationPage(frame: BookFrame, compact: Boolean) {
    val passage = frame.page.first().text
    val end = passage.indexOf('?') + 1
    val lines = frame.leaf.lines
    VigilCandle(Modifier.height(if (compact) 138.dp else 239.dp).aspectRatio(292f / 258f))
    Spacer(Modifier.height(if (compact) Space.row else 32.dp))
    if (end > 0) {
        Text(passage.take(end), Modifier.widthIn(max = 360.dp).readerTextLine(lines, 0).semantics { heading() },
            style = (if (compact) Type.compactHero else Type.hero).copy(lineBreak = LineBreak.Heading),
            textAlign = TextAlign.Center,
            onTextLayout = { lines.measure(0, it) })
    }
    val rest = passage.drop(end).trim()
    if (rest.isNotEmpty()) {
        if (end > 0) Spacer(Modifier.height(Space.edge))
        Text(rest, Modifier.widthIn(max = 335.dp).readerTextLine(lines, 1),
            style = (if (end == 0) Type.distancePrayer else Type.prayer).copy(lineBreak = LineBreak.Heading),
            color = if (end == 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, onTextLayout = { lines.measure(1, it) })
    }
}

@Composable
internal fun PrivateProgress(index: Int, total: Int) {
    val step = words("Step ${index + 1} of $total", "Hakbang ${index + 1} sa $total")
    Column(Modifier.fillMaxWidth().padding(vertical = Space.small)
        .semantics(mergeDescendants = true) { stateDescription = step },
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.small)) {
            Symbol(R.drawable.ic_privacy_lock, 17.dp, MaterialTheme.colorScheme.onSurfaceVariant)
            PageCaption(words("Private · No history", "Pribado · Walang tala"))
        }
        if (total <= 9) DecadeProgress(index + 1, total) else PageCaption(step)
    }
}
