package app.prayerbook.data

import android.content.ContentResolver
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.UUID
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Called on the IO dispatcher. A picked file stays playable after its temporary URI grant expires. */
internal suspend fun importRecording(
    resolver: ContentResolver,
    uri: Uri,
    directory: File,
    save: suspend (PersonalRow) -> PersonalItem,
): PersonalItem {
    require(uri.scheme == ContentResolver.SCHEME_CONTENT) { "Choose a local recording." }
    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
    }.orEmpty()
    val input = resolver.openInputStream(uri) ?: throw IOException("Could not open this recording.")
    return input.use {
        stageRecording(directory, name, input, ::inspectVideo, save)
    }
}

/**
 * The database is the visibility boundary. A failed or cancelled copy leaves no published item.
 * Once the insert starts we finish it before cancellation can tear down the file behind its row.
 */
internal suspend fun stageRecording(
    directory: File,
    name: String,
    input: InputStream,
    isVideo: (File) -> Boolean,
    save: suspend (PersonalRow) -> PersonalItem,
): PersonalItem {
    check(directory.isDirectory || directory.mkdirs()) { "Could not open the recordings folder." }
    val stem = UUID.randomUUID().toString()
    val suffix = name.substringAfterLast('.', "").lowercase().takeIf { it.matches(Regex("[a-z0-9]{2,5}")) }
    val file = File(directory, "$stem.${suffix ?: "media"}")
    var committed = false
    try {
        file.outputStream().use { output ->
            // Keep enough space for Room to commit the record, even when the provider omits size.
            var remaining = directory.usableSpace - 16L * 1024 * 1024
            val buffer = ByteArray(64 * 1024)
            while (true) {
                currentCoroutineContext().ensureActive()
                val count = input.read(buffer)
                if (count == -1) break
                remaining -= count
                if (remaining < 0) throw IOException("Free some space and try again.")
                output.write(buffer, 0, count)
            }
        }
        require(file.length() > 0) { "This recording is empty." }
        val video = isVideo(file)
        val row = PersonalRow(
            id = "$PERSONAL_PREFIX$stem",
            title = name.substringBeforeLast('.').cleanTitle().ifBlank { if (video) "Video" else "Recording" },
            filename = file.name,
            video = video,
        )
        currentCoroutineContext().ensureActive()
        return withContext(NonCancellable) {
            save(row).also { committed = true }
        }
    } finally {
        if (!committed) file.delete()
    }
}

/** Inspect the copied bytes instead of trusting a provider's MIME type or extension. */
internal fun inspectVideo(file: File): Boolean {
    val extractor = MediaExtractor()
    try {
        extractor.setDataSource(file.absolutePath)
        val tracks = (0 until extractor.trackCount).mapNotNull {
            extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)
        }
        if (tracks.any { it.startsWith("video/") }) return true
        require(tracks.any { it.startsWith("audio/") }) { "Choose an audio or video file." }
        return false
    } catch (error: IOException) {
        throw IOException("This recording could not be read. Try another audio or video file.", error)
    } finally {
        extractor.release()
    }
}
