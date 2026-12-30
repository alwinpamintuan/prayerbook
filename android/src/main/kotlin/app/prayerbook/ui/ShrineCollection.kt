package app.prayerbook.ui

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*
import prayerbook.core.BookletId
import prayerbook.core.ShrineBooklets

@Composable
internal fun ShrineCollection(
    actions: Actions,
    shelf: Shelf,
    stars: Set<String>,
    rows: Map<BookletId, Item>,
    litanies: List<Item>,
    extras: List<Item>,
    places: List<SavedBooklet>,
    open: (BookletId) -> Unit,
) {
    BookletCollection(actions, words("Shrine devotions", "Mga debosyon"), places, cover = {
        if (BookletId.BACLARAN in rows) {
            BookletCover("Baclaran", words("Wednesday · Perpetual Help", "Miyerkules · Laging Saklolo"),
                ShrineInk, open = { open(BookletId.BACLARAN) }) { ShrinePrint(ShrineCover.SUNSET, it) }
        }
    }) {
        group("Weekly devotions", "Mga debosyong lingguhan", rows, places, open,
            BookletId.QUIAPO, BookletId.CEBU)
        group("Nine-day novenas", "Mga nobena", rows, places, open,
            BookletId.SANTO_NINO, BookletId.JOSEPH, BookletId.JUDE)
        group("Each month", "Bawat buwan", rows, places, open,
            BookletId.FIRST_FRIDAY, BookletId.FIRST_SATURDAY)
        if (litanies.isNotEmpty()) item { Section(words("Litanies", "Mga litanya")) }
        itemsIndexed(litanies, key = { _, item -> item.id }) { index, entry ->
            if (entry.media != null || entry.youtube != null) {
                ItemLine(actions, entry, stars, segment = segmentShape(index, litanies.size))
                return@itemsIndexed
            }
            val (icon, tone) = when (entry.id.substringAfterLast('/')) {
                "sacred-heart" -> R.drawable.ic_heart to BookletTone.ROSE
                "saints" -> R.drawable.ic_family to BookletTone.MINT
                else -> R.drawable.ic_book_open to BookletTone.IRIS
            }
            BookletLine(entry.title, null, icon, tone, index, litanies.size) { actions.open(entry) }
        }
        bookletExtras(actions, shelf, extras, stars)
    }
}

private fun LazyListScope.group(
    en: String, fil: String, rows: Map<BookletId, Item>, places: List<SavedBooklet>, open: (BookletId) -> Unit, vararg ids: BookletId,
) {
    bookletGroup(en, fil, rows, *ids) { id, index, count ->
        val (icon, tone) = when (id) {
            BookletId.QUIAPO -> R.drawable.ic_cross to BookletTone.ROSE
            BookletId.CEBU -> R.drawable.ic_devotion to BookletTone.SAND
            BookletId.SANTO_NINO -> R.drawable.ic_calendar to BookletTone.SAND
            BookletId.JOSEPH -> R.drawable.ic_protect to BookletTone.MINT
            BookletId.JUDE -> R.drawable.ic_heart to BookletTone.SKY
            BookletId.FIRST_FRIDAY -> R.drawable.ic_healing to BookletTone.ROSE
            BookletId.FIRST_SATURDAY -> R.drawable.ic_contemplate to BookletTone.IRIS
            else -> error("Missing shrine seal for $id")
        }
        val day = if (id.isNovena) places.firstOrNull { it.id == id }?.mark?.spec?.day else null
        val label = rows.getValue(id).title
        val detail = if (day != null) words("Day $day · In progress", "Araw $day · Ipagpatuloy") else when (id) {
            BookletId.QUIAPO -> words("Friday · Jesus Nazareno", "Biyernes · Poong Hesus Nazareno")
            BookletId.CEBU -> words("Friday prayers", "Mga dasal tuwing Biyernes")
            BookletId.SANTO_NINO, BookletId.JOSEPH, BookletId.JUDE -> words("Nine days", "Siyam na araw")
            BookletId.FIRST_FRIDAY, BookletId.FIRST_SATURDAY -> label.substringAfter(" · ", "").ifEmpty { null }
        }
        val title = when (id) {
            BookletId.FIRST_FRIDAY, BookletId.FIRST_SATURDAY -> label.substringBefore(" · ")
            else -> ShrineBooklets.title(id, LocalLanguage.current)
        }
        BookletLine(title, detail, icon, tone, index, count) { open(id) }
    }
}
