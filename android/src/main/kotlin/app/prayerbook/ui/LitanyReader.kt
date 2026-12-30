package app.prayerbook.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Cue

@Composable
internal fun LitanyMeter(item: Item, index: Int, count: Int, choose: (() -> Unit)?) {
    val fraction by animateFloatAsState((index + 1f) / count,
        MaterialTheme.motionScheme.fastEffectsSpec(), label = "invocations")
    val hint = words("Choose an invocation", "Pumili ng pagsamo")
    val tap = if (choose == null) Modifier else Modifier.semantics {
        onClick(label = hint, action = null)
    }.press(choose)
    val ink = if (choose == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
    BoxWithConstraints(Modifier.fillMaxWidth().then(tap).heightIn(min = Space.touch)
        .padding(horizontal = Space.edge, vertical = Space.small), contentAlignment = Alignment.Center) {
        val labelLimit = maxWidth * .72f
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
            Text(item.language.invocationLabel(index + 1, count), Modifier.widthIn(max = labelLimit),
                style = Type.counter, color = ink)
            LinearProgressIndicator(progress = { fraction }, gapSize = 0.dp, drawStopIndicator = {},
                modifier = Modifier.weight(1f).height(6.dp).clearAndSetSemantics {})
            if (choose != null) Symbol(R.drawable.ic_chevron_right, 16.dp, ink)
        }
    }
}

private val MinimumInvocation = 122.dp

/** Keep the same list mounted when the footer, a neighboring row or a swipe changes the invocation. */
@Composable
internal fun LitanyPage(frame: BookFrame, go: (Int) -> Unit) {
    val leaf = frame.leaf
    val index = leaf.index
    val pages = frame.layout.pages
    val position = key(frame.item.id) { rememberInvocationPosition(index) }
    val colors = MaterialTheme.colorScheme
    val contrast = LocalContrast.current
    val move by rememberUpdatedState(go)
    val scrollable = leaf.scroll.maxValue > 0
    val swipe = if (scrollable) Modifier else Modifier.pointerInput(index, pages.size) {
        var distance = 0f
        detectVerticalDragGestures(
            onDragStart = { distance = 0f },
            onVerticalDrag = { _, delta -> distance += delta },
            onDragEnd = {
                val threshold = 35.dp.toPx()
                if (distance < -threshold && index < pages.lastIndex) move(index + 1)
                if (distance > threshold && index > 0) move(index - 1)
            }
        )
    }
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = Space.edge).clipToBounds()) {
        // Include two extra rows on each side for a retargeted slide, even on a tall tablet.
        val radius = (maxHeight / MinimumInvocation / 2).toInt() + 3
        val window = maxOf(0, index - radius)..minOf(pages.lastIndex, index + radius)
        val target = index - window.first
        val edge = colors.surface
        val clear = edge.copy(alpha = 0f)
        Layout(modifier = Modifier.fillMaxWidth().readerLineBounds(leaf.scroll, leaf.lines)
            .then(swipe).verticalScroll(leaf.scroll, enabled = scrollable)
            .heightIn(min = maxHeight).padding(bottom = readerTrailingInset).clipToBounds(),
            content = {
                Box(Modifier.background(colors.primaryContainer, Space.floating))
                for (i in window) key(i) {
                    Invocation(pages[i], leaf.lines.takeIf { i == index },
                        divider = i > 0 && i != index && i != index + 1) { move(i) }
                }
                Box(Modifier.background(Brush.verticalGradient(
                    0f to edge, .15f to clear, .85f to clear, 1f to edge
                )))
            }
        ) { children, bounds ->
            val natural = bounds.copy(minHeight = 0)
            val rows = List(window.count()) { children[it + 1].measure(natural) }
            val track = LitanyTrack(IntArray(rows.size) { rows[it].height }, bounds.minHeight,
                target, position.value - window.first)
            val paper = children.first().measure(Constraints.fixed(bounds.maxWidth, track.highlight))
            val mask = children.last().measure(Constraints.fixed(bounds.maxWidth, track.height))
            layout(bounds.maxWidth, track.height) {
                paper.placeRelative(0, (track.height - paper.height) / 2)
                rows.forEachIndexed { i, row ->
                    val y = track.top[i]
                    if (i != target && (track.fullPage || y >= track.height || y + row.height <= 0))
                        return@forEachIndexed
                    val scale = track.scale(i)
                    row.placeRelativeWithLayer(0, y) {
                        scaleX = scale
                        scaleY = scale
                    }
                }
                if (!track.fullPage && !contrast) mask.placeRelative(0, 0)
            }
        }
    }
}

@Composable
private fun Invocation(pair: List<Cue>, lines: ReaderLines?, divider: Boolean, select: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val ink by animateColorAsState(if (lines != null) colors.onPrimaryContainer else colors.onSurfaceVariant,
        MaterialTheme.motionScheme.defaultEffectsSpec(), label = "invocation ink")
    val interaction = if (lines != null) Modifier.semantics(mergeDescendants = true) {
        heading()
        selected = true
        liveRegion = LiveRegionMode.Polite
    } else Modifier.press(select)
    val rule = if (!divider) Modifier else Modifier.drawBehind {
        drawLine(colors.outlineVariant, Offset(size.width * .16f, 0f), Offset(size.width * .84f, 0f), 1.dp.toPx())
    }
    val origin = if (lines == null) Modifier else Modifier.readerTextOrigin(lines)
    Column(Modifier.fillMaxWidth().heightIn(min = MinimumInvocation).then(interaction).then(rule)
        .padding(horizontal = Space.section, vertical = 26.dp).then(origin),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // A previously visible neighbor needs fresh line metrics when it becomes the active page.
        key(lines) {
            Text(pair.first().text, Modifier.readerTextLine(lines, 0), style = Type.invocation,
                color = ink, textAlign = TextAlign.Center, onTextLayout = { lines?.measure(0, it) })
            Text(pair.last().text, Modifier.readerTextLine(lines, 1), style = Type.invocationResponse,
                color = ink, textAlign = TextAlign.Center, onTextLayout = { lines?.measure(1, it, keepThrough = 1) })
        }
    }
}
