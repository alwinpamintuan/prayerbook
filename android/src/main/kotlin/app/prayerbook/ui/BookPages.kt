package app.prayerbook.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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
import prayerbook.core.Language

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
internal fun ReadingPosition(item: Item, book: BookLayout, index: Int) {
    if (book.style != BookStyle.ANGELUS && book.style != BookStyle.STATION) return
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = Space.edge)) {
        // Leave the prayer and its actions the vertical space on a short display.
        val short = maxHeight < 620.dp || enlargedText
        Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        }, horizontalAlignment = Alignment.CenterHorizontally) {
            if (book.style == BookStyle.STATION) {
                val day = requireNotNull(item.part)
                if (!short) {
                    Spacer(Modifier.height(Space.gap))
                    StationPath(day)
                    Spacer(Modifier.height(Space.small))
                }
                PageCaption(day.positionLabel(item.language))
            } else {
                val chapter = book.chapter(index)
                if (!short) DecadeProgress(chapter + 1, count = 4)
                PageCaption(item.language.angelusChapter(chapter))
            }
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
internal fun AngelusPage(frame: BookFrame, compact: Boolean) {
    val (item, book, leaf) = frame
    val index = leaf.index
    val chapter = book.chapter(index)
    val verse = index < 6 && index % 2 == 0
    val closing = index == book.pages.lastIndex
    val intercession = index == 6
    if (verse) {
        Spacer(Modifier.height(if (compact) Space.gap else Space.section))
        val height = when {
            compact -> 130.dp
            item.language == Language.FIL -> 230.dp
            else -> 250.dp
        }
        Box(Modifier.fillMaxWidth().height(height), contentAlignment = Alignment.Center) {
            AngelusArt(chapter)
        }
    } else {
        Spacer(Modifier.height(if (compact) Space.row else 36.dp))
        // The intercession opens with its own invocation, so let the leader speak it once.
        if (!intercession) {
            val title = if (closing) frame.page.first().title else words("Hail Mary", "Aba Ginoong Maria")
            ReaderTitle(title, compact)
        }
        if (!compact) {
            if (!intercession) Spacer(Modifier.height(Space.row))
            ReadingFlourish()
        }
    }
    Spacer(Modifier.height(if (compact) Space.row else 28.dp))
    PrayerVerses(item, frame.page, if (compact) Space.gap else Space.section, compact, leaf.lines,
        distance = (verse || intercession) && !compact)
}

/** The full encounter, Mary's response, then a closer view of the two faces. */
@Composable
private fun AngelusArt(chapter: Int) {
    if (chapter == 0) {
        MysteryArt("rosary-joyful", 1)
        return
    }
    val mary = chapter == 1
    val zoom = if (mary) 2.72f else 1.95f
    Image(painterResource(R.drawable.annunciation), null, contentScale = ContentScale.Crop,
        alignment = BiasAlignment(0f, -.12f),
        modifier = Modifier.widthIn(max = 480.dp).fillMaxSize().clip(Space.large).graphicsLayer {
            scaleX = zoom
            scaleY = zoom
            transformOrigin = if (mary) TransformOrigin(1f, .40f) else TransformOrigin(.88f, .49f)
        })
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
