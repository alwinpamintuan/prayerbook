package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.Page
import app.prayerbook.model.pick
import kotlinx.coroutines.launch
import prayerbook.core.CatholicDay
import prayerbook.core.Language
import prayerbook.core.Observance
import prayerbook.core.PhilippineCalendar
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** The selection belongs to this visit. Browsing dates never opens or marks a prayer. */
@Composable
internal fun CalendarMonth(actions: Actions, date: LocalDate, today: LocalDate, prefs: Preferences) {
    var selection by rememberSaveable(date) { mutableLongStateOf(date.toEpochDay()) }
    val selected = LocalDate.ofEpochDay(selection)
    val month = YearMonth.from(selected)
    val haptics = LocalHapticFeedback.current
    val day = remember(selected) { PhilippineCalendar.day(selected) }
    var marked by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val model = actions.model
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(words("Catholic calendar", "Kalendaryong Katoliko"), model::back) {
            TextButton(onClick = {
                selection = today.toEpochDay()
                marked = false
                scope.launch { scroll.animateScrollTo(0) }
            }) { Text(words("Today", "Ngayon"), style = Type.action) }
        }
        Column(Modifier.verticalScroll(scroll).padding(top = Space.small, bottom = Space.gap)) {
            MonthHeading(selected) { selection = month.plusMonths(it).browseFrom(today).toEpochDay() }
            MotionContent(selected, contentKey = { YearMonth.from(it) }, label = "Calendar month",
                transitionSpec = { screenChange(back = targetState < initialState, player = false) }) { shown ->
                DayGrid(shown, today) {
                    if (it != selected) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    selection = it.toEpochDay()
                    marked = false
                }
            }
            SelectedDay(day, prefs) { model.to(Page.Day(selected)) }
            val shortDate = selected.calendarLabel(prefs.language, "MMM d")
            val title = if (marked) selected.calendarLabel(prefs.language, "MMMM yyyy")
                else words("After $shortDate", "Pagkatapos ng $shortDate")
            Section(title, topSpacing = Space.hair) {
                SectionAction(if (marked) words("Coming up", "Malapit na") else words("Marked days", "Mga tampok")) {
                    marked = !marked
                }
            }
            val dates = remember(selected, marked) {
                if (marked) month.calendarWeeks().flatten().filterNotNull().filter { it.featured != null }
                else PhilippineCalendar.upcoming(selected)
            }
            dates.forEachIndexed { index, next ->
                CalendarRow(next, prefs, index, dates.size) { model.to(Page.Day(next.date)) }
            }
        }
    }
}

@Composable
private fun MonthHeading(date: LocalDate, move: (Long) -> Unit) {
    val language = LocalLanguage.current
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    val month = date.calendarLabel(language, "MMMM")
    val title: @Composable (Modifier) -> Unit = {
        BoxWithConstraints(it) {
            // Keep the arrows and the first week still when a longer month name replaces a short one.
            val measurer = rememberTextMeasurer()
            val styles = listOf(
                Type.banner to Type.material.headlineLarge,
                Type.material.headlineMediumEmphasized to Type.material.headlineMedium,
                Type.title to Type.material.headlineSmall,
            )
            val options = styles.map { (style, year) ->
                style to buildAnnotatedString {
                    append(month)
                    withStyle(year.toSpanStyle().copy(color = color)) { append(" ${date.year}") }
                }
            }
            val (style, label) = options.firstOrNull { (style, label) ->
                measurer.measure(label, style, constraints = constraints).lineCount == 1
            } ?: options.last()
            Text(label, Modifier.semantics { heading() }, style = style)
        }
    }
    val controls: @Composable () -> Unit = {
        RoundAction(R.drawable.ic_chevron_left, words("Previous month", "Nakaraang buwan")) { move(-1L) }
        Spacer(Modifier.width(6.dp))
        RoundAction(R.drawable.ic_chevron_right, words("Next month", "Susunod na buwan")) { move(1L) }
    }
    val inset = Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.gap)
    if (fitsTextRow(318.dp)) {
        Row(inset, verticalAlignment = Alignment.CenterVertically) {
            title(Modifier.weight(1f))
            controls()
        }
    } else {
        Column(inset) {
            title(Modifier)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { controls() }
        }
    }
}

@Composable
private fun DayGrid(selected: LocalDate, today: LocalDate, choose: (LocalDate) -> Unit) {
    val language = LocalLanguage.current
    val labels = if (language == Language.EN) listOf("S", "M", "T", "W", "T", "F", "S")
        else listOf("Li", "Lu", "Ma", "Mi", "Hu", "Bi", "Sa")
    val month = YearMonth.from(selected)
    val days = remember(month) { month.calendarWeeks() }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Spend the side gutters first so a smaller phone can still fit seven full touch targets.
        val gutter = ((maxWidth - Space.touch * 7) / 2).coerceIn(0.dp, Space.edge)
        Column(Modifier.padding(horizontal = gutter).padding(bottom = Space.row).selectableGroup()) {
            Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
                for (label in labels) Box(Modifier.weight(1f).heightIn(min = 34.dp), Alignment.Center) {
                    Text(label, style = Type.action, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            for (week in days) Row(Modifier.fillMaxWidth()) {
                for (column in 0 until 7) {
                    val day = week.getOrNull(column)
                    if (day == null) Spacer(Modifier.weight(1f))
                    else DateCell(day, selected == day.date, today == day.date, Modifier.weight(1f)) { choose(day.date) }
                }
            }
        }
    }
}

@Composable
private fun DateCell(day: CatholicDay, active: Boolean, today: Boolean, modifier: Modifier, choose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val language = LocalLanguage.current
    val description = remember(day, language, today) {
        listOfNotNull(
            if (today) language.pick("Today", "Ngayon") else null,
            day.date.calendarLabel(language, "EEEE, MMMM d, yyyy"),
            day.featured?.title(language),
        ).joinToString()
    }
    val stamp = when {
        active -> Modifier.background(colors.primary, Emblems.rosette)
        today -> Modifier.border(1.5.dp, colors.primary, CircleShape)
        else -> Modifier
    }
    val ink = when {
        active -> colors.onPrimary
        day.date.dayOfWeek == DayOfWeek.SUNDAY -> colors.primary
        else -> colors.onSurface
    }
    val height = with(LocalDensity.current) { maxOf(Space.touch, Type.strong.lineHeight.toDp() + Space.edge) }
    Box(modifier.height(height).clip(CircleShape).selectable(active, role = Role.RadioButton, onClick = choose)
        .semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(height - 3.dp).then(stamp), Alignment.Center) {
            Text(day.date.dayOfMonth.toString(), Modifier.clearAndSetSemantics {}, style = Type.strong, color = ink)
        }
        if (!active && day.featured != null) {
            Spacer(Modifier.align(Alignment.BottomCenter).padding(bottom = if (today) 6.dp else Space.hair)
                .size(5.dp).background(colors.primary, CircleShape))
        }
    }
}

@Composable
private fun SelectedDay(day: CatholicDay, prefs: Preferences, open: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    MotionContent(day, Modifier.fillMaxWidth().padding(horizontal = Space.edge)
        .press(open).background(colors.primaryContainer, Space.large)
        .clip(Space.large).semantics { liveRegion = LiveRegionMode.Polite },
        label = "Selected date", transitionSpec = {
            screenChange(back = targetState.date < initialState.date, player = false)
        }) { shown ->
        SelectedDayContent(shown, prefs)
    }
}

@Composable
private fun SelectedDayContent(day: CatholicDay, prefs: Preferences) {
    val ink = MaterialTheme.colorScheme.onPrimaryContainer
    Row(Modifier.fillMaxWidth().padding(start = Space.edge, top = Space.row, bottom = Space.row, end = Space.row),
        horizontalArrangement = Arrangement.spacedBy(Space.small), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(day.date.calendarLabel(prefs.language, "EEEE · MMM d"), style = Type.label, color = ink)
            Text(day.calendarTitle(prefs), style = Type.smallHero.copy(lineBreak = LineBreak.Heading), color = ink)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(day.calendarDetail(prefs.language), Modifier.weight(1f, fill = false), style = Type.label, color = ink)
                Symbol(R.drawable.ic_chevron_right, 18.dp, ink)
            }
        }
        if (!compactRows) {
            CalendarArtwork(day.date, prefs, Modifier.size(102.dp).clip(Emblems.rosette))
        }
    }
}

@Composable
private fun CalendarRow(day: CatholicDay, prefs: Preferences, index: Int, count: Int, open: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val detail = day.calendarDetail(prefs.language) + if (day.featured == Observance.ALL_SOULS) " · Undas" else ""
    val subtitle = if (enlargedText) day.date.calendarLabel(prefs.language, "MMMM d") + " · " + detail else detail
    Line(day.calendarTitle(prefs), subtitle, leading = {
        Column(Modifier.widthIn(min = Space.touch).heightIn(min = 52.dp)
            .background(colors.surface, RoundedCornerShape(15.dp)).padding(horizontal = Space.hair),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(day.date.calendarLabel(prefs.language, "MMM"), style = Type.navigation, color = colors.primary)
            Text(day.date.dayOfMonth.toString(), style = Type.section, color = colors.primary)
        }
    }, segment = segmentShape(index, count), action = open)
}
