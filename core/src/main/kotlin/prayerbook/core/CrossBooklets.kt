package prayerbook.core

import prayerbook.devotions.Devotions
import prayerbook.pack.guideParagraphs

/** One localized station from the selected, ordered edition of the Way of the Cross. */
data class StationReading(val title: String, val cues: List<Cue>)

object CrossBooklets {
    private val way by lazy { requireNotNull(Devotions.original("prayerbook.stations")) }
    private val eucharist by lazy {
        requireNotNull(Devotions.original("prayerbook.eucharist")).entries.associateBy { it.id }
    }

    private fun entry(id: BookletId) = eucharist.getValue(when (id) {
        BookletId.HOLY_HOUR, BookletId.VISIT -> "adoration"
        BookletId.SPIRITUAL_COMMUNION -> "spiritual-communion"
        BookletId.ANIMA_CHRISTI -> "anima-christi"
        BookletId.BEFORE_MASS -> "before-mass"
        BookletId.THANKSGIVING -> "thanksgiving"
        else -> error("$id is not a Eucharistic prayer.")
    })

    fun title(id: BookletId, language: Language): String = when (id) {
        BookletId.WAY -> Words(way.titleEn, way.titleFil)
        BookletId.HOLY_HOUR -> Words("Holy Hour", "Banal na Oras")
        else -> entry(id).let { Words(it.titleEn, it.titleFil) }
    }[language]

    /** A supplied station set replaces the entire sequence. The visit and hour share
     * one prayer text but have separate section IDs and different places to pause. */
    fun sections(
        spec: BookletSpec,
        language: Language,
        source: List<Cue> = emptyList(),
        sourceTitle: String? = null,
        stations: List<StationReading> = emptyList(),
    ): List<BookletSection> {
        if (spec.id == BookletId.WAY) {
            require(stations.isNotEmpty() || source.isEmpty()) { "Supply the entire Way of the Cross." }
            return wayOfTheCross(language, stations)
        }
        val prayer = entry(spec.id)
        val parts = if (source.isEmpty()) prayer.bookletParts(language) else source.flatMap { guideParagraphs(it.text) }
        require(parts.isNotEmpty()) { "The prayer needs text." }
        val heading = sourceTitle?.takeIf { it.isNotBlank() } ?: title(spec.id, language)
        return when (spec.id) {
            BookletId.HOLY_HOUR -> holyHour(language, parts)
            BookletId.VISIT -> parts.mapIndexed { i, text ->
                val name = when {
                    i == 0 -> heading
                    // Only the six-part edition follows the Holy Hour's four movements.
                    parts.size != meditations.size + 2 -> Words("Part ${i + 1}", "Bahagi ${i + 1}")[language]
                    i == parts.lastIndex -> beforeLeaving[language]
                    else -> meditations[i - 1].second[language]
                }
                bookletPrayer("visit-${i + 1}", name, listOf(text), art = BookletArt.HOST)
            }
            else -> {
                val art = if (spec.id == BookletId.SPIRITUAL_COMMUNION) BookletArt.HOST else BookletArt.CROSS
                listOf(bookletPrayer(prayer.id, heading, parts, art = art))
            }
        }
    }

    private fun wayOfTheCross(language: Language, readings: List<StationReading>): List<BookletSection> = buildList {
        val texts = readings.ifEmpty {
            way.entries.map { item ->
                val name = Words(item.titleEn, item.titleFil)[language]
                val text = Words(item.textEn, item.textFil)[language]
                StationReading(name, listOf(Cue(item.id, name, text, Voice.LEAD)))
            }
        }
        require(texts.size == 14) { "The Way of the Cross needs all fourteen stations." }
        add(bookletPrayer("opening", Words("The way of the cross", "Ang daan ng krus")[language], listOf(Words(
            "Jesus, help us walk beside You. Open our eyes to the burdens of those we meet along the way. Amen.",
            "Hesus, tulungan Mo kaming sumabay sa Iyong paglakad. Buksan Mo ang aming mga mata sa pasanin ng aming kapwa. Amen.",
        )[language]), art = BookletArt.WAY))
        val call = Words("We adore You, O Christ, and we bless You.",
            "Sinasamba Ka namin, O Kristo, at pinupuri.")[language]
        val response = Words("By Your holy cross You have redeemed the world.",
            "Sa pamamagitan ng Iyong banal na krus, tinubos Mo ang sanlibutan.")[language]
        texts.forEachIndexed { index, reading ->
            val n = index + 1
            val id = "station-${n.toString().padStart(2, '0')}"
            val title = reading.title.removePrefix("$n. ")
            val parts = reading.cues.flatMap { guideParagraphs(it.text) }
            require(title.isNotBlank() && parts.size >= 2) { "Station $n needs a title, meditation and prayer." }
            val page = buildList {
                add(Cue("$id-call", title, call, Voice.LEAD))
                add(Cue("$id-response", title, response, Voice.RESPONSE, beginsPrayer = false))
                parts.forEachIndexed { i, text ->
                    val voice = if (i == 0) Voice.LEAD else Voice.RESPONSE
                    add(Cue("$id-$i", title, text, voice, beginsPrayer = false))
                }
            }
            add(BookletSection(id, title, BookletKind.STATION, listOf(page), station = n))
        }
        add(bookletPrayer("closing", Words("At the end of the way", "Sa dulo ng daan")[language], listOf(Words(
            "Lord Jesus, as we leave the cross, teach us to stay beside those who suffer. " +
                "Let our lives bear witness to the hope of Your resurrection. Amen.",
            "Panginoong Hesus, turuan Mo kaming damayan ang mga nagdurusa. " +
                "Maging saksi nawa kami sa pag-asa ng Iyong muling pagkabuhay. Amen.",
        )[language]), art = BookletArt.DOVE))
    }

    private val beforeLeaving = Words("Before leaving", "Bago umalis")
    private val meditations = listOf(
        "adoration" to Words("Adoration", "Pagsamba"),
        "thanksgiving" to Words("Thanksgiving", "Pasasalamat"),
        "listening" to Words("Listening", "Pakikinig"),
        "intercession" to Words("Intercession", "Pagsamo"),
    )

    private fun holyHour(language: Language, parts: List<String>): List<BookletSection> = buildList {
        // The short visit's first paragraph gives directions for a five-minute visit.
        require(parts.size == meditations.size + 2) { "The Holy Hour needs the six-part visit." }
        val silence = Words("In silence", "Sa katahimikan")[language]
        meditations.forEachIndexed { i, (id, names) ->
            val title = names[language]
            val art = if (i == 0) BookletArt.HOST else BookletArt.CROSS
            add(bookletPrayer(id, title, listOf(parts[i + 1]), art = art))
            val pause = "$id-silence"
            val cue = Cue(pause, silence, title, Voice.LEAD)
            add(BookletSection(pause, silence, BookletKind.PAUSE, listOf(listOf(cue)),
                art = BookletArt.HOST, minutes = 15))
        }
        add(bookletPrayer("closing", beforeLeaving[language],
            listOf(parts.last()), art = BookletArt.LILY))
    }
}
