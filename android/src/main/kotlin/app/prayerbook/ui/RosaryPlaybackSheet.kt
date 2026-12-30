package app.prayerbook.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.DevotionOptions
import app.prayerbook.data.GuideMode
import app.prayerbook.data.GuideOptions
import app.prayerbook.data.PrayerMode
import app.prayerbook.data.PrayerSize
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.PrayerModel
import prayerbook.core.Language

/** Apply only edits made in this sheet to the current transaction, including the active edition. */
internal fun Preferences.applyRosaryDraft(opened: Preferences, edited: Preferences): Preferences {
    if (language != opened.language) return this
    val before = opened.rosary
    val draft = edited.rosary
    val changeClock = draft.timed != before.timed || draft.focus != before.focus
    return copy(
        guide = guide.applyEdits(opened.guide, edited.guide),
        rosary = rosary.copy(
            mode = if (draft.mode != before.mode) draft.mode else rosary.mode,
            seconds = if (draft.seconds != before.seconds) draft.seconds else rosary.seconds,
            timed = if (changeClock) draft.timed else rosary.timed,
            focus = if (changeClock) draft.focus else rosary.focus,
            assist = if (draft.assist != before.assist) draft.assist else rosary.assist,
            vibrate = if (draft.vibrate != before.vibrate) draft.vibrate else rosary.vibrate,
        ),
        prayerSize = if (edited.prayerSize != opened.prayerSize) edited.prayerSize else prayerSize,
    )
}

@Composable
internal fun RosaryWaysSheet(model: PrayerModel, place: String, dismiss: () -> Unit) {
    GuideEditor(model, rosaryQuestion(), dismiss) { draft, edit ->
        val options = draft.rosary
        val guide = draft.guide
        RosaryModePicker(options.mode) { edit(draft.copy(rosary = options.copy(mode = it))) }
        Spacer(Modifier.height(Space.gap))
        when (options.mode) {
            PrayerMode.GUIDED -> {
                TimerSwitch(options) { edit(draft.copy(rosary = it)) }
                GuideHint(options.readHint())
            }
            PrayerMode.HANDS_FREE -> {
                ResponseChoice(guide, centered = true) { edit(draft.copy(guide = it)) }
                Spacer(Modifier.height(Space.gap))
                GuideHint(when {
                    phraseGuide -> phraseHint()
                    draft.language == Language.FIL -> "Teksto lang. Sundan ang gabay sa bawat butil."
                    guide.mode == GuideMode.LEAD -> "The guide begins each Hail Mary. You say the response."
                    else -> "Hear the guide and the response for each Hail Mary."
                })
            }
            PrayerMode.CONTEMPLATIVE -> {
                AssistSwitch(options.assist) { edit(draft.copy(rosary = options.copy(assist = it))) }
                GuideHint(if (options.assist) words("Follow the ten Hail Marys with your own beads.",
                    "Sundan ang sampung Aba Ginoong Maria sa sariling rosaryo.")
                else words("Count on your own beads. Tap a prayer to see its words.",
                    "Gamitin ang sariling rosaryo. Pindutin ang dasal para mabasa ito."))
            }
        }
        if (place.isNotBlank()) {
            HorizontalDivider(Modifier.padding(vertical = Space.row))
            Text(place, Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                style = Type.action, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
internal fun RosaryPlaybackSheet(model: PrayerModel, dismiss: () -> Unit) {
    val mode = remember { model.settings.value.rosary.mode }
    var expanded by remember { mutableStateOf(false) }
    GuideEditor(model, mode.rosaryTitle(), dismiss, icon = mode.rosarySymbol()) { draft, edit ->
        val options = draft.rosary
        val guide = draft.guide
        val guided = mode == PrayerMode.HANDS_FREE || (mode == PrayerMode.CONTEMPLATIVE && options.assist)
        val pacing = guided && !phraseGuide
        fun changeGuide(value: GuideOptions) = edit(draft.copy(guide = value))
        fun changeReader(value: DevotionOptions) = edit(draft.copy(rosary = value))

        if (mode == PrayerMode.GUIDED) {
            TimerSwitch(options, ::changeReader)
            if (options.timed) {
                SecondsStepper(words("Time per Hail Mary", "Bawat Aba Ginoong Maria"),
                    options.seconds, DevotionOptions.allowedSeconds) { changeReader(options.copy(seconds = it)) }
            }
            SettingSwitch(words("Hide extra controls", "Itago ang ibang kontrol"), options.focus) {
                changeReader(options.copy(focus = it, timed = !it && options.timed))
            }
        } else if (mode == PrayerMode.CONTEMPLATIVE) {
            AssistSwitch(options.assist) { changeReader(options.copy(assist = it)) }
        }

        if (guided) {
            ResponseChoice(guide, centered = false, ::changeGuide)
            Spacer(Modifier.height(if (expanded) Space.hair else Space.row))
            when {
                phraseGuide -> GuideHint(phraseHint())
                draft.language == Language.FIL -> GuideHint("Teksto lang ang gabay. Walang boses.")
                else -> {
                    GuideHeading(words("Narration speed", "Bilis ng pagbigkas"))
                    SpeedSegments(guide.speed) { changeGuide(guide.copy(speed = it)) }
                }
            }
            if (pacing && guide.mode == GuideMode.LEAD) {
                Spacer(Modifier.height(if (expanded) Space.hair else Space.small))
                SettingSwitch(words("Wait until I tap", "Hintayin ang pagpindot ko"), guide.waitForResponse) {
                    changeGuide(guide.copy(waitForResponse = it))
                }
                if (!guide.waitForResponse) {
                    SecondsStepper(words("Time to respond", "Oras ng pagtugon"), guide.responseSeconds,
                        GuideOptions.responseRange) { changeGuide(guide.copy(responseSeconds = it)) }
                }
            }
        } else {
            Spacer(Modifier.height(Space.gap))
            GuideHeading(words("Prayer text", "Teksto ng dasal"))
            GuideSegments(PrayerSize.entries.map { it.title() }, draft.prayerSize.ordinal) {
                edit(draft.copy(prayerSize = PrayerSize.entries[it]))
            }
        }
        MoreOptions(expanded) { expanded = !expanded }
        if (expanded) {
            if (pacing) {
                GuideHeading(words("Between prayers", "Sa pagitan ng mga dasal"))
                GuideSegments(listOf(words("Brief", "Maikli"), "Natural", words("Unhurried", "Marahan")), guide.gap) {
                    changeGuide(guide.copy(gap = it))
                }
                Spacer(Modifier.height(Space.small))
            }
            GuideHeading(words("Between mysteries", "Sa pagitan ng mga misteryo"))
            GuideSegments(listOf(words("Skip reflection", "Laktawan"), words("Pause 5 s", "Hinto 5 s"),
                words("Wait for me", "Hintayin ako")), guide.between) { changeGuide(guide.copy(between = it)) }
            if (pacing) {
                Spacer(Modifier.height(Space.small))
                GuideHeading(words("Background sound", "Tunog sa likuran"))
                SoundSegments(guide.sound) { changeGuide(guide.copy(sound = it)) }
            }
            if (mode != PrayerMode.CONTEMPLATIVE || guided) {
                SettingSwitch(words("Feel each bead", "Pagyanig sa bawat butil"), options.vibrate) {
                    changeReader(options.copy(vibrate = it))
                }
            }
        }
    }
}

@Composable
internal fun RosaryQuickSheet(model: PrayerModel, speed: Boolean, dismiss: () -> Unit) {
    val title = if (speed) words("Narration speed", "Bilis ng teksto") else words("Background sound", "Tunog sa likuran")
    GuideEditor(model, title, dismiss) { draft, edit ->
        val guide = draft.guide
        if (speed) {
            SpeedSegments(guide.speed) { edit(draft.copy(guide = guide.copy(speed = it))) }
            Spacer(Modifier.height(Space.gap))
            GuideHint(words("Applies to the next spoken line.", "Sa susunod na linya."))
        } else {
            SoundSegments(guide.sound) { edit(draft.copy(guide = guide.copy(sound = it))) }
        }
    }
}

@Composable
internal fun DevotionOptions.readHint() = if (timed)
    words("Each Hail Mary lasts $seconds seconds.", "Bawat Aba Ginoong Maria ay $seconds segundo.")
else words("Read at your own pace. Tap Next when you’re ready.",
    "Magbasa sa sarili mong bilis. Pindutin ang Susunod kapag handa ka na.")

@Composable
private fun phraseHint() = words("Read one phrase at a time. Tap Continue when you’re ready.",
    "Teksto lang. Pindutin ang Magpatuloy pagkatapos ng bawat bahagi.")

@Composable
internal fun AssistSwitch(checked: Boolean, change: (Boolean) -> Unit) =
    SettingSwitch(words("Pray with a guide", "Magdasal nang may gabay"), checked, change = change)

@Composable
private fun TimerSwitch(options: DevotionOptions, change: (DevotionOptions) -> Unit) {
    SettingSwitch(words("Timed beads", "Takdang oras bawat butil"), options.timed) {
        change(options.copy(timed = it, focus = !it && options.focus))
    }
}

@Composable
private fun ResponseChoice(guide: GuideOptions, centered: Boolean, change: (GuideOptions) -> Unit) {
    val roles = listOf(GuideMode.TOGETHER, GuideMode.LEAD)
    GuideHeading(words("Who says the response?", "Sino ang tutugon?"), centered)
    GuideSegments(roles.map { it.responseLabel() }, roles.indexOf(guide.mode)) {
        change(guide.copy(mode = roles[it]))
    }
}

@Composable
private fun MoreOptions(expanded: Boolean, toggle: () -> Unit) {
    val rotation by animateFloatAsState(if (expanded) -90f else 90f, MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "More options")
    val description = if (expanded) words("Expanded", "Bukas") else words("Collapsed", "Nakasara")
    val color = MaterialTheme.colorScheme.primary
    HorizontalDivider(Modifier.padding(top = if (expanded) Space.hair else Space.row))
    Row(Modifier.fillMaxWidth().heightIn(min = Space.touch).semantics { stateDescription = description }
        .press(toggle).padding(horizontal = Space.hair), horizontalArrangement = Arrangement.spacedBy(Space.gap),
        verticalAlignment = Alignment.CenterVertically) {
        Symbol(R.drawable.ic_settings_2, 20.dp, color)
        Text(words("More options", "Iba pang opsiyon"), Modifier.weight(1f), style = Type.action, color = color)
        Box(Modifier.rotate(rotation)) { Symbol(R.drawable.ic_chevron_right, 18.dp, color) }
    }
}

@Composable
private fun GuideHeading(title: String, centered: Boolean = false) {
    Text(title, Modifier.fillMaxWidth().padding(bottom = Space.hair).semantics { heading() }, style = Type.strong,
        textAlign = if (centered) TextAlign.Center else TextAlign.Start)
}

@Composable
private fun SpeedSegments(selected: Float, change: (Float) -> Unit) {
    val speeds = GuideOptions.speeds
    GuideSegments(speeds.map(::speedLabel), speeds.indexOf(selected)) { change(speeds[it]) }
}

@Composable
private fun SoundSegments(selected: Int, change: (Int) -> Unit) {
    val labels = listOf(words("Off", "Wala"), words("Chapel", "Kapilya"), words("Instrumental", "Musika"))
    GuideSegments(labels, selected, onSelect = change)
}

@Composable
private fun GuideEditor(
    model: PrayerModel, title: String, dismiss: () -> Unit, icon: Int? = null,
    content: @Composable (Preferences, (Preferences) -> Unit) -> Unit,
) {
    val opened = remember { model.settings.value }
    var draft by remember { mutableStateOf(opened) }
    OptionsSheet(onDismissRequest = dismiss) {
        BoxWithConstraints(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Space.edge)
            .padding(bottom = Space.small).semantics { paneTitle = title }) {
            // Keep Apply within reach. A short landscape window may need to scroll the whole sheet.
            val limited = maxHeight < 280.dp * LocalDensity.current.fontScale
            val scroll = rememberScrollState()
            Column(if (limited) Modifier.verticalScroll(scroll) else Modifier) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
                    if (icon != null) Symbol(icon, Space.section, MaterialTheme.colorScheme.primary)
                    Text(title, Modifier.weight(1f).semantics { heading() },
                        style = if (enlargedText) Type.strong else Type.section)
                    RoundAction(R.drawable.ic_x, words("Cancel", "Kanselahin"), tonal = false, action = dismiss)
                }
                Spacer(Modifier.height(Space.gap))
                Column(if (limited) Modifier else Modifier.weight(1f, fill = false).verticalScroll(scroll)) {
                    content(draft) { draft = it }
                }
                Spacer(Modifier.height(Space.gap))
                Button(onClick = {
                    val edited = draft
                    if (opened != edited) model.update { it.applyRosaryDraft(opened, edited) }
                    dismiss()
                }, modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp)) {
                    Text(words("Apply", "Ilapat"), style = Type.strong)
                    Spacer(Modifier.width(Space.small))
                    Symbol(R.drawable.ic_check)
                }
            }
        }
    }
}

@Composable
private fun SecondsStepper(title: String, seconds: Int, range: IntRange, onChange: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val container = Modifier.fillMaxWidth().background(colors.primary.copy(alpha = .08f), Space.corner)
        .padding(horizontal = Space.gap, vertical = Space.small)
    val controls: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val buttonColors = IconButtonDefaults.filledIconButtonColors(containerColor = colors.surface, contentColor = colors.primary)
            FilledIconButton(onClick = { onChange(seconds - 1) }, enabled = seconds > range.first,
                colors = buttonColors, modifier = Modifier.size(Space.touch)) {
                Symbol(R.drawable.ic_pace_minus, label = words("Shorter", "Paikliin"))
            }
            Text("$seconds s", Modifier.widthIn(min = 54.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = Type.strong, textAlign = TextAlign.Center)
            FilledIconButton(onClick = { onChange(seconds + 1) }, enabled = seconds < range.last,
                colors = buttonColors, modifier = Modifier.size(Space.touch)) {
                Symbol(R.drawable.ic_pace_plus, label = words("Longer", "Habaan"))
            }
        }
    }
    if (compactRows) {
        Column(container, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, Modifier.fillMaxWidth(), style = Type.strong)
            controls()
        }
    } else {
        Row(container, verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), style = Type.strong)
            controls()
        }
    }
}
