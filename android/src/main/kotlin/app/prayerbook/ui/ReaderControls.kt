package app.prayerbook.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import app.prayerbook.R
import app.prayerbook.design.*
import kotlinx.coroutines.launch

internal val readerTrailingInset = Space.gap

/** Only the trailing inset may fall below the viewport. Even one hidden pixel of
 * prayer content still requires a scroll, including at enlarged font sizes. */
internal fun hasUnreadContent(maxScroll: Int, position: Int, trailingInset: Int) =
    maxScroll - position > trailingInset

/**
 * A page-sized advance retains a little of the previous text for orientation.
 * Never change a bookmark or complete a prayer while its response is below the fold.
 */
@Composable
internal fun readMoreAction(scroll: ScrollState, lines: ReaderLines? = null): (() -> Unit)? {
    val scope = rememberCoroutineScope()
    val inset = with(LocalDensity.current) { readerTrailingInset.roundToPx() }
    val overflow by remember(scroll, inset) {
        derivedStateOf { scroll.viewportSize > 0 && hasUnreadContent(scroll.maxValue, scroll.value, inset) }
    }
    if (!overflow) return null
    return {
        if (!scroll.isScrollInProgress) {
            scope.launch {
                val target = lines?.measured?.nextLineOffset(scroll.value, scroll.viewportSize, scroll.maxValue - inset)
                if (target == null) scroll.animateScrollBy(scroll.viewportSize * .8f)
                else scroll.animateScrollTo(target.coerceAtMost(scroll.maxValue))
            }
        }
    }
}

@Composable
internal fun ReaderActions(
    label: String,
    more: (() -> Unit)?,
    previous: (() -> Unit)? = null,
    finish: Boolean = false,
    paired: Boolean = false,
    actionIcon: Int = if (finish) R.drawable.ic_check else R.drawable.ic_arrow_right,
    advance: () -> Unit
) {
    val forward = if (more != null) words("Read more", "Basahin pa") else label
    val icon = if (more == null) actionIcon else R.drawable.ic_arrow_right
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.gap)) {
        val compact = maxWidth < 316.dp || LocalDensity.current.fontScale > 1.15f
        val shapes = ButtonDefaults.shapes(CircleShape, pressedShape = Space.corner)
        // Allow a two-line destination and a one-line Read more to share the same footprint.
        val height = when {
            compact && (paired || previous != null) -> with(LocalDensity.current) {
                maxOf(56.dp, Type.strong.lineHeight.toDp() * 2 + Space.small * 2)
            }
            compact -> 56.dp
            else -> 62.dp
        }
        val sizing = Modifier.heightIn(min = height).fillMaxHeight()
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (previous != null || paired) {
                Button(
                    onClick = previous ?: {}, enabled = previous != null,
                    modifier = Modifier.width(if (compact) 60.dp else 78.dp).then(sizing),
                    shapes = shapes,
                    colors = ButtonDefaults.buttonColors(colors.secondaryContainer, colors.onSecondaryContainer,
                        disabledContainerColor = colors.surfaceContainerLow,
                        disabledContentColor = colors.onSurface.copy(alpha = .38f)),
                    contentPadding = PaddingValues(Space.small)
                ) {
                    Symbol(R.drawable.ic_arrow_left, 23.dp, label = words("Previous", "Nakaraan"))
                }
            }
            Button(
                onClick = more ?: advance,
                shapes = shapes,
                modifier = Modifier.weight(1f).then(sizing),
                contentPadding = PaddingValues(horizontal = Space.gap, vertical = Space.small)
            ) {
                Text(forward, Modifier.weight(1f, fill = false), style = Type.strong, textAlign = TextAlign.Center)
                if (!compact) {
                    Spacer(Modifier.width(Space.gap))
                    Symbol(icon, 21.dp)
                }
            }
        }
    }
}
