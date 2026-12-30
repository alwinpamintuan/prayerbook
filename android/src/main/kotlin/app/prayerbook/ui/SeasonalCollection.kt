package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Language
import prayerbook.core.Mystery
import prayerbook.core.Prayers
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@Composable
internal fun SeasonalCollection(actions: Actions, date: LocalDate, shelves: List<Shelf>, prefs: Preferences) {
    val focus = remember(date) { date.seasonalFocus() }
    val prayers = remember(focus, shelves) { focus.readings(shelves) }
    val title = when {
        enlargedText && focus.isMarian -> date.calendarLabel(prefs.language, "MMMM")
        focus.isMarian -> focus.subtitle(prefs.language)
        else -> words("Seasonal prayers", "Mga dasal sa panahon")
    }
    CalendarCollection(actions, title, date) {
        Box(Modifier.padding(horizontal = Space.edge).fillMaxWidth().aspectRatio(372f / 194f).clip(Space.large)) {
            val art = Modifier.matchParentSize()
            when (focus) {
                SeasonalFocus.DEPARTED -> GravesidePrint(art)
                SeasonalFocus.ADVENT -> CandlePrint(art)
                SeasonalFocus.LENT -> CrossPrint(hour = false, modifier = art)
                else -> Artwork(focus.artwork, art, alignment = BiasAlignment(0f, -.5f))
            }
            if (focus.isMarian) Artwork(R.drawable.rosary_filigree, art)
        }
        val subtitle = when (focus) {
            SeasonalFocus.ROSARY -> words("October · Marian devotions", "Oktubre · Mga debosyon kay Maria")
            SeasonalFocus.MARIAN -> words("May · Marian devotions", "Mayo · Mga debosyon kay Maria")
            else -> focus.subtitle(prefs.language)
        }
        CalendarCollectionTitle(focus.title(prefs.language), subtitle)
        if (prayers.isNotEmpty()) {
            CollectionSection(words("Prayers", "Mga dasal"))
            prayers.forEachIndexed { index, prayer ->
                Line(prayer.title, leading = {
                    Artwork(prayer.artwork, Modifier.size(Space.touch).clip(RoundedCornerShape(Space.row)), prayer.cover)
                }, segment = segmentShape(index, prayers.size)) { actions.open(prayer) }
            }
        }
        MysteryList(actions, date, shelves, prefs)
        if (focus.isMarian) MarianShortcuts(actions, shelves)
    }
}

@Composable
private fun MysteryList(actions: Actions, date: LocalDate, shelves: List<Shelf>, prefs: Preferences) {
    val selected = Prayers.today(date, prefs.seasonal)
    val sunday = Prayers.today(date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)), prefs.seasonal)
    val sets = remember(selected, shelves) {
        listOf(selected, Mystery.JOYFUL, Mystery.SORROWFUL, Mystery.LUMINOUS, Mystery.GLORIOUS)
            .distinct().mapNotNull { set -> shelves.calendarRosary(set)?.let { set to it } }
    }
    if (sets.isEmpty()) return
    val today = localPrayerTime().toLocalDate()
    CollectionSection(mysteryHeading(date, today, prefs.language))
    val scheme = MaterialTheme.colorScheme
    val reading = actions.model.reading
    sets.forEachIndexed { index, (set, prayer) ->
        val active = set == selected
        val ink = if (active) scheme.onPrimaryContainer else scheme.onSurface
        val detail = if (active) ink else scheme.onSurfaceVariant
        CompositionLocalProvider(LocalContentColor provides ink) {
            Box(Modifier.semantics { this.selected = active }) {
                val context = if (reading.started(prayer)) {
                    val place = prayer.placeLabel(reading.index(prayer))
                    words("Resume · $place", "Ituloy · $place")
                } else rosarySchedule(set.ordinal, sunday.ordinal)
                Line(prayer.title, context, leading = {
                    val size = if (shortPrayerWindow) Space.touch else 52.dp
                    Artwork(mysteryIllustration(prayer.id, 1), Modifier.size(size).clip(RoundedCornerShape(Space.row)),
                        alignment = BiasAlignment(.16f, -.56f))
                }, trailing = {
                    Box(Modifier.padding(horizontal = Space.small)) {
                        if (active) Symbol(R.drawable.ic_arrow_right, 20.dp, ink)
                        else Symbol(R.drawable.ic_chevron_right, 18.dp, detail)
                    }
                }, segment = segmentShape(index, sets.size),
                    container = if (active) scheme.primaryContainer else scheme.surfaceContainer,
                    detailColor = detail) { actions.open(prayer) }
            }
        }
    }
}

internal fun mysteryHeading(date: LocalDate, today: LocalDate, language: Language): String {
    val label = date.calendarLabel(language, if (date == today) "EEEE" else "EEEE, MMM d")
    return if (date == today) language.pick("Today · $label", "Ngayon · $label")
        else language.pick("For $label", "Para sa $label")
}

@Composable
private fun MarianShortcuts(actions: Actions, shelves: List<Shelf>) {
    val prayers = remember(shelves) {
        listOfNotNull(shelves.calendarItem(CalendarText.LORETO), shelves.calendarItem(CalendarText.MEMORARE))
    }
    if (prayers.isEmpty()) return
    CollectionSection(words("With Mary", "Kasama si Maria"))
    val inset = Modifier.padding(horizontal = Space.edge)
    if (compactRows || enlargedText || prayers.any { it.title.length > 18 }) {
        Column(inset, verticalArrangement = Arrangement.spacedBy(Space.small)) {
            prayers.forEach { prayer -> MarianAction(prayer, Modifier.fillMaxWidth()) { actions.open(prayer) } }
        }
    } else {
        Row(inset.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Space.small)) {
            prayers.forEach { prayer -> MarianAction(prayer, Modifier.weight(1f).fillMaxHeight()) { actions.open(prayer) } }
        }
    }
}

@Composable
private fun MarianAction(prayer: Item, modifier: Modifier, open: () -> Unit) {
    val loreto = prayer.id == CalendarText.LORETO.id
    val (paper, ink) = calendarTone(if (loreto) BookletTone.SAND else BookletTone.ROSE)
    Row(modifier.heightIn(min = 56.dp).press(open).background(paper, Space.corner).padding(Space.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.CenterHorizontally)) {
        Symbol(if (loreto) R.drawable.ic_devotion else R.drawable.ic_heart, 17.dp, ink)
        Text(prayer.title, style = Type.label, textAlign = TextAlign.Center, color = ink)
    }
}
