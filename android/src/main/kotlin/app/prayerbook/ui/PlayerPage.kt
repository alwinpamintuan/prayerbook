package app.prayerbook.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import app.prayerbook.R
import app.prayerbook.data.PrayerSize
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.playback.NowPlaying
import prayerbook.core.Voice

@Composable
fun PlayerPage(actions: Actions, stars: Set<String>, prefs: Preferences) {
    val now by actions.model.playback.state.collectAsStateWithLifecycle()
    val item = now.item ?: return
    key(item) {
        PlayerContent(actions, item, now, stars, prefs)
    }
}

@Composable
private fun PlayerContent(
    actions: Actions,
    item: Item,
    now: NowPlaying,
    stars: Set<String>,
    prefs: Preferences,
) {
    val player = actions.controller
    val interaction = rememberPlayerInteractions(player)
    val active = item.cueAt(interaction.position(now.position)).coerceAtMost(item.cues.lastIndex)

    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
        val compact = maxHeight < 580.dp || enlargedText || maxWidth < 340.dp
        val wide = maxHeight < 500.dp && maxWidth >= 540.dp
        val controls: @Composable () -> Unit = {
            PlaybackControls(interaction, now, prefs, compact) {
                actions.model.update(prefs.copy(music = !prefs.music))
            }
        }
        Column(Modifier.fillMaxSize()) {
            val title = when {
                compact -> item.title
                item.video -> words("Video", "Bidyo")
                item.guided -> words("Guided prayer", "May gabay na dasal")
                else -> words("Now playing", "Pinapatugtog")
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = Space.small, vertical = if (compact) 0.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = actions.model::back, modifier = Modifier.rotate(90f)) {
                    Symbol(R.drawable.ic_chevron_right, 26.dp, label = words("Back", "Bumalik"))
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (!interaction.following) {
                        TextButton(onClick = { interaction.following = true }) {
                            Symbol(R.drawable.ic_audio_lines, 18.dp)
                            Spacer(Modifier.width(Space.small))
                            Text(words("Follow audio", "Sundan ang tinig"), style = Type.label)
                        }
                    } else {
                        Text(title, style = Type.strong, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() })
                    }
                }
                if (compact) Favorite(item, stars, actions.model)
                IconButton(onClick = { interaction.sheet = PlayerSheet.Playback }, modifier = Modifier.rotate(90f)) {
                    Symbol(R.drawable.ic_ellipsis_vertical, 22.dp,
                        label = words("Playback options", "Mga opsyon sa pakikinig"))
                }
            }
            if (now.error) {
                Text(words("Couldn’t open this recording.", "Hindi mabuksan ang rekording."),
                    Modifier.padding(horizontal = Space.edge), color = MaterialTheme.colorScheme.error)
            }
            Row(Modifier.weight(1f)) {
                PlayerMedia(item, player, prefs, compact, Modifier.weight(1f),
                    favorite = { Favorite(item, stars, actions.model) }) {
                    Guidance(item, active, prefs, interaction)
                }
                if (wide) Box(Modifier.width(280.dp).align(Alignment.CenterVertically)) { controls() }
            }
            if (!wide) controls()
        }
    }
    interaction.sheet?.let {
        PlaybackSheet(it, item, actions.model, prefs, interaction.repeat, interaction::toggleRepeat,
            openReading = { interaction.sheet = PlayerSheet.Reading }) {
            interaction.sheet = null
        }
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
private fun PlayerMedia(
    item: Item,
    player: Player?,
    prefs: Preferences,
    compact: Boolean,
    modifier: Modifier,
    favorite: @Composable () -> Unit,
    guidance: @Composable ColumnScope.() -> Unit,
) {
    val hasText = item.cues.isNotEmpty() && !item.video
    BoxWithConstraints(modifier.fillMaxHeight().padding(horizontal = Space.small)) {
        // Reserve the legible area first. At large sizes the picture yields to the words.
        val textHeight = when (prefs.prayerSize) {
            PrayerSize.COMPACT -> 180.dp
            PrayerSize.STANDARD -> 230.dp
            PrayerSize.LARGE -> 310.dp
            PrayerSize.EXTRA -> 390.dp
        } * LocalDensity.current.fontScale
        val artHeight = (maxHeight - textHeight - 92.dp).coerceAtMost(210.dp)
        Column(Modifier.fillMaxSize()) {
            if (item.video) {
                AndroidView(factory = { context -> PlayerView(context).apply { useController = false } },
                    modifier = Modifier.fillMaxWidth().weight(1f), update = { it.player = player },
                    onRelease = { it.player = null })
            } else if (!hasText || (!compact && artHeight >= 96.dp)) {
                val art = if (hasText) Modifier.height(artHeight) else Modifier.weight(1f)
                Artwork(item.artwork, art.fillMaxWidth().padding(horizontal = Space.gap).sharedArtwork("audio/${item.id}")
                    .clip(Space.large), item.cover, BiasAlignment(0f, -.3f))
            }
            if (!compact) {
                Row(Modifier.fillMaxWidth().padding(horizontal = Space.gap, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.title, style = Type.title,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(item.subtitle, style = Type.detail, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(Modifier.offset(x = Space.gap)) { favorite() }
                }
            }
            if (hasText) guidance()
        }
    }
}

@Composable
private fun ColumnScope.Guidance(
    item: Item,
    active: Int,
    prefs: Preferences,
    interaction: PlayerInteractions,
) {
    val list = rememberLazyListState()
    val dragging by list.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(dragging) {
        if (dragging && item.guided) interaction.following = false
    }
    LaunchedEffect(active, interaction.following, prefs.prayerSize, prefs.clearType) {
        if (interaction.following && active >= 0) list.animateScrollToItem(active)
    }
    val scheme = MaterialTheme.colorScheme
    val marker = with(LocalDensity.current) { Type.prayer.fontSize.toDp() }
    LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = list,
        verticalArrangement = Arrangement.spacedBy(Space.row)) {
        itemsIndexed(item.cues) { index, cue ->
            val current = item.guided && active == index
            val color by animateColorAsState(when {
                item.guided && !current -> scheme.onSurfaceVariant
                current && cue.voice == Voice.RESPONSE -> scheme.primary
                else -> scheme.onSurface
            }, animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(), label = "spoken line")
            val action = if (item.guided) Modifier.press { interaction.seek(item.times[index]) }
                .semantics { selected = current } else Modifier
            val emphasis by animateFloatAsState(
                if (current) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "spoken cue")
            Box(Modifier.fillMaxWidth().then(action).heightIn(min = if (item.guided) Space.touch else 0.dp)) {
                Spacer(Modifier.padding(top = marker * .25f).width(3.dp).height(marker)
                    .graphicsLayer { scaleY = emphasis; alpha = emphasis.coerceIn(0f, 1f) }
                    .background(scheme.primary, Space.corner))
                Column(Modifier.fillMaxWidth().padding(horizontal = Space.gap)) {
                    if (item.guided && item.id != "hail-mary" && cue.title.isNotBlank()) {
                        Text(cue.title, style = Type.label, color = color)
                    }
                    if (cue.bead in 1..10) Beads(cue.bead)
                    Text(cue.text, style = if (cue.voice == Voice.RESPONSE) Type.response else Type.prayer, color = color)
                }
            }
        }
    }
}
