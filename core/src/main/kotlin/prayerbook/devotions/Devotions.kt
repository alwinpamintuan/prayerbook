package prayerbook.devotions

import prayerbook.pack.Album
import prayerbook.pack.Credit
import prayerbook.pack.Entry
import prayerbook.pack.Guide
import prayerbook.pack.checkContent
import prayerbook.pack.creditKeys

/** The shipped text editions are also the starting documents for Studio. */
object Devotions {
    val albums: List<Album> by lazy {
        listOf(
            everyday(), marian(), filipino(), novenas(), litanies(), stations(),
            healing(), family(), seasons(),
            departed(), eucharist(), confession(), shrines(), occasions()
        ).onEach { it.checkContent() }
    }

    fun original(id: String): Album? = albums.find { it.id == id }
}

internal fun devotionalAlbum(
    slug: String,
    en: String,
    fil: String,
    entries: List<Entry>,
    attribution: String = "",
): Album {
    val album = Album("prayerbook.$slug", 1, en, fil, entries = entries)
    val credit = Credit(source = "Prayerbook family review edition · $en", attribution = attribution, usage = "family")
    return album.copy(credits = album.creditKeys().associateWith { credit })
}

internal fun reading(id: String, en: String, fil: String, textEn: String, textFil: String, guide: Guide? = null) =
    Entry(id, en, fil, textEn.trimIndent().trim(), textFil.trimIndent().trim(), guide = guide)
