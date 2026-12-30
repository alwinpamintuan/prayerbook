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
import androidx.compose.ui.graphics.drawscope.scale

// The landscape has fixed-print inks, like the Undas and shrine covers.
private val dawn = BookletInks(
    Color(0xFF373058), Color(0xFF7868A2), Color(0xFF876EA9), Color(0xFF9690D5),
    Color(0xFFF7BCC5), Color(0xFFFFDD99),
)
private val sky = Brush.verticalGradient(0f to dawn.mist, .38f to dawn.gold, .63f to dawn.sun, endY = 244f)
private val clouds = printPath("M0 61Q34 51 53 65Q72 62 82 70H0M372 37Q334 32 315 45Q289 40 282 53H372" +
    "M108 80Q136 70 159 80M240 94Q263 83 287 94")
private val distant = printPath("M0 80L69 112L105 102L180 140L244 119L276 120L372 79V209H0")
private val middle = printPath("M0 101Q53 122 75 121L154 152Q230 121 270 132Q333 109 372 110V215H0")
private val near = printPath("M0 115Q93 160 180 154L296 132L372 141V204H0")
private val hill = printPath("M0 177Q60 183 165 149T372 149V244H0")
private val slope = printPath("M1 143Q110 150 203 197L54 216Z")
private val field = printPath("M0 136Q82 146 209 203Q315 161 372 167V244H0")
private val path = printPath("M204 142Q143 154 207 168C333 193 142 201 152 244H216C203 200 336 189 214 165Q158 156 207 142")
private val vines = printPath((0..5).joinToString(" ") {
    "M0 ${146 + it * 10}Q90 ${159 + it * 9} ${187 - 9 * it} ${199 + it * 6}M275 ${176 + it * 8}L372 ${135 + it * 12}"
})
private val birds = printPath("M68 41q9 0 12 4q2-7 13-9q-10 4-12 13q-4-6-13-8M96 55q6-2 10 1q2-5 9-6q-6 3-8 9q-6-4-11-4" +
    "M266 71q5-1 8 2q1-4 8-6q-6 4-7 9q-5-4-9-5")
private val bank = printPath("M-3 151Q21 159 30 190T99 248H-3")
private val side = printPath("M0 0V-31L18-50L60-34V0")
private val front = printPath("M-17 0V-30L0-50L18-31V0")
private val roof = printPath("M-22-27L0-56L39-53L66-29L18-29L0-47L-16-27")
private val door = printPath("M-8 0V-14A8 8 0 0 1 8-14V0")
private val tower = printPath("M20-38V-65H39V-32")
private val bell = printPath("M17-45V-65H31V-43")
private val steeple = printPath("M13-64L27-83L43-64ZM21-52V-58A3 3 0 0 1 27-58V-52")
private val cross = printPath("M27-94V-79M21-89H33")
private val windows = printPath("M28-8v-9a3 3 0 0 1 6 0v9M45-8v-9a3 3 0 0 1 6 0v9")

private fun DrawScope.chapel() = at(206f, 144f) {
    drawPath(side, Color(0xFF8A5A80))
    drawPath(front, Color(0xFFFFC482))
    drawPath(roof, Color(0xFF573356))
    drawPath(door, Color(0xFF6D4668))
    drawCircle(Color(0xFF8C5064), 5f, Offset(0f, -32f))
    drawCircle(Color(0xFFFFF3B9), 3f, Offset(0f, -32f))
    drawPath(tower, Color(0xFF96516A))
    drawPath(bell, Color(0xFFFFE297))
    drawPath(steeple, Color(0xFF523357))
    drawPath(cross, Color(0xFF523357), style = Stroke(2f))
    drawPath(windows, Color(0xFFFFCA7E))
}

private fun DrawScope.flowers() {
    drawPath(bank, Color(0xFF31294E))
    sprig(Color(0xFF8782B6), 6f, 229f, 1f, -32f)
    sprig(Color(0xFF8782B6), 27f, 245f, .7f, 22f)
    sprig(Color(0xFFC98AB1), 2f, 216f, .71f, 13f)
    sprig(Color(0xFFC98AB1), 79f, 248f, .46f, 0f)
    flower(18f, 196f, .41f, 20f, Color(0xFFFFF5DA))
    flower(47f, 222f, .84f, 34f, Color(0xFFFFF5DA))
    flower(15f, 238f, .65f, 6f, Color(0xFFFFCFA7))
    flower(82f, 232f, .45f, 42f, Color(0xFFFFF5DA))
}

@Composable
internal fun ChapelPrint(modifier: Modifier) = Canvas(modifier) {
    val factor = maxOf(size.width / 372f, size.height / 244f)
    at((size.width - factor * 372f) / 2f, (size.height - factor * 244f) / 2f, factor) {
        drawRect(sky, size = Size(372f, 244f))
        drawPath(clouds, Color(0xFFFFF4D8), .59f)
        val sunlight = Color(0xFFFFF4C8)
        val center = Offset(174f, 128f)
        drawCircle(sunlight, 80f, center, .17f)
        drawCircle(sunlight, 61f, center, .26f)
        drawCircle(Color(0xFFFFF7D3), 47f, center)
        rays(sunlight, center, 64, radius = 51f)
        spark(sunlight, 119f, 31f, 5f)
        spark(sunlight, 141f, 44f, 3f)
        spark(sunlight, 245f, 32f, 4f)
        spark(sunlight, 319f, 75f, 5f)
        drawPath(distant, Color(0xFFC089AA))
        drawPath(middle, dawn.land)
        drawPath(near, Color(0xFF66558D))
        tree(276f, 140f, .74f, dawn)
        tree(295f, 138f, .96f, dawn)
        tree(315f, 139f, .65f, dawn)
        tree(145f, 153f, .61f, dawn)
        tree(129f, 154f, .86f, dawn)
        chapel()
        drawPath(hill, Color(0xFF514479))
        drawPath(slope, Color(0xFFE5939B))
        drawPath(field, Color(0xFF352F60))
        drawPath(path, Color(0xFFFFCB8A))
        drawPath(vines, Color(0xFFA47DB0), style = Stroke(3f))
        tree(46f, 171f, 1.42f, dawn)
        tree(69f, 176f, .99f, dawn)
        tree(338f, 180f, 1.48f, dawn)
        tree(358f, 178f, 1.1f, dawn)
        drawPath(birds, Color(0xFF4B325D))
        flowers()
        scale(-1f, 1f, Offset(186f, 0f)) { flowers() }
    }
}
