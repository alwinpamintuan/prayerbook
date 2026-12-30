package app.prayerbook.design

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.*
import kotlin.math.abs

private val halo = printPath("M49 90A70 70 0 1 1 189 90")
private val bud = printPath("M0 85Q-27 56 0 24Q27 56 0 85Z")
private val petal = printPath("M-1 96Q-35 94 -39 67Q-43 50-59 50C-44 37-13 47-8 66Q-4 77 -1 96Z")
private val light = printPath("M-4 91Q-29 75-30 59Q-23 71-4 91Z")
private val leaves = printPath("M0 116Q-19 122-46 103Q-23 100 0 113M0 128Q-17 120-46 130Q-24 139 0 128")
private val filaments = printPath("M0 92Q-6 60 -18 42M0 92Q0 60 0 49M0 92Q6 60 18 42")

@Composable
internal fun IntentionLily(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val ink = colors.primary
    val paper = if (darkPaper) colors.primaryContainer else colors.surface
    Canvas(modifier) {
        scale(size.width / 238f, size.height / 155f, Offset.Zero) {
            drawCircle(colors.primaryContainer, 62f, Offset(119f, 77f))
            drawPath(halo, ink, alpha = .53f, style = Stroke(1.25f))
            spark(ink, 24f, 69f, 8f)
            spark(ink, 202f, 107f, 6f)
            spark(ink, 42f, 104f, 3f)
            spark(ink, 213f, 51f, 4f)
            translate(119f, 1f) {
                drawLine(ink, Offset(0f, 135f), Offset(0f, 88f), 3f)
                drawPath(bud, paper)
                drawPath(bud, ink, style = Stroke(2f))
                repeat(2) { side ->
                    scale(if (side == 0) 1f else -1f, 1f, Offset.Zero) {
                        drawPath(petal, ink)
                        drawPath(light, paper)
                        drawPath(leaves, ink)
                    }
                }
                drawPath(filaments, ink, style = Stroke(1.7f))
                drawCircle(ink, 3f, Offset(-18f, 42f))
                drawCircle(ink, 3f, Offset(0f, 49f))
                drawCircle(ink, 3f, Offset(18f, 42f))
            }
        }
    }
}

private val wing = printPath("M146 124Q175 114 166 91L175 84L172 77L181 59Q164 60 146 76L136 96L115 105")
private val dove = printPath(
    "M164 109C160 106 156 98 146 78Q138 59 89 35Q89 54 100 60L83 53Q89 72 99 76L87 73Q95 91 107 94" +
        "L97 94Q102 107 121 111L111 116Q111 125 125 127L87 142L99 149L97 157L113 155L119 166L138 145" +
        "Q168 147 188 119Q194 110 207 107L196 102C192 89 176 90 170 100Q165 110 154 111"
)
private val feathers = printPath("M97 58Q114 69 125 83M95 74Q112 82 119 90M105 93L117 97M129 131L112 144M141 131L126 150")
private val beak = printPath("M196 103L208 107L197 111Z")
private val branch = printPath("M0 0Q43 -7 73 -59")
private val olives = printPath("M0 0Q6-6 24 2Q10 11 0 0ZM0-1Q-4-10 4-25Q12-9 0-1Z")
private val tip = printPath("M64-45Q64-65 81-73Q81-58 64-45Z")

internal fun DrawScope.sprig(ink: Color, x: Float, y: Float, factor: Float, angle: Float) {
    fun olive(u: Float, v: Float, a: Float) = translate(u, v) {
        rotate(a, Offset.Zero) { drawPath(olives, ink) }
    }
    translate(x, y) {
        rotate(angle, Offset.Zero) {
            scale(factor, Offset.Zero) {
                drawPath(branch, ink, style = Stroke(1.9f, cap = StrokeCap.Round))
                olive(10f, -3f, 4f)
                olive(26f, -11f, -6f)
                olive(41f, -20f, -20f)
                olive(55f, -34f, -33f)
                drawPath(tip, ink)
            }
        }
    }
}

@Composable
internal fun PeaceDove(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val ink = colors.primary
    // Use a dark outline against the white dove in both appearances.
    val keyline = if (darkPaper) colors.onPrimary else colors.onPrimaryContainer
    val pen = Stroke(2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    Canvas(modifier) {
        scale(size.width / 292f, size.height / 236f, Offset.Zero) {
            val center = Offset(146f, 115f)
            drawCircle(colors.primaryContainer, 88f, center)
            drawCircle(ink, 94f, center, alpha = .55f, style = Stroke(1f))
            repeat(56) { i ->
                val angle = i * 360f / 56
                if (abs(angle - 180f) >= 46f) rotate(angle, center) {
                    val fine = i % 2 != 0
                    val length = if (fine) 10f else if (i % 4 != 0) 18f else 26f
                    drawLine(ink, Offset(146f, 16f), Offset(146f, 16f - length),
                        if (fine) 1.4f else 2f, StrokeCap.Round, alpha = if (fine) .48f else .85f)
                }
            }
            spark(ink, 19f, 88f, 7f)
            spark(ink, 267f, 69f, 6f)
            spark(ink, 40f, 182f, 4f)
            spark(ink, 255f, 178f, 8f)
            spark(ink, 216f, 14f, 3f)
            spark(ink, 57f, 23f, 4f)
            drawPath(wing, ink)
            drawPath(wing, keyline, style = pen)
            drawPath(dove, Color(0xFFFFFDF7))
            drawPath(dove, keyline, style = pen)
            drawPath(feathers, keyline, alpha = .58f, style = pen)
            drawPath(beak, keyline)
            drawPath(beak, keyline, style = pen)
            drawCircle(keyline, 1.9f, Offset(187f, 101f))
            sprig(ink, 214f, 143f, .49f, -53f)
            sprig(ink, 149f, 211f, .9f, 6f)
            scale(-1f, 1f, Offset(146f, 0f)) { sprig(ink, 149f, 211f, .9f, 6f) }
            spark(ink, 146f, 211f, 7f)
        }
    }
}
