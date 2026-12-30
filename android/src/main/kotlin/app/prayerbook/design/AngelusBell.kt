package app.prayerbook.design

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.*

private val brass = printPath("M108 101C125 86 107 52 144 49C181 52 163 86 180 101Z")
private val bellShade = printPath("M147 51Q164 57 156 98L175 98Q168 87 167 70Q165 54 147 51")
private val gleam = printPath("M135 62Q128 66 128 79")
private val chime = printPath(
    "M113 57Q108 63 108 73M105 50Q98 58 98 70M176 57Q181 63 181 73M184 50Q191 58 191 70"
)

/** The gold bell keeps its warm brass highlights against the device's accent color. */
@Composable
internal fun AngelusBell(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val ink = colors.primary
    val outline = if (darkPaper) colors.onPrimary else colors.onPrimaryContainer
    val pen = Stroke(2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    Canvas(modifier) {
        scale(size.width / 288f, size.height / 166f, Offset.Zero) {
            val center = Offset(144f, 80f)
            drawCircle(colors.primaryContainer, 63f, center)
            rays(ink, center, 48, cutoff = 60f, radius = 68f)
            spark(ink, 40f, 54f, 7f)
            spark(ink, 70f, 34f, 4f)
            spark(ink, 228f, 40f, 6f)
            spark(ink, 262f, 70f, 4f)
            rotate(14f, center) {
                drawCircle(Color(0xFFDF9663), 10f, Offset(144f, 106f))
                drawCircle(outline, 10f, Offset(144f, 106f), style = pen)
                drawCircle(Color(0xFFFFDA8F), 7f, Offset(144f, 45f))
                drawCircle(outline, 7f, Offset(144f, 45f), style = pen)
                drawPath(brass, Color(0xFFFED78E))
                drawPath(bellShade, Color(0xFFEEA35A))
                drawPath(brass, outline, style = pen)
                val rim = Offset(106f, 98f)
                val width = Size(76f, 9f)
                drawRoundRect(Color(0xFFFFDE8B), rim, width, CornerRadius(4f))
                drawRoundRect(outline, rim, width, CornerRadius(4f), style = pen)
                drawPath(gleam, Color(0xFFFFF9DC), style = Stroke(5f, cap = StrokeCap.Round))
                drawPath(chime, ink, style = pen)
            }
            sprig(ink, 150f, 145f, 1.1f, 7f)
            scale(-1f, 1f, center) { sprig(ink, 150f, 145f, 1.1f, 7f) }
            flower(73f, 122f, .44f, 16f, Color(0xFFFFCC86))
            flower(215f, 122f, .44f, 30f, Color(0xFFFFCC86))
            spark(ink, 144f, 146f, 8f)
        }
    }
}
