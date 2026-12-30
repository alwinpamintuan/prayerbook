package prayerbook.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import prayerbook.pack.Seal
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Single source of truth for Android, Studio previews and the Studio chooser.
// Symbols have a 32-unit view box. A stable silhouette and tint help distinguish albums at a glance.
internal data class Mark(val background: Color, val ink: Color, val strokes: String)

internal fun sealMark(seal: Seal): Mark = when (seal) {
    Seal.ROSARY -> Mark(Color(0xFFE0D2F4), Color(0xFF483060), "M16 21.5v8.5m-3-5h6")
    Seal.MERCY -> Mark(Color(0xFFF3C3C5), Color(0xFF6B263C),
        "M16 27C11 23 4 18 4 12a6.5 6.5 0 0 1 12-3.5A6.5 6.5 0 0 1 28 12c0 6-7 11-12 15ZM16 2v7m-2.6-4h5.2m-3 9-4.6 7m5-7v8m.4-8 4.6 7")
    Seal.FAMILIAR -> Mark(Color(0xFFF0D7AE), Color(0xFF563924),
        "M16 9Q11 5 3 6v19q8-1 13 3 5-4 13-3V6q-8-1-13 3v19M9.5 10.5v8M6.8 13h5.4M20 12q2-1 5-1m-5 5q2-1 5-1m-5 5q2-1 5-1")
    Seal.EVERYDAY -> Mark(Color(0xFFB6DFD8), Color(0xFF174C4B),
        "M2 22h28M6 26h20M9 22a7 7 0 0 1 14 0M16 4v6M3 10l4 4m18 0 4-4M6 18l-4-1m24 1 4-1M12 8l-2-4m10 4 2-4")
    Seal.MARIAN -> Mark(Color(0xFFBFD8F2), Color(0xFF263E69),
        "M16 19C7 19 4 12 4 7q7 0 12 9Q15 9 28 7c0 5-3 12-12 12v11M11 8l5-6 5 6M16 27q-6 0-10-6 7 0 10 6M16 25q3-5 10-5-3 5-10 5")
    Seal.FILIPINO -> Mark(Color(0xFFF3D2C1), Color(0xFF673824),
        "M16 2l3.6 8 8.7.8-6.6 5.7 2 8.5-7.7-4.5L8.3 25l2-8.5-6.6-5.7 8.7-.8ZM16 2v12l7.7 11M3.7 10.8 16 14l12.3-3.2M8.3 25 16 14M7 28l-1 2m19-2 1 2")
    Seal.NOVENAS -> Mark(Color(0xFFCDC8F3), Color(0xFF413568),
        "M5 8Q5 5 8 5H24Q27 5 27 8V25Q27 28 24 28H8Q5 28 5 25ZM10 2V8M22 2V8M5 11H27")
    Seal.LITANIES -> Mark(Color(0xFFEED3E6), Color(0xFF632E53),
        "M16 13C10 11 14 6 17 2q6 8-1 11ZM10 16h12v12H10ZM6 28h20M16 13v3M6 7l3 3M26 7l-3 3M3 14h3m20 0h3")
    Seal.STATIONS -> Mark(Color(0xFFF3C7B5), Color(0xFF6F352B),
        "M13 4h6v6h7v5h-7v12h-6V15H6v-5h7ZM9 28h14M5 31h22")
    Seal.HEALING -> Mark(Color(0xFFC7E2BE), Color(0xFF294F34),
        "M6 28q6-10 16-17M17 15q-1-10 11-12-1 10-11 12ZM12 20Q4 18 5 8q9 3 7 12ZM12 20q8-6 15 2-8 5-15-2Z")
    Seal.FAMILY -> Mark(Color(0xFFF2D8AC), Color(0xFF543D24),
        "M3 14 16 3l13 11M6 12v16h20V12M16 24Q7 17 12 15q2-1 4 1 2-2 4-1 5 2-4 9Z")
    Seal.DEPARTED -> Mark(Color(0xFFC4CDEF), Color(0xFF27396B),
        "M5 25h22M8 25V13a8 8 0 0 1 16 0v12M16 5V1m-2 2h4M12 25v-8h8v8M16 17c-3-1-3-4 .5-8 1 3 4 6-.5 8ZM3 28h26M3 12v4m-2-2h4m24-4v4m-2-2h4")
    Seal.EUCHARIST -> Mark(Color(0xFFFBD698), Color(0xFF703915),
        "M8 15h16a8 8 0 0 1-16 0ZM16 23v5m-5 1h10M10 29h12M16 2a5.5 5.5 0 1 1 0 11 5.5 5.5 0 0 1 0-11ZM16 5v5m-2-3h4M3 8h4M4 3l3 2m18 3h4m-4-3 3-2M5 23l2-2m18 0 2 2")
    Seal.CONFESSION -> Mark(Color(0xFF9FDFDA), Color(0xFF164A48),
        "M2 13q5 1 9 6c4-1 5-5 9-7 3-1 5 0 6 2l4 1-4 1c-2 6-7 9-15 8l-6 4 2-6-5-9ZM11 19Q4 11 7 3q4 7 11 10M10 7l2-4q1 5 8 9m3 3h.1M25 18q3 2 3 8m-.5-3 3-2m-3 3-3-1")
    Seal.SHRINES -> Mark(Color(0xFFF8B9A8), Color(0xFF732E32),
        "M3 28h26M5 28V14h4v14m14 0V14h4v14M4 14l3-6 3 6M22 14l3-6 3 6M9 14l7-7 7 7M16 7V2m-2 2h4M13 28v-6a3 3 0 0 1 6 0v6M16 12a2 2 0 1 1 0 4 2 2 0 0 1 0-4Z")
    Seal.OCCASIONS -> Mark(Color(0xFFF2C0D8), Color(0xFF6D2350),
        "M16 30V13m0 13Q4 26 4 17q8 1 12 9Zm0-5q4-8 12-8 0 9-12 8ZM16 14C5 15 7 5 12 7c-2-6 10-6 8 0 5-2 7 8-4 7Zm0 0V9M3 7v5M.8 9.5h4.4M28 3v6m-3-3h6M21 28h4m-2-2v4")
    Seal.SEASONS -> Mark(Color(0xFFBBDDE5), Color(0xFF254953),
        "M16 29A13 13 0 0 1 8 6M16 29A13 13 0 0 0 24 6M4 19l5-3M7 25l4-4M28 19l-5-3M25 25l-4-4M16 2l2 6 5 2-5 2-2 6-2-6-5-2 5-2Z")
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun silhouette(seal: Seal): Shape = when (seal) {
    Seal.ROSARY -> MaterialShapes.Cookie12Sided.toShape()
    Seal.MERCY -> RoundedCornerShape(36)
    Seal.FAMILIAR -> RoundedCornerShape(50, 50, 16, 16)
    Seal.EVERYDAY -> MaterialShapes.Cookie7Sided.toShape()
    Seal.MARIAN -> MaterialShapes.Cookie6Sided.toShape()
    Seal.FILIPINO -> MaterialShapes.SoftBurst.toShape()
    Seal.NOVENAS -> RoundedCornerShape(18, 38, 18, 38)
    Seal.LITANIES -> MaterialShapes.Cookie9Sided.toShape()
    Seal.STATIONS -> RoundedCornerShape(40, 40, 40, 12)
    Seal.HEALING -> RoundedCornerShape(48, 16, 48, 16)
    Seal.FAMILY -> MaterialShapes.Cookie4Sided.toShape()
    Seal.DEPARTED -> MaterialShapes.Cookie9Sided.toShape()
    Seal.EUCHARIST -> MaterialShapes.Cookie12Sided.toShape()
    Seal.CONFESSION -> RoundedCornerShape(45, 18, 45, 18)
    Seal.SHRINES -> RoundedCornerShape(50, 50, 16, 16)
    Seal.OCCASIONS -> MaterialShapes.Cookie6Sided.toShape()
    Seal.SEASONS -> MaterialShapes.Clover8Leaf.toShape()
}

@Composable
fun CollectionSeal(seal: Seal, modifier: Modifier) {
    val mark = remember(seal) { sealMark(seal) }
    val path = remember(mark) { PathParser().parsePathString(mark.strokes).toPath() }
    Box(modifier.background(mark.background, silhouette(seal)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize(.48f)) {
            scale(size.minDimension / 32f, pivot = Offset.Zero) {
                drawPath(path, mark.ink, style = Stroke(1.7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                if (seal == Seal.ROSARY) repeat(17) { i ->
                    val angle = 2 * PI * i / 17
                    drawCircle(mark.ink, if (i % 4 == 0) 1.42f else 1.12f,
                        Offset(16 + 10 * sin(angle).toFloat(), 12 - 9.5f * cos(angle).toFloat()))
                }
                if (seal == Seal.NOVENAS) repeat(9) { i ->
                    drawCircle(mark.ink, 1.13f, Offset(11f + (i % 3) * 5, 15.5f + (i / 3) * 4))
                }
            }
        }
    }
}
