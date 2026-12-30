package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*

/** Preserve skipped days and respect Studio revisions that remove a day from a series. */
internal fun Part.nextAfterPrayer(shelves: List<Shelf>, prayed: Set<String>): Int? {
    val available = shelves.flatMap { it.parts(series) }.map { it.number }
    return series.nextDay(prayed + key, available)
}

@Composable
internal fun ReaderCompletion(
    actions: Actions, item: Item, shelves: List<Shelf>,
    onUndo: (() -> Unit)?, repeatPrayer: () -> Unit,
) {
    val day = item.part
    val prayed = actions.model.prayed
    val today: () -> Unit = { actions.model.to(Page.Tab.TODAY) }
    if (day != null && day.series.length == 9) {
        DayCompletion(actions, item, shelves, onUndo)
        return
    }
    val rest = item.guide?.privateReading == true || day?.series == Series.STATIONS
    if (rest || (day == null && !item.isBeadDevotion)) {
        BookEnding(item, today, if (rest) null else repeatPrayer)
        return
    }
    val next = remember(day, shelves, prayed) { day?.nextAfterPrayer(shelves, prayed) }
    val colors = MaterialTheme.colorScheme
    val title = day?.series?.title(item.language) ?: item.title
    val summary = when {
        day == null -> words("Prayer completed", "Natapos ang pagdarasal")
        next != null -> words("Day ${day.number} completed.\nUp next · Day $next",
            "Tapos na ang araw ${day.number}.\nSusunod · Araw $next")
        else -> words("Devotion completed", "Natapos ang debosyon")
    }
    Column(Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState())
        .padding(horizontal = Space.edge, vertical = Space.section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.aligned(BiasAlignment.Vertical(-.15f))) {
        ReadingFlourish()
        Text("Amen.", Modifier.padding(top = Space.row).semantics { heading() },
            style = Type.hero, textAlign = TextAlign.Center)
        Text(title, Modifier.padding(top = Space.section), style = Type.section, textAlign = TextAlign.Center)
        Text(summary, Modifier.padding(top = Space.small).semantics { liveRegion = LiveRegionMode.Polite },
            style = Type.body, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(Space.section))
        Primary(words("Return to Today", "Bumalik sa Ngayon"), R.drawable.ic_sun,
            Modifier.widthIn(max = 380.dp).fillMaxWidth(), today)
        if (day == null) {
            TextButton(onClick = repeatPrayer, modifier = Modifier.heightIn(min = Space.touch)) {
                Text(words("Pray again", "Magdasal muli"), style = Type.action)
            }
        }
    }
}

@Composable
private fun BookEnding(item: Item, today: () -> Unit, repeatPrayer: (() -> Unit)?) {
    Column(Modifier.fillMaxSize().systemBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = Space.edge, vertical = Space.section),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            if (repeatPrayer == null) VigilCandle(Modifier.size(120.dp))
            else RadiantCross(Modifier.size(175.dp, 116.dp))
            Text("Amen.", Modifier.padding(top = Space.section).semantics { heading() }, style = Type.amen)
            if (repeatPrayer == null) {
                Text(words("Take a moment in silence.", "Manatili muna sa katahimikan."),
                    Modifier.padding(top = Space.small), style = Type.prayer, textAlign = TextAlign.Center)
            } else Text(item.title, Modifier.padding(top = Space.small), style = Type.strong, textAlign = TextAlign.Center)
        }
        if (repeatPrayer != null) TextButton(onClick = repeatPrayer, modifier = Modifier.heightIn(min = Space.touch)) {
            Symbol(R.drawable.ic_repeat, 19.dp)
            Spacer(Modifier.width(Space.small))
            Text(words("Pray again", "Dasalin muli"), style = Type.action)
        }
        ReaderActions(words("Return to Today", "Bumalik sa Ngayon"), null, finish = true, advance = today)
    }
}
