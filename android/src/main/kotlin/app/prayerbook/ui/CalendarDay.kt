package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Observance.*
import prayerbook.core.PhilippineCalendar
import java.time.LocalDate

@Composable
internal fun CalendarDay(actions: Actions, date: LocalDate, shelves: List<Shelf>, prefs: Preferences) {
    val day = remember(date) { PhilippineCalendar.day(date) }
    var previewId by rememberSaveable(date) { mutableStateOf<String?>(null) }
    val prayers = remember(date, shelves, prefs) {
        calendarPrayers(date, shelves, prefs) { previewId = it.id }
    }
    CalendarCollection(actions, words("Day details", "Mga detalye ng araw"), date) {
        Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge)
            .padding(bottom = Space.row), verticalArrangement = Arrangement.spacedBy(Space.hair)) {
            Text(date.calendarLabel(prefs.language), Modifier.semantics { heading() }, style = pageHeading)
            Text(day.seasonLabel(prefs.language), style = Type.body, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val rank = day.calendarDetail(prefs.language)
        val label = when (day.featured) {
            PEDRO_CALUNGSOD, LORENZO_RUIZ -> rank + " · " + words("Philippines", "Pilipinas")
            else -> rank
        }
        val coverInk = when (day.featured) {
            HOLY_SATURDAY, ADVENT, SIMBANG_GABI, ALL_SOULS -> UndasInk
            NAZARENE, GOOD_FRIDAY, ASH_WEDNESDAY, PALM_SUNDAY -> CrossInk
            else -> ShrineInk
        }
        BookletCover(day.calendarTitle(prefs), label, coverInk, detailAbove = true,
            actionLabel = day.coverAction(prefs, shelves),
            open = { actions.openCalendarEvent(date, shelves, prefs) { previewId = it.id } }) {
            CalendarArtwork(date, prefs, it, landscape = true)
        }
        if (prayers.isNotEmpty()) CollectionSection(words("Prayers for this day", "Mga dasal sa araw na ito"))
        prayers.forEachIndexed { index, prayer ->
            val tone = when (prayer.icon) {
                R.drawable.ic_cross -> BookletTone.ROSE
                R.drawable.ic_heart -> BookletTone.SKY
                R.drawable.ic_calendar -> BookletTone.MINT
                R.drawable.ic_book_open -> BookletTone.SAND
                else -> BookletTone.IRIS
            }
            val (paper, ink) = calendarTone(tone)
            Line(prayer.title, prayer.detail, leading = { BookletSeal(prayer.icon, paper, ink) },
                verticalPadding = 10.dp, segment = segmentShape(index, prayers.size)) { prayer.open(actions) }
        }
    }
    // Keep only the ID across rotation. Resolve both choices against the installed edition.
    val selected = previewId?.let { shelves.calendarEntry(it) }
    if (selected != null) {
        val plan = actions.model.calendarNovenas(date, shelves).find { it.part.series == selected.part?.series }
        if (plan != null) NovenaDetails(actions, plan, prefs.language, selected, date) { previewId = null }
    }
}
