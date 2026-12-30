package app.prayerbook.ui

import android.animation.ValueAnimator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Language

@Composable
internal fun StationPath(day: Part) {
    val colors = MaterialTheme.colorScheme
    val stop = day.number - 1
    val travel = if (ValueAnimator.areAnimatorsEnabled()) animateFloatAsState(
        stop.toFloat(), MaterialTheme.motionScheme.fastSpatialSpec(), label = "current station"
    ) else null
    // The stops stay put even as the larger cross moves along the path.
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = Space.hair).height(34.dp),
        contentAlignment = Alignment.CenterStart) {
        // Keep the nearest two dots visible on narrow displays.
        val marker = minOf(34.dp, maxWidth / day.series.length * 1.3f)
        val pitch = (maxWidth - marker) / (day.series.length - 1)
        Canvas(Modifier.fillMaxSize()) {
            val start = Offset(marker.toPx() / 2, center.y)
            drawLine(colors.outlineVariant, start, Offset(size.width - start.x, center.y), 2.dp.toPx())
            repeat(day.series.length) { i ->
                val point = start + Offset(pitch.toPx() * i, 0f)
                drawCircle(colors.surface, 6.5.dp.toPx(), point)
                drawCircle(if (i <= stop) colors.primary else colors.outlineVariant, 4.5.dp.toPx(), point)
            }
        }
        Box(Modifier.offset {
            val position = (travel?.value ?: stop.toFloat()).coerceIn(0f, day.series.length - 1f)
            IntOffset((pitch * position).roundToPx(), 0)
        }.size(marker).background(colors.primary, Emblems.rosette), contentAlignment = Alignment.Center) {
            Symbol(R.drawable.ic_cross, marker * .53f, colors.onPrimary)
        }
    }
}

@Composable
internal fun StationPage(frame: BookFrame, compact: Boolean) {
    val day = requireNotNull(frame.item.part)
    val n = day.number
    val gap = if (compact) Space.gap else Space.edge
    if (!compact) {
        val height = if (frame.item.language == Language.FIL) 192.dp else 232.dp
        Spacer(Modifier.height(gap))
        val art = Modifier.fillMaxWidth().height(height).clip(Space.large)
        if (n == 2 || frame.item.cover != null) {
            Artwork(if (n == 2) R.drawable.stations else R.drawable.print_stations, art, frame.item.cover,
                alignment = if (n == 2) BiasAlignment(0f, -.72f) else Alignment.Center)
        } else {
            StationPrint(n, art)
        }
    }
    Spacer(Modifier.height(gap))
    ReaderTitle(frame.item.title.removePrefix("$n. "), compact = true)
    Spacer(Modifier.height(gap))
    PrayerVerses(frame.item, frame.page, Space.row, compact, frame.leaf.lines, showRoles = false)
}

// In these two original novenas the intention is printed as the first paragraph.
private val Item.intentionInText: Boolean get() = revision == 1 &&
    (part?.series == Series.JOSEPH || part?.series == Series.JUDE) &&
    cues.singleOrNull()?.text?.contains("\n\n") == true

internal fun Item.intentionTitle(): String {
    val day = part ?: return title
    return when {
        canPrayMercyJourney -> mercyPetition().title
        intentionInText -> cues.single().text.substringBefore("\n\n")
        day.series == Series.SIMBANG && revision == 1 -> title.substringAfter(" · ")
        else -> dayHeading(day)
    }
}

@Composable
internal fun NovenaHeading(day: Part, title: String, prayed: Set<String>, small: Boolean) {
    DayProgress(day, prayed)
    Spacer(Modifier.height(if (small) Space.small else Space.row))
    PageCaption(day.positionLabel(LocalLanguage.current))
    Spacer(Modifier.height(if (small) Space.hair else Space.small))
    ReaderTitle(title, compact = true)
}

@Composable
internal fun NovenaPage(frame: BookFrame, compact: Boolean, prayed: Set<String>, undo: () -> Unit) {
    val item = frame.item
    val day = requireNotNull(item.part)
    val small = compact || item.language == Language.FIL
    NovenaHeading(day, item.intentionTitle(), prayed, small)
    if (!compact) {
        val child = day.series.isSantoNino
        val art = when {
            child -> R.drawable.filipino
            day.series == Series.JOSEPH -> R.drawable.novenas
            day.series == Series.SIMBANG -> R.drawable.print_filipino
            else -> R.drawable.print_novenas
        }
        Spacer(Modifier.height(if (small) Space.gap else Space.edge))
        Artwork(art, Modifier.fillMaxWidth().height(if (small) 138.dp else 197.dp).clip(Space.large),
            item.cover, if (child) BiasAlignment(0f, -.94f) else Alignment.Center)
    }
    Spacer(Modifier.height(if (small) Space.row else Space.edge))
    val prayer = if (item.intentionInText) frame.page.drop(1) else frame.page
    PrayerVerses(item, prayer, if (small) Space.gap else Space.row, compact, frame.leaf.lines, showRoles = false)
    if (day.key in prayed) UndoDayMark(undo)
}
