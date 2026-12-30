package app.prayerbook.model

import prayerbook.core.BookletId
import prayerbook.core.BookletSpec
import prayerbook.core.Language
import java.text.CollationKey
import java.text.Collator
import java.util.Locale

private val ordinal = Regex("""^\d+\.\s*""")
private val number = Regex("""\d+""")

private fun Language.indexLocale() = if (this == Language.FIL) Locale.forLanguageTag("fil-PH") else Locale.ENGLISH

// The title "10. Jesus is stripped ..." belongs under J. Keep the ordinal when displaying it.
private fun indexTitle(title: String) = title.trim().replaceFirst(ordinal, "").ifBlank { title }

/** Use the same locale and natural ordering in the prayer index and saved prayers. */
internal fun prayerTitleOrder(language: Language): Comparator<String> {
    val collator = Collator.getInstance(language.indexLocale()).apply { strength = Collator.PRIMARY }
    // Build one key per unique title for this sort, rather than re-parsing each comparison.
    val keys = mutableMapOf<String, CollationKey>()
    return compareBy { title ->
        keys.getOrPut(title) {
            // Compare the length before the digits, so "Day 2" precedes "Day 10" in Studio series.
            val natural = number.replace(indexTitle(title)) { digits ->
                val value = digits.value.trimStart('0')
                value.length.toString().padStart(3, '0') + value
            }
            collator.getCollationKey(natural)
        }
    }
}

/** A booklet can share text with another prayer without sharing its favorite or bookmark. */
internal sealed interface IndexEntry {
    val title: String
    val key: String
    data class Prayer(val shelf: Shelf, val item: Item) : IndexEntry {
        override val title get() = item.title
        override val key get() = item.favoriteKey
    }
    data class Booklet(val shelf: Shelf, val spec: BookletSpec, val source: Item?, override val title: String) : IndexEntry {
        override val key get() = "booklet/${spec.id}"
    }
}

/** Preserve every day, station and mystery, but list a shared Mercy prayer only once. */
internal fun prayerIndex(shelves: List<Shelf>, language: Language): Map<String, List<IndexEntry>> {
    val locale = language.indexLocale()
    val entries = buildList<IndexEntry> {
        for (shelf in shelves) {
            shelf.items.forEach { add(IndexEntry.Prayer(shelf, it)) }
            fun include(id: BookletId, source: Item? = null) {
                val spec = BookletSpec(id)
                add(IndexEntry.Booklet(shelf, spec, source, spec.name(language)))
            }
            when (shelf.id) {
                DEPARTED -> standaloneDeparted.forEach { include(it) }
                EUCHARIST -> CrossLibrary(shelves).rows[BookletId.HOLY_HOUR]?.let { include(BookletId.HOLY_HOUR, it) }
            }
        }
    }
    return entries.distinctBy { it.key }
        .sortedWith(compareBy(prayerTitleOrder(language)) { it.title })
        .groupBy { match ->
            val initial = indexTitle(match.title).firstOrNull()
            if (initial != null && initial.isLetter()) initial.uppercase(locale) else "#"
        }
}

/** Every heading and every prayer occupies one lazy-list slot. Omit letters with no entries. */
internal fun letterPositions(sections: Map<String, List<IndexEntry>>): Map<String, Int> = buildMap {
    var offset = 0
    for ((letter, prayers) in sections) {
        put(letter, offset)
        offset += prayers.size + 1
    }
}
