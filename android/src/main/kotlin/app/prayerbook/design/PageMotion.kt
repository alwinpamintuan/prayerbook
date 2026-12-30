package app.prayerbook.design

import android.animation.ValueAnimator
import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.abs

/**
 * With Android animations off, draw the target alone. Even a zero-length transition
 * can leave both text layers visible until the outgoing composition is disposed.
 */
@Composable
internal fun <T> MotionContent(
    targetState: T,
    modifier: Modifier = Modifier,
    contentKey: (T) -> Any? = { it },
    transitionSpec: AnimatedContentTransitionScope<T>.() -> ContentTransform,
    label: String,
    content: @Composable (T) -> Unit,
) {
    if (ValueAnimator.areAnimatorsEnabled()) {
        AnimatedContent(targetState, modifier, transitionSpec = transitionSpec, contentKey = contentKey,
            label = label) { state -> content(state) }
    } else {
        Box(modifier) { key(contentKey(targetState)) { content(targetState) } }
    }
}

/** A new reading layout (e.g. mystery to decade) enters once, without retaining its old timer or buttons. */
@Composable
internal fun Modifier.readingEntrance(): Modifier {
    if (!ValueAnimator.areAnimatorsEnabled()) return this
    val opacity = remember { Animatable(0f) }
    LaunchedEffect(opacity) { opacity.animateTo(1f, tween(160)) }
    return graphicsLayer { alpha = opacity.value }
}

/** Move both leaves with one clock. Their shared edge stays together, in either direction. */
internal fun pageTurn(forward: Boolean): ContentTransform {
    val direction = if (forward) 1 else -1
    val easing = CubicBezierEasing(.22f, .04f, .12f, 1f)
    val duration = 330
    val enteringEdge = TransformOrigin(if (forward) 0f else 1f, .5f)
    val leavingEdge = TransformOrigin(if (forward) 1f else 0f, .5f)
    val enter = slideInHorizontally(tween(duration, easing = easing)) { direction * it } +
        scaleIn(tween(duration, easing = easing), initialScale = .93f, transformOrigin = enteringEdge)
    val exit = slideOutHorizontally(tween(duration, easing = easing)) { -direction * it } +
        scaleOut(tween(duration, easing = easing), targetScale = .93f, transformOrigin = leavingEdge) +
        fadeOut(tween(duration), targetAlpha = .52f)
    return ContentTransform(enter, exit, sizeTransform = null)
}

internal fun screenChange(back: Boolean, player: Boolean): ContentTransform {
    val enter = fadeIn(tween(180, delayMillis = 35))
    val exit = fadeOut(tween(110))
    val direction = if (back) -1 else 1
    return when {
        player && !back -> (enter + slideInVertically(tween(280)) { it / 6 }) togetherWith exit
        player -> enter togetherWith (exit + slideOutVertically(tween(175)) { it / 7 })
        else -> (enter + slideInHorizontally(tween(235)) { direction * it / 10 }) togetherWith
            (exit + slideOutHorizontally(tween(145)) { -direction * it / 16 })
    }
}

internal fun tabChange() = (fadeIn(tween(160, 55)) +
    scaleIn(tween(200), initialScale = .985f)) togetherWith fadeOut(tween(95))

internal fun transportChange() = fadeIn(tween(140)) togetherWith fadeOut(tween(95))

/** A fractional invocation index lets the measured rows and focus surface share one clock. */
@Composable
internal fun rememberInvocationPosition(index: Int): State<Float> {
    val target = index.toFloat()
    if (!ValueAnimator.areAnimatorsEnabled()) return rememberUpdatedState(target)
    val position = remember { Animatable(target) }
    val nearby = remember(index) { abs(position.value - target) <= 2f }
    LaunchedEffect(index) {
        if (nearby) position.animateTo(target, tween(305, easing = CubicBezierEasing(.21f, .06f, .14f, 1f)))
        else position.snapTo(target)
    }
    return if (nearby) position.asState() else rememberUpdatedState(target)
}
