package app.prayerbook.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.model.readingPages
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.model.pick
import prayerbook.core.Language

// The cover uses warm printed inks. Interactions use the active device palette.
private val Umber = Color(0xFF201710)
private val Ivory = Color(0xFFFFF9ED)
private val Gilt = Color(0xFFFFE2AF)

@Composable
internal fun DailyRosary(
    item: Item,
    bookmark: Int?,
    onOpen: () -> Unit,
    onMysteries: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val usePrimary = scheme.surface.luminance() < .5f || LocalContrast.current
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.padding(horizontal = Space.edge).fillMaxWidth().press(onOpen)
        .clip(Space.large).background(Umber)) {
        // If the title needs the full width, dim the entire painting beneath the text.
        val wideText = fontScale > 1.15f || maxWidth < 310.dp || LocalContrast.current
        if (item.id == "rosary-joyful") {
            RosaryPortrait(Modifier.matchParentSize(), wideText, item.language == Language.FIL)
        } else {
            Image(printPainter(item.artwork), null, Modifier.matchParentSize()
                .padding(start = maxWidth * .20f), contentScale = ContentScale.Crop,
                alignment = BiasAlignment(.14f, -.82f))
            val wash = if (wideText) Modifier.background(Umber.copy(alpha = .84f)) else
                Modifier.background(Brush.horizontalGradient(0f to Umber, .21f to Umber,
                    .34f to Umber.copy(alpha = .89f), .66f to Color.Transparent))
            Spacer(Modifier.matchParentSize().then(wash))
        }
        val coverTitle = if (shortPrayerWindow || wideText || item.language == Language.FIL || maxWidth < 330.dp)
            Type.compactHero else Type.hero
        Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge)
            .padding(bottom = Space.gap)) {
            Row(Modifier.heightIn(min = Space.touch).press(onMysteries),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.hair)) {
                Text(words("All mysteries", "Mga misteryo"), color = Gilt, style = Type.action)
                Symbol(R.drawable.ic_chevron_right, 16.dp, Gilt)
            }
            val first = if (item.language == Language.FIL) item.title.substringBefore(" ng ")
                else item.title.substringBefore(' ')
            val title = first + "\n" + item.title.removePrefix(first).trimStart()
            Text(title, Modifier.semantics { heading() }, color = Ivory, style = coverTitle)
            Spacer(Modifier.height(Space.hair))
            Text(if (bookmark == null) words("5 decades", "5 dekada") else item.placeLabel(bookmark),
                color = Ivory, style = Type.counter)
            Spacer(Modifier.height(Space.hair))
            // One cover action, including its visual label. TalkBack encounters Resume only once.
            Surface(
                shape = CircleShape,
                color = if (usePrimary) scheme.primary else scheme.primaryContainer,
                contentColor = if (usePrimary) scheme.onPrimary else scheme.onPrimaryContainer
            ) {
                Row(Modifier.heightIn(min = Space.touch).padding(horizontal = Space.edge, vertical = Space.small),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Symbol(R.drawable.ic_book_open, 20.dp)
                    Text(if (bookmark == null) words("Pray Rosary", "Magrosaryo")
                        else words("Resume Rosary", "Ituloy ang Rosaryo"), style = Type.action)
                }
            }
        }
    }
}

internal fun Item.rosaryPlace(index: Int): String {
    val cue = readingPages().getOrNull(index)?.firstOrNull() ?: return title
    val place = if (cue.bead > 0) language.pick("Bead ${cue.bead}", "Butil ${cue.bead}") else cue.title
    val chapter = cue.mystery ?: if (index < (physicalRosaryStart() ?: 0))
        language.pick("Opening prayers", "Mga panimulang dasal") else language.pick("Closing prayers", "Pangwakas na dasal")
    return if (cue.text == cue.mystery) chapter else "$place · $chapter"
}

internal fun Item.placeLabel(bookmark: Int, includeStep: Boolean = false): String {
    // ReadingProgress stores the prayer group, not the narration's lead/response cue index.
    val cue = cues.asSequence().filter { it.beginsPrayer }.elementAtOrNull(bookmark)
        ?: return title
    return when {
        // A decade has several prayers without a bead and the Sign of the Cross occurs twice.
        includeStep && cue.bead == 0 -> language.pick("Step ${bookmark + 1}", "Hakbang ${bookmark + 1}") + "  ·  " + cue.title
        cue.decade == 0 && cue.bead > 0 -> language.pick("Opening  ·  Bead ${cue.bead}", "Simula  ·  Butil ${cue.bead}")
        cue.decade == 0 -> cue.title
        cue.bead == 0 -> language.pick("Decade ${cue.decade} of 5", "Dekada ${cue.decade} ng 5")
        else -> language.pick("Decade ${cue.decade}  ·  Bead ${cue.bead}", "Dekada ${cue.decade}  ·  Butil ${cue.bead}")
    }
}

/** Position the halo relative to the face so it stays aligned on narrow screens and tablets. */
@Composable
private fun RosaryPortrait(modifier: Modifier, wideText: Boolean, longTitle: Boolean) {
    val portrait = printPainter(R.drawable.mary)
    Canvas(modifier) {
        val width = size.width.coerceAtMost(392.dp.toPx())
        val artWidth = width * .85f
        val artHeight = artWidth * portrait.intrinsicSize.height / portrait.intrinsicSize.width
        val center = Offset(size.width - width * .265f, width * .317f)
        translate(center.x - artWidth / 2, center.y - artHeight * .34f) {
            with(portrait) { draw(Size(artWidth, artHeight)) }
        }
        val radius = width * .256f
        val ink = Gilt.copy(alpha = .74f)
        val stroke = .8.dp.toPx()
        drawArc(ink, -181f, 182f, false, center - Offset(radius, radius),
            Size(radius * 2, radius * 2), style = Stroke(stroke))
        for (i in -24..24) {
            rotate(i * 3.75f, center) {
                val length = when {
                    i % 4 == 0 -> .19f
                    i % 2 == 0 -> .13f
                    else -> .065f
                }
                drawLine(ink, center - Offset(0f, radius * 1.025f),
                    center - Offset(0f, radius * (1f + length)), stroke)
                if (i % 8 == 0) {
                    val glint = center - Offset(0f, radius * .91f)
                    val arm = radius * .045f
                    drawLine(ink, glint - Offset(arm, 0f), glint + Offset(arm, 0f), stroke)
                    drawLine(ink, glint - Offset(0f, arm), glint + Offset(0f, arm), stroke)
                    drawCircle(ink, arm * .42f, glint)
                }
            }
        }
        if (wideText) drawRect(Umber.copy(alpha = .83f))
        else drawRect(Brush.horizontalGradient(
            0f to Umber, .29f to Umber,
            (if (longTitle) .54f else .46f) to Umber.copy(alpha = .65f), .67f to Color.Transparent,
            startX = size.width - width, endX = size.width
        ))
    }
}
