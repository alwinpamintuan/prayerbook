package app.prayerbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.prayerbook.R
import app.prayerbook.data.PrayerMode
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Mystery

private enum class RosaryStage { BEFORE, READ, AMEN }

/** Count whole prayers, not individual guide and response cues. */
internal fun Item.physicalRosaryStart(): Int? = readingPages()
    .indexOfFirst { page -> page.firstOrNull()?.decade == 1 }
    .takeIf { it >= 0 }

@Composable
internal fun RosaryFlow(actions: Actions, visit: Page.Reader, stars: Set<String>, shelves: List<Shelf>) {
    val model = actions.model
    val item = visit.item
    var stage by rememberSaveable(item.id) {
        mutableStateOf(if (model.reading.started(item)) RosaryStage.READ else RosaryStage.BEFORE)
    }
    var sets by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<Item?>(null) }
    fun begin(mode: PrayerMode) {
        if (stage != RosaryStage.BEFORE || model.stack.lastOrNull() !== visit) return
        if (model.settings.value.rosary.mode != mode) {
            model.update { it.copy(rosary = it.rosary.copy(mode = mode)) }
        }
        if (mode == PrayerMode.CONTEMPLATIVE && model.settings.value.rosary.firstMystery) {
            item.physicalRosaryStart()?.let { model.reading.mark(item, it) }
        }
        stage = RosaryStage.READ
    }
    fun choose(other: Item) {
        sets = false
        if (model.stack.lastOrNull() !== visit || other.id == item.id) return
        model.reading.onOpen(other)
        model.stack[model.stack.lastIndex] = Page.Reader(other).also { it.intention = visit.intention }
    }
    fun returnToClosing() {
        model.reading.mark(item, item.readingPages().lastIndex)
        stage = RosaryStage.READ
    }
    MotionContent(stage, Modifier.fillMaxSize(), transitionSpec = { transportChange() },
        label = "Rosary visit") { shown ->
        when (shown) {
            RosaryStage.BEFORE -> BeforePrayer(model, item, visit.intention, { visit.intention = it },
                onMysteries = { sets = true }, onBegin = ::begin, onBack = model::back)
            RosaryStage.READ -> DevotionReader(actions, item, stars, shelves,
                active = stage == shown, onFinish = { stage = RosaryStage.AMEN })
            RosaryStage.AMEN -> AmenFlow(item.subtitle, visit.intention, ::returnToClosing, model::back, model)
        }
    }
    if (sets) OptionsSheet(onDismissRequest = { sets = false }) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState())
            .padding(bottom = Space.section)) {
            Section(words("Choose mysteries", "Mga misteryo"))
            for (set in Mystery.entries) {
                val other = shelves.calendarRosary(set) ?: continue
                val place = model.reading.savedRosaryPlace(other)
                ListItem(
                    supportingContent = if (place != null) ({ Text(place, style = Type.detail) }) else null,
                    trailingContent = {
                        if (other.id == item.id) Symbol(R.drawable.ic_check, Space.section, MaterialTheme.colorScheme.primary)
                    }, modifier = Modifier.press {
                        if (place != null) preview = other else choose(other)
                    }) { Text(other.title, style = Type.strong) }
            }
        }
    }
    preview?.let { target ->
        SavedRosaryChoice(target, model.reading, dismiss = { preview = null }) { choose(target) }
    }
}

internal fun ReadingProgress.savedRosaryPlace(item: Item) =
    if (started(item)) item.placeLabel(index(item), includeStep = true) else null

/** Both mystery lists preview a saved place without promoting it to Today's latest prayer. */
@Composable
internal fun SavedRosaryChoice(item: Item, reading: ReadingProgress, dismiss: () -> Unit, open: () -> Unit) {
    AlertDialog(onDismissRequest = dismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.title, Modifier.weight(1f))
                RoundAction(R.drawable.ic_x, words("Cancel", "Kanselahin"), tonal = false, action = dismiss)
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Space.gap)) {
                Text(item.placeLabel(reading.index(item), includeStep = true),
                    style = Type.strong, color = MaterialTheme.colorScheme.primary)
                Text(words("Starting over clears this saved place.",
                    "Mabubura ang puwestong ito kung magsisimula kang muli."))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                dismiss()
                open()
            }) { Text(words("Continue", "Ituloy")) }
        },
        dismissButton = {
            TextButton(onClick = {
                dismiss()
                reading.mark(item, null)
                open()
            }) { Text(words("Start over", "Magsimulang muli")) }
        })
}

@Composable
internal fun AmenFlow(
    title: String, intention: Intention?, onReopen: () -> Unit, onDone: () -> Unit, model: PrayerModel? = null,
) {
    var quiet by rememberSaveable { mutableStateOf(false) }
    BackHandler { if (quiet) quiet = false else onDone() }
    if (quiet) PrayerSilence(model, title) { quiet = false }
    else PrayerAmen(title, intention, onPause = { quiet = true }, onReopen = onReopen, onDone = onDone)
}

/** A matching built-in cue is required before carrying a position across editions. */
@Composable
internal fun RosaryLanguage(model: PrayerModel, source: Item, index: Int) {
    val other = prayerbook.core.Language.entries.first { it != source.language }
    val candidate by produceState<Item?>(null, source) {
        value = model.resolve(app.prayerbook.data.Checkpoint(source.id, other, source.revision, 0))
    }
    val target = candidate ?: return
    val pair = remember(source, target, index) {
        matchingBookmark(source, target, index, model.reading.index(target).takeIf { model.reading.started(target) })
    } ?: return
    var confirm by remember(pair) { mutableStateOf(false) }
    fun switch(position: Int) {
        val page = model.stack.lastOrNull() as? Page.Reader ?: return
        if (page.item != source) return
        model.reading.mark(target, position)
        model.stack[model.stack.lastIndex] = Page.Reader(target).also {
            if (position == index) {
                it.intention = page.intention
                it.guideSession = page.guideSession
            }
        }
        model.update { it.copy(language = other) }
    }
    ReadingLanguage(source.language) {
        if (it == other) {
            if (pair.saved != null && pair.saved != index) confirm = true else switch(index)
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text(words("Where would you like to pray?", "Saan mo gustong magdasal?")) },
        text = { Text(target.title) },
        confirmButton = {
            TextButton(onClick = { switch(index) }) {
                Text(words("Continue here", "Ituloy dito") + " · " + source.rosaryPlace(index))
            }
        },
        dismissButton = {
            val saved = requireNotNull(pair.saved)
            TextButton(onClick = { switch(saved) }) {
                Text(words("Resume", "Ituloy") + " · " + target.rosaryPlace(saved))
            }
        })
}
