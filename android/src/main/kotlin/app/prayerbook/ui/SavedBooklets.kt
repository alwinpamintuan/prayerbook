package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.BookletId
import prayerbook.core.Language

@Composable
internal fun PrayerModel.rememberPlaces(shelves: List<Shelf>): List<SavedBooklet> {
    val language = LocalLanguage.current
    val marks = booklets.all()
    return remember(shelves, language, marks, reading.station) {
        savedBooklets(shelves, language, marks, reading)
    }
}

internal class SavedPlace(val key: String, val title: String, val detail: String?, val open: () -> Unit)

private fun SavedBooklet.row(resume: (SavedBooklet) -> Unit): SavedPlace {
    // On novenas the day identifies the saved prayer. Keep the exact part on its own line.
    val day = id.isNovena && " · " in detail
    val heading = if (day) "$title · ${detail.substringBefore(" · ")}" else title
    val part = if (day) detail.substringAfter(" · ") else detail
    return SavedPlace(mark.encode(), heading, part.ifBlank { null }) { resume(this) }
}

internal fun Actions.resumeBooklet(place: SavedBooklet) {
    openBooklet(place.mark.spec, place.source, place.mark, place.way)
}

internal fun todayPlaces(
    places: List<SavedBooklet>, routines: List<RoutineView>, language: Language,
    routineFirst: Boolean, resumeBooklet: (SavedBooklet) -> Unit, resumeRoutine: (RoutineView) -> Unit,
): List<SavedPlace> {
    val books = places.map { it.row(resumeBooklet) }
    val saved = routines.filter { it.available && it.saved != null }
        .sortedByDescending { it.saved?.updatedAt }.map { view ->
            val routine = view.routine
            SavedPlace("routine/${routine.id}", routine.title(language), view.savedPrayerLabel(language)) {
                resumeRoutine(view)
            }
        }
    return if (routineFirst) saved + books else books + saved
}

/** A tap returns straight to the last prayer. The list button reveals earlier places. */
@Composable
internal fun SavedBooklets(actions: Actions, places: List<SavedBooklet>) {
    val latest = places.firstOrNull()?.row(actions::resumeBooklet) ?: return
    var showing by remember { mutableStateOf(false) }
    val all = words("Saved places", "Mga tinandaan")
    val resume = words("Resume", "Ipagpatuloy")
    Line("$resume · ${latest.title}", latest.detail, R.drawable.ic_bookmark,
        segment = segmentShape(0, 1), verticalPadding = todayRowPadding(1),
        trailing = if (places.size <= 1) null else ({
            RoundAction(R.drawable.ic_list, all, tonal = false) { showing = true }
        }), action = latest.open)
    if (showing) SavedPlacesSheet(places.map { it.row(actions::resumeBooklet) }) { showing = false }
}

@Composable
internal fun SavedPlacesSheet(places: List<SavedPlace>, dismiss: () -> Unit) {
    OptionsSheet(onDismissRequest = dismiss) {
        Row(Modifier.fillMaxWidth().padding(start = Space.edge, end = Space.small, bottom = Space.gap),
            verticalAlignment = Alignment.CenterVertically) {
            Text(words("Saved places", "Mga tinandaan"), Modifier.weight(1f).semantics { heading() }, style = Type.section)
            RoundAction(R.drawable.ic_x, words("Close", "Isara"), false) { dismiss() }
        }
        LazyColumn(Modifier.fillMaxWidth().navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = Space.section)) {
            itemsIndexed(places, key = { _, place -> place.key }) { i, place ->
                Line(place.title, place.detail, R.drawable.ic_bookmark,
                    segment = segmentShape(i, places.size)) {
                    dismiss()
                    place.open()
                }
            }
        }
    }
}

/** The saved edition is the only thing shown until the reader makes a choice. */
@Composable
internal fun ReturnToBooklet(
    place: SavedBooklet, requested: Int?, back: () -> Unit, resolve: (Boolean) -> Unit,
) {
    val another = when {
        requested != null -> words("Go to station $requested", "Pumunta sa estasyon $requested")
        place.id == BookletId.UNDAS -> words("Choose another visit", "Pumili ng pagdalaw")
        else -> words("Start over", "Magsimulang muli")
    }
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(words("Saved place", "Tinandaan"), back)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = Space.edge, vertical = Space.row),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (!enlargedText) {
                val art = Modifier.width(if (shortPrayerWindow) 144.dp else 168.dp)
                when (place.id) {
                    BookletId.UNDAS, BookletId.WAKE, BookletId.PASIYAM, BookletId.ROSARY,
                    BookletId.LITANY, BookletId.REST, BookletId.FORTIETH_DAY, BookletId.ANNIVERSARY,
                    BookletId.MEMORIAL -> VigilCandle(art.aspectRatio(292f / 252f))
                    BookletId.HOLY_HOUR, BookletId.VISIT -> EucharisticHost(art.aspectRatio(250f / 258f))
                    BookletId.WAY, BookletId.FIRST_FRIDAY -> RadiantCross(art.aspectRatio(208f / 132f))
                    else -> IntentionLily(art.aspectRatio(238f / 155f))
                }
                Spacer(Modifier.height(Space.section))
            }
            BookletCoverTitle(place.title)
            if (place.detail.isNotEmpty()) {
                Spacer(Modifier.height(Space.row))
                Text(place.detail, style = Type.strong, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center)
            }
        }
        TextButton(onClick = { resolve(false) }, Modifier.align(Alignment.CenterHorizontally)
            .heightIn(min = Space.touch).padding(horizontal = Space.small)) {
            Text(another, style = Type.action, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(Space.small))
        ReaderActions(words("Resume", "Ipagpatuloy"), more = null) { resolve(true) }
    }
}
