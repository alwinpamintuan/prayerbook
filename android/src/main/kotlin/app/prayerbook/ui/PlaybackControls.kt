package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.model.clockText
import app.prayerbook.playback.NowPlaying

internal val Item.hasMusic get() = !video && (guided || music != null)
internal fun speedLabel(speed: Float) = speed.toString().removeSuffix(".0") + "×"

@Composable
internal fun PlaybackControls(
    interaction: PlayerInteractions,
    now: NowPlaying,
    prefs: Preferences,
    compact: Boolean,
    toggleMusic: () -> Unit,
) {
    val item = now.item ?: return
    val position = interaction.position(now.position)
    val duration = now.duration.coerceAtLeast(1)
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(horizontal = if (compact) Space.gap else Space.edge)
        .padding(bottom = if (compact) 0.dp else 10.dp)) {
        FineSlider(
            value = position.coerceIn(0, duration).toFloat(),
            label = words("Playback position", "Puwesto sa rekording"),
            onValueChange = { interaction.preview = it },
            onValueChangeFinished = interaction::finishSeek,
            valueRange = 0f..duration.toFloat(),
            enabled = now.duration > 0,
            wavy = true,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(clockText(position), style = Type.counter, color = colors.onSurfaceVariant)
            Text(clockText(now.duration), style = Type.counter, color = colors.onSurfaceVariant)
        }
        val showSpeed = !compact && !item.video
        Row(Modifier.fillMaxWidth().padding(vertical = if (compact) 4.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (showSpeed) Arrangement.SpaceBetween else Arrangement.SpaceEvenly) {
            if (showSpeed) {
                val label = words("Playback speed", "Bilis ng pagbigkas")
                TextButton(onClick = { interaction.sheet = PlayerSheet.Playback },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.width(Space.touch).heightIn(min = Space.touch)
                        .semantics { contentDescription = label }) {
                    Text(speedLabel(prefs.speed), style = Type.counter, color = colors.onSurface)
                }
            }
            IconButton(onClick = { interaction.seek(now.position - 5_000) }, enabled = now.duration > 0) {
                Symbol(R.drawable.ic_back_five, 32.dp,
                    label = words("Back five seconds", "Bumalik ng limang segundo"))
            }
            Button(
                onClick = interaction::togglePlay,
                enabled = interaction.connected,
                modifier = if (compact) Modifier.size(76.dp, 56.dp) else Modifier.size(90.dp, 76.dp),
                shapes = ButtonDefaults.shapes(if (now.playing) Space.corner else CircleShape, Space.joined),
                contentPadding = PaddingValues(0.dp),
            ) {
                ChangingSymbol(if (now.playing) R.drawable.ic_pause else R.drawable.ic_play, 32.dp,
                    label = if (now.playing) words("Pause", "Ihinto") else words("Play", "Patugtugin"))
            }
            IconButton(onClick = { interaction.seek((now.position + 5_000).coerceAtMost(duration)) }, enabled = now.duration > 0) {
                Symbol(R.drawable.ic_forward_five, 32.dp,
                    label = words("Forward five seconds", "Isulong ng limang segundo"))
            }
            if (showSpeed) {
                FilledTonalIconToggleButton(
                    checked = interaction.repeat,
                    modifier = Modifier.size(Space.touch),
                    onCheckedChange = { interaction.toggleRepeat() },
                    enabled = interaction.connected,
                    colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                        containerColor = colors.surface,
                        contentColor = colors.onSurface,
                        checkedContainerColor = colors.secondaryContainer,
                        checkedContentColor = colors.onSecondaryContainer,
                    ),
                ) {
                    Symbol(R.drawable.ic_repeat, label = words("Repeat", "Ulitin"))
                }
            }
        }
        if (!compact && !item.video) {
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                if (item.hasMusic) {
                    val ink = if (prefs.music) colors.primary else colors.onSurfaceVariant
                    TextButton(onClick = toggleMusic, modifier = Modifier.semantics { selected = prefs.music }) {
                        Symbol(R.drawable.ic_music_note, 18.dp, ink)
                        Spacer(Modifier.width(Space.small))
                        Text(if (prefs.music) words("Music on", "May musika") else words("Music off", "Walang musika"),
                            color = ink, style = Type.label)
                    }
                }
                if (item.cues.isNotEmpty()) {
                    TextButton(onClick = { interaction.sheet = PlayerSheet.Reading }) {
                        Symbol(R.drawable.ic_type, 18.dp, colors.onSurfaceVariant)
                        Spacer(Modifier.width(Space.small))
                        Text(words("Text size", "Laki ng teksto"), color = colors.onSurfaceVariant, style = Type.label)
                    }
                }
            }
        }
    }
}
