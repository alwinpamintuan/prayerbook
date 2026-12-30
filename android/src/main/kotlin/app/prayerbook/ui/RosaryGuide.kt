package app.prayerbook.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.prayerbook.data.GuideOptions
import app.prayerbook.design.words
import app.prayerbook.model.BeadPlan
import app.prayerbook.model.Item
import app.prayerbook.playback.BeadPlayer
import kotlinx.coroutines.delay
import prayerbook.core.Cue
import prayerbook.core.Language

/** A decade shares a single foreground player. Only a completed interval may
 * restart it on the next bead. A manual jump always leaves playback paused. */
@Composable
internal fun RosaryGuide(
    item: Item, recording: Item?, cues: List<Cue>, guide: GuideOptions, volume: Float,
    covered: Boolean, back: () -> Unit, settings: () -> Unit, mystery: () -> Unit,
    beads: () -> Unit, previous: () -> Unit, next: () -> Unit, modes: () -> Unit,
    speed: () -> Unit, sound: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val bead = cues.first().bead
    val plan = remember(item, recording, guide.mode, guide.speed, guide.responseSeconds, guide.gap) {
        BeadPlan(guide, recording, cues, item.language)
    }
    val unavailable = words("The recording is unavailable. Try silent timing.",
        "Hindi magamit ang rekording. Subukan ang tahimik na timer.")
    val player = remember(plan, context) { BeadPlayer(context, plan) }
    var running by remember(player) { mutableStateOf(false) }
    var responding by remember(player) { mutableStateOf(false) }
    var seconds by remember(player) { mutableIntStateOf(0) }
    var currentBead by remember(player) { mutableIntStateOf(bead) }
    val advance by rememberUpdatedState(next)
    val blocked by rememberUpdatedState(covered)
    fun available() = !blocked && view.hasWindowFocus() &&
        lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
    fun pause() {
        player.pause()
        running = false
    }
    fun start() {
        if (!available()) return
        if (plan.uri == null && item.language == Language.EN) {
            Toast.makeText(context, unavailable, Toast.LENGTH_LONG).show()
        }
        player.play(guide.sound, volume)
        running = true
    }

    DisposableEffect(player) { onDispose { player.release() } }
    PauseOnInterruption(::pause)
    LaunchedEffect(covered, bead, player) {
        if (covered) pause()
        if (currentBead != bead) {
            pause()
            player.rewind()
            currentBead = bead
            responding = false
        }
    }
    LaunchedEffect(player, running) {
        while (running) {
            when {
                !available() -> pause()
                player.failed -> {
                    pause()
                    Toast.makeText(context, unavailable, Toast.LENGTH_LONG).show()
                }
                !player.running -> pause()
                player.ended -> {
                    val last = currentBead == 10
                    player.rewind()
                    responding = false
                    if (last) running = false else currentBead++
                    advance()
                    if (!last && running) start()
                }
                else -> {
                    responding = player.responding
                    seconds = player.secondsLeft
                }
            }
            delay(65)
        }
    }
    Box(Modifier.fillMaxSize().then(if (running) Modifier.keepScreenOn() else Modifier)) {
        GuidedBeadPage(cues, guide, running, responding, seconds, back, settings, mystery, beads,
            onPrevious = { pause(); previous() }, onNext = { pause(); next() },
            onPlay = { if (running) pause() else start() }, onModes = modes,
            onSpeed = speed, onSound = sound)
    }
}
