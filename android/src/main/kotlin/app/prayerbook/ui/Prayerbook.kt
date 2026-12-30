package app.prayerbook.ui

import android.content.Intent
import android.os.Build
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.session.MediaController
import app.prayerbook.R
import app.prayerbook.data.*
import app.prayerbook.design.*
import app.prayerbook.model.*
import app.prayerbook.playback.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.delay
import java.time.LocalDateTime

@Stable
class Actions(val model: PrayerModel, val controller: MediaController?, val openWeb: (String) -> Unit) {
    internal fun beginRoutine(view: RoutineView, step: Int? = null) {
        if (model.stack.lastOrNull() is Page.Praying) return
        // A details page may have stayed on screen past midnight or a paired update.
        val current = model.routines.views(model.shelves.value, model.settings.value)
            .find { it.routine.id == view.routine.id && it.available } ?: return
        controller?.pause()
        model.to(Page.Praying(RoutineSession(current, model.routines, step)))
    }

    fun open(item: Item) {
        if (item.opensMediaDirectly) {
            play(item)
            return
        }
        if (item.part?.series == Series.STATIONS && openStation(item)) return
        item.bookletSpec()?.let { return openBooklet(it, item) }
        controller?.pause()
        model.reading.onOpen(item)
        model.to(Page.Reader(item))
    }

    fun play(item: Item, start: Long = 0) {
        item.youtube?.let { return openWeb(it) }
        val player = controller ?: return model.message(model.settings.value.language.pick(
            "Connecting to the player…", "Kumokonekta sa player…"))
        val current = model.playback.state.value
        if (current.item != item || current.finished || current.error)
            model.playback.play(player, item, start)
        else if (!current.playing) player.play()
        model.to(Page.Player)
    }
}

/** Follow local midnight and time-zone changes, even if Today stays open. */
@Composable
internal fun localPrayerTime(): LocalDateTime {
    val now by produceState(LocalDateTime.now()) {
        while (true) {
            val time = LocalDateTime.now()
            value = time
            delay(60_000L - time.second * 1000L - time.nano / 1_000_000L)
        }
    }
    return now
}

@Composable
fun Prayerbook(model: PrayerModel, controller: MediaController?) {
    val prefs by model.settings.collectAsStateWithLifecycle()
    val shelves by model.shelves.collectAsStateWithLifecycle()
    val items by model.library.personal.collectAsStateWithLifecycle(emptyList())
    val stars by model.library.favorites.collectAsStateWithLifecycle(emptySet())
    val stack = model.stack
    val top = stack.last()
    val context = LocalContext.current
    val actions = remember(model, controller) {
        Actions(model, controller) { url ->
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
                .onFailure { model.message(model.settings.value.language.pick(
                    "No app is available to open YouTube.", "Walang app na makapagbubukas ng YouTube.")) }
        }
    }
    val saved = rememberSaveableStateHolder()
    // Keep a selected month while reading, but release the dated scroll states when leaving that branch.
    for (route in stack.filterIsInstance<Page.CalendarRoute>()) {
        DisposableEffect(route) {
            onDispose { if (route !in stack) saved.removeState(route.toString()) }
        }
    }
    LaunchedEffect(model) {
        model.messages.receiveAsFlow().collect { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    }
    BackHandler(stack.size > 1) { model.back() }
    PrayerTheme(prefs) {
        SystemBars()
        val reading = top is Page.Reader || top is Page.Booklet && top.session.phase == BookletPhase.READ ||
            top is Page.Praying &&
            (top.session.phase == RoutinePhase.FOCUS || top.session.phase == RoutinePhase.SILENCE)
        val awake = if (prefs.keepAwake && reading) Modifier.keepScreenOn() else Modifier
        Backdrop {
            // No tabs or routine suggestions until the first local catalog is available.
            if (shelves.isEmpty() && top == Page.Tab.TODAY) {
                Column(Modifier.align(Alignment.Center).systemBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    IntentionLily(Modifier.width(158.dp).aspectRatio(238f / 155f))
                    Spacer(Modifier.height(Space.row))
                    val label = words("Opening prayers", "Binubuksan ang mga dasal")
                    LinearWavyProgressIndicator(Modifier.width(104.dp).semantics { contentDescription = label })
                }
                return@Backdrop
            }
            val screen: @Composable (Page, DockedRecording?) -> Unit = { page, recording ->
                val key = when (page) {
                    is Page.Reader -> page.item.readerKey()
                    else -> page.toString()
                }
                val content: @Composable () -> Unit = {
                    when (page) {
                        Page.Tab.TODAY -> Today(actions, shelves, prefs)
                        is Page.Calendar -> CalendarMonth(actions, page.date, localPrayerTime().toLocalDate(), prefs)
                        is Page.Day -> CalendarDay(actions, page.date, shelves, prefs)
                        is Page.Seasonal -> SeasonalCollection(actions, page.date, shelves, prefs)
                        Page.Novenas -> UpcomingNovenas(actions, localPrayerTime().toLocalDate(), shelves, prefs)
                        is Page.Saint -> SaintOfDay(actions, page.date, shelves, prefs)
                        Page.Routines -> RoutineList(actions, shelves, prefs)
                        is Page.RoutineDetails -> RoutineDetails(actions, shelves, prefs, page.id)
                        is Page.Praying -> RoutineFlow(actions, page.session)
                        is Page.Booklet -> BookletFlow(actions, page.session, shelves, stars, prefs.seasonal)
                        Page.Tab.PRAYERS -> Collections(actions, shelves, stars)
                        Page.Tab.LIBRARY -> LibraryPage(actions, shelves, stars, items, prefs, recording)
                        Page.Settings -> Settings(model, prefs)
                        is Page.Preference -> PreferencePage(page, model, prefs)
                        Page.Studio -> StudioSettings(model, prefs)
                        Page.Search -> Search(actions, shelves, stars, items)
                        Page.SavedMedia -> SavedMedia(actions, items, stars)
                        is Page.Occasions -> OccasionPage(actions, shelves, stars, page.selected)
                        is Page.Album -> AlbumPage(actions, shelves, page, stars)
                        is Page.Reader -> Reader(actions, page, stars, shelves)
                        Page.Player -> PlayerPage(actions, stars, prefs)
                    }
                }
                when {
                    page is Page.Reader && page.item.guide?.privateReading == true -> {
                        PrivateReadingWindow()
                        content()
                    }
                    // Dedications belong only to the live session, never to an Activity state bundle.
                    page is Page.Praying -> {
                        PrivateRoutinePreview()
                        content()
                    }
                    page is Page.Reader && page.item.id.startsWith("rosary-") -> {
                        if (page.intention != null) PrivateRoutinePreview()
                        // A new visit must never restore a previous Amen, pause or focus overlay.
                        content()
                    }
                    // The Angelus speaking role belongs to this visit, including changes of language.
                    page is Page.Reader && page.item.id == CalendarText.ANGELUS.id -> content()
                    page is Page.Booklet -> content()
                    else -> saved.SaveableStateProvider(key, content)
                }
            }
            NavigationMotion(Destination(top, stack.size), modifier = Modifier.fillMaxSize().then(awake),
                contentKey = {
                    when (val page = it.page) {
                        is Page.Tab -> "tabs"
                        is Page.Reader -> page.item.readerKey()
                        else -> page
                    }
                },
                transitionSpec = { pageTransition() }) { destination ->
                val page = destination.page
                if (page is Page.Tab) TabbedPage(page, actions, screen) else screen(page, null)
            }
            if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth().statusBarsPadding())
            LibraryDialogs(model, prefs)
            UndoFavorite(model, top)
        }
    }
}

// Replacing a stop within an edition keeps the header and navigation controls mounted.
internal fun Item.readerKey(): String {
    if (id == CalendarText.ANGELUS.id) return "read-$id-$revision"
    val section = part?.series?.takeIf { it == Series.STATIONS || it.length == 9 && it != Series.MERCY }
    return "read-${section?.name ?: id}-$revision-$language"
}

private data class Destination(val page: Page, val depth: Int)

@Composable
private fun BoxScope.UndoFavorite(model: PrayerModel, page: Page) {
    val host = remember { SnackbarHostState() }
    val label = words("Removed from favorites", "Inalis sa mga paborito")
    val undo = words("Undo", "Ibalik")
    LaunchedEffect(model, label) {
        model.removedFavorite.receiveAsFlow().collectLatest { id ->
            if (host.showSnackbar(label, actionLabel = undo, duration = SnackbarDuration.Short)
                == SnackbarResult.ActionPerformed) model.undoFavoriteRemoval(id)
        }
    }
    SnackbarHost(host, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().imePadding()
        .padding(bottom = if (page is Page.Tab || page is Page.Reader) 84.dp else Space.small)) { data ->
        Snackbar(snackbarData = data, shape = Space.corner)
    }
}

/** Keep tabs and their transport together. Player gestures use a vertical axis, drill-down uses horizontal. */
private fun AnimatedContentTransitionScope<Destination>.pageTransition(): ContentTransform {
    val from = initialState.page
    val to = targetState.page
    return screenChange(targetState.depth < initialState.depth, to == Page.Player || from == Page.Player).using(null)
}

@Composable
private fun TabbedPage(tab: Page.Tab, actions: Actions, screen: @Composable (Page, DockedRecording?) -> Unit) {
    val docked = dockedRecording(actions.model)
    Column(Modifier.fillMaxSize()) {
        MotionContent(tab, Modifier.weight(1f).fillMaxWidth(), label = "tab",
            transitionSpec = { tabChange() }) { page -> screen(page, docked) }
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow)
            .navigationBarsPadding()) {
            // My library owns its full-size transport. Keep a single playback surface per page.
            MotionContent(docked.takeUnless { tab == Page.Tab.LIBRARY }, contentKey = { it?.item?.id }, label = "mini player",
                transitionSpec = { transportChange() }) { recording ->
                if (recording != null) MiniPlayer(actions, recording)
            }
            Navigation(tab, actions.model::to)
        }
    }
}

@Composable
private fun PrivateRoutinePreview() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        PrivateReadingWindow()
        return
    }
    val activity = LocalActivity.current ?: return
    DisposableEffect(activity) {
        activity.setRecentsScreenshotEnabled(false)
        onDispose { activity.setRecentsScreenshotEnabled(true) }
    }
}

@Composable
private fun PrivateReadingWindow() {
    val activity = LocalActivity.current ?: return
    // Live overview frames can still show the prayer with only task snapshots disabled.
    // Keep the window secure until the outgoing private page has left the composition.
    DisposableEffect(activity) {
        val window = activity.window
        val secure = WindowManager.LayoutParams.FLAG_SECURE
        val alreadySecure = window.attributes.flags and secure != 0
        if (!alreadySecure) window.addFlags(secure)
        onDispose { if (!alreadySecure) window.clearFlags(secure) }
    }
}

@Composable
private fun SystemBars() {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current
    val light = MaterialTheme.colorScheme.surface.luminance() > .5f
    SideEffect {
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }
}

@Composable
private fun Navigation(active: Page.Tab, select: (Page.Tab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    ShortNavigationBar(
        // The bar distributes maxWidth. A forced minimum width also forces every tab that wide.
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        containerColor = Color.Transparent,
        windowInsets = WindowInsets(0)
    ) {
        Page.Tab.entries.forEach { tab ->
            val (label, icon) = when (tab) {
                Page.Tab.TODAY -> words("Today", "Ngayon") to R.drawable.ic_sun
                Page.Tab.PRAYERS -> words("Prayers", if (enlargedText) "Dasal" else "Mga dasal") to R.drawable.ic_book_open
                Page.Tab.LIBRARY -> words(if (enlargedText) "Library" else "My library", "Aklatan") to R.drawable.ic_library
            }
            ShortNavigationBarItem(
                selected = active == tab, onClick = { select(tab) },
                icon = { Symbol(icon, 23.dp) },
                label = { Text(label, style = if (active == tab) Type.navigationSelected else Type.navigation) },
                colors = ShortNavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onSecondaryContainer, selectedIndicatorColor = colors.secondaryContainer,
                    selectedTextColorTopIconPosition = colors.onSurface, unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant
                )
            )
        }
    }
}

internal data class DockedRecording(val item: Item, val restoreAt: Long? = null)

@Composable
private fun dockedRecording(model: PrayerModel): DockedRecording? {
    // Observe changes to the recording here. Only the transport renders its moving clock.
    val clock = model.playback.state.collectAsStateWithLifecycle()
    val active by remember(clock) { derivedStateOf { clock.value.item } }
    val finished by remember(clock) { derivedStateOf { clock.value.finished } }
    if (finished) return null
    active?.let { return DockedRecording(it) }
    val checkpoint by model.library.checkpoint.collectAsStateWithLifecycle(null)
    val mark = checkpoint ?: return null
    val resume by produceState<Item?>(null, mark.id, mark.revision, mark.language) {
        value = null
        value = model.resolve(mark)?.takeIf { it.media != null }
    }
    return resume?.let { DockedRecording(it, mark.positionMs) }
}

@Composable
private fun MiniPlayer(actions: Actions, recording: DockedRecording) {
    val item = recording.item
    val model = actions.model
    val now by model.playback.state.collectAsStateWithLifecycle()
    val position = recording.restoreAt ?: now.position
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(top = Space.small)
        .clip(Space.corner).background(MaterialTheme.colorScheme.surfaceContainerHighest).press {
        if (recording.restoreAt != null) actions.play(item, position) else model.to(Page.Player)
    }.padding(start = 8.dp, top = 5.dp, bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Artwork(item.artwork, Modifier.size(44.dp).sharedArtwork("audio/${item.id}").clip(RoundedCornerShape(13.dp)), item.cover, Alignment.CenterEnd)
        Column(Modifier.padding(start = 10.dp).weight(1f)) {
            Text(item.title, style = Type.strong, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${clockText(position)}  ·  ${item.subtitle}", style = Type.counter, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        RoundAction(if (now.playing) R.drawable.ic_pause else R.drawable.ic_play,
            if (now.playing) words("Pause", "Ihinto") else words("Play", "Patugtugin"), false) {
            if (recording.restoreAt != null) actions.play(item, position) else actions.controller?.togglePlay()
        }
        RoundAction(R.drawable.ic_x, words("Close player", "Isara"), false) {
            model.playback.dismiss(actions.controller)
        }
    }
}

@Composable
internal fun SearchButton(actions: Actions, tonal: Boolean = true) {
    RoundAction(R.drawable.ic_search, words("Search", "Maghanap"), tonal = tonal) { actions.model.to(Page.Search) }
}
