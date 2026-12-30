package app.prayerbook.data

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language

class PersistenceTest {
    @Test fun failedCheckpointDoesNotStopLaterWritesOrDismissal() = runBlocking {
        val first = Checkpoint("audio", Language.EN, 1, 3000)
        val next = first.copy(positionMs = 6000)
        val changes = Channel<Checkpoint?>(3)
        for (position in listOf(first, next, null)) changes.send(position)
        changes.close()
        val saved = mutableListOf<Checkpoint?>()
        var failures = 0
        changes.saveCheckpoints({ failures++ }) { position ->
            if (position == first) throw IOException("storage unavailable")
            saved.add(position)
        }
        assertEquals(1, failures)
        assertEquals(listOf(next, null), saved)
    }

    @Test fun storageFailuresDoNotHideInvalidStateOrCancellation() {
        assertFalse(runBlocking { tryWrite { throw IOException() } })
        assertThrows(CancellationException::class.java) {
            runBlocking { tryWrite { throw CancellationException() } }
        }
        assertThrows(IllegalStateException::class.java) {
            runBlocking { tryWrite { error("logic failure") } }
        }
    }

    @Test fun settingsRecoverWithoutResettingTheLastKnownValue() = runBlocking {
        var attempts = 0
        val stored = flow {
            emit(Preferences(language = Language.FIL))
            if (attempts++ == 0) throw IOException()
            emit(Preferences(language = Language.FIL, music = true))
        }
        assertEquals(listOf(Preferences(language = Language.FIL), Preferences(language = Language.FIL, music = true)),
            stored.retrySettingsReads().toList())
    }
}
