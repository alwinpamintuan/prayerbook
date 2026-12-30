package app.prayerbook.design

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.PathParser
import app.prayerbook.model.RoutineMoment

/** Ink and sky are paired with the illustration, like the paint on the collection covers. */
private class Print(
    val sky: Color, val ink: Color, val haze: Color, val mist: Color,
    val land: Color, val tree: Color, val light: Color,
)

private val morning = Print(Color(0xFFFFE6AE), Color(0xFF523415), Color(0xFFF7CA85),
    Color(0xFFEEA258), Color(0xFFBD6A3A), Color(0xFF773922), Color(0xFFFFF9DB))
private val morningDark = Print(Color(0xFF422B20), Color(0xFFFFE9BB), Color(0xFF986542),
    Color(0xFFC88854), Color(0xFF804627), Color(0xFF2D1A12), Color(0xFFFFE39C))
private val mercy = Print(Color(0xFFFFE1D7), Color(0xFF61252B), Color(0xFFF6BCA5),
    Color(0xFFE9927D), Color(0xFFBB5D54), Color(0xFF853939), Color(0xFFFFF4DD))
private val mercyDark = Print(Color(0xFF421F29), Color(0xFFFFDDD1), Color(0xFF804452),
    Color(0xFFA75B53), Color(0xFF773735), Color(0xFF37161C), Color(0xFFFFC69E))
private val evening = Print(Color(0xFFDFE3FF), Color(0xFF212B59), Color(0xFFC1C4ED),
    Color(0xFF898DC9), Color(0xFF505998), Color(0xFF2D386F), Color(0xFFFFEFB9))
private val eveningDark = Print(Color(0xFF202442), Color(0xFFE3E5FF), Color(0xFF434A73),
    Color(0xFF5E679A), Color(0xFF343A62), Color(0xFF11162E), Color(0xFFFFE8AC))

internal val darkPaper: Boolean
    @Composable get() = MaterialTheme.colorScheme.surface.luminance() < .5f

private fun palette(moment: RoutineMoment, dark: Boolean) = when (moment) {
    RoutineMoment.MORNING -> if (dark) morningDark else morning
    RoutineMoment.MERCY -> if (dark) mercyDark else mercy
    RoutineMoment.EVENING -> if (dark) eveningDark else evening
}

@Composable
internal fun routineInk(moment: RoutineMoment) = palette(moment, darkPaper).ink

@Composable
internal fun routineSky(moment: RoutineMoment) = palette(moment, darkPaper).sky

// All three prints use the study's 372 x 180 viewport. Paths are parsed once and shared
// across cards. The left side of the sky is reserved for real, reflowing Compose text.
@Composable
internal fun RoutineVista(moment: RoutineMoment, modifier: Modifier = Modifier) {
    val dark = darkPaper
    val paint = palette(moment, dark)
    Canvas(modifier) {
        drawRect(paint.sky)
        // Fit the same print below stacked labels or alongside short ones. Extend only
        // the flat left edge of the meadow so the sun, moon and arch keep their shape.
        val factor = minOf(size.width / 372f, size.height / 180f)
        val left = size.width - 372f * factor
        if (left > 0f) {
            drawRect(paint.tree, Offset(0f, size.height - 12f * factor), Size(left + 1f, 12f * factor))
            val ridgeY = size.height - 20f * factor
            drawLine(paint.land, Offset(0f, ridgeY), Offset(left, ridgeY), factor, alpha = .4f)
        }
        withTransform({
            translate(left, size.height - 180f * factor)
            scale(factor, factor, Offset.Zero)
        }) {
            when (moment) {
                RoutineMoment.MORNING -> sunrise(paint)
                RoutineMoment.MERCY -> calvary(paint)
                RoutineMoment.EVENING -> moonlight(paint, dark)
            }
            drawPath(haze, paint.haze)
            drawPath(mist, paint.mist)
            if (moment == RoutineMoment.EVENING) chapel(paint)
            drawPath(if (moment == RoutineMoment.MERCY) rise else slope, paint.land)
            drawPath(meadow, paint.tree)
            drawPath(ridge, paint.land, alpha = .4f, style = Stroke(1f))
            drawPath(furrows, paint.mist, alpha = .64f, style = Stroke(1.2f))
            if (moment == RoutineMoment.EVENING) {
                cypress(paint, 227f, 148f, 51f)
                cypress(paint, 212f, 155f, 35f)
            } else {
                cypress(paint, 346f, 116f, 48f)
                cypress(paint, 356f, 116f, 68f)
                cypress(paint, 334f, 121f, 31f)
            }
            val foreground = if (dark) paint.tree else paint.ink
            drawPath(bank, foreground)
            repeat(10) { i ->
                translate(314f + i * 7f, 174f - i * 3f) {
                    rotate(i * 6f - 32f, Offset.Zero) {
                        drawPath(if (i % 2 == 0) tallLeaf else shortLeaf, foreground)
                    }
                }
            }
        }
    }
}

internal fun printPath(d: String) = PathParser().parsePathString(d).toPath()

private val star = printPath("M0 -12Q1 -1 9 0Q1 1 0 12Q-1 1 -9 0Q-1 -1 0 -12Z")
private val swallow = printPath("M-11-3Q-4-3 0 0Q4-5 11-6Q4-3 0 4Q-3 0-11-3")

internal fun DrawScope.spark(ink: Color, x: Float, y: Float, radius: Float) = translate(x, y) {
    scale(radius / 10f, Offset.Zero) { drawPath(star, ink) }
}

private fun DrawScope.bird(ink: Color, x: Float, y: Float, factor: Float) = translate(x, y) {
    scale(factor, Offset.Zero) { drawPath(swallow, ink) }
}

private fun DrawScope.sunrise(paint: Print) {
    val sun = Offset(288f, 88f)
    repeat(29) { index ->
        val length = if (index % 3 == 0) 31f else if (index % 2 == 0) 18f else 10f
        rotate((index - 14) * 6f, sun) {
            drawLine(paint.mist, Offset(288f, 50f), Offset(288f, 50f - length), 1.35f)
        }
    }
    drawCircle(paint.light, 33f, sun)
    bird(paint.ink, 211f, 60f, .8f)
    bird(paint.ink, 226f, 45f, .53f)
    bird(paint.ink, 337f, 37f, .82f)
}

private val shortRay = printPath("M-2 -12L-5 -36L4 -36L2 -12Z")
private val longRay = printPath("M-2 -12L-5 -58L4 -58L2 -12Z")
private val hillCross = printPath("M292 26Q297 28 302 26L300 46L318 45Q317 50 318 55L300 54L301 111H293L294 54L276 55Q277 50 276 45L294 46Z")

private fun DrawScope.calvary(paint: Print) {
    translate(297f, 65f) {
        repeat(19) { index ->
            rotate(index * 360f / 19, Offset.Zero) {
                drawPath(if (index % 2 == 0) longRay else shortRay, paint.light, alpha = .55f)
            }
        }
        drawCircle(paint.light, 32f, Offset.Zero)
    }
    drawPath(hillCross, paint.tree)
    bird(paint.ink, 229f, 69f, .61f)
    bird(paint.ink, 242f, 54f, .92f)
    bird(paint.ink, 351f, 37f, .84f)
}

private fun DrawScope.moonlight(paint: Print, dark: Boolean) {
    val ink = if (dark) paint.light else paint.land
    spark(ink, 193f, 29f, 3f)
    spark(ink, 226f, 66f, 5f)
    spark(ink, 250f, 21f, 4f)
    spark(ink, 354f, 29f, 3f)
    spark(ink, 332f, 49f, 6f)
    spark(ink, 208f, 48f, 2f)
    spark(ink, 285f, 16f, 2f)
    spark(ink, 363f, 71f, 2f)
    spark(ink, 311f, 29f, 2f)
    drawCircle(paint.light, 30f, Offset(286f, 53f))
    drawCircle(paint.sky, 26f, Offset(274f, 45f))
    val glint = if (dark) paint.light else paint.tree
    spark(glint, 282f, 44f, 6f)
    spark(glint, 300f, 19f, 3f)
}

private val tower = printPath("M244 122V84H266V121")
private val steeple = printPath("M241 85L255 59L269 85ZM254 52H256V70H254ZM250 56H260V58H250Z")
private val front = printPath("M261 125V98L280 82L302 96V132Z")
private val side = printPath("M280 83L300 98V131H329V103L318 89Z")
private val roof = printPath("M257 99L279 79L318 86L334 105L300 100L279 85L261 101Z")
private val arch = printPath("M0 0v-14a4 4 0 0 1 8 0V0Z")

private fun DrawScope.chapel(paint: Print) {
    fun window(x: Float, y: Float, factor: Float) = translate(x, y) {
        scale(factor, Offset.Zero) { drawPath(arch, paint.tree) }
    }
    drawPath(tower, paint.light)
    drawPath(steeple, paint.tree)
    window(251f, 104f, .94f)
    drawPath(front, paint.light)
    drawPath(side, paint.haze)
    drawPath(roof, paint.tree)
    drawCircle(paint.tree, 3.1f, Offset(280f, 98f))
    window(275f, 124f, 1.18f)
    window(306f, 117f, .72f)
    window(317f, 117f, .72f)
    cypress(paint, 345f, 129f, 65f)
    cypress(paint, 357f, 133f, 48f)
}

private val tree = printPath("M0 0Q-10-3-6-25Q-4-45 0-65Q3-60 6-33Q11-3 0 0Z")
private val needles = printPath("M-2-10Q-5-18 0-51L-1-23L4-32Z")
private fun DrawScope.cypress(paint: Print, x: Float, y: Float, height: Float) = translate(x, y) {
    scale(height / 65f, Offset.Zero) {
        drawPath(tree, paint.tree)
        drawLine(paint.tree, Offset(0f, 10f), Offset(0f, -18f), 2f)
        drawPath(needles, paint.land)
    }
}

private val haze = printPath("M99 180Q160 120 213 97T329 81L374 52V180Z")
private val mist = printPath("M90 181Q156 102 232 111T374 74V180Z")
private val rise = printPath("M163 158Q192 113 242 128Q303 81 375 127V190H165Z")
private val slope = printPath("M121 181Q192 95 261 115T375 112V190H121Z")
private val meadow = printPath("M0 168Q63 153 127 164Q173 173 225 148T374 104V182H0Z")
private val ridge = printPath("M0 160Q54 149 104 157T220 135")
private val furrows = printPath(buildString {
    repeat(5) { i -> append("M${175 + i * 19} 184Q${243 + i * 11} ${147 + 5 * i} 375 ${115 + i * 6}") }
})
private val bank = printPath("M275 181Q328 171 373 134V182Z")
private val tallLeaf = printPath("M0 0Q-10-15-1 -29Q6-18 0 0")
private val shortLeaf = printPath("M0 0Q-10-15-1 -20Q6-18 0 0")
