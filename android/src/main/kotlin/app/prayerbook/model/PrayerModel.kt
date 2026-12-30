package app.prayerbook.model

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.*
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.prayerbook.PrayerbookApp
import app.prayerbook.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import prayerbook.core.*
import prayerbook.pack.*
import java.io.File
import java.time.LocalDate

sealed interface Page {
    enum class Tab : Page { TODAY, PRAYERS, LIBRARY }
    data class Album(val id: String, val series: Series? = null) : Page
    data class Reader(val item: Item, val invocation: Int? = null) : Page {
        // Session-only. Never persist an intention to a bookmark or Activity state.
        internal var intention by mutableStateOf<Intention?>(null)
    }
    sealed interface CalendarRoute : Page
    // Each explicit visit owns its own selected date, scroll and filters. Back reuses the old visit.
    class Calendar(val date: LocalDate) : CalendarRoute
    data class Day(val date: LocalDate) : CalendarRoute
    data class Seasonal(val date: LocalDate) : CalendarRoute
    data class Saint(val date: LocalDate) : CalendarRoute
    data object Novenas : CalendarRoute
    data object Routines : Page
    data class RoutineDetails(val id: String) : Page
    class Praying internal constructor(internal val session: RoutineSession) : Page
    class Booklet internal constructor(internal val session: BookletSession) : Page
    data object Player : Page
    data object Search : Page
    data object SavedMedia : Page
    data class Occasions(val selected: Occasion) : Page
    data object Settings : Page
    enum class Preference : Page { APPEARANCE, READING, PLAYBACK }
    data object Studio : Page
}

/** A calendar icon reveals the date being read. Ordinary Back just uncovers the previous grid. */
internal fun MutableList<Page>.openCalendarRoute(page: Page.CalendarRoute) {
    val existing = indexOfLast { it == page || (page is Page.Calendar && it is Page.Calendar) }
    if (existing < 0) {
        add(page)
    } else {
        while (lastIndex > existing) removeAt(lastIndex)
        if (page is Page.Calendar) this[existing] = page
    }
}

class PrayerModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PrayerbookApp
    val library = app.library
    val playback = app.playback
    val settings = library.preferences.stateIn(viewModelScope, SharingStarted.Eagerly, Preferences())
    private val installed = MutableStateFlow<List<InstalledAlbum>>(emptyList())
    private val folder = File(app.noBackupFilesDir, "albums")
    internal val reading = ReadingProgress(app.getSharedPreferences("manual-reading", 0))
    // Each store already orders its own places. Remember only which kind was used last.
    private val today = app.getSharedPreferences("today", 0)
    internal var routineFirst by mutableStateOf(today.getBoolean("routineFirst", false))
        private set
    private fun preferRoutine(value: Boolean) {
        if (routineFirst == value) return
        routineFirst = value
        today.edit { putBoolean("routineFirst", value) }
    }
    internal val routines = RoutineStore(app.getSharedPreferences("routines", 0)) { preferRoutine(true) }
    internal val booklets = BookletStore(app.getSharedPreferences("booklets", 0)) { preferRoutine(false) }
    private val builtIns = Language.entries.associateWith { lang ->
        viewModelScope.async(Dispatchers.IO, start = CoroutineStart.LAZY) { app.catalog.load(lang) }
    }
    val shelves = combine(settings.map { it.language }.distinctUntilChanged(), installed) { lang, packs ->
        projectShelves(lang, builtIns.getValue(lang).await(), packs)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val messages = Channel<String>(Channel.BUFFERED)
    internal val removedFavorite = Channel<String>(Channel.CONFLATED)
    val stack = mutableStateListOf<Page>(Page.Tab.TODAY)
    var pendingLink by mutableStateOf<String?>(null)
    var proposal by mutableStateOf<Pair<Uri, Album>?>(null)
    var syncing by mutableStateOf(false)
    var busy by mutableStateOf(false)
    val prayed get() = reading.prayed
    internal var priorityDay by mutableStateOf<String?>(null)
    private var loaded = false

    fun to(page: Page) {
        if (page is Page.Tab) stack.clear()
        if (page is Page.CalendarRoute) return stack.openCalendarRoute(page)
        if (stack.lastOrNull() != page) stack.add(page)
    }

    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }

    private fun saveChange(write: suspend () -> Unit) {
        viewModelScope.launch {
            if (!tryWrite(write)) message(words("Could not save this change.", "Hindi na-save ang pagbabago."))
        }
    }

    fun update(change: (Preferences) -> Preferences) {
        saveChange { library.updatePreferences(change) }
    }

    internal fun updateDevotion(chaplet: Boolean, change: (DevotionOptions) -> DevotionOptions) {
        update { current ->
            if (chaplet) current.copy(chaplet = change(current.chaplet))
            else current.copy(rosary = change(current.rosary))
        }
    }

    fun favorite(item: Item) {
        if (item.guide?.privateReading == true) return
        saveChange {
            if (library.toggleFavorite(item.favoriteKey)) removedFavorite.send(item.favoriteKey)
        }
    }

    internal fun undoFavoriteRemoval(id: String) {
        saveChange { library.restoreFavorite(id) }
    }

    internal suspend fun englishGuide(): Item? = builtIns.getValue(Language.EN).await()[Collection.FAMILIAR]
        ?.find { it.id == "hail-mary" && it.guided }

    suspend fun findReading(language: Language): Item? = reading.checkpoint(language)?.let { saved ->
        // Older releases could switch languages while keeping the other edition's latest marker.
        resolve(saved.copy(language = language))?.takeIf {
            it.revision == saved.revision && reading.canResume(it)
        }
    }

    /** A paired update may replace a shelf while a saved reading or recording is still open. */
    internal suspend fun edition(albumId: String, revision: Int, language: Language): List<Item> =
        withContext(Dispatchers.IO) { readEdition(folder, albumId, revision, language) }

    suspend fun resolve(checkpoint: Checkpoint): Item? = withContext(Dispatchers.IO) {
        val (id, language, revision) = checkpoint
        when {
            id.startsWith("personal-") -> library.personal.first().find { it.id == id }?.item(language)
            id.startsWith("pack/") -> edition(id.split('/')[1], revision, language).find { it.id == id }
            else -> builtIns.getValue(language).await().values.flatten().find { it.id == id }
        }
    }

    fun onForeground() {
        viewModelScope.launch {
            if (!loaded) {
                refresh()
                loaded = true
            }
            val code = library.preferences.first().pairing
            if (code.isNotEmpty()) sync(code, silent = true)
        }
    }

    private suspend fun refresh() {
        installed.value = withContext(Dispatchers.IO) { Packs.list(folder) }
    }

    fun sync(code: String = settings.value.pairing, silent: Boolean = false) {
        if (syncing || busy) return
        syncing = true
        viewModelScope.launch {
            try {
                val additions = withContext(Dispatchers.IO) { StudioClient(code).sync(folder) }
                if (code != settings.value.pairing) library.updatePreferences { it.copy(pairing = code.trim()) }
                if (!silent || additions.isNotEmpty()) {
                    if (additions.isEmpty()) message(words("Studio is up to date", "Walang bagong album sa Studio"))
                    else message(words("Albums updated", "Na-update ang mga album"))
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (!silent) message(words("Check the pairing code and open Studio on the same Wi-Fi.",
                    "Suriin ang code at buksan ang Studio sa parehong Wi-Fi."))
            } finally {
                syncing = false
                refresh()
            }
        }
    }

    private fun words(en: String, fil: String) = settings.value.language.pick(en, fil)

    fun message(text: String) { messages.trySend(text) }

    private fun action(error: String, work: suspend () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try { work() }
            catch (e: Exception) {
                if (e is CancellationException) throw e
                message(error)
            } finally { busy = false }
        }
    }

    fun importMedia(uri: Uri) = action(words(
        "Could not copy this recording. Check its format and available space.",
        "Hindi makopya ang rekording. Suriin ang format at libreng espasyo."
    )) {
        library.importMedia(uri)
        message(words("Recording added", "Naidagdag ang rekording"))
    }

    fun addLink(title: String, url: String) = action(words(
        "Choose a valid YouTube video link.",
        "Pumili ng wastong link ng video sa YouTube."
    )) {
        library.addLink(title, url)
        pendingLink = null
        to(Page.Tab.LIBRARY)
        message(words("Saved to My library", "Nai-save sa Aking aklatan"))
    }

    fun remove(item: PersonalItem) = action(words("Could not remove item.", "Hindi maalis ang pinili.")) { library.remove(item) }
    fun rename(item: PersonalItem, title: String) = action(words("Enter a valid title.", "Ilagay ang wastong pamagat.")) { library.rename(item, title) }

    fun pair(uri: Uri) = action(words(
        "Choose a pairing file exported from Studio.",
        "Piliin ang file ng pagpapares mula sa Studio."
    )) {
        val code = withContext(Dispatchers.IO) {
            val bytes = ByteArray(512)
            app.contentResolver.openInputStream(uri)!!.buffered().use { input ->
                val count = input.read(bytes)
                require(count in 1 until bytes.size && input.read() < 0)
                bytes.decodeToString(0, count).trim()
            }
        }
        StudioClient(code)
        busy = false
        sync(code)
    }

    fun preview(uri: Uri) = action(words(
        "Select a valid Prayerbook album file.",
        "Pumili ng wastong album file ng Prayerbook."
    )) {
        val album = withContext(Dispatchers.IO) {
            app.contentResolver.openInputStream(uri)!!.use { Packs.inspect(it) }
        }
        if (!acceptsEdition(album.id, album.version) ||
            installed.value.any { it.album.id == album.id && it.album.version >= album.version }) {
            message(words("This album is already up to date.", "Pinakabagong edisyon na ang album na ito."))
        } else proposal = uri to album
    }

    fun install() = action(words(
        "Could not install this album. Your previous edition is still available.",
        "Hindi maidagdag ang album. Magagamit pa ang dating edisyon."
    )) {
        val (uri, expected) = proposal ?: return@action
        proposal = null
        withContext(Dispatchers.IO) {
            app.contentResolver.openInputStream(uri)!!.use { Packs.install(it, folder, expected) }
        }
        refresh()
        // An import may start on any browse tab. Open the new album directly.
        to(Page.Tab.PRAYERS)
        to(Page.Album(expected.id))
        message(words("Album installed", "Naidagdag ang album"))
    }
}
