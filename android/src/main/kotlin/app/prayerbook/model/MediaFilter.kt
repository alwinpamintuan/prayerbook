package app.prayerbook.model

import app.prayerbook.data.PersonalItem

internal enum class MediaFilter(val en: String, val fil: String) {
    ALL("All", "Lahat"), AUDIO("Audio", "Audio"), VIDEO("Video", "Bidyo"), LINKS("Links", "Mga link");

    fun matches(item: PersonalItem): Boolean = when (this) {
        ALL -> true
        AUDIO -> item.media != null && !item.video
        VIDEO -> item.media != null && item.video
        LINKS -> item.youtube != null
    }
}
