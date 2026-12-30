package app.prayerbook.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Intention

@Composable
private fun Intention.label() = when (this) {
    Intention.FAMILY -> words("My family", "Pamilya ko")
    Intention.HEALING -> words("Someone who is sick", "May sakit")
    Intention.DEPARTED -> words("A departed loved one", "Yumaong mahal sa buhay")
    Intention.THANKS -> words("Thanksgiving", "Pasasalamat")
    Intention.PERSONAL -> words("An intention in my heart", "Hangarin sa puso ko")
}

@Composable
internal fun Intention.dedication() = when (this) {
    Intention.FAMILY -> words("For my family", "Para sa pamilya ko")
    Intention.HEALING -> words("For someone who is sick", "Para sa may sakit")
    Intention.DEPARTED -> words("For a departed loved one", "Para sa yumaong mahal sa buhay")
    Intention.THANKS -> words("In thanksgiving", "Bilang pasasalamat")
    Intention.PERSONAL -> words("For a personal intention", "Para sa sariling hangarin")
}

@Composable
private fun Dedication(intention: Intention) {
    Text(intention.dedication(), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.primary,
        style = Type.prayer.copy(fontStyle = Type.coverEmphasis.fontStyle, lineBreak = LineBreak.Heading))
}

/** The reader can choose a dedication or simply hold one in mind. Nothing enters saved state. */
@Composable
internal fun RitualIntention(
    title: String, selected: Intention?, onSelect: (Intention?) -> Unit,
    onBack: () -> Unit, onBegin: (Intention?) -> Unit,
) {
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(title, onBack) {
            TextButton(onClick = { if (selected == null) onBegin(null) else onSelect(null) }) {
                Text(if (selected == null) words("Skip", "Laktawan") else words("Clear", "Alisin"),
                    style = Type.action)
            }
        }
        RitualBody { compact ->
            if (!enlargedText) {
                IntentionLily(Modifier.height(if (compact) 88.dp else 148.dp).aspectRatio(238f / 155f))
                Spacer(Modifier.height(if (compact) Space.small else Space.row))
            }
            ReaderTitle(words("Prayer intention", "Hangarin sa dasal"), enlargedText)
            Spacer(Modifier.height(if (compact) Space.row else 32.dp))
            IntentionChoices(selected, onSelect)
            Row(Modifier.padding(top = Space.edge), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                val color = MaterialTheme.colorScheme.onSurfaceVariant
                Symbol(R.drawable.ic_privacy_lock, 16.dp, color)
                Text(words("Your intention won’t be saved.", "Hindi itatala ang iyong hangarin."),
                    textAlign = TextAlign.Center, color = color, style = Type.detail)
            }
        }
        ReaderActions(words("Begin praying", "Magsimulang magdasal"), null) { onBegin(selected) }
    }
}

@Composable
private fun IntentionChoices(selected: Intention?, choose: (Intention) -> Unit) {
    val stacked = !fitsTextRow(340.dp)
    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(Space.small)) {
        val topics = Intention.entries.filter { it != Intention.PERSONAL }
        topics.chunked(if (stacked) 1 else 2).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                row.forEach { topic ->
                    IntentionChoice(topic, topic == selected, stacked,
                        Modifier.weight(1f).fillMaxHeight()) { choose(topic) }
                }
            }
        }
        IntentionChoice(Intention.PERSONAL, selected == Intention.PERSONAL, true, Modifier.fillMaxWidth()) {
            choose(Intention.PERSONAL)
        }
    }
}

internal val Intention.icon: Int
    get() = when (this) {
        Intention.FAMILY -> R.drawable.ic_family
        Intention.HEALING -> R.drawable.ic_healing
        Intention.DEPARTED -> R.drawable.ic_departed
        Intention.THANKS -> R.drawable.ic_thanks
        Intention.PERSONAL -> R.drawable.ic_heart
    }

@Composable
private fun IntentionChoice(topic: Intention, chosen: Boolean, inline: Boolean, modifier: Modifier, select: () -> Unit) {
    val icon = topic.icon
    val colors = MaterialTheme.colorScheme
    val radius by animateDpAsState(if (chosen) 38.dp else 22.dp,
        MaterialTheme.motionScheme.fastSpatialSpec(), label = "intention shape")
    val fill by animateColorAsState(if (chosen) colors.primaryContainer else colors.surfaceContainer,
        MaterialTheme.motionScheme.fastEffectsSpec(), label = "intention fill")
    val foreground = if (chosen) colors.onPrimaryContainer else colors.onSurface
    val shape = RoundedCornerShape(radius)
    val outline = if (chosen) Modifier.border(2.dp, colors.primary, shape) else Modifier
    Box(modifier.heightIn(min = if (inline) 64.dp else 126.dp).clip(shape).background(fill).then(outline)
        .selectable(chosen, role = Role.RadioButton, onClick = select).padding(Space.gap),
        contentAlignment = Alignment.Center) {
        if (inline) {
            Row(Modifier.padding(horizontal = Space.small), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
                Symbol(icon, 22.dp, colors.primary)
                Text(topic.label(), Modifier.weight(1f), style = Type.strong, color = foreground)
                if (chosen) SelectedMark()
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Symbol(icon, 31.dp, colors.primary)
                Text(topic.label(), style = Type.strong, color = foreground, textAlign = TextAlign.Center)
            }
            if (chosen) SelectedMark(Modifier.align(Alignment.TopEnd))
        }
    }
}

@Composable
private fun SelectedMark(modifier: Modifier = Modifier) {
    Box(modifier.size(22.dp).background(MaterialTheme.colorScheme.primary, CircleShape), contentAlignment = Alignment.Center) {
        Symbol(R.drawable.ic_check, 16.dp, MaterialTheme.colorScheme.onPrimary)
    }
}

@Composable
internal fun RitualPause(
    nextTitle: String, last: Boolean, intention: Intention?, onBack: () -> Unit, onContinue: () -> Unit, onSkip: () -> Unit,
) {
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoutineBar(onBack) {}
        SilentMoment(intention)
        val skip = if (last) words("Skip and finish", "Laktawan at tapusin")
            else words("Skip $nextTitle", "Laktawan ang $nextTitle")
        RitualAlternative(R.drawable.ic_pace_next, skip, onSkip)
        ReaderActions(nextTitle, null, advance = onContinue)
    }
}

/** Measure the dedication first. The candle alone should never push words off screen. */
@Composable
private fun ColumnScope.SilentMoment(intention: Intention?) {
    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = Space.edge)) {
        Layout(content = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ReaderTitle(words("A moment of silence", "Sandali ng katahimikan"), enlargedText)
                if (intention != null) {
                    Spacer(Modifier.height(Space.section))
                    Dedication(intention)
                }
            }
            VigilCandle(Modifier.aspectRatio(292f / 258f))
        }, modifier = Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight)) { children, bounds ->
            val natural = bounds.copy(minHeight = 0, minWidth = 0)
            val text = children[0].measure(natural)
            val gap = Space.section.roundToPx()
            val room = minOf(bounds.minHeight - text.height - 3 * gap, 239.dp.roundToPx())
            val candle = if (room > gap) children[1].measure(natural.copy(maxHeight = room)) else null
            val offset = if (candle == null) 0 else candle.height + gap
            val content = text.height + offset
            val height = maxOf(bounds.minHeight, content)
            val top = (height - content) / 2
            layout(bounds.maxWidth, height) {
                candle?.placeRelative((bounds.maxWidth - candle.width) / 2, top)
                text.placeRelative((bounds.maxWidth - text.width) / 2, top + offset)
            }
        }
    }
}

@Composable
internal fun RitualConclusion(
    title: String, intention: Intention?, onAgain: () -> Unit, onToday: () -> Unit,
    repeatLabel: String = words("Repeat routine", "Ulitin ang debosyon"),
    exitLabel: String = words("Return to Today", "Bumalik sa Ngayon"),
    exitIcon: Int = R.drawable.ic_sun,
) {
    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        RitualBody { compact ->
            Spacer(Modifier.height(Space.section))
            PeaceDove(Modifier.height(if (compact) 156.dp else 222.dp).aspectRatio(292f / 236f))
            Spacer(Modifier.height(Space.section))
            Text("Amen.", Modifier.semantics { heading() }, style = Type.amen, textAlign = TextAlign.Center)
            if (intention != null) {
                Spacer(Modifier.height(Space.gap))
                Dedication(intention)
            }
            Spacer(Modifier.height(Space.section))
            ReadingFlourish()
            Text(title, Modifier.padding(top = Space.section), style = Type.strong,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        RitualAlternative(R.drawable.ic_repeat, repeatLabel, onAgain)
        Primary(exitLabel, exitIcon,
            Modifier.padding(horizontal = Space.edge).padding(bottom = Space.gap).fillMaxWidth()
                .heightIn(min = 62.dp), onToday)
    }
}

@Composable
private fun ColumnScope.RitualAlternative(icon: Int, label: String, action: () -> Unit) {
    TextButton(onClick = action, modifier = Modifier.align(Alignment.CenterHorizontally)
        .padding(horizontal = Space.edge).padding(bottom = Space.gap).heightIn(min = 52.dp)) {
        Symbol(icon, 19.dp)
        Spacer(Modifier.width(Space.small))
        Text(label, style = Type.action, textAlign = TextAlign.Center)
    }
}

/** Short windows keep the controls in reach and let the artwork shrink before the text. */
@Composable
private fun ColumnScope.RitualBody(content: @Composable ColumnScope.(Boolean) -> Unit) {
    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
        val compact = maxHeight < 630.dp || enlargedText
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = Space.edge).padding(bottom = Space.section),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            content(compact)
        }
    }
}
