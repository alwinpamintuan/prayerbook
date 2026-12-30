package app.prayerbook.playback

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import app.prayerbook.data.Checkpoint
import app.prayerbook.data.Library
import app.prayerbook.data.saveCheckpoints
import app.prayerbook.model.Item
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NowPlaying(
    val item: Item? = null,
    val position: Long = 0,
    val duration: Long = 0,
    val playing: Boolean = false,
    val finished: Boolean = false,
    val error: Boolean = false,
)

/** Process-local bridge. The service is the only writer of the playback clock. */
class Playback(scope: CoroutineScope, library: Library) {
    private val updates = MutableStateFlow(NowPlaying())
    val state = updates.asStateFlow()
    private val saves = Channel<Checkpoint?>(Channel.CONFLATED)
    private var previous: Checkpoint? = null

    init {
        scope.launch {
            saves.saveCheckpoints(
                onFailure = { android.util.Log.w("Prayerbook", "Unable to save playback position") },
                save = library::saveCheckpoint,
            )
        }
    }

    fun connect(context: Context) = MediaController.Builder(
        context, SessionToken(context, ComponentName(context, PrayerService::class.java))
    ).buildAsync()

    fun play(player: Player, item: Item, start: Long = 0) {
        val media = item.media ?: return
        val metadata = MediaMetadata.Builder().setTitle(item.title).setArtist(item.subtitle).build()
        val mediaItem = MediaItem.Builder()
            .setMediaId(item.mediaKey).setUri(media).setMediaMetadata(metadata).build()
        previous = null
        updates.value = NowPlaying(item, start, item.times.lastOrNull() ?: 0)
        player.repeatMode = Player.REPEAT_MODE_OFF
        player.setMediaItem(mediaItem, start)
        player.prepare()
        player.play()
    }

    fun dismiss(player: Player?) {
        updates.value = NowPlaying()
        player?.clearMediaItems()
        previous = null
        saves.trySend(null)
    }

    internal fun sample(player: Player, force: Boolean = false) {
        val item = updates.value.item ?: return
        if (item.mediaKey != player.currentMediaItem?.mediaId) return
        val position = player.currentPosition.coerceAtLeast(0)
        val ended = player.playbackState == Player.STATE_ENDED
        updates.value = NowPlaying(
            item, position, player.duration.coerceAtLeast(0), player.isPlaying,
            ended, player.playerError != null
        )
        val mark = if (ended) null else Checkpoint(item.id, item.language, item.revision, position)
        if ((force || !player.isPlaying || position / 3_000 != previous?.positionMs?.div(3_000)) && mark != previous) {
            saves.trySend(mark)
            previous = mark
        }
    }
}

internal val Item.mediaKey get() = "$id:$language:$revision"

fun Player.togglePlay() {
    if (playWhenReady && playbackState != Player.STATE_ENDED) pause()
    else {
        if (playbackState == Player.STATE_ENDED) seekTo(0)
        if (playbackState == Player.STATE_IDLE) prepare()
        play()
    }
}
