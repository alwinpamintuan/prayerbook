package app.prayerbook.ui

import app.prayerbook.model.*
import prayerbook.core.*

/** Give each repetition a distinct position in Contents, even when the prayers match. */
internal fun BookLayout.contents(language: Language): List<List<Cue>> {
    if (style != BookStyle.ANGELUS) return pages
    return pages.mapIndexed { i, cues ->
        val first = cues.first()
        val label = when {
            i == pages.lastIndex -> first.title
            i % 2 == 1 -> language.angelusChapter(chapter(i)) + " · " +
                language.pick("Hail Mary", "Aba Ginoong Maria")
            else -> first.text
        }
        listOf(first.copy(text = label))
    }
}

internal fun BookLayout.positionLabel(language: Language, index: Int): String {
    val number = index + 1
    val count = pages.size
    return if (style == BookStyle.LITANY) language.invocationLabel(number, count)
        else language.pick("Page $number of $count", "Pahina $number sa $count")
}

internal fun Language.angelusChapter(chapter: Int) = when (chapter) {
    0 -> pick("First verse", "Unang talata")
    1 -> pick("Second verse", "Ikalawang talata")
    2 -> pick("Third verse", "Ikatlong talata")
    else -> pick("Closing prayer", "Pangwakas na dasal")
}

/** The closing invitation lives in the cue title. Show both voices on its existing
 * page so bookmarks and the edited edition's wording stay intact. */
internal data class AngelusTurn(val text: String, val response: Boolean)

internal fun BookLayout.angelusTurns(index: Int): List<AngelusTurn> {
    val cues = pages[index]
    return if (index == pages.lastIndex) {
        listOf(AngelusTurn(cues.first().title, false), AngelusTurn(cues.single().text, true))
    } else cues.map { AngelusTurn(it.text, it.voice == Voice.RESPONSE) }
}

internal val Series.isNovena get() = this == Series.MERCY || this == Series.JOSEPH ||
    this == Series.JUDE || isSantoNino

/** The last invocation of the departed litany is a response, unlike the longer litanies. */
internal fun List<List<Cue>>.nextInvocation(index: Int, language: Language): String {
    val closing = index + 1 == lastIndex && last().first().text.startsWith(language.pick("Let us pray.", "Manalangin tayo."))
    return if (closing) language.pick("Closing prayer", "Pangwakas na dasal")
        else language.pick("Next invocation", "Susunod na pagsamo")
}

internal fun BookLayout.nextTitle(item: Item, index: Int, prayed: Set<String>): String {
    val lang = item.language
    val day = item.part
    return when {
        style == BookStyle.NOVENA && day != null && day.key !in prayed -> {
            if (day.series.isNovena && day.number == day.series.length && (1 until day.number).all { day.series.part(it).key in prayed })
                lang.pick("Finish novena", "Tapusin ang nobena")
            else lang.pick("Finish day ${day.number}", "Tapusin ang araw ${day.number}")
        }
        index == pages.lastIndex -> lang.pick("Finish", "Tapos")
        style == BookStyle.LITANY -> pages.nextInvocation(index, lang)
        style == BookStyle.ANGELUS -> when {
            index == 6 -> pages.last().first().title
            index % 2 == 0 -> lang.pick("Hail Mary", "Aba Ginoong Maria")
            else -> lang.angelusChapter(chapter(index + 1))
        }
        else -> lang.pick("Continue", "Magpatuloy")
    }
}

/** The displayed number can differ from the row index in a revised, sparse series. */
internal data class ContentsRow(
    val number: Int?, val title: String, val detail: String? = null, val section: String? = null,
)

internal fun BookLayout.indexRows(item: Item, series: List<Item>, prayed: Set<String>): List<ContentsRow> {
    val lang = item.language
    if (item.part != null) return series.map { entry ->
        val part = requireNotNull(entry.part)
        if (part.series == Series.STATIONS) {
            ContentsRow(part.number, entry.title.removePrefix("${part.number}. "))
        } else {
            val state = if (part.key in prayed) lang.pick("Prayed", "Naidasal") else null
            val label = lang.pick("Day ${part.number}", "Araw ${part.number}")
            ContentsRow(null, entry.intentionTitle(), listOfNotNull(label, state).joinToString(" · "))
        }
    }
    val entries = contents(lang)
    return entries.mapIndexed { i, group ->
        val text = group.first().text
        when (style) {
            BookStyle.LITANY -> {
                val heading = if (i % 10 == 0) {
                    val range = "${i + 1}–${minOf(i + 10, entries.size)}"
                    lang.pick("Invocations $range", "Mga pagsamo $range")
                } else null
                ContentsRow(i + 1, text, group.last().text, heading)
            }
            BookStyle.ANGELUS -> ContentsRow(null, text,
                section = if (i % 2 == 0) lang.angelusChapter(chapter(i)) else null)
            else -> ContentsRow(i + 1, text)
        }
    }
}
