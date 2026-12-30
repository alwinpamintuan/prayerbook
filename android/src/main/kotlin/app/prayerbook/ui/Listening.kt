package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.model.pick
import app.prayerbook.playback.NowPlaying
import app.prayerbook.playback.mediaKey
import app.prayerbook.playback.togglePlay
import prayerbook.core.Cue

/** The Rosary borrows only the matching Hail Mary recording. A clock for
 * another edition, a gap in the cues or a different prayer never highlights it. */
internal fun NowPlaying.spokenCue(recording: Item?, verses: List<Cue>): Int {
    if (!playing || finished || error || recording == null || recording.mediaKey != item?.mediaKey) return -1
    val index = recording.cueAt(position)
    val id = recording.cues.getOrNull(index)?.id ?: return -1
    return if (verses.getOrNull(index)?.id == id) index else -1
}

@Composable
internal fun spokenCue(actions: Actions, recording: Item?, verses: List<Cue>): Int {
    if (recording == null) return -1
    val clock = actions.model.playback.state.collectAsStateWithLifecycle()
    return remember(clock, recording, verses) {
        derivedStateOf { clock.value.spokenCue(recording, verses) }
    }.value
}

internal fun Actions.pauseReadingSample() {
    val track = model.playback.state.value.item?.takeIf { it.id == "hail-mary" } ?: return
    controller?.takeIf { it.currentMediaItem?.mediaId == track.mediaKey && it.playWhenReady }?.pause()
}

/** Ordinary recordings retain the full player. In the Rosary an explicit Listen
 * is scoped to one bead, with a separate action for opening player settings. */
@Composable
internal fun ReaderListening(actions: Actions, recording: Item?, inlineStep: Int? = null) {
    val state = actions.model.playback.state.collectAsStateWithLifecycle()
    val active by remember(state) {
        derivedStateOf { state.value.takeUnless { it.finished || it.error }?.item }
    }
    val playing by remember(state) { derivedStateOf { state.value.playing } }
    var attached by rememberSaveable(inlineStep, recording?.mediaKey) { mutableStateOf(false) }
    // If another step is reached before a recording ends, keep its pause button in reach.
    val track = active?.takeIf { playing } ?: recording ?: return
    val current = active?.mediaKey == track.mediaKey && (inlineStep == null || attached || playing)
    val name = when {
        track.id == "hail-mary" -> words("Listen to this Hail Mary", "Pakinggan ang Aba Ginoong Maria")
        track.video -> words("Watch video", "Panoorin ang bidyo")
        else -> words("Listen to this prayer", "Pakinggan ang dasal")
    }
    val label = when {
        current && playing -> words("Pause", "Ihinto muna")
        current -> words("Resume audio", "Ituloy ang pakikinig")
        else -> name
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center) {
        TextButton(
            onClick = {
                val player = actions.controller
                when {
                    current -> player?.togglePlay()
                    inlineStep == null -> actions.play(track)
                    player == null -> actions.model.message(track.language.pick(
                        "Connecting to the player…", "Kumokonekta sa player…"))
                    else -> {
                        attached = true
                        actions.model.playback.play(player, track)
                    }
                }
            },
            modifier = Modifier.heightIn(min = Space.touch).weight(1f, fill = false),
            contentPadding = PaddingValues(horizontal = Space.small, vertical = Space.hair)
        ) {
            Symbol(if (current && playing) R.drawable.ic_pause else if (track.video) R.drawable.ic_film
                else R.drawable.ic_headphones, 20.dp)
            Spacer(Modifier.width(Space.small))
            Text(label, style = Type.action, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (current) RoundAction(R.drawable.ic_audio_lines, words("Open player", "Buksan ang player"),
            tonal = false, tint = MaterialTheme.colorScheme.primary) {
            actions.model.to(app.prayerbook.model.Page.Player)
        }
    }
}

/** A separate, explicit control for entries that can be read silently. */
@Composable
internal fun RecordingAction(actions: Actions, item: Item) {
    val clock = actions.model.playback.state.collectAsStateWithLifecycle()
    val playing by remember(item, clock) {
        derivedStateOf { clock.value.playing && clock.value.item?.mediaKey == item.mediaKey }
    }
    RoundAction(if (playing) R.drawable.ic_pause else R.drawable.ic_play,
        if (playing) words("Pause ${item.title}", "Ihinto muna ang ${item.title}")
        else words("Play ${item.title}", "Patugtugin ang ${item.title}"),
        tonal = false, tint = MaterialTheme.colorScheme.primary) {
        if (playing) actions.controller?.togglePlay() else actions.play(item)
    }
}
