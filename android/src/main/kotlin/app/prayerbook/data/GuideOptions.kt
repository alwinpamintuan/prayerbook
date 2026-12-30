package app.prayerbook.data

enum class GuideMode { SILENT, TOGETHER, LEAD }

/** Independent of the library player's speed and music preferences. */
data class GuideOptions(
    val mode: GuideMode = GuideMode.TOGETHER,
    val speed: Float = 0.9f,
    val responseSeconds: Int = 10,
    val gap: Int = 1,
    val between: Int = 2,
    val sound: Int = 0,
) {
    init {
        require(speed in speeds && responseSeconds in responseRange)
        require(gap in 0..2 && between in 0..2 && sound in 0..2)
    }

    val gapMillis get() = when (gap) { 0 -> 450L; 1 -> 1150L; else -> 2400L }
    val mysteryPauseMillis get() = when (between) { 0 -> 0L; 1 -> 5000L; else -> null }

    companion object {
        val speeds = listOf(0.8f, 0.9f, 1f, 1.1f, 1.2f)
        val responseRange = 4..45
    }
}
