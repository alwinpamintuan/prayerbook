package app.prayerbook.ui

import android.os.Build
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.data.Appearance
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.LanguageBookmark
import app.prayerbook.model.Page
import app.prayerbook.model.PrayerModel
import app.prayerbook.model.bookLayout
import app.prayerbook.model.languageBookmark
import prayerbook.core.Language

private enum class Picker { LANGUAGE, SCHEDULE }

@Composable
private fun Page.Preference.title() = when (this) {
    Page.Preference.APPEARANCE -> words("Appearance", "Hitsura")
    Page.Preference.READING -> words("Reading options", "Mga opsyon sa pagbasa")
    Page.Preference.PLAYBACK -> words("Audio playback", "Pakikinig")
}

@Composable
internal fun Appearance.title() = when (this) {
    Appearance.SYSTEM -> words("System", "Sistema")
    Appearance.LIGHT -> words("Light", "Maliwanag")
    Appearance.DARK -> words("Dark", "Madilim")
}

@Composable
private fun schedule(seasonal: Boolean) = if (seasonal) words("Seasonal Sundays", "Ayon sa panahon")
    else words("Weekly", "Lingguhan")

@Composable
fun Settings(model: PrayerModel, prefs: Preferences) {
    var picker by rememberSaveable { mutableStateOf<Picker?>(null) }
    val language = words("Prayer language", "Wika ng dasal")
    val rosary = words("Rosary schedule", "Iskedyul ng Rosaryo")
    val palette = if (Build.VERSION.SDK_INT >= 31 && prefs.deviceColors)
        words("Device colors", "Kulay ng telepono") else words("Lilac", "Lila")
    val font = if (prefs.clearType) words("Clear type", "Malinaw na titik") else "Lora"
    val music = if (prefs.music) words("Music on", "May musika") else words("Music off", "Walang musika")

    SettingsPage(words("Settings", "Mga setting"), model::back) {
        SettingsGroup(words("Prayer", "Panalangin"),
            Setting(R.drawable.ic_languages, language, words("English", "Filipino")) { picker = Picker.LANGUAGE },
            Setting(R.drawable.ic_calendar, rosary, schedule(prefs.seasonal)) { picker = Picker.SCHEDULE },
            Setting(R.drawable.ic_headphones, Page.Preference.PLAYBACK.title(), "${speedLabel(prefs.speed)} · $music") {
                model.to(Page.Preference.PLAYBACK)
            })
        SettingsGroup(words("Display", "Hitsura at teksto"),
            Setting(R.drawable.ic_palette, Page.Preference.APPEARANCE.title(), "${prefs.appearance.title()} · $palette") {
                model.to(Page.Preference.APPEARANCE)
            },
            Setting(R.drawable.ic_type, Page.Preference.READING.title(), "${prefs.prayerSize.title()} · $font") {
                model.to(Page.Preference.READING)
            })
        SettingsGroup(words("Library", "Aklatan"),
            Setting(R.drawable.ic_wifi, "Prayerbook Studio",
                if (prefs.pairing.isEmpty()) words("Pair over Wi-Fi", "Ikonekta sa Wi-Fi")
                else words("Paired", "Nakakonekta")) { model.to(Page.Studio) })
    }

    when (picker) {
        Picker.LANGUAGE -> LanguagePicker(model, prefs, language) { picker = null }
        Picker.SCHEDULE -> PreferencePicker(rosary, { picker = null }) {
            RadioRow(schedule(false), !prefs.seasonal,
                words("Glorious Mysteries every Sunday.", "Mga Misteryo ng Luwalhati tuwing Linggo.")) {
                model.update(prefs.copy(seasonal = false))
                picker = null
            }
            RadioRow(schedule(true), prefs.seasonal, words(
                "Joyful in Advent, Sorrowful in Lent and Glorious on other Sundays.",
                "Tuwa sa Adbiyento, Hapis sa Kuwaresma at Luwalhati sa ibang Linggo.")) {
                model.update(prefs.copy(seasonal = true))
                picker = null
            }
        }
        null -> Unit
    }
}

/** Dismissing the sheet leaves both original places untouched. Only a confirmed choice
 * changes the destination bookmark. The source edition remains available on return. */
@Composable
private fun LanguagePicker(model: PrayerModel, prefs: Preferences, title: String, dismiss: () -> Unit) {
    var requested by rememberSaveable { mutableStateOf<Language?>(null) }
    var places by remember { mutableStateOf<LanguageBookmark?>(null) }
    fun switchTo(language: Language) {
        model.update(prefs.copy(language = language))
        dismiss()
    }
    LaunchedEffect(requested) {
        val target = requested ?: return@LaunchedEffect
        val match = model.languageBookmark(target)
        if (match == null || match.current == (match.saved ?: 0)) {
            if (match != null) model.reading.mark(match.target, match.current)
            switchTo(target)
        } else places = match
    }
    val choice = places
    val heading = when (choice?.target?.language) {
        Language.EN -> "Ituloy sa Ingles?"
        Language.FIL -> "Continue in Filipino?"
        null -> title
    }
    PreferencePicker(heading, dismiss) {
        if (choice == null) {
            Language.entries.forEach { lang ->
                RadioRow(if (lang == Language.EN) "English" else "Filipino", lang == prefs.language) {
                    if (lang == prefs.language) dismiss() else requested = lang
                }
            }
        } else {
            val book = remember(choice.source) { choice.source.bookLayout() }
            fun position(index: Int) = book?.positionLabel(choice.source.language, index)
                ?: choice.source.placeLabel(index, includeStep = true)
            Text(choice.source.title, Modifier.padding(horizontal = Space.edge).padding(bottom = Space.gap),
                style = Type.body, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Line(words("Continue here", "Ituloy dito"), position(choice.current),
                icon = R.drawable.ic_book_open, segment = segmentShape(0, 2)) {
                model.reading.mark(choice.target, choice.current)
                switchTo(choice.target.language)
            }
            val saved = choice.saved
            Line(if (saved == null) words("Start from the beginning", "Magsimula sa umpisa")
                else words("Keep my saved place", "Ituloy sa dating bahagi"),
                saved?.let(::position),
                icon = if (saved == null) R.drawable.ic_refresh_cw else R.drawable.ic_bookmark,
                segment = segmentShape(1, 2)) {
                model.reading.mark(choice.target, saved ?: 0)
                switchTo(choice.target.language)
            }
        }
    }
}

@Composable
internal fun PreferencePage(page: Page.Preference, model: PrayerModel, prefs: Preferences) {
    SettingsPage(page.title(), model::back) {
        when (page) {
            Page.Preference.APPEARANCE -> AppearanceOptions(prefs, model::update)
            Page.Preference.READING -> ReadingOptions(prefs, model::update)
            Page.Preference.PLAYBACK -> PlaybackPreferences(model, prefs, musicAvailable = true)
        }
    }
}

/** Keep the scroll position of each destination in its own saveable navigation entry. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsPage(title: String, back: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val colors = MaterialTheme.colorScheme
    val compact = LocalDensity.current.fontScale > 1.15f
    val scroll = if (compact) Modifier else Modifier.nestedScroll(behavior.nestedScrollConnection)
    Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding().then(scroll)) {
        if (compact) Header(title, back) else LargeFlexibleTopAppBar(
            title = {
                // The two rows share the title slot but have different type roles.
                val expanded = LocalTextStyle.current.fontSize > Type.section.fontSize
                Text(title, Modifier.padding(start = if (expanded) Space.hair else 0.dp).semantics { heading() },
                    style = if (expanded) Type.banner else Type.strong)
            },
            navigationIcon = { RoundAction(R.drawable.ic_arrow_left, words("Back", "Bumalik"), false, action = back) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.surface,
                scrolledContainerColor = colors.surfaceContainerLow),
            scrollBehavior = behavior
        )
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
            .padding(top = Space.gap, bottom = Space.section),
            verticalArrangement = Arrangement.spacedBy(Space.section), content = content)
    }
}

private class Setting(val icon: Int, val title: String, val summary: String, val open: () -> Unit)

@Composable
private fun SettingsGroup(title: String, vararg settings: Setting) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge),
        verticalArrangement = Arrangement.spacedBy(Space.hair)) {
        Text(title, Modifier.padding(start = Space.row, bottom = Space.hair).semantics { heading() },
            style = Type.action, color = colors.primary)
        settings.forEachIndexed { index, setting ->
            SegmentedListItem(
                onClick = setting.open,
                shapes = ListItemDefaults.segmentedShapes(index, settings.size),
                colors = ListItemDefaults.segmentedColors(containerColor = colors.surfaceContainer),
                leadingContent = if (enlargedText) null else ({
                    Box(Modifier.size(40.dp).background(colors.secondaryContainer, CircleShape),
                        contentAlignment = Alignment.Center) {
                        Symbol(setting.icon, color = colors.onSecondaryContainer)
                    }
                }),
                verticalAlignment = Alignment.CenterVertically,
                trailingContent = { Symbol(R.drawable.ic_chevron_right, 18.dp, colors.onSurfaceVariant) },
                supportingContent = { Text(setting.summary, style = Type.detail, color = colors.onSurfaceVariant) },
            ) { Text(setting.title, style = Type.strong) }
        }
    }
}

@Composable
private fun PreferencePicker(title: String, dismiss: () -> Unit, options: @Composable ColumnScope.() -> Unit) {
    OptionsSheet(dismiss) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = Space.section)) {
            Section(title)
            Column(Modifier.selectableGroup(), content = options)
        }
    }
}

@Composable
internal fun RadioRow(label: String, selected: Boolean, description: String? = null, choose: () -> Unit) {
    Row(Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton, onClick = choose)
        .padding(horizontal = Space.edge, vertical = Space.small).heightIn(min = Space.touch),
        horizontalArrangement = Arrangement.spacedBy(Space.row), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected, onClick = null)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.hair)) {
            Text(label, style = Type.strong)
            if (description != null) Text(description, style = Type.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
