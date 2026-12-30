package app.prayerbook.data

import android.media.MediaMetadataRetriever
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/** Probe an already imported recording off the UI thread. Never resolve a remote source. */
internal suspend fun durationOfLocalFile(source: String): Long? = withContext(Dispatchers.IO) {
    val path = if (source.startsWith("file:")) source.toUri().path else source
    if (path == null || !File(path).isAbsolute || !File(path).isFile) return@withContext null
    val reader = MediaMetadataRetriever()
    try {
        reader.setDataSource(path)
        reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull()?.takeIf { it > 0 }
    } catch (_: RuntimeException) {
        null
    } finally {
        try { reader.release() } catch (_: IOException) { /* Closing an obsolete file is best effort. */ }
    }
}
