package app.prayerbook.design

import android.animation.ValueAnimator
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/** One gentle ten-second cycle for art during an open-ended pause. */
@Composable
internal fun Modifier.quietMotion(): Modifier {
    if (!ValueAnimator.areAnimatorsEnabled()) return this
    val breath by rememberInfiniteTransition(label = "Quiet breath").animateFloat(
        0f, 1f, infiniteRepeatable(tween(5000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "Artwork",
    )
    return graphicsLayer {
        scaleX = 1f + .04f * breath
        scaleY = scaleX
        translationY = -Space.small.toPx() * breath
    }
}

/** Only the outer navigation transition is shared. Filters and tabs use independent motion. */
private val LocalArtworkScope = staticCompositionLocalOf<SharedTransitionScope?> { null }
private val LocalPageScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

@Composable
internal fun <T> NavigationMotion(
    target: T,
    modifier: Modifier,
    contentKey: (T) -> Any,
    transitionSpec: AnimatedContentTransitionScope<T>.() -> ContentTransform,
    content: @Composable (T) -> Unit,
) {
    if (!ValueAnimator.areAnimatorsEnabled()) {
        Box(modifier) { key(contentKey(target)) { content(target) } }
        return
    }
    SharedTransitionLayout(modifier) {
        CompositionLocalProvider(LocalArtworkScope provides this) {
            AnimatedContent(target, contentKey = contentKey, transitionSpec = transitionSpec, label = "navigation") {
                CompositionLocalProvider(LocalPageScope provides this) { content(it) }
            }
        }
    }
}

/** A missing peer (e.g. a scrolled-off cover or reduced motion) needs no special placeholder. */
@Composable
internal fun Modifier.sharedArtwork(key: String): Modifier {
    val host = LocalArtworkScope.current ?: return this
    val page = LocalPageScope.current ?: return this
    return with(host) {
        sharedElement(rememberSharedContentState(key), animatedVisibilityScope = page)
    }
}
