package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.data.durationOfLocalFile
import app.prayerbook.model.Page
import app.prayerbook.model.clockText
import app.prayerbook.playback.mediaKey
import app.prayerbook.playback.togglePlay
import prayerbook.core.Language

/** Only this card observes playback ticks. The surrounding library keeps its scroll position. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun LibraryTransport(actions: Actions, recording: DockedRecording) {
    val item = recording.item
    val now by actions.model.playback.state.collectAsStateWithLifecycle()
    val active = now.item?.mediaKey == item.mediaKey && !now.finished && !now.error
    val playing = active && now.playing
    val position = if (active) now.position else recording.restoreAt ?: 0L
    val duration = now.duration.takeIf { active && it > 0 }
        ?: item.times.lastOrNull()?.takeIf { item.id == "hail-mary" }
        ?: localDuration(item.media)
    val colors = MaterialTheme.colorScheme
    val bg = colors.primaryContainer
    val ink = colors.onPrimaryContainer
    val language = if (item.language == Language.EN) words("English", "Ingles") else "Filipino"
    val wide = fitsTextRow(390.dp)
    val timer = buildList {
        if (!item.id.startsWith("personal-")) add(language)
        add(if (duration != null) "${clockText(position)} / ${clockText(duration)}" else clockText(position))
    }.joinToString(if (wide) "  ·  " else "\n")
    val start = { actions.play(item, position) }

    Row(
        Modifier.fillMaxWidth().padding(horizontal = Space.edge).clip(Space.large)
            .background(bg).press {
                when {
                    active -> actions.model.to(Page.Player)
                    item.cues.isNotEmpty() -> actions.open(item)
                    else -> start()
                }
            }
            .padding(start = Space.gap, end = Space.row, top = Space.gap, bottom = Space.gap),
        horizontalArrangement = Arrangement.spacedBy(Space.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (fitsTextRow(340.dp)) {
            val frame = if (wide) Modifier.size(90.dp, 84.dp) else Modifier.size(64.dp)
            val art = frame.clip(RoundedCornerShape(20.dp))
            if (item.id.startsWith("personal-")) {
                Box(art.background(ink.copy(alpha = .1f)), contentAlignment = Alignment.Center) {
                    Symbol(if (item.video) R.drawable.ic_film else R.drawable.ic_audio_lines, 30.dp, ink)
                }
            } else Artwork(item.artwork, art.sharedArtwork("audio/${item.id}"), item.cover)
        }
        Column(Modifier.weight(1f)) {
            Text(item.title, style = Type.strong, color = ink)
            Text(timer, style = Type.detail, color = ink)
            if (duration != null && duration > 0 && position > 0L) {
                val line = with(LocalDensity.current) { Stroke(3.dp.toPx(), cap = StrokeCap.Round) }
                LinearWavyProgressIndicator(
                    progress = { (position.toFloat() / duration).coerceIn(0f, 1f) },
                    modifier = Modifier.padding(top = Space.small).widthIn(max = 140.dp).fillMaxWidth().height(12.dp),
                    color = ink, trackColor = ink.copy(alpha = .25f),
                    stroke = line, trackStroke = line, stopSize = 0.dp,
                    wavelength = 18.dp, waveSpeed = if (playing) 18.dp else 0.dp,
                )
            }
        }
        FilledIconButton(
            onClick = { if (playing) actions.controller?.togglePlay() else start() },
            modifier = Modifier.size(54.dp),
            shape = CircleShape,
        ) {
            ChangingSymbol(if (playing) R.drawable.ic_pause else R.drawable.ic_play, 22.dp,
                if (playing) words("Pause", "Ihinto") else words("Play", "Patugtugin"), colors.onPrimary)
        }
    }
}

@Composable
internal fun localDuration(source: String?): Long? {
    if (source == null) return null
    return key(source) {
        val ms by produceState<Long?>(null) { value = durationOfLocalFile(source) }
        ms
    }
}
