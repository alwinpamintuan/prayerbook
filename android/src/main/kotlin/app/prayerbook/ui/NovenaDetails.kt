package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Language
import prayerbook.core.NovenaPlan
import java.time.LocalDate

@Composable
internal fun CalendarNovena.prayerAction(): String {
    val day = part.number
    return if (resumable) words("Resume day $day", "Ituloy ang araw $day")
        else words("Pray day $day", "Dasal sa araw $day")
}

internal fun Actions.allDays(plan: CalendarNovena) {
    model.to(Page.Album(plan.item.albumId, plan.part.series))
}

/** Previewing a date range does not open the reader, restart a series or mark a day. */
@Composable
internal fun NovenaDetails(
    actions: Actions, plan: CalendarNovena, language: Language,
    selected: Item = plan.item, date: LocalDate? = null, dismiss: () -> Unit,
) {
    val part = requireNotNull(selected.part)
    val another = part != plan.part
    val finished = plan.part.key in actions.model.prayed
    val label = if (finished) words("Review days", "Balikan ang mga araw") else plan.prayerAction()
    fun chooseDay() {
        dismiss()
        actions.allDays(plan)
    }

    OptionsSheet(dismiss) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = Space.edge),
            horizontalAlignment = Alignment.CenterHorizontally) {
            if (!enlargedText) {
                val height = if (another || shortPrayerWindow) 112f else 148f
                NovenaPrint(plan.window.plan, Modifier.fillMaxWidth().aspectRatio(372f / height).clip(Space.large))
            }
            Text(plan.title(language), Modifier.padding(top = Space.row).semantics { heading() },
                style = Type.compactHero, textAlign = TextAlign.Center)
            if (!plan.active && date == null) {
                Text(plan.window.dateRange(language), Modifier.padding(top = Space.hair),
                    color = MaterialTheme.colorScheme.onSurfaceVariant, style = Type.body)
                Text(plan.window.plan.guidance(), Modifier.fillMaxWidth().padding(top = Space.gap), style = Type.body)
            }
            if (!finished) {
                val whenLabel = date?.calendarLabel(language, "MMM d")
                val position = listOfNotNull(whenLabel, part.positionLabel(language)).joinToString(" · ")
                Text(position, Modifier.padding(top = Space.row), style = Type.counter,
                    color = MaterialTheme.colorScheme.primary)
                val preview = remember(selected) { selected.calendarPreview() }
                Text(preview.intention, style = Type.smallHero, textAlign = TextAlign.Center)
                if (preview.meditation.isNotBlank()) Text(preview.meditation,
                    Modifier.fillMaxWidth().padding(top = Space.small), style = Type.supportingPrayer)
                if (another) {
                    val n = part.number
                    val action = if (part.key in actions.model.prayed)
                        words("Review day $n", "Balikan ang araw $n")
                    else words("Pray day $n", "Dasal sa araw $n")
                    TextButton(onClick = { dismiss(); actions.open(selected) }) {
                        Text(listOfNotNull(action, whenLabel).joinToString(" · "), style = Type.action)
                    }
                    Text(words("Your next prayer", "Susunod mong dasal"),
                        Modifier.padding(top = Space.small), style = Type.label, color = MaterialTheme.colorScheme.primary)
                    Text(plan.intention(), Modifier.padding(bottom = Space.gap),
                        style = Type.strong, textAlign = TextAlign.Center)
                } else {
                    TextButton(onClick = ::chooseDay) {
                        Text(words("View all days", "Tingnan ang lahat ng araw"), style = Type.label)
                    }
                }
            } else {
                Text(words("All available days completed", "Natapos na ang lahat ng araw na nasa aklatan"),
                    Modifier.padding(vertical = Space.row), style = Type.body)
            }
        }
        ReaderActions(label, more = null) {
            if (finished) chooseDay() else {
                dismiss()
                actions.resumeNovena(plan)
            }
        }
    }
}

@Composable
private fun NovenaPlan.guidance() = when (this) {
    NovenaPlan.JUDE -> words("A home novena before the feast of Saints Simon and Jude.",
        "Nobena sa tahanan bago ang pista nina San Simon at San Judas Tadeo.")
    NovenaPlan.SIMBANG_GABI -> words(
        "At home, follow the nine mornings before Christmas. Ask your parish about evening and dawn Masses.",
        "Sa bahay, magdasal sa siyam na umaga bago mag-Pasko. Alamin sa parokya ang oras ng Misa sa gabi at madaling-araw.")
    NovenaPlan.SANTO_NINO -> words(
        "A home novena to the Santo Niño. Check the basilica’s announcements for the celebration in Cebu.",
        "Nobena sa Santo Niño sa tahanan. Tingnan ang anunsiyo ng basilika para sa pagdiriwang sa Cebu.")
    NovenaPlan.JOSEPH -> words("Nine days of prayer at home before the solemnity of Saint Joseph.",
        "Siyam na araw ng pagdarasal sa tahanan bago ang dakilang kapistahan ni San Jose.")
    NovenaPlan.MERCY -> words("Begin on Good Friday and pray through the Saturday before Divine Mercy Sunday.",
        "Magsimula sa Biyernes Santo at magdasal hanggang sa Sabado bago ang Linggo ng Banal na Awa.")
}
