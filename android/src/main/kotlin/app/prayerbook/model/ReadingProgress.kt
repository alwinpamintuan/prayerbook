package app.prayerbook.model

import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.core.content.edit
import app.prayerbook.data.Checkpoint
import prayerbook.core.Language

/** Preserve 0.1 bookmarks, which index one exact edition. Days and stations follow the devotion across languages. */
internal class ReadingProgress(private val store: SharedPreferences) {
    var latest by mutableStateOf(store.getString("latest", null))
        private set
    var prayed by mutableStateOf(store.getStringSet("days", null).orEmpty().toSet())
        private set
    var station by mutableIntStateOf(store.getInt("station", 0))
        private set
    /** Older releases saved a revision only on the latest reading. Never carry its
     * number into a different Studio edition, even if that station still exists. */
    fun stationIn(items: List<Item>): Int {
        if (station == 0) return 0
        val current = items.find { it.part == Series.STATIONS.part(station) } ?: return 0
        val saved = checkpoint()?.takeIf { it.id.startsWith(Series.STATIONS.prefix) }
        if (saved != null && saved.id != current.id) return 0
        val revision = saved?.revision ?: store.getInt("stationRevision", 1)
        return if (current.revision == revision) station else 0
    }

    // Format 3 validates matching step boundaries across both languages.
    // Keep historical prayer bookmarks and audio checkpoints edition-specific.
    private val Item.marker get() = if (hasGuidePages) "$id|steps|$revision" else "$id|$language|$revision"
    fun index(item: Item) = if (item.guide?.privateReading == true) 0 else store.getInt(item.marker, 0)
    fun started(item: Item) = item.guide?.privateReading != true && store.contains(item.marker)

    /** Today must have a real place in this edition. Only the shared journeys are language independent. */
    fun canResume(item: Item): Boolean = when {
        item.guide?.privateReading == true -> false
        item.part?.series == Series.STATIONS -> stationIn(listOf(item)) != 0
        item.canPrayMercyJourney -> mercyIndex(item) != null
        else -> started(item)
    }

    /** Resuming an earlier bookmark makes it the choice for a language switch, even
     * if the reader leaves before advancing. Opening a new prayer creates no progress. */
    fun onOpen(item: Item) {
        if (item.guide?.privateReading == true) return
        when {
            item.part?.series == Series.STATIONS -> mark(item, 0)
            item.canPrayMercyJourney -> mercyIndex(item)?.let { markMercy(item, it) }
            item.marker != latest && started(item) -> mark(item, index(item))
        }
    }

    // Both editions link to the same built-in Chaplet. Its position belongs to the
    // novena day, independently of the standalone Chaplet's two language bookmarks.
    private val Part.mercyMarker get() = "linked-chaplet/$key"

    fun mercyIndex(item: Item): Int? {
        if (!item.canPrayMercyJourney) return null
        return store.getInt(requireNotNull(item.part).mercyMarker, -1).takeIf { it >= 0 }
    }

    fun markMercy(item: Item, index: Int) {
        require(item.canPrayMercyJourney && index >= 0)
        val day = requireNotNull(item.part)
        // Keep the original petition edition available through Today after a Studio revision.
        latest = "${item.id}|mercy|${item.revision}"
        store.edit {
            putInt(day.mercyMarker, index)
            putString("latest", latest)
        }
    }

    /** One explicit completion. A second tap must never remove an existing check. */
    fun finishMercy(item: Item) {
        require(item.canPrayMercyJourney)
        val day = requireNotNull(item.part)
        saveDays(prayed + day.key, clearMercy = day)
    }

    fun toggle(day: Part) {
        require(day.series != Series.STATIONS)
        saveDays(if (day.key in prayed) prayed - day.key else prayed + day.key,
            clearMercy = day.takeIf { it.series == Series.MERCY })
    }

    fun restart(series: Series) {
        // A published revision might have fewer days. Clear the entire series, including retired days.
        saveDays(prayed.filterNot { it.substringBeforeLast('/') == series.name }.toSet(),
            restartMercy = series == Series.MERCY)
    }

    private fun saveDays(days: Set<String>, clearMercy: Part? = null, restartMercy: Boolean = false) {
        prayed = days
        store.edit {
            putStringSet("days", days)
            if (clearMercy != null) remove(clearMercy.mercyMarker)
            if (restartMercy) {
                for (n in 1..Series.MERCY.length) remove(Series.MERCY.part(n).mercyMarker)
            }
            val linked = latest?.takeIf { "|mercy|" in it }?.substringBefore('|')?.let { Part.of(it) }
            if (linked != null && (restartMercy || linked == clearMercy)) {
                latest = null
                remove("latest")
            }
        }
    }

    fun mark(item: Item, index: Int?) {
        // A private page never displaces an earlier bookmark, even when the reader finishes it.
        if (item.guide?.privateReading == true) return
        val stop = item.part?.takeIf { it.series == Series.STATIONS }
        store.edit {
            if (stop != null) {
                station = if (index == null) 0 else stop.number
                putInt("station", station)
                putInt("stationRevision", item.revision)
            }
            if (index == null) {
                remove(item.marker)
                if (latest == item.marker || (stop != null && latest?.startsWith(Series.STATIONS.prefix) == true))
                    latest = null
            } else {
                if (stop == null) putInt(item.marker, index)
                latest = item.marker
            }
            putString("latest", latest)
        }
    }

    fun checkpoint(preferred: Language = Language.EN): Checkpoint? {
        val parts = latest?.split('|') ?: return null
        if (parts.size != 3) return null
        val lang = if (parts[1] == "steps" || parts[1] == "mercy") preferred
            else Language.entries.firstOrNull { it.name == parts[1] } ?: return null
        return Checkpoint(parts[0], lang, parts[2].toIntOrNull() ?: return null, 0)
    }
}
