package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.Item
import app.prayerbook.model.SavedBooklet
import app.prayerbook.model.Shelf
import app.prayerbook.model.part
import prayerbook.core.BookletId

private val captionPaper = Color(0xFFFFF9EE)
private val arrowPaper = Color(0xFFFFF0BF)

@Composable
internal fun BookletCollection(
    actions: Actions, title: String, places: List<SavedBooklet>,
    cover: @Composable () -> Unit, groups: LazyListScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header("", actions.model::back) { SearchButton(actions, tonal = false) }
        LazyColumn(contentPadding = PaddingValues(top = Space.small, bottom = Space.section)) {
            item {
                Text(title, style = pageHeading,
                    modifier = Modifier.padding(horizontal = Space.edge).padding(bottom = Space.row)
                        .semantics { heading() })
                if (places.isNotEmpty()) {
                    SavedBooklets(actions, places)
                    Spacer(Modifier.height(Space.gap))
                }
                cover()
            }
            groups()
        }
    }
}

@Composable
internal fun BookletSeal(icon: Int, background: Color, ink: Color) {
    Box(Modifier.size(46.dp).background(background, Emblems.rosette), contentAlignment = Alignment.Center) {
        Symbol(icon, 24.dp, ink)
    }
}

/** Studio additions keep their series navigation, recordings and favorite controls. */
internal fun LazyListScope.bookletExtras(actions: Actions, shelf: Shelf, extras: List<Item>, stars: Set<String>) {
    if (extras.isEmpty()) return
    val series = extras.mapNotNull { it.part?.series }.distinctBy { it.name }
    val singles = extras.filter { it.part == null }
    val count = series.size + singles.size
    item { Section(words("More prayers", "Iba pang dasal")) }
    itemsIndexed(series, key = { _, group -> "series-${group.name}" }) { index, group ->
        SeriesLink(actions, shelf, group, index, count)
    }
    itemsIndexed(singles, key = { _, item -> item.id }) { index, entry ->
        ItemLine(actions, entry, stars, segment = segmentShape(index + series.size, count))
    }
}

/** Preserve the printed order, leaving out prayers missing from an installed edition. */
internal fun LazyListScope.bookletGroup(
    en: String, fil: String, rows: Map<BookletId, Item>, vararg ids: BookletId,
    line: @Composable (id: BookletId, index: Int, count: Int) -> Unit,
) {
    val visible = ids.filter { it in rows }
    if (visible.isEmpty()) return
    item { Section(words(en, fil)) }
    itemsIndexed(visible, key = { _, id -> id.name }) { index, id -> line(id, index, visible.size) }
}

@Composable
internal fun BookletLine(
    title: String, detail: String?, icon: Int, tone: BookletTone, index: Int, count: Int, open: () -> Unit,
) {
    Line(title, detail, leading = { BookletSeal(icon, tone.paper, tone.ink) },
        segment = segmentShape(index, count), action = open)
}

/** The opening and closing prayers frame the Stations without taking a number. */
@Composable
internal fun BookletBadge(number: Int) {
    val colors = MaterialTheme.colorScheme
    if (number == 0) {
        BookletSeal(R.drawable.ic_cross, colors.primaryContainer, colors.onPrimaryContainer)
    } else {
        Box(Modifier.size(36.dp).background(colors.surface, CircleShape), Alignment.Center) {
            Text(number.toString(), style = Type.counter, color = colors.primary)
        }
    }
}

@Composable
internal fun BookletIllustration(dense: Boolean = false, art: @Composable (Modifier) -> Unit) {
    if (enlargedText) return
    val height = when {
        dense && (compactRows || shortPrayerWindow) -> 122f
        compactRows || shortPrayerWindow -> 152f
        else -> 163f
    }
    art(Modifier.widthIn(max = 480.dp).fillMaxWidth().aspectRatio(372f / height).clip(Space.large))
    Spacer(Modifier.height(if (shortPrayerWindow) Space.gap else Space.row))
}

@Composable
internal fun BookletOutline(
    header: String, title: String, caption: String?,
    back: () -> Unit, contents: () -> Unit, begin: () -> Unit,
    art: @Composable (Modifier) -> Unit, dense: Boolean = false, options: @Composable () -> Unit = {},
    order: LazyListScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(header, back) {
            RoundAction(R.drawable.ic_list, words("Order of prayer", "Pagkakasunod ng dasal"), tonal = false, action = contents)
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = Space.small, bottom = Space.gap)) {
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    BookletIllustration(dense, art)
                    BookletCoverTitle(title)
                    if (caption != null) {
                        Spacer(Modifier.height(Space.small))
                        PageCaption(caption)
                    }
                    options()
                }
                Section(words("Order of prayer", "Pagkakasunod ng dasal"))
            }
            order()
        }
        Spacer(Modifier.height(Space.small))
        ReaderActions(words("Begin praying", "Simulang magdasal"), more = null, advance = begin)
    }
}

@Composable
internal fun BookletCover(
    title: String, detail: String, ink: Color, detailAbove: Boolean = false,
    open: () -> Unit, actionLabel: String? = null, artwork: @Composable (Modifier) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge).press(open).clip(Space.large)
        .background(ink)) {
        artwork(Modifier.fillMaxWidth().aspectRatio(372f / 185f).clipToBounds())
        Row(Modifier.fillMaxWidth().padding(horizontal = if (detailAbove) Space.row else Space.edge)
            .padding(top = if (detailAbove) Space.gap else Space.small, bottom = if (detailAbove) Space.row else Space.edge),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = Space.small)) {
                val titleStyle = Type.compactHero.copy(lineBreak = LineBreak.Heading)
                if (detailAbove) {
                    Text(detail, style = Type.label, color = arrowPaper)
                    Spacer(Modifier.height(Space.hair))
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val measure = rememberTextMeasurer()
                        val smaller = Type.smallHero.copy(lineBreak = LineBreak.Heading)
                        val wraps = measure.measure(title, titleStyle, constraints = constraints).lineCount > 1
                        val useSmall = wraps && measure.measure(title, smaller, constraints = constraints).lineCount == 1
                        Text(title, style = if (useSmall) smaller else titleStyle, color = captionPaper)
                    }
                    if (actionLabel != null) {
                        Text(actionLabel, Modifier.padding(top = Space.hair), style = Type.action, color = arrowPaper)
                    }
                } else {
                    Text(title, style = titleStyle, color = captionPaper)
                    Text(detail, style = Type.label, color = captionPaper)
                }
            }
            if (!detailAbove || !enlargedText) Box(Modifier.size(46.dp).background(arrowPaper, CircleShape), contentAlignment = Alignment.Center) {
                Symbol(R.drawable.ic_arrow_right, 26.dp, ink)
            }
        }
    }
}
