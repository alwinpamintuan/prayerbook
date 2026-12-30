package app.prayerbook.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.lightColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import prayerbook.pack.Seal

/** Token-level checks. Photos, device colors and font scaling also need rendered checks. */
class ReadabilityTest {
    private fun checkPair(label: String, foreground: Color, background: Color, minimum: Double) {
        val a = foreground.luminance().toDouble()
        val b = background.luminance().toDouble()
        val ratio = (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
        println("$label $ratio")
        assertTrue("$label contrast $ratio is below $minimum", ratio >= minimum)
    }

    @Test fun textAndControlsAreLegibleInBothModes() {
        for (dark in listOf(true, false)) for (high in listOf(true, false)) {
            val colors = readingScheme(dark, high)
            for (surface in listOf(colors.surface, colors.surfaceContainer)) {
                checkPair("prayer", colors.onSurface, surface, 7.0)
                checkPair("response", colors.primary, surface, if (high) 7.0 else 4.5)
                checkPair("metadata", colors.onSurfaceVariant, surface, 4.5)
            }
            checkPair("button", colors.onPrimary, colors.primary, if (high) 7.0 else 4.5)
            checkPair("library player", colors.onPrimaryContainer, colors.primaryContainer, 4.5)
            checkPair("active tab", colors.onSecondaryContainer, colors.secondaryContainer, 4.5)
        }
    }

    @Test fun deviceAccentsRetainTheirPairsButNeverTintThePaper() {
        val device = lightColorScheme(primary = Color(0xFF006247), onPrimary = Color.White)
        val applied = readingScheme(false, false, device)
        assertEquals(device.primary, applied.primary)
        assertEquals(device.onPrimary, applied.onPrimary)
        val brand = readingScheme(false, false)
        assertEquals(brand.surface, applied.surface)
        val unsafe = device.copy(primary = Color.White)
        assertEquals(brand.primary, readingScheme(false, false, unsafe).primary)
        val flat = device.copy(onPrimaryContainer = device.primaryContainer)
        assertEquals(brand.primaryContainer, readingScheme(false, false, flat).primaryContainer)
    }

    @Test fun everyAlbumHasItsOwnPrint() {
        assertEquals(Seal.entries.size, Seal.entries.map { it.illustration }.distinct().size)
    }
}
