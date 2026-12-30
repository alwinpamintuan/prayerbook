package app.prayerbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.prayerbook.R
import app.prayerbook.data.DevotionOptions
import app.prayerbook.data.PrayerMode
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.BookletSection

private enum class DevotionSheet { MODES, PRAYERS, READING, BEADS, PLAYBACK, SPEED, SOUND }

/** The booklet owns both position and navigation. Never save a standalone Rosary from here. */
internal class RosaryBook(
    val session: BookletSession, val section: BookletSection, val index: Int,
    val part: Pair<Int, Int>, val canTranslate: Boolean, val previousPart: (() -> Unit)?, val nextLabel: String?,
    val covered: Boolean, val contents: () -> Unit, val move: (Int) -> Unit,
)

/** The same position backs all three reading modes. A Chaplet prayed as part of a
 * novena has its own position so it cannot move a standalone Chaplet bookmark. */
@Composable
internal fun DevotionReader(
    actions: Actions, item: Item, stars: Set<String>, shelves: List<Shelf>,
    linkedDay: Item? = null, active: Boolean = true, onFinish: (() -> Unit)? = null, onBack: (() -> Unit)? = null,
    book: RosaryBook? = null,
) {
    val model = actions.model
    val reading = model.reading
    val prefs by model.settings.collectAsStateWithLifecycle()
    val chaplet = item.id == "chaplet"
    val options = when {
        chaplet -> prefs.chaplet
        book != null -> prefs.rosary.copy(mode = book.session.rosaryMode)
        else -> prefs.rosary
    }
    val standalone = !chaplet && book == null
    val path = remember(item, book?.section) { DevotionPath(book?.section?.pages ?: item.readingPages()) }
    val steps = path.steps
    var savedIndex by remember(item, linkedDay) {
        val mark = when {
            book != null -> book.index
            linkedDay != null -> reading.mercyIndex(linkedDay) ?: 0
            else -> reading.index(item)
        }
        mutableIntStateOf(mark.coerceIn(steps.indices))
    }
    val index = book?.index ?: savedIndex
    var sheet by remember { mutableStateOf<DevotionSheet?>(null) }
    var silentAt by rememberSaveable { mutableIntStateOf(-1) }
    var reflectAt by rememberSaveable { mutableIntStateOf(-1) }
    var intermission by remember { mutableIntStateOf(-1) }
    val silent = silentAt == index
    var reveal by remember { mutableStateOf<Int?>(null) }
    var jump by remember { mutableIntStateOf(0) }
    val cue = steps[index]
    var focus by rememberSaveable(item.id, options.focus) { mutableStateOf(standalone && options.focus) }
    var view by rememberSaveable(item.id, options.mode) {
        val resumeText = book != null && cue.decade > 0 && cue.text != cue.mystery
        mutableStateOf(if (resumeText) DecadeView.TEXT else DecadeView.ORDER)
    }
    val summaryMode = !chaplet && options.mode == PrayerMode.CONTEMPLATIVE && cue.decade > 0
    val timedRead = standalone && options.mode == PrayerMode.GUIDED && options.timed
    val guidedPhysical = standalone && summaryMode && options.assist && view == DecadeView.TEXT
    val automatic = options.mode == PrayerMode.HANDS_FREE || timedRead || guidedPhysical
    val narrated = !chaplet && automatic && !timedRead
    val page = when {
        reflectAt == index -> DevotionPage.MYSTERY
        summaryMode && !guidedPhysical -> path.contemplativePage(index, view)
        automatic -> path.page(index, PrayerMode.HANDS_FREE, linkedDay != null)
        else -> path.page(index, options.mode, linkedDay != null)
    }
    val expanded = summaryMode && view != DecadeView.ORDER
    val canFocus = path.canFocus(index, page, options.mode)
    val focused = canFocus && focus
    val haptics = LocalHapticFeedback.current
    val top = model.stack.lastOrNull() as? Page.Reader
    val localSession = remember(index) { GuideSession() }
    val visit = top?.takeIf { standalone && it.item == item }
    val visible = active && (book != null || top?.item == (linkedDay ?: item))
    val covered = !visible || book?.covered == true || sheet != null || model.pendingLink != null || model.proposal != null
    val audio = model.playback.state.collectAsStateWithLifecycle()
    val playing by remember(audio) { derivedStateOf { audio.value.playing } }
    if (visible && playing && (page != DevotionPage.PRAYER || focused)) {
        LaunchedEffect(actions.controller) { actions.controller?.pause() }
    }

    fun update(change: (DevotionOptions) -> DevotionOptions) {
        model.updateDevotion(chaplet, change)
    }

    fun go(position: Int) {
        if (!visible || position !in steps.indices || position == index) return
        if (cue.id == "hail-mary-lead") actions.pauseReadingSample()
        val next = steps[position]
        if (visit != null) visit.guideSession = GuideSession()
        if (next.decade != cue.decade) {
            view = if (standalone && next.text == next.mystery) DecadeView.REFLECTION else DecadeView.ORDER
        } else if (guidedPhysical && next.bead == 0) view = DecadeView.ORDER
        if (options.vibrate) {
            val completedTen = (page != DevotionPage.TIMED || narrated) && position == index + 1 && cue.bead == 10
            val completedPage = page == DevotionPage.DECADE && position > index && next.decade != cue.decade
            when {
                completedTen || completedPage ->
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                next.bead > 0 -> haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            }
        }
        silentAt = -1
        reflectAt = -1
        intermission = -1
        reveal = position.takeIf {
            options.mode == PrayerMode.CONTEMPLATIVE && page == DevotionPage.MYSTERY && it == index + 1
        }
        if (book != null) book.move(position)
        else {
            savedIndex = position
            if (linkedDay == null) reading.mark(item, position) else reading.markMercy(linkedDay, position)
        }
    }

    fun finish() {
        if (!visible || index != steps.lastIndex) return
        if (options.vibrate) haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        if (linkedDay == null && book == null) reading.mark(item, null)
        onFinish?.invoke() ?: model.back()
    }

    fun back() {
        when {
            silent -> silentAt = -1
            reflectAt == index -> reflectAt = -1
            focused -> focus = false
            expanded -> view = DecadeView.ORDER
            else -> onBack?.invoke() ?: model.back()
        }
    }
    BackHandler(visible && (silent || focused || expanded || reflectAt == index)) { back() }
    val dayNumber = linkedDay?.part?.number
    val modes = { sheet = DevotionSheet.MODES }
    val choose = { sheet = DevotionSheet.PRAYERS }
    val previous = { go(index - 1) }
    fun forward(from: Int) {
        val move = path.advance(from, standalone || narrated, prefs.guide.mysteryPauseMillis)
        go(move.index)
        if (move.pause) intermission = move.index
    }
    val next = { forward(index) }
    val playback = { sheet = DevotionSheet.PLAYBACK }
    val readingOptions: (Boolean) -> Unit = { sheet = if (it) DevotionSheet.READING else null }
    val language: @Composable () -> Unit = {
        if (book != null) {
            if (book.canTranslate) ReadingLanguage(item.language) { model.update { current -> current.copy(language = it) } }
        } else if (!chaplet) RosaryLanguage(model, item, index)
    }
    val list: @Composable () -> Unit = {
        if (book != null) RoundAction(R.drawable.ic_list, words("Order of prayer", "Pagkakasunod ng dasal"),
            false, action = book.contents)
        else RoundAction(R.drawable.ic_list, item.navigationTitle(), false, action = choose)
    }
    val readingButton: @Composable () -> Unit = {
        ReadingOptionsButton(model, readingOptions, path.groups[index], extra = language)
    }
    when {
        silent -> PrayerSilence(model, mystery = cue.mystery) { silentAt = -1 }
        narrated && page == DevotionPage.TIMED -> key(item, cue.decade) {
            val recording = remember(shelves, item.language) {
                shelves.hailMaryRecording(item.language)
            }
            RosaryGuide(item, recording, path.groups[index], prefs.guide, prefs.musicVolume,
                covered || playing, ::back, settings = playback,
                mystery = { reflectAt = index }, beads = { sheet = DevotionSheet.BEADS },
                previous, next, modes, speed = { sheet = DevotionSheet.SPEED }, sound = { sheet = DevotionSheet.SOUND },
                session = visit?.guideSession ?: localSession, reading = readingButton, physical = guidedPhysical,
                onWait = { wait -> model.update { it.copy(guide = it.guide.copy(waitForResponse = wait)) } })
        }
        page == DevotionPage.MYSTERY -> key(cue.decade) {
            val returning = reflectAt == index || (summaryMode && cue.text != cue.mystery)
            fun pray() {
                reflectAt = -1
                intermission = -1
                if (summaryMode) view = DecadeView.ORDER
                if (!returning) go(path.afterReflection(index))
            }
            if (intermission == index && !covered && !playing) {
                PauseOnInterruption { intermission = -1 }
                MysteryAnnouncement(item, cue, onBack = ::back, onStay = { intermission = -1 },
                    onContinue = ::pray) {
                    readingButton()
                    list()
                }
            } else {
                LaunchedEffect(index) { intermission = -1 }
                RosaryMeditation(item, cue, ::back, onBegin = ::pray,
                    returning = returning, physical = returning && summaryMode && view == DecadeView.REFLECTION,
                    onPause = { silentAt = index }) {
                    readingButton()
                    list()
                }
            }
        }
        page == DevotionPage.DECADE && !chaplet -> {
            RosaryDecade(item, path.groups, index, ::back,
                onPrevious = { go(path.beforeDecade(index) - 1) },
                onNext = { forward(path.afterDecade(index) - 1) },
                onOpen = { view = DecadeView.TEXT; go(path.openRow(index, it)) },
                onReflect = { view = DecadeView.REFLECTION }, onMode = modes,
                bookletPart = book?.part, bookletId = book?.session?.spec?.id,
                onGuide = if (standalone && options.assist) ({ target -> view = DecadeView.TEXT; go(target) }) else null,
                onOrder = if (standalone) choose else null) {
                if (book == null) {
                    readingButton()
                    RoundAction(R.drawable.ic_settings_2, words("Prayer settings", "Mga setting"), action = playback)
                } else list()
            }
        }
        focused -> FocusPrayer(item, path, index, previous, next, choose,
            beads = { sheet = DevotionSheet.BEADS }, controls = { focus = false })
        standalone && page == DevotionPage.PRAYER -> RosaryReading(
            item, path, index, options.mode, ::back, modes, choose, readingButton, playback,
            reflect = { reflectAt = index }, beads = { sheet = DevotionSheet.BEADS },
            focus = if (canFocus) ({ focus = true }) else null, previous = previous, next = next, finish = ::finish,
        )
        else -> Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            DevotionBar(model, item, options.mode, path.groups[index], ::back,
                modes, readingOptions, book?.contents ?: choose,
                focus = if (canFocus) ({ actions.pauseReadingSample(); focus = true }) else null,
                playback = if (standalone || narrated) playback else null,
                language = language)
            // Only the paper turns. Never mount an outgoing set of transport controls.
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (page) {
                    DevotionPage.DECADE -> key(jump, cue.decade) {
                        ContemplativeDecade(item, path.groups, index,
                            onPrevious = { go(path.beforeDecade(index)) },
                            onNext = { go(path.afterDecade(index)) }, reveal = reveal, linkedDay = dayNumber)
                    }
                    DevotionPage.TIMED -> key(jump, cue.decade) {
                        HandsFreeReader(item, path, index, options, ::update, linkedDay = dayNumber,
                            covered = covered || playing, previous = previous, next = next, choose = choose)
                    }
                    DevotionPage.LINKED_END -> LinkedChapletEnd(requireNotNull(linkedDay), item, cue, previous, ::finish)
                    DevotionPage.PRAYER -> GuidedPrayerPage(actions, item, path, index, shelves,
                        previous, next, ::finish, choose, linkedDay = dayNumber,
                        introduceTimer = false,
                        previousPart = book?.previousPart, nextLabel = book?.nextLabel)
                    DevotionPage.MYSTERY -> Unit
                }
            }
        }
    }
    when (sheet) {
        DevotionSheet.PLAYBACK -> RosaryPlaybackSheet(model) { sheet = null }
        DevotionSheet.SPEED, DevotionSheet.SOUND ->
            RosaryQuickSheet(model, speed = sheet == DevotionSheet.SPEED) { sheet = null }
        DevotionSheet.BEADS -> BeadSheet(path, index, item, dismiss = { sheet = null }) { go(it) }
        DevotionSheet.MODES -> if (standalone) {
            RosaryWaysSheet(model, item.rosaryPlace(index)) { sheet = null }
        } else PrayerModePicker(options.mode, item, path, index, dayNumber,
            dismiss = { sheet = null }) { mode, target ->
            if (mode != options.mode || target != index) {
                if (playing) actions.controller?.pause()
                if (target != index) go(target)
                view = DecadeView.ORDER
                reveal = null
                if (mode != options.mode) {
                    if (book != null) book.session.rosaryMode = mode
                    else update { it.copy(mode = mode) }
                }
            }
            sheet = null
        }
        DevotionSheet.PRAYERS -> PrayerIndex(path.groups, index, item, close = { sheet = null },
            restartDecade = if (standalone && cue.decade > 0) path.afterReflection(index, restart = true) else null,
            jump = { target ->
                silentAt = -1
                reflectAt = -1
                intermission = -1
                // Re-selecting the current timed bead must preserve its paused interval.
                if (target != index || page != DevotionPage.TIMED) {
                    go(target)
                    if (!chaplet && options.mode == PrayerMode.CONTEMPLATIVE) {
                        val destination = steps[target]
                        view = if (destination.text == destination.mystery) DecadeView.REFLECTION else DecadeView.TEXT
                    }
                    reveal = target
                    jump++
                }
            }, favorite = { if (book == null) Favorite(item, stars, model) })
        else -> Unit
    }
}
