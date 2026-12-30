package app.prayerbook.ui

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.*

internal fun Actions.openBooklet(
    spec: BookletSpec, source: Item?, resume: BookletMark? = null,
    way: StationOrder? = null, requested: Int? = null,
) {
    if (model.stack.lastOrNull() is Page.Booklet) return
    controller?.pause()
    val litany = if (spec.id == BookletId.FIRST_FRIDAY) model.shelves.value.sacredHeartLitany() else null
    val legacy = if (source != null && resume == null && model.reading.started(source))
        source.legacyBookletMark(spec, model.reading.index(source), litany) else null
    val session = BookletSession(spec, model.booklets, source, resume, litany, way, requested, model.reading, legacy)
    model.to(Page.Booklet(session))
}

/** Pin each translation to the edition that started the booklet, including the linked litany. */
@Composable
internal fun rememberTranslations(model: PrayerModel, source: Item?): List<Item> {
    val translated by produceState<List<Item>>(emptyList(), source) {
        if (source != null) {
            val other = if (source.language == Language.EN) Language.FIL else Language.EN
            value = model.edition(source.albumId, source.revision, other).filter {
                it.revision == source.revision && it.bookletText
            }
        }
    }
    return translated
}

/** Project the same session in either language. A published replacement never changes an open book. */
@Composable
internal fun BookletFlow(
    actions: Actions, session: BookletSession, shelves: List<Shelf>, stars: Set<String>, seasonal: Boolean,
) {
    val model = actions.model
    val language = LocalLanguage.current
    val spec = session.spec
    val source = session.source
    val timers = rememberBookletTimers()
    val translations = rememberTranslations(model, source)
    val translated = translations.find { it.id == source?.id }
    val translatedWay = remember(session.way, translations) {
        if (session.way != null) StationOrder.from(translations) else null
    }
    val way = if (source?.language == language) session.way else translatedWay
    val linked = session.litany
    val translatedLitany = rememberTranslations(model, linked).find { it.id == linked?.id }
    val edition = if (source?.language == language) source else translated
    val litany = if (linked?.language == language) linked else translatedLitany
    if (source != null && edition == null || linked != null && litany == null || session.way != null && way == null) {
        Column {
            Header(spec.name(language), model::back)
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        return
    }
    val canTranslate = (source == null || translated != null) && (linked == null || translatedLitany != null) &&
        (way == null || translatedWay != null) && (spec.id != BookletId.HOLY_HOUR || translated?.supportsHour == true)
    val sections = remember(spec, language, edition, litany, way) { spec.sections(language, edition, litany, way) }
    val requested = session.requestedStation
    val place = session.place ?: BookletPlace(sections.find { it.station == requested }?.id ?: sections.first().id)
    val section = sections.firstOrNull { it.id == place.section } ?: sections.first()
    val index = place.page.coerceIn(section.pages.indices)
    var order by remember { mutableStateOf(false) }
    var choosingPage by remember { mutableStateOf(false) }
    val day = edition?.part?.takeUnless { it.series == Series.STATIONS }
    fun active() = (model.stack.lastOrNull() as? Page.Booklet)?.session === session
    fun move(target: BookletPlace) {
        if (!active()) return
        if (target.section != place.section) timers.pause(SystemClock.elapsedRealtime())
        session.go(sections.first { it.id == target.section }, target.page)
    }
    fun finish() {
        if (!active() || session.phase != BookletPhase.READ) return
        val mark = day != null && day.key !in model.prayed
        if (mark) model.reading.toggle(day)
        timers.pause(SystemClock.elapsedRealtime())
        session.finish(mark)
    }
    session.previous?.let { mark ->
        val prior = remember(mark, language, edition, litany, way) { mark.spec.sections(language, edition, litany, way) }
        if (mark.matches(prior, source?.revision ?: 0, linked?.revision ?: 0)) {
            ReturnToBooklet(SavedBooklet(mark, edition, way, mark.label(language, prior)),
                requested, model::back, session::resolvePrevious)
        } else LaunchedEffect(mark) {
            model.message(language.pick("This booklet changed. Starting from the beginning.",
                "Nagbago ang aklat na ito. Magsisimula sa umpisa."))
            session.resolvePrevious(false)
        }
        return
    }
    LaunchedEffect(session, section, index, session.previous) {
        if (active() && session.phase == BookletPhase.READ && (sections.size > 1 || section.pages.size > 1) &&
            (session.place == null || index != place.page || section.id != place.section)) {
            session.go(section, index)
        }
    }
    BackHandler(enabled = session.phase == BookletPhase.AMEN && day == null && spec.id != BookletId.UNDAS) {
        session.go(section, index)
    }
    BackHandler(enabled = session.inspecting) { session.returnToPrayer() }
    val back = if (session.inspecting) session::returnToPrayer else model::back
    val favorite = when (spec.id) {
        BookletId.WAY -> way?.items?.getOrNull(section.station - 1)
        BookletId.HOLY_HOUR -> null
        else -> edition
    }
    val save: (@Composable () -> Unit)? = if (favorite == null) null else ({
        Favorite(favorite, stars, model, scope = favorite.title)
    })
    MotionContent(session.phase, Modifier.fillMaxSize(), transitionSpec = { transportChange() },
        label = "booklet") { phase ->
        when (phase) {
            BookletPhase.CHOOSE -> if (spec.id.isCross) {
                CrossOutline(spec, sections, back, contents = { order = true },
                    select = { session.go(it) }, begin = { session.go(sections.first()) })
            } else if (spec.id.isShrine) {
                ShrineOutline(spec, requireNotNull(edition), sections, session::configure, back,
                    contents = { order = true }, select = { session.go(it) }, begin = { session.go(sections.first()) })
            } else if (spec.id != BookletId.UNDAS) {
                DepartedOutline(spec, sections, session::configure, back, contents = { order = true },
                    select = { session.go(it) }, begin = { session.go(sections.first()) })
            } else {
                val origin = model.stack.getOrNull(model.stack.lastIndex - 1)
                val date = when (origin) {
                    is Page.Day -> origin.date
                    is Page.Seasonal -> origin.date
                    else -> localPrayerTime().toLocalDate()
                }
                UndasChooser(spec, session::configure, back, date, seasonal,
                    contents = { order = true }, begin = { session.go(sections.first()) })
            }
            BookletPhase.READ -> if (section.kind == BookletKind.ROSARY) {
                val rosary = remember(section, language, spec) {
                    section.readerItem(language).copy(id = "rosary-${spec.mystery.name.lowercase()}",
                        cues = section.pages.flatten())
                }
                val previous = sections.adjacent(BookletPlace(section.id), false)
                val after = sections.getOrNull(sections.indexOf(section) + 1)
                val book = RosaryBook(session, section, index, sections.indexOf(section) + 1 to sections.size,
                    canTranslate = canTranslate, previousPart = previous?.let { { move(it) } },
                    nextLabel = after?.destination(spec.id, language),
                    covered = order || choosingPage, contents = { order = true },
                    move = { move(BookletPlace(section.id, it)) })
                DevotionReader(actions, rosary, stars, shelves, book = book, active = active(),
                    onFinish = { sections.adjacent(place, true)?.let(::move) ?: finish() })
            } else BookletReader(model, spec, sections, section, index, day,
                canTranslate = canTranslate,
                favorite = save, timers = timers,
                contents = { order = true }, choose = { choosingPage = true }, ::move, ::finish)
            BookletPhase.AMEN -> if (day != null) {
                DayCompletion(actions, requireNotNull(edition), shelves,
                    onUndo = if (session.markedDay) ({ session.go(section, index) }) else null,
                    current = ::active, openDay = { next ->
                        model.back()
                        actions.open(next)
                    })
            } else if (spec.id == BookletId.UNDAS) {
                AmenFlow(spec.name(language), null, onReopen = { session.go(section, index) }, onDone = model::back)
            } else RitualConclusion(spec.name(language), null,
                onAgain = { timers.clear(); session.go(sections.first()) }, onToday = model::back,
                repeatLabel = words("Pray again", "Magdasal muli"),
                exitLabel = words("Close booklet", "Isara ang aklat"),
                exitIcon = R.drawable.ic_check)
        }
    }
    if (order) {
        val reading = session.phase == BookletPhase.READ
        val context = if (sections.any { it.kind == BookletKind.ROSARY })
            spec.name(language) + " · " + spec.mystery.title(language) else null
        BookletContents(sections, place.takeIf { reading }, dismiss = { order = false },
            favorite = { save?.invoke() }, context = context,
            returnPoint = if (reading) session.rosaryPlace else null,
            onOutline = if (reading && session.hasOutline) ({
                order = false
                timers.pause(SystemClock.elapsedRealtime())
                session.inspectOutline()
            }) else null,
            select = { target ->
                order = false
                if (target == null) choosingPage = true else move(target)
            })
    }
    if (choosingPage) {
        PrayerIndex(section.pages, index, section.readerItem(language), close = { choosingPage = false },
            rows = if (section.kind == BookletKind.ROSARY) null else section.pages.mapIndexed { n, pair ->
                ContentsRow(n + 1, pair.first().text, pair.getOrNull(1)?.text)
            },
            jump = { session.go(section, it) })
    }
}
