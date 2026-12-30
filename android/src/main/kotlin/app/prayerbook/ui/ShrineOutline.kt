package app.prayerbook.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Item
import prayerbook.core.BookletId
import prayerbook.core.BookletSection
import prayerbook.core.BookletSpec

@Composable
internal fun ShrineOutline(
    spec: BookletSpec,
    item: Item,
    sections: List<BookletSection>,
    change: (BookletSpec) -> Unit,
    back: () -> Unit,
    contents: () -> Unit,
    select: (BookletSection) -> Unit,
    begin: () -> Unit,
) {
    val place = when (spec.id) {
        BookletId.BACLARAN -> "Baclaran"
        BookletId.QUIAPO -> "Quiapo"
        BookletId.CEBU -> "Cebu"
        else -> null
    }
    val title = if (place == null) item.title else item.title.substringAfter(" · ")
    val caption = if (place != null) words("A family devotion at home", "Debosyon ng pamilya sa tahanan") else null
    FamilyOutline(place ?: words("Shrine devotions", "Mga debosyon"), title, caption,
        spec, sections, change, back, contents, select, begin) { cover ->
        when (spec.id) {
            BookletId.FIRST_SATURDAY -> Artwork(R.drawable.annunciation, cover, alignment = BiasAlignment(0f, -.4f))
            BookletId.BACLARAN -> ShrinePrint(ShrineCover.BLUE, cover)
            else -> ShrinePrint(ShrineCover.SUNSET, cover)
        }
    }
}
