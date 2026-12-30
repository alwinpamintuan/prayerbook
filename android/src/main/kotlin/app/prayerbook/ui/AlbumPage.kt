package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import app.prayerbook.model.Collection
import prayerbook.core.Prayers
import prayerbook.pack.Seal
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Collapse each new Studio series to a single entry point, even in a mixed collection.
 * A Studio update can rename a series while it is open. Resolve the selection by ID.
 */
internal data class AlbumSections(val selected: Series?, val links: List<Series>, val rows: List<Item>)

internal fun Shelf.sections(request: Series?): AlbumSections {
    val sequences = items.mapNotNull { it.part?.series }.distinct()
    val selected = request?.let { wanted -> sequences.firstOrNull { it.name == wanted.name } }
    if (selected != null) {
        return AlbumSections(selected, emptyList(),
            items.filter { it.part?.series == selected }.sortedBy { it.part?.number })
    }
    val links = sequences.filter { it.fromStudio || id == "prayerbook.novenas" }
    val rows = if (links.isEmpty()) items else items.filterNot { it.part?.series in links }
    return AlbumSections(null, links, rows)
}

@Composable
fun AlbumPage(actions: Actions, shelves: List<Shelf>, page: Page.Album, stars: Set<String>) {
    val shelf = shelves.find { it.id == page.id }
    val selected = page.series
    if (shelf?.id == EUCHARIST && selected == null) {
        CrossRoute(actions, shelf, shelves, stars)
        return
    }
    if (shelf?.id == SHRINES && selected == null) {
        ShrineRoute(actions, shelf, shelves, stars)
        return
    }
    if (shelf != null && selected != null) {
        val days = remember(shelf, selected) { shelf.novenaDays(selected) }
        if (days.isNotEmpty()) {
            NovenaRoute(actions, days, stars)
            return
        }
    }
    if (shelf?.id == DEPARTED && selected == null) {
        DepartedShelfRoute(actions, shelf, stars)
        return
    }
    val model = actions.model
    val settings by model.settings.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(words("Collection", "Koleksiyon"), model::back) {
            RoundAction(R.drawable.ic_search, words("Search", "Maghanap"), false) { model.to(Page.Search) }
        }
        if (shelf == null) return@Column
        val (active, groups, rows) = remember(shelf, selected) { shelf.sections(selected) }
        val nextDays = remember(shelf, rows, model.prayed) {
            rows.mapNotNull { it.part?.series }.distinct().associateWith { shelf.nextDay(it, model.prayed) }
        }
        val sunday = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        val sundayIndex = Prayers.today(sunday, settings.seasonal).ordinal
        var preview by remember(shelf) { mutableStateOf<Item?>(null) }
        preview?.let { target ->
            SavedRosaryChoice(target, model.reading, dismiss = { preview = null }) { actions.open(target) }
        }
        LazyColumn(contentPadding = PaddingValues(bottom = Space.section)) {
            item { AlbumHeading(shelf, active) }
            itemsIndexed(groups, key = { _, series -> "series-${series.name}" }) { i, series ->
                SeriesLink(actions, shelf, series, i, groups.size)
            }
            if (groups.isNotEmpty() && rows.isNotEmpty()) {
                item { Section(words("Prayers", "Mga dasal")) }
            }
            itemsIndexed(rows, key = { _, item -> item.id }) { i, item ->
                val part = item.part
                val groupStart = i == 0 || rows[i - 1].part?.series != part?.series
                val groupEnd = i == rows.lastIndex || rows[i + 1].part?.series != part?.series
                if (part != null && groupStart) SeriesHeader(part.series, shelf, actions, active != null)
                val segment = segmentShape(groupStart, groupEnd)
                if (part != null) {
                    SeriesDayRow(actions, item, part, stars, nextDays[part.series], segment)
                } else if (shelf.id == Collection.ROSARY.name) {
                    val place = model.reading.savedRosaryPlace(item)
                    val schedule = rosarySchedule(i, sundayIndex)
                    ItemLine(actions, item, stars, if (place == null) schedule else "$schedule\n$place", segment) {
                        if (place == null) actions.open(item) else preview = item
                    }
                } else {
                    ItemLine(actions, item, stars, segment = segment)
                }
            }
        }
    }
}

@Composable
private fun AlbumHeading(shelf: Shelf, selected: Series?) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(top = Space.small)) {
        val cover = if (selected == Series.MERCY) shelf.copy(seal = Seal.MERCY) else shelf
        val art = Modifier.fillMaxWidth().aspectRatio(2.12f)
        val motion = if (selected == null) art.sharedArtwork("album/${shelf.id}") else art
        AlbumCover(cover, motion.clip(Space.large))
        Text(selected?.displayName() ?: shelf.title,
            modifier = Modifier.padding(top = Space.row).semantics { heading() },
            style = if (enlargedText) Type.section else Type.title)
        if (selected == null) Text(countLabel(shelf), style = Type.detail,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = Space.hair, bottom = Space.row))
    }
}

@Composable
internal fun rosarySchedule(index: Int, sundayIndex: Int): String {
    val days = when (index) {
        0 -> words("Monday & Saturday", "Lunes at Sabado")
        1 -> words("Thursday", "Huwebes")
        2 -> words("Tuesday & Friday", "Martes at Biyernes")
        else -> words("Wednesday", "Miyerkules")
    }
    return if (index == sundayIndex) days + words(" · Sunday", " · Linggo") else days
}

@Composable
internal fun Series.displayName() = when (this) {
    Series.MERCY -> words("Divine Mercy Novena", "Nobena sa Banal na Awa")
    else -> title(LocalLanguage.current)
}

@Composable
internal fun SeriesLink(
    actions: Actions,
    shelf: Shelf,
    series: Series,
    index: Int,
    count: Int,
    resume: Boolean = false,
) {
    val model = actions.model
    val days = shelf.parts(series)
    val choices = remember(shelf, series) { shelf.novenaDays(series) }
    val marks = model.booklets.all()
    val saved = remember(choices, marks) { choices.novenaPlaces(marks).values.firstOrNull() }
    val done = days.count { it.key in model.prayed }
    val remaining = shelf.nextDay(series, model.prayed)
    val target = saved?.spec?.day ?: remaining
    val next = if (resume && target != null) shelf.items.find { it.part == series.part(target) } else null
    val title = series.displayName()
    val open = { model.to(Page.Album(shelf.id, series)) }
    val icon = when {
        saved != null -> R.drawable.ic_bookmark
        done == days.size -> R.drawable.ic_check
        choices.isNotEmpty() -> R.drawable.ic_calendar
        else -> R.drawable.ic_cross
    }
    Line(title, when {
        saved != null -> words("Saved at day $target", "Ituloy ang araw $target")
        remaining == null -> words("Completed", "Natapos na")
        done == 0 -> words("${days.size} days of prayer", "${days.size} na araw ng dasal")
        else -> words("Continue with day $remaining", "Ituloy sa araw $remaining")
    }, icon,
        trailing = if (next == null) null else ({
            RoundAction(R.drawable.ic_list, words("All days of $title", "Lahat ng araw sa $title"),
                tonal = false, action = open)
        }),
        segment = segmentShape(index, count)) {
        when {
            next == null -> open()
            saved != null -> actions.openBooklet(saved.spec, next, saved)
            else -> actions.open(next)
        }
    }
}

@Composable
private fun SeriesHeader(series: Series, shelf: Shelf, actions: Actions, focused: Boolean) {
    val model = actions.model
    if (series == Series.STATIONS) {
        val station = model.reading.stationIn(shelf.items)
        val last = shelf.items.find { it.part == series.part(station) } ?: return
        Line(words("Resume at station $station", "Ituloy sa estasyon $station"),
            last.title, R.drawable.ic_bookmark) { actions.open(last) }
        return
    }
    val days = shelf.parts(series)
    val done = days.count { it.key in model.prayed }
    val heading = if (focused) words("Days of prayer", "Mga araw ng pananalangin") else series.displayName()
    Section(heading) {
        Text("$done / ${days.size}", style = Type.counter, color = MaterialTheme.colorScheme.primary)
    }
    if (done == days.size) {
        TextButton(onClick = { model.reading.restart(series) }, modifier = Modifier.padding(horizontal = Space.edge)) {
            Text(words("Pray again", "Magsimulang muli"))
        }
    }
}
