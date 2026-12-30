package app.prayerbook.model

import app.prayerbook.R
import prayerbook.core.Language
import prayerbook.devotions.Devotions
import prayerbook.pack.Album
import prayerbook.pack.InstalledAlbum
import prayerbook.pack.Packs
import prayerbook.pack.Seal
import java.io.File

data class Shelf(
    val id: String, val title: String, val art: Int, val items: List<Item>,
    val cover: File? = null, val seal: Seal = Seal.resolve(id)
)

/** Only borrow the built-in recording. An imported album may reuse the title. */
internal fun List<Shelf>.hailMaryRecording(language: Language) =
    firstOrNull { it.id == Collection.FAMILIAR.name }?.items
        ?.firstOrNull { it.id == "hail-mary" && it.language == language && it.guided }

private val paintings = mapOf(
    "prayerbook.everyday" to R.drawable.everyday,
    "prayerbook.marian" to R.drawable.marian,
    "prayerbook.filipino" to R.drawable.filipino,
    "prayerbook.novenas" to R.drawable.novenas,
    "prayerbook.litanies" to R.drawable.litanies,
    "prayerbook.stations" to R.drawable.stations,
    "prayerbook.healing" to R.drawable.healing,
    "prayerbook.family" to R.drawable.family,
    "prayerbook.departed" to R.drawable.print_departed,
    "prayerbook.eucharist" to R.drawable.print_eucharist,
    "prayerbook.confession" to R.drawable.print_confession,
    "prayerbook.shrines" to R.drawable.print_shrines,
    "prayerbook.occasions" to R.drawable.print_occasions,
    "prayerbook.seasons" to R.drawable.seasons
)

internal val Album.artwork: Int get() = paintings[id] ?: R.drawable.book

// Studio 0.2 could already publish edition 2 before this same number shipped in 0.3.
// In that collision a family's edition owns its recordings, progress and favorites.
internal fun acceptsEdition(id: String, version: Int): Boolean {
    val bundled = Devotions.original(id) ?: return true
    return version > bundled.version || (id == "prayerbook.litanies" && version == 2)
}

internal fun readEdition(folder: File, id: String, revision: Int, language: Language): List<Item> {
    val original = Devotions.original(id)?.takeIf { it.version == revision }
    val directory = File(folder, "$id/$revision")
    if (original != null && (!acceptsEdition(id, revision) || !directory.isDirectory))
        return original.items(language)
    return runCatching {
        val installed = Packs.read(directory)
        installed.album.items(language, installed.directory)
    }.getOrElse { original?.items(language).orEmpty() }
}

/** The original edition is immutable. An installed update takes its slot without reordering the library. */
internal fun projectShelves(
    language: Language, originals: Map<Collection, List<Item>>, packs: List<InstalledAlbum>
): List<Shelf> {
    val available = packs.associateBy { it.album.id }.toMutableMap()
    fun Album.shelf(directory: File? = null): Shelf {
        val items = items(language, directory)
        return Shelf(id, language.pick(titleEn, titleFil), artwork, items, items.firstOrNull()?.cover,
            Seal.resolve(id, seal))
    }
    val starters = Devotions.albums.map { album ->
        val update = available.remove(album.id)
        if (update != null && acceptsEdition(album.id, update.album.version)) update.album.shelf(update.directory)
        else album.shelf()
    }
    val mercyDays = starters.first { it.id == "prayerbook.novenas" }.items
        .filter { it.part?.series == Series.MERCY }.associateBy { it.favoriteKey }
    val primary = originals.map { (key, items) ->
        val rows = if (key == Collection.MERCY) items.map { mercyDays[it.id] ?: it } else items
        Shelf(key.name, key.title(language), key.artwork, rows)
    }
    return primary + starters + available.values.map { it.album.shelf(it.directory) }
}
