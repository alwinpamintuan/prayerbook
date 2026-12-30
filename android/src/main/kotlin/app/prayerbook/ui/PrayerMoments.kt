package app.prayerbook.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Collection
import app.prayerbook.model.Intention
import app.prayerbook.model.Item
import app.prayerbook.model.PrayerModel

@Composable
private fun Intention?.shortLabel() = when (this) {
    null -> words("No intention selected", "Walang pinili")
    Intention.HEALING -> words("For healing", "Para sa paggaling")
    Intention.DEPARTED -> words("For the departed", "Para sa mga yumao")
    else -> dedication()
}

@Composable
internal fun BeforePrayer(
    model: PrayerModel, item: Item, intention: Intention?, onIntention: (Intention?) -> Unit,
    onMysteries: () -> Unit, onBegin: () -> Unit, onPause: () -> Unit, onBack: () -> Unit,
) {
    var choosing by remember { mutableStateOf(false) }
    PrayerMoment(
        header = {
            Header(Collection.ROSARY.title(item.language), onBack) {
                ReadingOptionsButton(model)
            }
        },
        onPause = onPause, actionLabel = words("Begin the Rosary", "Simulan ang Rosaryo"), action = onBegin,
    ) {
        val compact = shortPrayerWindow || enlargedText
        ChapelPrint(Modifier.widthIn(max = 460.dp).fillMaxWidth()
            .aspectRatio(372f / if (compact) 207f else 244f).clip(Space.large))
        Spacer(Modifier.height(if (compact) Space.small else Space.edge))
        TextButton(onClick = onMysteries) {
            Text(item.title, style = Type.action, textAlign = TextAlign.Center, modifier = Modifier.weight(1f, false))
            Symbol(R.drawable.ic_chevron_right, 16.dp)
        }
        ReaderTitle(words("Before we begin", "Bago magsimula"))
        MomentText(words(
            "Take a quiet breath. Who would you like to pray for today?",
            "Huminga nang marahan. Sino ang nais mong ipagdasal ngayon?",
        ))
        Spacer(Modifier.height(if (compact) Space.row else 28.dp))
        val colors = MaterialTheme.colorScheme
        Row(Modifier.fillMaxWidth().heightIn(min = 66.dp).clip(Space.corner)
            .background(colors.surfaceContainer).press { choosing = true }
            .padding(horizontal = Space.edge, vertical = Space.gap),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Symbol(intention?.icon ?: R.drawable.ic_heart, 23.dp, colors.primary)
            Text(if (intention == null) words("Add an intention", "Magdagdag ng intensiyon") else intention.shortLabel(),
                Modifier.weight(1f), style = Type.strong)
            Symbol(if (intention == null) R.drawable.ic_pace_plus else R.drawable.ic_pencil, 21.dp, colors.primary)
        }
    }
    if (choosing) {
        IntentionPicker(intention, dismiss = { choosing = false }) {
            onIntention(it)
            choosing = false
        }
    }
}

@Composable
private fun IntentionPicker(selected: Intention?, dismiss: () -> Unit, choose: (Intention?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    OptionsSheet(onDismissRequest = dismiss) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = Space.edge).padding(bottom = Space.section)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(words("Prayer intention", "Intensiyon"), Modifier.weight(1f).semantics { heading() }, style = Type.section)
                RoundAction(R.drawable.ic_x, words("Close", "Isara"), false, action = dismiss)
            }
            Text(words("Choose one for this prayer, or hold a name in your heart. Nothing is saved.",
                "Pumili para sa dasal na ito o tahimik na banggitin ang pangalan. Walang itatabi."),
                Modifier.padding(top = Space.small, bottom = Space.row),
                style = Type.body, color = colors.onSurfaceVariant)
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Space.hair)) {
                val options = listOf(Intention.FAMILY, Intention.HEALING, Intention.DEPARTED, Intention.THANKS, null)
                options.forEachIndexed { index, option ->
                    val active = selected == option
                    val ink = if (active) colors.onPrimaryContainer else colors.onSurface
                    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).clip(segmentShape(index, options.size))
                        .background(if (active) colors.primaryContainer else colors.surfaceContainer)
                        .selectable(active, role = Role.RadioButton) { choose(option) }
                        .padding(horizontal = Space.row, vertical = Space.gap),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
                        Symbol(option?.icon ?: R.drawable.ic_heart, 21.dp, ink)
                        Text(option.shortLabel(), Modifier.weight(1f), style = Type.strong, color = ink)
                        if (active) Symbol(R.drawable.ic_check, 21.dp, ink)
                    }
                }
            }
        }
    }
}

@Composable
internal fun PrayerAmen(
    title: String, intention: Intention?, onPause: () -> Unit, onReopen: () -> Unit, onDone: () -> Unit,
) {
    var confirm by remember { mutableStateOf(false) }
    val reopen = words("Reopen last prayer", "Balikan ang huling dasal")
    PrayerMoment(header = {
        Header(title, onDone) {
            RoundAction(R.drawable.ic_book_open, reopen, tonal = false) { confirm = true }
        }
    }, onPause = onPause,
        actionLabel = words("Done", "Tapos na"), action = onDone, finish = true) {
        val compact = shortPrayerWindow || enlargedText
        PeaceDove(Modifier.width(if (compact) 242.dp else 288.dp).aspectRatio(292f / 236f))
        Spacer(Modifier.height(if (compact) Space.edge else 34.dp))
        Text("Amen.", Modifier.semantics { heading() }, style = if (compact) Type.amen else Type.amenLarge)
        MomentText(words("Thank you, Lord, for this time with You.", "Salamat, Panginoon, sa sandaling kapiling Ka."),
            thanksgiving = true)
        Spacer(Modifier.height(Space.edge))
        ReadingFlourish()
        if (intention != null) {
            val color = MaterialTheme.colorScheme.primary
            Row(Modifier.padding(top = Space.edge), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                Symbol(intention.icon, 18.dp, color)
                Text(intention.shortLabel(), style = Type.strong, color = color, textAlign = TextAlign.Center)
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("$reopen?") },
        text = { Text(words("Your place will be saved on the last page.",
            "Tatandaan ang iyong puwesto sa huling pahina.")) },
        confirmButton = {
            TextButton(onClick = {
                confirm = false
                onReopen()
            }) { Text(words("Reopen", "Balikan")) }
        },
        dismissButton = {
            TextButton(onClick = { confirm = false }) { Text(words("Cancel", "Kanselahin")) }
        })
}

@Composable
internal fun PrayerSilence(onReturn: () -> Unit) {
    PrayerMoment(actionLabel = words("Return", "Bumalik"), action = onReturn) {
        IntentionLily(Modifier.width(270.dp).aspectRatio(238f / 155f).quietMotion())
        Spacer(Modifier.height(Space.section))
        ReaderTitle(words("In silence", "Sa katahimikan"))
        MomentText(words("Stay here as long as you like.", "Manatili rito hangga’t nais mo."))
    }
}

@Composable
private fun MomentText(text: String, thanksgiving: Boolean = false) {
    val style = if (thanksgiving) Type.focusPrayer else Type.prayer
    Text(text, Modifier.widthIn(max = 330.dp).padding(top = Space.row),
        style = style.copy(lineBreak = LineBreak.Heading), textAlign = TextAlign.Center,
        color = if (thanksgiving) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun PauseInSilence(onPause: () -> Unit) {
    TextButton(onClick = onPause, modifier = Modifier.padding(bottom = Space.gap).heightIn(min = Space.touch)) {
        Symbol(R.drawable.ic_contemplate, 20.dp)
        Spacer(Modifier.width(Space.small))
        Text(words("Pause in silence", "Manahimik muna"), style = Type.action, textAlign = TextAlign.Center)
    }
}

/** Keep controls outside the scrollable page unless they would crowd out the entire reading area. */
@Composable
private fun PrayerMoment(
    header: (@Composable () -> Unit)? = null, onPause: (() -> Unit)? = null, actionLabel: String,
    action: () -> Unit, finish: Boolean = false, body: @Composable ColumnScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    val limitedHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() < 500.dp * fontScale }
    val whole = if (limitedHeight) Modifier.verticalScroll(scroll) else Modifier
    Column(Modifier.fillMaxSize().navigationBarsPadding().then(whole), horizontalAlignment = Alignment.CenterHorizontally) {
        if (header != null) header() else Spacer(Modifier.statusBarsPadding())
        val area = if (limitedHeight) Modifier else Modifier.weight(1f).verticalScroll(scroll)
        Column(area.fillMaxWidth().padding(horizontal = Space.edge, vertical = Space.gap),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally, content = body)
        if (onPause != null) PauseInSilence(onPause)
        ReaderActions(actionLabel, more = null, finish = finish, advance = action)
    }
}
