package app.prayerbook.ui

import android.os.PowerManager
import android.os.SystemClock
import android.view.ViewTreeObserver
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.prayerbook.R
import app.prayerbook.data.DevotionOptions
import app.prayerbook.design.*
import app.prayerbook.model.BeadTimer
import app.prayerbook.model.BeadTimer.Phase
import app.prayerbook.model.Item
import kotlinx.coroutines.delay
import prayerbook.core.Cue

/** Only the ten repeated small beads of a decade can advance on a clock. */
@Composable
internal fun HandsFreeReader(
    item: Item,
    path: DevotionPath,
    index: Int,
    options: DevotionOptions,
    update: ((DevotionOptions) -> DevotionOptions) -> Unit,
    linkedDay: Int?,
    covered: Boolean,
    previous: () -> Unit,
    next: () -> Unit,
    choose: () -> Unit,
) {
    val seconds = options.seconds
    val vibrate = options.vibrate
    val countOnly = options.countOnly
    val cues = path.groups[index]
    val cue = cues.first()
    val haptics = LocalHapticFeedback.current
    val clock = remember(item, cue.decade, seconds, countOnly) { mutableStateOf<BeadTimer?>(null) }
    // Manual navigation or a change of edition always requires a new Start.
    val timer = clock.value?.takeIf { it.index == index && it.bead == cue.bead }
        ?: BeadTimer(index, cue.bead, seconds)
    var editing by remember(index) { mutableStateOf(false) }
    val scroll = key(index, countOnly) { rememberScrollState() }
    val lines = remember(cue.id, countOnly) { ReaderLines() }
    val more = if (countOnly) null else readMoreAction(scroll, lines)
    val inset = with(LocalDensity.current) { readerTrailingInset.roundToPx() }
    val owner = LocalLifecycleOwner.current
    val view = LocalView.current
    val power = remember(view) { view.context.getSystemService(PowerManager::class.java) }
    fun foreground() = owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) &&
        view.isShown && view.hasWindowFocus() && power?.isInteractive != false
    fun interrupt() {
        clock.value = clock.value?.pause(SystemClock.elapsedRealtime())
    }
    fun start(restart: Boolean = false) {
        if (covered || editing || !foreground()) return
        val now = SystemClock.elapsedRealtime()
        clock.value = if (restart) timer.restart(now) else timer.start(now)
    }
    fun move(action: () -> Unit) {
        clock.value = null
        action()
    }

    val visible = !covered && !editing && more == null
    val advance by rememberUpdatedState(next)
    if (timer.running) {
        PauseOnInterruption(::interrupt)
        LaunchedEffect(timer, visible) {
            if (!visible || !foreground()) {
                // A narrower window can move text below the fold during a bead.
                // Leave the page scrollable, with Start available after the response.
                if (more != null) clock.value = null else interrupt()
                return@LaunchedEffect
            }
            var wait = timer.remaining(SystemClock.elapsedRealtime())
            while (wait > 0) {
                delay(wait)
                wait = timer.remaining(SystemClock.elapsedRealtime())
            }
            // A pause may already have run on the main thread before recomposition.
            if (clock.value != timer) return@LaunchedEffect
            val readable = scroll.viewportSize > 0 && !scroll.isScrollInProgress &&
                (countOnly || !hasUnreadContent(scroll.maxValue, scroll.value, inset))
            val result = timer.tick(SystemClock.elapsedRealtime(), foreground() && readable,
                fitsPage = countOnly || scroll.maxValue <= inset)
            clock.value = result
            if (result.index != timer.index) advance()
            // This effect runs only for a running interval, never for a recomposition
            // of the waiting screen or the reader's deliberate move to the next prayer.
            if (result.phase == Phase.COMPLETE && vibrate) {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            }
        }
    }

    if (timer.phase == Phase.PAUSED && !editing) {
        // Opening a chooser is reversible. Only committing a different bead clears the clock.
        PausedPrayer(item, cue, timer, linkedDay, choose = choose,
            resume = { start() }, restart = { start(restart = true) })
    } else {
        // A silent decade often outlasts the phone's idle timeout. Release this
        // request while stopped, covered or waiting for the next prayer.
        val awake = if (timer.running && visible) Modifier.keepScreenOn() else Modifier
        Column(Modifier.fillMaxSize().then(awake)) {
            HandsFreePage(item, cues, timer, scroll, lines, countOnly, linkedDay, Modifier.weight(1f).readingEntrance(), choose = {
                interrupt()
                choose()
            })
            if (timer.phase == Phase.COMPLETE) {
                TenComplete()
            } else {
                PrayerPaceControls(seconds, countOnly, open = {
                    interrupt()
                    editing = true
                }, switchView = {
                    interrupt()
                    update { it.copy(countOnly = !it.countOnly) }
                })
            }
            // Keep the same viewport at the Read more / Start boundary.
            Box(Modifier.heightIn(min = 62.dp + Space.gap)) {
                if (timer.phase == Phase.COMPLETE || more != null) {
                    ReaderActions(path.destination(index, item.language) ?: words("Next", "Susunod"), more, previous = { move(previous) }) { move(next) }
                } else {
                    BeadTransport(timer.running, previous = { move(previous) }, next = { move(next) },
                        toggle = { if (timer.running) interrupt() else start() })
                }
            }
        }
    }
    if (editing) {
        val opened = remember { options }
        PrayerPaceSheet(cues, item.id == "chaplet", seconds, vibrate, dismiss = { editing = false }) { duration, feedback ->
            clock.value = null
            update { current ->
                current.copy(
                    seconds = if (duration != opened.seconds) duration else current.seconds,
                    vibrate = if (feedback != opened.vibrate) feedback else current.vibrate,
                )
            }
            editing = false
        }
    }
}

/** Window focus also covers system panels and dialogs that leave the activity resumed. */
@Composable
internal fun PauseOnInterruption(interrupt: () -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val view = LocalView.current
    val pause by rememberUpdatedState(interrupt)
    DisposableEffect(lifecycle, view) {
        val lifecycleEvents = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) pause()
        }
        val focusEvents = ViewTreeObserver.OnWindowFocusChangeListener { focused -> if (!focused) pause() }
        val tree = view.viewTreeObserver
        tree.addOnWindowFocusChangeListener(focusEvents)
        lifecycle.addObserver(lifecycleEvents)
        onDispose {
            lifecycle.removeObserver(lifecycleEvents)
            if (tree.isAlive) tree.removeOnWindowFocusChangeListener(focusEvents)
        }
    }
}

@Composable
private fun TenComplete() {
    val ink = MaterialTheme.colorScheme.primary
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.small)
        .heightIn(min = Space.touch).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Symbol(R.drawable.ic_check, 22.dp, ink)
        Spacer(Modifier.width(Space.small))
        Text(words("Ten beads complete", "Tapos na ang sampung butil"), style = Type.strong,
            color = ink, textAlign = TextAlign.Center)
    }
}

@Composable
private fun PausedPrayer(
    item: Item, cue: Cue, timer: BeadTimer, linkedDay: Int?,
    choose: () -> Unit, resume: () -> Unit, restart: () -> Unit,
) {
    val subtitle = words("Bead ${cue.bead} of 10", "Butil ${cue.bead} sa 10")
    val left = timer.pausedSeconds
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
            DevotionHeading(item, cue, linkedDay)
            BeadHalo(timer, Modifier.padding(vertical = Space.section)
                .then(if (enlargedText) Modifier.fillMaxWidth() else Modifier.size(212.dp)))
            Text(words("Prayer paused", "Nakahinto muna"), Modifier.padding(horizontal = Space.edge)
                .semantics { heading() }, style = Type.hero, textAlign = TextAlign.Center)
            Text("${item.beadTitle(cue)} · $subtitle", Modifier.padding(horizontal = Space.edge, vertical = Space.gap),
                style = Type.label, color = muted, textAlign = TextAlign.Center)
            val excerpt = cue.text.substringBefore(".").split(',').take(2).joinToString(",").trimEnd(',', ' ')
            Text("$excerpt…", Modifier.padding(horizontal = Space.section, vertical = Space.row),
                color = muted, style = Type.prayer, fontStyle = FontStyle.Italic, textAlign = TextAlign.Center)
            SectionAction(words("Choose another bead", "Pumili ng ibang butil"), R.drawable.ic_list, choose)
        }
        val action = Modifier.fillMaxWidth().padding(horizontal = Space.edge).heightIn(min = 60.dp)
        FilledTonalButton(onClick = restart, modifier = action, contentPadding = PaddingValues(Space.gap)) {
            if (!enlargedText) {
                Symbol(R.drawable.ic_refresh_cw, 20.dp)
                Spacer(Modifier.width(Space.small))
            }
            Text(words("Restart this bead", "Ulitin ang butil na ito"), style = Type.action,
                textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(Space.small))
        Primary(words("Resume · $left sec left", "Ituloy · $left seg pa"), R.drawable.ic_play, action, resume)
        Spacer(Modifier.height(Space.gap))
    }
}
