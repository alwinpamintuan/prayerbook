package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.readingEntrance
import prayerbook.core.Cue

/** Keep controls still as pages turn. In short windows scroll the dock with the
 * text instead of letting it consume the entire reading area. */
@Composable
internal fun RosaryLeaf(
    pageKey: Cue,
    forward: String,
    previous: (() -> Unit)?,
    advance: () -> Unit,
    header: (@Composable () -> Unit)? = null,
    returning: Boolean = false,
    options: @Composable () -> Unit,
    content: @Composable (Modifier) -> Unit,
) {
    val scroll = key(pageKey) { rememberScrollState() }
    val insets = if (header == null) Modifier else Modifier.navigationBarsPadding()
    BoxWithConstraints(Modifier.fillMaxSize().then(insets)) {
        val short = maxHeight < 430.dp * LocalDensity.current.fontScale
        val top = if (short && header != null) Modifier.statusBarsPadding() else Modifier
        val whole = if (short) top.verticalScroll(scroll) else Modifier
        Column(Modifier.fillMaxSize().then(whole), horizontalAlignment = Alignment.CenterHorizontally) {
            header?.invoke()
            key(pageKey) {
                val area = if (short) Modifier else Modifier.weight(1f)
                BoxWithConstraints(area.fillMaxWidth().readingEntrance()) {
                    val reading = if (short) Modifier else Modifier.verticalScroll(scroll).heightIn(min = maxHeight)
                    content(reading.padding(bottom = readerTrailingInset))
                }
            }
            options()
            ReaderActions(forward, if (short) null else readMoreAction(scroll), previous,
                actionIcon = if (returning) R.drawable.ic_arrow_left else R.drawable.ic_arrow_right,
                advance = advance)
        }
    }
}
