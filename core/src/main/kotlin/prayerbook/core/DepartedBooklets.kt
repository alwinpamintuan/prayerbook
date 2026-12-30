package prayerbook.core

import prayerbook.devotions.Devotions
import prayerbook.pack.Entry

/** Compose family booklets without adding copies of the prayers to the catalog. */
object DepartedBooklets {
    private val originals by lazy {
        requireNotNull(Devotions.original("prayerbook.departed")).entries.associateBy { it.id }
    }

    fun title(id: BookletId, language: Language): String = when (id) {
        BookletId.UNDAS -> Words("Undas · At the graveside", "Undas · Sa puntod")
        BookletId.ROSARY -> Words("Rosary for the departed", "Rosaryo para sa mga yumao")
        BookletId.LITANY -> DepartedReadings.litanyTitle
        BookletId.REST -> DepartedReadings.restTitle
        BookletId.WAKE -> originals.getValue("wake").titles()
        BookletId.FORTIETH_DAY -> originals.getValue("fortieth-day").titles()
        BookletId.ANNIVERSARY -> originals.getValue("anniversary").titles()
        BookletId.MEMORIAL -> Words("Death anniversary", "Anibersaryo ng pagpanaw")
        BookletId.PASIYAM -> Words("Pasiyam", "Pasiyam")
        else -> error("$id is not a booklet for the departed.")
    }[language]

    /** [source] is the active edition of the relevant catalog entry, already in [language]. */
    fun sections(
        spec: BookletSpec,
        language: Language,
        source: List<Cue> = emptyList(),
    ): List<BookletSection> = with(DepartedReadings(language)) {
        fun opening() = bookletSign(language)
        fun catalog(id: String) = bookletPrayer(
            id, title(spec.id, language), originals.getValue(id).bookletParts(language, source),
            art = if (spec.id == BookletId.UNDAS) BookletArt.CANDLE else BookletArt.LILY,
        )
        when (spec.id) {
            BookletId.UNDAS -> if (spec.mode == UndasMode.SHORT) listOf(catalog("undas"))
            else {
                val full = spec.mode == UndasMode.FULL
                listOf(
                    opening(), remembrance(), psalm(), gospel(), memory(),
                    if (full) bookletRosary(spec.mystery, language, embedded = true)
                    else ourFather.prayer(language).section(BookletKind.RESPONSE),
                    if (full && spec.includeLitany) litany() else petitions(),
                    rest(), closing(),
                )
            }
            BookletId.ROSARY -> listOf(remembrance(), bookletRosary(spec.mystery, language, embedded = false), rest())
            BookletId.LITANY -> listOf(litany(), rest())
            BookletId.REST -> listOf(rest())
            BookletId.WAKE -> listOf(
                originals.getValue("wake").bookletResponses("wake", title(spec.id, language), language, source),
                remembrance(), petitions(), rest(),
            )
            BookletId.FORTIETH_DAY, BookletId.ANNIVERSARY -> {
                val key = if (spec.id == BookletId.FORTIETH_DAY) "fortieth-day" else "anniversary"
                listOf(opening(), remembrance(), catalog(key), petitions(), rest())
            }
            BookletId.MEMORIAL -> listOf(opening(), remembrance(), petitions(), rest(), closing())
            BookletId.PASIYAM -> listOfNotNull(
                opening(), remembrance(), pasiyam(spec.day, language, source), petitions(), rest(), closing(),
            )
            else -> error("${spec.id} is not a booklet for the departed.")
        }
    }

    private fun Entry.titles() = Words(titleEn, titleFil)

    private fun pasiyam(day: Int, language: Language, source: List<Cue>): BookletSection? {
        val id = "pasiyam-$day"
        val entry = originals.getValue(id)
        val original = entry.bookletParts(language)
        val parts = entry.bookletParts(language, source)
        // A Pasiyam day includes the sign and Eternal Rest. Replace only the known wrappers,
        // preserving additional paragraphs and custom opening or closing prayers from Studio.
        val start = if (parts.first() == original.first()) 1 else 0
        val end = if (parts.last() == original.last()) parts.lastIndex else parts.size
        if (start >= end) return null
        val title = entry.titles()[language].substringAfter(" · ")
        val label = Words("Day $day", "Araw $day")[language]
        return bookletPrayer(id, title, parts.subList(start, end), label, BookletArt.LILY)
    }
}
