package app.prayerbook.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.design.*
import prayerbook.core.*

private data class Passage(val section: BookletSection, val number: Int, val leaf: Leaf, val turn: Int)

@Composable
internal fun BookletPassage(
    section: BookletSection, number: Int, leaf: Leaf, turn: Int, mystery: Mystery,
    group: Boolean, timers: BookletTimers, modifier: Modifier,
) {
    MotionContent(Passage(section, number, leaf, turn), modifier.clipToBounds(),
        contentKey = { it.number to it.turn },
        transitionSpec = {
            pageTurn(if (targetState.number == initialState.number) targetState.turn > initialState.turn
                else targetState.number > initialState.number)
        }, label = "booklet prayer") { (part, _, shown) ->
        BoxWithConstraints(Modifier.fillMaxSize().readerLineBounds(shown.scroll, shown.lines)) {
            val page = part.pages[shown.index]
            val cue = page.first()
            val content = Modifier.fillMaxWidth().verticalScroll(shown.scroll).heightIn(min = maxHeight)
                .padding(bottom = readerTrailingInset)
            if (part.kind == BookletKind.ROSARY && cue.mystery == cue.text) {
                IllustratedReading(content, 226.dp, header = {},
                    art = { MysteryArt("rosary-${mystery.name.lowercase()}", cue.decade) }) {
                    Spacer(Modifier.height(Space.section))
                    PageCaption(LocalLanguage.current.mysteryTitle(cue.decade))
                    Spacer(Modifier.height(Space.small))
                    ReaderTitle(cue.text)
                    Spacer(Modifier.height(Space.row))
                    ReadingFlourish()
                }
            } else {
                val compact = enlargedText || maxHeight < 480.dp
                BookletText(part, page, shown.lines, group, compact, timers, content.padding(horizontal = Space.edge))
            }
        }
    }
}

/** Fit artwork into the space left after measuring the prayer. Decorations never force a page turn. */
@Composable
private fun BookletText(
    section: BookletSection, page: List<Cue>, lines: ReaderLines, group: Boolean,
    compact: Boolean, timers: BookletTimers, modifier: Modifier,
) {
    val pause = section.kind == BookletKind.PAUSE
    val rosary = section.kind == BookletKind.ROSARY
    val title = if (rosary) page.first().title else section.title
    val station = section.kind == BookletKind.STATION
    val motif = when {
        station -> null
        page.first().id == "sign-lead" -> BookletArt.CROSS
        else -> section.art
    }
    val adoration = motif == BookletArt.HOST && (!pause || section.minutes > 0)
    val artHeight = when (motif) {
        BookletArt.CANDLE -> if (pause) 216.dp else 140.dp
        BookletArt.LILY -> if (pause) 216.dp else 96.dp
        BookletArt.DOVE -> 140.dp
        BookletArt.CROSS -> 124.dp
        BookletArt.HOST -> if (pause) 216.dp else 126.dp
        BookletArt.WAY -> 160.dp
        null -> 0.dp
    }
    Layout(modifier = modifier, content = {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            if (section.subtitle.isNotEmpty()) {
                Text(section.subtitle, style = Type.counter, textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(Space.small))
            }
            ReaderTitle(title, compact || station || (adoration && !pause) || title.length > 25)
        }
        Column(Modifier.fillMaxWidth().readerTextOrigin(lines)) {
            if (station) StationVerses(page, lines, group)
            else BookletVerses(section, page, lines, group, compact)
            if (section.minutes > 0) key(section.id) { BookletTimer(section.minutes, section.id, timers) }
        }
        if (station) StationMarker(section.station) else ReadingFlourish()
        when (motif) {
            BookletArt.CANDLE -> VigilCandle(Modifier.aspectRatio(292f / 252f))
            BookletArt.DOVE -> PeaceDove(Modifier.aspectRatio(292f / 236f))
            BookletArt.LILY -> IntentionLily(Modifier.aspectRatio(238f / 155f))
            BookletArt.CROSS -> RadiantCross(Modifier.aspectRatio(208f / 132f))
            BookletArt.HOST -> EucharisticHost(Modifier.aspectRatio(250f / 258f))
            BookletArt.WAY -> CrossPrint(hour = false, modifier = Modifier.fillMaxSize().clip(Space.large))
            null -> Unit
        }
    }) { children, constraints ->
        val natural = constraints.copy(minWidth = 0, minHeight = 0)
        val heading = children[0].measure(natural)
        val verses = children[1].measure(natural)
        val available = constraints.minHeight - heading.height - verses.height
        val gap = when {
            compact -> Space.gap
            station -> Space.row
            adoration -> Space.section
            else -> Space.edge
        }.roundToPx()
        val flourish = if (compact || pause || station || motif != null || section.kind == BookletKind.RESPONSE) null
            else children[2].measure(natural).takeIf { it.height + 2 * gap <= available }
        val middle = if (flourish == null) gap else 2 * gap + flourish.height
        val artGap = when {
            pause -> gap * 2
            adoration -> Space.row.roundToPx()
            else -> gap
        }
        val room = minOf(artHeight.roundToPx(), available - middle - artGap)
        val minimum = if (motif == BookletArt.WAY) 84.dp else Space.touch
        val art = when {
            station && !compact && available >= middle + artGap + Space.touch.roundToPx() -> children[2].measure(natural)
            room >= minimum.roundToPx() -> children[3].measure(natural.copy(maxHeight = room))
            else -> null
        }
        val above = if (art == null) 0 else art.height + artGap
        val block = above + heading.height + middle + verses.height
        val height = maxOf(block, constraints.minHeight)
        layout(constraints.maxWidth, height) {
            val centered = (height - block) / 2
            val top = if (adoration) minOf(centered, gap) else centered
            art?.placeRelative((constraints.maxWidth - art.width) / 2, top)
            heading.placeRelative(0, top + above)
            flourish?.placeRelative((constraints.maxWidth - flourish.width) / 2, top + above + heading.height + gap)
            verses.placeRelative(0, top + block - verses.height)
        }
    }
}

@Composable
internal fun speakerLabel(reply: Boolean, reader: Boolean = false): String = when {
    reply -> words("All", "Lahat")
    reader -> words("Reader", "Tagabasa")
    else -> words("Leader", "Namumuno")
}

@Composable
private fun BookletVerses(
    section: BookletSection, page: List<Cue>, lines: ReaderLines, group: Boolean, compact: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val roles = group && page.any { it.voice == Voice.RESPONSE } && page.any { it.voice == Voice.LEAD }
    val phase = section.art == BookletArt.HOST && section.minutes > 0
    val inset = if (compact) Space.gap else Space.edge
    val tint = if (LocalContrast.current) colors.primaryContainer else lerp(colors.surface, colors.primaryContainer, .58f)
    page.forEachIndexed { i, cue ->
        val start = roles && page.getOrNull(i - 1)?.voice != cue.voice
        val reply = roles && cue.voice == Voice.RESPONSE
        val card = reply && section.kind == BookletKind.RESPONSE
        if (i > 0) Spacer(Modifier.height(if (start && !compact) Space.section else Space.row))
        if (start) {
            val label = speakerLabel(reply, section.reader)
            val header = if (card) Modifier.background(tint,
                RoundedCornerShape(topStart = Space.section, topEnd = Space.section))
                .padding(top = inset, start = inset, end = inset) else Modifier
            Text(label, Modifier.fillMaxWidth().then(header).readerTextLine(lines, 2 * i).semantics { heading() },
                style = Type.action, onTextLayout = { lines.measure(2 * i, it, keepThrough = if (reply) 2 * i + 1 else null) },
                color = if (card) colors.onPrimaryContainer else if (reply) colors.primary else colors.onSurfaceVariant)
        }
        val background = if (card) Modifier.background(tint,
            RoundedCornerShape(bottomStart = Space.section, bottomEnd = Space.section))
            .padding(start = inset, end = inset, bottom = inset) else Modifier
        val text = Modifier.fillMaxWidth().then(background)
            .padding(top = if (start) Space.small else 0.dp).readerTextLine(lines, 2 * i + 1)
        Text(cue.text, text,
            textAlign = if (section.kind == BookletKind.PAUSE) TextAlign.Center else TextAlign.Start,
            style = when {
                phase -> Type.strong
                reply -> Type.invocationResponse
                else -> Type.prayer
            },
            color = when {
                phase -> colors.onSurfaceVariant
                card -> colors.onPrimaryContainer
                reply -> colors.primary
                else -> colors.onSurface
            },
            onTextLayout = {
                val body = 2 * i + 1
                lines.measure(body, it, keepThrough = if (!roles && cue.voice == Voice.RESPONSE) body else null)
            })
    }
}
