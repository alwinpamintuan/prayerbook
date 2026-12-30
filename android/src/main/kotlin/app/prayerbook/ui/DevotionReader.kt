package app.prayerbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.prayerbook.data.DevotionOptions
import app.prayerbook.data.PrayerMode
import app.prayerbook.design.*
import app.prayerbook.model.*

private enum class DevotionSheet { MODES, PRAYERS, READING }

/** The same position backs all three reading modes. A Chaplet prayed as part of a
 * novena has its own position so it cannot move a standalone Chaplet bookmark. */
@Composable
internal fun DevotionReader(
    actions: Actions, item: Item, stars: Set<String>, shelves: List<Shelf>,
    linkedDay: Item? = null, active: Boolean = true, onFinish: (() -> Unit)? = null, onBack: (() -> Unit)? = null,
) {
    val model = actions.model
    val reading = model.reading
    val prefs by model.settings.collectAsStateWithLifecycle()
    val chaplet = item.id == "chaplet"
    val options = if (chaplet) prefs.chaplet else prefs.rosary
    val path = remember(item) { DevotionPath(item.readingPages()) }
    val steps = path.steps
    var index by remember(item, linkedDay) {
        val mark = if (linkedDay == null) reading.index(item) else reading.mercyIndex(linkedDay) ?: 0
        mutableIntStateOf(mark.coerceIn(steps.indices))
    }
    var sheet by remember { mutableStateOf<DevotionSheet?>(null) }
    var silentAt by rememberSaveable { mutableIntStateOf(-1) }
    val silent = silentAt == index
    var reveal by remember { mutableStateOf<Int?>(null) }
    var jump by remember { mutableIntStateOf(0) }
    val cue = steps[index]
    val page = path.page(index, options.mode, linkedDay != null)
    val haptics = LocalHapticFeedback.current
    val top = model.stack.lastOrNull() as? Page.Reader
    val visible = active && top?.item == (linkedDay ?: item)
    val covered = !visible || sheet != null || model.pendingLink != null || model.proposal != null
    val audio = model.playback.state.collectAsStateWithLifecycle()
    val playing by remember(audio) { derivedStateOf { audio.value.playing } }
    if (visible && playing && page != DevotionPage.PRAYER) {
        LaunchedEffect(actions.controller) { actions.controller?.pause() }
    }

    fun update(value: DevotionOptions) {
        model.update(if (chaplet) prefs.copy(chaplet = value) else prefs.copy(rosary = value))
    }

    fun go(position: Int) {
        if (!visible || position !in steps.indices || position == index) return
        if (cue.id == "hail-mary-lead") actions.pauseReadingSample()
        val next = steps[position]
        if (options.vibrate) {
            val completedTen = page != DevotionPage.TIMED && position == index + 1 && cue.bead == 10
            val completedPage = page == DevotionPage.DECADE && position > index && next.decade != cue.decade
            when {
                completedTen || completedPage ->
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                next.bead > 0 -> haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            }
        }
        silentAt = -1
        reveal = position.takeIf {
            options.mode == PrayerMode.CONTEMPLATIVE && page == DevotionPage.MYSTERY && it == index + 1
        }
        index = position
        if (linkedDay == null) reading.mark(item, position) else reading.markMercy(linkedDay, position)
    }

    fun finish() {
        if (!visible || index != steps.lastIndex) return
        if (options.vibrate) haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        if (linkedDay == null) reading.mark(item, null)
        onFinish?.invoke() ?: model.back()
    }

    fun back() {
        if (silent) silentAt = -1 else onBack?.invoke() ?: model.back()
    }
    BackHandler(visible && silent) { silentAt = -1 }
    val dayNumber = linkedDay?.part?.number
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        DevotionBar(model, item, options.mode, path.groups[index], ::back,
            modes = { sheet = DevotionSheet.MODES },
            options = { sheet = if (it) DevotionSheet.READING else null },
            choose = { sheet = DevotionSheet.PRAYERS })
        // Only the paper turns. Never mount an outgoing set of transport controls.
        Box(Modifier.weight(1f).fillMaxWidth()) {
            val i = index
            val step = cue
            val previous = { go(i - 1) }
            val next = { go(i + 1) }
            val choose = { sheet = DevotionSheet.PRAYERS }
            when (page) {
                DevotionPage.MYSTERY -> key(step.decade) {
                    MysteryIntro(item, step, previous, next, silent) { silentAt = if (it) i else -1 }
                }
                DevotionPage.DECADE -> key(jump, step.decade) {
                    ContemplativeDecade(item, path.groups, i,
                        onPrevious = { go(path.beforeDecade(i)) },
                        onNext = { go(path.afterDecade(i)) }, reveal = reveal, linkedDay = dayNumber)
                }
                DevotionPage.TIMED -> key(jump, step.decade) {
                    // A deliberate jump starts a fresh interval, even within the same decade.
                    HandsFreeReader(item, path, i, options, ::update, linkedDay = dayNumber,
                        covered = covered || playing, previous = previous, next = next, choose = choose)
                }
                DevotionPage.LINKED_END -> LinkedChapletEnd(requireNotNull(linkedDay), item, step, previous, ::finish)
                DevotionPage.PRAYER -> GuidedPrayerPage(actions, item, path, i, shelves,
                    previous, next, ::finish, choose, linkedDay = dayNumber,
                    introduceTimer = options.mode == PrayerMode.HANDS_FREE && step.decade == 1)
            }
        }
    }
    when (sheet) {
        DevotionSheet.MODES -> PrayerModePicker(options.mode, item, path, index, dayNumber,
            dismiss = { sheet = null }) { mode, target ->
            if (mode != options.mode || target != index) {
                if (playing) actions.controller?.pause()
                if (target != index) go(target)
                reveal = null
                if (mode != options.mode) update(options.copy(mode = mode))
            }
            sheet = null
        }
        DevotionSheet.PRAYERS -> PrayerIndex(path.groups, index, item, close = { sheet = null },
            jump = { target ->
                silentAt = -1
                // Re-selecting the current timed bead must preserve its paused interval.
                if (target != index || page != DevotionPage.TIMED) {
                    go(target)
                    reveal = target
                    jump++
                }
            }, favorite = { Favorite(item, stars, model) })
        else -> Unit
    }
}
