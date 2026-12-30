package app.prayerbook.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.prayerbook.data.PrayerSize
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.PrayerModel
import prayerbook.core.Cue
import prayerbook.core.Language
import prayerbook.core.Prayers
import prayerbook.core.Voice

@Composable
fun ReadingOptionsButton(
    model: PrayerModel, visibility: (Boolean) -> Unit = {},
    passage: List<Cue> = emptyList(), responsive: Boolean = false, litany: Boolean = false, distance: Boolean = false,
    extra: @Composable () -> Unit = {},
) {
    var open by remember { mutableStateOf(false) }
    fun show(value: Boolean) {
        open = value
        visibility(value)
    }
    val label = words("Reading options", "Mga opsyon sa pagbasa")
    IconButton(onClick = { show(true) }, modifier = Modifier.size(Space.touch)
        .semantics { contentDescription = label }) {
        Text("Aa", style = Type.strong, color = MaterialTheme.colorScheme.onSurface)
    }
    if (open) {
        val prefs by model.settings.collectAsStateWithLifecycle()
        OptionsSheet(onDismissRequest = { show(false) }) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(bottom = Space.section)) {
                Section(label)
                extra()
                ReadingOptions(prefs, model::update, passage, responsive, litany, distance)
                Primary(words("Done", "Tapos"), app.prayerbook.R.drawable.ic_check,
                    Modifier.padding(horizontal = Space.edge).padding(top = Space.row).fillMaxWidth()) { show(false) }
            }
        }
    }
}

@Composable
internal fun ReadingLanguage(language: Language, change: (Language) -> Unit) {
    Column(Modifier.padding(horizontal = Space.edge).padding(bottom = Space.row),
        verticalArrangement = Arrangement.spacedBy(Space.gap)) {
        Text(words("Language", "Wika"), style = Type.strong)
        ChoiceGrid(Language.entries, 116.dp, language, label = {
            if (it == Language.EN) "English" else "Filipino"
        }, onChange = change)
    }
}

@Composable
internal fun PrayerSize.title() = when (this) {
    PrayerSize.COMPACT -> words("Compact", "Maliit")
    PrayerSize.STANDARD -> words("Standard", "Karaniwan")
    PrayerSize.LARGE -> words("Large", "Malaki")
    PrayerSize.EXTRA -> words("Extra large", "Mas malaki")
}

/** Keep short responses whole. Longer examples end at a phrase or a full word, even at 200% type. */
internal fun String.readingSample(): String {
    val opening = lineSequence().first().trim()
    if (opening.length <= 50) return opening
    val phrase = (15..49).firstOrNull { opening[it] in ",.?!;:" && opening[it + 1].isWhitespace() }
    if (phrase != null) return opening.take(phrase + 1)
    val word = opening.lastIndexOf(' ', startIndex = 50)
    return if (word > 0) opening.take(word).trimEnd() + "…" else opening.substringBefore(' ')
}

@Composable
fun ReadingOptions(
    prefs: Preferences, update: ((Preferences) -> Preferences) -> Unit, passage: List<Cue> = emptyList(),
    responsive: Boolean = false, litany: Boolean = false, distance: Boolean = false,
) {
    Column(Modifier.padding(horizontal = Space.edge), verticalArrangement = Arrangement.spacedBy(Space.gap)) {
        if (responsive) {
            Text(words("How you pray", "Paraan ng pagdarasal"), style = Type.strong)
            ChoiceGrid(listOf(false, true), 116.dp, prefs.groupReading, label = {
                if (it) words("Group", "Sabay-sabay") else words("Personal", "Mag-isa")
            }) { update { current -> current.copy(groupReading = it) } }
        }
        Text(words("Prayer text size", "Laki ng teksto ng dasal"), style = Type.strong)
        ChoiceGrid(PrayerSize.entries, 116.dp, prefs.prayerSize, label = { it.title() }) {
            update { current -> current.copy(prayerSize = it) }
        }
        val sample = passage.ifEmpty {
            remember(prefs.language) { Prayers.familiar(prefs.language).single { it.id == "hail-mary" }.cues }
        }
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer, Space.corner)
            .animateContentSize(MaterialTheme.motionScheme.fastSpatialSpec()).padding(Space.row),
            verticalArrangement = Arrangement.spacedBy(Space.small)) {
            sample.take(2).forEach { line ->
                val response = line.voice == Voice.RESPONSE && (!responsive || prefs.groupReading)
                val style = when {
                    litany && response -> Type.invocationResponse
                    litany -> Type.invocation
                    distance && response -> Type.ritualResponse
                    distance -> Type.distancePrayer
                    response -> Type.response
                    else -> Type.prayer
                }
                Text(line.text.readingSample(), style = style,
                    color = if (response) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
            }
        }
        SettingSwitch(words("Clear type", "Malinaw na titik"), prefs.clearType,
            words("Atkinson Hyperlegible for text and controls", "Atkinson Hyperlegible sa teksto at mga pindutan")) {
            update { current -> current.copy(clearType = it) }
        }
        SettingSwitch(words("Higher contrast", "Mas malinaw na teksto"), prefs.highContrast,
            words("Stronger contrast for prayer text and controls", "Mas malinaw na dasal at mga pindutan")) {
            update { current -> current.copy(highContrast = it) }
        }
        SettingSwitch(words("Keep screen awake", "Panatilihing bukas ang screen"), prefs.keepAwake,
            words("While reading or pausing in silence", "Habang nagbabasa o nananahimik")) {
            update { current -> current.copy(keepAwake = it) }
        }
    }
}

@Composable
fun SettingSwitch(label: String, checked: Boolean, detail: String? = null, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = Space.touch)
        .toggleable(checked, role = Role.Switch, onValueChange = change).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.row)) {
        Column(Modifier.weight(1f)) {
            Text(label, style = Type.strong)
            if (detail != null) Text(detail, style = Type.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, onCheckedChange = null)
    }
}
