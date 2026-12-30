package app.prayerbook.ui

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.Appearance
import app.prayerbook.data.Preferences
import app.prayerbook.design.*

@Composable
internal fun AppearanceOptions(prefs: Preferences, update: ((Preferences) -> Preferences) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val light = prayerColors(false, prefs.deviceColors, prefs.highContrast)
    val dark = prayerColors(true, prefs.deviceColors, prefs.highContrast)
    BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
        if (maxWidth < 352.dp || LocalDensity.current.fontScale > 1.1f) {
            Column {
                for (mode in Appearance.entries) {
                    RadioRow(mode.title(), prefs.appearance == mode) { update { it.copy(appearance = mode) } }
                }
            }
        } else {
            Row(Modifier.padding(horizontal = Space.edge), horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
                for (mode in Appearance.entries) {
                    val selected = prefs.appearance == mode
                    val border by animateColorAsState(if (selected) colors.primary else colors.outlineVariant,
                        MaterialTheme.motionScheme.fastEffectsSpec(), label = "appearance selection")
                    Column(Modifier.weight(1f).clip(Space.corner)
                        .selectable(selected, role = Role.RadioButton) { update { it.copy(appearance = mode) } }
                        .padding(bottom = Space.small),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Space.small)) {
                        // The System tile shows one continuous preview split between the two live palettes.
                        Box(Modifier.fillMaxWidth().aspectRatio(.8f).clip(Space.corner)
                            .border(if (selected) 3.dp else 1.dp, border, Space.corner)) {
                            ThemeSample(if (mode == Appearance.DARK) dark else light)
                            if (mode == Appearance.SYSTEM) ThemeSample(dark, split = true)
                        }
                        Text(mode.title(), style = if (selected) Type.action else Type.label)
                        RadioButton(selected, onClick = null)
                    }
                }
            }
        }
    }
    if (Build.VERSION.SDK_INT >= 31) {
        Column(Modifier.padding(horizontal = Space.edge).background(colors.surfaceContainer, Space.corner)
            .padding(horizontal = Space.row, vertical = Space.small)) {
            SettingSwitch(words("Use device colors", "Mga kulay ng telepono"), prefs.deviceColors,
                words("Match your wallpaper. Turn off for lilac.", "Itugma sa wallpaper. I-off para sa lila.")) {
                update { current -> current.copy(deviceColors = it) }
            }
        }
    }
}

@Composable
private fun ThemeSample(scheme: ColorScheme, split: Boolean = false) {
    Box(Modifier.fillMaxSize().drawWithContent {
        clipRect(left = if (split) size.width / 2 else 0f) { this@drawWithContent.drawContent() }
    }.background(scheme.surface).padding(Space.gap)) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(Space.small)) {
            Spacer(Modifier.fillMaxWidth(.55f).height(6.dp).background(scheme.onSurface, CircleShape))
            Box(Modifier.fillMaxWidth().weight(1f).background(scheme.secondaryContainer, Space.joined),
                contentAlignment = Alignment.Center) {
                Symbol(R.drawable.ic_book_open, color = scheme.onSecondaryContainer)
            }
            Spacer(Modifier.fillMaxWidth(.8f).height(4.dp).background(scheme.outline, CircleShape))
            Spacer(Modifier.fillMaxWidth().height(Space.row).background(scheme.primary, CircleShape))
        }
    }
}
