package app.prayerbook.design

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.prayerbook.R
import app.prayerbook.data.Appearance
import app.prayerbook.data.PrayerSize
import app.prayerbook.data.Preferences
import prayerbook.core.Language

object Space {
    val hair = 4.dp
    val small = 8.dp
    val gap = 12.dp
    val row = 16.dp
    val edge = 20.dp
    val section = 24.dp
    val touch = 48.dp
    val corner = RoundedCornerShape(22.dp)
    val floating = RoundedCornerShape(38.dp)
    val large = RoundedCornerShape(30.dp)
    val joined = RoundedCornerShape(6.dp)
}

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
class TextStyles(private val clear: Boolean, size: PrayerSize) {
    private val uiFont = if (clear) R.font.atkinson else R.font.manrope
    private fun weight(role: FontWeight, axis: Int) =
        Font(uiFont, role, variationSettings = FontVariation.Settings(FontVariation.weight(axis)))
    private val sans = FontFamily(
        weight(FontWeight.Normal, if (clear) 500 else 470),
        weight(FontWeight.Medium, if (clear) 600 else 620),
        weight(FontWeight.Bold, if (clear) 700 else 740)
    )
    private val face = if (clear) sans else FontFamily(
        Font(R.font.lora, variationSettings = FontVariation.Settings(FontVariation.weight(480))),
        Font(R.font.lora, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(570))),
        Font(R.font.lora_italic, style = FontStyle.Italic, variationSettings = FontVariation.Settings(FontVariation.weight(500)))
    )

    // Compose supplies the metrics for all 15 pairs. Only tune the roles that need our font's spacing.
    private val base = Typography(fontFamily = sans)
    private fun heading(role: TextStyle) = role.copy(fontWeight = FontWeight.Bold,
        letterSpacing = if (clear) 0.sp else (-.025).em, lineBreak = LineBreak.Heading)

    val material = base.copy(
        headlineLargeEmphasized = heading(base.headlineLargeEmphasized),
        headlineSmallEmphasized = heading(base.headlineSmallEmphasized),
        titleLargeEmphasized = heading(base.titleLargeEmphasized),
        titleMedium = base.titleMedium.copy(letterSpacing = 0.sp),
        bodyLarge = base.bodyLarge.copy(letterSpacing = 0.sp),
        bodyMedium = base.bodyMedium.copy(letterSpacing = 0.sp)
    )

    val banner = material.headlineLargeEmphasized
    val title = material.headlineSmallEmphasized
    val section = material.titleLargeEmphasized
    val strong = material.titleMedium.copy(lineBreak = LineBreak.Heading)
    val body = material.bodyLarge
    val detail = if (clear) material.bodyLarge else material.bodyMedium
    val label = material.labelLarge
    val action = material.labelLargeEmphasized
    val navigation = material.labelMedium.copy(letterSpacing = 0.sp)
    val navigationSelected = material.labelMediumEmphasized.copy(letterSpacing = 0.sp)
    val counter = label.copy(fontFeatureSettings = "tnum")

    val hero = material.headlineLarge.copy(fontFamily = face, fontWeight = FontWeight.Normal,
        lineHeight = 1.12.em, letterSpacing = if (clear) 0.sp else (-.025).em)
    val amen = hero.copy(fontSize = material.displayMedium.fontSize, lineHeight = material.displayMedium.lineHeight)
    val compactHero = hero.copy(fontSize = material.headlineMedium.fontSize)
    val smallHero = hero.copy(fontSize = material.headlineSmall.fontSize)
    val coverEmphasis = SpanStyle(fontStyle = if (clear) FontStyle.Normal else FontStyle.Italic)
    val prayer = body.copy(fontFamily = face, fontSize = when (size) {
        PrayerSize.COMPACT -> body.fontSize
        PrayerSize.STANDARD -> 20.sp
        PrayerSize.LARGE -> 27.sp
        PrayerSize.EXTRA -> 32.sp
    }, lineHeight = 1.5.em, lineBreak = LineBreak.Paragraph)
    val supportingPrayer = prayer.copy(
        fontSize = maxOf(body.fontSize.value, prayer.fontSize.value - 2f).sp,
        lineHeight = 1.4.em,
    )
    val response = prayer.copy(fontWeight = FontWeight.Bold)
    val focusPrayer = if (size == PrayerSize.STANDARD) prayer.copy(fontSize = 22.sp) else prayer
    val focusResponse = focusPrayer.copy(fontWeight = FontWeight.Medium)
    val amenLarge = amen.copy(fontSize = material.displayLarge.fontSize, lineHeight = material.displayLarge.lineHeight)
    // The brief Chaplet response can be read at a distance with the phone set down.
    val distancePrayer = if (prayer.fontSize.value < 27f) prayer.copy(fontSize = 27.sp, lineHeight = 40.sp) else prayer
    val distanceResponse = distancePrayer.copy(fontWeight = FontWeight.Bold)
    // Lora Italic is already set to 500. Avoid synthesizing bold over the italic cut.
    val ritualResponse = if (clear || size == PrayerSize.EXTRA) distanceResponse
        else distancePrayer.copy(fontStyle = FontStyle.Italic)
}

private val LocalStyles = staticCompositionLocalOf { TextStyles(false, PrayerSize.STANDARD) }
val Type: TextStyles @Composable get() = LocalStyles.current

/** Reflow controls before a long label competes with adjacent actions. */
val enlargedText: Boolean @Composable get() = LocalDensity.current.fontScale >= 1.5f

/** A row of filters or three captioned shortcuts needs room for the full labels. */
val compactRows: Boolean @Composable get() = !fitsTextRow(360.dp)

/** Budget room for text and surrounding controls before shrinking the supporting artwork. */
@Composable
internal fun fitsTextRow(minimumWidth: Dp): Boolean = with(LocalDensity.current) {
    LocalWindowInfo.current.containerSize.width.toDp() >= minimumWidth * fontScale
}

val pageHeading: TextStyle @Composable get() = if (enlargedText) Type.section else Type.banner

val LocalLanguage = staticCompositionLocalOf { Language.EN }
val LocalContrast = staticCompositionLocalOf { false }
@Composable fun words(en: String, fil: String) = if (LocalLanguage.current == Language.EN) en else fil

@Composable
fun PrayerTheme(prefs: Preferences, content: @Composable () -> Unit) {
    val contrast = prefs.highContrast
    val styles = remember(prefs.clearType, prefs.prayerSize) { TextStyles(prefs.clearType, prefs.prayerSize) }
    val dark = when (prefs.appearance) {
        Appearance.SYSTEM -> isSystemInDarkTheme()
        Appearance.DARK -> true
        Appearance.LIGHT -> false
    }
    val scheme = prayerColors(dark, prefs.deviceColors, contrast)
    MaterialExpressiveTheme(colorScheme = scheme, motionScheme = MotionScheme.expressive(),
        shapes = Shapes(medium = Space.corner, large = Space.large, extraLarge = Space.floating),
        typography = styles.material) {
        CompositionLocalProvider(LocalStyles provides styles, LocalPrints provides remember { PrintCache() },
            LocalLanguage provides prefs.language, LocalContrast provides contrast,
            LocalContentColor provides scheme.onSurface, content = content)
    }
}

@Composable
fun Backdrop(content: @Composable BoxScope.() -> Unit) {
    // Consume side cutouts once, before centering the column. Otherwise only the app bar
    // accounts for a camera cutout in landscape, shifting its title away from the list.
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
        Box(Modifier.widthIn(max = 680.dp).fillMaxSize().align(androidx.compose.ui.Alignment.TopCenter), content = content)
    }
}
