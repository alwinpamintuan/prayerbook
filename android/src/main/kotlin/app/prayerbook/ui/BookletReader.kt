package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.*

internal fun BookletSection.readerItem(language: Language) = Item(
    if (kind == BookletKind.ROSARY) "rosary-booklet" else "booklet-$id",
    title, language, subtitle, R.drawable.print_departed,
)

@Composable
internal fun BookletReader(
    model: PrayerModel, spec: BookletSpec, sections: List<BookletSection>, section: BookletSection,
    index: Int, day: Part?, canTranslate: Boolean, favorite: (@Composable () -> Unit)?, timers: BookletTimers,
    contents: () -> Unit, choose: () -> Unit,
    move: (BookletPlace) -> Unit, finish: () -> Unit,
) {
    val prefs by model.settings.collectAsStateWithLifecycle()
    val language = LocalLanguage.current
    val place = BookletPlace(section.id, index)
    val previous = sections.adjacent(place, false)
    val next = sections.adjacent(place, true)
    val item = remember(section, language) { section.readerItem(language) }
    val page = section.pages[index]
    val cue = page.first()
    val litany = section.kind == BookletKind.LITANY
    val rosary = section.kind == BookletKind.ROSARY
    val single = sections.size == 1 && section.pages.size == 1
    val turn = remember(section) { pageKeys(section.pages) }[index]
    val leaf = key(language, section.id) { rememberLeaf(item, index, turn to prefs.groupReading) }
    val title = when {
        litany -> section.title
        rosary && cue.mystery == cue.text -> section.title
        rosary -> cue.mystery ?: section.title
        spec.id.isCross && sections.size == 1 -> crossTitle()
        spec.id == BookletId.CEBU -> "Cebu"
        spec.id == BookletId.PASIYAM && section.subtitle.isNotEmpty() -> spec.name(language).substringBefore(" · ")
        enlargedText && spec.id.isShrine -> spec.name(language).substringBefore(" · ")
        else -> spec.name(language)
    }
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(title, model::back) {
            if (single) favorite?.invoke()
            ReadingOptionsButton(model, passage = page, responsive = !litany && page.any { it.voice == Voice.RESPONSE },
                litany = litany) {
                if (canTranslate) ReadingLanguage(language) {
                    model.update(model.settings.value.copy(language = it))
                }
            }
            if (!single) RoundAction(R.drawable.ic_list, words("Order of prayer", "Pagkakasunod ng dasal"),
                false, action = contents)
        }
        val area = Modifier.fillMaxWidth().weight(1f)
        if (litany) {
            LitanyMeter(item, index, section.pages.size, choose)
            Box(area) {
                LitanyPage(BookFrame(item, BookLayout(BookStyle.LITANY, section.pages), leaf)) {
                    move(place.copy(page = it))
                }
            }
        } else {
            val number = sections.indexOf(section)
            BookletPassage(section, number, leaf, turn, spec.mystery, prefs.groupReading, timers, area)
            if (rosary && cue.bead > 0) BeadProgress(cue, item.chapter(cue, index, section.pages.size), choose)
            else if (!single) {
                val action = if (section.pages.size > 1) choose else contents
                val hint = when {
                    rosary -> words("Choose a bead", "Pumili ng butil")
                    section.pages.size > 1 -> words("Choose a response", "Pumili ng tugon")
                    else -> words("Order of prayer", "Pagkakasunod ng dasal")
                }
                BookletMeter(section.position(spec.id, index, number, sections.size, language), hint, action)
            }
        }
        val label = when {
            next == null && day != null && day.key !in model.prayed ->
                words("Mark day complete", "Tapusin ang araw")
            next == null -> words("Finish", "Tapusin")
            next.section != section.id -> sections.first { it.id == next.section }.destination(spec.id, language)
            litany -> section.pages.nextInvocation(index, language)
            !rosary -> words("Next response", "Susunod na tugon")
            cue.bead > 0 && section.pages[next.page].first().bead > 0 -> words("Next bead", "Susunod na butil")
            else -> section.pages[next.page].first().title
        }
        ReaderActions(label, readMoreAction(leaf.scroll, leaf.lines),
            previous = previous?.let { { move(it) } }, paired = previous != null || next != null,
            finish = next == null) {
            if (next != null) move(next) else finish()
        }
    }
}
