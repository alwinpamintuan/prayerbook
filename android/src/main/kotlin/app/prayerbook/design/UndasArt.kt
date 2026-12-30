package app.prayerbook.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate

internal val UndasInk = Color(0xFF252647)
private val undas = BookletInks(
    UndasInk, Color(0xFF474378), Color(0xFF8177B0), Color(0xFFC7ACD6), Color(0xFFFFA77B), Color(0xFFFFF0B9),
    night = true,
)

private val flame = printPath("M0-38Q-20-45 2-78C-2-66 24-51 0-38")
private val light = printPath("M0-38Q-9-41 1-60Q10-43 0-38")
private val wax = printPath("M-17 25V-33Q0-39 17-33V25Z")
private val wickSide = printPath("M-17-32V23H9V-29Z")
private val drip = printPath("M-17-33Q0-40 17-33Q7-32 5-26Q0-22-3-19Q-6-17-8-25Q-8-30-17-28")
private val cross = printPath("M229 147V112H211V106H229V82H236V106H254V112H236V147Z")

private fun DrawScope.candle(x: Float, y: Float, factor: Float, tint: Color) = at(x, y, factor) {
    drawCircle(Color(0xFFFFBD62), 54f, Offset(0f, -56f), .07f)
    drawCircle(Color(0xFFFFBD62), 44f, Offset(0f, -56f), .11f)
    drawCircle(Color(0xFFFFBD62), 33f, Offset(0f, -56f), .15f)
    repeat(36) { i ->
        rotate(i * 10f, Offset(0f, -57f)) {
            drawLine(Color(0xFFFFE599), Offset(0f, -78f), Offset(0f, if (i % 2 == 0) -90f else -82f), 1f)
        }
    }
    drawPath(flame, Color(0xFFFFB243))
    drawPath(light, Color(0xFFFFF8C9))
    drawLine(Color(0xFF532D47), Offset(0f, -35f), Offset(0f, -42f), 2f)
    drawPath(wax, tint)
    drawPath(wickSide, Color(0xFFFFC27B))
    drawPath(drip, Color(0xFFFFF4BE))
    drawRect(Color(0xFFFFF6C1), Offset(-17f, -27f), Size(4f, 42f))
}

@Composable
internal fun GravesidePrint(modifier: Modifier) {
    BookletLandscape(undas, modifier, landmark = { drawPath(cross, undas.shadow) }) {
        candle(65f, 185f, 1.44f, Color(0xFFEA8556))
        candle(112f, 196f, .91f, Color(0xFFDA6755))
    }
}

@Composable
internal fun CandlePrint(modifier: Modifier) {
    BookletFrontispiece(undas, modifier) {
        candle(186f, 144f, 1.65f, Color(0xFFED9562))
        candle(127f, 151f, 1f, Color(0xFFE58258))
        candle(245f, 151f, 1f, Color(0xFFE58258))
    }
}
