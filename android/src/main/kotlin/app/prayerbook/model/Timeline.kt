package app.prayerbook.model

object Timeline {
    fun valid(times: List<Long>, phrases: Int) = times.size == phrases + 1 &&
        times.first() == 0L && times.zipWithNext().all { (a, b) -> b > a }

    /** Inclusive start. The built-in table has a final duration sentinel. */
    fun index(times: List<Long>, positionMs: Long): Int {
        val index = times.binarySearch(positionMs)
        return if (index >= 0) index else -index - 2
    }
}

fun clockText(ms: Long): String {
    val seconds = ms.coerceAtLeast(0) / 1000
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
