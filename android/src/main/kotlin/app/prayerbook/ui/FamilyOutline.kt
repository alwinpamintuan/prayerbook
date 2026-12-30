package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.prayerbook.design.*
import prayerbook.core.BookletKind
import prayerbook.core.BookletSection
import prayerbook.core.BookletSpec
import prayerbook.core.outlineTitle
import prayerbook.core.responseCountLabel

/** The Rosary row behaves like every other section. The order sheet offers individual decades. */
@Composable
internal fun FamilyOutline(
    header: String, title: String, caption: String?,
    spec: BookletSpec, sections: List<BookletSection>, change: (BookletSpec) -> Unit,
    back: () -> Unit, contents: () -> Unit, select: (BookletSection) -> Unit, begin: () -> Unit,
    art: @Composable (Modifier) -> Unit,
) {
    BookletOutline(header, title, caption, back, contents, begin, art, options = {
        if (sections.any { it.kind == BookletKind.ROSARY }) {
            FlowRow(Modifier.fillMaxWidth().padding(top = Space.small),
                horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(Space.hair)) {
                MysteryButton(spec, change)
                TextButton(onClick = contents, modifier = Modifier.heightIn(min = Space.touch)) {
                    Text(words("Choose a decade", "Pumili ng dekada"), style = Type.action)
                }
            }
        }
    }) {
        itemsIndexed(sections, key = { _, part -> part.id }) { index, part ->
            val language = LocalLanguage.current
            val rosary = part.kind == BookletKind.ROSARY
            val name = if (rosary) words("Holy Rosary", "Santo Rosaryo") else part.outlineTitle(language)
            val detail = when {
                rosary -> words("Five decades", "Limang dekada")
                part.minutes > 0 -> "${part.minutes} min"
                name != part.title -> part.title
                else -> part.responseCountLabel(language) ?: part.subtitle
            }
            Line(if (enlargedText) "${index + 1}. $name" else name, detail,
                leading = { BookletBadge(index + 1) },
                verticalPadding = Space.hair, segment = segmentShape(index, sections.size)) {
                select(part)
            }
        }
    }
}
