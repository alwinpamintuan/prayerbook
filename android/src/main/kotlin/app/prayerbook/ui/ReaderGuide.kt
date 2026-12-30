package app.prayerbook.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Prayers
import prayerbook.pack.Guide
import java.time.LocalDate

/** The prayer is optional. Keep the main filled action reserved for advancing the guide. */
@Composable
internal fun RelatedPrayer(prayer: Item, open: () -> Unit) {
    FilledTonalButton(
        onClick = open,
        modifier = Modifier.padding(top = Space.edge).fillMaxWidth().heightIn(min = Space.touch),
        contentPadding = PaddingValues(horizontal = Space.row, vertical = Space.gap),
        shapes = ButtonDefaults.shapes(pressedShape = Space.joined),
    ) {
        Symbol(R.drawable.ic_cross)
        Text(prayer.title, Modifier.weight(1f).padding(horizontal = Space.gap),
            style = Type.action, textAlign = TextAlign.Center)
        Symbol(R.drawable.ic_chevron_right)
    }
}

/** Keep the guide open on the current step. Neither page needs a persisted bookmark. */
@Composable
internal fun PrivateCompanion(prayer: Item, close: () -> Unit) {
    OptionsSheet(onDismissRequest = close) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = Space.edge, vertical = Space.section)) {
            ReaderPage(prayer, prayer.cues, 0, 1)
            Primary(words("Return to guide", "Bumalik sa gabay"), R.drawable.ic_check,
                Modifier.fillMaxWidth().padding(top = Space.section), close)
        }
    }
}

internal fun Item.offerFollowUp(index: Int, count: Int): Boolean {
    // In the original six-step guide, the priest invites the Act of Contrition on step five.
    val contritionStep = id == "pack/prayerbook.confession/confession-guide" && revision == 1 && index == 4
    return contritionStep || index == count - 1
}

/** Keep the guide's position visible without moving the text or advancing automatically. */
@Composable
internal fun GuideMeter(index: Int, count: Int, privateReading: Boolean) {
    val colors = MaterialTheme.colorScheme
    val step = words("Step ${index + 1} of $count", "Hakbang ${index + 1} sa $count")
    val caption = Modifier.clearAndSetSemantics {
        contentDescription = step
        liveRegion = LiveRegionMode.Polite
    }
    if (privateReading) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge, vertical = Space.hair),
            horizontalArrangement = Arrangement.spacedBy(Space.gap), verticalAlignment = Alignment.CenterVertically) {
            Text(words("Progress isn’t saved", "Hindi itinatala ang pagbasa"), Modifier.weight(1f),
                style = Type.detail, color = colors.onSurfaceVariant)
            if (count > 1) Text("${index + 1} / $count", caption, style = Type.counter, color = colors.primary)
        }
        return
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge, vertical = Space.gap),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.gap)) {
        if (count <= 20) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.hair)) {
                repeat(count) { position ->
                    val ink = if (position <= index) colors.primary else colors.surfaceContainerHighest
                    Spacer(Modifier.weight(1f).height(6.dp).background(ink, CircleShape))
                }
            }
        } else {
            val progress by animateFloatAsState((index + 1f) / count,
                MaterialTheme.motionScheme.defaultEffectsSpec(), label = "guide progress")
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
                trackColor = colors.surfaceContainerHighest)
        }
        Text(step, caption, style = Type.counter, color = colors.primary)
    }
}

/** Link to the installed edition without duplicating the prayer text or changing its identity. */
internal fun Item.followUp(shelves: List<Shelf>, date: LocalDate, seasonal: Boolean): Item? {
    val destination = when (id) {
        "pack/prayerbook.departed/wake", "pack/prayerbook.shrines/first-saturday" ->
            "rosary-" + Prayers.today(date, seasonal).name.lowercase()
        "pack/prayerbook.confession/confession-guide" -> "contrition"
        "pack/prayerbook.shrines/first-friday" -> "pack/prayerbook.litanies/sacred-heart"
        else -> if (part?.series == Series.MERCY) "chaplet" else return null
    }
    val target = shelves.asSequence().flatMap { it.items }
        .find { it.id == destination && it.language == language } ?: return null
    if (guide?.privateReading != true) return target
    // A private guide must never launch playback or mark a day, even after a Studio update.
    if (target.media != null || target.youtube != null || target.part != null) return null
    return target.copy(guide = (target.guide ?: Guide()).copy(privateReading = true))
}
