package app.prayerbook.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.GuideMode
import app.prayerbook.data.GuideOptions
import app.prayerbook.design.*
import prayerbook.core.Cue
import prayerbook.core.Language
import prayerbook.core.Voice
import kotlin.math.sin

/** The two voices share a stationary page. The timeline moves the emphasis, never the controls. */
@Composable
internal fun GuidedBeadPage(
    cues: List<Cue>, guide: GuideOptions, playing: Boolean, responding: Boolean, secondsLeft: Int,
    onBack: () -> Unit, onSettings: () -> Unit, onMystery: () -> Unit, onBeads: () -> Unit,
    onPrevious: () -> Unit, onNext: () -> Unit, onPlay: () -> Unit, onModes: () -> Unit,
    onSpeed: () -> Unit = onSettings, onSound: () -> Unit = onSettings,
) {
    val first = cues.first()
    val waiting = guide.mode == GuideMode.LEAD && responding
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(bottom = Space.gap)) {
        GuidedHeader(first, onBack, onMystery, onSettings)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val scroll = rememberScrollState()
            val compact = shortPrayerWindow || compactRows
            Column(Modifier.fillMaxWidth().verticalScroll(scroll).heightIn(min = maxHeight)
                .padding(horizontal = Space.edge, vertical = Space.hair),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                if (!enlargedText && this@BoxWithConstraints.maxHeight >= 410.dp) {
                    val height = when {
                        compact -> 54.dp
                        LocalLanguage.current == Language.FIL -> 74.dp
                        else -> 84.dp
                    }
                    GuideWave(playing && !waiting, Modifier.fillMaxWidth().height(height))
                    Spacer(Modifier.height(Space.small))
                }
                Text(first.title, Modifier.semantics { heading() }, textAlign = TextAlign.Center,
                    style = if (compact) Type.compactHero else Type.hero)
                GuideBadge(guide.mode, onModes)
                if (!compact) Spacer(Modifier.height(Space.hair))
                cues.forEachIndexed { i, cue ->
                    if (i != 0) Spacer(Modifier.height(Space.hair))
                    val active = responding == (cue.voice == Voice.RESPONSE)
                    GuideLine(cue, guide.mode, active, playing, secondsLeft)
                }
            }
        }
        BeadProgress(first, null, onBeads)
        GuideTransport(guide, playing, onSpeed, onSound, onPrevious, onPlay, onNext)
    }
}

@Composable
private fun GuidedHeader(cue: Cue, back: () -> Unit, mystery: () -> Unit, settings: () -> Unit) {
    val ordinal = LocalLanguage.current.mysteryTitle(cue.decade)
    val context = if (enlargedText) cue.mystery.orEmpty() else ordinal
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.small).heightIn(min = if (shortPrayerWindow) 52.dp else 68.dp),
        verticalAlignment = Alignment.CenterVertically) {
        RoundAction(R.drawable.ic_arrow_left, words("Back", "Bumalik"), false, action = back)
        Column(Modifier.weight(1f).heightIn(min = Space.touch).press(mystery)
            .semantics { stateDescription = context }, horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            if (!enlargedText && !shortPrayerWindow) DecadeProgress(cue.decade)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (enlargedText) ordinal else cue.mystery ?: ordinal, Modifier.weight(1f, fill = false),
                    style = Type.action, textAlign = TextAlign.Center)
                Symbol(R.drawable.ic_chevron_right, 16.dp)
            }
        }
        RoundAction(R.drawable.ic_settings_2, words("Playback settings", "Mga setting ng gabay"), action = settings)
    }
}

@Composable
private fun GuideBadge(mode: GuideMode, modes: () -> Unit) {
    val color = MaterialTheme.colorScheme.primary
    val label = mode.title() + words("", " · Teksto lang")
    val change = words("Change prayer mode", "Baguhin ang paraan ng pagdarasal")
    Row(Modifier.heightIn(min = Space.touch).semantics { onClick(label = change, action = null) }
        .press(modes).padding(vertical = Space.small),
        horizontalArrangement = Arrangement.spacedBy(Space.hair), verticalAlignment = Alignment.CenterVertically) {
        Symbol(mode.symbol, 16.dp, color)
        Text(label, Modifier.weight(1f, fill = false), style = Type.action, color = color, textAlign = TextAlign.Center)
        Symbol(R.drawable.ic_chevron_right, 16.dp, color)
    }
}

@Composable
private fun GuideLine(cue: Cue, mode: GuideMode, active: Boolean, playing: Boolean, secondsLeft: Int) {
    val colors = MaterialTheme.colorScheme
    val reply = cue.voice == Voice.RESPONSE
    val solo = mode == GuideMode.LEAD
    val label = when {
        !reply -> words("Guide", "Gabay")
        solo -> words("Your response", "Tugon mo")
        else -> words("All", "Lahat")
    }
    val icon = when {
        !reply -> R.drawable.ic_book_open
        solo -> R.drawable.ic_heart
        else -> R.drawable.ic_family
    }
    val background by animateColorAsState(if (active) colors.primaryContainer else colors.surface,
        MaterialTheme.motionScheme.defaultEffectsSpec(), label = "active speaker")
    val ink by animateColorAsState(if (active) colors.onPrimaryContainer else colors.onSurfaceVariant,
        MaterialTheme.motionScheme.defaultEffectsSpec(), label = "speaker text")
    val style = when {
        !solo -> Type.prayer
        reply -> Type.focusPrayer
        else -> Type.supportingPrayer
    }
    // On a narrow phone or with enlarged text, follow a handoff once. Manual scrolling
    // remains possible without the countdown moving the text back every second.
    val bring = remember { BringIntoViewRequester() }
    LaunchedEffect(active, playing, cue.bead) {
        if (active && playing) {
            withFrameNanos { } // Automatic advances can start before the new verse is placed.
            bring.bringIntoView()
        }
    }
    val compact = shortPrayerWindow || compactRows || LocalLanguage.current == Language.FIL
    Column(Modifier.fillMaxWidth().bringIntoViewRequester(bring).background(background, Space.large)
        .semantics(mergeDescendants = true) { selected = active }
        .padding(horizontal = if (compact) Space.row else 18.dp, vertical = if (compact) Space.gap else Space.row)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Symbol(icon, 18.dp, ink)
            Spacer(Modifier.width(Space.small))
            Text(label, Modifier.weight(1f), style = Type.action, color = ink)
            if (reply && solo && active) Text("$secondsLeft s", style = Type.counter, color = ink)
        }
        Spacer(Modifier.height(Space.small))
        Text(cue.text, style = style, color = ink)
    }
}

@Composable
private fun GuideTransport(
    guide: GuideOptions, playing: Boolean, speedSettings: () -> Unit, soundSettings: () -> Unit,
    previous: () -> Unit, play: () -> Unit, next: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val compact = compactRows
    val skip = if (compact) Space.touch else 58.dp
    Row(Modifier.fillMaxWidth().padding(horizontal = if (compact) Space.small else Space.edge),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        val speed = words("Narration speed", "Bilis ng gabay")
        TextButton(onClick = speedSettings, modifier = Modifier.width(if (compact) 64.dp else Space.touch)
            .heightIn(min = Space.touch)
            .semantics { contentDescription = speed + " " + speedLabel(guide.speed) }, contentPadding = PaddingValues(0.dp)) {
            Text(speedLabel(guide.speed), style = if (compact) Type.counter else Type.strong)
        }
        RoundAction(R.drawable.ic_pace_previous, words("Previous bead", "Nakaraang butil"),
            tint = colors.onPrimaryContainer, size = skip, action = previous)
        Button(onClick = play, modifier = if (compact) Modifier.size(70.dp, 62.dp) else Modifier.size(86.dp, 74.dp),
            shapes = ButtonDefaults.shapes(if (playing) Space.corner else CircleShape, Space.joined),
            contentPadding = PaddingValues(0.dp)) {
            ChangingSymbol(if (playing) R.drawable.ic_pause else R.drawable.ic_play, 32.dp,
                if (playing) words("Pause", "Ihinto") else words("Play", "Simulan"))
        }
        RoundAction(R.drawable.ic_pace_next, words("Next bead", "Susunod na butil"),
            tint = colors.onPrimaryContainer, size = skip, action = next)
        RoundAction(R.drawable.ic_music_note, words("Background sound", "Tunog sa likuran"),
            tonal = guide.sound != 0, action = soundSettings)
    }
}

/** The study's 360 × 100 ornament, tinted by the current device palette. */
@Composable
private fun GuideWave(speaking: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val level = animateFloatAsState(if (speaking) 1f else .55f, MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "guide waveform")
    val cross = remember { PathParser().parsePathString("M-4-21H4L3-9H17V-2H3L4 21H-4L-3-2H-17V-9H-3Z").toPath() }
    Canvas(modifier) {
        val factor = minOf(size.width / 360, size.height / 100)
        translate(center.x, center.y) {
            scale(factor, factor, Offset.Zero) {
                repeat(47) { i ->
                    val x = (i - 23) * 7f
                    if (x in -47f..47f) return@repeat
                    val pulse = sin((i + 1) * .56f)
                    val envelope = sin(i * .153f)
                    val h = 2 + pulse * pulse * (4 + 24 * envelope * envelope) *
                        (if (i % 2 == 1) .84f else 1f) * level.value
                    drawLine(colors.primary, Offset(x, -h), Offset(x, h), 3.2f, StrokeCap.Round,
                        alpha = .34f + (i % 7) / 10f)
                }
                repeat(12) { i ->
                    rotate(i * 30f, Offset.Zero) {
                        drawCircle(colors.primaryContainer, 12f, Offset(0f, -30f))
                    }
                }
                drawCircle(colors.primaryContainer, 32f, Offset.Zero)
                drawPath(cross, colors.onPrimaryContainer)
            }
        }
    }
}
