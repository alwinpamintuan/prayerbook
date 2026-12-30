package app.prayerbook.playback

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.SilenceMediaSource
import app.prayerbook.model.BeadPlan
import app.prayerbook.model.GuidePosition

/** Foreground-only guide. Its short clips must never replace the library queue,
 * change listening history, or resume on their own after the reader is covered. */
@androidx.annotation.OptIn(UnstableApi::class)
internal class BeadPlayer(context: Context, private val plan: BeadPlan) {
    private val app = context.applicationContext
    private val speech = ExoPlayer.Builder(app)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH).build(), true)
        .setHandleAudioBecomingNoisy(true).build()
    private var background: ExoPlayer? = null
    private var track = 0
    val running get() = speech.playWhenReady && speech.playerError == null
    val ended get() = speech.playbackState == Player.STATE_ENDED
    val failed get() = speech.playerError != null
    private var duration = 0
    val position get() = plan.position(speech.currentMediaItemIndex, speech.currentPosition, duration)

    /** Keep the current sources across normal repeats. A one-off extension only
     * lengthens this response, never the following bead or the stored preference. */
    fun seek(at: GuidePosition) {
        val start = plan.resume(at)
        if (duration == start.duration) {
            speech.seekTo(start.part, start.offsetMs)
            return
        }
        duration = start.duration
        val first = plan.uri?.let { uri ->
            val item = MediaItem.Builder().setUri(uri)
            if (plan.leadOnly) {
                item.setClippingConfiguration(MediaItem.ClippingConfiguration.Builder()
                    .setEndPositionMs(plan.handoffMs).build())
            }
            DefaultMediaSourceFactory(app).createMediaSource(item.build())
        } ?: silence(if (plan.leadOnly) plan.handoffMs else plan.endMs)
        speech.setMediaSources(buildList {
            add(first)
            if (plan.leadOnly) add(silence(plan.mediaTime(duration * 1000L)))
            add(silence(plan.restMs))
        }, start.part, start.offsetMs)
    }

    init {
        speech.setPlaybackSpeed(plan.guide.speed)
        speech.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                background?.playWhenReady = isPlaying
            }

            override fun onPlaybackSuppressionReasonChanged(playbackSuppressionReason: Int) {
                if (playbackSuppressionReason != Player.PLAYBACK_SUPPRESSION_REASON_NONE) pause()
            }
        })
    }

    private fun silence(ms: Long) = SilenceMediaSource.Factory().setDurationUs(ms * 1000).createMediaSource()

    fun play(sound: Int, volume: Float) {
        if (sound != track) {
            background?.release()
            track = sound
            background = if (sound == 0) null else ExoPlayer.Builder(app).build().apply {
                repeatMode = Player.REPEAT_MODE_ONE
                setMediaItem(MediaItem.fromUri(if (sound == 1) "asset:///chapel-air.ogg" else "asset:///chapel.m4a"))
                prepare()
            }
        }
        background?.volume = volume
        if (speech.playbackState == Player.STATE_IDLE) speech.prepare()
        speech.play()
    }

    fun pause() {
        speech.pause()
        background?.pause()
    }

    fun release() {
        speech.release()
        background?.release()
    }
}
