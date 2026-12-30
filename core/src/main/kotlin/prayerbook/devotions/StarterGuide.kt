package prayerbook.devotions

import prayerbook.pack.Guide
import prayerbook.pack.Occasion
import prayerbook.pack.Occasion.*
import prayerbook.pack.Rhythm

/** Defaults for pre-guide editions only. An explicit Guide, even one with no tags, wins. */
fun starterGuide(albumId: String, entryId: String): Guide? {
    fun tags(vararg occasions: Occasion, rhythm: Rhythm? = null) = Guide(occasions.toList(), rhythm)
    return when (albumId) {
        "ROSARY" -> tags(DEVOTIONS, PEACE)
        "FAMILIAR" -> when (entryId) {
            "contrition" -> tags(FORGIVENESS)
            "guardian-angel" -> tags(PROTECTION)
            "glory" -> tags(GRATITUDE)
            "our-father" -> tags(FAMILY, FORGIVENESS)
            "hail-mary" -> tags(PROTECTION, PEACE)
            "creed", "sign" -> tags(CHURCH)
            else -> null
        }
        "MERCY" -> if (entryId == "chaplet") tags(HEALING, PEACE, FORGIVENESS)
            else tags(DEVOTIONS, FORGIVENESS)
        "prayerbook.everyday" -> when (entryId) {
            "morning-offering" -> tags(WORK, DECISIONS)
            "before-meals", "after-meals" -> tags(GRATITUDE, FAMILY, CELEBRATIONS)
            "night-prayer" -> tags(PEACE)
            "examination-of-conscience" -> tags(FORGIVENESS).copy(privateReading = true)
            "angelus" -> tags(DEVOTIONS)
            else -> null
        }
        "prayerbook.marian" -> when (entryId) {
            "magnificat", "regina-caeli" -> tags(GRATITUDE, DEVOTIONS)
            "hail-holy-queen", "memorare" -> tags(PEACE, PROTECTION)
            else -> null
        }
        "prayerbook.filipino" -> when {
            entryId == "santo-nino" -> tags(FAMILY, DEVOTIONS)
            entryId == "jesus-nazareno" -> tags(HEALING, DEVOTIONS)
            entryId == "perpetual-help" -> tags(PROTECTION, DECISIONS, DEVOTIONS)
            entryId.startsWith("simbang-gabi-") -> tags(CELEBRATIONS)
            else -> null
        }
        "prayerbook.healing" -> when (entryId) {
            "sick", "caregiver" -> tags(HEALING)
            "anxious" -> tags(PEACE, DECISIONS)
            "departed" -> tags(DEPARTED)
            else -> null
        }
        "prayerbook.family" -> when (entryId) {
            "children" -> tags(FAMILY, PROTECTION)
            "marriage" -> tags(FAMILY, CELEBRATIONS)
            "travel", "michael" -> tags(PROTECTION)
            else -> null
        }
        "prayerbook.novenas" -> when {
            entryId.startsWith("joseph-") -> tags(WORK, FAMILY, DECISIONS)
            entryId.startsWith("jude-") -> tags(PEACE, HEALING)
            entryId.startsWith("mercy-") -> tags(FORGIVENESS, DEVOTIONS,
                rhythm = if (entryId == "mercy-1") Rhythm.GOOD_FRIDAY else null)
            else -> null
        }
        "prayerbook.litanies", "prayerbook.stations" -> tags(DEVOTIONS)
        "prayerbook.seasons" -> when (entryId) {
            "lent" -> tags(FORGIVENESS)
            "holy-week" -> tags(DEVOTIONS, rhythm = Rhythm.HOLY_WEEK)
            "easter", "christmas" -> tags(CELEBRATIONS, GRATITUDE)
            else -> tags(CELEBRATIONS)
        }
        else -> null
    }
}
