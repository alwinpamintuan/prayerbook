package app.prayerbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Prayers
import java.time.LocalDate

private enum class MercyPage { PETITION, CHAPLET, COMPLETE }

/** The connected Chaplet is part of this reader. It never opens a standalone prayer route. */
@Composable
internal fun MercyJourney(actions: Actions, item: Item, stars: Set<String>, shelves: List<Shelf>) {
    val model = actions.model
    val reading = model.reading
    val day = requireNotNull(item.part)
    val chaplet = remember(item, shelves) {
        item.followUp(shelves, LocalDate.now(), false) ?: run {
            // A restored bookmark can precede the shelf in the selected language.
            val prayer = Prayers.chaplet(item.language)
            Item(prayer.id, prayer.title, item.language, Series.MERCY.title(item.language),
                R.drawable.mercy, prayer.cues)
        }
    }
    val haptics = LocalHapticFeedback.current
    // Screen state is retained across visits. Restore a rotation inside the Chaplet,
    // but reopening a completed day must always offer the petition and undo action.
    var praying by rememberSaveable(item) { mutableStateOf(false) }
    var completed by remember(item) { mutableStateOf<LinkedDayEnd?>(null) }
    val page = when {
        completed != null -> MercyPage.COMPLETE
        praying && reading.mercyIndex(item) != null -> MercyPage.CHAPLET
        else -> MercyPage.PETITION
    }

    fun active() = completed == null && model.stack.lastOrNull() == Page.Reader(item)

    fun finish() {
        if (!active()) return
        completed = reading.finishLinkedDay(item)
        if (!praying && model.settings.value.chaplet.vibrate) {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        }
        praying = false
    }

    fun undo() {
        completed?.restorePlace(reading)
        completed = null
    }

    BackHandler(enabled = page == MercyPage.CHAPLET) { praying = false }
    MotionContent(
        page, Modifier.fillMaxSize(),
        transitionSpec = { transportChange() }, label = "novena day"
    ) { current ->
        when (current) {
            MercyPage.PETITION -> MercyPetitionPage(model, item, stars, day, chaplet,
                onStart = {
                    if (active()) {
                        reading.markMercy(item, reading.mercyIndex(item) ?: 0)
                        praying = true
                    }
                },
                onConfirm = ::finish,
                onUndo = { if (active() && !praying && day.key in reading.prayed) reading.toggle(day) })
            MercyPage.CHAPLET -> {
                DevotionReader(actions, chaplet, stars, shelves, linkedDay = item, active = page == current,
                    onFinish = ::finish, onBack = { praying = false })
            }
            MercyPage.COMPLETE -> DayCompletion(actions, item, shelves,
                onUndo = if (completed?.newlyMarked == true) ::undo else null)
        }
    }
}

@Composable
private fun MercyPetitionPage(
    model: PrayerModel, item: Item, stars: Set<String>, day: Part, chaplet: Item,
    onStart: () -> Unit, onConfirm: () -> Unit, onUndo: () -> Unit
) {
    val petition = remember(item) { item.mercyPetition() }
    val colors = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    val completed = day.key in model.prayed
    var confirm by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(day.series.displayName(), model::back) {
            ReadingOptionsButton(model, passage = item.cues)
            Favorite(item, stars, model)
        }
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val compact = maxHeight < 510.dp || enlargedText
            val gap = if (compact) Space.row else Space.section
            val coverHeight = minOf(172.dp, (maxWidth - Space.edge * 2) / 2.16f)
            Column(
                Modifier.fillMaxWidth().verticalScroll(scroll).heightIn(min = maxHeight)
                    .padding(horizontal = Space.edge, vertical = readerTrailingInset),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                NovenaHeading(day, petition.title, model.prayed, compact)
                if (!compact) {
                    Spacer(Modifier.height(gap))
                    Artwork(R.drawable.print_mercy, Modifier.fillMaxWidth().height(coverHeight)
                        .clip(Space.large), item.cover)
                }
                Spacer(Modifier.height(gap))
                petition.paragraphs.forEachIndexed { index, text ->
                    if (index != 0) Spacer(Modifier.height(Space.row))
                    val closing = index > 0 && index == petition.paragraphs.lastIndex
                    Text(text, Modifier.fillMaxWidth(), style = if (closing) Type.response else Type.prayer,
                        color = if (closing) colors.primary else colors.onSurface)
                }
            }
        }
        val more = readMoreAction(scroll)
        Box(Modifier.align(Alignment.CenterHorizontally).padding(horizontal = Space.edge)) {
            if (completed) UndoDayMark(onUndo)
            else TextButton(onClick = { confirm = true }, enabled = more == null,
                modifier = Modifier.heightIn(min = Space.touch)) {
                Text(words("I prayed the Chaplet separately", "Naidasal ko na ang Koronilya"),
                    style = Type.label, textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(Space.small))
        val position = model.reading.mercyIndex(item)
        if (position != null) {
            val path = remember(chaplet) { DevotionPath(chaplet.readingPages()) }
            Text(path.savedPlace(position.coerceIn(path.steps.indices), chaplet),
                Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = Space.small),
                style = Type.label, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        ReaderActions(
            if (position != null) words("Resume the Chaplet", "Ituloy ang Koronilya")
            else words("Begin the Chaplet", "Simulan ang Koronilya"),
            more, advance = onStart)
    }
    if (confirm) {
        val n = day.number
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(words("Mark day $n as prayed?", "Markahang naidasal ang araw $n?")) },
            text = { Text(words("This completes the petition and the Chaplet for day $n.",
                "Matatapos ang kahilingan at ang Koronilya para sa araw $n.")) },
            confirmButton = {
                TextButton(onClick = { confirm = false; onConfirm() }) {
                    Text(words("Finish day $n", "Tapusin ang araw $n"))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(words("Cancel", "Kanselahin")) }
            }
        )
    }
}
