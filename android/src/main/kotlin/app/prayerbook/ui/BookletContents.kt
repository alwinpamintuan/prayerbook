package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.*

private data class Stop(val place: BookletPlace, val title: String, val detail: String?)

/** Reader chrome is much shorter than a collection cover. Keep the strand and
 * booklet context visible at typical phone heights, including a 6-inch display. */
private val compactBookletWindow: Boolean
    @Composable get() = enlargedText || with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.height.toDp() < 620.dp
    }

private fun BookletSection.stops(language: Language, hour: Boolean): List<Stop> {
    if (kind == BookletKind.ROSARY) {
        val chapters = readerItem(language).prayerChapters(pages.map { it.first() })
        return chapters.map { chapter ->
            Stop(BookletPlace(id, chapter.rows.first().first), chapter.title, chapter.mystery ?: title)
        }
    }
    val focus = pages.first().first().text
    if (hour && minutes > 0) return listOf(Stop(BookletPlace(id), focus, "$title · $minutes min"))
    val detail = when {
        minutes > 0 -> "$focus · $minutes min"
        hour && id.startsWith("visit-") -> focus
        else -> responseCountLabel(language) ?: subtitle.ifEmpty { null }
    }
    return listOf(Stop(BookletPlace(id), outlineTitle(language), detail))
}

@Composable
internal fun BookletContents(
    sections: List<BookletSection>, place: BookletPlace?, dismiss: () -> Unit,
    favorite: @Composable () -> Unit, context: String? = null, onOutline: (() -> Unit)? = null,
    returnPoint: BookletPlace? = null,
    select: (BookletPlace?) -> Unit,
) {
    val language = LocalLanguage.current
    val way = sections.any { it.station > 0 }
    val hour = sections.any { it.minutes > 0 && it.art == BookletArt.HOST }
    val stops = remember(sections, language) {
        sections.flatMap { it.stops(language, hour) }
    }
    val current = stops.indexOfLast { place != null && place.section == it.place.section && place.page >= it.place.page }
    val colors = MaterialTheme.colorScheme
    OptionsSheet(onDismissRequest = dismiss) {
        val viewBook = words("View booklet", "Tingnan ang aklat")
        val compact = compactBookletWindow
        Row(Modifier.fillMaxWidth().padding(start = Space.edge, end = Space.small, bottom = Space.small),
            verticalAlignment = Alignment.CenterVertically) {
            Text(if (compact) words("Order", "Mga bahagi") else words("Order of prayer", "Pagkakasunod ng dasal"),
                Modifier.weight(1f).semantics { heading() }, style = if (compact) Type.strong else Type.section)
            if (compact && onOutline != null) RoundAction(R.drawable.ic_book_open, viewBook, false, action = onOutline)
            favorite()
            RoundAction(R.drawable.ic_x, words("Close", "Isara"), false, action = dismiss)
        }
        if (!compact && (context != null || onOutline != null)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.small),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                if (context != null) Text(context, Modifier.weight(1f), style = Type.detail, color = colors.onSurfaceVariant)
                if (onOutline != null) TextButton(onClick = onOutline) {
                    Symbol(R.drawable.ic_book_open, 18.dp)
                    Spacer(Modifier.width(Space.small))
                    Text(viewBook, style = Type.action)
                }
            }
        }
        if (returnPoint != null && returnPoint.section != place?.section) {
            val cue = sections.find { it.id == returnPoint.section }?.pages?.getOrNull(returnPoint.page)?.firstOrNull()
            if (cue != null) TextButton(onClick = { select(returnPoint) },
                modifier = Modifier.padding(horizontal = Space.gap)) {
                Symbol(R.drawable.ic_bookmark, 18.dp)
                Spacer(Modifier.width(Space.small))
                val title = words("Resume Rosary", "Ituloy ang Rosaryo")
                val bead = cue.bead
                val position = if (bead > 0) words("Bead $bead", "Butil $bead") else cue.title
                val destination = listOfNotNull(cue.mystery, position).distinct().joinToString(" · ")
                if (compact) {
                    Text(title, Modifier.semantics { stateDescription = destination }, style = Type.action)
                } else Column {
                    Text(title, style = Type.action)
                    Text(destination, style = Type.detail, color = colors.onSurfaceVariant)
                }
            }
        }
        val start = if (compact) current else current - 1
        LazyColumn(Modifier.fillMaxWidth().navigationBarsPadding(),
            state = rememberLazyListState(start.coerceAtLeast(0)),
            contentPadding = PaddingValues(bottom = Space.section)) {
            itemsIndexed(stops) { i, stop ->
                val part = sections.indexOfFirst { it.id == stop.place.section }
                val section = sections[part]
                val active = i == current
                val choosePage = active && section.pages.size > 1
                val detail = if (choosePage && section.kind != BookletKind.ROSARY) {
                    val n = requireNotNull(place).page + 1
                    if (section.kind == BookletKind.LITANY) language.invocationLabel(n, section.pages.size)
                    else language.responseLabel(n, section.pages.size)
                } else stop.detail
                val ink = if (active) colors.onPrimaryContainer else colors.onSurface
                val number = when {
                    way -> section.station
                    hour -> if (section.minutes > 0 || section.id == "closing") 0 else part / 2 + 1
                    else -> part + 1
                }
                CompositionLocalProvider(LocalContentColor provides ink) {
                    val title = if (enlargedText && (way || hour) && number > 0) "$number. ${stop.title}" else stop.title
                    Line(title, detail, segment = segmentShape(i, stops.size),
                        container = if (active) colors.primaryContainer else colors.surfaceContainer,
                        detailColor = if (active) ink else colors.onSurfaceVariant,
                        leading = {
                            when {
                                hour && section.minutes > 0 ||
                                    section.kind == BookletKind.ROSARY && stop.place.page > 0 ->
                                    Box(Modifier.size(36.dp).background(colors.surface, CircleShape), Alignment.Center) {
                                        val icon = if (hour) R.drawable.ic_pace_clock else R.drawable.ic_devotion
                                        Symbol(icon, color = colors.primary)
                                    }
                                else -> BookletBadge(number)
                            }
                        },
                        trailing = {
                            if (active) Symbol(R.drawable.ic_bookmark, label = words("Current prayer", "Kasalukuyang dasal"))
                            if (!active || choosePage) Symbol(R.drawable.ic_chevron_right)
                            Spacer(Modifier.width(Space.small))
                        }) {
                        select(if (choosePage) null else stop.place)
                    }
                }
            }
        }
    }
}

@Composable
internal fun BookletMeter(position: BookletPosition, hint: String, choose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val (caption, n, count) = position
    Column(Modifier.fillMaxWidth().heightIn(min = Space.touch).semantics {
        onClick(label = hint, action = null)
        liveRegion = LiveRegionMode.Polite
    }.press(choose).padding(horizontal = Space.edge, vertical = Space.gap),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        if (n > 0 && count in 2..14 && !compactBookletWindow) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.hair)) {
                for (part in 1..count) {
                    val fill = if (part <= n) colors.primary else colors.outlineVariant
                    Spacer(Modifier.size(if (part == n) 30.dp else 14.dp, 6.dp).background(fill, CircleShape))
                }
            }
            Spacer(Modifier.height(Space.gap))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(caption, Modifier.weight(1f, fill = false), style = Type.counter, color = colors.primary,
                textAlign = TextAlign.Center)
            Spacer(Modifier.width(Space.hair))
            Symbol(R.drawable.ic_chevron_right, 16.dp, colors.primary)
        }
    }
}
