package app.prayerbook.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.PrayerMode
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.model.PrayerModel
import app.prayerbook.model.Series
import app.prayerbook.model.pick
import prayerbook.core.Cue

@Composable
internal fun PrayerMode.label() = when (this) {
    PrayerMode.GUIDED -> words("Guided", "May gabay")
    PrayerMode.CONTEMPLATIVE -> words("Contemplative", "Gamit ang rosaryo")
    PrayerMode.HANDS_FREE -> words("Hands-free", "Kusang paglipat")
}

private val PrayerMode.icon: Int
    get() = when (this) {
        PrayerMode.GUIDED -> R.drawable.ic_book_open
        PrayerMode.CONTEMPLATIVE -> R.drawable.ic_contemplate
        PrayerMode.HANDS_FREE -> R.drawable.ic_devotion_timer
    }

@Composable
private fun PrayerMode.description() = when (this) {
    PrayerMode.GUIDED -> words("Advance one bead at a time.", "Pindutin para sa bawat butil.")
    PrayerMode.CONTEMPLATIVE -> words("Follow the decade with your own beads.",
        "Sundan ang dekada gamit ang iyong rosaryo.")
    PrayerMode.HANDS_FREE -> words("Follow ten beads at your own pace. Pause after each set.",
        "Sundan ang sampung butil sa iyong bilis. Huminto matapos ang bawat dekada.")
}

@Composable
internal fun DevotionBar(
    model: PrayerModel, item: Item, mode: PrayerMode, passage: List<prayerbook.core.Cue>,
    back: () -> Unit, modes: () -> Unit, options: (Boolean) -> Unit, choose: () -> Unit,
    focus: (() -> Unit)? = null, playback: (() -> Unit)? = null, language: @Composable () -> Unit = {},
) {
    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = Space.small, vertical = Space.hair),
        verticalAlignment = Alignment.CenterVertically) {
        RoundAction(R.drawable.ic_arrow_left, words("Back", "Bumalik"), false, action = back)
        val label = words("Change prayer mode", "Baguhin ang paraan ng pagdarasal")
        val modeName = if (item.id.startsWith("rosary-")) mode.rosaryTitle() else mode.label()
        val colors = MaterialTheme.colorScheme
        Box(Modifier.weight(1f)) {
            Row(Modifier.heightIn(min = Space.touch)
                .semantics(mergeDescendants = true) { onClick(label = label, action = null) }
                .press(modes), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.background(colors.surfaceContainer, Space.corner)
                    .padding(horizontal = Space.gap, vertical = Space.small),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (fitsTextRow(if (focus == null) 330.dp else 378.dp)) {
                        Text(modeName, Modifier.weight(1f, fill = false), style = Type.strong)
                    } else {
                        Symbol(mode.icon, 22.dp, colors.primary, modeName)
                    }
                    Spacer(Modifier.width(Space.hair))
                    Box(Modifier.rotate(90f)) { Symbol(R.drawable.ic_chevron_right, 18.dp, colors.primary) }
                }
            }
        }
        val focusLabel = words("Focus", "Tumutok")
        if (focus != null) RoundAction(R.drawable.ic_focus, focusLabel, false, action = focus)
        if (playback != null) RoundAction(R.drawable.ic_settings_2,
            words("Playback settings", "Mga setting ng gabay"), false, action = playback)
        ReadingOptionsButton(model, options, passage) {
            if (focus != null) {
                ListItem(
                    supportingContent = {
                        Text(words("Hide controls. Tap the prayer to advance.",
                            "Itago ang mga kontrol. Pindutin ang dasal para umusad."), style = Type.detail)
                    },
                    leadingContent = { Symbol(R.drawable.ic_focus, color = colors.primary) },
                    modifier = Modifier.padding(horizontal = Space.edge).padding(bottom = Space.row)
                        .clip(Space.corner).press {
                            options(false)
                            focus()
                        },
                    colors = ListItemDefaults.colors(containerColor = colors.surfaceContainerHigh),
                ) { Text(focusLabel, style = Type.strong) }
            }
            language()
        }
        RoundAction(R.drawable.ic_list, item.navigationTitle(), false, action = choose)
    }
}

@Composable
internal fun PrayerModePicker(
    selected: PrayerMode, item: Item, path: DevotionPath, index: Int, linkedDay: Int?,
    dismiss: () -> Unit, select: (PrayerMode, Int) -> Unit,
) {
    val physical = path.page(index, selected) == DevotionPage.DECADE
    // Only committing a mode changes the bookmark. Back and dismissal discard a draft bead.
    var draft by remember(index) { mutableIntStateOf(index) }
    var choosing by remember(index) { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    OptionsSheet(onDismissRequest = dismiss) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = Space.edge).padding(bottom = Space.section)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(words("Prayer mode", "Paraan ng pagdarasal"),
                    Modifier.weight(1f).semantics { heading() }, style = Type.section)
                RoundAction(R.drawable.ic_x, words("Close", "Isara"), false, action = dismiss)
            }
            if (physical) {
                Text(words("Last saved on this phone", "Huling naitala sa teleponong ito"),
                    style = Type.detail, color = colors.onSurfaceVariant)
                Text(item.dayContext(linkedDay, path.savedPlace(index, item)), style = Type.strong)
                TextButton(onClick = { choosing = !choosing }, contentPadding = PaddingValues(0.dp)) {
                    Symbol(R.drawable.ic_list, 20.dp)
                    Spacer(Modifier.width(Space.small))
                    Text(if (choosing) words("Hide beads", "Itago ang mga butil")
                        else words("Choose another bead", "Pumili ng ibang butil"), style = Type.action)
                }
                if (choosing) {
                    BeadSelector(path.smallBeads(index), path.steps, item, draft) {
                        draft = it
                        choosing = false
                    }
                }
                if (draft != index) {
                    val n = path.steps[draft].bead
                    Text(words("Choose a mode to continue at bead $n", "Pumili ng paraan para ituloy sa butil $n"),
                        Modifier.padding(bottom = Space.gap).semantics { liveRegion = LiveRegionMode.Polite },
                        color = colors.primary, style = Type.label)
                }
            } else {
                Text(item.dayContext(linkedDay, path.savedPlace(index, item)), Modifier.padding(bottom = Space.row),
                    style = Type.detail, color = colors.onSurfaceVariant)
            }
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Space.hair)) {
                for (mode in PrayerMode.entries) {
                    val bead = path.steps[draft].bead
                    val resume = if (physical && mode == PrayerMode.GUIDED && bead > 0)
                        words("Continue at bead $bead", "Ituloy sa butil $bead") else null
                    ModeRow(mode, mode == selected, resume) { select(mode, draft) }
                }
            }
        }
    }
}

@Composable
private fun ModeRow(mode: PrayerMode, active: Boolean, resume: String?, choose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val ink = if (active) colors.onPrimaryContainer else colors.onSurface
    val shape = segmentShape(mode.ordinal, PrayerMode.entries.size)
    Surface(shape = shape, color = if (active) colors.primaryContainer else colors.surfaceContainer) {
        Row(Modifier.fillMaxWidth().selectable(active, role = Role.RadioButton, onClick = choose)
            .padding(Space.row), horizontalArrangement = Arrangement.spacedBy(Space.gap),
            verticalAlignment = Alignment.CenterVertically) {
            if (!enlargedText) Box(Modifier.size(44.dp)
                .background(if (active) colors.primary else colors.surface,
                    if (active) Emblems.rosette else CircleShape), contentAlignment = Alignment.Center) {
                Symbol(mode.icon, 24.dp, if (active) colors.onPrimary else colors.primary)
            }
            Column(Modifier.weight(1f)) {
                Text(mode.label(), style = Type.strong, color = ink)
                Text(resume ?: mode.description(), style = Type.detail, color = if (active) ink else colors.onSurfaceVariant)
            }
            RadioButton(selected = active, onClick = null,
                colors = RadioButtonDefaults.colors(selectedColor = ink))
        }
    }
}

/** The progress strip accompanies a spoken chapter label. */
@Composable
internal fun DecadeProgress(decade: Int, count: Int = 5) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(top = Space.row, bottom = Space.gap),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
        for (n in 1..count) {
            Box(Modifier.height(6.dp).width(if (n == decade) 34.dp else 17.dp)
                .background(if (n <= decade) colors.primary else colors.outlineVariant, CircleShape))
        }
    }
}

@Composable
internal fun DevotionHeading(item: Item, cue: Cue, linkedDay: Int? = null) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge), horizontalAlignment = Alignment.CenterHorizontally) {
        DecadeProgress(cue.decade)
        ChapterText(item, cue, linkedDay = linkedDay)
    }
}

@Composable
internal fun ColumnScope.ChapterText(item: Item, cue: Cue, compact: Boolean = false, linkedDay: Int? = null) {
    Text(item.decadeName(cue, linkedDay = linkedDay), Modifier.align(Alignment.CenterHorizontally),
        style = Type.label, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    Text(cue.mystery ?: item.title, Modifier.align(Alignment.CenterHorizontally)
        .padding(top = Space.hair).semantics { heading() }, style = if (compact) Type.strong else Type.section, textAlign = TextAlign.Center)
}

internal fun Item.dayContext(linkedDay: Int?, label: String): String {
    if (linkedDay == null) return label
    val count = Series.MERCY.length
    val day = language.pick("Day $linkedDay of $count", "Araw $linkedDay sa $count")
    return "$day · $label"
}

internal fun Item.decadeName(cue: Cue, generic: Boolean = false, linkedDay: Int? = null): String {
    val ordinal = when (cue.decade) {
        1 -> language.pick("First", "Unang")
        2 -> language.pick("Second", "Ikalawang")
        3 -> language.pick("Third", "Ikatlong")
        4 -> language.pick("Fourth", "Ikaapat na")
        else -> language.pick("Fifth", "Ikalimang")
    }
    val subject = when (id.takeUnless { generic }) {
        "rosary-joyful" -> language.pick("Joyful Mystery", "Misteryo ng Tuwa")
        "rosary-sorrowful" -> language.pick("Sorrowful Mystery", "Misteryo ng Hapis")
        "rosary-glorious" -> language.pick("Glorious Mystery", "Misteryo ng Luwalhati")
        "rosary-luminous" -> language.pick("Luminous Mystery", "Misteryo ng Liwanag")
        else -> language.pick("decade", "dekada")
    }
    return dayContext(linkedDay, "$ordinal $subject")
}
