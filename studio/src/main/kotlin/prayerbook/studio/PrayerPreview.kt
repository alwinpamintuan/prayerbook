package prayerbook.studio

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import prayerbook.core.Language
import prayerbook.core.Voice
import prayerbook.core.passageLayout
import prayerbook.pack.Presentation
import prayerbook.pack.Album
import prayerbook.pack.Entry
import prayerbook.pack.Guide
import prayerbook.pack.ReadingLayout
import prayerbook.pack.guideParagraphs

internal fun Guide.summary(filipino: Boolean): String = buildList {
    day?.let {
        add(if (filipino) "${it.titleFil} · Araw ${it.number} sa ${it.total}"
            else "${it.titleEn} · Day ${it.number} of ${it.total}")
    }
    if (layout != ReadingLayout.PLAIN) add(if (filipino) layout.fil else layout.en)
    if (presentation != Presentation.AUTOMATIC) add(if (filipino) presentation.fil else presentation.en)
    if (privateReading) add(if (filipino) "Pribado" else "Private")
    rhythm?.let { add(if (filipino) it.fil else it.en) }
    occasions.forEach { add(if (filipino) it.fil else it.en) }
}.joinToString("  ·  ")

/** Preview incomplete drafts too. A malformed pair stays visible so the author can correct it. */
@Composable internal fun PrayerPreview(entry: Entry, album: Album, filipino: Boolean) {
    val text = if (filipino) entry.textFil else entry.textEn
    val guide = album.guideFor(entry)
    guide?.summary(filipino)?.takeIf { it.isNotBlank() }?.let { Note(it, color = Gold) }
    if (text.isBlank()) return
    val layout = guide?.layout ?: ReadingLayout.PLAIN
    val projection = remember(entry, album.id, guide, filipino) {
        if (entry.mediaEn != null || entry.mediaFil != null || entry.youtube != null) null else
            passageLayout("pack/${album.id}/${entry.id}", if (filipino) Language.FIL else Language.EN, text, guide)
    }
    if (projection != null) {
        projection.pages.forEachIndexed { i, cues ->
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                if (projection.pages.size > 1) Note(if (filipino) "Pahina ${i + 1} / ${projection.pages.size}"
                    else "Page ${i + 1} / ${projection.pages.size}")
                if (cues.singleOrNull()?.id == "angelus-close") Note(cues.first().title)
                for (cue in cues) PrayerText(cue.text, response = cue.voice == Voice.RESPONSE)
            }
        }
        return
    }
    if (layout == ReadingLayout.PLAIN) {
        PrayerText(text)
        return
    }
    val paragraphs = remember(text) { guideParagraphs(text) }
    for ((idx, paragraph) in paragraphs.withIndex()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            if (layout == ReadingLayout.RESPONSES) {
                Note(if (filipino) "Namumuno" else "Leader")
                PrayerText(paragraph.substringBefore('\n'))
                Note(if (filipino) "Lahat" else "All")
                PrayerText(paragraph.substringAfter('\n', ""), response = true)
            } else {
                val page = if (filipino) "Pahina" else "Page"
                Note("$page ${idx + 1} / ${paragraphs.size}")
                PrayerText(paragraph)
            }
        }
    }
}

@Composable private fun PrayerText(value: String, response: Boolean = false) {
    Text(value, color = if (response) Gold else Warm, fontFamily = FontFamily.Serif,
        fontSize = 18.sp, lineHeight = 28.sp)
}
