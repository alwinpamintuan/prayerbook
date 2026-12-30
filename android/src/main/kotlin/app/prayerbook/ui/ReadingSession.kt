package app.prayerbook.ui

import androidx.compose.runtime.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import app.prayerbook.model.*

/** A single cursor per open edition. Outgoing pages cannot write a stale bookmark or mark a second day. */
internal class ReadingSession(
    private val model: PrayerModel,
    private val item: Item,
    private val count: Int,
    private val confirm: () -> Unit,
) {
    private val reader get() = (model.stack.lastOrNull() as? Page.Reader)?.takeIf { it.item == item }
    var index by mutableIntStateOf((reader?.invocation ?: model.reading.index(item)).coerceIn(0 until count))
        private set
    private var finished = false
    private val active get() = !finished && reader != null

    // Opening an invocation is a preview. Only an explicit turn or finish commits a place.
    private fun consumeInvocation() {
        if (reader?.invocation != null) model.stack[model.stack.lastIndex] = Page.Reader(item)
    }

    fun go(position: Int) {
        if (!active || position == index || position !in 0 until count) return
        index = position
        consumeInvocation()
        model.reading.mark(item, position)
    }

    fun finish(onFinished: (markedDay: Boolean) -> Unit) {
        if (!active) return
        finished = true
        consumeInvocation()
        val day = item.part?.takeUnless { it.series == Series.STATIONS || it.key in model.prayed }
        if (day != null) model.reading.toggle(day)
        model.reading.mark(item, null)
        if (item.guide?.privateReading != true) confirm()
        onFinished(day != null)
    }
}

@Composable
internal fun rememberReadingSession(model: PrayerModel, item: Item, count: Int): ReadingSession {
    val haptics = LocalHapticFeedback.current
    return remember(model, item, count) {
        ReadingSession(model, item, count) { haptics.performHapticFeedback(HapticFeedbackType.Confirm) }
    }
}
