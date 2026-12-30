package app.prayerbook.ui

import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Collection
import app.prayerbook.model.PrayerModel

private val durations = listOf(0, 1, 3, 5)
private const val SILENCE = "silence"

internal enum class SilencePhase { UNTIMED, READY, RUNNING, PAUSED, FINISHED }

internal fun MeditationTimer.silencePhase(left: Long) = when {
    duration == 0L -> SilencePhase.UNTIMED
    left == 0L -> SilencePhase.FINISHED
    deadline != null -> SilencePhase.RUNNING
    left < duration -> SilencePhase.PAUSED
    else -> SilencePhase.READY
}

/** This visit owns its clock. Neither time expiring nor leaving silence advances the prayer. */
@Composable
internal fun PrayerSilence(
    model: PrayerModel?,
    title: String = Collection.ROSARY.title(LocalLanguage.current),
    mystery: String? = null,
    onReturn: () -> Unit,
) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val minutes = durations[selected]
    val timers = rememberBookletTimers()
    val timer = timers.clock(SILENCE, minutes)
    val left = timer.remainingMillis()
    val phase = timer.silencePhase(left)
    val timed = minutes > 0
    val compact = shortPrayerWindow || enlargedText || compactRows
    val returnLabel = if (mystery != null) words("Back to the mystery", "Balik sa misteryo")
        else words("Return to prayer", "Balik sa dasal")
    PrayerMoment(header = {
        Header(title, onReturn) {
            if (model != null) ReadingOptionsButton(model)
        }
    }, dock = {
        if (phase == SilencePhase.UNTIMED || phase == SilencePhase.READY) {
            Box(Modifier.padding(horizontal = Space.edge, vertical = Space.small)) {
                val labels = durations.map { if (it == 0) words("Untimed", "Walang takda") else "$it min" }
                GuideSegments(labels, selected, tonal = true) { index ->
                    if (selected != index) {
                        timers.clear()
                        selected = index
                    }
                }
            }
        }
        if (timed && phase != SilencePhase.FINISHED) {
            MomentLink(returnLabel, R.drawable.ic_arrow_left, onReturn)
            val label = if (phase == SilencePhase.READY) words("Start $minutes min", "Simulan · $minutes min")
                else timer.actionLabel(left)
            ReaderActions(label, more = null,
                actionIcon = if (phase == SilencePhase.RUNNING) R.drawable.ic_pause else R.drawable.ic_play) {
                val now = SystemClock.elapsedRealtime()
                // If a tap races the final tick, do not restart the clock.
                if (timer.remaining(now) > 0L) timers.toggle(SILENCE, minutes, now)
            }
        } else {
            Spacer(Modifier.height(Space.small))
            ReaderActions(returnLabel, more = null, actionIcon = R.drawable.ic_arrow_left, advance = onReturn)
        }
    }) {
        val width = if (compact) 228.dp else 302.dp
        Artwork(R.drawable.silence_candle, Modifier.width(width).aspectRatio(372f / 332f).quietMotion())
        Spacer(Modifier.height(if (compact) Space.gap else Space.section))
        if (mystery != null) {
            Text(mystery, Modifier.padding(bottom = Space.small), style = Type.label, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary)
        }
        val headline = if (timed) meditationClock(left).removePrefix("0") else words("In silence", "Sa katahimikan")
        val description = if (timed) meditationDescription(headline, left == 0L) else headline
        Text(headline, Modifier.clearAndSetSemantics {
            heading()
            contentDescription = description
            if (timed && left == 0L) liveRegion = LiveRegionMode.Polite
        }, style = (if (compact) Type.hero else Type.amen).copy(fontFeatureSettings = "tnum"),
            textAlign = TextAlign.Center)
        val invitation = when (phase) {
            SilencePhase.UNTIMED -> words("Stay here as long as you like.", "Manatili rito hanggang sa nais mo.")
            SilencePhase.READY -> words("Begin when you’re ready.", "Magsimula kapag handa ka na.")
            SilencePhase.RUNNING -> words("Rest in God’s presence.", "Manahimik sa piling ng Diyos.")
            SilencePhase.PAUSED -> words("Your timer is paused.", "Nakahinto ang oras.")
            SilencePhase.FINISHED -> words("Take your time. Return when you’re ready.", "Bumalik kapag handa ka na.")
        }
        Text(invitation,
            Modifier.widthIn(max = 334.dp).padding(top = Space.row, bottom = Space.section),
            style = Type.prayer.copy(lineBreak = LineBreak.Heading), textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        ReadingFlourish()
    }
}
