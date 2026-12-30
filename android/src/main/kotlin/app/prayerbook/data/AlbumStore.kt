package app.prayerbook.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import prayerbook.pack.Album
import prayerbook.pack.Packs
import prayerbook.pack.StudioClient

/** Manual imports and paired updates share one private root and the Core installer. */
internal class AlbumStore(private val app: Context) {
    val folder = File(app.noBackupFilesDir, "albums")

    private fun open(uri: Uri) = requireNotNull(app.contentResolver.openInputStream(uri))

    suspend fun list() = withContext(Dispatchers.IO) { Packs.list(folder) }

    suspend fun inspect(uri: Uri) = withContext(Dispatchers.IO) { open(uri).use(Packs::inspect) }

    suspend fun install(uri: Uri, expected: Album) = withContext(Dispatchers.IO) {
        open(uri).use { Packs.install(it, folder, expected) }
    }

    suspend fun pairingCode(uri: Uri) = withContext(Dispatchers.IO) {
        open(uri).use(::readPairingCode).also { StudioClient(it) }
    }

    suspend fun sync(code: String) = withContext(Dispatchers.IO) { StudioClient(code).sync(folder) }
}

/** Content providers may return short reads even when more bytes are available. */
internal fun readPairingCode(input: InputStream): String {
    val bytes = ByteArray(512)
    var count = 0
    while (count < bytes.size) {
        val read = input.read(bytes, count, bytes.size - count)
        if (read == -1) break
        require(read > 0)
        count += read
    }
    require(count in 1 until bytes.size)
    return bytes.decodeToString(0, count).trim().also { require(it.isNotEmpty()) }
}
