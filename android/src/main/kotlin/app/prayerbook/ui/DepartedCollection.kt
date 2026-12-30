package app.prayerbook.ui

import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.model.SavedBooklet
import app.prayerbook.model.Shelf
import app.prayerbook.model.departedSpec
import prayerbook.core.BookletId
import prayerbook.core.DepartedBooklets

@Composable
internal fun DepartedCollection(
    actions: Actions,
    shelf: Shelf,
    stars: Set<String>,
    places: List<SavedBooklet>,
    open: (BookletId) -> Unit,
    openItem: (Item) -> Unit,
) {
    val (_, series, rows) = remember(shelf) { shelf.sections(null) }
    // A Studio edition can omit or reorder entries. Only take over the four known
    // text entries. Keep the album's own rows for recordings, links and additions.
    val (known, extras) = remember(rows) { rows.partition { it.departedSpec() != null } }
    val family = remember(known) { known.associateBy { it.departedSpec()?.id } }
    val wake = family[BookletId.WAKE]
    val milestones = listOfNotNull(family[BookletId.FORTIETH_DAY], family[BookletId.ANNIVERSARY])
    val language = LocalLanguage.current
    val colors = MaterialTheme.colorScheme
    BookletCollection(actions, words("For the departed", "Para sa mga yumao"), places, cover = {
        BookletCover("Undas", words("At the graveside", "Sa puntod"), UndasInk,
            open = { open(BookletId.UNDAS) }) { GravesidePrint(it) }
    }) {
        item {
            Section(words("Prayers of remembrance", "Mga dasal ng paggunita"))
        }
        item {
            Line(DepartedBooklets.title(BookletId.ROSARY, language), words("Five decades", "Limang dekada"),
                leading = { BookletSeal(R.drawable.ic_devotion, colors.primaryContainer, colors.onPrimaryContainer) },
                segment = segmentShape(0, 3), verticalPadding = Space.gap) { open(BookletId.ROSARY) }
        }
        item {
            Line(DepartedBooklets.title(BookletId.LITANY, language), words("Ten invocations", "Sampung pagsamo"),
                leading = { BookletSeal(R.drawable.ic_book_open, colors.tertiaryContainer, colors.onTertiaryContainer) },
                segment = segmentShape(1, 3), verticalPadding = Space.gap) { open(BookletId.LITANY) }
        }
        item {
            Line(DepartedBooklets.title(BookletId.REST, language),
                leading = { BookletSeal(R.drawable.ic_departed, colors.secondaryContainer, colors.onSecondaryContainer) },
                segment = segmentShape(2, 3), verticalPadding = Space.gap) { open(BookletId.REST) }
            Section(words("With the family", "Kasama ang pamilya"))
        }
        val offset = if (wake == null) 0 else 1
        val count = offset + series.size + milestones.size + 1
        if (wake != null) item(key = wake.id) {
            FamilyLine(actions, wake, stars, 0, count) { openItem(wake) }
        }
        itemsIndexed(series, key = { _, group -> "series-${group.name}" }) { index, group ->
            SeriesLink(actions, shelf, group, index + offset, count)
        }
        itemsIndexed(milestones, key = { _, item -> item.id }) { index, item ->
            FamilyLine(actions, item, stars, index + series.size + offset, count) { openItem(item) }
        }
        item {
            Line(DepartedBooklets.title(BookletId.MEMORIAL, language),
                words("For later anniversaries", "Sa mga susunod na taon"),
                leading = { BookletSeal(R.drawable.ic_heart, colors.primaryContainer, colors.onPrimaryContainer) },
                segment = segmentShape(count - 1, count), verticalPadding = Space.gap) { open(BookletId.MEMORIAL) }
        }
        if (extras.isNotEmpty()) item { Section(words("More prayers", "Iba pang dasal")) }
        itemsIndexed(extras, key = { _, item -> item.id }) { index, item ->
            ItemLine(actions, item, stars, segment = segmentShape(index, extras.size)) { openItem(item) }
        }
    }
}

@Composable
private fun FamilyLine(
    actions: Actions, item: Item, stars: Set<String>, index: Int, count: Int, open: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val detail = if (item.departedSpec()?.id == BookletId.ANNIVERSARY)
        words("Babang-luksa", "Isang taon mula sa pagpanaw") else null
    Line(item.title, detail, leading = {
        when (item.departedSpec()?.id) {
            BookletId.WAKE -> BookletSeal(R.drawable.ic_moon, colors.secondaryContainer, colors.onSecondaryContainer)
            BookletId.FORTIETH_DAY -> BookletSeal(R.drawable.ic_sun, colors.tertiaryContainer, colors.onTertiaryContainer)
            else -> BookletSeal(R.drawable.ic_family, colors.primaryContainer, colors.onPrimaryContainer)
        }
    }, trailing = { Favorite(item, stars, actions.model) },
        segment = segmentShape(index, count), verticalPadding = Space.gap, action = open)
}
