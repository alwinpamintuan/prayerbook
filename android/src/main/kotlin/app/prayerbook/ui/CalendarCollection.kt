package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Page
import java.time.LocalDate

/** Keep the entry point to the selected month and the main prayer action fixed. */
@Composable
internal fun CalendarCollection(
    actions: Actions, title: String, date: LocalDate,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(title, actions.model::back) {
            RoundAction(R.drawable.ic_calendar, words("Catholic calendar", "Kalendaryong Katoliko"), tonal = false) {
                actions.model.to(Page.Calendar(date))
            }
        }
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
            .padding(vertical = Space.gap), content = content)
        footer?.invoke()
    }
}

@Composable
internal fun CalendarCollectionTitle(title: String, detail: String) {
    Column(Modifier.padding(horizontal = Space.edge).padding(top = if (shortPrayerWindow) Space.gap else Space.row),
        verticalArrangement = Arrangement.spacedBy(Space.hair)) {
        Text(title, Modifier.fillMaxWidth().semantics { heading() },
            style = if (enlargedText) Type.smallHero else Type.hero, textAlign = TextAlign.Center)
        Text(detail, Modifier.fillMaxWidth(), style = Type.body,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun CollectionSection(title: String, detail: String? = null) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge)
        .padding(top = if (shortPrayerWindow) Space.gap else 18.dp, bottom = Space.small)) {
        Text(title, Modifier.semantics { heading() }, style = Type.section)
        if (detail != null) Text(detail, style = Type.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
