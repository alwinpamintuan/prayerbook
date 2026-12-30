package app.prayerbook.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import app.prayerbook.design.words
import app.prayerbook.model.*

/** A litany can be revised by Studio. Switch only when the installed pair has the same response structure. */
@Composable
internal fun LitanyLanguage(model: PrayerModel, source: Item, index: Int) {
    val target = rememberTranslations(model, source).find { it.id == source.id } ?: return
    val pair = remember(source, target, index) { matchingBookmark(source, target, index, null) } ?: return
    ReadingLanguage(source.language) { language ->
        val page = model.stack.lastOrNull() as? Page.Reader
        if (language == pair.target.language && page?.item == source) {
            model.stack[model.stack.lastIndex] = Page.Reader(pair.target, index)
            model.update(model.settings.value.copy(language = language))
        }
    }
}

@Composable
internal fun InvocationChoice(model: PrayerModel, item: Item, index: Int, count: Int, resume: (Int) -> Unit) {
    val page = model.stack.lastOrNull() as? Page.Reader ?: return
    if (page.item != item || page.invocation == null || !model.reading.started(item)) return
    val saved = model.reading.index(item)
    if (saved == index || saved !in 0 until count) return
    var accepted by remember(page) { mutableStateOf(false) }
    if (accepted) return
    val language = item.language
    AlertDialog(onDismissRequest = model::back,
        title = { Text(words("Where would you like to pray?", "Saan mo gustong magdasal?")) },
        text = { Text(item.title) },
        confirmButton = {
            TextButton(onClick = { accepted = true }) { Text(language.invocationLabel(index + 1, count)) }
        },
        dismissButton = {
            TextButton(onClick = { resume(saved) }) {
                Text(words("Resume", "Ituloy") + " · " + language.invocationLabel(saved + 1, count))
            }
        })
}
