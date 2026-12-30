package app.prayerbook.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.GuideMode
import app.prayerbook.data.GuideOptions
import app.prayerbook.design.*
import app.prayerbook.model.PrayerModel

@Composable
internal fun GuideMode.title() = when (this) {
    GuideMode.SILENT -> words("Silent", "Tahimik")
    GuideMode.TOGETHER -> words("Pray with me", "Sabay tayo")
    GuideMode.LEAD -> words("Lead me", "Gabayan ako")
}

internal val GuideMode.symbol: Int
    get() = when (this) {
        GuideMode.SILENT -> R.drawable.ic_contemplate
        GuideMode.TOGETHER -> R.drawable.ic_audio_lines
        GuideMode.LEAD -> R.drawable.ic_headphones
    }

@Composable
internal fun RosaryModePicker(mode: GuideMode, onSelect: (GuideMode) -> Unit) {
    GuideSegments(GuideMode.entries.map { it.title() }, mode.ordinal,
        icons = GuideMode.entries.map { it.symbol }) { onSelect(GuideMode.entries[it]) }
}

/** Keep the three voice choices and the shorter pace/duration choices visually related. */
@Composable
internal fun GuideSegments(
    labels: List<String>, selected: Int, icons: List<Int>? = null, onSelect: (Int) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
        val minimum = when (labels.size) {
            5 -> 50.dp
            4 -> 76.dp
            else -> 98.dp
        }
        val stacked = maxWidth < minimum * labels.size * LocalDensity.current.fontScale + Space.hair * labels.lastIndex
        val gap = Arrangement.spacedBy(3.dp)
        if (stacked) {
            Column(verticalArrangement = gap) {
                labels.forEachIndexed { i, label ->
                    GuideSegment(label, i == selected, i, labels.lastIndex, icons?.get(i), true,
                        Modifier.fillMaxWidth()) { onSelect(i) }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = gap) {
                labels.forEachIndexed { i, label ->
                    GuideSegment(label, i == selected, i, labels.lastIndex, icons?.get(i), false,
                        Modifier.weight(1f).fillMaxHeight()) { onSelect(i) }
                }
            }
        }
    }
}

@Composable
private fun GuideSegment(
    label: String, selected: Boolean, index: Int, last: Int, icon: Int?,
    stacked: Boolean, modifier: Modifier, onSelect: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val color by animateColorAsState(if (selected) colors.primaryContainer else colors.surfaceContainer,
        MaterialTheme.motionScheme.fastEffectsSpec(), label = "selection")
    val radius by animateDpAsState(if (selected) 26.dp else 6.dp, MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "selection corners")
    val start = if (index == 0) 24.dp else radius
    val end = if (index == last) 24.dp else radius
    val shape = if (stacked) RoundedCornerShape(start, start, end, end)
        else RoundedCornerShape(start, end, end, start)
    val ink = if (selected) colors.onPrimaryContainer else colors.onSurface
    val control = modifier.heightIn(min = if (icon != null && !stacked) 78.dp else Space.touch)
        .clip(shape).background(color).selectable(selected, role = Role.RadioButton, onClick = onSelect)
        .padding(horizontal = Space.hair, vertical = 6.dp)
    if (stacked) {
        Row(control, verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.CenterHorizontally)) {
            if (icon != null) Symbol(icon, 22.dp, ink)
            Text(label, style = Type.action, color = ink, textAlign = TextAlign.Center)
        }
    } else {
        Column(control, horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Space.small, Alignment.CenterVertically)) {
            if (icon != null) Symbol(icon, 23.dp, ink)
            Text(label, style = Type.action, color = ink, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun RosaryPlaybackSheet(model: PrayerModel, dismiss: () -> Unit) {
    // A draft avoids changing the current cue or restarting its timer while exploring choices.
    val opened = remember { model.settings.value }
    var guide by remember { mutableStateOf(opened.guide) }
    var vibrate by remember { mutableStateOf(opened.rosary.vibrate) }
    GuideEditor(words("Playback settings", "Mga setting ng gabay"), dismiss, save = {
        val edited = guide
        val feedback = vibrate
        model.update { current ->
            current.copy(
                guide = current.guide.applyEdits(opened.guide, edited),
                rosary = if (feedback != opened.rosary.vibrate) current.rosary.copy(vibrate = feedback) else current.rosary,
            )
        }
    }) {
        RosaryModePicker(guide.mode) { guide = guide.copy(mode = it) }
        GuideHeading(words("Narration speed", "Bilis ng gabay"))
        SpeedSegments(guide.speed) { guide = guide.copy(speed = it) }
        ResponseTime(guide.responseSeconds) { guide = guide.copy(responseSeconds = it) }
        GuideHeading(words("Between prayers", "Sa pagitan ng mga dasal"))
        GuideSegments(listOf(words("Brief", "Maikli"), "Natural", words("Unhurried", "Marahan")), guide.gap) {
            guide = guide.copy(gap = it)
        }
        GuideHeading(words("Between mysteries", "Sa pagitan ng mga misteryo"))
        GuideSegments(listOf(words("Continue", "Ituloy"), words("Pause", "Sandali"), words("Wait for me", "Hintayin ako")),
            guide.between) { guide = guide.copy(between = it) }
        GuideHeading(words("Background sound", "Tunog sa likuran"))
        SoundSegments(guide.sound) { guide = guide.copy(sound = it) }
        Spacer(Modifier.height(Space.small))
        SettingSwitch(words("Feel each bead", "Pagyanig sa bawat butil"), vibrate) { vibrate = it }
    }
}

@Composable
internal fun RosaryQuickSheet(model: PrayerModel, speed: Boolean, dismiss: () -> Unit) {
    val opened = remember(speed) { model.settings.value.guide }
    var guide by remember(speed) { mutableStateOf(opened) }
    val title = if (speed) words("Narration speed", "Bilis ng gabay") else words("Sound", "Tunog")
    GuideEditor(title, dismiss, save = {
        val edited = guide
        model.update { it.copy(guide = it.guide.applyEdits(opened, edited)) }
    }) {
        if (speed) SpeedSegments(guide.speed) { guide = guide.copy(speed = it) }
        else SoundSegments(guide.sound) { guide = guide.copy(sound = it) }
    }
}

@Composable
private fun GuideHeading(title: String) {
    Text(title, Modifier.padding(top = Space.edge, bottom = Space.small).semantics { heading() }, style = Type.strong)
}

@Composable
private fun SpeedSegments(selected: Float, change: (Float) -> Unit) {
    val speeds = GuideOptions.speeds
    GuideSegments(speeds.map(::speedLabel), speeds.indexOf(selected)) { change(speeds[it]) }
}

@Composable
private fun SoundSegments(selected: Int, change: (Int) -> Unit) {
    val labels = listOf(words("Voice only", "Boses lang"), words("Chapel", "Kapilya"), words("Instrumental", "Musika"))
    GuideSegments(labels, selected, onSelect = change)
}

@Composable
private fun GuideEditor(title: String, dismiss: () -> Unit, save: () -> Unit, content: @Composable () -> Unit) {
    OptionsSheet(onDismissRequest = dismiss) {
        // Keep Done within reach, unless the keyboard or a short landscape window needs the whole sheet.
        BoxWithConstraints(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Space.edge)
            .padding(bottom = Space.small).semantics { paneTitle = title }) {
            val limited = maxHeight < 300.dp * LocalDensity.current.fontScale
            val scroll = rememberScrollState()
            Column(if (limited) Modifier.verticalScroll(scroll) else Modifier) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, Modifier.weight(1f).semantics { heading() },
                        style = if (enlargedText) Type.strong else Type.title)
                    RoundAction(R.drawable.ic_x, words("Close", "Isara"), tonal = false, action = dismiss)
                }
                Spacer(Modifier.height(Space.gap))
                Column(if (limited) Modifier else Modifier.weight(1f, fill = false).verticalScroll(scroll)) {
                    content()
                }
                Spacer(Modifier.height(Space.gap))
                Button(onClick = { save(); dismiss() }, modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp)) {
                    Text(words("Done", "Tapos na"), style = Type.strong)
                    Spacer(Modifier.width(Space.small))
                    Symbol(R.drawable.ic_check)
                }
            }
        }
    }
}

@Composable
private fun ResponseTime(seconds: Int, onChange: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val container = Modifier.padding(top = Space.row).fillMaxWidth()
        .background(colors.surfaceContainerHigh, Space.corner).padding(horizontal = Space.gap, vertical = Space.small)
    val title: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier) {
            Text(words("Time to respond", "Oras sa pagtugon"), style = Type.strong)
            Text(words("In Lead me", "Sa Gabayan ako"), style = Type.detail, color = colors.onSurfaceVariant)
        }
    }
    val controls: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = { onChange(seconds - 1) }, enabled = seconds > GuideOptions.responseRange.first,
                modifier = Modifier.size(Space.touch)) {
                Symbol(R.drawable.ic_pace_minus, label = words("Shorter", "Paikliin"))
            }
            Text("$seconds s", Modifier.widthIn(min = 56.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = Type.strong, textAlign = TextAlign.Center)
            FilledTonalIconButton(onClick = { onChange(seconds + 1) }, enabled = seconds < GuideOptions.responseRange.last,
                modifier = Modifier.size(Space.touch)) {
                Symbol(R.drawable.ic_pace_plus, label = words("Longer", "Habaan"))
            }
        }
    }
    if (compactRows) {
        Column(container, horizontalAlignment = Alignment.CenterHorizontally) {
            title(Modifier.fillMaxWidth())
            controls()
        }
    } else {
        Row(container, verticalAlignment = Alignment.CenterVertically) {
            title(Modifier.weight(1f))
            controls()
        }
    }
}
