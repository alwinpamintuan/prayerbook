package app.prayerbook.design

import android.animation.ValueAnimator
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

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
