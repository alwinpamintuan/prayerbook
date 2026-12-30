package app.prayerbook.model

import prayerbook.core.Cue
import prayerbook.core.Language
import prayerbook.core.Mystery

private val bilingualSequences = Mystery.entries.map { "rosary-${it.name.lowercase()}" }.toSet() + "chaplet"

internal fun Language.invocationLabel(position: Int, count: Int) =
    pick("Invocation $position of $count", "Pagsamo $position sa $count")

/** Only manual reading positions are candidates. The audio checkpoint has its own timeline. */
internal data class LanguageBookmark(
    val source: Item,
    val target: Item,
    val current: Int,
    val saved: Int?,
)

internal suspend fun PrayerModel.languageBookmark(target: Language): LanguageBookmark? {
    // Studio steps and the linked Chaplet already resolve in the requested language.
    val last = reading.checkpoint(target) ?: return null
    if (last.language == target) return null
    val from = resolve(last)?.takeIf { it.revision == last.revision && reading.started(it) } ?: return null
    val to = resolve(last.copy(language = target)) ?: return null
    return matchingBookmark(from, to, reading.index(from), reading.index(to).takeIf { reading.started(to) })
}

/** Compare what the reader actually pages through. A litany's source text is one cue,
 * but its bookmark counts invocations. Translated text itself is never a matching key. */
internal fun matchingBookmark(from: Item, to: Item, current: Int, saved: Int?): LanguageBookmark? {
    if (from.id != to.id || from.language == to.language || from.revision != to.revision) return null
    if (listOf(from, to).any {
            it.guide?.privateReading == true || it.hasGuidePages || it.media != null ||
                it.youtube != null || it.cues.firstOrNull()?.beginsPrayer != true
        }) return null
    val count = if (from.id in bilingualSequences) {
        if (!from.cues.sameStructure(to.cues)) return null
        from.cues.count { it.beginsPrayer }
    } else {
        val a = from.bookLayout() ?: return null
        val b = to.bookLayout() ?: return null
        if (a.style != b.style || a.pages.size < 2 || a.pages.size != b.pages.size ||
            a.pages.indices.any { !a.pages[it].sameStructure(b.pages[it]) }) return null
        a.pages.size
    }
    if (current !in 0 until count) return null
    return LanguageBookmark(from, to, current, saved?.takeIf { it in 0 until count })
}

private fun List<Cue>.sameStructure(other: List<Cue>): Boolean = size == other.size && indices.all { i ->
    val a = this[i]
    val b = other[i]
    a.id == b.id && a.voice == b.voice && a.decade == b.decade &&
        a.bead == b.bead && a.beginsPrayer == b.beginsPrayer
}
