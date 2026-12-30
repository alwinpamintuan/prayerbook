package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Cue
import prayerbook.core.Voice

/** Outgoing pages keep their own text and scroll position until the turn finishes. */
internal data class FocusFrame(val reading: RoutineReading, val step: Int, val leaf: Leaf)

@Composable
internal fun FocusPage(frame: FocusFrame, jump: (Int) -> Unit) {
    val (reading, _, leaf) = frame
    val item = reading.item
    val book = reading.book
    if (book?.style == BookStyle.LITANY) {
        LitanyPage(BookFrame(item, book, leaf), jump)
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize().readerLineBounds(leaf.scroll, leaf.lines)) {
        val compact = maxHeight < 510.dp || enlargedText
        val page = Modifier.fillMaxWidth().verticalScroll(leaf.scroll)
            .heightIn(min = maxHeight).padding(bottom = readerTrailingInset)
        if (book?.style == BookStyle.ANGELUS) {
            Column(page.padding(horizontal = Space.edge), horizontalAlignment = Alignment.CenterHorizontally) {
                AngelusPage(BookFrame(item, book, leaf), compact)
            }
        } else {
            FocusPrayer(reading, leaf, compact, page.padding(horizontal = Space.section))
        }
    }
}

@Composable
private fun FocusPrayer(reading: RoutineReading, leaf: Leaf, compact: Boolean, modifier: Modifier) {
    val item = reading.item
    val verses = reading.pages[leaf.index]
    val cue = verses.first()
    val chapletBead = item.id == "chaplet" && cue.bead > 0
    val sign = cue.id == "sign-lead"
    val announcing = cue.mystery == cue.text
    val closing = reading.devotion?.closingCount(leaf.index)
    val heading = when {
        announcing -> cue.text
        chapletBead -> item.decadeName(cue)
        closing != null -> cue.title + item.language.pick(" · $closing of 3", " · $closing sa 3")
        item.isBeadDevotion -> cue.title
        else -> item.title
    }
    val cross = sign || chapletBead || !item.isBeadDevotion

    // Measure the words first. A decorative cross or flourish must never create a Read more step.
    Layout(modifier = modifier, content = {
        ReaderTitle(heading, compact || chapletBead)
        Column(Modifier.fillMaxWidth().readerTextOrigin(leaf.lines)) {
            when {
                announcing -> Text(words("Pause to reflect on this mystery.", "Pagnilayan ang misteryong ito."),
                    Modifier.fillMaxWidth(), style = Type.prayer, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center)
                chapletBead || sign -> CenteredVerses(verses, leaf.lines, chapletBead)
                else -> PrayerVerses(item, verses, Space.edge, compact, leaf.lines, showRoles = false)
            }
        }
        if (cross) RadiantCross(Modifier.aspectRatio(208f / 132f)) else ReadingFlourish()
    }) { children, bounds ->
        val natural = bounds.copy(minWidth = 0, minHeight = 0)
        val title = children[0].measure(natural)
        val words = children[1].measure(natural)
        val before = if (cross) Space.edge.roundToPx() else Space.row.roundToPx()
        val after = if (cross) Space.section.roundToPx() else 32.dp.roundToPx()
        val textHeight = title.height + words.height
        val room = bounds.minHeight - textHeight - before - after
        val decoration = when {
            !cross -> children[2].measure(natural).takeIf { it.height <= room }
            room >= Space.touch.roundToPx() ->
                children[2].measure(natural.copy(maxHeight = minOf(room, 116.dp.roundToPx())))
            else -> null
        }
        val content = textHeight + if (decoration != null) before + after + decoration.height else Space.row.roundToPx()
        val height = maxOf(content, bounds.minHeight)
        layout(bounds.maxWidth, height) {
            // A short morning prayer should not settle far below its longer neighbours.
            val centered = (height - content) / 2
            val top = if (item.isBeadDevotion) centered else minOf(centered, height / 9)
            val ornament = if (decoration != null && cross) decoration.height + before else 0
            title.placeRelative((bounds.maxWidth - title.width) / 2, top + ornament)
            if (decoration != null) {
                val y = if (cross) top else top + title.height + before
                decoration.placeRelative((bounds.maxWidth - decoration.width) / 2, y)
            }
            words.placeRelative(0, top + content - words.height)
        }
    }
}

@Composable
private fun CenteredVerses(verses: List<Cue>, lines: ReaderLines, distance: Boolean) {
    val colors = MaterialTheme.colorScheme
    verses.forEachIndexed { index, cue ->
        if (index > 0) Spacer(Modifier.height(Space.edge))
        val response = cue.voice == Voice.RESPONSE
        val style = when {
            response -> Type.ritualResponse
            distance -> Type.distancePrayer
            else -> Type.prayer
        }
        Text(cue.text, Modifier.fillMaxWidth().readerTextLine(lines, index),
            style = style.copy(lineBreak = LineBreak.Heading), textAlign = TextAlign.Center,
            color = if (response) colors.primary else colors.onSurface,
            onTextLayout = { lines.measure(index, it) })
    }
}
