package app.prayerbook.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Item
import prayerbook.core.Voice

/** Repeated Hail Marys share a stationary page. Only the bead and its announcement change. */
@Composable
internal fun FocusPrayer(
    item: Item, path: DevotionPath, index: Int, previous: () -> Unit, next: () -> Unit,
    choose: () -> Unit, beads: () -> Unit, controls: () -> Unit,
) {
    val cue = path.steps[index]
    val colors = MaterialTheme.colorScheme
    val leaf = rememberLeaf(item, index, path.motionKey(index, DevotionPage.PRAYER))
    val more = readMoreAction(leaf.scroll, leaf.lines)
    val advance = more ?: next
    val label = when {
        more != null -> words("Read more", "Basahin pa")
        enlargedText -> words("Next", "Susunod")
        else -> words("Tap to advance", "Pindutin para umusad")
    }
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(bottom = Space.gap)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = Space.small)) {
            val title = if (enlargedText) item.language.mysteryTitle(cue.decade) else cue.mystery.orEmpty()
            val chapter = if (enlargedText) cue.mystery.orEmpty() else item.decadeName(cue)
            Column(Modifier.padding(horizontal = Space.touch).fillMaxWidth()
                .heightIn(min = Space.touch).semantics { stateDescription = chapter }.press(choose),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                if (!shortPrayerWindow && !enlargedText) DecadeProgress(cue.decade)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, Modifier.weight(1f, false), color = colors.primary,
                        textAlign = TextAlign.Center, style = Type.action)
                    Symbol(R.drawable.ic_chevron_right, 16.dp, colors.primary)
                }
            }
            Box(Modifier.align(Alignment.CenterEnd)) {
                RoundAction(R.drawable.ic_x, words("Show controls", "Ipakita ang mga kontrol"), action = controls)
            }
        }
        MotionContent(leaf, Modifier.weight(1f).fillMaxWidth().clipToBounds()
            .clickable(onClickLabel = label, onClick = advance),
            contentKey = { path.motionKey(it.index, DevotionPage.PRAYER) },
            transitionSpec = { pageTurn(targetState.index > initialState.index) }, label = "focus prayer"
        ) { shown -> FocusText(path, shown) }
        if (cue.bead > 0) {
            BeadProgress(cue, item.chapter(cue, index, path.steps.size), beads)
        } else if (!enlargedText && !shortPrayerWindow && index < path.steps.lastIndex) {
            val following = path.steps[index + 1]
            val nextPrayer = if (following.text == following.mystery) following.text else following.title
            Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge, vertical = Space.small),
                horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically) {
                Symbol(R.drawable.ic_cross, 18.dp, colors.primary)
                Text(words("Next · $nextPrayer", "Susunod · $nextPrayer"), style = Type.label,
                    color = colors.primary, textAlign = TextAlign.Center)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(top = Space.small),
            verticalAlignment = Alignment.CenterVertically) {
            val back = if (cue.bead > 1) words("Previous bead", "Nakaraang butil") else words("Previous", "Nakaraan")
            RoundAction(R.drawable.ic_arrow_left, back, false,
                size = 54.dp, action = previous)
            TextButton(onClick = advance, modifier = Modifier.weight(1f)) {
                Text(label, color = colors.onSurfaceVariant, style = Type.label, textAlign = TextAlign.Center)
            }
            FilledTonalIconButton(onClick = advance, modifier = Modifier.size(54.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer)) {
                Symbol(R.drawable.ic_arrow_right, label = if (more == null) words("Next", "Susunod") else label)
            }
        }
    }
}

@Composable
private fun FocusText(path: DevotionPath, leaf: Leaf) {
    val colors = MaterialTheme.colorScheme
    val large = enlargedText
    BoxWithConstraints(Modifier.fillMaxSize().readerLineBounds(leaf.scroll, leaf.lines)) {
        Column(Modifier.fillMaxWidth().verticalScroll(leaf.scroll).heightIn(min = maxHeight)
            .padding(horizontal = if (maxWidth < 380.dp || large) Space.edge else 34.dp)
            .padding(bottom = readerTrailingInset), verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally) {
            if (!shortPrayerWindow && !large) {
                ReadingFlourish()
                Spacer(Modifier.height(Space.row))
            }
            Text(path.steps[leaf.index].title, Modifier.semantics { heading() },
                style = if (large) Type.compactHero else Type.hero, textAlign = TextAlign.Center)
            path.groups[leaf.index].forEachIndexed { i, phrase ->
                val reply = phrase.voice == Voice.RESPONSE
                Spacer(Modifier.height(if (large) Space.gap else if (i == 0) Space.section else Space.edge))
                Text(phrase.text, Modifier.fillMaxWidth().readerTextLine(leaf.lines, i),
                    style = if (reply) Type.focusResponse else Type.focusPrayer,
                    onTextLayout = { leaf.lines.measure(i, it) },
                    color = if (reply) colors.primary else colors.onSurface)
            }
        }
    }
}

@Composable
internal fun BeadSheet(path: DevotionPath, index: Int, item: Item, dismiss: () -> Unit, jump: (Int) -> Unit) {
    OptionsSheet(onDismissRequest = dismiss) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = Space.gap).padding(bottom = Space.section)) {
            Section(words("Choose a bead", "Pumili ng butil"))
            BeadSelector(path.smallBeads(index), path.steps, item, index) {
                jump(it)
                dismiss()
            }
        }
    }
}
