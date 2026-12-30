package app.prayerbook.ui

import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.clockText
import kotlinx.coroutines.delay

/** A silent pause may run with the screen asleep. It never advances the booklet. */
internal data class MeditationTimer(
    val duration: Long,
    val paused: Long = duration,
    val deadline: Long? = null,
) {
    fun remaining(now: Long) = deadline?.let { (it - now).coerceIn(0L, duration) } ?: paused

    fun toggle(now: Long): MeditationTimer {
        val left = remaining(now)
        return when {
            left == 0L -> MeditationTimer(duration, deadline = now + duration)
            deadline == null -> copy(deadline = now + left)
            else -> copy(paused = left, deadline = null)
        }
    }
}

/** Owned by the open booklet. A page turn freezes its clock. Screen sleep does not. */
internal class BookletTimers {
    private val clocks = mutableStateMapOf<String, MeditationTimer>()

    fun clock(id: String, minutes: Int) = clocks[id] ?: MeditationTimer(minutes * 60_000L)

    fun toggle(id: String, minutes: Int, now: Long) {
        clocks[id] = clock(id, minutes).toggle(now)
    }

    fun pause(now: Long) {
        clocks.toMap().forEach { (id, timer) ->
            if (timer.deadline != null) clocks[id] = MeditationTimer(timer.duration, timer.remaining(now))
        }
    }

    fun reset(id: String) { clocks.remove(id) }
    fun clear() = clocks.clear()

    companion object {
        val saver = mapSaver(
            save = { timers: BookletTimers ->
                timers.clocks.mapValues { (_, t) -> longArrayOf(t.duration, t.paused, t.deadline ?: 0L) }
            },
            restore = { saved ->
                BookletTimers().apply {
                    saved.forEach { (id, value) ->
                        val parts = value as LongArray
                        clocks[id] = MeditationTimer(parts[0], parts[1], parts[2].takeIf { it > 0 })
                    }
                }
            },
        )
    }
}

@Composable
internal fun rememberBookletTimers() = rememberSaveable(saver = BookletTimers.saver) { BookletTimers() }

@Composable
internal fun BookletTimer(minutes: Int, id: String, timers: BookletTimers) {
    require(minutes > 0)
    val timer = timers.clock(id, minutes)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var left by remember(timer) { mutableLongStateOf(timer.remaining(SystemClock.elapsedRealtime())) }
    if (timer.deadline != null && left > 0L) {
        LaunchedEffect(timer, lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                left = timer.remaining(SystemClock.elapsedRealtime())
                while (left > 0L) {
                    // Align to the next visible second and correct for late frames or a sleeping screen.
                    delay((left - 1) % 1_000L + 1)
                    left = timer.remaining(SystemClock.elapsedRealtime())
                }
            }
        }
    }
    val running = timer.deadline != null && left > 0L
    val label = when {
        running -> words("Pause", "Ihinto")
        left == 0L -> words("Restart", "Ulitin")
        left < timer.duration -> words("Resume", "Ituloy")
        else -> words("Start timer", "Simulan ang oras")
    }
    val seconds = (left + 999L) / 1_000L
    val clock = clockText(seconds * 1_000L).padStart(5, '0')
    val ended = words("Time for this pause has ended", "Tapos na ang oras ng pagninilay")
    val description = if (left == 0L) ended else words("$clock remaining", "$clock ang natitira")
    Column(Modifier.fillMaxWidth().padding(top = Space.section), horizontalAlignment = Alignment.CenterHorizontally) {
        val style = if (enlargedText) Type.banner else Type.material.displayMediumEmphasized
        Text(if (left == 0L) ended else clock,
            style = if (left == 0L) Type.strong else style.copy(fontFeatureSettings = "tnum"),
            textAlign = TextAlign.Center,
            modifier = Modifier.clearAndSetSemantics { contentDescription = description })
        Spacer(Modifier.height(Space.row))
        // Keep reset under the same fingertip when the transport label changes.
        Row(Modifier.widthIn(max = if (compactRows) 360.dp else 248.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.CenterHorizontally)) {
            FilledTonalButton(
                onClick = { timers.toggle(id, minutes, SystemClock.elapsedRealtime()) },
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                shapes = ButtonDefaults.shapes(pressedShape = Space.corner),
                contentPadding = PaddingValues(horizontal = if (compactRows) Space.gap else Space.section, vertical = Space.gap),
            ) {
                Symbol(if (running) R.drawable.ic_pause else R.drawable.ic_play, 19.dp)
                Spacer(Modifier.width(Space.small))
                Text(label, style = Type.action, textAlign = TextAlign.Center)
            }
            RoundAction(R.drawable.ic_refresh_cw, words("Reset timer", "Ibalik sa simula")) {
                timers.reset(id)
            }
        }
    }
}
