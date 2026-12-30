package app.prayerbook.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.GuideMode
import app.prayerbook.data.PrayerMode
import app.prayerbook.design.*
import prayerbook.core.Language

// Display order differs from the legacy reader's stored enum order.
private val rosaryWays = listOf(PrayerMode.GUIDED, PrayerMode.HANDS_FREE, PrayerMode.CONTEMPLATIVE)

@Composable
internal fun rosaryQuestion() = words("How would you like to pray?", "Paano mo nais magdasal?")

@Composable
internal fun PrayerMode.rosaryTitle() = when (this) {
    PrayerMode.GUIDED -> words("Read", "Bumasa")
    PrayerMode.HANDS_FREE -> words("Pray along", "May gabay")
    PrayerMode.CONTEMPLATIVE -> words("My rosary", "Rosaryo ko")
}

@Composable
internal fun PrayerMode.rosarySymbol() = when (this) {
    PrayerMode.GUIDED -> R.drawable.ic_book_open
    PrayerMode.HANDS_FREE -> if (LocalLanguage.current == Language.EN && !phraseGuide)
        R.drawable.ic_audio_lines else R.drawable.ic_pace_clock
    PrayerMode.CONTEMPLATIVE -> R.drawable.ic_devotion
}

@Composable
internal fun GuideMode.responseLabel() = if (this == GuideMode.LEAD) words("I’ll respond", "Ako ang tutugon")
    else if (phraseGuide) words("Read together", "Sabay tayo") else words("Both voices", "Sabay tayo")

@Composable
internal fun RosaryBadge(mode: PrayerMode, onClick: () -> Unit) {
    val textOnly = mode == PrayerMode.HANDS_FREE && (LocalLanguage.current == Language.FIL || phraseGuide)
    val title = mode.rosaryTitle() + if (textOnly) words(" · Text only", " · Teksto lang") else ""
    val change = words("Change prayer mode", "Baguhin ang paraan ng pagdarasal")
    val color = MaterialTheme.colorScheme.primary
    Row(Modifier.heightIn(min = Space.touch).semantics { onClick(label = change, action = null) }
        .press(onClick).padding(horizontal = Space.hair, vertical = Space.hair),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Symbol(mode.rosarySymbol(), 18.dp, color)
        Text(title, Modifier.weight(1f, fill = false), style = Type.action, color = color, textAlign = TextAlign.Center)
        Symbol(R.drawable.ic_chevron_right, 18.dp, color)
    }
}

@Composable
internal fun RosaryModePicker(mode: PrayerMode, onSelect: (PrayerMode) -> Unit) {
    GuideSegments(rosaryWays.map { it.rosaryTitle() }, rosaryWays.indexOf(mode),
        icons = rosaryWays.map { it.rosarySymbol() }) { onSelect(rosaryWays[it]) }
}

@Composable
internal fun GuideHint(message: String) {
    Text(message, Modifier.fillMaxWidth().padding(horizontal = Space.small),
        style = Type.detail.copy(lineBreak = LineBreak.Heading), color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center)
}

@Composable
internal fun GuideSegments(
    labels: List<String>, selected: Int, icons: List<Int>? = null, tonal: Boolean = false, onSelect: (Int) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
        val minimum = when (labels.size) {
            5 -> 50.dp
            4 -> 76.dp
            2 -> 132.dp
            else -> 98.dp
        }
        val stacked = maxWidth < minimum * labels.size * LocalDensity.current.fontScale + Space.hair * labels.lastIndex
        val gap = Arrangement.spacedBy(3.dp)
        if (stacked) {
            Column(verticalArrangement = gap) {
                labels.forEachIndexed { i, label ->
                    GuideSegment(label, i == selected, i, labels.lastIndex, icons?.get(i), true, tonal,
                        Modifier.fillMaxWidth()) { onSelect(i) }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = gap) {
                labels.forEachIndexed { i, label ->
                    GuideSegment(label, i == selected, i, labels.lastIndex, icons?.get(i), false, tonal,
                        Modifier.weight(1f).fillMaxHeight()) { onSelect(i) }
                }
            }
        }
    }
}

@Composable
private fun GuideSegment(
    label: String, selected: Boolean, index: Int, last: Int, icon: Int?,
    stacked: Boolean, tonal: Boolean, modifier: Modifier, onSelect: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val spec = MaterialTheme.motionScheme
    val active = if (tonal) colors.primaryContainer else colors.primary
    val onActive = if (tonal) colors.onPrimaryContainer else colors.onPrimary
    val color by animateColorAsState(if (selected) active else colors.surfaceContainer,
        spec.fastEffectsSpec(), label = "selection")
    val ink by animateColorAsState(if (selected) onActive else colors.onSurface,
        spec.fastEffectsSpec(), label = "segment ink")
    val radius by animateDpAsState(if (selected) 26.dp else 6.dp, spec.fastEffectsSpec(), label = "selection corners")
    val start = if (index == 0) 24.dp else radius
    val end = if (index == last) 24.dp else radius
    val shape = if (stacked) RoundedCornerShape(start, start, end, end)
        else RoundedCornerShape(start, end, end, start)
    val tile = icon != null && !stacked
    val control = modifier.heightIn(min = if (tile) 81.dp else Space.touch)
        .clip(shape).background(color).selectable(selected, role = Role.RadioButton, onClick = onSelect)
        .padding(horizontal = Space.hair, vertical = 6.dp)
    if (tile) {
        Box(control, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Space.small)) {
                Symbol(requireNotNull(icon), 24.dp, ink)
                Text(label, style = Type.action, color = ink, textAlign = TextAlign.Center)
            }
            if (selected) {
                Box(Modifier.align(Alignment.TopEnd).padding(end = 6.dp, top = Space.hair)
                    .size(16.dp).background(ink, CircleShape), contentAlignment = Alignment.Center) {
                    Symbol(R.drawable.ic_check, 13.dp, color)
                }
            }
        }
    } else {
        Row(control, verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.hair, Alignment.CenterHorizontally)) {
            if (icon != null) Symbol(icon, 22.dp, ink)
            if (selected && (last == 1 || stacked)) Symbol(R.drawable.ic_check, 17.dp, ink)
            Text(label, Modifier.weight(1f, fill = false), style = Type.action, color = ink, textAlign = TextAlign.Center)
        }
    }
}
