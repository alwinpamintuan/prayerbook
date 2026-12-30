package app.prayerbook.design

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

@Composable
internal fun prayerColors(dark: Boolean, deviceColors: Boolean, highContrast: Boolean): ColorScheme {
    val context = LocalContext.current
    // Resource overlays (including a changed wallpaper palette) invalidate the configuration.
    return remember(context, LocalConfiguration.current, dark, deviceColors, highContrast) {
        val device = if (deviceColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else null
        readingScheme(dark, highContrast, device)
    }
}

private val lilacDark = darkColorScheme(
    primary = Color(0xFFCCBBFF), onPrimary = Color(0xFF311862),
    primaryContainer = Color(0xFF393051), onPrimaryContainer = Color(0xFFE3D8FF),
    secondaryContainer = Color(0xFF393051), onSecondaryContainer = Color(0xFFE3D8FF)
)

private val lilacLight = lightColorScheme(
    primary = Color(0xFF6443AD), onPrimary = Color.White,
    primaryContainer = Color(0xFFE8DFFF), onPrimaryContainer = Color(0xFF422376),
    secondaryContainer = Color(0xFFE8DFFF), onSecondaryContainer = Color(0xFF422376)
)

private fun readable(foreground: Color, background: Color, minimum: Float): Boolean {
    val a = foreground.luminance() + .05f
    val b = background.luminance() + .05f
    return maxOf(a, b) >= minOf(a, b) * minimum
}

/** Keep chromatic roles from Android while providing a neutral page, chrome and text hierarchy. */
internal fun readingScheme(dark: Boolean, highContrast: Boolean, device: ColorScheme? = null): ColorScheme {
    val fallback = if (dark) lilacDark else lilacLight
    val paper = when {
        highContrast -> if (dark) Color.Black else Color.White
        dark -> Color(0xFF0C0C0F)
        else -> Color(0xFFFDFCFA)
    }
    val ink = if (dark) Color(0xFFFBFAFB) else Color(0xFF151518)
    val body = if (dark) Color(0xFF1B1B20) else Color(0xFFEFEEED)
    val raised = if (dark) Color(0xFF27272C) else Color(0xFFE6E5E6)
    val accent = device?.takeIf {
        readable(it.primary, body, 4.5f) && readable(it.onPrimary, it.primary, 4.5f) &&
            readable(it.onPrimaryContainer, it.primaryContainer, 4.5f) &&
            readable(it.onSecondaryContainer, it.secondaryContainer, 4.5f)
    } ?: fallback
    // The same roles label the spoken response and the filled controls. Strengthen both together.
    val strong = highContrast && (!readable(accent.primary, body, 7f) ||
        !readable(accent.onPrimary, accent.primary, 7f))
    val primary = if (strong) (if (dark) Color(0xFFD9CFFF) else Color(0xFF492687)) else accent.primary
    return accent.copy(
        primary = primary, onPrimary = if (strong) paper else accent.onPrimary,
        background = paper, onBackground = ink, surface = paper, onSurface = ink,
        surfaceDim = paper, surfaceBright = body, surfaceContainerLowest = paper,
        surfaceContainerLow = if (dark) Color(0xFF141416) else Color(0xFFF6F5F4),
        surfaceContainer = body, surfaceContainerHigh = body, surfaceContainerHighest = raised,
        surfaceVariant = raised, surfaceTint = Color.Transparent,
        onSurfaceVariant = if (highContrast) ink else if (dark) Color(0xFFB7B6BF) else Color(0xFF55545D),
        outline = if (highContrast) ink else if (dark) Color(0xFF94939D) else Color(0xFF65646A),
        outlineVariant = if (dark) Color(0xFF414147) else Color(0xFFD6D6D9)
    )
}
