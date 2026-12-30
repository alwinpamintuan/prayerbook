package app.prayerbook.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.pick
import app.prayerbook.model.Shelf
import app.prayerbook.model.eventPrayer
import app.prayerbook.model.seasonalFocus
import prayerbook.core.CatholicDay
import prayerbook.core.Language
import prayerbook.core.Observance.*
import prayerbook.core.PhilippineCalendar
import prayerbook.core.Prayers
import prayerbook.core.title
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val filipino = Locale.forLanguageTag("fil-PH")

/** Spell dates in the prayer language even when the system uses a different locale. */
internal fun LocalDate.calendarLabel(language: Language, pattern: String = "EEEE, MMMM d"): String =
    format(DateTimeFormatter.ofPattern(pattern, if (language == Language.FIL) filipino else Locale.US))

/** Reveal the start of a new month, including early feasts such as Undas. */
internal fun YearMonth.browseFrom(today: LocalDate): LocalDate =
    if (this == YearMonth.from(today)) today else atDay(1)

/** Sunday starts each row. Spacers never have dates, hit targets, or reading progress. */
internal fun YearMonth.calendarWeeks(): List<List<CatholicDay?>> {
    val offset = atDay(1).dayOfWeek.value % 7
    return List(offset + lengthOfMonth()) { slot ->
        if (slot < offset) null else PhilippineCalendar.day(atDay(slot - offset + 1))
    }.chunked(7)
}

internal fun CatholicDay.calendarTitle(prefs: Preferences): String =
    featured?.title(prefs.language) ?: Prayers.today(date, prefs.seasonal).title(prefs.language)

internal fun CatholicDay.calendarDetail(language: Language): String {
    val event = featured ?: return language.pick("Daily Rosary", "Rosaryo sa araw na ito")
    if (event == SIMBANG_GABI) simbangGabiDay?.let { day ->
        return language.pick("Day $day of 9", "Araw $day sa 9")
    }
    return event.rank(language)
}

/** Name what the cover actually opens, including the fallback for an unavailable edition. */
internal fun CatholicDay.coverAction(prefs: Preferences, shelves: List<Shelf>): String {
    val lang = prefs.language
    if (featured == PEDRO_CALUNGSOD) return lang.pick("Read about San Pedro", "Kilalanin si San Pedro")
    if (featured == LORENZO_RUIZ) return lang.pick("Read about San Lorenzo", "Kilalanin si San Lorenzo")
    val item = shelves.eventPrayer(this, prefs.seasonal)
        ?: return date.seasonalFocus().title(lang).let { lang.pick("Explore · $it", "Tingnan · $it") }
    return when (featured) {
        ALL_SOULS -> lang.pick("Open Undas booklet", "Buksan ang gabay sa Undas")
        GOOD_FRIDAY -> lang.pick("Pray the Stations", "Magdasal ng Daan ng Krus")
        SIMBANG_GABI, JOSEPH -> lang.pick("Preview prayer", "Tingnan ang dasal")
        else -> if (item.id.startsWith("rosary-")) lang.pick("Pray the Rosary", "Magrosaryo")
            else lang.pick("Open · ${item.title}", "Buksan · ${item.title}")
    }
}

/** Today and the selected date share the portrait. Day details expand into the landscape. */
@Composable
internal fun CalendarArtwork(date: LocalDate, prefs: Preferences, modifier: Modifier, landscape: Boolean = false) {
    val event = remember(date) { PhilippineCalendar.day(date).featured }
    when (event) {
        PEDRO_CALUNGSOD -> if (landscape) ShrinePrint(ShrineCover.SUNSET, modifier) else PedroPortrait(modifier)
        SIMON_AND_JUDE -> JudeHarbor(modifier)
        ALL_SOULS -> GravesidePrint(modifier)
        SANTO_NINO, CHRIST_THE_KING -> ShrinePrint(ShrineCover.CHILD, modifier)
        ADVENT, SIMBANG_GABI, HOLY_SATURDAY -> CandlePrint(modifier)
        NAZARENE, GOOD_FRIDAY, PALM_SUNDAY, ASH_WEDNESDAY -> CrossPrint(hour = false, modifier = modifier)
        HOLY_THURSDAY, CORPUS_CHRISTI -> CrossPrint(hour = true, modifier = modifier)
        else -> {
            val art = when (event) {
                null -> mysteryIllustration("rosary-${Prayers.today(date, prefs.seasonal).name.lowercase()}", 1)
                ANNUNCIATION, FIRST_SATURDAY -> R.drawable.annunciation
                IMMACULATE_CONCEPTION, NATIVITY_OF_MARY, OUR_LADY_OF_THE_ROSARY,
                MOTHER_OF_GOD, ASSUMPTION -> R.drawable.marian
                CHRISTMAS, HOLY_FAMILY, JOSEPH, PRESENTATION, EPIPHANY -> R.drawable.family
                FIRST_FRIDAY, SACRED_HEART, DIVINE_MERCY -> R.drawable.mercy
                EASTER, ASCENSION, TRINITY -> R.drawable.glorious
                BAPTISM -> R.drawable.luminous
                else -> null
            }
            if (art == null) ShrinePrint(ShrineCover.BLUE, modifier)
            else Artwork(art, modifier, alignment = BiasAlignment(0f, -.65f))
        }
    }
}
