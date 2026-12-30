package app.prayerbook.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.TextLayoutResult
import kotlin.math.roundToInt

internal data class ReaderLine(val top: Int, val bottom: Int, val keepUntil: Int? = null)

/** Break before a short response, including its speaker label. If the response itself
 * is taller than a viewport, fall back to ordinary line-by-line pagination. */
private fun List<ReaderLine>.splitReply(offset: Int, height: Int): ReaderLine? {
    val edge = offset + height
    return firstOrNull { line ->
        line.keepUntil != null && line.top > offset && line.top < edge &&
            line.keepUntil > edge && line.keepUntil - line.top <= height
    }?.takeIf { reply -> any { it.top >= offset && it.bottom <= reply.top } }
}

/** Repeat the last complete line unless the next unread line can start the final
 * page. In that case repeating context would strand the leader above the reply. */
internal fun List<ReaderLine>.nextLineOffset(
    offset: Int, height: Int, lastPageOffset: Int = Int.MAX_VALUE,
): Int? {
    splitReply(offset, height)?.let { return it.top }
    val edge = offset + height
    val context = indexOfLast { it.top > offset && it.bottom <= edge }
    if (context < 0) return firstOrNull { it.top > offset && it.top <= edge }?.top
    val repeat = this[context].top
    val unread = getOrNull(context + 1)?.top
    return if (unread != null && repeat < lastPageOffset && unread >= lastPageOffset) unread else repeat
}

internal fun List<ReaderLine>.visibleWindow(offset: Int, height: Int): ReaderLine {
    val edge = offset + height
    val top = firstOrNull { it.top < offset && offset < it.bottom }?.bottom ?: offset
    val reply = splitReply(offset, height)
    val bottom = if (reply != null) {
        // Exclude the top padding of a colored response panel as well as its label.
        lastOrNull { it.bottom > offset && it.bottom <= reply.top }?.bottom ?: reply.top
    } else firstOrNull { it.top < edge && edge < it.bottom }?.top ?: edge
    // On extremely short screens free scrolling must still expose oversized lines.
    return if (top < bottom) ReaderLine(top - offset, bottom - offset) else ReaderLine(0, height)
}

/** Offsets are relative to the scroll content, never the window. Recompute only
 * after a real layout change, even when paging at large font scales. */
internal class ReaderLines {
    private data class Paragraph(val lines: List<ReaderLine>, val keepThrough: Int?)

    var origin by mutableIntStateOf(0)
    private val positions = mutableStateMapOf<Int, Int>()
    private val paragraphs = mutableStateMapOf<Int, Paragraph>()

    fun place(id: Int, y: Int) { positions[id] = y }

    fun measure(id: Int, result: TextLayoutResult, keepThrough: Int? = null) {
        val lines = List(result.lineCount) {
            ReaderLine(result.getLineTop(it).roundToInt(), result.getLineBottom(it).roundToInt())
        }
        paragraphs[id] = Paragraph(lines, keepThrough)
    }

    val measured by derivedStateOf {
        paragraphs.flatMap { (id, paragraph) ->
            val y = origin + (positions[id] ?: return@flatMap emptyList())
            val end = paragraph.keepThrough?.let { last ->
                val bottom = paragraphs[last]?.lines?.lastOrNull()?.bottom ?: return@let null
                origin + (positions[last] ?: return@let null) + bottom
            }
            paragraph.lines.mapIndexed { i, line ->
                ReaderLine(y + line.top, y + line.bottom, if (i == 0) end else null)
            }
        }.sortedBy { it.top }
    }
}

internal fun Modifier.readerTextOrigin(lines: ReaderLines) = onPlaced {
    lines.origin = it.positionInParent().y.roundToInt()
}

internal fun Modifier.readerTextLine(lines: ReaderLines?, id: Int) = if (lines == null) this else onPlaced {
    lines.place(id, it.positionInParent().y.roundToInt())
}

/** Compute one clip per resting viewport. Drags and animations draw without line scans. */
internal fun Modifier.readerLineBounds(scroll: ScrollState, lines: ReaderLines, pinnedHeight: Int = 0) = drawWithCache {
    if (scroll.isScrollInProgress || scroll.maxValue == 0) {
        onDrawWithContent { drawContent() }
    } else {
        val visible = lines.measured.visibleWindow(scroll.value + pinnedHeight, size.height.roundToInt() - pinnedHeight)
        onDrawWithContent {
            clipRect(top = pinnedHeight + visible.top.toFloat(), bottom = pinnedHeight + visible.bottom.toFloat()) {
                this@onDrawWithContent.drawContent()
            }
        }
    }
}
