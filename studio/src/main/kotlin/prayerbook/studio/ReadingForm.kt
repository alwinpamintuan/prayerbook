package prayerbook.studio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import prayerbook.pack.*

/** Offer the first unassigned day without guessing the series from an entry title or play order. */
internal fun Album.availableDays(entry: Entry): List<SeriesDay> = entries.asSequence()
    .filterNot { it.id == entry.id }
    .mapNotNull { guideFor(it)?.day }
    .groupBy { it.id }.values.mapNotNull { series ->
        val used = series.map { it.number }.toSet()
        val first = series.first()
        val open = (1..first.total).firstOrNull { it !in used } ?: return@mapNotNull null
        first.copy(number = open)
    }

@Composable internal fun ReadingForm(
    guide: Guide, entry: Entry, album: Album, filipino: Boolean, update: (Guide) -> Unit
) {
    fun label(en: String, fil: String) = if (filipino) fil else en
    fun change(value: Guide) = update(if (value.supports(value.presentation)) value
        else value.copy(presentation = Presentation.AUTOMATIC))
    Label(label("Reading style", "Paraan ng pagbasa"))
    GuideMenu(guide.layout, ReadingLayout.entries, { if (filipino) it.fil else it.en }) {
        change(guide.copy(layout = it))
    }
    Note(when (guide.layout) {
        ReadingLayout.PLAIN -> label("Read as one continuous prayer. Use this style with recordings.",
            "Basahin nang tuloy-tuloy. Ito ang gamitin para sa mga rekording.")
        ReadingLayout.STEPS -> label(
            "Leave a blank line between pages. Give both languages the same number of pages, without media.",
            "Mag-iwan ng blangkong linya sa pagitan ng mga pahina. Pantayin ang bilang sa dalawang wika. Walang media.")
        ReadingLayout.RESPONSES -> label(
            "Use two lines per page, leader first and response second. Separate pairs with a blank line. Match both languages and omit media.",
            "Dalawang linya bawat pahina, una ang namumuno at ikalawa ang tugon. Mag-iwan ng blangkong linya sa pagitan ng mga pares. Pantayin ang bilang sa dalawang wika. Walang media.")
    })
    if (album.hasFixedSequence(entry)) {
        Note(label("This prayer already belongs to a built-in sequence.",
            "Bahagi na ng isang nakatakdang serye ang dasal na ito."), color = Gold)
        return
    }
    val choices = Presentation.entries.filter(guide::supports)
    if (choices.size > 1) {
        Label(label("Phone presentation", "Anyo sa telepono"))
        GuideMenu(guide.presentation, choices, { if (filipino) it.fil else it.en }) {
            change(guide.copy(presentation = it))
        }
        if (guide.presentation != Presentation.AUTOMATIC) Note(label(
            "Requires Prayerbook 0.8.1 or later. Use bilingual text without media.",
            "Kailangan ang Prayerbook 0.8.1 o mas bago. Gumamit ng teksto sa dalawang wika na walang media."
        ))
    }
    val day = guide.day
    if (day == null) {
        GuideSwitch(label("Private reading", "Pribadong pagbasa"),
            label("Skip reading history. Requires text in both languages, without media or a day counter.",
                "Huwag itala ang pagbasa. Kailangan ang teksto sa dalawang wika. Walang media o bilang ng araw."),
            guide.privateReading) { change(guide.copy(privateReading = it)) }
    }
    if (guide.privateReading) return
    GuideSwitch(label("Part of a series", "Bahagi ng serye"),
        label("Assign each day to one item in this album. Complete the series before sharing.",
            "Maglaan ng isang dasal bawat araw sa album na ito. Kumpletuhin ang serye bago ibahagi."),
        day != null) { enabled ->
        change(guide.copy(day = if (enabled) SeriesDay("", "", "", 1, 9) else null))
    }
    if (day != null) DayForm(day, album.availableDays(entry), filipino) { change(guide.copy(day = it)) }
}

@Composable private fun GuideSwitch(title: String, help: String, checked: Boolean, toggle: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = toggle),
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Warm, fontSize = 15.sp)
            Note(help)
        }
        Switch(checked, onCheckedChange = null)
    }
}

@Composable private fun DayForm(
    day: SeriesDay, openDays: List<SeriesDay>, filipino: Boolean, update: (SeriesDay) -> Unit
) {
    fun label(en: String, fil: String) = if (filipino) fil else en
    if (openDays.isNotEmpty()) {
        GuideMenu<SeriesDay?>(null, openDays, { series ->
            if (series == null) label("Fill from existing series", "Gamitin ang umiiral na serye")
            else label("${series.titleEn} · Day ${series.number}", "${series.titleFil} · Araw ${series.number}")
        }) { choice -> choice?.let(update) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Field(label("Series ID", "ID ng serye"), day.id, Modifier.weight(1f)) {
            update(day.copy(id = it.lowercase()))
        }
        DayField(label("Day", "Araw"), day.number) { update(day.copy(number = it)) }
        DayField(label("Total days", "Bilang ng araw"), day.total) { update(day.copy(total = it)) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Field(label("Series title in English", "Pamagat sa Ingles"), day.titleEn, Modifier.weight(1f)) {
            update(day.copy(titleEn = it))
        }
        Field(label("Series title in Filipino", "Pamagat sa Filipino"), day.titleFil, Modifier.weight(1f)) {
            update(day.copy(titleFil = it))
        }
    }
    Note(label("Use the same ID, both titles and total for every day. Keep the ID across revisions to retain progress.",
        "Gamitin ang parehong ID, mga pamagat at bilang ng araw sa buong serye. Panatilihin ang ID sa mga susunod na bersyon."))
}

@Composable private fun DayField(label: String, value: Int, update: (Int) -> Unit) {
    Field(label, value.takeIf { it > 0 }?.toString().orEmpty(), Modifier.width(142.dp)) {
        if (it.length <= 3 && it.all(Char::isDigit)) update(it.toIntOrNull() ?: 0)
    }
}
