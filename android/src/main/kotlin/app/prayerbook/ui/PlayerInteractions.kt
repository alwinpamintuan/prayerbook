package app.prayerbook.ui

import androidx.compose.runtime.*
import androidx.media3.common.Player
import app.prayerbook.playback.togglePlay

/** Transient gestures and dialogs belong to this page. Media3 remains the playback clock. */
@Stable
internal class PlayerInteractions(private val player: Player?) : Player.Listener {
    var sheet by mutableStateOf<PlayerSheet?>(null)
    var following by mutableStateOf(true)
    var preview by mutableStateOf<Float?>(null)
    var repeat by mutableStateOf(player?.repeatMode == Player.REPEAT_MODE_ONE)
        private set

    val connected get() = player != null

    override fun onRepeatModeChanged(repeatMode: Int) {
        repeat = repeatMode == Player.REPEAT_MODE_ONE
    }

    fun toggleRepeat() {
        player?.repeatMode = if (repeat) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ONE
    }

    fun togglePlay() {
        player?.togglePlay()
    }

    fun position(elapsed: Long) = preview?.toLong() ?: elapsed

    fun finishSeek() {
        preview?.let { seek(it.toLong()) }
        preview = null
    }

    fun seek(time: Long) {
        following = true
        player?.seekTo(time.coerceAtLeast(0))
    }
}

@Composable
internal fun rememberPlayerInteractions(player: Player?): PlayerInteractions {
    val interactions = remember(player) { PlayerInteractions(player) }
    DisposableEffect(interactions) {
        player?.addListener(interactions)
        onDispose { player?.removeListener(interactions) }
    }
    return interactions
}
