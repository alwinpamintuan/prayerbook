package app.prayerbook.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Voice

internal data class Leaf(
    val index: Int, val scroll: ScrollState, val lines: ReaderLines,
)

@Composable
internal fun rememberLeaf(item: Item, index: Int, lineKey: Any = index): Leaf {
    val scroll = key(item.id, index) { rememberScrollState() }
    val lines = remember(item, lineKey) { ReaderLines() }
    return Leaf(index, scroll, lines)
}

/** Each outgoing leaf retains its own edition, text and scroll position. The footer never turns. */
internal data class BookFrame(val item: Item, val layout: BookLayout, val leaf: Leaf) {
    val position get() = item.part?.number ?: leaf.index
    val page get() = layout.pages[leaf.index]
}

@Composable
internal fun BookReader(
    actions: Actions, item: Item, book: BookLayout, stars: Set<String>, shelves: List<Shelf>, finish: (Boolean) -> Unit,
) {
    val model = actions.model
    val history = model.reading
    val style = book.style
    val privateReading = item.guide?.privateReading == true
    val part = item.part
    val multiple = book.pages.size > 1
    val series = if (part == null) emptyList() else seriesEdition(model, item, part.series, shelves)
    val contents = !privateReading && (multiple || series.size > 1)
    val session = rememberReadingSession(model, item, book.pages.size)
    val index = session.index
    val litany = style == BookStyle.LITANY && !privateReading
    if (litany) InvocationChoice(model, item, index, book.pages.size, session::go)
    var choosing by remember(item) { mutableStateOf(false) }
    val prefs by model.settings.collectAsStateWithLifecycle()
    val responsive = style == BookStyle.FAMILIAR && item.cues.any { it.voice == Voice.RESPONSE }
    val quiet = responsive && !prefs.groupReading
    val role = if (style == BookStyle.ANGELUS) rememberSaveable(item.id) {
        mutableStateOf(if (prefs.groupReading) AngelusRole.TOGETHER else AngelusRole.PERSONAL)
    } else null
    // A translated verse keeps the same role, but its line breaks and scroll offsets differ.
    val leaf = key(item.language, role?.value) { rememberLeaf(item, index, index to quiet) }
    val recording = item.takeIf { it.guided && !privateReading }
    val spoken = spokenCue(actions, recording, book.pages[index])
    val header = when {
        style == BookStyle.FAMILIAR -> item.subtitle
        part != null -> part.series.title(item.language)
        else -> item.title
    }

    fun go(position: Int) = session.go(position)

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(header, model::back) {
            if (!contents && !privateReading) Favorite(item, stars, model)
            key(item.language) {
                ReadingOptionsButton(model, passage = book.pages[index], responsive = responsive,
                    litany = style == BookStyle.LITANY) {
                    if (litany || style == BookStyle.ANGELUS) LitanyLanguage(model, item, index)
                }
            }
            if (contents) RoundAction(R.drawable.ic_list, item.navigationTitle(), false) { choosing = true }
        }
        if (style == BookStyle.STATION) StationPosition(item)
        val passage = Modifier.weight(1f).fillMaxWidth().clipToBounds()
        if (style == BookStyle.LITANY) {
            LitanyMeter(item, index, book.pages.size, if (contents && part == null) ({ choosing = true }) else null)
            Box(passage) { LitanyPage(BookFrame(item, book, leaf), ::go) }
        } else MotionContent(BookFrame(item, book, leaf), passage,
            contentKey = { it.item.id to it.leaf.index },
            transitionSpec = {
                val forward = targetState.position > initialState.position
                if (style == BookStyle.EXAMINATION) transportChange() else pageTurn(forward)
            }, label = "prayer text"
        ) { frame ->
            BookPage(frame, model.prayed, quiet, spoken, role?.value) {
                val day = frame.item.part
                if (day != null && day.key in model.prayed && model.stack.lastOrNull() == Page.Reader(frame.item))
                    history.toggle(day)
            }
        }
        if (privateReading) PrivateProgress(index, book.pages.size)
        if (!privateReading) ReaderListening(actions, recording)
        if (role != null) AngelusSelector(role.value) { role.value = it }
        val more = readMoreAction(leaf.scroll, leaf.lines)
        if (part?.series == Series.STATIONS) {
            StationControls(actions, item, series, more, onFinish = { session.finish(finish) })
        } else {
            val last = index == book.pages.lastIndex
            ReaderActions(book.nextTitle(item, index, model.prayed), more,
                previous = if (index > 0) ({ go(index - 1) }) else null, paired = multiple,
                finish = last
            ) {
                if (last) session.finish(finish) else go(index + 1)
            }
        }
    }
    if (choosing) {
        val rows = book.indexRows(item, series, model.prayed)
        PrayerIndex(book.pages, if (part == null) index else series.indexOfFirst { it.id == item.id }.coerceAtLeast(0),
            item, rows = rows, offerBeginning = litany, close = { choosing = false },
            jump = { target ->
                if (part == null) go(target) else series.getOrNull(target)?.let { actions.goToPart(item, it) }
            }, favorite = { Favorite(item, stars, model) })
    }
}

@Composable
private fun BookPage(
    frame: BookFrame, prayed: Set<String>, quiet: Boolean, spoken: Int, role: AngelusRole?, undo: () -> Unit,
) {
    val (item, layout, leaf) = frame
    BoxWithConstraints(Modifier.fillMaxSize().readerLineBounds(leaf.scroll, leaf.lines)) {
        val compact = maxHeight < 540.dp || enlargedText
        val contentHeight = (maxHeight - readerTrailingInset).coerceAtLeast(0.dp)
        val centered = layout.style == BookStyle.FAMILIAR || layout.style == BookStyle.EXAMINATION
        val edge = if (layout.style == BookStyle.ANGELUS && enlargedText) Space.small else Space.edge
        Column(Modifier.fillMaxWidth().verticalScroll(leaf.scroll).heightIn(min = maxHeight)
            .padding(horizontal = edge).padding(bottom = readerTrailingInset),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = if (centered) Arrangement.Center else Arrangement.Top
        ) {
            // Include the top inset in the measured text offsets used for complete-line paging.
            if (layout.style != BookStyle.ANGELUS && layout.style != BookStyle.STATION) Spacer(Modifier.height(Space.gap))
            when (layout.style) {
                BookStyle.FAMILIAR -> FamiliarPage(frame, compact, quiet, spoken)
                BookStyle.ANGELUS -> AngelusPage(frame, compact, requireNotNull(role), contentHeight)
                BookStyle.EXAMINATION -> ExaminationPage(frame, compact)
                BookStyle.STATION -> StationPage(frame, compact)
                BookStyle.NOVENA -> NovenaPage(frame, compact, prayed, undo)
                BookStyle.LITANY -> error("Litany uses a measured invocation list")
            }
        }
    }
}
