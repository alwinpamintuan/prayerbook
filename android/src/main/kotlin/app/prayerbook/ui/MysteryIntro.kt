package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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

/** Both pages belong to the same announcement. The untimed pause never moves a bookmark. */
@Composable
internal fun MysteryIntro(
    item: Item,
    cue: Cue,
    onPrevious: () -> Unit,
    onBegin: () -> Unit,
    silent: Boolean,
    setSilent: (Boolean) -> Unit,
) {
    val reflection = checkNotNull(mysteryReflection(item.id, cue.decade, item.language))
    val scroll = key(silent) { rememberScrollState() }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        MotionContent(silent to scroll, Modifier.weight(1f).fillMaxWidth().readingEntrance(), contentKey = { it.first },
            transitionSpec = { transportChange() }, label = "mystery reflection") { (pause, pageScroll) ->
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val content = Modifier.verticalScroll(pageScroll).heightIn(min = maxHeight)
                    .padding(bottom = readerTrailingInset)
                if (pause) {
                    IllustratedReading(content, 320.dp, header = {}, art = { MarianPortrait() }) {
                        SilentQuestion(reflection.question)
                    }
                } else {
                    val height = if (item.language == Language.FIL) 223.dp else 242.dp
                    IllustratedReading(content, height, header = { DecadeProgress(cue.decade) },
                        art = { MysteryArt(item.id, cue.decade) }) {
                        MysteryReading(item, cue, reflection)
                    }
                }
            }
        }
        if (!silent) {
            TextButton(onClick = onBegin, modifier = Modifier.padding(bottom = Space.small)) {
                Text(words("Go to the Our Father", "Dumiretso sa Ama Namin"),
                    textAlign = TextAlign.Center, style = Type.label)
            }
        }
        val label = if (silent) words("Begin the Our Father", "Simulan ang Ama Namin")
            else words("Pause to reflect", "Magnilay muna")
        ReaderActions(label, more = readMoreAction(scroll),
            previous = if (silent) ({ setSilent(false) }) else onPrevious) {
            if (silent) onBegin() else setSilent(true)
        }
    }
}

@Composable
private fun MysteryReading(item: Item, cue: Cue, reflection: MysteryReflection) {
    val colors = MaterialTheme.colorScheme
    val subject = cue.mystery ?: cue.text
    Text(item.decadeName(cue), Modifier.padding(top = Space.edge),
        style = Type.label, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
    val title = if (enlargedText) Type.compactHero else Type.hero
    Text(subject, Modifier.padding(top = Space.small).semantics { heading() },
        textAlign = TextAlign.Center, style = title.copy(lineBreak = LineBreak.Heading))
    Row(Modifier.padding(top = Space.gap), horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Symbol(R.drawable.ic_book_open, 18.dp, colors.primary)
        // The last two passages are scriptural images for prayer, not accounts of the events.
        val prefix = if (item.id == "rosary-glorious" && cue.decade >= 4)
            words("Reflecting on", "Pagninilay sa") else words("Based on", "Hango sa")
        Text("$prefix ${reflection.reference}", style = Type.label, color = colors.primary,
            textAlign = TextAlign.Center)
    }
    Text(reflection.scene, Modifier.fillMaxWidth().padding(top = Space.edge), style = Type.prayer)
}

@Composable
private fun SilentQuestion(question: String) {
    val colors = MaterialTheme.colorScheme
    Icon(painterResource(R.drawable.reader_flourish), null,
        Modifier.padding(top = 32.dp).size(122.dp, 30.dp), tint = colors.primary)
    Text(question, Modifier.widthIn(max = 364.dp).padding(top = Space.section).semantics { heading() },
        style = Type.hero.copy(lineBreak = LineBreak.Heading), textAlign = TextAlign.Center)
    Text(words("Stay here as long as you wish.", "Manatili sa katahimikan hangga’t nais mo."),
        Modifier.padding(top = Space.section), style = Type.body,
        textAlign = TextAlign.Center, color = colors.onSurfaceVariant)
}
