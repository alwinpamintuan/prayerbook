package prayerbook.studio

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import prayerbook.design.CollectionSeal
import prayerbook.pack.Credit
import prayerbook.pack.Entry
import prayerbook.pack.ReadingLayout
import prayerbook.pack.Seal
import prayerbook.pack.creditKeys
import java.awt.Desktop

private fun Seal.title(filipino: Boolean): String = if (!filipino) label else when (this) {
    Seal.ROSARY -> "Rosaryo"
    Seal.MERCY -> "Maawaing puso"
    Seal.FAMILIAR -> "Aklat-dasalan"
    Seal.EVERYDAY -> "Pagsikat ng araw"
    Seal.MARIAN -> "Liryo"
    Seal.FILIPINO -> "Parol"
    Seal.NOVENAS -> "Siyam na araw"
    Seal.LITANIES -> "Kandila"
    Seal.STATIONS -> "Krus"
    Seal.HEALING -> "Sanga ng olibo"
    Seal.FAMILY -> "Tahanan"
    Seal.SEASONS -> "Korona"
    Seal.DEPARTED -> "Kandila sa lamay"
    Seal.EUCHARIST -> "Kalis"
    Seal.CONFESSION -> "Kalapati"
    Seal.SHRINES -> "Basilika"
    Seal.OCCASIONS -> "Palumpon"
}

@Composable private fun AlbumCover(s: StudioState, modifier: Modifier) = with(s) {
    val draft = s.draft
    val album = draft.album
    val photo = album.cover?.let(draft.files::get)
    if (photo != null) {
        Artwork(photo, modifier.semantics { contentDescription = words("Cover image, ", "Pabalat, ") + photo.name })
    } else {
        val seal = Seal.resolve(album.id, album.seal)
        CollectionSeal(seal, modifier.semantics { contentDescription = words("Collection symbol, ", "Simbolo, ") + seal.title(filipino) })
    }
}

@Composable private fun SymbolPicker(s: StudioState) = with(s) {
    var expanded by remember(album.id) { mutableStateOf(false) }
    val automatic = Seal.resolve(album.id)
    val current = Seal.resolve(album.id, album.seal)
    Note(if (album.seal == null) words("Automatic · ", "Awtomatiko · ") + automatic.title(filipino) else current.title(filipino), color = Gold)
    Box {
        Action(words("Choose symbol", "Pumili ng simbolo"), modifier = Modifier.fillMaxWidth()) { expanded = true }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false },
            modifier = Modifier.width(272.dp).heightIn(max = 384.dp)) {
            for (option in listOf<Seal?>(null) + Seal.entries) {
                val chosen = album.seal == option?.key
                DropdownMenuItem(
                    modifier = Modifier.semantics { selected = chosen },
                    text = { Text(option?.title(filipino) ?: words("Automatic", "Awtomatiko"), color = if (chosen) Gold else Warm) },
                    leadingIcon = { CollectionSeal(option ?: automatic, Modifier.size(36.dp)) },
                    trailingIcon = { if (chosen) Mark("check", Gold, 17) },
                    onClick = {
                        edit(draft.change(album.copy(seal = option?.key)))
                        expanded = false
                    }
                )
                if (option == null) HorizontalDivider(color = Line)
            }
        }
    }
}

@Composable internal fun AlbumDetails(s: StudioState) = with(s) {
    ScrollArea(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(34.dp)) {
            Column(Modifier.width(188.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AlbumCover(s, Modifier.size(188.dp).clip(Round))
                if (album.cover == null) SymbolPicker(s)
                Action(if (album.cover == null) words("Choose cover", "Pumili ng pabalat") else words("Replace cover", "Palitan ang pabalat"), "folder_open",
                    modifier = Modifier.fillMaxWidth()) {
                    pick("Select a PNG, JPEG or WebP cover")?.let { file ->
                        attempt {
                            require(file.extension.lowercase() in listOf("jpg", "jpeg", "png", "webp") &&
                                file.length() <= 12L * 1024 * 1024) { "Choose a JPEG, PNG or WebP file under 12 MiB." }
                            val image = org.jetbrains.skia.Image.makeFromEncoded(file.readBytes())
                            require(image.width.toLong() * image.height <= 24_000_000) { "Choose an image under 24 megapixels." }
                            edit(draft.attach(file) { album.copy(cover = it) })
                        }
                    }
                }
                if (album.cover != null)
                    TextButton(onClick = { edit(draft.change(album.copy(cover = null))) }) { Text(words("Remove cover", "Alisin ang pabalat")) }
                else Note(words("A square JPEG, PNG or WebP can replace the symbol.", "Maaaring ipalit sa simbolo ang parisukat na JPEG, PNG o WebP."))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Title(words("Album details", "Mga detalye ng album"))
                Note(words("Add a title in either language. Use both to follow the phone’s language setting.", "Maglagay ng pamagat. Gamitin ang dalawang wika para masunod ang wika ng telepono."))
                Field(words("English title", "Pamagat sa Ingles"), album.titleEn) { edit(draft.change(album.copy(titleEn = it))) }
                Field(words("Filipino title", "Pamagat sa Filipino"), album.titleFil) { edit(draft.change(album.copy(titleFil = it))) }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (idLocked) Column(Modifier.weight(1f)) {
                        Label(words("Album ID", "ID ng album"))
                        Note(album.id)
                    } else Field(words("Album ID", "ID ng album"), album.id, Modifier.weight(1f)) {
                        edit(draft.change(album.copy(id = it.trim().lowercase())))
                    }
                    Field(words("Revision", "Bersyon"), if (album.version == 0) "" else album.version.toString(), Modifier.width(120.dp)) {
                        if (it.isEmpty() || it.toIntOrNull() != null)
                            edit(draft.change(album.copy(version = it.toIntOrNull() ?: 0)))
                    }
                }
                Note(words("Keep the ID for future updates. Each new revision replaces this album on paired phones.", "Panatilihin ang ID sa mga susunod na bersyon. Papalitan ng bagong bersyon ang album sa mga nakakonektang telepono."))
                Action(words("Edit items", "I-edit ang mga dasal"), "arrow_right", primary = true) { section = Section.Entries }
            }
        }
        HorizontalDivider(color = Line)
        Note(words("Export saves a file for manual import. Publishing adds a copy to this computer’s collection for home Wi-Fi sharing.", "I-export para mailipat ang file nang mano-mano. Ilathala sa computer na ito para maibahagi sa Wi-Fi sa bahay."))
    }
}

@Composable internal fun Entries(s: StudioState) = with(s) {
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
        Column(Modifier.width(206.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Label(words("Play order", "Pagkakasunod"))
            ScrollArea(Modifier.fillMaxWidth().weight(1f)) {
                album.entries.forEachIndexed { position, item ->
                    Row(Modifier.fillMaxWidth().clip(Round)
                        .background(if (position == index) Accent else Subtle)
                        .clickable { index = position }.padding(horizontal = 12.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        Note((position + 1).toString().padStart(2, '0'), color = Gold)
                        Text(item.label(filipino), color = Warm, maxLines = 2,
                            overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
                    }
                }
            }
            Action(words("Add item", "Magdagdag"), "plus", enabled = album.entries.size < 200, modifier = Modifier.fillMaxWidth()) {
                edit(draft.change(album.copy(entries = album.entries + freshEntry())))
                index = album.entries.lastIndex
            }
            Spacer(Modifier.height(4.dp))
        }
        key(entry.id, filipino) {
            ScrollArea(Modifier.weight(1f).fillMaxHeight()) { ItemForm(s) }
        }
    }
}

internal fun Entry.label(filipino: Boolean): String =
    (if (filipino) titleFil.ifBlank { titleEn } else titleEn.ifBlank { titleFil }).ifBlank { if (filipino) "Walang pamagat" else "Untitled item" }

@Composable private fun ItemForm(s: StudioState) = with(s) {
    var pendingDelete by remember { mutableStateOf(false) }
    val lang = if (filipino) "Filipino" else "English"
    fun update(value: Entry) = edit(draft.replace(index, value))
    fun move(position: Int) {
        edit(draft.move(index, position))
        index = position
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Title(words("Item ", "Dasal ") + (index + 1), 23, Modifier.weight(1f))
        TextButton(enabled = index > 0, onClick = { move(index - 1) }) { Text(words("Move up", "Itaas")) }
        TextButton(enabled = index < album.entries.lastIndex, onClick = { move(index + 1) }) { Text(words("Move down", "Ibaba")) }
        TextButton(enabled = album.entries.size > 1, onClick = { pendingDelete = true }) { Text(words("Remove", "Alisin")) }
    }
    Field(words("$lang title", "Pamagat sa Filipino"), if (filipino) entry.titleFil else entry.titleEn) {
        update(if (filipino) entry.copy(titleFil = it) else entry.copy(titleEn = it))
    }
    Field(words("Prayer text", "Teksto ng dasal"), if (filipino) entry.textFil else entry.textEn, lines = 4) {
        update(if (filipino) entry.copy(textFil = it) else entry.copy(textEn = it))
    }
    GuideEditor(entry, album, filipino, ::update)
    val guide = album.guideFor(entry)
    if (guide != null && (guide.privateReading || guide.layout != ReadingLayout.PLAIN || guide.presentation != prayerbook.pack.Presentation.AUTOMATIC)) {
        Note(if (filipino) "Para makapagdagdag ng rekording, piliin ang Karaniwang teksto at alisin ang Pribadong pagbasa."
            else "To attach a recording, choose Simple text with Private reading off.")
    } else MediaEditor(s, lang, ::update)
    if (pendingDelete) AlertDialog(
        onDismissRequest = { pendingDelete = false }, title = { Title(words("Remove this item?", "Alisin ang dasal na ito?")) },
        text = { Text(words("${entry.label(false)} will be removed from this draft.",
            "Aalisin sa album na ito ang “${entry.label(true)}”.")) },
        confirmButton = { TextButton(onClick = {
            val next = album.entries.toMutableList().apply { removeAt(index) }
            index = minOf(index, next.lastIndex)
            edit(draft.change(album.copy(entries = next)))
        }) { Text(words("Remove item", "Alisin ang dasal")) } },
        dismissButton = { TextButton(onClick = { pendingDelete = false }) { Text(words("Cancel", "Kanselahin")) } }
    )
}

@Composable private fun MediaEditor(s: StudioState, lang: String, update: (Entry) -> Unit) = with(s) {
    var showCues by remember { mutableStateOf(false) }
    val media = if (filipino) entry.mediaFil else entry.mediaEn
    val cues = if (filipino) entry.cuesFil else entry.cuesEn
    fun switchMedia(path: String?) = if (filipino) entry.copy(mediaFil = path, cuesFil = emptyList())
        else entry.copy(mediaEn = path, cuesEn = emptyList())
    Attachment(s, words("$lang audio or video", "Audio o video sa Filipino"), media, "film", false) { path ->
        draft.replace(index, switchMedia(path)).album
    }
    if (media != null) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Action(words("Timing marks", "Mga tanda ng oras"), "timer") { showCues = true }
            Note(if (cues.isEmpty()) words("No timing marks", "Walang tanda ng oras") else cues.size.toString() + words(" cues", " tanda"))
        }
        if (cues.isNotEmpty()) Note(words("Replacing this recording clears its timing marks.", "Mawawala ang mga tanda ng oras kapag pinalitan ang rekording."))
    }
    HorizontalDivider(color = Line)
    Label(words("Both languages", "Para sa dalawang wika"))
    Attachment(s, words("Optional accompaniment", "Musikang pansaliw (opsyonal)"), entry.music, "audio_lines", true) { path ->
        draft.replace(index, entry.copy(music = path)).album
    }
    Field(words("YouTube video link", "Link sa YouTube"), entry.youtube.orEmpty()) {
        update(entry.copy(youtube = it.trim().ifEmpty { null }))
    }
    Note(words("Give each YouTube link its own item with a title. The video opens in YouTube and stays online.", "Ihiwalay ang bawat link sa YouTube at bigyan ito ng pamagat. Kailangan ng internet para mapanood ang video sa YouTube."))
    if (showCues) CueDialog(s, lang, cues, { showCues = false }) {
        update(if (filipino) entry.copy(cuesFil = it) else entry.copy(cuesEn = it))
        showCues = false
    }
}

@Composable private fun Attachment(
    s: StudioState, title: String, path: String?, icon: String, audioOnly: Boolean,
    change: (String?) -> prayerbook.pack.Album
) = with(s) {
    Row(Modifier.fillMaxWidth().clip(Round).background(Subtle).padding(13.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Mark(icon)
        Column(Modifier.weight(1f)) {
            Text(title, color = Warm, fontSize = 15.sp)
            Note(path?.let { draft.files[it]?.name } ?: if (audioOnly) words("Audio file", "File na audio") else words("Audio or video file", "File na audio o video"))
        }
        if (path != null) TextButton(onClick = { edit(draft.change(change(null))) }) { Text(words("Remove", "Alisin")) }
        Action(if (path == null) words("Add file", "Magdagdag") else words("Replace", "Palitan")) {
            pick(title)?.let { file ->
                attempt {
                    val ext = file.extension.lowercase()
                    require(ext in listOf("mp3", "m4a", "wav", "ogg", "opus", "aac", "flac") ||
                        (!audioOnly && ext in listOf("mp4", "webm", "mkv", "m4v"))) {
                        "Choose a supported recording such as an MP3, M4A or MP4."
                    }
                    edit(draft.attach(file, change))
                }
            }
        }
    }
}

@Composable internal fun Preview(s: StudioState) = with(s) {
    ScrollArea(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            AlbumCover(s, Modifier.size(58.dp).clip(Round))
            Title(album.title(filipino))
        }
        album.entries.forEachIndexed { n, value ->
            val text = if (filipino) value.textFil else value.textEn
            val cues = if (filipino) value.cuesFil else value.cuesEn
            val file = (if (filipino) value.mediaFil else value.mediaEn)?.let(draft.files::get)
            Column(Modifier.fillMaxWidth().clip(Round).background(Subtle).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Title((n + 1).toString() + ". " + value.label(filipino), 22)
                PrayerPreview(value, album, filipino)
                if (file != null) {
                    Action(words("Open recording", "Buksan ang rekording"), "external_link") { attempt { Desktop.getDesktop().open(file) } }
                }
                if (cues.isNotEmpty()) {
                    Note(cues.size.toString() + words(" timing marks", " tanda ng oras"))
                    Text(cues.joinToString("\n") { it.text }, color = Muted, lineHeight = 24.sp)
                }
                value.youtube?.let { Note(it, color = Gold) }
                if (text.isBlank() && file == null && value.youtube == null) Note(words("No content in this language.", "Walang laman sa wikang ito."))
            }
        }
    }
}

@Composable internal fun Sources(s: StudioState) = with(s) {
    val items = album.creditKeys()
    ScrollArea(Modifier.fillMaxSize()) {
        Title(words("Sources and permissions", "Mga sanggunian at pahintulot"))
        Note(words("Mark each item for family use until its owner clears public distribution. Credits travel with the album.", "Piliin ang “Para sa pamilya” hangga’t walang pahintulot ang may-ari para sa publiko. Kasama sa album ang mga pagkilala."))
        if (items.isEmpty()) Note(words("Add a cover, text, link or recording to begin.", "Magdagdag ng pabalat, teksto, link o rekording para magsimula."))
        for (source in items) key(source) {
            val credit = album.credits[source] ?: Credit()
            fun save(value: Credit) {
                edit(draft.change(album.copy(credits = album.credits + (source to value))))
            }
            Column(Modifier.fillMaxWidth().clip(Round).background(Subtle).padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val subject = album.entries.firstOrNull { it.id == source.substringBefore(':') }
                val edition = when (source.substringAfter(':')) {
                    "en" -> words("English", "Ingles")
                    "fil" -> "Filipino"
                    else -> "YouTube"
                }
                val description = subject?.let { it.label(filipino) + " · " + edition }
                    ?: draft.files[source]?.name ?: source
                Text(description, color = Warm)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Field(words("Source or owner", "Pinagmulan o may-ari"), credit.source, Modifier.weight(1f)) { save(credit.copy(source = it)) }
                    Field(words("Attribution", "Pagkilala"), credit.attribution, Modifier.weight(1f)) { save(credit.copy(attribution = it)) }
                }
                Row {
                    Choice(words("Family only", "Para sa pamilya"), credit.usage == "family") { save(credit.copy(usage = "family")) }
                    Choice(words("Needs review", "Suriin muna"), credit.usage == "unknown") { save(credit.copy(usage = "unknown")) }
                    Choice(words("Cleared for public use", "Puwede sa publiko"), credit.usage == "public") { save(credit.copy(usage = "public")) }
                }
            }
        }
    }
}
