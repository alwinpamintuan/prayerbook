package app.prayerbook.design

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import android.util.TypedValue
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource

/** Only bundled nodpi WebP paintings. Vector drawables follow the theme and Studio
 * covers belong to a particular edition. Neither belongs in this activity's cache. */
internal class PrintCache : LruCache<Pair<Int, Boolean>, Bitmap>(12 * 1024 * 1024) {
    override fun sizeOf(key: Pair<Int, Boolean>, value: Bitmap) = value.allocationByteCount

    fun load(resources: Resources, @DrawableRes art: Int, thumbnail: Boolean): Bitmap? {
        val key = art to thumbnail
        get(key)?.let { return it }
        val resource = TypedValue().also { resources.getValue(art, it, true) }
        if (resource.string?.endsWith(".webp") != true) return null
        // A 48 dp tile needs only a fraction of the pixels used by the full painting.
        val options = BitmapFactory.Options().apply { inSampleSize = if (thumbnail) 4 else 1 }
        return BitmapFactory.decodeResource(resources, art, options)?.also { put(key, it) }
    }
}

internal val LocalPrints = staticCompositionLocalOf<PrintCache?> { null }

@Composable
internal fun printPainter(@DrawableRes art: Int, thumbnail: Boolean = false): Painter {
    val resources = LocalResources.current
    val cache = LocalPrints.current ?: return painterResource(art)
    val painter = remember(cache, art, thumbnail) {
        cache.load(resources, art, thumbnail)?.let { BitmapPainter(it.asImageBitmap()) }
    }
    return painter ?: painterResource(art)
}
