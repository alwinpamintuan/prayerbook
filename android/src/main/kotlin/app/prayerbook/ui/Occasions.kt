package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import app.prayerbook.model.Collection
import prayerbook.pack.Occasion

private val Occasion.icon: Int get() = when (this) {
    Occasion.FAMILY -> R.drawable.ic_family
    Occasion.HEALING -> R.drawable.ic_healing
    Occasion.DEPARTED -> R.drawable.ic_departed
    Occasion.PROTECTION -> R.drawable.ic_protect
    Occasion.GRATITUDE -> R.drawable.ic_thanks
    Occasion.PEACE -> R.drawable.ic_peace
    Occasion.WORK -> R.drawable.ic_work
    Occasion.FORGIVENESS -> R.drawable.ic_forgive
    Occasion.DECISIONS -> R.drawable.ic_decide
    Occasion.CELEBRATIONS -> R.drawable.ic_celebrate
    Occasion.CHURCH -> R.drawable.ic_chalice
    Occasion.DEVOTIONS -> R.drawable.ic_devotion
}

// A little of the cover ink distinguishes choices. The page and its text keep their system contrast.
private val Occasion.tint get() = when (this) {
    Occasion.FAMILY, Occasion.CELEBRATIONS -> Color(0xFFE89960)
    Occasion.HEALING, Occasion.PEACE -> Color(0xFF58B89C)
    Occasion.DEPARTED, Occasion.FORGIVENESS -> Color(0xFF9D8CDE)
    Occasion.PROTECTION, Occasion.WORK -> Color(0xFF78A7E6)
    Occasion.GRATITUDE, Occasion.CHURCH -> Color(0xFFDCAA47)
    Occasion.DECISIONS, Occasion.DEVOTIONS -> Color(0xFFE0899D)
}

@Composable
internal fun OccasionPage(actions: Actions, shelves: List<Shelf>, stars: Set<String>, selected: Occasion) {
    val matches = remember(shelves, selected) { occasionIndex(shelves)[selected].orEmpty() }
    val sections = remember(matches, actions.model.prayed) { occasionSections(selected, matches, actions.model.prayed) }
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = Space.small, vertical = Space.hair),
            verticalAlignment = Alignment.CenterVertically) {
            RoundAction(R.drawable.ic_arrow_left, words("Back", "Bumalik"), tonal = false, action = actions.model::back)
            Spacer(Modifier.weight(1f))
            SearchButton(actions, tonal = false)
        }
        OccasionResults(selected, sections, actions, stars)
    }
}

@Composable
internal fun OccasionChoices(shelves: List<Shelf>, state: LazyListState, select: (Occasion) -> Unit) {
    val options = remember(shelves) {
        val active = occasionIndex(shelves).keys
        Occasion.entries.filter { it in active }
    }
    val colors = MaterialTheme.colorScheme
    val light = colors.surface.luminance() > .5f
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = when {
            enlargedText || maxWidth < 340.dp -> 1
            maxWidth >= 560.dp && !compactRows -> 3
            else -> 2
        }
        LazyColumn(
            state = state, modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = Space.edge, end = Space.edge, bottom = Space.gap),
            verticalArrangement = Arrangement.spacedBy(Space.small)
        ) {
            val rows = options.chunked(columns)
            items(rows.size) { row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                    for (occasion in rows[row]) {
                        val base = if (LocalContrast.current) colors.surfaceContainer else
                            lerp(colors.surface, occasion.tint, if (light) .19f else .16f)
                        val icon = if (LocalContrast.current) colors.onSurface else
                            lerp(occasion.tint, colors.onSurface, if (light) .52f else .30f)
                        val cell = Modifier.weight(1f).fillMaxHeight().press { select(occasion) }
                            .background(base, Space.corner)
                        if (columns == 1) {
                            Row(cell.padding(Space.row), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
                                Symbol(occasion.icon, 26.dp, icon)
                                Text(words(occasion.en, occasion.fil), Modifier.weight(1f), style = Type.strong)
                                Symbol(R.drawable.ic_chevron_right, 18.dp)
                            }
                        } else {
                            Column(cell.heightIn(min = 86.dp)
                                .padding(start = Space.gap, end = 10.dp, top = Space.gap, bottom = Space.gap)) {
                                Symbol(occasion.icon, 24.dp, icon)
                                Spacer(Modifier.weight(1f).heightIn(min = Space.hair))
                                Text(words(occasion.en, occasion.fil), style = Type.strong)
                            }
                        }
                    }
                    repeat(columns - rows[row].size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun OccasionSection.title() = when (this) {
    OccasionSection.NOW -> words("Pray now", "Magdasal ngayon")
    OccasionSection.CONTINUE -> words("Continue", "Ipagpatuloy")
    OccasionSection.DAYS -> words("Days of prayer", "Mga araw ng pananalangin")
    OccasionSection.REMEMBRANCE -> words("Remembrance", "Paggunita")
    OccasionSection.SCHEDULED -> words("By day and season", "Ayon sa araw at panahon")
}

@Composable
private fun OccasionResults(
    occasion: Occasion,
    sections: Map<OccasionSection, List<PrayerMatch>>,
    actions: Actions,
    stars: Set<String>,
) {
    val colors = MaterialTheme.colorScheme
    LazyColumn(contentPadding = PaddingValues(bottom = Space.section)) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge, vertical = Space.small),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
                if (!enlargedText) Box(Modifier.size(Space.touch).background(colors.secondaryContainer, Emblems.rosette),
                    contentAlignment = Alignment.Center) {
                    Symbol(occasion.icon, 26.dp, colors.onSecondaryContainer)
                }
                Text(words(occasion.en, occasion.fil), Modifier.weight(1f).semantics { heading() },
                    style = Type.title)
            }
        }
        if (sections.isEmpty()) item {
            Text(words("No prayers for this occasion yet.", "Wala pang dasal para sa okasyong ito."),
                Modifier.padding(horizontal = Space.edge), style = Type.body)
        }
        sections.forEach { (section, matches) ->
            if (sections.size > 1) item(key = "section/$section") { Section(section.title()) }
            itemsIndexed(matches, key = { _, match -> match.key }) { index, match ->
                val shelf = match.shelf
                val series = match.series
                val shape = segmentShape(index, matches.size)
                when {
                    series == Series.STATIONS || shelf.id == Collection.ROSARY.name ->
                        Line(shelf.title, countLabel(shelf), leading = { Thumbnail(shelf) }, segment = shape) {
                            actions.openCollection(shelf)
                        }
                    series != null -> SeriesLink(actions, shelf, series, index, matches.size,
                        resume = section == OccasionSection.CONTINUE)
                    else -> {
                        val rhythm = match.item.guide?.rhythm
                        val detail = if (section == OccasionSection.SCHEDULED && rhythm != null)
                            words(rhythm.en, rhythm.fil) else shelf.title
                        ItemLine(actions, match.item, stars, detail, shape, shelf)
                    }
                }
            }
        }
    }
}
