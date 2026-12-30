package app.prayerbook.data

import android.database.sqlite.SQLiteException
import java.io.IOException
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.retryWhen

/** Keep the last observed settings during transient disk errors. Cancellation still stops collection. */
internal fun Flow<Preferences>.retrySettingsReads() = retryWhen { error, attempt ->
    if (error !is IOException) return@retryWhen false
    delay(250L shl attempt.coerceAtMost(6).toInt())
    true
}.distinctUntilChanged()

/** Catch storage failures only. Programming errors and cancellation must reach the caller. */
internal suspend fun tryWrite(write: suspend () -> Unit): Boolean = try {
    write()
    true
} catch (_: IOException) {
    false
} catch (_: SQLiteException) {
    false
}

/** A failed write must not stop future positions, or replay a stale mark after dismissal. */
internal suspend fun ReceiveChannel<Checkpoint?>.saveCheckpoints(
    onFailure: () -> Unit,
    save: suspend (Checkpoint?) -> Unit,
) {
    var failed = false
    for (checkpoint in this) {
        val success = tryWrite { save(checkpoint) }
        if (!success && !failed) onFailure()
        failed = !success
    }
}
