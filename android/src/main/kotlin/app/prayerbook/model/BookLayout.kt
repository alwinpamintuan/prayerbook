package app.prayerbook.model

import prayerbook.core.Cue
import prayerbook.core.Language
import prayerbook.core.PassageLayout
import prayerbook.core.PassageStyle
import prayerbook.core.Prayers
import prayerbook.core.passageLayout
import prayerbook.core.prayerGroups
import prayerbook.pack.Presentation

internal typealias BookStyle = PassageStyle
internal typealias BookLayout = PassageLayout

private val familiarIds = Prayers.familiar(Language.EN).mapTo(mutableSetOf()) { it.id }

/** Native cue groups retain their audio identity. Pack text uses the same projection as Studio. */
internal fun Item.bookLayout(): BookLayout? {
    if (cues.isEmpty() || youtube != null) return null
    if (id in familiarIds && guide?.privateReading != true) return BookLayout(BookStyle.FAMILIAR, listOf(cues))
    if (media != null || !id.startsWith("pack/")) return null
    val text = when (guide?.presentation) {
        Presentation.LITANY -> cues.chunked(2).joinToString("\n\n") { pair -> pair.joinToString("\n") { it.text } }
        Presentation.REFLECTION -> cues.joinToString("\n\n") { it.text }
        else -> cues.singleOrNull()?.text ?: return null
    }
    val layout = passageLayout(id, language, text, guide) ?: return null
    if (layout.style == BookStyle.NOVENA && part?.series?.length != 9) return null
    if (layout.style == BookStyle.STATION && part?.series != Series.STATIONS) return null
    return layout
}

/** Manual bookmarks count complete prayers, including both parts of each response. */
internal fun readingGroups(cues: List<Cue>): List<List<Cue>> = cues.prayerGroups()

/** Timing marks may divide an utterance. Keep those clips together in the silent reader.
 * A media-only day still needs a page, with its play control and completion action. */
internal fun Item.readingPages(): List<List<Cue>> = when {
    media != null && (cues.isNotEmpty() || part != null) -> listOf(cues)
    youtube != null && part != null -> listOf(cues)
    else -> readingGroups(cues)
}

internal fun Item.routinePages(book: BookLayout? = bookLayout()) = book?.pages ?: readingPages()
