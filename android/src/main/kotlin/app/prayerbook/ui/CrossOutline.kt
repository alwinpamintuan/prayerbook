package app.prayerbook.ui

import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import app.prayerbook.R
import app.prayerbook.design.*
import prayerbook.core.BookletId
import prayerbook.core.BookletKind
import prayerbook.core.BookletSection
import prayerbook.core.BookletSpec
import prayerbook.core.CrossBooklets
import prayerbook.core.outlineTitle

@Composable
internal fun CrossOutline(
    spec: BookletSpec,
    sections: List<BookletSection>,
    back: () -> Unit,
    contents: () -> Unit,
    select: (BookletSection) -> Unit,
    begin: () -> Unit,
) {
    val hour = spec.id == BookletId.HOLY_HOUR
    val caption = if (hour) words("Four movements and a closing prayer",
        "Apat na bahagi at pangwakas na panalangin") else stationCountLabel()
    // Start each movement at its prayer. The full order in the reader also lists the silent pauses.
    val order = sections.indices.filter { sections[it].kind != BookletKind.PAUSE }
    BookletOutline(crossTitle(), CrossBooklets.title(spec.id, LocalLanguage.current), caption,
        back, contents, begin, art = { cover ->
            if (hour) CrossPrint(hour = true, modifier = cover)
            else Artwork(R.drawable.sorrowful, cover, alignment = BiasAlignment(0f, -.4f))
        }, dense = !hour) {
        itemsIndexed(order, key = { _, position -> sections[position].id }) { index, position ->
            val section = sections[position]
            val minutes = sections.getOrNull(position + 1)?.minutes ?: 0
            val number = if (hour && minutes > 0) index + 1 else section.station
            val detail = if (minutes > 0) words("In silence · $minutes min", "Sa katahimikan · $minutes min") else null
            val name = section.outlineTitle(LocalLanguage.current)
            val title = if (enlargedText && number > 0) "$number. $name" else name
            Line(title, detail, leading = { BookletBadge(number) }, verticalPadding = Space.hair,
                segment = segmentShape(index, order.size)) { select(section) }
        }
    }
}
