package app.prayerbook.model

import app.prayerbook.data.PersonalItem
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Cue
import prayerbook.core.Language
import prayerbook.core.Voice

class ListeningPolicyTest {
    private val track = Item("hail-mary", "Hail Mary", Language.EN, "", 0, media = "asset:///test.m4a")
    private val text = listOf(Cue("a", "Lead", "Hail Mary", Voice.LEAD))

    @Test fun readableRecordingsNeverAutoplayFromARow() {
        for (lang in Language.entries) {
            val prayer = track.copy(language = lang, cues = text)
            assertFalse(prayer.opensMediaDirectly)
            assertFalse(prayer.copy(media = null).opensMediaDirectly)
            assertFalse(prayer.copy(id = "pack/test/song", video = true).opensMediaDirectly)
            assertFalse(prayer.copy(times = listOf(0L, 250L)).opensMediaDirectly)
        }
    }

    @Test fun mediaOnlyAndExternalRowsKeepTheirOriginalActions() {
        assertTrue(track.opensMediaDirectly)
        assertTrue(track.copy(video = true).opensMediaDirectly)
        assertTrue(track.copy(media = null, youtube = "https://youtu.be/abc12345678").opensMediaDirectly)
        assertFalse(track.copy(id = "novena-1").opensMediaDirectly)
    }

    @Test fun filtersKeepImportedMediaDistinctFromRemoteBookmarks() {
        val song = PersonalItem("a", "Song", media = "/import/one")
        val video = PersonalItem("v", "Video", media = "/import/two", video = true)
        val bookmark = PersonalItem("l", "Link", youtube = "https://youtu.be/abc12345678", video = true)
        val list = listOf(song, video, bookmark)
        assertEquals(list, list.filter(MediaFilter.ALL::matches))
        assertEquals(listOf(video), list.filter(MediaFilter.VIDEO::matches))
        assertEquals(listOf(song), list.filter(MediaFilter.AUDIO::matches))
        assertEquals(listOf(bookmark), list.filter(MediaFilter.LINKS::matches))
    }
}
