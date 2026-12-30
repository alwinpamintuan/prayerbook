package prayerbook.studio

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.*
import prayerbook.pack.Album
import java.awt.Dimension
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

fun main() = application {
    val directory = remember {
        val root = System.getenv("LOCALAPPDATA") ?: System.getProperty("user.home")
        File(root, "Prayerbook Studio")
    }
    val scope = rememberCoroutineScope()
    val studio = remember { StudioState(directory, scope) }
    Window(
        onCloseRequest = { studio.beforeLeaving { exitApplication() } },
        title = "Prayerbook Studio",
        state = rememberWindowState(width = 1220.dp, height = 830.dp)
    ) {
        DisposableEffect(window) {
            window.minimumSize = Dimension(1000, 640)
            studio.frame = window
            onDispose { studio.sharing?.close() }
        }
        LaunchedEffect(Unit) { studio.refresh() }
        Studio(studio)
    }
}

internal enum class Section(val label: String, val fil: String, val icon: String) {
    Details("Album", "Album", "library_big"), Entries("Items", "Mga dasal", "list_music"),
    Preview("Preview", "Silipin", "book_open"), Sources("Sources", "Sanggunian", "bookmark")
}

internal fun StudioState.words(en: String, fil: String) = if (filipino) fil else en

internal fun Album.title(filipino: Boolean): String =
    if (filipino) titleFil.ifBlank { titleEn } else titleEn.ifBlank { titleFil }

internal fun Album.details(filipino: Boolean, original: Boolean = false): String {
    val label = if (filipino) {
        if (original) "Orihinal na bersyon" else "Bersyon"
    } else if (original) "Original revision" else "Revision"
    val unit = if (filipino) "dasal" else if (entries.size == 1) "item" else "items"
    return "$label $version  ·  ${entries.size} $unit"
}

internal class StudioState(val home: File, private val scope: CoroutineScope) {
    val library = Library(home)
    var frame: Frame? = null
    var draft by mutableStateOf(Draft())
    var releases by mutableStateOf(emptyList<Published>())
    var section by mutableStateOf(Section.Details)
    var index by mutableIntStateOf(0)
    var filipino by mutableStateOf(false)
    var busy by mutableStateOf(false)
    var dirty by mutableStateOf(false)
    var info by mutableStateOf("")
    var error by mutableStateOf("")
    var sharing by mutableStateOf<Sharing?>(null)
    var sharingDialog by mutableStateOf(false)
    var browsingStarters by mutableStateOf(false)
    var confirmLeave by mutableStateOf<(() -> Unit)?>(null)
    var idLocked by mutableStateOf(false)
    private var savedVersion: Int? = null
    val album get() = draft.album
    val entry get() = album.entries[index]

    fun edit(next: Draft) {
        if (next == draft) return
        val revision = savedVersion
        draft = if (revision == null) next else next.editedAfter(revision)
        savedVersion = null
        dirty = true
        info = ""
    }

    fun load(next: Draft, locked: Boolean) {
        browsingStarters = false
        index = 0
        draft = next
        dirty = false
        idLocked = locked
        savedVersion = null
        section = Section.Details
        info = ""
    }

    fun beforeLeaving(action: () -> Unit) {
        if (busy) return
        if (dirty) confirmLeave = action else action()
    }

    fun pick(title: String, suggestedName: String? = null): File? {
        val dialog = FileDialog(frame, title, if (suggestedName == null) FileDialog.LOAD else FileDialog.SAVE)
        try {
            if (suggestedName != null) dialog.file = suggestedName
            dialog.isVisible = true
            return dialog.file?.let { File(dialog.directory, it) }
        } finally {
            dialog.dispose()
        }
    }

    fun attempt(action: () -> Unit) {
        try { action() } catch (e: Exception) { error = e.message ?: words("Check the selected file.", "Suriin ang napiling file.") }
    }

    fun <T> runTask(task: () -> T, success: (T) -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                success(withContext(Dispatchers.IO) { task() })
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: words("Check the selected file or folder and try again.", "Suriin ang napiling file o folder at subukang muli.")
            } finally { busy = false }
        }
    }

    fun refresh() = runTask(library::catalog) { releases = it }

    private fun openDraft(read: () -> Draft, afterLoad: () -> Unit) = beforeLeaving {
        val snapshot = draft
        runTask(read) { next ->
            val replace = {
                load(next, true)
                afterLoad()
            }
            // Discard approval only covers the draft as it was when the read began.
            if (draft == snapshot) replace() else confirmLeave = replace
        }
    }

    fun startCollection(id: String, previewFilipino: Boolean) =
        openDraft({ library.startCollection(id) }) {
            filipino = previewFilipino
            section = Section.Entries
            info = words("Editing the original collection. Publish or export revision ${album.version} to update the phone.",
                "Orihinal ang gamit mo. Ilathala o i-export ang bersyon ${album.version} para ma-update ang telepono.")
        }

    fun open(file: File, previewFilipino: Boolean? = null) =
        openDraft({ library.open(file) }) {
            if (previewFilipino != null) {
                filipino = previewFilipino
                section = Section.Entries
            }
            info = words("Opened for editing. Publish to add a new revision.", "Bukas na ang album. Ilathala para magdagdag ng bagong bersyon.")
        }

    private fun markSaved(snapshot: Draft) {
        if (album.id != snapshot.album.id) return
        idLocked = true
        if (snapshot == draft) {
            savedVersion = album.version
            dirty = false
        } else {
            draft = draft.editedAfter(snapshot.album.version)
        }
    }

    fun publish() {
        val snapshot = draft
        runTask({
            val release = library.publish(snapshot)
            release to library.catalog()
        }) { (release, updated) ->
            releases = updated
            markSaved(snapshot)
            info = words("Published revision ${release.album.version} in Studio. ",
                "Nailathala ang bersyon ${release.album.version} sa Studio. ") +
                if (sharing == null) words("Start sharing to send it over Wi-Fi.", "Simulang magbahagi sa Wi-Fi.") else words("Paired phones can receive it now.", "Maaari na itong matanggap ng mga nakakonektang telepono.")
        }
    }

    fun export() {
        val snapshot = draft
        attempt {
            snapshot.checkForRelease()
            require(savedVersion == album.version || releases.none {
                it.album.id == album.id && it.album.version >= album.version
            }) { "Choose a higher revision than your latest publication." }
            val path = pick("Export album", album.id + "-" + album.version + ".prayerbook") ?: return@attempt
            require(path.extension.lowercase() == "prayerbook") { "Use the .prayerbook file extension." }
            require(!path.canonicalFile.toPath().startsWith(home.canonicalFile.toPath())) {
                "Choose a location outside Studio’s own library."
            }
            runTask({ snapshot.export(path, overwrite = true) }) {
                markSaved(snapshot)
                info = words("Exported ${path.name}. Open it on the phone to install.",
                    "Nai-export ang ${path.name}. Buksan ito sa telepono para mai-install.")
            }
        }
    }
}

@Composable internal fun Studio(state: StudioState) = MaterialTheme(colorScheme = colors) {
    with(state) {
        Row(Modifier.fillMaxSize().background(Ground)) {
            Sidebar(state)
            Column(Modifier.weight(1f).fillMaxHeight().background(
                Brush.linearGradient(listOf(Color(0xff302535), Ground, Color(0xff201c2d)))
            )) {
                if (browsingStarters) {
                    StarterCollections(state)
                    return@Column
                }
                Header(state)
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Section.entries.forEach { tab ->
                        Choice(words(tab.label, tab.fil), section == tab, tab.icon) { section = tab }
                    }
                    Spacer(Modifier.weight(1f))
                    LanguageChoices(state)
                }
                HorizontalDivider(color = Line)
                Box(Modifier.weight(1f).fillMaxWidth().padding(start = 28.dp, top = 23.dp, end = 18.dp)) {
                    key(section) {
                        when (section) {
                            Section.Details -> AlbumDetails(state)
                            Section.Entries -> Entries(state)
                            Section.Preview -> Preview(state)
                            Section.Sources -> Sources(state)
                        }
                    }
                }
                if (info.isNotEmpty()) Row(
                    Modifier.fillMaxWidth().background(SurfaceColor).padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Note(info, Modifier.weight(1f), Gold)
                    TextButton(onClick = { info = "" }) { Text(words("Dismiss", "Isara")) }
                }
            }
        }
        if (sharingDialog) SharingDialog(state)
        confirmLeave?.let { action ->
            AlertDialog(
                onDismissRequest = { confirmLeave = null },
                title = { Title(words("Discard your edits?", "Alisin ang mga pagbabago?")) },
                text = { Text(words("This draft has changes that haven’t been published or exported.", "May mga pagbabagong hindi pa naipalalathala o nai-export.")) },
                confirmButton = { TextButton(onClick = { confirmLeave = null; action() }) { Text(words("Discard edits", "Alisin ang mga pagbabago")) } },
                dismissButton = { TextButton(onClick = { confirmLeave = null }) { Text(words("Keep editing", "Magpatuloy")) } }
            )
        }
        if (error.isNotEmpty()) AlertDialog(
            onDismissRequest = { error = "" }, title = { Title(words("Check this detail", "Suriin ang detalye")) },
            text = { Text(error.take(500)) }, confirmButton = { Action("OK", primary = true) { error = "" } }
        )
    }
}

@Composable internal fun LanguageChoices(s: StudioState) {
    Choice("English", !s.filipino) { s.filipino = false }
    Choice("Filipino", s.filipino) { s.filipino = true }
}

@Composable private fun Sidebar(s: StudioState) = with(s) {
    Column(Modifier.width(225.dp).fillMaxHeight().background(Ground).padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.padding(top = 7.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Box(Modifier.size(42.dp).clip(Round).background(Accent), contentAlignment = Alignment.Center) {
                Mark("book_open", Gold, 23)
            }
            Column {
                Title("Prayerbook", 23)
                Label("Studio")
            }
        }
        Action(words("New album", "Bagong album"), "plus", modifier = Modifier.fillMaxWidth(), enabled = !busy) {
            beforeLeaving { load(Draft(), false) }
        }
        Action(words("Starter collections", "Mga koleksiyon"), "library_big", primary = browsingStarters,
            modifier = Modifier.fillMaxWidth(), enabled = !busy) {
            browsingStarters = true
            refresh()
        }
        Action(words("Open file", "Magbukas ng file"), "folder_open", modifier = Modifier.fillMaxWidth(), enabled = !busy) {
            pick("Open a Prayerbook album")?.let { open(it) }
        }
        Spacer(Modifier.height(8.dp))
        Label(words("Published albums", "Mga nailathala"))
        if (releases.isEmpty()) Note(words("Albums you publish on this computer appear here.", "Dito makikita ang mga album na inilathala mo sa computer na ito."))
        ScrollArea(Modifier.weight(1f).fillMaxWidth()) {
            releases.forEach { release ->
                Column(Modifier.fillMaxWidth().clip(Round)
                    .background(if (release.album.id == album.id) Accent else Subtle)
                    .clickable { open(release.file) }.padding(12.dp)) {
                    Text(release.album.title(filipino), color = Warm, maxLines = 2,
                        fontSize = 15.sp, fontWeight = FontWeight.Medium, overflow = TextOverflow.Ellipsis)
                    Note(release.album.details(filipino))
                }
            }
        }
        HorizontalDivider(color = Line)
        Row(Modifier.fillMaxWidth().clip(Round).clickable { sharingDialog = true }.padding(9.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Mark("wifi", if (sharing != null) Gold else Muted)
            Column {
                Text(words("Home Wi-Fi", "Wi-Fi sa bahay"), color = Warm, fontSize = 15.sp)
                Note(if (sharing != null) words("Sharing is on", "Nagbabahagi") else words("Sharing is off", "Nakahinto"))
            }
            Spacer(Modifier.weight(1f))
            Mark("chevron_right", Muted, 15)
        }
    }
}

@Composable private fun Header(s: StudioState) = with(s) {
    Box(Modifier.fillMaxWidth().height(172.dp)) {
        Artwork(album.cover?.let(draft.files::get), Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(
            0f to Color(0xf4181420), .5f to Color(0xad211823), 1f to Color(0x5c181420)
        )))
        Row(Modifier.fillMaxSize().padding(horizontal = 32.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Label(if (dirty) words("Unsaved changes", "Hindi pa nai-save") else words("Album editor", "Pag-edit ng album"))
                Title(album.title(filipino).ifBlank { words("Untitled album", "Walang pamagat") }, 34)
                Note(album.details(filipino), color = Warm)
            }
            Action(words("Export file", "I-export"), "download", enabled = !busy, click = ::export)
            Action(words("Publish locally", "Ilathala rito"), "upload", primary = true, enabled = !busy &&
                releases.none { it.album.id == album.id && it.album.version >= album.version }, click = ::publish)
        }
    }
}
