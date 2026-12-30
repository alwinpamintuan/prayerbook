package app.prayerbook.design

import androidx.test.platform.app.InstrumentationRegistry
import app.prayerbook.R
import org.junit.Assert.*
import org.junit.Test

class PrintCacheTest {
    @Test fun thumbnailsStaySmallAndCannotReplaceTheReaderPainting() {
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        val cache = PrintCache()
        val tile = requireNotNull(cache.load(resources, R.drawable.glorious, thumbnail = true))
        val full = requireNotNull(cache.load(resources, R.drawable.glorious, thumbnail = false))
        assertSame(full, cache.load(resources, R.drawable.glorious, thumbnail = false))
        assertSame(tile, cache.load(resources, R.drawable.glorious, thumbnail = true))
        assertTrue(tile.allocationByteCount <= full.allocationByteCount / 16)
        assertNull(cache.load(resources, R.drawable.print_departed, thumbnail = true))
        for (id in listOf(R.drawable.family, R.drawable.marian, R.drawable.luminous)) {
            cache.load(resources, id, thumbnail = false)
        }
        assertTrue(cache.evictionCount() > 0)
        assertTrue(cache.size() <= cache.maxSize())
    }
}
