package app.prayerbook.design

import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import prayerbook.pack.Seal

class DevicePaletteTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun deviceAccentsAndNeutralReadingSurfaces() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        for (dark in listOf(false, true)) {
            val system = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            val scheme = readingScheme(dark, false, system)
            assertEquals(system.primary, scheme.primary)
            assertEquals(system.onPrimary, scheme.onPrimary)
            assertEquals(system.primaryContainer, scheme.primaryContainer)
            assertEquals(system.onPrimaryContainer, scheme.onPrimaryContainer)
            assertEquals(system.secondaryContainer, scheme.secondaryContainer)
            assertEquals(readingScheme(dark, false).surface, scheme.surface)
        }
    }

    @Test fun everyStudioSealHasPackagedArtwork() {
        for (seal in Seal.entries) assertNotNull(context.getDrawable(seal.illustration))
    }
}
