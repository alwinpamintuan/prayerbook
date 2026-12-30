package app.prayerbook

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.core.view.doOnPreDraw
import androidx.media3.session.MediaController
import app.prayerbook.data.youtubeLink
import app.prayerbook.model.PrayerModel
import app.prayerbook.model.pick
import app.prayerbook.ui.Prayerbook

class MainActivity : ComponentActivity() {
    private val model: PrayerModel by viewModels()
    private var controller by mutableStateOf<MediaController?>(null)
    private val connection = lazy { model.playback.connect(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) receive(intent)
        setContent { Prayerbook(model, controller) }
        // Binding to Media3 starts ExoPlayer. Let the first reading surface draw before doing that work.
        window.decorView.doOnPreDraw { view -> view.post { if (!isDestroyed) connectPlayback() } }
    }

    private fun connectPlayback() {
        val future = connection.value
        future.addListener({
            if (!isDestroyed) {
                controller = runCatching { future.get() }.getOrNull()
                if (controller == null) model.message(model.settings.value.language.pick(
                    "Playback unavailable. Reopen Prayerbook to reconnect.",
                    "Hindi makapagpatugtog. Buksan muli ang Prayerbook."))
            }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onStart() {
        super.onStart()
        model.onForeground()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receive(intent)
    }

    private fun receive(intent: Intent) {
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val link = youtubeLink(intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty())
            if (link == null) model.message(model.settings.value.language.pick(
                "Share a YouTube video to save it.", "Ibahagi ang video mula sa YouTube para mai-save ito."))
            else model.pendingLink = link
        }
    }

    override fun onDestroy() {
        if (connection.isInitialized()) MediaController.releaseFuture(connection.value)
        super.onDestroy()
    }
}
