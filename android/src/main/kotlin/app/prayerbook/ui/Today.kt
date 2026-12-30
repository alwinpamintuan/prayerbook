package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.*
import app.prayerbook.model.Collection
import java.time.LocalDate
import prayerbook.core.Language
import prayerbook.core.Observance
import prayerbook.core.PhilippineCalendar
import prayerbook.core.Prayers
import prayerbook.pack.Rhythm

@Composable
fun Today(actions: Actions, shelves: List<Shelf>, prefs: Preferences) {
    val model = actions.model
    val now = localPrayerTime()
    val date = now.toLocalDate()
    val rosary = shelves.calendarRosary(Prayers.today(date, prefs.seasonal))
    val choices = remember(shelves, date) { DailyChoices(shelves, date) }
    val shortcuts = remember(choices, prefs.dailyPins) { choices.resolve(prefs.dailyPins) }
    val latest = key(model.reading.latest, prefs.language) {
        produceState<Item?>(null) { value = model.findReading(prefs.language) }.value
    }
    val savedPosition = remember(latest) {
        latest?.let { item ->
            val book = item.bookLayout()
            val index = model.reading.index(item)
            if (book != null && book.pages.size > 1 && index in book.pages.indices)
                book.positionLabel(item.language, index) else null
        }
    }
    val completed = model.prayed
    val priorityDay = remember { model.priorityDay }
    val upcoming = remember(shelves, date, completed, latest, rosary, shortcuts, priorityDay) {
        upNext(shelves, date, completed, latest, rosary, shortcuts, priorityDay)
    }
    var editing by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var showingPlaces by rememberSaveable { mutableStateOf(false) }
    val views = model.routines.views(shelves, prefs)
    val routines = routineSuggestions(views, now.hour)
    val places = model.rememberPlaces(shelves)
    val saved = todayPlaces(places, views, prefs.language, model.routineFirst, actions::resumeBooklet) {
        actions.beginRoutine(it)
    }
    val savedItems = places.mapNotNull { it.item }
    val candidates = upcoming.filterNot { row ->
        val item = row.match.item
        savedItems.any { place ->
            item.favoriteKey == place.favoriteKey ||
                (place.part != null && item.part?.series == place.part?.series && item.part?.key != priorityDay)
        }
    }
    // Promote a newly offered day once. All other visits show one place or the scheduled routine.
    val shown = listOfNotNull(candidates.firstOrNull {
        it.continuing && (saved.isEmpty() || (priorityDay != null && it.match.item.part?.key == priorityDay))
    })
    val primary = saved.firstOrNull()?.takeIf { shown.isEmpty() }
    val routine = routines.firstOrNull()?.takeIf { shown.isEmpty() && primary == null }
    val later = routines.filterNot { it == routine || it.saved != null }
    val remaining = candidates.filterNot { it in shown }
    val list = rememberLazyListState()
    LaunchedEffect(priorityDay) {
        if (priorityDay != null && model.priorityDay == priorityDay) {
            model.priorityDay = null
            // A previous visit may have left Today scrolled past the newly offered day.
            list.scrollToItem(0)
            val layout = list.layoutInfo
            val promoted = shown.firstOrNull { it.match.item.part?.key == priorityDay }
            if (promoted != null) {
                val visible = layout.visibleItemsInfo.any {
                    it.key == promoted.match.key && it.offset + it.size <= layout.viewportEndOffset
                }
                if (!visible) list.scrollToItem(1) // Up next, below the Rosary
            } else if (shortcuts.any { it.item.part?.key == priorityDay }) {
                // A pinned day is shown only in My daily prayers.
                list.scrollToItem(3 + shown.size)
            }
        }
    }
    LazyColumn(
        state = list,
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = Space.edge)
    ) {
        item {
            TodayHeader(date, prefs.language, model)
            if (rosary != null) {
                val bookmark = if (model.reading.started(rosary)) model.reading.index(rosary) else null
                DailyRosary(rosary, bookmark, onOpen = { actions.open(rosary) },
                    onMysteries = { model.to(Page.Album(Collection.ROSARY.name)) })
            }
        }
        item("routines") {
            if (routine != null || primary != null || shown.isNotEmpty()) {
                val heading = if (routine == null) words("Continue", "Ituloy") else routineHeading(routine, now.hour)
                if (saved.size > 1 || (saved.isNotEmpty() && primary == null)) {
                    Section(heading, topSpacing = Space.hair) {
                        TodayLink(words("Saved places", "Mga tinandaan")) { showingPlaces = true }
                    }
                } else Section(heading, topSpacing = Space.row)
            }
            if (routine != null) {
                SuggestedRoutine(routine, 0, 1, now.hour) { actions.beginRoutine(routine) }
            }
            if (primary != null) ContinuePrayer(primary.title, primary.detail, primary.open)
        }
        itemsIndexed(shown, key = { _, row -> row.match.key }) { i, row ->
            Box(Modifier.animateItem()) {
                val position = savedPosition.takeIf { row.match.item == latest }
                UpcomingPrayer(row, completed, i, shown.size, position) { actions.open(row.match.item) }
            }
        }
        item("on-this-day") { OnThisDay(date, prefs, model) }
        if (shortcuts.isNotEmpty()) {
            item("shortcuts") {
                Section(words("My daily prayers", "Aking mga dasal"), topSpacing = Space.hair) {
                    SectionAction(words("Edit", "Baguhin")) { editing = true }
                }
                PrayerShortcuts(shortcuts, actions)
            }
        }
        item("other-routines") {
            Section(words("My routines", "Mga debosyon ko"), topSpacing = Space.section) {
                TodayLink(words("View all", "Lahat")) { model.to(Page.Routines) }
            }
            later.forEachIndexed { i, view ->
                SuggestedRoutine(view, i, later.size, now.hour) { actions.beginRoutine(view) }
            }
            if (later.isEmpty()) {
                Line(words("Manage routines", "Ayusin ang mga debosyon"), icon = R.drawable.ic_list,
                    segment = segmentShape(0, 1)) { model.to(Page.Routines) }
            }
        }
        if (remaining.isNotEmpty()) {
            item("more") {
                val more = words("More for today", "Iba pa ngayon")
                if (remaining.size <= 2) Section(more) else Section(more) {
                    SectionAction(if (expanded) words("Show less", "Paikliin") else words("See all", "Lahat")) {
                        expanded = !expanded
                    }
                }
            }
            val rows = if (expanded) remaining else remaining.take(2)
            itemsIndexed(rows, key = { _, row -> row.match.key }) { i, row ->
                val position = savedPosition.takeIf { row.match.item == latest }
                UpcomingPrayer(row, completed, i, rows.size, position) { actions.open(row.match.item) }
            }
        }
    }
    if (showingPlaces && saved.isNotEmpty()) SavedPlacesSheet(saved) { showingPlaces = false }
    if (editing && shortcuts.isNotEmpty()) {
        DailyPinEditor(choices, prefs.dailyPins, dismiss = { editing = false }) { pins ->
            model.update { it.copy(dailyPins = pins) }
            editing = false
        }
    }
}

@Composable
private fun TodayLink(title: String, action: () -> Unit) {
    TextButton(onClick = action, contentPadding = PaddingValues(start = Space.small)) {
        Text(title, style = Type.action)
        Symbol(R.drawable.ic_chevron_right, 16.dp)
    }
}

@Composable
private fun TodayHeader(date: LocalDate, language: Language, model: PrayerModel) {
    val scheme = MaterialTheme.colorScheme
    val open = { model.to(Page.Calendar(date)) }
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge).padding(top = Space.small, bottom = Space.gap),
        horizontalArrangement = Arrangement.spacedBy(Space.small), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).press(open)) {
            Text(words("Today", "Ngayon"), Modifier.semantics { heading() }, style = pageHeading)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(date.calendarLabel(language), style = Type.detail, color = scheme.onSurfaceVariant)
                Symbol(R.drawable.ic_chevron_right, 16.dp, scheme.onSurfaceVariant)
            }
        }
        FilledTonalIconButton(onClick = open, modifier = Modifier.size(Space.touch),
            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = scheme.primaryContainer)) {
            Symbol(R.drawable.ic_calendar, 22.dp, scheme.onPrimaryContainer,
                words("Catholic calendar", "Kalendaryong Katoliko"))
        }
        RoundAction(R.drawable.ic_settings_2, words("Settings", "Mga setting")) { model.to(Page.Settings) }
    }
}

@Composable
private fun OnThisDay(date: LocalDate, prefs: Preferences, model: PrayerModel) {
    val day = remember(date) { PhilippineCalendar.day(date) }
    val focus = remember(date) { date.seasonalFocus() }
    val language = prefs.language
    Section(words("On this day", "Sa araw na ito"), topSpacing = Space.hair) {
        TodayLink(words("Novenas", "Mga nobena")) { model.to(Page.Novenas) }
    }
    val event = day.featured
    val detail = if (event == Observance.PEDRO_CALUNGSOD || event == Observance.LORENZO_RUIZ)
        words("Feast in the Philippines", "Kapistahan sa Pilipinas")
        else if (event == null) day.seasonLabel(language) else day.calendarDetail(language)
    Line(event?.title(language) ?: date.calendarLabel(language), detail, leading = {
        CalendarArtwork(date, prefs, Modifier.size(Space.touch).clip(CircleShape))
    }, segment = segmentShape(0, 2)) { model.to(Page.Day(date)) }
    Line(focus.title(language), focus.subtitle(language), leading = {
        Artwork(focus.artwork, Modifier.size(Space.touch).clip(RoundedCornerShape(Space.row)), thumbnail = true)
    }, segment = segmentShape(1, 2)) { model.to(Page.Seasonal(date)) }
}

@Composable
internal fun todayRowPadding(count: Int) = when {
    count > 2 -> Space.hair
    shortPrayerWindow -> Space.small
    else -> Space.gap
}

@Composable
private fun ContinuePrayer(title: String, detail: String?, open: () -> Unit, index: Int = 0, count: Int = 1) {
    Line(title, detail, leading = {
        val (paper, ink) = calendarTone(BookletTone.MINT)
        BookletSeal(R.drawable.ic_bookmark, paper, ink)
    }, segment = segmentShape(index, count), action = open)
}

@Composable
private fun UpcomingPrayer(
    row: Upcoming, completed: Set<String>, index: Int, count: Int, saved: String?, open: () -> Unit,
) {
    val (shelf, item) = row.match
    val day = item.part?.takeIf { row.continuing && it.series != Series.STATIONS }
    if (day != null && item.bookletSpec()?.id?.isNovena == true) {
        val label = day.series.title(item.language) + " · " + words("Day ${day.number}", "Araw ${day.number}")
        ContinuePrayer(label, item.novenaIntention(), open, index, count)
        return
    }
    val rhythm = item.guide?.rhythm
    val schedule = when (rhythm) {
        Rhythm.WEDNESDAY -> words("Wednesday", "Miyerkules")
        Rhythm.FRIDAY -> words("Friday", "Biyernes")
        null -> ""
        else -> words(rhythm.en, rhythm.fil)
    }
    // Keep the full Novena title beside the similarly named Divine Mercy routine.
    val showDay = day != null && day.series != Series.MERCY && !compactRows && !enlargedText && day.series.length <= 12
    // A shrine's location becomes the subtitle alongside the local weekday.
    val shrine = !row.continuing && shelf.id == "prayerbook.shrines" && " · " in item.title
    val title = when {
        day != null -> day.series.displayName()
        shrine -> item.title.substringAfter(" · ")
        else -> item.title
    }
    val detail = when {
        day != null -> day.positionLabel(LocalLanguage.current)
        row.continuing -> saved ?: shelf.title
        shrine -> listOf(item.title.substringBefore(" · "), schedule).distinct().joinToString(" · ")
        else -> schedule
    }
    Line(title, detail, leading = { Thumbnail(shelf) },
        trailing = if (showDay) ({
            DaySegments(day, completed)
            Spacer(Modifier.width(Space.small))
            Symbol(R.drawable.ic_chevron_right, 18.dp, MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(Space.small))
        }) else null,
        segment = segmentShape(index, count), verticalPadding = todayRowPadding(count),
        action = open)
}

@Composable
private fun DaySegments(day: Part, completed: Set<String>) {
    val scheme = MaterialTheme.colorScheme
    Row(Modifier.width(minOf(92.dp, 10.dp * day.series.length)), horizontalArrangement = Arrangement.spacedBy(Space.hair),
        verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..day.series.length) {
            val prayed = day.series.part(i).key in completed
            val current = i == day.number
            val marker = when {
                current -> Modifier.height(22.dp).border(2.dp, scheme.primary, CircleShape)
                prayed -> Modifier.height(16.dp).background(scheme.primary, CircleShape)
                else -> Modifier.height(10.dp).background(scheme.outlineVariant, CircleShape)
            }
            Spacer(Modifier.weight(if (current) 1.75f else 1f).then(marker))
        }
    }
}

internal val Item.shortcutTitle: String
    get() = when (id) {
        "chaplet" -> language.pick("Chaplet", "Koronilya")
        CalendarText.BACLARAN.id -> title.substringBefore(" · ")
        else -> title
    }

@Composable
private fun PrayerShortcuts(shortcuts: List<PrayerMatch>, actions: Actions) {
    val needsRows = shortcuts.any { it.item.shortcutTitle.length > 28 }
    if (compactRows || enlargedText || shortcuts.size < 3 || needsRows) {
        shortcuts.forEachIndexed { i, (shelf, item) ->
            Line(item.title, leading = { Thumbnail(shelf) }, segment = segmentShape(i, shortcuts.size)) {
                actions.open(item)
            }
        }
        return
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.edge),
        horizontalArrangement = Arrangement.spacedBy(Space.small)) {
        shortcuts.forEach { (_, item) ->
            val (tone, icon) = when (item.id) {
                "chaplet", CalendarText.BACLARAN.id -> BookletTone.ROSE to R.drawable.ic_heart
                CalendarText.ANGELUS.id, CalendarText.REGINA_CAELI.id -> BookletTone.SAND to R.drawable.ic_sun
                CalendarText.MEMORARE.id -> BookletTone.IRIS to R.drawable.ic_devotion
                else -> BookletTone.SKY to R.drawable.ic_book_open
            }
            val (paper, ink) = calendarTone(tone)
            Column(Modifier.weight(1f).heightIn(min = 58.dp).press { actions.open(item) }
                .clip(Space.corner).background(paper).padding(Space.small),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Space.hair, Alignment.CenterVertically)) {
                Symbol(icon, 20.dp, ink)
                Text(item.shortcutTitle, color = ink, style = Type.label, textAlign = TextAlign.Center)
            }
        }
    }
}

