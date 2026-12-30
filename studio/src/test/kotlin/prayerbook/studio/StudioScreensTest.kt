package prayerbook.studio

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.renderComposeScene
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.junit.Test
import prayerbook.devotions.Devotions
import prayerbook.pack.Album
import prayerbook.pack.Entry
import prayerbook.pack.Guide
import prayerbook.pack.Occasion
import prayerbook.pack.Packs
import prayerbook.pack.ReadingLayout
import prayerbook.pack.Rhythm
import prayerbook.pack.Seal
import prayerbook.pack.SeriesDay
import java.io.File
import kotlin.test.assertTrue

class StudioScreensTest {
    @OptIn(ExperimentalComposeUiApi::class)
    @Test fun renderBilingualEditor() {
        val output = File("build/reports/screens").apply { mkdirs() }
        val scope = CoroutineScope(Dispatchers.Default)
        try {
            val state = StudioState(output, scope)
            val album = Album("family.evening", 3, "Evening Prayers", "Mga Panalangin sa Gabi",
                entries = listOf(
                    Entry("evening", "Evening Prayer", "Panalangin sa Gabi",
                        "Thank you for the quiet of this evening.", "Salamat sa katahimikan ng gabing ito."),
                    Entry("reflection", "A Moment of Peace", "Sandali ng Katahimikan",
                        textEn = "A moment of quiet.", textFil = "Isang sandali ng katahimikan.")
                ))
            val previous = album.copy(version = 2, entries = album.entries.take(1))
            val examples = File("build/reports/examples")
            fun example(value: Album): Published {
                val file = File(examples, value.id + "-" + value.version + ".prayerbook")
                Draft(value).export(file, overwrite = true)
                return Published(Packs.inspect(file.inputStream()), file)
            }
            val daily = Guide(listOf(Occasion.FAMILY, Occasion.GRATITUDE), Rhythm.DAILY)
            val current = album.copy(entries = listOf(album.entries.first().copy(guide = daily), album.entries.last()))
            state.load(Draft(example(current).album), true)
            state.releases = listOf(example(previous))
            state.filipino = true
            fun render(name: String, content: @Composable () -> Unit = { Studio(state) }) {
                val image = renderComposeScene(1160, 800) { content() }
                try {
                    val bytes = image.encodeToData()!!.bytes
                    assertTrue(bytes.size > 10_000)
                    File(output, name + ".png").writeBytes(bytes)
                } finally { image.close() }
            }
            for (page in Section.entries) {
                state.section = page
                state.filipino = false
                render(page.name + "English")
                state.filipino = true
                render(page.name)
            }
            val first = current.entries.first()
            val responses = first.copy(
                textEn = "Let us pray for our family.\nLord, hear us.",
                textFil = "Ipagdasal natin ang ating pamilya.\nPanginoon, dinggin Mo kami.",
                guide = daily.copy(layout = ReadingLayout.RESPONSES,
                    day = SeriesDay("together", "Together", "Sama-sama", 1, 3)))
            fun panel(name: String, item: Entry, filipino: Boolean) = render(name) {
                MaterialTheme(colorScheme = colors) {
                    Surface(color = Ground) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            GuidePanel(item, current, filipino, dismiss = {}, save = {})
                        }
                    }
                }
            }
            panel("Occasions", first, false)
            panel("OccasionsFilipino", first, true)
            panel("SeriesFilipino", responses, true)
            state.load(Draft(current.copy(entries = listOf(responses))), true)
            state.section = Section.Preview
            render("ResponsePreview")
            state.load(Draft(album.copy(seal = Seal.ROSARY.key)), true)
            render("ChosenSymbol")
            state.browsingStarters = true
            state.filipino = false
            render("Starters")
            state.filipino = true
            val starter = Devotions.albums.first()
            state.releases = listOf(example(starter.copy(version = starter.version + 1)))
            render("StartersFilipino")
            state.load(Draft(Devotions.albums.last()), true)
            state.browsingStarters = true
            render("NewestStarter")
        } finally { scope.cancel() }
    }
}
