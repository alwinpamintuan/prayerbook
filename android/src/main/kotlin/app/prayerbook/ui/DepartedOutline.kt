package app.prayerbook.ui

import androidx.compose.runtime.Composable
import app.prayerbook.design.*
import prayerbook.core.BookletId
import prayerbook.core.BookletSection
import prayerbook.core.BookletSpec
import prayerbook.core.DepartedBooklets

@Composable
internal fun DepartedOutline(
    spec: BookletSpec,
    sections: List<BookletSection>,
    change: (BookletSpec) -> Unit,
    back: () -> Unit,
    contents: () -> Unit,
    select: (BookletSection) -> Unit,
    begin: () -> Unit,
) {
    val caption = when (spec.id) {
        BookletId.WAKE -> words("Gathered with the family", "Kasama ang naulilang pamilya")
        BookletId.ANNIVERSARY -> words("One year after a death", "Isang taon mula sa pagpanaw")
        BookletId.MEMORIAL -> words("For the years that follow", "Para sa mga susunod na taon")
        else -> null
    }
    FamilyOutline(words("For the departed", "Para sa mga yumao"),
        DepartedBooklets.title(spec.id, LocalLanguage.current), caption,
        spec, sections, change, back, contents, select, begin) { cover ->
        if (spec.id == BookletId.WAKE || spec.id == BookletId.ROSARY) CandlePrint(cover)
        else GravesidePrint(cover)
    }
}
