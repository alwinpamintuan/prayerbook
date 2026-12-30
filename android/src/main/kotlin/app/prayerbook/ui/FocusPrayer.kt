package app.prayerbook.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    val label = if (more != null) words("Read more", "Basahin pa") else words("Tap to advance", "Pindutin para umusad")
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(bottom = Space.gap)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = Space.small)) {
            Column(Modifier.padding(horizontal = Space.touch).fillMaxWidth()
                .heightIn(min = Space.touch).press(choose), horizontalAlignment = Alignment.CenterHorizontally) {
                if (!shortPrayerWindow) Row(Modifier.padding(top = Space.edge, bottom = Space.gap),
                    horizontalArrangement = Arrangement.spacedBy(Space.hair)) {
                    for (i in 1..5) Box(Modifier.height(7.dp).width(if (i == cue.decade) 29.dp else 7.dp)
                        .background(if (i <= cue.decade) colors.primary else colors.surfaceContainerHighest, CircleShape))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(cue.mystery.orEmpty(), Modifier.weight(1f, false), color = colors.primary,
                        textAlign = TextAlign.Center, style = Type.action)
                    Symbol(R.drawable.ic_chevron_right, 16.dp, colors.primary)
                }
            }
            Box(Modifier.align(Alignment.CenterEnd)) {
                RoundAction(R.drawable.ic_settings_2, words("Show controls", "Ipakita ang mga kontrol"), action = controls)
            }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().readerLineBounds(leaf.scroll, leaf.lines)) {
            Column(Modifier.fillMaxWidth().verticalScroll(leaf.scroll).heightIn(min = maxHeight)
                .clickable(onClickLabel = label, onClick = advance)
                .padding(horizontal = if (maxWidth < 380.dp || enlargedText) Space.edge else 34.dp)
                .padding(bottom = readerTrailingInset), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (!shortPrayerWindow && !enlargedText) {
                    ReadingFlourish()
                    Spacer(Modifier.height(Space.row))
                }
                Text(cue.title, Modifier.semantics { heading() }, style = Type.hero, textAlign = TextAlign.Center)
                path.groups[index].forEachIndexed { i, phrase ->
                    val reply = phrase.voice == Voice.RESPONSE
                    Spacer(Modifier.height(if (i == 0) Space.section else Space.edge))
                    Text(phrase.text, Modifier.fillMaxWidth().readerTextLine(leaf.lines, i),
                        style = if (reply) Type.focusResponse else Type.focusPrayer,
                        onTextLayout = { leaf.lines.measure(i, it) },
                        color = if (reply) colors.primary else colors.onSurface)
                }
            }
        }
        BeadProgress(cue, item.chapter(cue, index, path.steps.size), beads)
        Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(top = Space.small),
            verticalAlignment = Alignment.CenterVertically) {
            RoundAction(R.drawable.ic_arrow_left, words("Previous bead", "Nakaraang butil"), false,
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
