package app.prayerbook.playback

import androidx.media3.common.*
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import app.prayerbook.PrayerbookApp
import app.prayerbook.data.Preferences
import kotlinx.coroutines.*

@androidx.annotation.OptIn(UnstableApi::class)
class PrayerService : MediaSessionService() {
    private val app get() = application as PrayerbookApp
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var primary: ExoPlayer
    private lateinit var session: MediaSession
    private var accompaniment: ExoPlayer? = null
    private var settings = Preferences()
    private var lastTrack: String? = null

    override fun onCreate() {
        super.onCreate()
        val speech = AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH).build()
        primary = ExoPlayer.Builder(this)
            .setAudioAttributes(speech, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()
        primary.addListener(object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                app.playback.sample(player)
                applySettings()
            }
        })
        session = MediaSession.Builder(this, primary).build()
        serviceScope.launch {
            app.library.preferences.collect {
                settings = it
                applySettings()
            }
        }
        serviceScope.launch {
            while (isActive) {
                if (primary.isPlaying) app.playback.sample(primary)
                delay(if (primary.isPlaying) 120 else 500)
            }
        }
    }

    private fun applySettings() {
        val item = app.playback.state.value.item
        val speed = if (item?.video == true) 1f else settings.speed
        if (primary.playbackParameters.speed != speed) primary.setPlaybackSpeed(speed)
        val track = when {
            item == null || primary.currentMediaItem?.mediaId != item.mediaKey -> null
            item.music != null -> item.music
            item.guided && !item.video -> "asset:///chapel.m4a"
            else -> null
        }
        if (track != lastTrack) {
            accompaniment?.release()
            accompaniment = null
            lastTrack = track
        }
        if (track == null || !primary.isPlaying || !settings.music) {
            accompaniment?.pause()
            return
        }
        // Only the primary player requests focus. A missing optional track cannot stop speech.
        val background = accompaniment ?: ExoPlayer.Builder(this).build().also {
            accompaniment = it
            it.repeatMode = Player.REPEAT_MODE_ONE
            it.setMediaItem(MediaItem.fromUri(track))
            it.prepare()
        }
        background.volume = settings.musicVolume
        background.play()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo) = session

    override fun onDestroy() {
        app.playback.sample(primary, force = true)
        serviceScope.cancel()
        session.release()
        accompaniment?.release()
        primary.release()
        super.onDestroy()
    }
}
