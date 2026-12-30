package app.prayerbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import app.prayerbook.design.IntentionLily
import app.prayerbook.design.MotionContent
import app.prayerbook.design.transportChange
import app.prayerbook.model.*

@Composable
internal fun RoutineFlow(actions: Actions, session: RoutineSession) {
    val model = actions.model
    val view = session.view
    val title = view.routine.title(view.items.first().language)
    BackHandler(enabled = session.phase == RoutinePhase.SILENCE || session.phase == RoutinePhase.AMEN) {
        session.returnToPrayer()
    }
    CompositionLocalProvider(LocalSaveableStateRegistry provides null) {
        MotionContent(session.phase, Modifier.fillMaxSize(), transitionSpec = { transportChange() },
            label = "routine phase") { phase ->
            // Overview can keep an activity resumed and draw its live surface instead of a snapshot.
            // The reader has its own sheets that take window focus and never displays a dedication.
            if (phase != RoutinePhase.FOCUS && !LocalWindowInfo.current.isWindowFocused) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    IntentionLily(Modifier.width(158.dp).aspectRatio(238f / 155f))
                }
                return@MotionContent
            }
            when (phase) {
                RoutinePhase.OFFERING -> RitualIntention(title, session.intention, session::selectIntention,
                    model::back, session::begin)
                RoutinePhase.FOCUS -> RoutineFocus(actions, view, session.position,
                    session::move, session::pause, session::finish)
                RoutinePhase.SILENCE -> {
                    // Keep the destination stable while the candle fades out.
                    val next = remember(session) { view.items.getOrNull(session.position.step + 1) }
                        ?: return@MotionContent
                    val last = remember(session) { session.position.step + 1 == view.items.lastIndex }
                    RitualPause(next.title, last, session.intention, session::returnToPrayer,
                        onContinue = { session.continueAfterPause(skip = false) },
                        onSkip = { session.continueAfterPause(skip = true) })
                }
                RoutinePhase.AMEN -> RitualConclusion(title,
                    session.intention, session::repeat, onToday = { model.to(Page.Tab.TODAY) })
            }
        }
    }
}
