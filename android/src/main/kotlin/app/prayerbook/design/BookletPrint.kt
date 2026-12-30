package app.prayerbook.design

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.sin

/** The landscape and flower border are shared by the illustrated booklet covers. */
internal data class BookletInks(
    val ink: Color, val shadow: Color, val land: Color, val mist: Color, val gold: Color, val sun: Color,
    val night: Boolean = false,
) {
    val sky = if (night) Brush.verticalGradient(0f to shadow, .44f to land, .73f to gold, endY = 200f)
        else Brush.verticalGradient(0f to mist, .44f to gold, .73f to sun, endY = 200f)
}

private val petal = printPath("M0 0C-17-18 5-29 7-18Q8-9 0 0")
private val bank = printPath("M0 141Q69 125 186 154Q286 123 372 142V175H0")
private val clouds = printPath("M-10 86Q28 80 42 84Q80 70 106 84Q120 89 171 86Z " +
    "M186 65Q220 59 227 63Q252 62 272 65Z M260 117Q270 112 307 114Q337 105 377 110V117Z")
private val distantHills = printPath("M-2 129Q55 98 118 125T223 130T380 105V202H-2")
private val hills = printPath("M-2 118Q72 110 147 138T295 137T380 112V204H-2")
private val swallow = printPath("M-9-2Q-5-3 0 1Q4-5 10-4Q5-3 0 4Q-4 0-9-2")
private val field = printPath("M0 150Q68 129 138 150Q180 135 239 128Q315 115 380 154V202H0Z")
private val cypress = printPath("M0-70Q-25-2-2-6V4H2V-6Q19-7 0-70")
private val glint = printPath("M0-64Q-10-38-4-20L-2-34L3-28Q-2-41 0-64")
private val foreground = printPath("M0 120Q53 114 166 161T381 135V202H0")
private val furrows = printPath((0..5).joinToString(" ") {
    "M137 ${171 + it * 6}Q252 ${129 + it * 7} 380 ${160 + it * 6}"
})

internal inline fun DrawScope.at(
    x: Float, y: Float, factor: Float = 1f, degrees: Float = 0f, draw: DrawScope.() -> Unit,
) = withTransform({
    translate(x, y)
    scale(factor, factor, Offset.Zero)
    if (degrees != 0f) rotate(degrees, Offset.Zero)
}, draw)

internal fun DrawScope.flower(x: Float, y: Float, factor: Float, angle: Float, color: Color) =
    at(x, y, factor, angle) {
        repeat(7) { rotate(it * 360f / 7, Offset.Zero) { drawPath(petal, color) } }
        drawCircle(Color(0xFFEA9B45), 5f, Offset.Zero)
        drawCircle(Color(0xFFA65431), 2f, Offset.Zero)
    }

internal fun DrawScope.tree(x: Float, y: Float, factor: Float, colors: BookletInks) = at(x, y, factor) {
    drawPath(cypress, colors.ink)
    drawPath(glint, colors.shadow, .62f)
}

@Composable
internal fun BookletLandscape(
    colors: BookletInks, modifier: Modifier,
    landmark: DrawScope.() -> Unit, candles: DrawScope.() -> Unit = {},
) = Canvas(modifier) {
    val (ink, shadow, land, mist, gold, sun) = colors
    val factor = maxOf(size.width / 372f, size.height / 200f)
    at((size.width - factor * 372f) / 2f, (size.height - factor * 200f) / 2f, factor) {
        drawRect(colors.sky, size = Size(372f, 200f))
        repeat(if (colors.night) 44 else 7) { i ->
            spark(sun, 6f + 83 * i % 365, 8f + (i * i * 29 + 17 * i) % 97, if (i % 7 == 0) 4.4f else 1.45f)
        }
        at(250f, 98f) {
            drawCircle(sun, 55f, Offset.Zero, .13f)
            drawCircle(sun, 44f, Offset.Zero, .32f)
            drawCircle(sun, 37f, Offset.Zero)
            repeat(65) { i ->
                val end = when (i % 4) { 0 -> -76f; 2 -> -62f; else -> -54f }
                rotate(i * 360f / 65, Offset.Zero) {
                    drawLine(sun, Offset(0f, -48f), Offset(0f, end), 1.1f, alpha = .73f)
                }
            }
        }
        drawPath(clouds, sun, .45f)
        drawPath(distantHills, mist)
        drawPath(hills, land)
        repeat(3) { i ->
            at(120f + i * 19, 59f - i % 2 * 10 + i * 3, .85f - i * .1f) { drawPath(swallow, ink) }
        }
        landmark()
        drawPath(field, shadow)
        tree(352f, 155f, 1.55f, colors)
        tree(329f, 142f, .91f, colors)
        tree(370f, 164f, 1.15f, colors)
        tree(155f, 154f, .61f, colors)
        tree(168f, 149f, .98f, colors)
        tree(32f, 155f, 1.47f, colors)
        tree(11f, 151f, 2.25f, colors)
        drawPath(foreground, ink)
        drawPath(furrows, land, .55f, Stroke(.95f))
        candles()
        sprig(land, 68f, 199f, 1.2f, -95f)
        sprig(land, 75f, 194f, 1.45f, -7f)
        sprig(land, 302f, 204f, 1.6f, -32f)
        flower(13f, 177f, .88f, 0f, gold)
        flower(40f, 191f, 1.12f, 46f, sun)
        flower(72f, 172f, .88f, -8f, sun)
        flower(98f, 190f, .8f, 16f, gold)
        flower(123f, 182f, .52f, 19f, sun)
        flower(145f, 195f, .55f, 0f, sun)
        flower(331f, 192f, .72f, -5f, gold)
        flower(367f, 177f, .9f, 8f, sun)
    }
}

private val flowerPositions = intArrayOf(23, 51, 86, 111, 145, 177, 203, 232, 268, 297, 332, 361)

@Composable
internal fun BookletFrontispiece(
    colors: BookletInks, modifier: Modifier, symbol: DrawScope.() -> Unit,
) = Canvas(modifier) {
    val (ink, shadow, land, _, gold, sun) = colors
    drawRect(ink)
    at(0f, (size.height - size.width * 175f / 372f) / 2f, size.width / 372f) {
        drawCircle(shadow, 123f, Offset(186f, 99f))
        drawCircle(land, 76f, Offset(186f, 94f), .3f)
        rays(gold, Offset(186f, 92f), 64, radius = 87f)
        repeat(24) { i ->
            spark(gold, 9f + i * 129 % 355, 10f + i * 37 % 106, if (i % 4 == 0) 4f else 2f)
        }
        symbol()
        drawPath(bank, ink)
        repeat(2) { side ->
            withTransform({ if (side == 1) scale(-1f, 1f, Offset(186f, 0f)) }) {
                sprig(land, 103f, 181f, 1.73f, -82f)
                sprig(land, 122f, 174f, .9f, 17f)
                sprig(land, 168f, 180f, .87f, -94f)
            }
        }
        flowerPositions.forEachIndexed { i, x ->
            flower(x.toFloat(), 151f + 15f * sin(i * 8f), .58f + i % 3 * .21f, i * 39f,
                if (i % 3 == 0) gold else sun)
        }
    }
}
