package app.prayerbook.ui

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.BeadTimer
import kotlinx.coroutines.delay
import prayerbook.core.Cue
import prayerbook.core.Voice

/** Both controls remain reachable while a long response is being paged. */
@Composable
internal fun PrayerPaceControls(seconds: Int, countOnly: Boolean, open: () -> Unit, switchView: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = words("$seconds sec per bead", "$seconds seg bawat butil")
    val full = fitsTextRow(408.dp)
    val icons = fitsTextRow(316.dp)
    val padding = PaddingValues(horizontal = Space.gap, vertical = Space.small)
    val tone = ButtonDefaults.buttonColors(colors.surfaceContainer, colors.onSurface)
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.gap).padding(bottom = Space.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.CenterHorizontally)) {
        val size = Modifier.weight(1f, fill = false).heightIn(min = Space.touch)
        Button(onClick = open, modifier = size, contentPadding = padding, colors = tone) {
            if (icons) Symbol(R.drawable.ic_pace_clock, 19.dp, colors.primary)
            Text(if (full) label else words("$seconds sec", "$seconds seg"),
                Modifier.weight(1f, fill = false).padding(horizontal = Space.hair)
                    .clearAndSetSemantics { contentDescription = label },
                style = Type.counter, textAlign = TextAlign.Center)
            Box(Modifier.rotate(90f)) { Symbol(R.drawable.ic_chevron_right, 17.dp) }
        }
        Button(onClick = switchView, modifier = size, contentPadding = padding, colors = tone) {
            if (icons) {
                Symbol(if (countOnly) R.drawable.ic_book_open else R.drawable.ic_devotion_timer, 19.dp, colors.primary)
                Spacer(Modifier.width(Space.small))
            }
            Text(when {
                !countOnly -> words("Count only", "Bilang lang")
                enlargedText -> words("Read", "Basahin")
                else -> words("Show words", "Ipakita ang dasal")
            },
                style = Type.label, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun PrayerPaceSheet(
    cues: List<Cue>,
    chaplet: Boolean,
    seconds: Int,
    vibrate: Boolean,
    dismiss: () -> Unit,
    applyPace: (Int, Boolean) -> Unit,
) {
    var draft by remember { mutableIntStateOf(seconds) }
    var feedback by remember { mutableStateOf(vibrate) }
    var started by remember { mutableStateOf<Long?>(null) }
    val colors = MaterialTheme.colorScheme
    OptionsSheet(onDismissRequest = dismiss) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding()
            .padding(horizontal = Space.edge).padding(bottom = Space.section)) {
            val start = started
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (start == null) words("Prayer pace", "Bilis ng pagdarasal") else words("Timing one prayer", "Tagal ng dasal"),
                    Modifier.weight(1f).semantics { heading() }, style = Type.section)
                RoundAction(R.drawable.ic_x, words("Close", "Isara"), tonal = false, action = dismiss)
            }
            if (start != null) {
                TimePrayer(cues, start) { elapsed ->
                    if (elapsed != null) draft = BeadTimer.measuredSeconds(elapsed)
                    started = null
                }
            } else {
                Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    Text(if (chaplet) words("Time for one response", "Tagal ng isang tugon")
                        else words("Time for one Hail Mary", "Tagal ng isang Aba Ginoong Maria"),
                        style = Type.strong, color = colors.onSurfaceVariant)
                    PaceStepper(draft) { draft = it }
                    Button(onClick = { started = SystemClock.elapsedRealtime() },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp), shape = segmentShape(true, false),
                        contentPadding = PaddingValues(horizontal = Space.row, vertical = Space.gap),
                        colors = ButtonDefaults.buttonColors(colors.surfaceContainer, colors.primary)) {
                        Symbol(R.drawable.ic_pace_clock)
                        Spacer(Modifier.width(Space.gap))
                        Text(words("Time my prayer", "Sukatin ang tagal ng dasal ko"),
                            Modifier.weight(1f), style = Type.strong)
                    }
                    Spacer(Modifier.height(Space.hair))
                    Row(Modifier.fillMaxWidth().background(colors.surfaceContainer, segmentShape(false, true))
                        .padding(horizontal = Space.row, vertical = Space.small), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
                        Symbol(R.drawable.ic_pace_vibrate, color = colors.primary)
                        SettingSwitch(words("Feel each bead", "Pagyanig sa bawat butil"), feedback) { feedback = it }
                    }
                    val note = if (chaplet) words("After the tenth bead, Prayerbook waits for you.",
                        "Pagkatapos ng ikasampung butil, maghihintay ang Prayerbook.")
                    else words("After the tenth bead, Prayerbook waits for you before the Glory Be.",
                        "Pagkatapos ng ikasampung butil, maghihintay ang Prayerbook bago ang Luwalhati sa Ama.")
                    Text(note, Modifier.padding(vertical = Space.section), color = colors.onSurfaceVariant, style = Type.body)
                }
                Primary(words("Use this pace", "Gamitin ang bilis na ito"), R.drawable.ic_check,
                    Modifier.fillMaxWidth().heightIn(min = 64.dp)) { applyPace(draft, feedback) }
            }
        }
    }
}

@Composable
private fun PaceStepper(seconds: Int, change: (Int) -> Unit) {
    val limits = BeadTimer.allowedSeconds
    Row(Modifier.fillMaxWidth().padding(vertical = Space.section), verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton(onClick = { change(seconds - 1) }, modifier = Modifier.size(56.dp),
            enabled = seconds > limits.first) {
            Symbol(R.drawable.ic_pace_minus, label = words("One second less", "Bawasan ng isang segundo"))
        }
        Text(words("$seconds sec", "$seconds seg"), Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            style = (if (fitsTextRow(360.dp)) Type.banner else Type.title).copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
        FilledTonalIconButton(onClick = { change(seconds + 1) }, modifier = Modifier.size(56.dp),
            enabled = seconds < limits.last) {
            Symbol(R.drawable.ic_pace_plus, label = words("One second more", "Dagdagan ng isang segundo"))
        }
    }
}

/** Only the prayer scrolls. The live measurement and Stop stay in reach at large text sizes. */
@Composable
private fun ColumnScope.TimePrayer(cues: List<Cue>, started: Long, stop: (Long?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var elapsed by remember(started) { mutableLongStateOf(0L) }
    PauseOnInterruption { stop(null) }
    LaunchedEffect(started) {
        val limit = BeadTimer.allowedSeconds.last * 1_000L
        while (elapsed < limit) {
            delay(1_000L - elapsed % 1_000L)
            elapsed = SystemClock.elapsedRealtime() - started
        }
        stop(limit)
    }
    val value = elapsed / 1_000L
    val style = if (enlargedText) Type.banner else Type.material.displayMediumEmphasized
    Text(words("$value sec", "$value seg"), Modifier.fillMaxWidth().padding(vertical = Space.small).keepScreenOn(),
        style = style.copy(fontFeatureSettings = "tnum"), textAlign = TextAlign.Center, color = colors.primary)
    Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState())
        .padding(vertical = Space.row), verticalArrangement = Arrangement.spacedBy(Space.row)) {
        cues.forEach { cue ->
            val response = cue.voice == Voice.RESPONSE
            Text(cue.text, color = if (response) colors.primary else colors.onSurface,
                style = if (response) Type.response else Type.prayer)
        }
    }
    Primary(words("Stop", "Ihinto"), R.drawable.ic_check, Modifier.fillMaxWidth()
        .padding(top = Space.small).heightIn(min = 64.dp)) { stop(SystemClock.elapsedRealtime() - started) }
}
