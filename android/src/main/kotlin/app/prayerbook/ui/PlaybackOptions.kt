package app.prayerbook.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlin.math.roundToInt
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.model.PrayerModel

internal enum class PlayerSheet { Playback, Reading }

@Composable
internal fun PlaybackSheet(
    sheet: PlayerSheet,
    item: Item,
    model: PrayerModel,
    prefs: Preferences,
    repeat: Boolean,
    toggleRepeat: () -> Unit,
    openReading: () -> Unit,
    dismiss: () -> Unit,
) {
    OptionsSheet(onDismissRequest = dismiss) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .navigationBarsPadding().padding(bottom = Space.section)) {
            if (sheet == PlayerSheet.Playback) {
                Section(words("Playback options", "Mga opsyon sa pakikinig"))
                PlaybackPreferences(model, prefs, musicAvailable = item.hasMusic, speedAvailable = !item.video) {
                    SettingSwitch(words("Repeat", "Ulitin"), repeat) { toggleRepeat() }
                }
                if (!item.video && item.cues.isNotEmpty()) {
                    Spacer(Modifier.height(Space.gap))
                    Line(words("Reading options", "Mga opsyon sa pagbasa"), prefs.prayerSize.title(),
                        R.drawable.ic_type, segment = Space.corner, action = openReading)
                }
            } else {
                Section(words("Reading options", "Mga opsyon sa pagbasa"))
                ReadingOptions(prefs, model::update)
            }
            Primary(words("Done", "Tapos"), R.drawable.ic_check,
                Modifier.padding(horizontal = Space.edge).padding(top = Space.row).fillMaxWidth(), dismiss)
        }
    }
}

@Composable
internal fun PlaybackPreferences(
    model: PrayerModel, prefs: Preferences, musicAvailable: Boolean,
    speedAvailable: Boolean = true, extra: @Composable () -> Unit = {}
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge),
        verticalArrangement = Arrangement.spacedBy(Space.gap)) {
        if (speedAvailable) {
            Text(words("Playback speed", "Bilis ng pagbigkas"), style = Type.strong)
            SpeedChoices(prefs.speed) { model.update { current -> current.copy(speed = it) } }
        }
        extra()
        if (musicAvailable) MusicControls(model, prefs)
    }
}

@Composable
private fun SpeedChoices(selected: Float, onChange: (Float) -> Unit) {
    val speeds = remember { listOf(.75f, .9f, 1f, 1.1f, 1.25f, 1.5f) }
    ChoiceGrid(speeds, 88.dp, selected, label = { speedLabel(it) }, onChange = onChange)
}

@Composable
private fun MusicControls(model: PrayerModel, prefs: Preferences) {
    SettingSwitch(words("Background music", "Musika habang nagdarasal"), prefs.music) {
        model.update { current -> current.copy(music = it) }
    }
    AnimatedVisibility(prefs.music, label = "music volume") {
        var adjusting by remember { mutableStateOf<Float?>(null) }
        val volume = adjusting ?: prefs.musicVolume
        val label = words("Music volume", "Lakas ng musika")
        Column {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
                Text(label, Modifier.weight(1f), style = Type.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${(volume * 100).roundToInt()}%", style = Type.counter, color = MaterialTheme.colorScheme.primary)
            }
            FineSlider(volume, { adjusting = it }, label, onValueChangeFinished = {
                adjusting?.let { model.update { current -> current.copy(musicVolume = it) } }
                adjusting = null
            })
        }
    }
}
