package app.prayerbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.Mystery

private enum class RosaryStage { BEFORE, READ, AMEN }

@Composable
internal fun RosaryFlow(actions: Actions, visit: Page.Reader, stars: Set<String>, shelves: List<Shelf>) {
    val model = actions.model
    val item = visit.item
    var stage by rememberSaveable(item.id) {
        mutableStateOf(if (model.reading.started(item)) RosaryStage.READ else RosaryStage.BEFORE)
    }
    var sets by remember { mutableStateOf(false) }
    var quiet by remember { mutableStateOf(false) }
    fun returnToClosing() {
        model.reading.mark(item, item.readingPages().lastIndex)
        stage = RosaryStage.READ
    }
    if (quiet) {
        BackHandler { quiet = false }
        PrayerSilence { quiet = false }
        return
    }
    MotionContent(stage, Modifier.fillMaxSize(), transitionSpec = { transportChange() },
        label = "Rosary visit") { shown ->
        when (shown) {
            RosaryStage.BEFORE -> BeforePrayer(model, item, visit.intention, { visit.intention = it },
                onMysteries = { sets = true }, onBegin = { stage = RosaryStage.READ },
                onPause = { quiet = true }, onBack = model::back)
            RosaryStage.READ -> DevotionReader(actions, item, stars, shelves,
                active = stage == shown, onFinish = { stage = RosaryStage.AMEN })
            RosaryStage.AMEN -> AmenFlow(item.subtitle, visit.intention, ::returnToClosing, model::back)
        }
    }
    if (sets) OptionsSheet(onDismissRequest = { sets = false }) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState())
            .padding(bottom = Space.section)) {
            Section(words("Choose mysteries", "Mga misteryo"))
            for (set in Mystery.entries) {
                val other = shelves.calendarRosary(set) ?: continue
                ListItem(headlineContent = { Text(other.title, style = Type.strong) },
                    trailingContent = {
                        if (other.id == item.id) Symbol(R.drawable.ic_check, Space.section, MaterialTheme.colorScheme.primary)
                    }, modifier = Modifier.press {
                        sets = false
                        if (model.stack.lastOrNull() === visit && other.id != item.id) {
                            model.reading.onOpen(other)
                            model.stack[model.stack.lastIndex] = Page.Reader(other).also { it.intention = visit.intention }
                        }
                    })
            }
        }
    }
}

@Composable
internal fun AmenFlow(title: String, intention: Intention?, onBack: () -> Unit, onDone: () -> Unit) {
    var quiet by remember { mutableStateOf(false) }
    fun back() { if (quiet) quiet = false else onBack() }
    BackHandler(onBack = ::back)
    if (quiet) PrayerSilence { quiet = false }
    else PrayerAmen(title, intention, onPause = { quiet = true }, onBack = ::back, onDone = onDone)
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
        model.stack[model.stack.lastIndex] = Page.Reader(target).also { it.intention = page.intention }
        model.update(model.settings.value.copy(language = other))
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
                Text(words("Continue here", "Ituloy dito") + " · " + source.placeLabel(index, true))
            }
        },
        dismissButton = {
            val saved = requireNotNull(pair.saved)
            TextButton(onClick = { switch(saved) }) {
                Text(words("Resume", "Ituloy") + " · " + source.placeLabel(saved, true))
            }
        })
}
