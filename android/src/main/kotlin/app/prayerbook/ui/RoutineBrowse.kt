package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Language

/** Reduce decorative height on shorter displays before the labels and touch targets. */
internal val shortPrayerWindow: Boolean
    @Composable get() = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() < 880.dp }

private fun momentAt(hour: Int) = when (hour) {
    in 0..13 -> RoutineMoment.MORNING
    in 14..16 -> RoutineMoment.MERCY
    else -> RoutineMoment.EVENING
}

/** Keep the most recent place first, even when a different devotion is due. */
internal fun routineSuggestions(views: List<RoutineView>, hour: Int): List<RoutineView> {
    val ready = views.filter { it.available }
    val scheduled = ready.firstOrNull { it.routine.moment == momentAt(hour) }
    val latest = ready.maxByOrNull { it.saved?.updatedAt ?: Long.MIN_VALUE }?.takeIf { it.saved != null }
    val first = latest ?: scheduled ?: ready.firstOrNull() ?: return emptyList()
    return listOfNotNull(first, scheduled?.takeUnless { it.routine.id == first.routine.id })
}

@Composable
internal fun routineHeading(view: RoutineView?, hour: Int) = when {
    view == null -> words("Up next", "Mga susunod")
    view.routine.moment != momentAt(hour) -> if (view.saved != null) words("Continue", "Ituloy")
        else words("Up next", "Mga susunod")
    view.routine.moment == RoutineMoment.MORNING -> words("This morning", "Ngayong umaga")
    view.routine.moment == RoutineMoment.MERCY -> words("At 3 PM", "Ikatlo ng hapon")
    else -> words("This evening", "Ngayong gabi")
}

@Composable
internal fun prayerCount(count: Int) =
    if (count == 1) words("1 prayer", "1 dasal") else words("$count prayers", "$count na dasal")

/** The held Rosary title identifies its mystery set even after the date changes. */
internal fun RoutineView.savedPrayerLabel(language: Language, separator: String = " · "): String? {
    val position = saved ?: return null
    val prayer = items[position.step].shortcutTitle
    val place = progressLabel(language, compact = true)
    return if (place == prayer) prayer else prayer + separator + place
}

@Composable
internal fun SuggestedRoutine(view: RoutineView, index: Int, count: Int, hour: Int, open: () -> Unit) {
    val moment = view.routine.moment
    val language = LocalLanguage.current
    val detail = view.savedPrayerLabel(language) ?: if (index > 0) routineHeading(view, hour)
        else prayerCount(view.routine.ids.size)
    Line(view.routine.title(language), detail, leading = {
        val icon = when (moment) {
            RoutineMoment.MORNING -> R.drawable.ic_sun
            RoutineMoment.MERCY -> R.drawable.ic_heart
            RoutineMoment.EVENING -> R.drawable.ic_moon
        }
        Box(Modifier.size(Space.touch).background(routineSky(moment), CircleShape),
            contentAlignment = Alignment.Center) {
            if (view.saved == null) Symbol(icon, 24.dp, routineInk(moment))
            else Symbol(R.drawable.ic_bookmark, 24.dp, routineInk(moment), words("Resume", "Ipagpatuloy"))
        }
    }, segment = segmentShape(index, count), verticalPadding = todayRowPadding(count), action = open)
}

@Composable
internal fun RoutineBar(back: () -> Unit, tools: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 60.dp).padding(horizontal = Space.small),
        verticalAlignment = Alignment.CenterVertically) {
        RoundAction(R.drawable.ic_arrow_left, words("Back", "Bumalik"), tonal = false, action = back)
        Spacer(Modifier.weight(1f))
        tools()
    }
}

@Composable
internal fun RoutineList(actions: Actions, shelves: List<Shelf>, prefs: Preferences) {
    val model = actions.model
    val store = model.routines
    val views = store.views(shelves, prefs)
    val perMoment = views.groupingBy { it.routine.moment }.eachCount()
    val list = rememberLazyListState()
    var creating by rememberSaveable { mutableStateOf(false) }
    var sorting by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoutineBar(model::back) {
            if (views.size > 1) RoundAction(R.drawable.ic_library_sort,
                words("Reorder routines", "Ayusin ang mga debosyon"), tonal = false) { sorting = true }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(bottom = Space.row), state = list,
            contentPadding = PaddingValues(start = Space.edge, end = Space.edge, top = Space.gap, bottom = Space.hair),
            verticalArrangement = Arrangement.spacedBy(Space.row)) {
            item("heading") {
                Text(words("My routines", "Mga debosyon ko"),
                    Modifier.padding(bottom = Space.small).semantics { heading() }, style = pageHeading)
            }
            if (views.isEmpty()) item {
                Text(words("Choose the prayers you want to say together, in your own order.",
                    "Piliin ang mga dasal na gusto mong pagsama-samahin at ayusin ang pagkakasunod nito."),
                    style = Type.body, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(views, key = { it.routine.id }) { view ->
                RoutineCard(view, perMoment.getValue(view.routine.moment) > 1, Modifier.animateItem()) {
                    model.to(Page.RoutineDetails(view.routine.id))
                }
            }
        }
        Primary(words("New routine", "Bagong debosyon"), R.drawable.ic_pace_plus,
            Modifier.padding(horizontal = Space.edge).padding(bottom = Space.gap).fillMaxWidth()
                .heightIn(min = 62.dp)) { creating = true }
    }
    if (creating) RoutineEditor(null, store.choices(shelves, prefs), { creating = false }) {
        store.save(it)
        list.requestScrollToItem(views.size + 1) // The title occupies the first row.
        creating = false
    }
    if (sorting) RoutineSort(views, { sorting = false }) {
        store.reorder(it)
        sorting = false
    }
}

@Composable
private fun RoutineCard(view: RoutineView, sharedMoment: Boolean, modifier: Modifier, open: () -> Unit) {
    val routine = view.routine
    val ink = routineInk(routine.moment)
    val title = routine.title(LocalLanguage.current)
    val count = prayerCount(routine.ids.size)
    val detail = when {
        !view.available -> words("Needs editing", "Kailangang baguhin")
        view.saved != null -> view.savedPrayerLabel(LocalLanguage.current, "\n").orEmpty()
        sharedMoment -> "$count\n${view.items.first().shortcutTitle}"
        else -> count
    }
    val coverHeight = if (shortPrayerWindow) 170.dp else 176.dp
    val sceneHeight = 128.dp
    // Move multi-line labels up into the sky, clear of the illustrated horizon.
    val multiline = view.saved != null || sharedMoment
    val upperInset = if (multiline) Space.gap else Space.edge
    val lowerInset = if (multiline) 28.dp else 32.dp
    val arrow = 18.dp
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier.fillMaxWidth().press(open).clip(Space.large).background(routineSky(routine.moment)),
        contentAlignment = Alignment.CenterStart) {
        // Measure the actual translated text against the patch of clear sky beside the illustration.
        val sky = maxWidth * .55f
        val titleWidth = minOf(152.dp, sky - Space.edge)
        val labelWidth = sky - Space.edge - Space.small - arrow
        val headingStyle = Type.compactHero
        val labelStyle = Type.label
        val stack = enlargedText || labelWidth <= 0.dp || with(LocalDensity.current) {
            fun bounds(width: Dp) = Constraints(maxWidth = width.roundToPx())
            val heading = measurer.measure(title, headingStyle, constraints = bounds(titleWidth))
            val label = measurer.measure(detail, labelStyle, constraints = bounds(labelWidth))
            heading.lineCount > 2 || heading.size.height + Space.gap.roundToPx() + label.size.height >
                (coverHeight - upperInset - lowerInset).roundToPx()
        }
        if (stack || multiline) {
            // The rising edge of the hill stays below the second line of the saved place.
            val height = if (stack) sceneHeight else coverHeight - Space.edge
            RoutineVista(routine.moment, Modifier.fillMaxWidth().height(height).align(Alignment.BottomCenter))
        } else RoutineVista(routine.moment, Modifier.matchParentSize())
        Column(Modifier.width(if (stack) maxWidth else sky).heightIn(min = coverHeight)
            .padding(start = Space.edge, end = if (stack) Space.edge else 0.dp,
                top = if (stack) Space.edge else upperInset, bottom = if (stack) sceneHeight + Space.hair else lowerInset),
            verticalArrangement = Arrangement.spacedBy(Space.gap, Alignment.CenterVertically)) {
            Text(title, if (stack) Modifier else Modifier.widthIn(max = titleWidth), style = headingStyle, color = ink)
            Row(horizontalArrangement = Arrangement.spacedBy(Space.small), verticalAlignment = Alignment.Top) {
                Text(detail, Modifier.weight(1f, fill = false), style = labelStyle, color = ink)
                if (view.saved == null) Symbol(R.drawable.ic_arrow_right, arrow, ink)
                else Symbol(R.drawable.ic_bookmark, arrow, ink, words("Saved place", "Huling binasa"))
            }
        }
    }
}
