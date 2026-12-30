package app.prayerbook.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.*
import app.prayerbook.design.*
import app.prayerbook.model.*

@Composable
internal fun LibraryPage(
    actions: Actions,
    shelves: List<Shelf>,
    stars: Set<String>,
    items: List<PersonalItem>,
    prefs: Preferences,
    recording: DockedRecording?,
) {
    val model = actions.model
    val media = rememberLauncherForActivityResult(OpenDocument()) { it?.let(model::importMedia) }
    val pack = rememberLauncherForActivityResult(OpenDocument()) { it?.let(model::preview) }
    val personal = remember(items, prefs.language) { items.map { it.item(prefs.language) } }
    val favorites = remember(shelves, personal, stars, prefs.language, prefs.alphabeticalFavorites) {
        libraryFavorites(shelves, personal, stars, prefs.language, prefs.alphabeticalFavorites)
    }
    val guide by produceState<Item?>(null, model) { value = model.englishGuide() }
    val listening = recording ?: guide?.let { DockedRecording(it) }
    var sorting by rememberSaveable { mutableStateOf(false) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var options by remember { mutableStateOf<PersonalItem?>(null) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = Space.edge),
    ) {
        item("title") {
            PageHeading(words("My library", "Aklatan"), Modifier.padding(horizontal = Space.edge)) {
                SearchButton(actions, tonal = false)
                FilledIconButton(onClick = { adding = true }, modifier = Modifier.size(Space.touch)) {
                    Symbol(R.drawable.add_to_library, label = words("Add to library", "Idagdag sa aklatan"))
                }
            }
        }
        item("routines") {
            Spacer(Modifier.height(Space.row))
            Line(words("My routines", "Mga debosyon ko"), icon = R.drawable.ic_repeat,
                segment = Space.corner) { model.to(Page.Routines) }
        }
        if (listening != null) item("listening") {
            Section(if (recording == null) words("Audio prayers", "Mga dasal na may audio")
                else if (recording.item.video) words("Continue watching", "Ituloy ang panonood")
                else words("Continue listening", "Ituloy ang pakikinig"))
            LibraryTransport(actions, listening)
        }
        item("favorites") {
            val title = words("Favorites", "Mga paborito")
            if (favorites.size < 2) Section(title)
            else Section(title) {
                SectionAction(words("Sort", "Ayusin"), R.drawable.ic_library_sort) { sorting = true }
            }
        }
        if (favorites.isEmpty()) item("empty") {
            Text(words("Tap a heart beside a prayer to keep it here.", "Pindutin ang puso sa tabi ng dasal para makita ito rito."),
                style = Type.body, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = Space.edge))
        }
        itemsIndexed(favorites, key = { _, favorite -> "favorite-${favorite.item.favoriteKey}" }) { index, favorite ->
            val (prayer, shelf) = favorite
            Box(Modifier.animateItem()) {
                ItemLine(actions, prayer, stars, prayer.subtitle, segmentShape(index, favorites.size), shelf)
            }
        }
        if (items.isNotEmpty()) item("personal") {
            val title = words("Saved by me", "Mga naidagdag ko")
            if (items.size <= MEDIA_PREVIEW_COUNT) Section(title)
            else Section(title) {
                SectionAction(words("See all", "Lahat")) { model.to(Page.SavedMedia) }
            }
        }
        savedRows(items.take(MEDIA_PREVIEW_COUNT), actions, prefs.language) { options = it }
    }
    if (sorting) FavoriteSort(prefs.alphabeticalFavorites, close = { sorting = false }) {
        model.update { current -> current.copy(alphabeticalFavorites = it) }
        sorting = false
    }
    SavedItemMenu(options, actions, stars) { options = null }
    if (adding) AddToLibrary(model, close = { adding = false },
        importRecording = { media.launch(arrayOf("audio/*", "video/*")) },
        importAlbum = { pack.launch(arrayOf("*/*")) })
}

@Composable
private fun FavoriteSort(alphabetical: Boolean, close: () -> Unit, choose: (Boolean) -> Unit) {
    OptionsSheet(onDismissRequest = close) {
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = Space.edge)) {
            Section(words("Sort favorites", "Ayusin ang mga paborito"))
            listOf(false, true).forEachIndexed { i, byTitle ->
                Line(if (byTitle) words("Title, A to Z", "Pamagat, A hanggang Z")
                    else words("Collection order", "Pagkakasunod ng mga koleksiyon"),
                    segment = segmentShape(i, 2),
                    trailing = { RadioButton(selected = byTitle == alphabetical, onClick = null) },
                ) { choose(byTitle) }
            }
        }
    }
}

@Composable
private fun AddToLibrary(
    model: PrayerModel,
    close: () -> Unit,
    importRecording: () -> Unit,
    importAlbum: () -> Unit,
) {
    OptionsSheet(onDismissRequest = close) {
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = Space.edge)) {
            Section(words("Add to library", "Idagdag sa aklatan"))
            Line(words("Save a YouTube link", "Mag-save ng link"), words("Opens in YouTube", "Bubukas sa YouTube"),
                R.drawable.ic_link, segment = segmentShape(0, 4)) {
                close()
                model.pendingLink = ""
            }
            Line(words("Import a recording", "Magdagdag ng rekording"),
                words("Audio or video on this device", "Audio o video sa telepono"), R.drawable.ic_film,
                segment = segmentShape(1, 4)) {
                close()
                importRecording()
            }
            Line(words("Import an album", "Magdagdag ng album"), "Prayerbook Studio  ·  .prayerbook",
                R.drawable.ic_folder_open, segment = segmentShape(2, 4)) {
                close()
                importAlbum()
            }
            Line(words("Connect to Studio", "Kumonekta sa Studio"), words("Home Wi-Fi", "Wi-Fi sa bahay"),
                R.drawable.ic_wifi, segment = segmentShape(3, 4)) {
                close()
                model.to(Page.Studio)
            }
        }
    }
}

@Composable
internal fun Cancel(action: () -> Unit) {
    TextButton(onClick = action) { Text(words("Cancel", "Kanselahin")) }
}

@Composable
fun LibraryDialogs(model: PrayerModel, prefs: Preferences) {
    model.pendingLink?.let { seed ->
        var title by remember(seed) { mutableStateOf("") }
        var url by remember(seed) { mutableStateOf(seed) }
        val link = youtubeLink(url)
        AlertDialog(onDismissRequest = { model.pendingLink = null },
            title = { Text(words("Save YouTube video", "I-save ang video")) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Space.gap)) {
                    OutlinedTextField(url, { url = it }, label = { Text("YouTube URL") }, maxLines = 3,
                        isError = url.isNotBlank() && link == null)
                    OutlinedTextField(title, { title = it }, label = { Text(words("Title (optional)", "Pamagat (opsyonal)")) })
                    Text(words("This bookmark opens in YouTube.", "Sa YouTube bubukas ang link."), style = Type.detail)
                }
            }, confirmButton = {
                TextButton(enabled = link != null, onClick = { model.addLink(title, url) }) {
                    Text(words("Save", "I-save"))
                }
            }, dismissButton = { Cancel { model.pendingLink = null } })
    }
    model.proposal?.let { (_, album) ->
        AlertDialog(onDismissRequest = { model.proposal = null },
            title = { Text(prefs.language.pick(album.titleEn, album.titleFil)) },
            text = {
                Text(words("Install version ${album.version} with ${album.entries.size} items? Only import albums you trust.",
                    "I-install ang bersyon ${album.version} na may ${album.entries.size} na nilalaman? Gumamit lamang ng album na pinagkakatiwalaan mo."))
            }, confirmButton = {
                TextButton(onClick = model::install) { Text(words("Install", "I-install")) }
            }, dismissButton = { Cancel { model.proposal = null } })
    }
}
