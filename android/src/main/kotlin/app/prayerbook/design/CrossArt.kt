package app.prayerbook.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

internal val CrossInk = Color(0xFF3C1E29)
private val calvary = BookletInks(
    CrossInk, Color(0xFF77312F), Color(0xFFB4523B), Color(0xFFD97C53), Color(0xFFF9B774), Color(0xFFFFF4CE),
)
private val moonlight = BookletInks(
    Color(0xFF182E40), Color(0xFF25495B), Color(0xFF397784), Color(0xFF79B6B0), Color(0xFFD9D991), Color(0xFFFFF2BE),
    night = true,
)
private val cross = printPath("M-4 0V-63H-28V-71H-4V-92H4V-71H28V-63H4V0Z")

/** The Holy Hour and Calvary use the same hills with different light and landmarks. */
@Composable
internal fun CrossPrint(hour: Boolean, modifier: Modifier) {
    BookletLandscape(if (hour) moonlight else calvary, modifier, landmark = {
        if (!hour) {
            at(183f, 138f, .66f, -8f) { drawPath(cross, CrossInk) }
            at(251f, 137f, 1.18f) { drawPath(cross, CrossInk) }
            at(313f, 136f, .65f, 8f) { drawPath(cross, CrossInk) }
        }
    })
}
