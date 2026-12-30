package app.prayerbook.design

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser

// The two inks and the radiating border come from the Stations collection print.
private val ink = Color(0xFF602D31)
private val paper = Color(0xFFFFB9A6)
private val printCenter = Offset(100f, 100f)

private fun outline(data: String) = PathParser().parsePathString(data).toPath()

private class Woodcut(silhouette: String, highlights: String? = null, val tilt: Float = 0f, val drop: Float = 0f) {
    val shape = outline(silhouette)
    val cuts = highlights?.let(::outline)
}

private const val CROSS = "M91 48Q100 50 109 48L107 74L134 72V91L107 89L109 145H91L93 89L66 91V72L93 74Z"

/** The second station uses the original painting. Each fall lowers the same cross. */
private fun stationBlock(number: Int): Woodcut = when (number) {
    1 -> Woodcut( // The judgment
        "M100 44L106 55L104 62L141 69L139 76L104 69L106 134H116L128 144H72L84 134H94L96 68L59 62L60 56L96 61L94 55Z " +
            "M66 55L46 104Q66 132 86 104ZM134 68L114 116Q134 144 154 116Z",
        "M66 68L51 103H81ZM134 80L119 115H149ZM97 64L100 61L103 64L100 67Z",
    )
    3 -> Woodcut(CROSS, tilt = 24f, drop = 2f)
    4 -> Woodcut( // Mary's mantle
        "M106 95A27 27 0 1 0 55 79Q57 94 68 98Q66 119 44 137Q78 153 120 143Q105 130 103 114Q109 107 106 95Z " +
            "M129 60H138V79H153V88H138V132H129V88H114V79H129Z",
        "M63 90A23 23 0 1 1 104 81Q95 63 84 69Q72 74 63 90Z " +
            "M81 87Q91 87 95 77Q96 87 102 92L99 94L98 100Q97 103 90 102L87 113Q79 105 81 87Z " +
            "M75 90Q77 125 104 138Q72 131 75 90Z",
    )
    5 -> Woodcut( // Simon helps carry the cross
        "M112 44L126 50L116 72L143 83L135 98L110 85L90 128L77 122L96 79L71 69L78 54L102 67Z " +
            "M41 103Q46 98 54 110L68 120Q76 122 85 130L103 131Q107 140 85 141L74 147L61 134Z " +
            "M157 97Q151 95 144 108L131 114Q115 112 101 124Q100 131 125 124L110 139L124 145L144 123Z",
    )
    6 -> Woodcut( // Veronica's veil
        "M53 51Q100 66 147 51Q137 89 148 136Q120 132 100 149Q80 132 52 136Q63 87 53 51Z",
        "M60 59Q97 71 140 59Q111 78 60 59ZM64 70Q74 91 60 129ZM136 70Q125 100 140 129Z " +
            "M79 88L75 76L90 83L98 73L108 83L125 76L120 89Q100 82 79 88Z " +
            "M81 94Q100 87 119 94L115 112L110 123L100 130L89 121L85 110Z " +
            "M86 98Q92 106 97 100ZM103 100Q108 106 114 98ZM100 99L97 112H102ZM95 118L100 120L105 118Z",
    )
    7 -> Woodcut(CROSS, tilt = 49f, drop = 12f)
    8 -> Woodcut( // Tears over Jerusalem
        "M47 129V108H60V97H67V108H78V125H85V106H90V99H96V106H104V99H110V106H115V113H127V100H135V94H144V129Q98 157 47 129Z " +
            "M100 40C98 53 77 74 100 77C123 74 102 53 100 40Z " +
            "M74 65C73 74 58 90 74 92C90 90 75 74 74 65ZM126 65C125 74 110 90 126 92C142 90 127 74 126 65Z",
        "M94 135V119Q100 108 106 119V135ZM56 115H60V123H56ZM66 115H70V123H66ZM131 110H135V119H131Z",
    )
    9 -> Woodcut(CROSS, tilt = 76f, drop = 21f)
    10 -> Woodcut( // The seamless tunic and the casting of lots
        "M86 50Q100 54 114 50L155 74L141 98L122 89L126 111L107 116L113 143Q89 147 66 141L78 89L59 98L45 74Z " +
            "M112 119L134 113L140 135L118 141Z",
        "M89 55Q100 58 111 55Q100 81 89 55ZM86 84L81 135L74 134ZM119 122H124V127H119ZM128 129H133V134H128Z",
    )
    11 -> Woodcut( // The nails
        "M87 47H113V56H106L100 152L94 56H87ZM46 76L67 65L71 73L66 76L90 140L56 81L50 84Z " +
            "M154 76L133 65L129 73L134 76L110 140L144 81L150 84Z",
        "M98 58H100V111ZM60 79L62 78L76 112ZM140 79L138 78L124 112Z",
    )
    13 -> Woodcut( // The linen
        CROSS + "M69 69Q100 99 131 69L146 124L125 133L121 98Q100 127 79 98L75 133L54 124Z",
        "M70 73Q100 121 130 73Q100 142 70 73ZM70 82L66 121L59 119ZM130 82L134 121L141 119Z",
    )
    14 -> Woodcut( // The sealed tomb
        "M47 135L55 91L67 72L107 57L131 69L146 113L153 135Z",
        "M69 81L106 62L121 69L105 66Z",
    )
    else -> Woodcut(CROSS) // Calvary
}

private val star = outline("M0 -9Q1 -1 7 0Q1 1 0 9Q-1 1 -7 0Q-1 -1 0 -9Z")
private val hills = outline("M-180 86C-26 95 -24 209 121 196Q193 189 273 127T380 99")
private val calvary = outline("M56 149Q100 121 144 149Q100 130 56 149ZM76 155Q100 140 124 155Q100 147 76 155Z")

private fun DrawScope.engravedSky() {
    repeat(48) { i ->
        rotate(7.5f * i, printCenter) {
            val end = if (i % 4 == 0) 8f else if (i % 2 == 0) 18f else 26f
            drawLine(ink, Offset(100f, 32f), Offset(100f, end),
                if (i % 4 == 0) 2.2f else 1f, StrokeCap.Round, alpha = .78f)
            drawCircle(ink, 1f, Offset(100f, end - 4f), alpha = .55f)
        }
    }
    repeat(8) { i ->
        translate(top = i * 7f) { drawPath(hills, ink, alpha = .25f, style = Stroke(.8f)) }
    }
    translate(-11f, 48f) { drawPath(star, ink) }
    translate(211f, 79f) { drawPath(star, ink) }
    translate(190f, 154f) { scale(.8f, Offset.Zero) { drawPath(star, ink) } }
    translate(12f, 131f) { scale(.7f, Offset.Zero) { drawPath(star, ink) } }
}

@Composable
internal fun StationPrint(number: Int, modifier: Modifier) {
    val block = remember(number) { stationBlock(number) }
    Canvas(modifier) {
        drawRect(Brush.radialGradient(listOf(paper, Color(0xFFE89985)), radius = size.maxDimension * .56f))
        // Scale the 200-unit square uniformly. The landscape and stars bleed onto wide pages.
        val unit = size.minDimension / 200f
        translate(center.x - unit * 100f, center.y - unit * 100f) {
            scale(unit, unit, Offset.Zero) {
                engravedSky()
                translate(top = block.drop) {
                    rotate(block.tilt, printCenter) {
                        drawPath(block.shape, ink)
                        block.cuts?.let { drawPath(it, paper) }
                    }
                }
                if (number == 12) drawPath(calvary, ink)
                if (number == 14) {
                    val stone = Offset(100f, 114f)
                    drawCircle(paper, 30f, stone)
                    drawCircle(ink, 27f, stone)
                    drawCircle(paper, 22f, stone, alpha = .5f, style = Stroke(1f))
                }
            }
        }
    }
}
