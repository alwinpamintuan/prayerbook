package app.prayerbook.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import prayerbook.core.BookletSpec
import prayerbook.core.Mystery
import prayerbook.core.Prayers
import prayerbook.core.UndasMode
import prayerbook.core.firstSubject
import prayerbook.core.title
import java.time.LocalDate

internal data class UndasSchedule(val mystery: Mystery, val label: String)

@Composable
internal fun UndasChooser(
    spec: BookletSpec,
    change: (BookletSpec) -> Unit,
    back: () -> Unit,
    date: LocalDate,
    seasonal: Boolean,
    contents: () -> Unit,
    begin: () -> Unit,
) {
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        val schedule = UndasSchedule(Prayers.today(date, seasonal), date.calendarLabel(LocalLanguage.current, "MMM d"))
        val location = words("At the graveside", "Sa puntod")
        Header(if (enlargedText) "Undas · $location" else words("For the departed", "Para sa mga yumao"), back) {
            RoundAction(R.drawable.ic_list, words("Order of prayer", "Pagkakasunod ng dasal"),
                tonal = false, action = contents)
        }
        BoxWithConstraints(Modifier.weight(1f)) {
            // Pin the chosen settings to their action. On a very short window let them
            // scroll together so neither the options nor the action can become unreachable.
            val pin = maxHeight >= (if (enlargedText) 430.dp else 320.dp)
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                    VisitChoices(spec, location, change)
                    if (!pin) VisitActions(spec, change, schedule, begin)
                }
                if (pin) VisitActions(spec, change, schedule, begin)
            }
        }
    }
}

@Composable
private fun VisitChoices(spec: BookletSpec, location: String, change: (BookletSpec) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge)
        .padding(top = Space.small, bottom = Space.gap), horizontalAlignment = Alignment.CenterHorizontally) {
        if (!enlargedText) {
            BookletIllustration { CandlePrint(it) }
            Text("Undas", style = Type.hero, modifier = Modifier.semantics { heading() })
            Text(location, style = Type.body, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(words("How would you like to pray?", "Paano ka magdarasal?"), style = Type.section,
                modifier = Modifier.fillMaxWidth().padding(top = if (shortPrayerWindow) Space.row else Space.section,
                    bottom = Space.gap).semantics { heading() })
        }
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Space.hair)) {
            UndasMode.entries.forEach { mode ->
                val title = when (mode) {
                    UndasMode.SHORT -> words("Short prayer", "Maikling panalangin")
                    UndasMode.FAMILY -> words("Family prayer", "Panalangin ng pamilya")
                    UndasMode.FULL -> words("With the Holy Rosary", "Kasama ang Santo Rosaryo")
                }
                val detail = when (mode) {
                    UndasMode.SHORT -> words("A quiet visit", "Sa puntod") + " · 1–2\u00a0min"
                    UndasMode.FAMILY -> words("Readings and responses", "Pagbasa at tugon") + " · 8–15\u00a0min"
                    UndasMode.FULL -> words("Five decades", "Limang dekada") + " · 25–40\u00a0min"
                }
                val icon = when (mode) {
                    UndasMode.SHORT -> R.drawable.ic_departed
                    UndasMode.FAMILY -> R.drawable.ic_family
                    UndasMode.FULL -> R.drawable.ic_devotion
                }
                BookletOption(title, detail, mode == spec.mode, mode.ordinal, UndasMode.entries.size, icon) {
                    change(spec.copy(mode = mode))
                }
            }
        }
    }
}

@Composable
private fun VisitActions(
    spec: BookletSpec, change: (BookletSpec) -> Unit, schedule: UndasSchedule, begin: () -> Unit,
) {
    if (spec.mode == UndasMode.FULL) {
        if (spec.mystery == BookletSpec(spec.id).mystery && schedule.mystery != spec.mystery) {
            val daily = schedule.mystery.title(LocalLanguage.current)
            Text(words("Undas · Glorious Mysteries\n${schedule.label} · $daily",
                "Undas · Mga Misteryo ng Luwalhati\n${schedule.label} · $daily"),
                Modifier.fillMaxWidth().padding(horizontal = Space.edge), style = Type.detail,
                textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        var choosingPetitions by rememberSaveable { mutableStateOf(false) }
        FlowRow(Modifier.fillMaxWidth().padding(horizontal = Space.edge, vertical = Space.small),
            horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Space.hair)) {
            MysteryButton(spec, change, schedule)
            val name = if (spec.includeLitany) words("Litany", "Litanya")
                else words("Short petitions", "Maiikling kahilingan")
            BookletChoiceButton(name, words("Choose petitions", "Pumili ng mga kahilingan")) {
                choosingPetitions = true
            }
        }
        if (choosingPetitions) {
            BookletPicker(words("After the Rosary", "Pagkatapos ng Rosaryo"), { choosingPetitions = false }) {
                BookletOption(words("Litany for the departed", "Litanya para sa mga yumao"),
                    words("Ten invocations", "Sampung pagsamo"), spec.includeLitany, 0, 2) {
                    choosingPetitions = false
                    change(spec.copy(includeLitany = true))
                }
                BookletOption(words("Short petitions", "Maiikling kahilingan"),
                    words("Four family responses", "Apat na tugon ng pamilya"), !spec.includeLitany, 1, 2) {
                    choosingPetitions = false
                    change(spec.copy(includeLitany = false))
                }
            }
        }
    } else Spacer(Modifier.height(Space.gap))
    val label = when (spec.mode) {
        UndasMode.SHORT -> words("Begin short prayer", "Simulan ang maikling dasal")
        UndasMode.FAMILY -> words("Begin family prayer", "Simulan ang dasal ng pamilya")
        UndasMode.FULL -> words("Pray with the Rosary", "Magdasal na may Rosaryo")
    }
    ReaderActions(label, more = null, advance = begin)
}

@Composable
internal fun MysteryButton(
    spec: BookletSpec, change: (BookletSpec) -> Unit, schedule: UndasSchedule? = null,
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    BookletChoiceButton(spec.mystery.title(LocalLanguage.current), words("Choose mysteries", "Pumili ng misteryo")) {
        picking = true
    }
    if (picking) MysteryPicker(spec.mystery, schedule, choose = {
        picking = false
        change(spec.copy(mystery = it))
    }, dismiss = { picking = false })
}

@Composable
private fun BookletChoiceButton(name: String, actionLabel: String, pick: () -> Unit) {
    FilledTonalButton(onClick = pick, modifier = Modifier.heightIn(min = Space.touch).semantics {
        onClick(label = actionLabel, action = null)
        liveRegion = LiveRegionMode.Polite
    }, contentPadding = PaddingValues(horizontal = Space.gap, vertical = Space.small)) {
        Text(name, modifier = Modifier.weight(1f, fill = false), style = Type.action, textAlign = TextAlign.Center)
        Spacer(Modifier.width(Space.hair))
        Box(Modifier.rotate(90f)) { Symbol(R.drawable.ic_chevron_right, 18.dp) }
    }
}

@Composable
private fun BookletOption(
    title: String, detail: String, active: Boolean, index: Int, count: Int,
    icon: Int? = null, choose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val fill by animateColorAsState(if (active) colors.primaryContainer else colors.surfaceContainer,
        MaterialTheme.motionScheme.fastEffectsSpec(), label = "booklet selection")
    val ink = if (active) colors.onPrimaryContainer else colors.onSurface
    Row(Modifier.fillMaxWidth().clip(segmentShape(index, count)).background(fill)
        .selectable(active, role = Role.RadioButton, onClick = choose)
        .heightIn(min = if (shortPrayerWindow || icon == null) 72.dp else 84.dp)
        .padding(horizontal = Space.row, vertical = Space.gap),
        horizontalArrangement = Arrangement.spacedBy(Space.gap), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null && !enlargedText) BookletSeal(icon, colors.surface, colors.primary)
        Column(Modifier.weight(1f)) {
            Text(title, style = Type.strong, color = ink)
            Text(detail, style = Type.detail, color = if (active) ink else colors.onSurfaceVariant)
        }
        if (active) {
            Box(Modifier.size(24.dp).background(colors.primary, CircleShape), contentAlignment = Alignment.Center) {
                Symbol(R.drawable.ic_check, 18.dp, colors.onPrimary)
            }
        } else {
            Spacer(Modifier.size(24.dp).border(2.dp, colors.onSurfaceVariant, CircleShape))
        }
    }
}

@Composable
private fun MysteryPicker(
    current: Mystery, schedule: UndasSchedule?, choose: (Mystery) -> Unit, dismiss: () -> Unit,
) {
    val language = LocalLanguage.current
    BookletPicker(words("Choose mysteries", "Pumili ng misteryo"), dismiss) {
        val sets = listOf(Mystery.GLORIOUS, Mystery.JOYFUL, Mystery.SORROWFUL, Mystery.LUMINOUS)
        sets.forEachIndexed { index, mystery ->
            val detail = when {
                schedule?.mystery == mystery -> words("Rosary for ${schedule.label}", "Rosaryo para sa ${schedule.label}")
                schedule != null && mystery == Mystery.GLORIOUS -> words("Undas default", "Karaniwang gamit sa Undas")
                else -> mystery.firstSubject(language)
            }
            BookletOption(mystery.title(language), detail,
                mystery == current, index, sets.size) { choose(mystery) }
        }
    }
}

@Composable
private fun BookletPicker(title: String, dismiss: () -> Unit, choices: @Composable ColumnScope.() -> Unit) {
    OptionsSheet(onDismissRequest = dismiss) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = Space.edge).padding(bottom = Space.section)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = Type.section,
                    modifier = Modifier.weight(1f).semantics { heading() })
                RoundAction(R.drawable.ic_x, words("Close", "Isara"), tonal = false, action = dismiss)
            }
            Column(Modifier.selectableGroup().padding(top = Space.small),
                verticalArrangement = Arrangement.spacedBy(Space.hair), content = choices)
        }
    }
}
