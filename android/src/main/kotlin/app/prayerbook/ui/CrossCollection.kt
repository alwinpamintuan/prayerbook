package app.prayerbook.ui

import androidx.compose.runtime.Composable
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.model.SavedBooklet
import app.prayerbook.model.Shelf
import prayerbook.core.BookletId
import prayerbook.core.CrossBooklets

@Composable
internal fun crossTitle() = words("Cross & Adoration", "Krus at Adorasyon")

@Composable
internal fun stationCountLabel() = words("Fourteen stations", "Labing-apat na estasyon")

@Composable
internal fun CrossCollection(
    actions: Actions,
    shelf: Shelf,
    stars: Set<String>,
    rows: Map<BookletId, Item>,
    extras: List<Item>,
    places: List<SavedBooklet>,
    open: (BookletId) -> Unit,
) {
    BookletCollection(actions, crossTitle(), places, cover = {
        if (BookletId.WAY in rows) {
            BookletCover(CrossBooklets.title(BookletId.WAY, LocalLanguage.current), stationCountLabel(),
                CrossInk, open = { open(BookletId.WAY) }) { CrossPrint(hour = false, modifier = it) }
        }
    }) {
        bookletGroup("In adoration", "Pagsamba", rows, BookletId.HOLY_HOUR, BookletId.VISIT) { id, index, count ->
            if (id == BookletId.HOLY_HOUR) {
                BookletLine(CrossBooklets.title(id, LocalLanguage.current),
                    words("Four quiet moments", "Apat na sandali ng katahimikan"),
                    R.drawable.ic_pace_clock, BookletTone.SAND, index, count) { open(id) }
            } else {
                BookletLine(rows.getValue(id).title, words("At your own pace", "Sa sarili mong bilis"),
                    R.drawable.ic_chalice, BookletTone.MINT, index, count) { open(id) }
            }
        }
        val prayer: @Composable (BookletId, Int, Int) -> Unit = { id, index, count ->
            val (icon, tone) = when (id) {
                BookletId.SPIRITUAL_COMMUNION -> R.drawable.ic_devotion to BookletTone.IRIS
                BookletId.ANIMA_CHRISTI -> R.drawable.ic_cross to BookletTone.SKY
                BookletId.BEFORE_MASS -> R.drawable.ic_book_open to BookletTone.ROSE
                BookletId.THANKSGIVING -> R.drawable.ic_thanks to BookletTone.SAND
                else -> error("Missing Eucharistic prayer seal for $id")
            }
            BookletLine(rows.getValue(id).title, null, icon, tone, index, count) { open(id) }
        }
        bookletGroup("Eucharistic prayers", "Mga dasal sa Eukaristiya", rows,
            BookletId.SPIRITUAL_COMMUNION, BookletId.ANIMA_CHRISTI, line = prayer)
        bookletGroup("At Mass", "Sa Misa", rows,
            BookletId.BEFORE_MASS, BookletId.THANKSGIVING, line = prayer)
        bookletExtras(actions, shelf, extras, stars)
    }
}
