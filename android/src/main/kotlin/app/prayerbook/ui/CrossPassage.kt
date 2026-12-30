package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import app.prayerbook.design.*
import prayerbook.core.Cue
import prayerbook.core.Voice

/** Reuse the reader's engraved branches around the station number. Progress already announces it. */
@Composable
internal fun StationMarker(number: Int) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        ReadingFlourish()
        Box(Modifier.size(Space.touch).background(colors.primaryContainer, Emblems.rosette),
            contentAlignment = Alignment.Center) {
            Text(number.toString(), style = Type.section, color = colors.onPrimaryContainer)
        }
    }
}

/** Only the opening versicle and response are spoken by the group. The meditation
 * and personal prayer follow on the page, outside the call-and-response panel. */
@Composable
internal fun StationVerses(page: List<Cue>, lines: ReaderLines, group: Boolean) {
    val colors = MaterialTheme.colorScheme
    val top = RoundedCornerShape(topStart = Space.section, topEnd = Space.section)
    val bottom = RoundedCornerShape(bottomStart = Space.section, bottomEnd = Space.section)
    val paper = colors.surfaceContainerLow
    page.forEachIndexed { i, cue ->
        val exchange = i < 2
        val reply = cue.voice == Voice.RESPONSE
        val role = group && exchange
        val emphasize = reply && (role || !exchange)
        val ink = if (emphasize) colors.primary else colors.onSurface
        if (role) {
            val label = Modifier.fillMaxWidth().background(paper, if (reply) RectangleShape else top)
                .padding(horizontal = Space.row).padding(top = Space.gap)
                .readerTextLine(lines, 2 * i).semantics { heading() }
            Text(speakerLabel(reply), label, style = Type.action, textAlign = TextAlign.Center,
                color = if (reply) ink else colors.onSurfaceVariant,
                onTextLayout = { lines.measure(2 * i, it, keepThrough = if (reply) 2 * i + 1 else null) })
        }
        val panel = when (i) {
            0 -> Modifier.background(paper, if (role) RectangleShape else top)
                .padding(start = Space.row, end = Space.row, top = if (role) Space.hair else Space.gap)
            1 -> Modifier.background(paper, bottom)
                .padding(start = Space.row, end = Space.row, top = if (role) Space.hair else Space.small, bottom = Space.gap)
            else -> Modifier.padding(top = Space.row)
        }
        Text(cue.text, Modifier.fillMaxWidth().then(panel).readerTextLine(lines, 2 * i + 1),
            textAlign = if (exchange) TextAlign.Center else TextAlign.Start,
            style = Type.stationText(exchange, emphasize), color = ink,
            onTextLayout = {
                val body = 2 * i + 1
                lines.measure(body, it, keepThrough = if (reply && !role) body else null)
            })
    }
}
