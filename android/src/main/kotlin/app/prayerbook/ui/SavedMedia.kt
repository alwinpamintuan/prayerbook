package app.prayerbook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import app.prayerbook.R
import app.prayerbook.data.PersonalItem
import app.prayerbook.design.*
import app.prayerbook.model.*

internal const val MEDIA_PREVIEW_COUNT = 3

@Composable
internal fun SavedMedia(actions: Actions, items: List<PersonalItem>, stars: Set<String>) {
    var filter by rememberSaveable { mutableStateOf(MediaFilter.ALL) }
    var selected by remember { mutableStateOf<PersonalItem?>(null) }
    val results = remember(items, filter) { items.filter(filter::matches) }
    val language = LocalLanguage.current
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Header(words("Saved by me", "Mga naidagdag ko"), actions.model::back)
        FlowRow(Modifier.fillMaxWidth().padding(horizontal = Space.edge),
            horizontalArrangement = Arrangement.spacedBy(Space.small)) {
            for (category in MediaFilter.entries) {
                FilterChip(selected = category == filter, onClick = { filter = category },
                    label = { Text(words(category.en, category.fil), style = Type.action) })
            }
        }
        key(filter) {
            LazyColumn(contentPadding = PaddingValues(vertical = Space.gap)) {
                if (results.isEmpty()) item {
                    Text(words("No saved items here yet.", "Wala pang naka-save rito."),
                        Modifier.padding(Space.edge), style = Type.body)
                }
                savedRows(results, actions, language) { selected = it }
            }
        }
    }
    SavedItemMenu(selected, actions, stars) { selected = null }
}

internal fun LazyListScope.savedRows(
    items: List<PersonalItem>, actions: Actions, language: prayerbook.core.Language, options: (PersonalItem) -> Unit,
) {
    itemsIndexed(items, key = { _, saved -> "saved-${saved.id}" }) { index, saved ->
        val prayer = saved.item(language)
        val duration = localDuration(saved.media)
        val kind = when {
            saved.youtube != null -> words("YouTube · Link", "Link sa YouTube")
            saved.video -> words("Video", "Bidyo")
            else -> words("Recording", "Rekording")
        }
        Line(prayer.title, if (duration != null) "$kind  ·  ${clockText(duration)}" else kind,
            icon = personalIcon(prayer), segment = segmentShape(index, items.size),
            container = MaterialTheme.colorScheme.surfaceContainerLow, verticalPadding = Space.gap,
            trailing = {
                RoundAction(R.drawable.ic_ellipsis_vertical, words("Options for ${prayer.title}", "Mga opsyon sa ${prayer.title}"), false) { options(saved) }
            }) { actions.open(prayer) }
    }
}

@Composable
internal fun SavedItemMenu(
    selected: PersonalItem?, actions: Actions, stars: Set<String>, close: () -> Unit
) {
    val model = actions.model
    var editing by remember { mutableStateOf<PersonalItem?>(null) }
    selected?.let { saved ->
        val prayer = saved.item(LocalLanguage.current)
        val favorite = prayer.favoriteKey in stars
        OptionsSheet(onDismissRequest = { close() }) {
            Column(Modifier.navigationBarsPadding().verticalScroll(rememberScrollState()).padding(bottom = Space.edge)) {
                Section(prayer.title)
                Line(if (favorite) words("Remove from favorites", "Alisin sa paborito")
                    else words("Add to favorites", "Gawing paborito"),
                    icon = if (favorite) R.drawable.ic_heart_filled else R.drawable.ic_heart,
                    segment = segmentShape(0, 2)) {
                    model.favorite(prayer)
                    close()
                }
                Line(words("Edit or remove", "Baguhin o alisin"),
                    icon = R.drawable.ic_settings_2, segment = segmentShape(1, 2)) {
                    close()
                    editing = saved
                }
            }
        }
    }
    editing?.let { saved ->
        var name by remember(saved) { mutableStateOf(saved.title) }
        var removing by remember { mutableStateOf(false) }
        AlertDialog(onDismissRequest = { editing = null }, title = {
            Text(if (removing) words("Remove from library?", "Alisin sa aklatan?") else words("Edit title", "Baguhin ang pamagat"))
        }, text = {
            if (removing) Text(saved.title) else Column {
                OutlinedTextField(name, { name = it }, singleLine = true, label = { Text(words("Title", "Pamagat")) })
                TextButton(onClick = { removing = true }) { Text(words("Remove item", "Alisin")) }
            }
        }, confirmButton = {
            TextButton(enabled = removing || name.isNotBlank(), onClick = {
                if (removing) {
                    if (model.playback.state.value.item?.id == saved.id) model.playback.dismiss(actions.controller)
                    model.remove(saved)
                } else model.rename(saved, name)
                editing = null
            }) { Text(if (removing) words("Remove", "Alisin") else words("Save", "I-save")) }
        }, dismissButton = { Cancel { editing = null } })
    }
}

private fun personalIcon(item: Item): Int = when {
    item.youtube != null -> R.drawable.ic_external_link
    item.video -> R.drawable.ic_film
    else -> R.drawable.ic_audio_lines
}
