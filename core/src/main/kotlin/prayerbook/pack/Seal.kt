package prayerbook.pack

/** File-format keys are stable and independent of translations and UI enumeration order. */
enum class Seal(val key: String, val label: String, val sinceFormat: Int = 2) {
    ROSARY("rosary", "Rosary"),
    MERCY("mercy", "Merciful heart"),
    FAMILIAR("familiar", "Prayer book"),
    EVERYDAY("everyday", "Sunrise"),
    MARIAN("marian", "Lily"),
    FILIPINO("filipino", "Parol"),
    NOVENAS("novenas", "Nine days"),
    LITANIES("litanies", "Candle"),
    STATIONS("stations", "Cross"),
    HEALING("healing", "Olive branch"),
    FAMILY("family", "Home"),
    SEASONS("seasons", "Wreath"),
    DEPARTED("departed", "Vigil light", 3),
    EUCHARIST("eucharist", "Chalice", 3),
    CONFESSION("confession", "Dove", 3),
    SHRINES("shrines", "Basilica", 3),
    OCCASIONS("occasions", "Bouquet", 3);

    companion object {
        // Avoid changing the appearance of old automatic albums when the set grows.
        private val automatic = listOf(FAMILIAR, LITANIES, EVERYDAY, SEASONS, STATIONS, FILIPINO, HEALING, MARIAN)
        fun resolve(albumId: String, selected: String? = null): Seal {
            entries.firstOrNull { it.key == selected }?.let { return it }
            return when (albumId) {
                "ROSARY" -> ROSARY
                "MERCY" -> MERCY
                "FAMILIAR" -> FAMILIAR
                else -> entries.find { albumId == "prayerbook.${it.key}" }
                    ?: automatic[Math.floorMod(albumId.hashCode(), automatic.size)]
            }
        }
    }
}
