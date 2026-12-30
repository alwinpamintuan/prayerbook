package app.prayerbook.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.prayerbook.data.RoutineStore

internal enum class Intention { FAMILY, HEALING, DEPARTED, THANKS, PERSONAL }
internal enum class RoutinePhase { OFFERING, FOCUS, SILENCE, AMEN }

/** Pin the chosen edition while reading. Only a confirmed prayer position leaves the session. */
internal class RoutineSession(
    val view: RoutineView,
    private val store: RoutineStore,
    startAt: Int?,
) {
    private val resume = view.saved.takeIf { startAt == null }
    var position by mutableStateOf(resume ?: RoutinePosition(startAt ?: 0, 0))
        private set
    var phase by mutableStateOf(if (resume == null) RoutinePhase.OFFERING else RoutinePhase.FOCUS)
        private set
    var intention by mutableStateOf<Intention?>(null)
        private set
    private val pageCounts = view.items.map { lazy { it.routinePages().size } }

    init {
        require(view.available && position.step in view.items.indices)
        if (resume != null) save(resume.step, resume.page)
    }

    // Keep even an unconfirmed choice across rotation, never across process death.
    fun selectIntention(choice: Intention?) {
        if (phase == RoutinePhase.OFFERING) intention = choice
    }

    fun begin(choice: Intention?) {
        if (phase != RoutinePhase.OFFERING) return
        intention = choice
        save(position.step, 0)
        phase = RoutinePhase.FOCUS
    }

    fun move(step: Int, page: Int) {
        if (phase == RoutinePhase.FOCUS && step in view.items.indices && page in 0 until pageCounts[step].value)
            save(step, page)
    }

    private fun save(step: Int, page: Int) {
        position = RoutinePosition(step, page)
        store.rememberPlace(view.routine.id, view.mark(position, pageCounts[step].value))
    }

    fun pause() {
        if (phase == RoutinePhase.FOCUS && position.step < view.items.lastIndex &&
            position.page == pageCounts[position.step].value - 1) phase = RoutinePhase.SILENCE
    }

    fun returnToPrayer() {
        when (phase) {
            RoutinePhase.AMEN -> save(position.step, position.page)
            RoutinePhase.SILENCE -> Unit
            else -> return
        }
        phase = RoutinePhase.FOCUS
    }

    fun continueAfterPause(skip: Boolean) {
        if (phase != RoutinePhase.SILENCE) return
        val next = position.step + if (skip) 2 else 1
        if (next > view.items.lastIndex) finish() else {
            save(next, 0)
            phase = RoutinePhase.FOCUS
        }
    }

    fun finish() {
        if (phase != RoutinePhase.FOCUS && phase != RoutinePhase.SILENCE) return
        store.reset(view.routine.id)
        phase = RoutinePhase.AMEN
    }

    fun repeat() {
        if (phase != RoutinePhase.AMEN) return
        intention = null
        position = RoutinePosition(0, 0)
        phase = RoutinePhase.OFFERING
    }
}
