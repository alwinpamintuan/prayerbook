package app.prayerbook.ui

import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
    returning: Boolean = false,
    physical: Boolean = false,
    onPause: () -> Unit,
    headerActions: @Composable RowScope.() -> Unit,
) {
    MeditationPage(item, cue, onBegin, onPause, returning = returning, physical = physical,
        header = { Header(item.title, onBack, headerActions) })
}

/** A timed transition identifies the mystery without putting a deadline on its meditation. */
@Composable
internal fun MysteryAnnouncement(
    item: Item,
    cue: Cue,
    onBack: () -> Unit,
    onStay: () -> Unit,
    onContinue: () -> Unit,
    durationMillis: Long = 5_000L,
    headerActions: @Composable RowScope.() -> Unit,
) {
    val clock = remember(cue, durationMillis) {
        MeditationTimer(durationMillis).toggle(SystemClock.elapsedRealtime())
    }
    val seconds = ((clock.remainingMillis() + 999L) / 1_000L).toInt()
    if (seconds == 0) LaunchedEffect(clock) { onContinue() }
    PrayerMoment(header = { Header(item.title, onBack, headerActions) }, dock = {
        MomentLink(words("Continue now", "Magpatuloy"), R.drawable.ic_arrow_right, onContinue)
        ReaderActions(words("Stay and reflect", "Manatili at magnilay"), more = null,
            actionIcon = R.drawable.ic_contemplate, advance = onStay)
    }) {
        RosaryPrint(Modifier.fillMaxWidth().height(if (enlargedText) 112.dp else 190.dp))
        Text(item.language.mysteryTitle(cue.decade), Modifier.padding(top = Space.gap, bottom = Space.small),
            style = Type.label, color = MaterialTheme.colorScheme.primary)
        ReaderTitle(cue.mystery ?: cue.text)
        Box(Modifier.padding(vertical = Space.row)) { ReadingFlourish() }
        val english = if (seconds == 1) "Our Father in 1 second" else "Our Father in $seconds seconds"
        Text(words(english, "Ama Namin sa loob ng $seconds segundo"), style = Type.prayer,
            textAlign = TextAlign.Center)
    }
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
    returning: Boolean = false,
    physical: Boolean = false,
    header: (@Composable () -> Unit)? = null,
) {
    val reflection = checkNotNull(mysteryReflection(item.id, cue.decade, item.language))
    val action = when {
        physical -> words("Back to my rosary", "Balik sa rosaryo")
        !returning -> words("Pray this decade", "Dasalin ang dekada")
        cue.bead > 0 -> words("Back to bead ${cue.bead}", "Balik sa ika-${cue.bead} na butil")
        else -> words("Continue", "Ituloy") + " · " + cue.title
    }
    RosaryLeaf(cue, action, onPrevious, onBegin, header = header, returning = returning || physical,
        options = { PauseInSilence(onPause) }) { content ->
        val artHeight = when {
            enlargedText -> 124.dp
            cue.decade != 1 -> 170.dp
            item.language == Language.FIL -> 156.dp
            else -> 220.dp
        }
        IllustratedReading(content, artHeight, header = {}, art = {
            if (cue.decade == 1) MysteryPlate(item.id, cue.mystery ?: cue.text, reflection.reference)
            else RosaryPrint(Modifier.fillMaxSize())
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
    FlowRow(Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(top = if (compact) Space.small else Space.gap),
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text(item.language.mysteryTitle(cue.decade), Modifier.padding(end = Space.gap),
            style = Type.action, color = accent)
        Text(reference, style = Type.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Text(cue.mystery ?: cue.text, Modifier.padding(top = if (compact) Space.gap else Space.edge).semantics { heading() },
        textAlign = TextAlign.Center, style = (if (compact || enlargedText) Type.compactHero else Type.hero)
            .copy(lineBreak = LineBreak.Heading))
    val script = Type.supportingPrayer
    val gap = if (compact) Space.gap else Space.row
    Text(reflection.scene, Modifier.padding(top = gap), style = script.copy(lineBreak = LineBreak.Heading),
        textAlign = TextAlign.Center)
    Text(reflection.question, Modifier.padding(top = if (compact) Space.row else Space.edge),
        color = accent, textAlign = TextAlign.Center,
        style = Type.focusPrayer.copy(fontStyle = Type.coverEmphasis.fontStyle, lineBreak = LineBreak.Heading))
    Box(Modifier.padding(vertical = if (compact) Space.small else Space.gap)) { ReadingFlourish() }
    Text(reflection.prayer, style = script.copy(lineBreak = LineBreak.Heading), textAlign = TextAlign.Center)
}
