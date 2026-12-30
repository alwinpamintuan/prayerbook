package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Item
import prayerbook.core.Cue
import prayerbook.core.Language
import prayerbook.core.MysteryReflection
import prayerbook.core.mysteryReflection

/** The announcement and its optional pause share one position in the Rosary. */
@Composable
internal fun RosaryMeditation(
    item: Item,
    cue: Cue,
    onBack: () -> Unit,
    onBegin: () -> Unit,
    onRestart: (() -> Unit)?,
    onPause: () -> Unit,
    headerActions: @Composable RowScope.() -> Unit,
) {
    MeditationPage(item, cue, onBegin, onPause, onRestart = onRestart,
        header = { Header(item.title, onBack, headerActions) })
}

/** Routines supply their own header, previous action and silence state. */
@Composable
internal fun MysteryIntro(
    item: Item,
    cue: Cue,
    onPrevious: () -> Unit,
    onBegin: () -> Unit,
    silent: Boolean,
    setSilent: (Boolean) -> Unit,
) {
    if (!silent) {
        MeditationPage(item, cue, onBegin, { setSilent(true) }, onPrevious)
        return
    }
    val reflection = checkNotNull(mysteryReflection(item.id, cue.decade, item.language))
    val scroll = rememberScrollState()
    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().readingEntrance()) {
            val content = Modifier.verticalScroll(scroll).heightIn(min = maxHeight).padding(bottom = readerTrailingInset)
            IllustratedReading(content, 320.dp, header = {}, art = { MarianPortrait() }) {
                Text(reflection.question, Modifier.widthIn(max = 364.dp).padding(top = Space.section)
                    .semantics { heading() }, style = Type.hero.copy(lineBreak = LineBreak.Heading),
                    textAlign = TextAlign.Center)
                Text(words("Stay here as long as you wish.", "Manatili sa katahimikan hangga’t nais mo."),
                    Modifier.padding(top = Space.section), style = Type.body,
                    textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        ReaderActions(words("Begin the Our Father", "Simulan ang Ama Namin"), readMoreAction(scroll),
            previous = { setSilent(false) }, advance = onBegin)
    }
}

@Composable
private fun MeditationPage(
    item: Item,
    cue: Cue,
    onBegin: () -> Unit,
    onPause: () -> Unit,
    onPrevious: (() -> Unit)? = null,
    onRestart: (() -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
) {
    val reflection = checkNotNull(mysteryReflection(item.id, cue.decade, item.language))
    val action = when {
        onRestart == null -> words("Pray this decade", "Dasalin ang dekada")
        cue.bead > 0 -> words("Continue at bead ${cue.bead}", "Ituloy sa ika-${cue.bead} na butil")
        else -> words("Continue", "Ituloy") + " · " + cue.title
    }
    RosaryLeaf(cue, action, onPrevious, onBegin, header = header, options = {
        FlowRow(horizontalArrangement = Arrangement.Center) {
            PauseInSilence(onPause)
            if (onRestart != null) {
                TextButton(onClick = onRestart, modifier = Modifier.padding(bottom = Space.gap).heightIn(min = Space.touch)) {
                    Text(words("Restart decade", "Ulitin ang dekada"), style = Type.action)
                }
            }
        }
    }) { content ->
        val artHeight = when {
            cue.decade != 1 -> 221.dp
            item.language == Language.FIL -> 158.dp
            else -> 201.dp
        }
        IllustratedReading(content, artHeight,
            header = {}, art = {
                when {
                    cue.decade != 1 -> RosaryPrint(Modifier.fillMaxSize())
                    // The wider crop keeps the angel, Mary and both arches in the frame.
                    item.id == "rosary-joyful" -> Artwork(R.drawable.annunciation,
                        Modifier.widthIn(max = 480.dp).fillMaxSize().clip(Space.large),
                        alignment = BiasAlignment(0f, -.2f))
                    else -> MysteryArt(item.id, cue.decade)
                }
            }) {
            MysteryReading(item, cue, reflection)
        }
    }
}

@Composable
private fun MysteryReading(item: Item, cue: Cue, reflection: MysteryReflection) {
    val accent = MaterialTheme.colorScheme.primary
    val compact = item.language == Language.FIL || shortPrayerWindow
    // The final two Glorious mysteries reflect on images, not eyewitness accounts.
    val reference = if (item.id == "rosary-glorious" && cue.decade >= 4)
        words("Reflecting on", "Pagninilay sa") + " " + reflection.reference else reflection.reference
    Text(item.language.mysteryTitle(cue.decade) + " · " + reference,
        Modifier.padding(top = if (compact) Space.row else Space.edge),
        style = Type.label, color = accent, textAlign = TextAlign.Center)
    Text(cue.mystery ?: cue.text, Modifier.padding(top = 10.dp).semantics { heading() },
        textAlign = TextAlign.Center, style = (if (compact || enlargedText) Type.compactHero else Type.hero)
            .copy(lineBreak = LineBreak.Heading))
    val script = Type.supportingPrayer
    val gap = if (compact) Space.gap else Space.row
    Text(reflection.scene, Modifier.padding(top = gap), style = script, textAlign = TextAlign.Center)
    Text(reflection.question, Modifier.padding(top = if (compact) Space.row else Space.edge),
        color = accent, textAlign = TextAlign.Center,
        style = Type.focusPrayer.copy(fontStyle = Type.coverEmphasis.fontStyle, lineBreak = LineBreak.Heading))
    Box(Modifier.padding(vertical = if (compact) Space.small else Space.gap)) { ReadingFlourish() }
    Text(reflection.prayer, style = script.copy(lineBreak = LineBreak.Heading), textAlign = TextAlign.Center)
}
