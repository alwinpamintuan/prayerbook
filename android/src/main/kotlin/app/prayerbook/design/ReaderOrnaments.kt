package app.prayerbook.design

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import kotlin.math.abs

// Paths use the 0.8 study's two original viewports. Only the tint depends on the wallpaper.
@Composable
private fun outline(data: String) = remember(data) { PathParser().parsePathString(data).toPath() }

internal fun DrawScope.rays(ink: Color, center: Offset, count: Int, cutoff: Float = 0f, radius: Float = 43f) {
    repeat(count) { i ->
        val angle = i * 360f / count
        if (abs(180f - angle) >= cutoff) rotate(angle, center) {
            val length = if (i % 2 != 0) 10f else if (i % 4 != 0) 18f else 26f
            val top = center - Offset(0f, radius)
            drawLine(ink.copy(alpha = if (i % 2 != 0) .48f else .85f), top,
                top - Offset(0f, length), if (i % 2 != 0) 1.4f else 2f, StrokeCap.Round)
        }
    }
}

@Composable
fun RadiantCross(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val cross = outline("M98 38Q104 40 110 38L108 54 124 52Q122 58 124 64L108 62 110 94Q104 92 98 94L100 62 84 64Q86 58 84 52L100 54Z")
    val stars = outline("M28 37L29 42L33 43L29 44L28 49L27 44L23 43L27 42Z M180 77L181 82L185 83L181 84L180 89L179 84L175 83L179 82Z")
    Canvas(modifier) {
        scale(size.width / 208f, size.height / 132f, Offset.Zero) {
            val center = Offset(104f, 66f)
            drawCircle(colors.primaryContainer, 40f, center)
            rays(colors.primary, center, 40)
            drawPath(cross, colors.primary)
            drawPath(stars, colors.primary)
        }
    }
}

@Composable
fun VigilCandle(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val ink = colors.primary
    val arch = outline("M49 221V117a97 97 0 1 1 194 0v104Z")
    val rim = outline("M41 221V117a105 105 0 1 1 210 0v104")
    val flame = outline("M146 137C121 127 132 105 149 76C147 94 181 118 146 137Z")
    val wax = outline("M146 135Q132 129 146 107Q160 127 146 135Z M121 151Q146 141 171 151V220H121Z")
    val wick = outline("M146 147v-9m-25 80v-67q23-10 50 0v68m-50-68q5 6 14 5c9-1 1 17 8 17 6 0 1-17 12-17 6 0 10-2 16-5")
    val foot = outline("M90 212H202Q192 229 146 229T90 212ZM22 219H270V222H22ZM115 237H177V240H115Z")
    val stem = outline("M114 210Q92 186 65 184")
    val leaves = outline("M86 189Q66 189 63 170Q79 171 86 189M100 198Q86 185 94 171Q105 179 100 198M100 198Q88 208 73 198Q87 188 100 198")
    val star = outline("M0 -6Q1 -1 5 0Q1 1 0 6Q-1 1 -5 0Q-1 -1 0 -6Z")
    Canvas(modifier) {
        scale(size.width / 292f, size.height / 258f, Offset.Zero) {
            drawPath(arch, colors.primaryContainer)
            drawPath(rim, ink, alpha = .55f, style = Stroke(1.5f))
            rays(ink, Offset(146f, 109f), 48, 37f)
            drawPath(flame, ink)
            drawPath(wax, colors.surface)
            drawPath(wick, ink, style = Stroke(2.7f, cap = StrokeCap.Round))
            drawPath(foot, ink)
            repeat(2) { side ->
                scale(if (side == 0) 1f else -1f, 1f, Offset(146f, 0f)) {
                    drawPath(stem, ink, style = Stroke(2f))
                    drawPath(leaves, ink)
                    translate(71f, 142f) { drawPath(star, ink) }
                    translate(93f, 57f) { drawPath(star, ink) }
                }
            }
        }
    }
}
