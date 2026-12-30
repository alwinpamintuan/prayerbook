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
import app.prayerbook.data.PrayerMode
import app.prayerbook.design.words
import app.prayerbook.model.BeadPlan
import app.prayerbook.model.GuidePosition
import app.prayerbook.model.GuideSession
import app.prayerbook.model.Item
import app.prayerbook.playback.BeadPlayer
import kotlinx.coroutines.delay
import prayerbook.core.Cue
import prayerbook.core.Language

/** A decade shares a single foreground player. A manual jump leaves playback
 * paused. The visit keeps only a speaker-relative bookmark through a detour. */
@Composable
internal fun RosaryGuide(
    item: Item, recording: Item?, cues: List<Cue>, guide: GuideOptions, volume: Float,
    covered: Boolean, back: () -> Unit, settings: () -> Unit, mystery: () -> Unit,
    beads: () -> Unit, previous: () -> Unit, next: () -> Unit, modes: () -> Unit,
    speed: () -> Unit, sound: () -> Unit, session: GuideSession, reading: @Composable () -> Unit,
    onWait: (Boolean) -> Unit, physical: Boolean = false,
) {
    val mode = if (physical) PrayerMode.CONTEMPLATIVE else PrayerMode.HANDS_FREE
    // A size change in the open Aa sheet can swap the entire reader underneath it.
    // Keep the sheet mounted until it reports dismissal to the owner.
    val currentReading by rememberUpdatedState(reading)
    val readingSlot = remember { movableContentOf { currentReading() } }
    if (phraseGuide) {
        PhraseGuide(cues, guide, session, mode, back, settings, mystery, beads, previous, next, modes, readingSlot)
        return
    }
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val cue by rememberUpdatedState(cues.first())
    val visit by rememberUpdatedState(session)
    val plan = remember(item, recording, guide) { BeadPlan(guide, recording, cues, item.language) }
    val unavailable = words("The recording is unavailable. Follow the text.",
        "Hindi magamit ang rekording. Sundan ang teksto.")
    val player = remember(plan, context) {
        BeadPlayer(context, plan).apply { seek(session.read(cue)) }
    }
    var running by remember(player) { mutableStateOf(false) }
    var turn by remember(player) { mutableStateOf(GuideTurn(player.position)) }
    var currentBead by remember(player) { mutableIntStateOf(cue.bead) }
    val advance by rememberUpdatedState(next)
    val blocked by rememberUpdatedState(covered)
    fun available() = !blocked && view.hasWindowFocus() &&
        lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
    fun record(position: GuidePosition) {
        if (currentBead != cue.bead) return
        visit.save(cue, position)
        turn = GuideTurn(position)
    }
    fun pause() {
        player.pause()
        running = false
        record(player.position)
    }
    fun start() {
        if (!available()) return
        if (plan.uri == null && item.language == Language.EN) {
            Toast.makeText(context, unavailable, Toast.LENGTH_LONG).show()
        }
        player.play(guide.sound, volume)
        running = true
    }
    fun complete() {
        if (!available() || cue.bead != currentBead) return
        val last = currentBead == 10
        player.pause()
        player.seek(GuidePosition())
        record(GuidePosition())
        if (last) running = false else currentBead++
        advance()
        if (!last) start()
    }

    DisposableEffect(player) { onDispose { player.release() } }
    PauseOnInterruption(::pause)
    LaunchedEffect(covered, cue.bead, player) {
        if (currentBead != cue.bead) {
            currentBead = cue.bead
            player.seek(GuidePosition())
            pause()
        } else if (covered) pause()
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
                player.ended -> complete()
                else -> {
                    val at = player.position
                    if (guide.waitForResponse && at.duration > 0) pause() else record(at)
                }
            }
            delay(65)
        }
    }
    Box(Modifier.fillMaxSize().then(if (running) Modifier.keepScreenOn() else Modifier)) {
        GuidedBeadPage(cues, guide, mode, running, turn, back, settings, mystery, beads,
            onPrevious = { pause(); previous() }, onNext = { pause(); next() },
            onPlay = {
                when {
                    guide.waitForResponse && turn.duration > 0 -> complete()
                    running -> pause()
                    else -> start()
                }
            }, onModes = modes, onSpeed = speed, onSound = sound, reading = readingSlot,
            onExtend = {
                val at = player.position.extend()
                player.seek(at)
                record(at)
            },
            onWait = { pause(); onWait(!guide.waitForResponse) })
    }
}
