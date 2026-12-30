package app.prayerbook

import android.app.Application
import app.prayerbook.data.Library
import app.prayerbook.model.Catalog
import app.prayerbook.playback.Playback
import kotlinx.coroutines.*

class PrayerbookApp : Application() {
    val library by lazy { Library(this) }
    val catalog by lazy { Catalog(assets) }
    val processScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val playback by lazy { Playback(processScope, library) }
}
