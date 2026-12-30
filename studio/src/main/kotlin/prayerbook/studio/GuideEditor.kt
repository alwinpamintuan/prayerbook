package prayerbook.studio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import prayerbook.devotions.starterGuide
import prayerbook.pack.*

internal fun Album.guideFor(entry: Entry) = entry.guide ?: starterGuide(id, entry.id)

/** Keep the entry and its assets untouched until the author applies the whole guide. */
internal fun Entry.withGuide(album: Album, value: Guide): Entry {
    val day = value.day?.run {
        copy(id = id.trim(), titleEn = titleEn.trim(), titleFil = titleFil.trim())
    }
    val content = value.copy(day = day)
    if (content == album.guideFor(this)) {
        checkGuide()
        return this
    }
    // An explicit empty guide on a starter suppresses the editorial defaults on the phone.
    val result = content.takeUnless { it == (starterGuide(album.id, id) ?: Guide()) }
    return copy(guide = result).also { it.checkGuide() }
}

@Composable internal fun GuideEditor(
    entry: Entry, album: Album, filipino: Boolean, apply: (Entry) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().clip(Round).background(Accent).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Mark("book_open")
        Column(Modifier.weight(1f)) {
            Text(if (filipino) "Gabay sa pagdarasal" else "Prayer guide", color = Warm, fontSize = 15.sp)
            Note(album.guideFor(entry)?.summary(filipino)?.takeIf { it.isNotBlank() }
                ?: if (filipino) "Okasyon, iskedyul at pagbasa" else "Occasions, timing and reading style")
        }
        Action(if (filipino) "Baguhin" else "Edit guide") { open = true }
    }
    if (open) Dialog({ open = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        GuidePanel(entry, album, filipino, dismiss = { open = false }) {
            apply(it)
            open = false
        }
    }
}

@Composable internal fun GuidePanel(
    entry: Entry, album: Album, filipino: Boolean,
    dismiss: () -> Unit, save: (Entry) -> Unit,
) {
    var draft by remember(entry) { mutableStateOf(album.guideFor(entry) ?: Guide()) }
    var reading by remember(entry) { mutableStateOf(draft.day != null || draft.privateReading) }
    var error by remember { mutableStateOf<String?>(null) }
    fun label(en: String, fil: String) = if (filipino) fil else en
    fun change(next: Guide) {
        error = null
        draft = next
    }
    Column(Modifier.widthIn(max = 812.dp).fillMaxWidth(.94f).fillMaxHeight(.9f)
        .clip(Round).background(SurfaceColor).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Label(label("Prayer guide", "Gabay sa pagdarasal"))
        Title(entry.label(filipino), 24)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Choice(label("Occasions and timing", "Okasyon at iskedyul"), !reading, "calendar") { reading = false }
            Choice(label("Reading and series", "Pagbasa at serye"), reading, "book_open") { reading = true }
        }
        HorizontalDivider(color = Line)
        key(reading) {
            ScrollArea(Modifier.fillMaxWidth().weight(1f)) {
                if (reading) ReadingForm(draft, entry, album, filipino, ::change)
                else DiscoveryForm(draft, filipino, ::change)
            }
        }
        HorizontalDivider(color = Line)
        error?.let { Note(it, color = MaterialTheme.colorScheme.error) }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = { change(Guide()) }, enabled = draft != Guide()) {
                Text(label("Clear guide", "Alisin ang gabay"))
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = dismiss) { Text(label("Cancel", "Kanselahin")) }
            Action(label("Apply", "Ilapat"), "check", primary = true) {
                val updated = try {
                    entry.withGuide(album, draft)
                } catch (invalid: IllegalArgumentException) {
                    error = invalid.message ?: label("Check this guide.", "Suriin ang gabay.")
                    return@Action
                }
                save(updated)
            }
        }
    }
}

@Composable private fun DiscoveryForm(guide: Guide, filipino: Boolean, update: (Guide) -> Unit) {
    Note(if (filipino) "Unahin ang pangunahing okasyon. Para sa parehong wika ang mga pinili."
        else "Choose the main occasion first, then any others. Both languages share these settings.")
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 600.dp) 3 else 2
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (row in Occasion.entries.chunked(columns)) {
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (item in row) {
                        val selected = item in guide.occasions
                        Row(Modifier.weight(1f).fillMaxHeight().clip(Round).background(if (selected) Accent else Subtle)
                            .toggleable(selected, role = Role.Checkbox) { checked ->
                                val tags = if (checked) guide.occasions + item else guide.occasions - item
                                update(guide.copy(occasions = tags))
                            }.padding(horizontal = 12.dp, vertical = 8.dp).heightIn(min = 30.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Checkbox(checked = selected, onCheckedChange = null)
                            Text(if (filipino) item.fil else item.en, fontSize = 14.sp,
                                lineHeight = 18.sp, color = if (selected) Gold else Warm)
                        }
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    Label(if (filipino) "Mungkahi sa Ngayon" else "Suggestions on Today")
    GuideMenu(guide.rhythm, listOf(null) + Rhythm.entries, { rhythm ->
        if (filipino) rhythm?.fil ?: "Walang iskedyul" else rhythm?.en ?: "No schedule"
    }) { update(guide.copy(rhythm = it)) }
    Note(if (filipino) "Batay sa petsa sa telepono ang mga mungkahi. Mababasa pa rin ang dasal anumang araw."
        else "Suggestions follow the date on the phone. The prayer stays available every day.")
}

@Composable internal fun <T> GuideMenu(
    selected: T, options: List<T>, title: (T) -> String, choose: (T) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box {
        Action(title(selected), "chevron_right") { open = true }
        DropdownMenu(open, onDismissRequest = { open = false }, modifier = Modifier.heightIn(max = 360.dp)) {
            for (option in options) {
                val chosen = selected == option
                DropdownMenuItem(
                    modifier = Modifier.semantics { this.selected = chosen },
                    text = { Text(title(option), color = if (chosen) Gold else Warm) },
                    trailingIcon = { if (chosen) Mark("check") },
                    onClick = { choose(option); open = false }
                )
            }
        }
    }
}
