package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import prayerbook.core.Language

internal enum class AngelusRole(val en: String, val fil: String) {
    PERSONAL("Personal", "Sarili"), TOGETHER("Together", "Sabay"), RESPONSES("Responses", "Mga tugon")
}

/** Keep the role selector beside the fixed reading controls when the verse turns. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AngelusSelector(current: AngelusRole, select: (AngelusRole) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val spacing = if (enlargedText) Space.small else Space.row
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = Space.edge, vertical = spacing)) {
        if (maxWidth / LocalDensity.current.fontScale < 280.dp) {
            var open by rememberSaveable { mutableStateOf(false) }
            FilledTonalButton({ open = true }, Modifier.fillMaxWidth().heightIn(min = Space.touch)) {
                Text(words(current.en, current.fil), style = Type.action)
                Spacer(Modifier.width(Space.small))
                Symbol(R.drawable.ic_chevron_right, 18.dp)
            }
            if (open) OptionsSheet(onDismissRequest = { open = false }) {
                Column(Modifier.navigationBarsPadding().verticalScroll(rememberScrollState()).padding(Space.edge)) {
                    ChoiceGrid(AngelusRole.entries, 140.dp, current, { words(it.en, it.fil) }) {
                        select(it)
                        open = false
                    }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (option in AngelusRole.entries) {
                    val active = current == option
                    ToggleButton(
                        checked = active, onCheckedChange = { select(option) },
                        modifier = Modifier.weight(1f).heightIn(min = Space.touch).semantics {
                            selected = active
                            role = Role.RadioButton
                        },
                        shapes = when (option) {
                            AngelusRole.PERSONAL -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            AngelusRole.TOGETHER -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            AngelusRole.RESPONSES -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        },
                        colors = ToggleButtonDefaults.colors(
                            containerColor = colors.surfaceContainer, contentColor = colors.onSurface,
                            checkedContainerColor = colors.primaryContainer, checkedContentColor = colors.onPrimaryContainer
                        ),
                        contentPadding = PaddingValues(horizontal = Space.hair, vertical = Space.small)
                    ) { Text(words(option.en, option.fil), style = Type.action) }
                }
            }
        }
    }
}

/** Measure the spoken passage before allocating space to the bell. It should never
 * turn a complete verse into two screens when the family chooses larger type. */
@Composable
internal fun AngelusPage(
    frame: BookFrame, compact: Boolean, role: AngelusRole = AngelusRole.TOGETHER, height: Dp? = null,
) {
    val (item, book, leaf) = frame
    val index = leaf.index
    val ave = index < 6 && index % 2 == 1
    val title = if (ave) words("Hail Mary", "Aba Ginoong Maria")
        else item.language.angelusChapter(book.chapter(index))
    val turns = remember(book, index) { book.angelusTurns(index) }
    val bellWidth = when {
        compact -> 182.dp
        item.language == Language.FIL -> 265.dp
        else -> 286.dp
    }
    Layout(modifier = Modifier.fillMaxWidth(), content = {
        Column(Modifier.fillMaxWidth().readerTextOrigin(leaf.lines)) {
            ReaderTitle(title, compact)
            Spacer(Modifier.height(if (compact) Space.small else Space.row))
            turns.forEachIndexed { i, turn -> AngelusLine(turn, role, i, compact, leaf.lines) }
        }
        if (!ave && index != book.pages.lastIndex) {
            AngelusBell(Modifier.widthIn(max = bellWidth).aspectRatio(288f / 166f))
        }
    }) { children, bounds ->
        val natural = bounds.copy(minWidth = 0, minHeight = 0)
        val text = children.first().measure(natural)
        val gap = Space.row.roundToPx()
        val room = height?.let { it.roundToPx() - text.height - gap } ?: bounds.maxHeight
        val art = if (room >= 60.dp.roundToPx()) children.getOrNull(1)?.measure(
            natural.copy(maxHeight = minOf(room, natural.maxHeight))
        ) else null
        val before = if (art == null) 0 else art.height + gap
        val content = text.height + before
        val size = maxOf(content, height?.roundToPx() ?: 0)
        layout(bounds.maxWidth, size) {
            val top = (size - content) / 2
            art?.placeRelative((bounds.maxWidth - art.width) / 2, top)
            text.placeRelative(0, top + before)
        }
    }
}

@Composable
private fun AngelusLine(turn: AngelusTurn, role: AngelusRole, i: Int, compact: Boolean, lines: ReaderLines) {
    val colors = MaterialTheme.colorScheme
    val shared = role != AngelusRole.PERSONAL
    val response = shared && turn.response
    val cue = !turn.response && role == AngelusRole.RESPONSES
    val large = enlargedText
    val vertical = when {
        large -> Space.small
        compact -> Space.gap
        else -> Space.edge
    }
    val inset = when {
        large -> Space.gap
        compact -> Space.row
        else -> 22.dp
    }
    val panel = if (response) colors.primaryContainer else colors.surface
    val ink = if (response) colors.onPrimaryContainer else colors.primary
    if (shared) {
        Row(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
            .padding(horizontal = inset).padding(top = vertical).readerTextLine(lines, 2 * i),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.small)) {
            Symbol(if (response) R.drawable.ic_family else R.drawable.ic_book_open, 18.dp, ink)
            Text(if (response) words("All", "Lahat") else words("Leader", "Namumuno"),
                Modifier.semantics { heading() }, style = Type.action, color = ink,
                onTextLayout = { lines.measure(2 * i, it, keepThrough = 2 * i + 1) })
        }
    }
    val style = when {
        cue -> Type.supportingPrayer
        response -> Type.focusResponse
        else -> Type.focusPrayer
    }
    Text(turn.text, Modifier.fillMaxWidth()
        .background(panel, RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
        .padding(horizontal = inset).padding(top = if (shared) Space.small else vertical, bottom = vertical)
        .readerTextLine(lines, 2 * i + 1),
        color = when {
            cue -> colors.onSurfaceVariant
            response -> ink
            else -> colors.onSurface
        },
        style = style, onTextLayout = { lines.measure(2 * i + 1, it) })
}
