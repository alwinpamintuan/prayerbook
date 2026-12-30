package app.prayerbook.ui

import android.animation.ValueAnimator
import android.os.SystemClock
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.BeadTimer
import app.prayerbook.model.Item
import kotlinx.coroutines.delay
import prayerbook.core.Cue
import prayerbook.core.Voice
import kotlin.math.cos
import kotlin.math.sin

/** Measure the prayer before allocating space for its counter. Long translations, larger
 * type and narrow windows take space from the dial before they require another page. */
@Composable
internal fun HandsFreePage(
    item: Item,
    cues: List<Cue>,
    timer: BeadTimer,
    scroll: ScrollState,
    lines: ReaderLines,
    countOnly: Boolean,
    linkedDay: Int?,
    modifier: Modifier,
    choose: () -> Unit,
) {
    val first = cues.first()
    val chooseLabel = words("Choose a bead", "Pumili ng butil")
    BoxWithConstraints(modifier.fillMaxWidth()) {
        Layout(
            modifier = Modifier.fillMaxWidth().readerLineBounds(scroll, lines).verticalScroll(scroll)
                .heightIn(min = maxHeight).padding(bottom = readerTrailingInset),
            content = {
                Box { DevotionHeading(item, first, linkedDay) }
                Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge).readerTextOrigin(lines),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    val chaplet = item.id == "chaplet"
                    if (countOnly) {
                        Text(item.beadTitle(first), Modifier.semantics { heading() },
                            style = if (enlargedText) Type.section else Type.compactHero,
                            textAlign = TextAlign.Center)
                        return@Column
                    }
                    if (!chaplet) {
                        Text(first.title, Modifier.padding(bottom = Space.gap).semantics { heading() },
                            style = Type.compactHero, textAlign = TextAlign.Center)
                    }
                    cues.forEachIndexed { i, cue ->
                        if (i > 0) Spacer(Modifier.height(if (chaplet) Space.section else Space.row))
                        val response = cue.voice == Voice.RESPONSE
                        val style = when {
                            chaplet && response -> Type.distanceResponse
                            chaplet -> Type.distancePrayer
                            response -> Type.response
                            else -> Type.prayer
                        }
                        Text(cue.text, Modifier.fillMaxWidth().readerTextLine(lines, i),
                            onTextLayout = { lines.measure(i, it) }, style = style.copy(lineBreak = LineBreak.Heading),
                            color = if (response) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            textAlign = if (chaplet) TextAlign.Center else TextAlign.Start)
                    }
                }
                BeadHalo(timer, Modifier.semantics { onClick(label = chooseLabel, action = null) }.press(choose))
                Text(words("On longer pages, start each bead after reading. Count only advances automatically.",
                    "Sa mahabang pahina, simulan ang bawat butil pagkabasa. Kusang lilipat sa Bilang lang."),
                    Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.gap),
                    textAlign = TextAlign.Center, style = Type.detail,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            },
        ) { children, bounds ->
            val natural = bounds.copy(minWidth = 0, minHeight = 0)
            val header = children[0].measure(natural)
            val words = children[1].measure(natural)
            val gap = Space.gap.roundToPx()
            val free = bounds.minHeight - header.height - words.height
            val limit = if (countOnly) 336.dp else 228.dp
            val side = (free - 2 * gap).coerceIn(0, limit.roundToPx()).coerceAtMost(bounds.maxWidth)
            val compact = side < (if (countOnly) 108.dp else 132.dp).toPx() * fontScale
            val dial = children[2].measure(
                if (compact) natural.copy(minWidth = bounds.maxWidth, maxWidth = bounds.maxWidth)
                else Constraints.fixed(side, side)
            )
            // Determine whether the original prayer fits before adding the paging hint.
            // The explanation must never create the very overflow it describes.
            val paged = free + readerTrailingInset.roundToPx() < dial.height + 2 * gap
            val hint = if (!countOnly && paged) children[3].measure(natural) else null
            val space = maxOf(gap, (free - dial.height) / 3)
            val textY = header.height + dial.height + 2 * space + (hint?.height ?: 0)
            layout(bounds.maxWidth, maxOf(bounds.minHeight, textY + words.height)) {
                header.placeRelative((bounds.maxWidth - header.width) / 2, 0)
                dial.placeRelative((bounds.maxWidth - dial.width) / 2, header.height + space)
                hint?.placeRelative(0, textY - hint.height)
                words.placeRelative(0, textY)
            }
        }
    }
}

/** Ten fixed stops around the outside, elapsed time for just this bead inside.
 * Read the fraction during drawing only, so the page never remeasures on a tick. */
@Composable
internal fun BeadHalo(timer: BeadTimer, modifier: Modifier) {
    val label = words("Bead ${timer.bead} of 10", "Butil ${timer.bead} sa 10")
    val colors = MaterialTheme.colorScheme
    val progress = remember(timer) { mutableFloatStateOf(timer.progress(SystemClock.elapsedRealtime())) }
    if (timer.running) LaunchedEffect(timer) {
        val period = if (ValueAnimator.areAnimatorsEnabled()) 40L else 1_000L
        while (progress.floatValue < 1f) {
            delay(period)
            progress.floatValue = timer.progress(SystemClock.elapsedRealtime())
        }
    }
    BoxWithConstraints(modifier.clearAndSetSemantics {
        contentDescription = label
        liveRegion = LiveRegionMode.Polite
    }, contentAlignment = Alignment.Center) {
        if (!constraints.hasBoundedHeight) {
            Column(Modifier.padding(horizontal = Space.section).heightIn(min = Space.touch),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = Type.section.copy(fontFeatureSettings = "tnum"),
                    textAlign = TextAlign.Center, color = colors.primary)
                Spacer(Modifier.height(Space.small))
                LinearProgressIndicator(progress = { progress.floatValue }, modifier = Modifier.fillMaxWidth())
            }
            return@BoxWithConstraints
        }
        Box(Modifier.fillMaxSize(.733f).background(colors.primaryContainer, Emblems.rosette))
        val travel = if (ValueAnimator.areAnimatorsEnabled()) animateFloatAsState(
            timer.bead.toFloat(), MaterialTheme.motionScheme.fastSpatialSpec(), label = "paced bead"
        ) else null
        Canvas(Modifier.fillMaxSize()) {
            val unit = size.minDimension / 228f
            val radius = 98f * unit
            val line = Stroke(1.6f * unit)
            val active = (travel?.value ?: timer.bead.toFloat()).coerceIn(1f, 10f)
            fun position(number: Float): Offset {
                val angle = Math.toRadians(36.0 * (number - .5))
                return center + Offset(sin(angle).toFloat(), -cos(angle).toFloat()) * radius
            }
            drawCircle(colors.outlineVariant, radius, style = line)
            val edge = center - Offset(radius, radius)
            val diameter = Size(radius * 2, radius * 2)
            drawArc(colors.primary, -72f, 36f * (active - 1), false, edge, diameter, style = line)
            for (n in 1..10) {
                val point = position(n.toFloat())
                if (n <= active) {
                    drawCircle(colors.primary, 7f * unit, point)
                } else {
                    drawCircle(colors.surfaceContainerHighest, 7f * unit, point)
                    drawCircle(colors.onSurfaceVariant, 7f * unit, point, style = line)
                }
            }
            val marker = position(active)
            drawCircle(colors.primary, 12f * unit, marker)
            drawCircle(colors.onPrimary, 4.3f * unit, marker)
            val inner = 66f * unit
            val stroke = Stroke(width = 5f * unit, cap = StrokeCap.Round)
            drawCircle(colors.surface, inner, style = stroke)
            drawArc(colors.primary, -90f, 360f * progress.floatValue, false,
                center - Offset(inner, inner), Size(2 * inner, 2 * inner), style = stroke)
        }
        val fontScale = LocalDensity.current.fontScale
        val numberStyle = when {
            maxWidth >= 202.dp * fontScale -> Type.material.displayLargeEmphasized
            maxWidth >= 156.dp * fontScale -> Type.material.displayMediumEmphasized
            maxWidth >= 126.dp * fontScale -> Type.banner
            else -> Type.title
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(timer.bead.toString(), style = numberStyle.copy(fontFeatureSettings = "tnum"),
                color = colors.onPrimaryContainer, maxLines = 1)
            Text(words("of 10", "sa 10"), style = Type.counter, color = colors.onPrimaryContainer)
        }
    }
}

@Composable
internal fun BeadTransport(running: Boolean, previous: () -> Unit, next: () -> Unit, toggle: () -> Unit) {
    val compact = enlargedText || !fitsTextRow(360.dp)
    val colors = MaterialTheme.colorScheme
    val shapes = ButtonDefaults.shapes(CircleShape, pressedShape = Space.corner)
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.gap)
        .height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val side = Modifier.width(if (compact) 56.dp else 76.dp).fillMaxHeight().heightIn(min = Space.touch)
        val tone = ButtonDefaults.buttonColors(colors.secondaryContainer, colors.onSecondaryContainer)
        Button(onClick = previous, modifier = side, colors = tone, shapes = shapes,
            contentPadding = PaddingValues(Space.small)) {
            Symbol(R.drawable.ic_pace_previous, 25.dp, label = words("Previous", "Nakaraan"))
        }
        Button(onClick = toggle, modifier = Modifier.weight(1f).heightIn(min = 62.dp),
            shapes = shapes, contentPadding = PaddingValues(Space.small)) {
            if (!compact) {
                Symbol(if (running) R.drawable.ic_pause else R.drawable.ic_play, 20.dp)
                Spacer(Modifier.width(Space.small))
            }
            Text(if (running) words("Pause", if (compact) "Ihinto" else "Ihinto muna") else words("Start", "Simulan"),
                style = Type.action, textAlign = TextAlign.Center)
        }
        Button(onClick = next, modifier = side, colors = tone, shapes = shapes,
            contentPadding = PaddingValues(Space.small)) {
            Symbol(R.drawable.ic_pace_next, 25.dp, label = words("Next", "Susunod"))
        }
    }
}
