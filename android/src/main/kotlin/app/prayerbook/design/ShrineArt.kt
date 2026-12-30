package app.prayerbook.design

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale

/** Decorative church and crown from the approved study. The print inks stay paired with the art. */
internal enum class ShrineCover { SUNSET, BLUE, CHILD }

internal enum class BookletTone(val paper: Color, val ink: Color) {
    ROSE(Color(0xFFFFCBC0), Color(0xFF732E32)),
    SAND(Color(0xFFFFE0AA), Color(0xFF703B1A)),
    MINT(Color(0xFFAFE0D1), Color(0xFF153F3B)),
    SKY(Color(0xFFC4CDEF), Color(0xFF27396B)),
    IRIS(Color(0xFFE0D5FA), Color(0xFF452C74)),
}

/** The four printed accents frame a fifth seal in the device palette. */
@Composable
internal fun calendarTone(tone: BookletTone): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    if (LocalContrast.current) return scheme.surfaceContainerHighest to scheme.onSurface
    if (!darkPaper && tone != BookletTone.IRIS) return tone.paper to tone.ink
    return when (tone) {
        BookletTone.ROSE -> Color(0xFF583036) to Color(0xFFFFCAC5)
        BookletTone.SAND -> Color(0xFF523B22) to Color(0xFFFFDEAA)
        BookletTone.SKY -> Color(0xFF2C4065) to Color(0xFFD3E6FF)
        BookletTone.MINT -> Color(0xFF194441) to Color(0xFFA5E5D7)
        BookletTone.IRIS -> scheme.primaryContainer to scheme.onPrimaryContainer
    }
}

internal val ShrineInk = Color(0xFF492541)
private val sunset = BookletInks(
    ShrineInk, Color(0xFF7D3949), Color(0xFFB45655), Color(0xFFE38969), Color(0xFFFFBF86), Color(0xFFFFF0CA),
)
private val blue = BookletInks(
    Color(0xFF1E2B53), Color(0xFF34446C), Color(0xFF5C7FA6), Color(0xFF8EB4D5), Color(0xFFD8DBF7), Color(0xFFF8E8CF),
)

private val tower = printPath("M-13 0V-43H-16L-13-48V-65L-9-71Q-8-81 0-86Q8-81 9-71L13-65V-48L16-43H13V0Z")
private val steeple = printPath("M0-83V-98M-5-93H5")
private val windows = printPath("M-5-50V-60A5 5 0 0 1 5-60V-50ZM-4-23V-34A4 4 0 1 1 4-34V-23Z")
private val cornice = printPath("M-13-45H13M-12-66H12M-9-71H9M-12-15H12")
private val facade = printPath("M206 157V113L252 84L298 113V157Z")
private val arch = printPath("M-5 0V-18A5 5 0 0 1 5 -18V0Z")
private val roof = printPath("M252 91V64M244 73H260M201 116L252 84L303 116")

private fun DrawScope.church(colors: BookletInks) {
    repeat(2) { index ->
        at(197f + 110f * index, 155f, 1.02f) {
            drawPath(tower, colors.shadow)
            drawPath(steeple, colors.shadow, style = Stroke(2f))
            drawPath(windows, colors.gold)
            drawPath(cornice, colors.mist, style = Stroke(2f))
        }
    }
    drawPath(facade, colors.shadow)
    repeat(5) { index -> at(218f + 17f * index, 146f) { drawPath(arch, colors.gold) } }
    drawCircle(colors.gold, 7f, Offset(252f, 109f))
    drawPath(roof, colors.shadow, style = Stroke(3f))
}

private val crown = printPath("M-57 24L-73-31L-43-3L-32-40L-14-2L0-33L14-2L32-40L43-3L73-31L57 24Z")
private val band = printPath("M-54 16Q0 5 54 16M-54 22Q0 11 54 22")
private val finial = printPath("M0-34V-60M-9-51H9")
private val jewel = printPath("M0-15L7-4L0 7L-7-4Z")

private fun DrawScope.childCrown() = at(186f, 94f) {
    drawPath(crown, sunset.gold)
    drawPath(band, sunset.shadow, style = Stroke(3f))
    drawPath(finial, sunset.sun, style = Stroke(4f))
    for (side in -1..1 step 2) {
        drawCircle(sunset.sun, 4f, Offset(73f * side, -31f))
        drawCircle(sunset.sun, 4f, Offset(32f * side, -40f))
    }
    drawPath(jewel, sunset.shadow)
}

@Composable
internal fun ShrinePrint(art: ShrineCover, modifier: Modifier) {
    when (art) {
        ShrineCover.CHILD -> BookletFrontispiece(sunset, modifier) { childCrown() }
        ShrineCover.SUNSET, ShrineCover.BLUE -> {
            val palette = if (art == ShrineCover.BLUE) blue else sunset
            BookletLandscape(palette, modifier, landmark = { church(palette) })
        }
    }
}

private val frame = printPath("M125 161V226M125 33V3M117 13H133")
private val ray = printPath("M0-39Q-17-57 0-69Q17-57 0-39Z")
private val centerCross = printPath("M-2-19H2V-6H13V-2H2V19H-2V-2H-13V-6H-2Z")
private val base = printPath("M118 167H132L128 186Q143 193 128 202Q128 223 160 229H90Q122 222 122 202Q107 193 122 186ZM82 232H168V237H82Z")

/** First Friday's silent pause uses wallpaper colors like the vigil candle and lily. */
@Composable
internal fun EucharisticHost(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val ink = colors.primary
    Canvas(modifier) {
        val factor = minOf(size.width / 250f, size.height / 258f)
        at((size.width - 250f * factor) / 2f, (size.height - 258f * factor) / 2f, factor) {
            val center = Offset(125f, 105f)
            drawCircle(colors.primaryContainer, 83f, center)
            rays(ink, center, 60, cutoff = 11f, radius = 57f)
            drawCircle(ink, 44f, center, style = Stroke(2f))
            drawCircle(ink, 53f, center, style = Stroke(1f))
            drawPath(frame, ink, style = Stroke(4f))
            at(center.x, center.y) {
                repeat(16) { i -> rotate(i * 360f / 16, Offset.Zero) { drawPath(ray, ink) } }
                drawCircle(ink, 44f, Offset.Zero)
                drawCircle(colors.surface, 39f, Offset.Zero)
                drawCircle(ink, 34f, Offset.Zero, .42f, Stroke(1f))
                drawPath(centerCross, ink)
            }
            drawPath(base, ink)
            spark(ink, 33f, 137f, 7f)
            spark(ink, 215f, 68f, 6f)
            sprig(ink, 148f, 233f, 1f, -28f)
            scale(-1f, 1f, Offset(125f, 0f)) { sprig(ink, 148f, 233f, 1f, -28f) }
        }
    }
}
