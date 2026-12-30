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

/** This visit owns its clock. Neither time expiring nor leaving silence advances the prayer. */
@Composable
internal fun PrayerSilence(
    model: PrayerModel?,
    title: String = Collection.ROSARY.title(LocalLanguage.current),
    onReturn: () -> Unit,
) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val minutes = durations[selected]
    val timers = rememberBookletTimers()
    val timer = timers.clock(SILENCE, minutes)
    val left = timer.remainingMillis()
    val timed = minutes > 0
    val compact = shortPrayerWindow || enlargedText || compactRows
    PrayerMoment(header = {
        Header(title, onReturn) {
            if (model != null) ReadingOptionsButton(model)
        }
    }, dock = {
        Box(Modifier.padding(horizontal = Space.edge, vertical = Space.small)) {
            val labels = durations.map { if (it == 0) words("Untimed", "Walang takda") else "$it min" }
            GuideSegments(labels, selected) { index ->
                if (selected != index) {
                    timers.clear()
                    selected = index
                }
            }
        }
        if (timed) {
            val running = timer.deadline != null && left > 0L
            MomentLink(timer.actionLabel(left), if (running) R.drawable.ic_pause else R.drawable.ic_play) {
                timers.toggle(SILENCE, minutes, SystemClock.elapsedRealtime())
            }
        } else Spacer(Modifier.height(Space.small))
        Button(
            onClick = onReturn,
            modifier = Modifier.fillMaxWidth().padding(horizontal = Space.edge)
                .padding(bottom = Space.gap).heightIn(min = 62.dp),
            shapes = ButtonDefaults.shapes(pressedShape = Space.corner),
        ) {
            Text(words("Return to prayer", "Balik sa dasal"), style = Type.strong, textAlign = TextAlign.Center)
        }
    }) {
        val width = when {
            compact -> 228.dp
            timed -> 306.dp
            else -> 356.dp
        }
        Artwork(R.drawable.silence_candle, Modifier.width(width).aspectRatio(372f / 332f).quietMotion())
        Spacer(Modifier.height(if (compact) Space.gap else Space.section))
        val headline = if (timed) meditationClock(left) else words("In silence", "Sa katahimikan")
        val description = if (timed) meditationDescription(headline, left == 0L) else headline
        Text(headline, Modifier.clearAndSetSemantics {
            heading()
            contentDescription = description
            if (timed && left == 0L) liveRegion = LiveRegionMode.Polite
        }, style = (if (compact) Type.hero else Type.amen).copy(fontFeatureSettings = "tnum"),
            textAlign = TextAlign.Center)
        Text(words("Stay here as long as you like.", "Manatili rito hanggang sa nais mo."),
            Modifier.widthIn(max = 334.dp).padding(top = Space.row, bottom = Space.section),
            style = Type.prayer.copy(lineBreak = LineBreak.Heading), textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        ReadingFlourish()
    }
}
