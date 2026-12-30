package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import app.prayerbook.data.GuideOptions
import app.prayerbook.data.PrayerMode
import app.prayerbook.design.*
import app.prayerbook.model.GuidePosition
import app.prayerbook.model.GuideSession
import app.prayerbook.model.guidePhrases
import prayerbook.core.Cue
import prayerbook.core.Voice

/** At a large size each phrase waits for a tap, even on a timed decade. */
@Composable
internal fun PhraseGuide(
    cues: List<Cue>, guide: GuideOptions, session: GuideSession, mode: PrayerMode, back: () -> Unit,
    settings: () -> Unit, mystery: () -> Unit, beads: () -> Unit, previous: () -> Unit,
    next: () -> Unit, modes: () -> Unit, reading: @Composable () -> Unit,
) {
    val first = cues.first()
    val phrases = remember(cues) { guidePhrases(cues) }
    var part by remember(cues) {
        val saved = session.read(first)
        val start = phrases.indexOfFirst { (it.voice == Voice.RESPONSE) == saved.reply }
        mutableIntStateOf(saved.phrase?.takeIf {
            it in phrases.indices && (phrases[it].voice == Voice.RESPONSE) == saved.reply
        } ?: start.coerceAtLeast(0))
    }
    fun move(to: Int) {
        part = to
        session.save(first, GuidePosition(reply = phrases[to].voice == Voice.RESPONSE, phrase = to))
    }
    val phrase = phrases[part]
    val scroll = key(first.bead, part) { rememberScrollState() }
    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        GuidedHeader(first, back, mystery, settings, reading)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val showTitle = maxHeight >= 480.dp && !enlargedText
            Column(Modifier.fillMaxWidth().verticalScroll(scroll).heightIn(min = maxHeight)
                .padding(horizontal = Space.edge, vertical = Space.small),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                if (showTitle) ReaderTitle(first.title, compact = true)
                RosaryBadge(mode, modes)
                Spacer(Modifier.height(Space.gap))
                Column(Modifier.fillMaxWidth().background(activePaper(), Space.large)
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
                    .padding(Space.row)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val ink = MaterialTheme.colorScheme.onPrimaryContainer
                        SpeakerName(phrase, guide.mode, ink, Modifier.weight(1f))
                        Text("${part + 1} / ${phrases.size}", style = Type.counter, color = ink)
                    }
                    Spacer(Modifier.height(Space.small))
                    Text(phrase.text, style = Type.prayer)
                }
            }
        }
        BeadProgress(first, null, beads)
        val last = part == phrases.lastIndex
        ReaderActions(label = if (last) words("Next bead", "Susunod na butil") else words("Continue", "Magpatuloy"),
            more = readMoreAction(scroll), previous = { if (part == 0) previous() else move(part - 1) }) {
            if (last) next() else move(part + 1)
        }
    }
}
