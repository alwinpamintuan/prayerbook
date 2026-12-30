package app.prayerbook.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Cue
import java.time.LocalDate

@Composable
fun Reader(actions: Actions, page: Page.Reader, stars: Set<String>, shelves: List<Shelf>) {
    val item = page.item
    if (item.id.startsWith("rosary-")) {
        RosaryFlow(actions, page, stars, shelves)
        return
    }
    if (item.guide?.privateReading == true) {
        // Even transient scroll positions and the step index stay out of Activity saved state.
        CompositionLocalProvider(LocalSaveableStateRegistry provides null) {
            ReadingFlow(actions, item, stars, shelves)
        }
    } else if (item.canPrayMercyJourney) {
        MercyJourney(actions, item, stars, shelves)
    } else ReadingFlow(actions, item, stars, shelves)
}

private data class Ending(val item: Item, val markedDay: Boolean = false)

@Composable
private fun ReadingFlow(actions: Actions, item: Item, stars: Set<String>, shelves: List<Shelf>) {
    val model = actions.model
    val book = remember(item) { item.bookLayout() }
    var ending by remember(item) { mutableStateOf<Ending?>(null) }
    MotionContent(ending, Modifier.fillMaxSize(),
        transitionSpec = { transportChange() }, label = "prayer completion"
    ) { end ->
        when {
            end != null && book?.style == BookStyle.ANGELUS -> AmenFlow(
                end.item.title, null, onReopen = {
                    model.reading.mark(item, book.pages.lastIndex)
                    ending = null
                }, onDone = model::back)
            end != null -> ReaderCompletion(actions, end.item, shelves,
                onUndo = if (end.markedDay) ({ ending = null }) else null,
                repeatPrayer = {
                    if (book == null || book.pages.size > 1) model.reading.mark(item, 0)
                    ending = null
                })
            book != null -> BookReader(actions, item, book, stars, shelves) { ending = Ending(item, it) }
            item.isBeadDevotion -> DevotionReader(actions, item, stars, shelves, onFinish = { ending = Ending(item) })
            else -> ReaderContent(actions, item, stars, shelves) { marked ->
                if (marked || item.guide?.privateReading == true || item.part?.series == Series.STATIONS)
                    ending = Ending(item, marked)
                else model.back()
            }
        }
    }
}

@Composable
private fun ReaderContent(
    actions: Actions, item: Item, stars: Set<String>, shelves: List<Shelf>,
    finish: (Boolean) -> Unit
) {
    val model = actions.model
    val part = item.part
    val seriesMedia = part != null && (item.media != null || item.youtube != null)
    val audioText = item.media != null && item.cues.isNotEmpty()
    val groups = remember(item) { item.readingPages() }
    if (groups.isEmpty()) {
        Header(item.title, model::back)
        return
    }
    val session = rememberReadingSession(model, item, groups.size)
    val index = session.index
    var chooser by remember { mutableStateOf(false) }
    var relatedPrayer by remember(item) { mutableStateOf<Item?>(null) }
    val multiple = groups.size > 1
    val station = part?.takeIf { it.series == Series.STATIONS }
    val day = part?.takeUnless { it.series == Series.STATIONS }
    val privateReading = item.guide?.privateReading == true
    val structured = item.hasGuidePages
    val completed = day?.key in model.prayed
    val recording = item.takeIf { !privateReading && audioText }

    fun go(position: Int) = session.go(position)

    val scroll = key(item, index) { rememberScrollState() }
    val turns = remember(groups) { pageKeys(groups) }
    val collection = item.shrineTitle ?: when {
        day != null && day.series.fromStudio -> day.series.title(item.language)
        multiple && !structured -> item.title
        else -> item.subtitle
    }
    val settings by model.settings.collectAsStateWithLifecycle()
    val followUp = remember(item, shelves, settings.seasonal) {
        item.followUp(shelves, LocalDate.now(), settings.seasonal)
    }
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(collection, model::back) {
            if (!privateReading) Favorite(item, stars, model)
            ReadingOptionsButton(model, passage = groups[index])
            if (multiple) {
                RoundAction(R.drawable.ic_list, item.navigationTitle(), false) { chooser = true }
            }
        }
        if (privateReading) GuideMeter(index, groups.size, privateReading = true)
        MotionContent(
            targetState = ReadingFrame(item, index, turns[index], scroll),
            contentKey = { it.item.id to it.key },
            transitionSpec = { pageTurn(if (targetState.item.id == initialState.item.id) targetState.index > initialState.index
                else (targetState.item.part?.number ?: 0) > (initialState.item.part?.number ?: 0)) },
            modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds(),
            label = "prayer page"
        ) { frame ->
            ReadingColumn(frame.scroll, multiple) { compact ->
                val pages = remember(frame.item) { frame.item.readingPages() }
                ReaderPage(frame.item, pages[frame.index], frame.index, pages.size, compact)
                if (seriesMedia && recording == null) {
                    val external = item.youtube != null
                    Primary(if (external) words("Open in YouTube", "Buksan sa YouTube")
                        else words("Play recording", "I-play ang rekording"),
                        if (external) R.drawable.ic_external_link else R.drawable.ic_play,
                        Modifier.padding(top = Space.edge)) { actions.play(item) }
                }
                if (followUp != null && item.offerFollowUp(frame.index, groups.size)) {
                    RelatedPrayer(followUp) {
                        if (privateReading && followUp.id == "contrition") relatedPrayer = followUp
                        else actions.open(followUp)
                    }
                }
                if (frame.index == groups.lastIndex && day != null && completed) {
                    UndoDayMark { if (day.key in model.prayed) model.reading.toggle(day) }
                }
            }
        }

        if (!privateReading) ReaderListening(actions, recording)
        val more = readMoreAction(scroll)
        if (station != null) {
            StationControls(actions, item, seriesEdition(model, item, station.series, shelves), more,
                onFinish = { session.finish(finish) },
                previousPage = if (index > 0) ({ go(index - 1) }) else null,
                nextPage = if (index < groups.lastIndex) ({ go(index + 1) }) else null)
            return@Column
        }
        val last = index == groups.lastIndex
        if (multiple && structured && !privateReading) GuideMeter(index, groups.size, privateReading = false)
        val label = when {
            !last -> words("Next", "Susunod")
            day != null && !completed -> words("Mark as prayed", "Naidasal ko na")
            else -> words("Finish", "Tapos")
        }
        ReaderActions(label, more, previous = if (index > 0) ({ go(index - 1) }) else null, finish = last, paired = multiple) {
            if (last) session.finish(finish) else go(index + 1)
        }
    }
    if (chooser) PrayerIndex(groups, index, item, close = { chooser = false }, jump = ::go)
    relatedPrayer?.let { prayer -> PrivateCompanion(prayer) { relatedPrayer = null } }
}

internal val Cue.beadCount get() = when {
    bead == 0 -> 0
    decade == 0 -> 3
    else -> 10
}

private data class ReadingFrame(val item: Item, val index: Int, val key: Int, val scroll: ScrollState)

/** Only identical, consecutive beads in the same decade share an animation identity. */
internal fun pageKeys(groups: List<List<Cue>>): List<Int> {
    var start = 0
    return groups.mapIndexed { index, current ->
        val bead = current.firstOrNull()?.bead ?: 0
        val previous = groups.getOrNull(index - 1)
        if (bead <= 1 || previous == null || previous.size != current.size ||
            previous.first().bead != bead - 1 ||
            current.indices.any { i -> previous[i].copy(bead = current[i].bead) != current[i] }) {
            start = index
        }
        start
    }
}

/** The top of each guided page stays fixed as its text changes. Give a short standalone
 * reading a little headroom while long passages keep the full viewport. */
@Composable
internal fun ReadingColumn(
    scroll: ScrollState,
    guided: Boolean,
    content: @Composable ColumnScope.(compact: Boolean) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // On a short phone use the ornament's space for the response before paging the text.
        val compact = maxHeight < 510.dp || enlargedText
        val top = if (!guided || maxHeight < 550.dp || compact) Space.row else 40.dp
        Column(
            Modifier.fillMaxWidth().verticalScroll(scroll).heightIn(min = maxHeight)
                .padding(start = Space.edge, end = Space.edge, top = top, bottom = readerTrailingInset),
            verticalArrangement = if (guided) Arrangement.Top else Arrangement.aligned(BiasAlignment.Vertical(-.48f))
        ) {
            content(compact)
        }
    }
}
