package app.prayerbook.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Cue
import prayerbook.core.Language
import prayerbook.core.Voice
import prayerbook.pack.ReadingLayout
import prayerbook.pack.Rhythm

internal fun Language.mysteryTitle(number: Int) = when (number) {
    1 -> pick("First mystery", "Unang misteryo")
    2 -> pick("Second mystery", "Ikalawang misteryo")
    3 -> pick("Third mystery", "Ikatlong misteryo")
    4 -> pick("Fourth mystery", "Ikaapat na misteryo")
    else -> pick("Fifth mystery", "Ikalimang misteryo")
}

/** A day can have a short prefix such as “Pasiyam 3 · ” in the collection. The reader
 * already shows the series and day, so keep just the reflection in the main heading. */
internal fun Item.dayHeading(day: Part): String {
    val prefix = title.substringBefore(" · ")
    val series = day.series.title(language)
    val label = language.pick("Day ${day.number}", "Araw ${day.number}")
    val short = prefix.removeSuffix(" ${day.number}")
    val numbered = short != prefix && (series == short || series.endsWith(" $short"))
    return if (numbered || prefix == label) title.substringAfter(" · ").ifBlank { title } else title
}

internal fun Item.heading(cue: Cue?, multiple: Boolean): String {
    val stop = part
    return when {
        stop != null && stop.series.fromStudio -> dayHeading(stop)
        hasGuidePages -> title
        multiple && cue != null -> cue.mystery ?: cue.title
        revision > 1 || stop == null -> title
        stop.series == Series.STATIONS -> title.removePrefix("${stop.number}. ")
        stop.series == Series.SIMBANG -> title.substringAfter(" · ")
        else -> title.substringBefore(" · ")
    }
}

internal fun Item.chapter(cue: Cue?, index: Int, count: Int): String? {
    val stop = part
    return when {
        stop != null -> stop.positionLabel(language)
        count == 1 || hasGuidePages -> null
        cue?.mystery != null -> language.mysteryTitle(cue.decade)
        cue != null && cue.decade > 0 -> language.pick("Decade ${cue.decade} of 5", "Dekada ${cue.decade} ng 5")
        index > count / 2 -> language.pick("Closing prayers", "Pangwakas na dasal")
        else -> language.pick("Opening prayers", "Panimulang dasal")
    }
}

/** Show the prayer name separately from the mystery the family is contemplating.
 * For response guides, keep the shrine name in the app bar and the devotion on the page. */
internal data class ReaderHeading(val chapter: String?, val subject: String?, val prayer: String)

internal val Item.shrineTitle: String?
    get() = if (guide?.layout == ReadingLayout.RESPONSES && id.startsWith("pack/prayerbook.shrines/"))
        title.substringBefore(" · ", "").takeIf { it.isNotBlank() }
    else null

internal fun Item.readerHeading(cue: Cue?, index: Int, count: Int): ReaderHeading {
    val chapter = chapter(cue, index, count)
    if (cue?.mystery != null && cue.text != cue.mystery) {
        return ReaderHeading(chapter, cue.mystery, cue.title)
    }
    if (shrineTitle != null) {
        val rhythm = when (guide?.rhythm) {
            Rhythm.WEDNESDAY -> language.pick("Wednesday devotion", "Debosyon tuwing Miyerkules")
            Rhythm.FRIDAY -> language.pick("Friday devotion", "Debosyon tuwing Biyernes")
            else -> guide?.rhythm?.let { language.pick(it.en, it.fil) }
        }
        return ReaderHeading(rhythm, title.substringAfter(" · "), language.pick("Prayer and response", "Dasal at tugon"))
    }
    return ReaderHeading(chapter, null, heading(cue, count > 1))
}

@Composable
internal fun ReaderPage(item: Item, cues: List<Cue>, index: Int, count: Int, compact: Boolean = false) {
    val cue = cues.firstOrNull()
    val announcing = cue != null && cue.text == cue.mystery
    val labels = item.readerHeading(cue, index, count)
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (labels.chapter != null) {
            Text(labels.chapter, textAlign = TextAlign.Center,
                style = Type.label, color = colors.onSurfaceVariant)
        }
        if (labels.subject != null) {
            Text(labels.subject, Modifier.padding(top = Space.hair).semantics { heading() },
                textAlign = TextAlign.Center, style = Type.section)
        }
        if (!compact || labels.subject == null) {
            Box(Modifier.padding(top = if (labels.chapter == null) 0.dp else 14.dp)) { ReadingFlourish() }
        }
        val gap = if (compact || labels.subject == null) Space.gap else 28.dp
        Text(labels.prayer, Modifier.padding(top = gap).semantics { heading() },
            textAlign = TextAlign.Center, style = Type.title)
    }
    val separation = if (compact) Space.row else Space.section
    Spacer(Modifier.height(separation))
    if (announcing) {
        Text(words("Pause to reflect on this mystery.", "Pagnilayan ang misteryong ito."),
            Modifier.fillMaxWidth(), style = Type.prayer, textAlign = TextAlign.Center, color = colors.onSurfaceVariant)
        return
    }

    PrayerVerses(item, cues, separation)
}

@Composable
internal fun PrayerVerses(
    item: Item, cues: List<Cue>, separation: Dp, compact: Boolean = false,
    lines: ReaderLines? = null, spoken: Int = -1,
    showRoles: Boolean = true, distance: Boolean = false, quiet: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val responsive = showRoles && cues.any { it.voice == Voice.RESPONSE } && cues.any { it.voice == Voice.LEAD }
    cues.forEachIndexed { i, phrase ->
        val beginsTurn = responsive && cues.getOrNull(i - 1)?.voice != phrase.voice
        if (i > 0) Spacer(Modifier.height(if (beginsTurn) separation else Space.row))
        val response = !quiet && phrase.voice == Voice.RESPONSE
        if (beginsTurn) {
            val role = if (response) item.language.pick("All", "Lahat") else item.language.pick("Leader", "Namumuno")
            Text(role, Modifier.fillMaxWidth().readerTextLine(lines, 2 * i).semantics { heading() },
                onTextLayout = { lines?.measure(2 * i, it) },
                style = Type.action, color = if (response) colors.primary else colors.onSurfaceVariant)
            Spacer(Modifier.height(if (compact) Space.hair else Space.small))
        }
        val style = when {
            distance && response -> Type.distanceResponse
            distance -> Type.distancePrayer
            response -> Type.response
            else -> Type.prayer
        }
        val ink by animateColorAsState(when {
            spoken >= 0 && spoken != i -> colors.onSurfaceVariant
            response -> colors.primary
            else -> colors.onSurface
        }, animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(), label = "spoken verse")
        val highlight = if (spoken != i) Modifier else Modifier.semantics { selected = true }.drawBehind {
            val x = -Space.small.toPx()
            val inset = Space.hair.toPx()
            drawLine(colors.primary, Offset(x, inset), Offset(x, size.height - inset), 3.dp.toPx(), StrokeCap.Round)
        }
        Text(phrase.text, Modifier.fillMaxWidth().readerTextLine(lines, 2 * i + 1).then(highlight),
            style = if (item.isBeadDevotion) style.copy(lineBreak = LineBreak.Heading) else style,
            onTextLayout = { lines?.measure(2 * i + 1, it) }, color = ink)
    }
}
