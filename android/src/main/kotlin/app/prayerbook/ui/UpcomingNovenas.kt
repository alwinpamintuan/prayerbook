package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Language
import prayerbook.core.NovenaPlan
import prayerbook.core.NovenaWindow
import java.time.LocalDate

/** The first plan is a saved place when available, otherwise a dated invitation. */
@Composable
internal fun UpcomingNovenas(actions: Actions, today: LocalDate, shelves: List<Shelf>, prefs: Preferences) {
    val model = actions.model
    val plans = remember(today, shelves, model.prayed, model.booklets.all(), model.reading.latest) {
        model.calendarNovenas(today, shelves)
    }
    val first = plans.firstOrNull()
    var preview by rememberSaveable { mutableStateOf<NovenaPlan?>(null) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val language = prefs.language
    CalendarCollection(actions, words("Novenas", "Mga nobena"), today, footer = {
        if (first != null) {
            val label = if (first.active) first.prayerAction()
                else words("Preview novena", "Tingnan ang nobena")
            Spacer(Modifier.height(Space.row))
            ReaderActions(label, more = null) {
                if (first.active) actions.resumeNovena(first) else preview = first.window.plan
            }
        }
    }) {
        if (first == null) {
            CollectionSection(words("No upcoming novenas", "Walang nakatakdang nobena"),
                words("There are no scheduled prayers in the current library.",
                    "Walang nakaiskedyul na dasal sa kasalukuyang aklatan."))
            return@CalendarCollection
        }
        val heading = if (first.active) words("In progress", "Kasalukuyan") else words("Up next", "Susunod")
        Text(heading, Modifier.padding(horizontal = Space.edge)
            .padding(bottom = if (shortPrayerWindow) Space.gap else Space.row).semantics { heading() },
            style = pageHeading)
        NovenaCard(first, model.prayed, language, allDays = { actions.allDays(first) }) {
            preview = first.window.plan
        }
        val others = plans.drop(1)
        val ongoing = others.filter { it.active }
        if (ongoing.isNotEmpty()) {
            Spacer(Modifier.height(Space.gap))
            NovenaRows(ongoing, language) { preview = it }
        }
        val upcoming = others.filterNot { it.active }
        if (upcoming.isNotEmpty()) {
            val title = words("Upcoming novenas", "Mga darating na nobena")
            val hint = words("Suggested dates for prayer at home", "Mga mungkahing petsa ng pagdarasal sa bahay")
            if (upcoming.size > 3) {
                Section(title) {
                    SectionAction(if (expanded) words("Show less", "Paikliin") else words("See all", "Lahat")) {
                        expanded = !expanded
                    }
                }
                Text(hint, Modifier.padding(horizontal = Space.edge).padding(bottom = Space.hair),
                    style = Type.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else CollectionSection(title, hint)
            NovenaRows(if (expanded) upcoming else upcoming.take(3), language) { preview = it }
        }
    }
    val choice = plans.find { it.window.plan == preview }
    if (choice != null) NovenaDetails(actions, choice, language) { preview = null }
}

internal fun Actions.resumeNovena(plan: CalendarNovena) {
    val mark = plan.saved
    if (mark != null) openBooklet(mark.spec, plan.item, mark)
    else open(plan.item)
}

@Composable
private fun NovenaRows(plans: List<CalendarNovena>, language: Language, preview: (NovenaPlan) -> Unit) {
    plans.forEachIndexed { i, plan ->
        val detail = if (plan.active) plan.part.positionLabel(language) else plan.window.dateRange(language)
        Line(plan.title(language), detail, leading = {
            NovenaPrint(plan.window.plan, Modifier.size(Space.touch).clip(RoundedCornerShape(Space.row)))
        }, segment = segmentShape(i, plans.size),
            verticalPadding = 10.dp) { preview(plan.window.plan) }
    }
}

@Composable
private fun NovenaCard(
    plan: CalendarNovena, completed: Set<String>, language: Language, allDays: () -> Unit, preview: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge)
        .clip(Space.large).background(colors.surfaceContainerLow)) {
        Column(Modifier.press(preview)) {
            val height = if (shortPrayerWindow) 134f else 148f
            NovenaPrint(plan.window.plan, Modifier.fillMaxWidth().aspectRatio(372f / height))
            Column(Modifier.padding(horizontal = Space.edge).padding(top = Space.gap, bottom = Space.hair)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(plan.title(language), Modifier.weight(1f), style = Type.compactHero)
                    Symbol(R.drawable.ic_chevron_right, 20.dp)
                }
                val detail = if (plan.active) plan.part.positionLabel(language) + " · " + plan.intention()
                    else plan.window.dateRange(language)
                Text(detail, Modifier.padding(top = Space.hair),
                    style = if (plan.active && shortPrayerWindow) Type.detail else Type.body)
            }
        }
        NovenaStatus(plan.part, completed, allDays)
    }
}

/** The indicator stays passive. Only the labeled action opens the real day picker. */
@Composable
private fun NovenaStatus(part: Part, completed: Set<String>, allDays: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val total = part.series.length
    val done = (1..total).filter { part.series.part(it).key in completed }
    val count = done.size
    val status = if (count == 0) words("Nine days of prayer", "Siyam na araw na dasal")
        else words("$count of $total completed", "$count sa $total ang natapos")
    val label = words("All days", "Lahat ng araw")
    val inset = Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.small)
    if (compactRows) {
        Column(inset) {
            Text(status, style = Type.detail)
            SectionAction(label, onClick = allDays)
        }
    } else {
        Row(inset, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.row)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.hair)) {
                Text(status, style = Type.detail, color = colors.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.hair)) {
                    for (n in 1..total) {
                        val fill = if (n in done) colors.primary else colors.outlineVariant
                        Spacer(Modifier.weight(1f).height(6.dp).background(fill, CircleShape))
                    }
                }
            }
            SectionAction(label, onClick = allDays)
        }
    }
}

@Composable
internal fun NovenaPrint(plan: NovenaPlan, modifier: Modifier) {
    when (plan) {
        NovenaPlan.JUDE -> JudeHarbor(modifier)
        NovenaPlan.SIMBANG_GABI -> CandlePrint(modifier)
        NovenaPlan.SANTO_NINO -> ShrinePrint(ShrineCover.CHILD, modifier)
        NovenaPlan.JOSEPH -> Artwork(R.drawable.novenas, modifier)
        NovenaPlan.MERCY -> Artwork(R.drawable.mercy, modifier)
    }
}

internal fun NovenaWindow.dateRange(language: Language): String {
    val first = start.calendarLabel(language, "MMM d")
    val last = end.calendarLabel(language, if (start.month == end.month) "d, yyyy" else "MMM d, yyyy")
    return "$first–$last"
}
