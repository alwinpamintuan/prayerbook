package app.prayerbook.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.prayerbook.R
import app.prayerbook.design.*
import prayerbook.pack.Seal

/** Give the words their natural height first. If even a small picture won't fit beside
 * large type, the surrounding reader scrolls the whole scene. */
@Composable
internal fun IllustratedReading(
    modifier: Modifier,
    maxArtHeight: Dp,
    header: @Composable () -> Unit,
    art: @Composable () -> Unit,
    alignToHeading: Boolean = false,
    reading: @Composable ColumnScope.() -> Unit,
) {
    Layout(modifier = modifier.fillMaxWidth(), content = {
        Box { header() }
        Box(Modifier.padding(horizontal = Space.edge), contentAlignment = Alignment.Center) { art() }
        Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge),
            horizontalAlignment = Alignment.CenterHorizontally, content = reading)
    }) { children, bounds ->
        val natural = bounds.copy(minWidth = 0, minHeight = 0)
        val heading = children[0].measure(natural)
        val text = children[2].measure(natural)
        val available = bounds.minHeight - heading.height - text.height
        val gap = Space.row.roundToPx()
        val height = (available - 2 * gap).coerceAtLeast(112.dp.roundToPx()).coerceAtMost(maxArtHeight.roundToPx())
        val illustration = children[1].measure(Constraints.fixed(bounds.maxWidth, height))
        val inset = maxOf(gap, (available - height) / 2)
        val top = heading.height + if (alignToHeading) minOf(inset, 22.dp.roundToPx()) else inset
        layout(bounds.maxWidth, maxOf(bounds.minHeight, top + height + text.height)) {
            heading.placeRelative((bounds.maxWidth - heading.width) / 2, 0)
            illustration.placeRelative(0, top)
            text.placeRelative(0, top + height)
        }
    }
}

// Use the same image for the announcement and its decade. Where there is no painting
// of the event, use a devotional detail or symbol (e.g. the flames for Pentecost).
private val rosaryArt = mapOf(
    "rosary-joyful" to listOf(R.drawable.annunciation, R.drawable.everyday, R.drawable.family,
        R.drawable.novenas, R.drawable.book),
    "rosary-luminous" to listOf(R.drawable.luminous, R.drawable.marian, R.drawable.healing,
        Seal.EVERYDAY.illustration, Seal.EUCHARIST.illustration),
    "rosary-sorrowful" to listOf(R.drawable.sorrowful, R.drawable.mary, Seal.MERCY.illustration,
        R.drawable.stations, Seal.STATIONS.illustration),
    "rosary-glorious" to listOf(R.drawable.glorious, R.drawable.litanies, Seal.NOVENAS.illustration,
        R.drawable.marian, Seal.MARIAN.illustration),
)

@DrawableRes
internal fun mysteryIllustration(id: String, decade: Int): Int =
    if (id == "chaplet") Seal.MERCY.illustration
    else rosaryArt[id]?.getOrNull(decade - 1) ?: Seal.ROSARY.illustration

/** A chapter plate opens the complete local painting without changing the reading position. */
@Composable
internal fun MysteryPlate(id: String, title: String, reference: String) {
    val art = mysteryIllustration(id, 1)
    var open by rememberSaveable(id) { mutableStateOf(false) }
    val view = words("View painting", "Tingnan ang larawan")
    val scrim = MaterialTheme.colorScheme.scrim
    Box(Modifier.widthIn(max = 480.dp).fillMaxSize().clip(Space.corner)
        .semantics { contentDescription = "$view · $title" }.press { open = true }) {
        // Show the exchange between both figures in the Annunciation even in the shallower Filipino crop.
        val bias = when (art) {
            R.drawable.sorrowful, R.drawable.glorious -> -.66f
            R.drawable.luminous -> -.58f
            else -> -.16f
        }
        Artwork(art, Modifier.matchParentSize(), alignment = BiasAlignment(0f, bias))
        Box(Modifier.align(Alignment.BottomEnd).padding(Space.gap).background(scrim.copy(alpha = .72f), CircleShape)
            .size(36.dp), contentAlignment = Alignment.Center) {
            Symbol(R.drawable.ic_focus, 18.dp, Color.White)
        }
    }
    if (open) Dialog(onDismissRequest = { open = false },
        properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(scrim).safeDrawingPadding().padding(vertical = Space.small),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.align(Alignment.End).padding(end = Space.gap)) {
                RoundAction(R.drawable.ic_x, words("Close", "Isara"), tonal = false, tint = Color.White) { open = false }
            }
            Image(printPainter(art), title, Modifier.fillMaxWidth().weight(1f), contentScale = ContentScale.Fit)
            Text(title, Modifier.padding(horizontal = Space.edge, vertical = Space.gap),
                style = Type.smallHero, color = Color.White, textAlign = TextAlign.Center)
            Text(reference, Modifier.padding(bottom = Space.row), style = Type.label, color = Color.White)
        }
    }
}

@Composable
internal fun MysteryArt(id: String, decade: Int) {
    val frame = Modifier.widthIn(max = 480.dp).fillMaxSize().clip(Space.large)
    val illustration = mysteryIllustration(id, decade)
    if (illustration == R.drawable.annunciation) {
        // Favor the upper half so both faces remain in view on a short, wide display.
        Image(printPainter(R.drawable.annunciation), null, contentScale = ContentScale.Crop,
            alignment = BiasAlignment(0f, -.19f),
            modifier = frame.graphicsLayer {
                scaleX = 1.305f
                scaleY = 1.305f
                transformOrigin = TransformOrigin(1f, .56f)
            })
    } else {
        // The square portraits put the face high in the frame. Crop the robes first.
        val verticalBias = when (illustration) {
            R.drawable.sorrowful, R.drawable.glorious -> -.78f
            R.drawable.luminous -> -.58f
            R.drawable.mary -> -.34f
            R.drawable.everyday, R.drawable.family, R.drawable.novenas, R.drawable.marian,
            R.drawable.healing, R.drawable.stations, R.drawable.litanies -> -.65f
            else -> 0f
        }
        Image(printPainter(illustration), null, frame, contentScale = ContentScale.Crop,
            alignment = BiasAlignment(0f, verticalBias))
    }
}

@Composable
internal fun MarianPortrait() {
    Box(Modifier.aspectRatio(.89f, matchHeightConstraintsFirst = true)
        .clip(RoundedCornerShape(topStartPercent = 50, topEndPercent = 50,
            bottomStartPercent = 10, bottomEndPercent = 10))) {
        Image(printPainter(R.drawable.mary), null, Modifier.fillMaxSize(),
            alignment = BiasAlignment(0f, -.16f), contentScale = ContentScale.Crop)
        Canvas(Modifier.matchParentSize()) {
            // Scale the study's 284 × 320 portrait as one unit. The halo sits behind the veil.
            val unit = size.width / 284f
            val gold = Color(0xFFFFDC8A)
            val center = Offset(142f * unit, 142f * unit)
            val veil = Path().apply { addOval(Rect(51f * unit, 28f * unit, 233f * unit, 324f * unit)) }
            clipPath(veil, ClipOp.Difference) {
                for (radius in listOf(93f, 100f)) {
                    val r = radius * unit
                    drawArc(gold, -193f, 206f, false, center - Offset(r, r), Size(2 * r, 2 * r),
                        alpha = if (radius == 93f) .85f else .55f, style = Stroke(unit))
                }
                for (i in -18..18) {
                    rotate(i * 360f / 64, center) {
                        val y = if (i % 4 == 0) 8f else if (i % 2 == 0) 18f else 24f
                        val stroke = if (i % 4 == 0) 1.5f else .85f
                        drawLine(gold, Offset(center.x, 43f * unit), Offset(center.x, y * unit),
                            stroke * unit, alpha = .78f)
                    }
                }
            }
        }
    }
}
