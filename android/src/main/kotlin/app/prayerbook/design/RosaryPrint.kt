package app.prayerbook.design

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val blossom = printPath(
    "M0-28Q17-13 0-2Q-17-13 0-28M-3 1Q-25 2-22-14Q-5-13-3 1M3 1Q25 2 22-14Q5-13 3 1" +
        "M-2 12Q-14 18-24 3Q-6 0-2 12M2 12Q14 18 24 3Q6 0 2 12M-2 2H2V24H-2Z"
)
private val pendant = printPath("M177 193h6v10h10v6h-10v19h-6v-19h-10v-6h10Z")
private val gold = Color(0xFFCC9647)
private val amber = Color(0xFFF5C376)
private val glint = Color(0xFFFFDDA0)

// Five large beads separate five sets of ten. Keep the study's spacing on the oval.
private val strand = List(55) { position ->
    val bead = position % 11
    val fraction = if (bead == 0) 0.0 else .1 + (bead - 1) * .089
    val angle = (position / 11 + fraction) * 2 * PI / 5
    Offset(180f - 101f * sin(angle).toFloat(), 85f + 67f * cos(angle).toFloat())
}

/** Decorative only. The decade and its place are always given in text. */
@Composable
internal fun RosaryPrint(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val ink = colors.primary
    val leaves = ink.copy(alpha = .82f)
    Canvas(modifier) {
        val factor = minOf(size.width / 360f, size.height / 234f)
        at(center.x - 180f * factor, center.y - 117f * factor, factor) {
            drawOval(colors.primaryContainer, Offset(92f, 31f), Size(176f, 108f), alpha = .58f)
            drawOval(gold, Offset(79f, 18f), Size(202f, 134f), style = Stroke(1.7f))
            spark(ink, 49f, 54f, 7f)
            spark(ink, 31f, 87f, 3f)
            spark(ink, 314f, 96f, 7f)
            spark(ink, 299f, 52f, 4f)
            repeat(2) { side ->
                scale(if (side == 0) 1f else -1f, 1f, Offset(180f, 0f)) {
                    sprig(leaves, 111f, 195f, 1.01f, -68f)
                    sprig(leaves, 135f, 181f, .76f, -120f)
                }
            }
            flower(86f, 162f, .52f, 20f, amber)
            flower(276f, 157f, .58f, 22f, amber)
            flower(291f, 137f, .33f, 12f, ink)
            drawLine(gold, Offset(180f, 152f), Offset(180f, 203f), 1.7f)
            drawPath(pendant, ink)
            repeat(3) { drawCircle(ink, 3.7f, Offset(180f, 164f + 10f * it)) }
            strand.forEachIndexed { i, point ->
                val large = i % 11 == 0
                val radius = if (large) 8.6f else 5.3f
                drawCircle(colors.surface, radius + .7f, point)
                drawCircle(if (large) gold else ink, radius - .7f, point)
                if (large) drawCircle(glint, 4.5f, point)
                else drawCircle(colors.primaryContainer, 1.5f, point - Offset(1.1f, 1.4f), alpha = .85f)
            }
            at(180f, 85f) {
                drawCircle(gold, 35f, Offset.Zero, style = Stroke(1.7f))
                repeat(12) {
                    rotate(it * 30f, Offset.Zero) {
                        drawLine(ink, Offset(0f, -44f), Offset(0f, -40f), 2f, StrokeCap.Round)
                    }
                }
                drawPath(blossom, ink)
            }
        }
    }
}
