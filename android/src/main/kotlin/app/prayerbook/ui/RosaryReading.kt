package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.PrayerMode
import app.prayerbook.design.*
import app.prayerbook.model.Item

/** The page may turn. The strand, focus action and navigation keep their places. */
@Composable
internal fun RosaryReading(
    item: Item, path: DevotionPath, index: Int, mode: PrayerMode,
    back: () -> Unit, modes: () -> Unit, order: () -> Unit, reading: @Composable () -> Unit,
    settings: () -> Unit, reflect: () -> Unit, beads: () -> Unit, focus: (() -> Unit)?,
    previous: () -> Unit, next: () -> Unit, finish: () -> Unit,
) {
    val cue = path.steps[index]
    val repeated = cue.decade > 0 && cue.bead > 0
    val leaf = rememberLeaf(item, index, path.motionKey(index, DevotionPage.PRAYER))
    val last = index == path.steps.lastIndex
    val label = when {
        last -> words("Finish", "Tapusin")
        repeated && cue.bead < 10 -> words("Next bead", "Susunod na butil")
        cue.decade > 0 && path.steps.getOrNull(index + 1)?.bead == 1 ->
            words("First Hail Mary", "Unang Aba Ginoong Maria")
        else -> words("Next", "Susunod")
    }
    Column(Modifier.fillMaxSize().navigationBarsPadding().padding(bottom = Space.gap),
        horizontalAlignment = Alignment.CenterHorizontally) {
        if (repeated) {
            Box(Modifier.statusBarsPadding()) { GuidedHeader(cue, back, reflect, settings, reading) }
        } else Header(words("Holy Rosary", "Santo Rosaryo"), back) {
            reading()
            RoundAction(R.drawable.ic_list, item.navigationTitle(), false, action = order)
        }
        MotionContent(leaf, Modifier.weight(1f).fillMaxWidth().clipToBounds(),
            contentKey = { path.motionKey(it.index, DevotionPage.PRAYER) },
            transitionSpec = { pageTurn(targetState.index > initialState.index) }, label = "Rosary page"
        ) { shown ->
            val current = path.steps[shown.index]
            BoxWithConstraints(Modifier.fillMaxSize().readerLineBounds(shown.scroll, shown.lines)) {
                val compact = enlargedText || maxHeight < 430.dp
                Column(Modifier.fillMaxWidth().verticalScroll(shown.scroll).heightIn(min = maxHeight)
                    .padding(horizontal = if (compact) Space.edge else 30.dp).padding(bottom = readerTrailingInset),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    if (current.bead == 0 || current.decade == 0) {
                        Text(current.mystery ?: item.chapter(current, shown.index, path.steps.size).orEmpty(),
                            style = Type.action, color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center)
                    }
                    if (!compact) Icon(painterResource(R.drawable.reader_flourish), null,
                        Modifier.padding(vertical = Space.gap).size(90.dp, 22.dp),
                        tint = MaterialTheme.colorScheme.primary)
                    Text(current.title, Modifier.semantics { heading() }, textAlign = TextAlign.Center,
                        style = if (compact) Type.compactHero else Type.hero)
                    RosaryBadge(mode, modes)
                    Spacer(Modifier.height(Space.small))
                    PrayerVerses(item, path.groups[shown.index], Space.row, compact, shown.lines, showRoles = false)
                }
            }
        }
        if (focus != null && !enlargedText) SectionAction(words("Focus", "Tumutok"), R.drawable.ic_focus, focus)
        if (cue.bead > 0) BeadProgress(cue, null, if (repeated) beads else order)
        if (index == 0 && !enlargedText) {
            GuideHint(when (mode) {
                PrayerMode.GUIDED -> words("Turn each page at your own pace.", "Magbasa sa sarili mong bilis.")
                PrayerMode.CONTEMPLATIVE -> words("Use your beads for each decade.", "Gamitin ang rosaryo sa bawat dekada.")
                PrayerMode.HANDS_FREE -> words("Tap Play for the ten Hail Marys in each decade.",
                    "Teksto lang. Sundan ang gabay sa sampung Aba Ginoong Maria sa bawat dekada.")
            })
            Spacer(Modifier.height(Space.row))
        }
        ReaderActions(label, readMoreAction(leaf.scroll, leaf.lines), if (index > 0) previous else null,
            finish = last, paired = true, advance = if (last) finish else next)
    }
}
