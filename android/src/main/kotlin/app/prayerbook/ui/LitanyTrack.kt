package app.prayerbook.ui

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * One coordinate system for the rows and their stationary highlight. Interpolate
 * between measured centers, so a wrapped response never leaves a gap or overlaps.
 */
internal class LitanyTrack(heights: IntArray, viewport: Int, target: Int, position: Float) {
    val height = maxOf(viewport, heights[target])
    private val pageLimit = viewport * .79f
    val fullPage = heights[target] > pageLimit
    // Leaving a scrollable page should never slide its clipped lines back across the viewport.
    private val center = position.coerceIn(0f, heights.lastIndex.toFloat()).let {
        if (fullPage || heights[it.toInt()] > pageLimit || heights[ceil(it).toInt()] > pageLimit)
            target.toFloat() else it
    }
    private val from = center.toInt()
    private val to = minOf(from + 1, heights.lastIndex)
    private val fraction = center - from

    val highlight = (heights[from] + (heights[to] - heights[from]) * fraction).roundToInt()
    val top = IntArray(heights.size)

    init {
        val travel = (heights[from] + heights[to]) * .5f * fraction
        top[from] = ((height - heights[from]) * .5f - travel).roundToInt()
        for (i in from - 1 downTo 0) top[i] = top[i + 1] - heights[i]
        for (i in from + 1..heights.lastIndex) top[i] = top[i - 1] + heights[i - 1]
    }

    fun scale(row: Int) = if (fullPage) 1f else 1f + .058f * (1f - abs(center - row)).coerceAtLeast(0f)
}
