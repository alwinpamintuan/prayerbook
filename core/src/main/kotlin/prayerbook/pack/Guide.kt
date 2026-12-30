package prayerbook.pack

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/** Wire keys are independent of the two display languages. Append new keys without renaming old ones. */
@Serializable
enum class Occasion(val en: String, val fil: String) {
    FAMILY("My family", "Pamilya ko"),
    HEALING("Someone who is sick", "May sakit"),
    DEPARTED("A departed loved one", "Yumaong mahal sa buhay"),
    PROTECTION("Protection", "Pag-iingat"),
    GRATITUDE("Thanksgiving", "Pasasalamat"),
    PEACE("Peace of mind", "Kapanatagan"),
    WORK("Work and studies", "Trabaho at pag-aaral"),
    FORGIVENESS("Forgiveness", "Kapatawaran"),
    DECISIONS("A decision", "Pagpapasiya"),
    CELEBRATIONS("Celebrations", "Pagdiriwang"),
    CHURCH("Mass and Adoration", "Misa at Adorasyon"),
    DEVOTIONS("Devotions", "Mga debosyon")
}

@Serializable
enum class Rhythm(val en: String, val fil: String) {
    DAILY("Every day", "Araw-araw"),
    WEDNESDAY("Wednesdays", "Tuwing Miyerkules"),
    FRIDAY("Fridays", "Tuwing Biyernes"),
    FIRST_FRIDAY("First Friday", "Unang Biyernes"),
    FIRST_SATURDAY("First Saturday", "Unang Sabado"),
    EASTER("Easter season", "Panahon ng Muling Pagkabuhay"),
    UNDAS("Undas", "Undas"),
    GOOD_FRIDAY("Good Friday", "Biyernes Santo"),
    HOLY_WEEK("Holy Week", "Mahal na Araw")
}

@Serializable
enum class ReadingLayout(val en: String, val fil: String) {
    PLAIN("Simple text", "Karaniwang teksto"),
    STEPS("Step by step", "Bawat hakbang"),
    RESPONSES("Leader and all", "Namumuno at lahat")
}

@Serializable
data class SeriesDay(
    val id: String,
    val titleEn: String,
    val titleFil: String,
    val number: Int,
    val total: Int
)

/** Optional visual hint. It cannot opt a prayer into history or create a daily sequence. */
@Serializable
enum class Presentation(val en: String, val fil: String) {
    AUTOMATIC("Automatic", "Awtomatiko"),
    PRAYER("Prayer page", "Pahina ng dasal"),
    LITANY("Litany", "Litanya"),
    REFLECTION("Reflection", "Pagninilay"),
    NINE_DAYS("Nine days", "Siyam na araw")
}

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class Guide(
    // Iteration order is the selection order. The first tag ranks as the main intention.
    val occasions: List<Occasion> = emptyList(),
    val rhythm: Rhythm? = null,
    val layout: ReadingLayout = ReadingLayout.PLAIN,
    val day: SeriesDay? = null,
    val privateReading: Boolean = false,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val presentation: Presentation = Presentation.AUTOMATIC,
) {
    fun supports(style: Presentation) = when (style) {
        Presentation.AUTOMATIC -> true
        Presentation.PRAYER -> layout == ReadingLayout.PLAIN && day == null
        Presentation.LITANY -> layout == ReadingLayout.RESPONSES && day == null
        Presentation.REFLECTION -> layout == ReadingLayout.STEPS && day == null
        Presentation.NINE_DAYS -> layout == ReadingLayout.PLAIN && day?.total == 9
    }
}

/** One parser for desktop preview, import validation and the Android reader. */
fun guideParagraphs(text: String): List<String> = buildList {
    val lines = mutableListOf<String>()
    fun flush() {
        if (lines.isEmpty()) return
        add(lines.joinToString("\n"))
        lines.clear()
    }
    text.lineSequence().forEach { line ->
        if (line.isBlank()) flush() else lines.add(line.trim())
    }
    flush()
}

fun Entry.checkGuide() {
    val spec = guide ?: return
    require(spec.occasions.distinct() == spec.occasions) { "Select each occasion only once." }
    require(titleEn.isNotBlank() && titleFil.isNotBlank()) { "Add both titles for a guide." }
    require(spec.supports(spec.presentation)) { "Choose a presentation that fits the reading style and day count." }
    if (spec.layout != ReadingLayout.PLAIN || spec.privateReading || spec.presentation != Presentation.AUTOMATIC) {
        require(textEn.isNotBlank() && textFil.isNotBlank() && mediaEn == null && mediaFil == null &&
            youtube == null && cuesEn.isEmpty() && cuesFil.isEmpty() && music == null) {
            "Private guides and custom reading layouts need text in both languages and no media."
        }
    }
    if (spec.privateReading) {
        require(spec.day == null) { "A private guide cannot save day progress." }
    }
    if (spec.layout != ReadingLayout.PLAIN) {
        val en = guideParagraphs(textEn)
        val fil = guideParagraphs(textFil)
        require(en.size in 1..500 && en.size == fil.size) {
            "Use the same number of steps in both languages, up to 500. Separate steps with blank lines."
        }
        if (spec.layout == ReadingLayout.RESPONSES) {
            require((en + fil).all { pair -> pair.count { it == '\n' } == 1 }) {
                "Use one line for the leader and one for the response. Separate pairs with a blank line."
            }
        }
    }
    spec.day?.let { day ->
        require(idPattern.matches(day.id)) { "Use a short lowercase series ID with letters, numbers or dashes." }
        require(day.titleEn.isNotBlank() && day.titleFil.isNotBlank()) { "Give the series both titles." }
        checkTitles(day.titleEn, day.titleFil)
        require(day.total in 2..200 && day.number in 1..day.total) { "Check the day number and series length." }
    }
}

private val fixedDays = mapOf(
    "prayerbook.novenas" to Regex("(mercy|joseph|jude)-[1-9]"),
    "prayerbook.filipino" to Regex("simbang-gabi-[1-9]"),
    "prayerbook.stations" to Regex("station-(0[1-9]|1[0-4])")
)

fun Album.hasFixedSequence(entry: Entry): Boolean = fixedDays[id]?.matches(entry.id) == true

internal fun Album.checkSeries() {
    val groups = entries.mapNotNull { entry ->
        val spec = entry.guide ?: return@mapNotNull null
        if (hasFixedSequence(entry)) {
            require(spec.day == null && !spec.privateReading && spec.presentation == Presentation.AUTOMATIC) { "This prayer already has a built-in sequence." }
        }
        spec.day
    }.groupBy { it.id }
    for ((key, days) in groups) {
        val first = days.first()
        require(days.all { it.copy(number = first.number) == first }) {
            "Use matching names and length for series $key."
        }
        require(days.map { it.number }.sorted() == (1..first.total).toList()) {
            "Include each day of $key exactly once, from 1 to ${first.total}."
        }
    }
}
