package app.prayerbook.ui

import androidx.test.platform.app.InstrumentationRegistry
import app.prayerbook.model.Catalog
import app.prayerbook.model.Collection
import app.prayerbook.model.ReadingProgress
import app.prayerbook.model.readingPages
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test
import prayerbook.core.Language

class SavedRosaryTest {
    @Test fun previewingAnotherMysteryPreservesBothPlacesAndTodaysChoice() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "rosary-preview-" + UUID.randomUUID()
        try {
            val reading = ReadingProgress(context.getSharedPreferences(name, 0))
            for (language in Language.entries) {
                val (other, current, fresh) = Catalog(context.assets).load(language).getValue(Collection.ROSARY)
                val bead = other.readingPages().indexOfFirst { it.first().decade == 3 && it.first().bead == 4 }
                reading.mark(other, bead)
                reading.mark(current, 10)
                assertNull(reading.savedRosaryPlace(fresh))
                assertEquals(other.placeLabel(bead), reading.savedRosaryPlace(other))
                assertEquals(current.id, reading.checkpoint(language)?.id)
                assertEquals(10, reading.index(current))
                assertEquals(bead, reading.index(other))
            }
        } finally {
            context.deleteSharedPreferences(name)
        }
    }
}
