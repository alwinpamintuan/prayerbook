package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Cue

internal fun Item.beadTitle(cue: Cue): String = if (id == "chaplet" && cue.bead > 0)
    language.pick("On the small beads", "Sa maliliit na butil") else cue.title

/** The full prayer, including its response, stays above the strand and the thumb controls. */
@Composable
internal fun GuidedPrayerPage(
    actions: Actions, item: Item, path: DevotionPath, index: Int, shelves: List<Shelf>,
    previous: () -> Unit, next: () -> Unit, finish: () -> Unit, choose: () -> Unit,
    linkedDay: Int? = null, introduceTimer: Boolean = false,
    previousPart: (() -> Unit)? = null, nextLabel: String? = null,
) {
    val cue = path.steps[index]
    val firstBeadNext = cue.decade > 0 && path.steps.getOrNull(index + 1)?.bead == 1
    val last = index == path.steps.lastIndex
    val chapter = item.chapter(cue, index, path.steps.size)
    val recording = remember(item, shelves, cue.id) {
        if (cue.id == "hail-mary-lead") shelves.asSequence().flatMap { it.items }
            .find { it.id == "hail-mary" && it.language == item.language && it.guided }
        else null
    }
    val leaf = rememberLeaf(item, index, path.motionKey(index, DevotionPage.PRAYER))
    val verses = path.groups[index]
    val spoken = spokenCue(actions, recording, verses)
    Column(Modifier.fillMaxSize()) {
        MotionContent(leaf, Modifier.weight(1f).fillMaxWidth().clipToBounds().readingEntrance(),
            contentKey = { path.motionKey(it.index, DevotionPage.PRAYER) },
            transitionSpec = { pageTurn(targetState.index > initialState.index) }, label = "prayer text"
        ) { shown ->
            GuidedText(item, path, shown, linkedDay, if (shown.index == index) spoken else -1, introduceTimer)
        }
        ReaderListening(actions, recording, inlineStep = index)
        if (cue.bead > 0) BeadProgress(cue, chapter, choose)
        if (firstBeadNext && !introduceTimer && linkedDay == null && !enlargedText) {
            Row(Modifier.fillMaxWidth().padding(vertical = Space.row),
                horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically) {
                val ink = MaterialTheme.colorScheme.primary
                Symbol(R.drawable.ic_cross, 18.dp, ink)
                Text(item.decadeName(cue, generic = true), style = Type.label, color = ink)
            }
        }
        val label = when {
            last -> nextLabel ?: words("Finish", "Tapos")
            cue.bead in 1 until cue.beadCount -> words("Next bead", "Susunod na butil")
            firstBeadNext ->
                if (item.id == "chaplet") words("First bead", "Unang butil")
                else words("First Hail Mary", "Unang Aba Ginoong Maria")
            else -> path.destination(index, item.language) ?: words("Next", "Susunod")
        }
        ReaderActions(label, readMoreAction(leaf.scroll, leaf.lines), if (index > 0) previous else previousPart,
            finish = last && nextLabel == null, paired = true, advance = if (last) finish else next)
    }
}

@Composable
private fun GuidedText(
    item: Item, path: DevotionPath, leaf: Leaf, linkedDay: Int?, spoken: Int, introduceTimer: Boolean
) {
    val (index, scroll, lines) = leaf
    val cue = path.steps[index]
    val chapter = item.chapter(cue, index, path.steps.size)
    val verses = path.groups[index]
    val firstBeadNext = cue.decade > 0 && path.steps.getOrNull(index + 1)?.bead == 1
    val mercyBead = item.id == "chaplet" && cue.bead > 0
    val closing = path.closingCount(index)
    val name = item.beadTitle(cue) + if (closing == null) "" else
        item.language.pick(" · $closing of 3", " · $closing sa 3")
    BoxWithConstraints(Modifier.fillMaxSize().readerLineBounds(scroll, lines)) {
        val compact = maxHeight < 510.dp || enlargedText
        val singleHeading = enlargedText && linkedDay == null
        Column(Modifier.fillMaxWidth().verticalScroll(scroll).padding(horizontal = Space.edge)
            .padding(bottom = readerTrailingInset)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (singleHeading) {
                    // The strand and mode sheet retain the full position, even at 200% type.
                    Spacer(Modifier.height(Space.hair))
                } else if (cue.decade > 0) {
                    if (compact) Spacer(Modifier.height(Space.hair)) else DecadeProgress(cue.decade)
                    ChapterText(item, cue, compact, linkedDay)
                } else {
                    Text(item.dayContext(linkedDay, chapter.orEmpty()),
                        Modifier.padding(top = if (compact) Space.hair else Space.row), style = Type.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    Text(item.title, Modifier.padding(top = Space.hair), style = if (compact) Type.strong else Type.section,
                        textAlign = TextAlign.Center)
                }
                if (!compact) Icon(painterResource(R.drawable.reader_flourish), null,
                    Modifier.padding(top = Space.gap).size(124.dp, 30.dp),
                    tint = MaterialTheme.colorScheme.primary)
                Text(name, Modifier.padding(top = if (compact) Space.small else 28.dp).semantics {
                    heading()
                    if (singleHeading && cue.bead == 0) stateDescription = cue.mystery ?: chapter.orEmpty()
                    if (closing != null) liveRegion = LiveRegionMode.Polite
                }, style = if (compact || mercyBead || closing != null) Type.compactHero else Type.hero,
                    textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(if (compact) Space.small else Space.section))
            PrayerVerses(item, verses, if (compact) Space.gap else Space.edge, compact, lines, spoken)
            if (firstBeadNext && introduceTimer) {
                Text(words("Start the silent timer on the first bead. It stops after ten.",
                    "Simulan ang tahimik na timer sa unang butil. Hihinto ito pagkaraan ng sampung butil."),
                    Modifier.padding(top = Space.section).fillMaxWidth(), style = Type.detail,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
    }
}
