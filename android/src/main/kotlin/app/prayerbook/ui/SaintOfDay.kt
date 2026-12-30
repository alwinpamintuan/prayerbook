package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Language
import prayerbook.core.Observance
import prayerbook.core.PhilippineCalendar
import java.time.LocalDate

/** A short reflection is editorial. Only the installed litany supplies prayer words and the jump target. */
@Composable
internal fun SaintOfDay(actions: Actions, date: LocalDate, shelves: List<Shelf>, prefs: Preferences) {
    val language = prefs.language
    val feast = remember(date) { PhilippineCalendar.day(date).featured }
    val pedro = feast == Observance.PEDRO_CALUNGSOD
    val litany = remember(shelves) { shelves.calendarItem(CalendarText.SAINTS) }
    val invocation = remember(litany, date) { litany?.saintInvocation(date) }
    val title = words("Saint of the day", "Santo ng araw")
    val colors = MaterialTheme.colorScheme
    CalendarCollection(actions, title, date, footer = {
        if (litany != null && invocation != null) {
            val saint = if (pedro) "San Pedro" else "San Lorenzo"
            ReaderActions(words("Pray with $saint", "Manalangin kasama ni $saint"), more = null) {
                actions.prayWithSaint(litany, date)
            }
        } else {
            ReaderActions(words("Prayers for this day", "Mga dasal sa araw na ito"), more = null) {
                actions.model.to(Page.Day(date))
            }
        }
    }) {
        // Leave breathing room between the response and the fixed action, also on 850 dp screens.
        val height = if (language == Language.FIL || shortPrayerWindow) 230f else 245f
        CalendarArtwork(date, prefs, Modifier.padding(horizontal = Space.edge)
            .fillMaxWidth().aspectRatio(372f / height).clip(Space.large))
        val vocation = if (pedro) words("Catechist and martyr", "Katekista at martir")
            else words("Father and martyr", "Ama at martir")
        CalendarCollectionTitle(if (pedro) "San Pedro Calungsod" else "San Lorenzo Ruiz",
            date.calendarLabel(language, "MMMM d") + " · " + vocation)
        Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(top = Space.edge)) {
            val biography = if (pedro) words(
                "A young catechist from the Visayas, Pedro sailed to the Mariana Islands in 1668. " +
                    "When his companion, Father Diego, was attacked in Guam, Pedro stayed by his side. Both died in 1672.",
                "Si Pedro ay isang batang katekista mula sa Visayas. Naglayag siya patungo sa mga Isla ng Mariana noong 1668. " +
                    "Nang salakayin sa Guam ang kasama niyang si Padre Diego, nanatili si Pedro sa tabi niya. " +
                    "Pareho silang namatay noong 1672.",
            ) else words(
                "Lorenzo was a husband and father from Binondo, Manila. In Nagasaki, Japan, he chose to remain " +
                    "faithful to Christ even at the cost of his life. He died with his companions in 1637.",
                "Si Lorenzo ay isang asawa at ama mula sa Binondo, Maynila. Sa Nagasaki, Hapon, pinili niyang manatiling " +
                    "tapat kay Kristo kahit buhay niya ang kapalit. Siya at ang mga kasama niya ay namatay noong 1637.",
            )
            val reflection = if (pedro) words("Who might need me to stay by their side today?",
                "Sino ang kailangan kong samahan ngayon?")
            else words("How can I live my faith at home today?", "Paano ko maisasabuhay ang aking pananampalataya sa bahay ngayon?")
            Text(biography, style = Type.supportingPrayer)
            Spacer(Modifier.height(Space.gap))
            Reflection(reflection)
            if (litany != null && invocation != null) {
                Spacer(Modifier.height(Space.gap))
                Column(Modifier.fillMaxWidth().background(colors.surfaceContainerLow, Space.corner)
                    .padding(horizontal = Space.gap, vertical = Space.small)) {
                    Text(litany.title, Modifier.fillMaxWidth().padding(bottom = Space.hair), style = Type.label,
                        color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
                    Text(invocation.first, Modifier.fillMaxWidth(), style = Type.prayer, textAlign = TextAlign.Center)
                    Reflection(invocation.second, response = true)
                }
            }
        }
    }
}

@Composable
private fun Reflection(text: String, response: Boolean = false) {
    val emphasis = Type.coverEmphasis
    Text(buildAnnotatedString { withStyle(emphasis) { append(text) } },
        Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary,
        style = if (response) Type.prayer else Type.supportingPrayer,
        textAlign = if (response) TextAlign.Center else TextAlign.Start)
}
