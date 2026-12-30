package app.prayerbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.prayerbook.R
import app.prayerbook.data.DevotionOptions
import app.prayerbook.data.PrayerMode
import app.prayerbook.design.*
import app.prayerbook.model.*

internal class RoutineReading(val item: Item) {
    val book = item.bookLayout()
    val pages = item.routinePages(book)
    val litany = book?.style == BookStyle.LITANY
    val devotion by lazy { if (item.isBeadDevotion) DevotionPath(pages) else null }

    fun turn(page: Int) = devotion?.motionKey(page, DevotionPage.PRAYER)?.second ?: page

    fun page(index: Int, handsFree: Boolean): DevotionPage =
        devotion?.page(index, if (handsFree) PrayerMode.HANDS_FREE else PrayerMode.GUIDED) ?: DevotionPage.PRAYER

    fun nextLabel(page: Int, nextPrayer: Item?, compact: Boolean): String {
        val language = item.language
        if (page == pages.lastIndex) return when {
            nextPrayer == null -> language.pick("Finish", "Tapos")
            !compact && nextPrayer.title.length <= 26 -> nextPrayer.title
            else -> language.pick("Next prayer", "Susunod na dasal")
        }
        if (book != null) return book.nextTitle(item, page, emptySet())
        val cue = pages[page].first()
        return when {
            devotion == null -> language.pick("Next", "Susunod")
            cue.bead in 1 until cue.beadCount -> language.pick("Next bead", "Susunod na butil")
            pages[page + 1].first().bead == 1 -> language.pick("First bead", "Unang butil")
            else -> devotion?.destination(page, language) ?: language.pick("Next", "Susunod")
        }
    }
}

private enum class FocusSheet { ROUTINE, PRAYER }
private enum class Reflection { SCENE, SILENCE }

/** A routine owns its place. The timer and reflection reuse the reader without its standalone bookmark. */
@Composable
internal fun RoutineFocus(
    actions: Actions, view: RoutineView, position: RoutinePosition,
    onMove: (step: Int, page: Int) -> Unit, onPause: () -> Unit, onFinish: () -> Unit,
) {
    val model = actions.model
    val step = position.step
    val item = view.items[step]
    val index = position.page
    val reading = remember(item) { RoutineReading(item) }
    val pages = reading.pages
    val current = pages[index]
    val cue = current.first()
    var sheet by remember(step) { mutableStateOf<FocusSheet?>(null) }
    var editing by remember { mutableStateOf(false) }
    var reflection by remember(step, index) { mutableStateOf<Reflection?>(null) }
    var handsFree by remember(step) { mutableStateOf(false) }
    var jump by remember(step) { mutableIntStateOf(0) }
    val page = reading.page(index, handsFree)
    val choose = { sheet = FocusSheet.PRAYER }
    val haptics = LocalHapticFeedback.current
    val session = (model.stack.lastOrNull() as? Page.Praying)?.session
    val visible = session != null && session.view === view && session.phase == RoutinePhase.FOCUS

    fun go(target: Int) {
        if (!visible || target == index || target !in pages.indices) return
        val prefs = model.settings.value
        val vibrate = if (item.id == "chaplet") prefs.chaplet.vibrate else prefs.rosary.vibrate
        if (item.isBeadDevotion && vibrate) {
            when {
                target == index + 1 && cue.bead == 10 && page != DevotionPage.TIMED ->
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                pages[target].first().bead > 0 -> haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            }
        }
        onMove(step, target)
    }

    fun back() {
        when (reflection) {
            Reflection.SILENCE -> reflection = Reflection.SCENE
            Reflection.SCENE -> reflection = null
            null -> model.back()
        }
    }

    BackHandler(enabled = visible && reflection != null, onBack = ::back)
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        val subject = when {
            page == DevotionPage.TIMED -> view.routine.title(item.language)
            reading.litany || item.id == "chaplet" && cue.decade > 0 -> item.title
            cue.mystery != null && cue.text != cue.mystery -> cue.mystery.orEmpty()
            else -> view.routine.title(item.language)
        }
        Header(subject, ::back) {
            ReadingOptionsButton(model, visibility = { editing = it }, passage = current,
                litany = reading.litany, distance = item.id == "chaplet" && cue.bead > 0 && page != DevotionPage.TIMED) {
                if (item.isBeadDevotion) Box(Modifier.padding(horizontal = Space.edge, vertical = Space.small)) {
                    SettingSwitch(words("Hands-free decades", "Kusang paglipat ng butil"), handsFree,
                        words("Start the timer at a bead. It stops after each decade.",
                            "Simulan ang timer sa isang butil. Hihinto ito sa bawat dekada.")) { handsFree = it }
                }
            }
            RoundAction(R.drawable.ic_list, words("Routine contents", "Mga dasal sa debosyon"), false) {
                sheet = FocusSheet.ROUTINE
            }
        }

        when {
            page == DevotionPage.TIMED -> key(step, jump, cue.decade) {
                RoutineHandsFree(model, reading, index, covered = !visible || sheet != null || editing,
                    previous = { go(index - 1) }, next = { go(index + 1) }, choose = choose)
            }
            reflection != null -> MysteryIntro(item, cue, onPrevious = ::back, onBegin = { go(index + 1) },
                silent = reflection == Reflection.SILENCE,
                setSilent = { reflection = if (it) Reflection.SILENCE else Reflection.SCENE })
            else -> ManualFocus(view, reading, position, page == DevotionPage.MYSTERY,
                jump = ::go, choose = choose, reflect = { reflection = Reflection.SCENE },
                move = onMove, pause = onPause, finish = onFinish)
        }
    }

    when (sheet) {
        FocusSheet.ROUTINE -> RoutineContents(view, position, reading,
            dismiss = { sheet = null }, choose = choose, move = { destination ->
                sheet = null
                onMove(destination, 0)
            })
        FocusSheet.PRAYER -> PrayerIndex(pages, index, item, close = { sheet = null }, jump = { target ->
            if (target != index) {
                jump++
                go(target)
            }
        }, rows = reading.book?.indexRows(item, emptyList(), emptySet()))
        null -> Unit
    }
}

@Composable
private fun RoutineHandsFree(
    model: PrayerModel, reading: RoutineReading, index: Int, covered: Boolean,
    previous: () -> Unit, next: () -> Unit, choose: () -> Unit,
) {
    val prefs by model.settings.collectAsStateWithLifecycle()
    val chaplet = reading.item.id == "chaplet"
    val options = if (chaplet) prefs.chaplet else prefs.rosary
    val audio = model.playback.state.collectAsStateWithLifecycle()
    val playing by remember(audio) { derivedStateOf { audio.value.playing } }
    fun update(value: DevotionOptions) {
        model.update(if (chaplet) prefs.copy(chaplet = value) else prefs.copy(rosary = value))
    }
    HandsFreeReader(reading.item, requireNotNull(reading.devotion), index, options, ::update, linkedDay = null,
        covered = covered || playing || model.pendingLink != null || model.proposal != null,
        previous = previous, next = next, choose = choose)
}

@Composable
private fun ColumnScope.ManualFocus(
    view: RoutineView, reading: RoutineReading, position: RoutinePosition, mystery: Boolean,
    jump: (Int) -> Unit, choose: () -> Unit, reflect: () -> Unit, move: (Int, Int) -> Unit,
    pause: () -> Unit, finish: () -> Unit,
) {
    val item = reading.item
    val step = position.step
    val index = position.page
    val next = view.items.getOrNull(step + 1)
    val pages = reading.pages
    val cue = pages[index].first()
    val lastPage = index == pages.lastIndex
    val leaf = key(step) { rememberLeaf(item, index, reading.turn(index)) }
    val frame = FocusFrame(reading, step, leaf)
    val more = readMoreAction(leaf.scroll, leaf.lines)

    if (reading.litany) LitanyMeter(item, index, pages.size, choose)
    // Only the passage turns. Keep the header, bead strand and actions mounted.
    MotionContent(frame, Modifier.fillMaxWidth().weight(1f).clipToBounds(),
        // Keep one litany mounted while its measured list slides between invocations.
        contentKey = { it.step to if (it.reading.litany) 0 else it.reading.turn(it.leaf.index) },
        transitionSpec = {
            val same = targetState.step == initialState.step
            val forward = if (same) targetState.leaf.index > initialState.leaf.index
                else targetState.step > initialState.step
            pageTurn(forward)
        }, label = "routine prayer"
    ) { shown ->
        FocusPage(shown) { if (frame == shown) jump(it) }
    }

    when {
        item.isBeadDevotion && cue.bead > 0 ->
            BeadProgress(cue, item.chapter(cue, index, pages.size), choose)
        mystery -> TextButton(onClick = reflect, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Symbol(R.drawable.ic_book_open, 20.dp)
            Spacer(Modifier.width(Space.small))
            Text(words("Read the reflection", "Basahin ang pagninilay"), style = Type.action,
                textAlign = TextAlign.Center)
        }
        lastPage && next != null -> Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (pages.size == 1) RoutineMeter(step, view.items.size, Modifier.weight(1f).padding(bottom = Space.small))
            TextButton(onClick = pause, enabled = more == null,
                modifier = Modifier.weight(if (pages.size == 1) 1.5f else 1f, fill = false)) {
                if (!compactRows) {
                    Symbol(R.drawable.ic_contemplate, 20.dp)
                    Spacer(Modifier.width(Space.small))
                }
                val label = if (compactRows) words("Silence", "Manahimik")
                    else words("Pause in silence", "Sandaling manahimik")
                Text(label, style = Type.action,
                    textAlign = TextAlign.Center)
            }
        }
        pages.size == 1 -> RoutineMeter(step, view.items.size, Modifier.fillMaxWidth().padding(bottom = Space.row))
        !item.isBeadDevotion && !reading.litany -> GuideMeter(index, pages.size, privateReading = false)
    }

    fun previous() {
        if (index > 0) jump(index - 1)
        else if (step > 0) move(step - 1, view.items[step - 1].routinePages().lastIndex)
    }
    ReaderActions(reading.nextLabel(index, next, compactRows), more,
        previous = if (step > 0 || index > 0) ::previous else null,
        finish = lastPage && next == null, paired = true) {
        when {
            !lastPage -> jump(index + 1)
            next != null -> move(step + 1, 0)
            else -> finish()
        }
    }
}

@Composable
private fun RoutineMeter(step: Int, count: Int, modifier: Modifier) {
    BoxWithConstraints(modifier) {
        val showDots = !enlargedText && maxHeight > 500.dp && maxWidth >= (23 * count + 11).dp
        val label = words("Prayer ${step + 1} of $count", "Dasal ${step + 1} sa $count")
        Column(Modifier.fillMaxWidth().clearAndSetSemantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = label
        }, horizontalAlignment = Alignment.CenterHorizontally) {
            if (showDots) DecadeProgress(step + 1, count)
            PageCaption(if (compactRows) "${step + 1} / $count" else label)
        }
    }
}
