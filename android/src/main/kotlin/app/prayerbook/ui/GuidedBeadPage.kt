package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.GuideMode
import app.prayerbook.data.GuideOptions
import app.prayerbook.data.PrayerMode
import app.prayerbook.design.*
import app.prayerbook.model.GuidePosition
import kotlin.math.roundToInt
import prayerbook.core.Cue
import prayerbook.core.Language
import prayerbook.core.Voice

internal val phraseGuide: Boolean
    @Composable get() = enlargedText || Type.prayer.fontSize.value >= 27f

/** Discard sub-second changes before invalidating the UI. */
internal data class GuideTurn(val reply: Boolean, val seconds: Int, val duration: Int, val started: Boolean) {
    constructor(at: GuidePosition) : this(at.reply, at.seconds, at.duration, at.reply || at.elapsedMs > 0)
}

@Composable
internal fun GuidedBeadPage(
    cues: List<Cue>, guide: GuideOptions, mode: PrayerMode, playing: Boolean, turn: GuideTurn,
    onBack: () -> Unit, onSettings: () -> Unit, onMystery: () -> Unit, onBeads: () -> Unit,
    onPrevious: () -> Unit, onNext: () -> Unit, onPlay: () -> Unit, onModes: () -> Unit,
    onSpeed: () -> Unit, onSound: () -> Unit, reading: @Composable () -> Unit,
    onExtend: () -> Unit, onWait: () -> Unit,
) {
    val first = cues.first()
    val waiting = turn.duration > 0 && guide.waitForResponse
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(bottom = Space.gap)) {
        GuidedHeader(first, onBack, onMystery, onSettings, reading)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val compact = maxHeight < 490.dp || compactRows
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
                .padding(horizontal = Space.row),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                if (!compact) {
                    Icon(painterResource(R.drawable.reader_flourish), null,
                        Modifier.size(90.dp, 22.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(Space.small))
                }
                if (this@BoxWithConstraints.maxHeight >= 400.dp) ReaderTitle(first.title, compact)
                RosaryBadge(mode, onModes)
                if (!compact) Spacer(Modifier.height(Space.small))
                SpeakerPassages(cues, guide.mode, turn, playing, waiting, compact)
            }
        }
        // Reserve the full action strip on both turns so the words never jump.
        if (guide.mode == GuideMode.LEAD) {
            AnswerActions(guide, turn.duration > 0, onSettings, onExtend, onWait)
        }
        BeadProgress(first, null, onBeads)
        GuideTransport(guide, playing, waiting, onSpeed, onSound, onPrevious, onPlay, onNext)
    }
}

@Composable
internal fun GuidedHeader(
    cue: Cue, back: () -> Unit, mystery: () -> Unit, settings: () -> Unit, reading: @Composable () -> Unit,
) {
    val ordinal = LocalLanguage.current.mysteryTitle(cue.decade)
    val context = if (enlargedText) cue.mystery.orEmpty() else ordinal
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.small).heightIn(min = if (shortPrayerWindow) 52.dp else 68.dp),
        verticalAlignment = Alignment.CenterVertically) {
        RoundAction(R.drawable.ic_arrow_left, words("Back", "Bumalik"), false, action = back)
        Column(Modifier.weight(1f).heightIn(min = Space.touch).press(mystery)
            .semantics { stateDescription = context }, verticalArrangement = Arrangement.Center) {
            if (!enlargedText && !shortPrayerWindow) {
                Box(Modifier.width(130.dp)) { DecadeProgress(cue.decade) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (enlargedText) ordinal else cue.mystery ?: ordinal, Modifier.weight(1f, fill = false),
                    style = Type.action)
                Symbol(R.drawable.ic_chevron_right, 16.dp)
            }
        }
        reading()
        RoundAction(R.drawable.ic_settings_2, words("Prayer settings", "Mga setting ng dasal"), action = settings)
    }
}

@Composable
internal fun activePaper(): Color {
    val colors = MaterialTheme.colorScheme
    return lerp(colors.surface, colors.primaryContainer, if (LocalContrast.current) 1f else .66f)
}

@Composable
internal fun SpeakerName(cue: Cue, mode: GuideMode, ink: Color, modifier: Modifier = Modifier) {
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
    Symbol(icon, 18.dp, ink)
    Spacer(Modifier.width(Space.small))
    Text(label, modifier, style = Type.action, color = ink)
}

/** Slide a single surface along the two measured passages. The glyphs and
 * TalkBack nodes stay in their original places, including at the handoff. */
@Composable
private fun SpeakerPassages(
    cues: List<Cue>, mode: GuideMode, turn: GuideTurn, playing: Boolean, waiting: Boolean, compact: Boolean,
) {
    val active = cues.indexOfFirst { (it.voice == Voice.RESPONSE) == turn.reply }.coerceAtLeast(0)
    val position = rememberInvocationPosition(active)
    Layout(modifier = Modifier.fillMaxWidth(), content = {
        Box(Modifier.background(activePaper(), Space.large))
        for (cue in cues) GuideLine(cue, mode, turn, playing, waiting, compact)
    }) { children, bounds ->
        val rows = children.drop(1).map { it.measure(bounds.copy(minHeight = 0)) }
        val gap = Space.hair.roundToPx()
        val offsets = rows.runningFold(0) { y, row -> y + row.height + gap }
        val progress = position.value.coerceIn(0f, rows.lastIndex.toFloat())
        val from = progress.toInt()
        val to = minOf(from + 1, rows.lastIndex)
        fun interpolate(a: Int, b: Int) = (a + (b - a) * (progress - from)).roundToInt()
        val height = interpolate(rows[from].height, rows[to].height)
        val highlight = children.first().measure(Constraints.fixed(bounds.maxWidth, height))
        layout(bounds.maxWidth, offsets.last() - gap) {
            highlight.placeRelative(0, interpolate(offsets[from], offsets[to]))
            rows.forEachIndexed { i, row -> row.placeRelative(0, offsets[i]) }
        }
    }
}

@Composable
private fun GuideLine(
    cue: Cue, mode: GuideMode, turn: GuideTurn, playing: Boolean, waiting: Boolean, compact: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val reply = cue.voice == Voice.RESPONSE
    val active = reply == turn.reply
    val ink = if (active) colors.onPrimaryContainer else colors.onSurfaceVariant
    val tight = compact || LocalLanguage.current == Language.FIL
    val countdown = active && !waiting && turn.duration > 0
    Column(Modifier.fillMaxWidth()
        .semantics(mergeDescendants = true) { selected = active }
        .padding(horizontal = if (tight) Space.row else Space.edge, vertical = if (tight) Space.small else Space.gap)) {
        Row(Modifier.fillMaxWidth().heightIn(min = Space.section), verticalAlignment = Alignment.CenterVertically) {
            SpeakerName(cue, mode, ink, Modifier.weight(1f))
            if (active) {
                val icon = when {
                    waiting -> R.drawable.ic_heart
                    !playing -> if (turn.started) R.drawable.ic_pause else R.drawable.ic_play
                    countdown || LocalLanguage.current == Language.FIL -> R.drawable.ic_pace_clock
                    else -> R.drawable.ic_audio_lines
                }
                val status = when {
                    waiting -> words("Your turn", "Ikaw naman")
                    !playing -> if (turn.started) words("Paused", "Hinto") else words("Ready", "Handa")
                    countdown -> words("Your turn", "Ikaw naman")
                    else -> words("Speaking", "Sundan")
                }
                if (!compact) {
                    Symbol(icon, 16.dp, ink)
                    Spacer(Modifier.width(Space.hair))
                }
                Text(status, style = Type.label, color = ink)
                if (countdown) {
                    Spacer(Modifier.width(Space.small))
                    Text("${turn.seconds} s", style = Type.counter, color = ink)
                }
            }
        }
        Spacer(Modifier.height(Space.hair))
        Text(cue.text, style = Type.prayer, color = colors.onSurface)
        if (reply && mode == GuideMode.LEAD) {
            Spacer(Modifier.height(Space.hair))
            Box(Modifier.fillMaxWidth().height(3.dp)) {
                if (countdown) {
                    Box(Modifier.fillMaxSize().background(colors.primary.copy(alpha = .18f), CircleShape))
                    Box(Modifier.fillMaxHeight().fillMaxWidth(turn.seconds.toFloat() / turn.duration)
                        .background(colors.primary, CircleShape))
                }
            }
        }
    }
}

@Composable
private fun AnswerActions(
    guide: GuideOptions, responding: Boolean, settings: () -> Unit, extend: () -> Unit, wait: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().heightIn(min = Space.touch),
        horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically) {
        if (!responding) {
            val secs = guide.responseSeconds
            val label = if (guide.waitForResponse) words("Wait for my tap", "Hintayin ako")
                else words("My response · $secs s", "Tugon ko · $secs s")
            SectionAction(label, R.drawable.ic_pace_clock, settings)
        } else {
            val colors = MaterialTheme.colorScheme
            val fill = ButtonDefaults.filledTonalButtonColors(
                containerColor = lerp(colors.surface, colors.primaryContainer, .25f), contentColor = colors.primary)
            if (!guide.waitForResponse) {
                FilledTonalButton(onClick = extend, colors = fill, contentPadding = PaddingValues(horizontal = Space.gap)) {
                    Symbol(R.drawable.ic_pace_plus, 18.dp)
                    Spacer(Modifier.width(Space.hair))
                    Text(words("Add 5 s", "Dagdag 5 s"), style = Type.action)
                }
            }
            FilledTonalButton(onClick = wait, colors = fill, contentPadding = PaddingValues(horizontal = Space.gap)) {
                Symbol(R.drawable.ic_pace_clock, 18.dp)
                Spacer(Modifier.width(Space.hair))
                Text(if (guide.waitForResponse) words("Use timer", "Gamitin ang orasan")
                    else words("Wait for me", "Hintayin ako"), style = Type.action)
            }
        }
    }
}

@Composable
private fun GuideTransport(
    guide: GuideOptions, playing: Boolean, waiting: Boolean, speedSettings: () -> Unit, soundSettings: () -> Unit,
    previous: () -> Unit, play: () -> Unit, next: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val compact = compactRows
    val skip = if (compact) Space.touch else 58.dp
    Row(Modifier.fillMaxWidth().padding(horizontal = if (compact) Space.small else Space.edge),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        val speed = words("Narration speed", "Bilis ng teksto")
        TextButton(onClick = speedSettings, modifier = Modifier.width(if (compact) 64.dp else Space.touch)
            .heightIn(min = Space.touch)
            .semantics { contentDescription = speed + " " + speedLabel(guide.speed) }, contentPadding = PaddingValues(0.dp)) {
            Text(speedLabel(guide.speed), style = if (compact) Type.counter else Type.strong)
        }
        RoundAction(R.drawable.ic_pace_previous, words("Previous bead", "Nakaraang butil"),
            tint = colors.onPrimaryContainer, size = skip, action = previous)
        Button(onClick = play, modifier = if (compact) Modifier.size(70.dp, 62.dp) else Modifier.size(92.dp, 72.dp),
            shapes = ButtonDefaults.shapes(if (playing) Space.corner else CircleShape, Space.joined),
            contentPadding = PaddingValues(0.dp)) {
            val icon = when {
                waiting -> R.drawable.ic_check
                playing -> R.drawable.ic_pause
                else -> R.drawable.ic_play
            }
            val label = when {
                waiting -> words("Finish response", "Tapos na")
                playing -> words("Pause", "Ihinto")
                else -> words("Play", "Simulan")
            }
            ChangingSymbol(icon, 32.dp, label)
        }
        RoundAction(R.drawable.ic_pace_next, words("Next bead", "Susunod na butil"),
            tint = colors.onPrimaryContainer, size = skip, action = next)
        RoundAction(R.drawable.ic_music_note, words("Background sound", "Tunog sa likuran"),
            tonal = guide.sound != 0, action = soundSettings)
    }
}
