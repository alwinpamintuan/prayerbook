package app.prayerbook.ui

import android.animation.ValueAnimator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import app.prayerbook.R
import app.prayerbook.design.*
import prayerbook.core.Cue
import kotlin.math.roundToInt

/** A position is fractional while the marker travels between beads. The line and marker
 * use the same symmetric quadratic, with t = 0 at the left end of the thread. */
internal class BeadArc(
    private val count: Int,
    val width: Float,
    val inset: Float,
    val top: Float,
    val drop: Float,
) {
    val pitch = (width - inset * 2f) / (count - 1)
    fun point(position: Float): Offset {
        val x = inset + (position.coerceIn(1f, count.toFloat()) - 1f) * pitch
        val t = x / width
        return Offset(x, top + 4f * drop * t * (1f - t))
    }
}

/** Hide the decorative chain before taking the last lines of reading space in landscape. */
@Composable
internal fun BeadProgress(cue: Cue, chapter: String?, choose: () -> Unit) {
    val active = cue.bead
    val total = cue.beadCount
    val label = words("Bead $active of $total", "Butil $active sa $total")
    val context = listOfNotNull(chapter, cue.mystery, label).joinToString(", ")
    val chooseLabel = words("Choose a bead", "Pumili ng butil")
    val short = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() < 500.dp }
    // A single target opens the chooser. A touch along the thread never skips a prayer.
    Column(
        Modifier.fillMaxWidth().heightIn(min = Space.touch)
            .padding(horizontal = Space.edge)
            .semantics { onClick(label = chooseLabel, action = null) }
            .press(choose).clearAndSetSemantics {
                contentDescription = context
                liveRegion = LiveRegionMode.Polite
            }.padding(vertical = Space.small),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (!short && !enlargedText) Beads(active, total)
        Row(verticalAlignment = Alignment.CenterVertically) {
            val ink = MaterialTheme.colorScheme.primary
            Text(label, style = Type.counter, color = ink)
            Spacer(Modifier.width(Space.hair))
            Symbol(R.drawable.ic_chevron_right, 16.dp, ink)
        }
    }
}

/** A stationary thread, painted beads and one moving Material rosette. Each position remains
 * selectable with a full-size target in the prayer index. */
@Composable
fun Beads(active: Int, total: Int = 10) {
    val colors = MaterialTheme.colorScheme
    val label = words("Bead $active of $total", "Butil $active sa $total")
    val travel = if (ValueAnimator.areAnimatorsEnabled()) animateFloatAsState(
        active.toFloat(), MaterialTheme.motionScheme.fastSpatialSpec(), label = "current bead"
    ) else null
    BoxWithConstraints(Modifier.fillMaxWidth().height(66.dp).clearAndSetSemantics {
        contentDescription = label
        liveRegion = LiveRegionMode.Polite
    }) {
        val arc = with(LocalDensity.current) {
            BeadArc(total, maxWidth.toPx(), Space.section.toPx(), 10.dp.toPx(), 31.dp.toPx())
        }
        val marker = with(LocalDensity.current) { minOf(40.dp, arc.pitch.toDp() * 1.48f) }
        Canvas(Modifier.fillMaxSize()) {
            val thread = Path().apply {
                moveTo(0f, arc.top)
                quadraticTo(size.width / 2, arc.top + arc.drop * 2, size.width, arc.top)
            }
            val stroke = Stroke(1.5.dp.toPx())
            drawPath(thread, colors.outlineVariant, style = stroke)
            for (number in 1..total) {
                val center = arc.point(number.toFloat())
                if (number <= active) {
                    drawCircle(colors.primary, 6.5.dp.toPx(), center)
                } else {
                    drawCircle(colors.surfaceContainerHighest, 6.dp.toPx(), center)
                    drawCircle(colors.onSurfaceVariant, 6.dp.toPx(), center, style = stroke)
                }
            }
        }
        // Read the animated state at placement time so the prayer text never reflows.
        Box(Modifier.offset {
            val center = arc.point(travel?.value ?: active.toFloat())
            val radius = marker.toPx() / 2
            IntOffset((center.x - radius).roundToInt(), (center.y - radius).roundToInt())
        }.size(marker).background(colors.primary, Emblems.rosette), contentAlignment = Alignment.Center) {
            Text(active.toString(), style = if (enlargedText) Type.navigation else Type.strong,
                color = colors.onPrimary, maxLines = 1)
        }
    }
}
