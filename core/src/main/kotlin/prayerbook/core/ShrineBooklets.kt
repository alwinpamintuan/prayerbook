package prayerbook.core

import prayerbook.devotions.Devotions
import prayerbook.pack.Entry

/** Household guides built from the same bilingual editions used by Studio. */
object ShrineBooklets {
    private val shrines by lazy { entries("shrines") }
    private val novenas by lazy { entries("novenas") }
    private val sacredHeart by lazy { entries("litanies").getValue("sacred-heart") }
    private val reparationTitle = Words("A moment of reparation", "Sandali ng pagbabayad-puri")

    private fun entries(album: String) =
        requireNotNull(Devotions.original("prayerbook.$album")).entries.associateBy { it.id }

    private fun Entry.title(language: Language) = Words(titleEn, titleFil)[language]

    fun title(id: BookletId, language: Language): String = when (id) {
        BookletId.BACLARAN -> "Baclaran"
        BookletId.QUIAPO -> "Quiapo"
        BookletId.CEBU -> "Santo Niño de Cebu"
        BookletId.SANTO_NINO -> Words("Novena to the Santo Niño", "Nobena sa Santo Niño")[language]
        BookletId.JOSEPH -> Words("Saint Joseph", "San Jose")[language]
        BookletId.JUDE -> Words("Saint Jude", "San Judas Tadeo")[language]
        BookletId.FIRST_FRIDAY -> shrines.getValue("first-friday").title(language)
        BookletId.FIRST_SATURDAY -> shrines.getValue("first-saturday").title(language)
        else -> error("$id is not a shrine devotion.")
    }

    /** Supply the selected day or guide in [source]. First Friday may additionally use a
     * different edition of the Sacred Heart [litany]. Both must already be in [language]. */
    fun sections(
        spec: BookletSpec,
        language: Language,
        source: List<Cue> = emptyList(),
        litany: List<Cue> = emptyList(),
        sourceTitle: String? = null,
    ): List<BookletSection> {
        val entry = when (spec.id) {
            BookletId.BACLARAN -> shrines.getValue("baclaran")
            BookletId.QUIAPO -> shrines.getValue("quiapo")
            BookletId.CEBU -> shrines.getValue("cebu")
            BookletId.SANTO_NINO -> shrines.getValue("santo-nino-${spec.day}")
            BookletId.JOSEPH -> novenas.getValue("joseph-${spec.day}")
            BookletId.JUDE -> novenas.getValue("jude-${spec.day}")
            BookletId.FIRST_FRIDAY -> shrines.getValue("first-friday")
            BookletId.FIRST_SATURDAY -> shrines.getValue("first-saturday")
            else -> error("${spec.id} is not a shrine devotion.")
        }
        val heading = sourceTitle?.takeIf { it.isNotBlank() } ?: entry.title(language)
        fun pause(
            id: String, title: Words, note: String, art: BookletArt = BookletArt.CANDLE, minutes: Int = 0,
        ): BookletSection {
            val cue = Cue("$id-lead", title[language], note, Voice.LEAD)
            return BookletSection(id, cue.title, BookletKind.PAUSE, listOf(listOf(cue)), art = art, minutes = minutes)
        }
        return when {
            spec.id.isNovena -> listOf(
                bookletSign(language),
                novenaDay(spec, language, entry, heading, source),
                pause("intention", Words("Your intention", "Iyong hangarin"),
                    Words("Bring your prayer to God in silence.", "Idulog sa Diyos ang iyong dasal sa katahimikan.")[language]),
                bookletSign(language, "closing"),
            )
            spec.id == BookletId.FIRST_FRIDAY -> listOf(
                bookletPrayer("reparation", if (heading == entry.title(language)) reparationTitle[language] else heading,
                    entry.bookletParts(language, source), art = BookletArt.CROSS),
                sacredHeart.bookletResponses("litany", sacredHeart.title(language), language, litany, BookletKind.LITANY),
                pause("silence", Words("In silence", "Sa katahimikan"),
                    Words("Rest in the love of Jesus for as long as you need.",
                        "Manatili sa pag-ibig ni Hesus hangga’t nais mo.")[language], BookletArt.HOST),
            )
            spec.id == BookletId.FIRST_SATURDAY -> listOf(
                bookletPrayer("reparation", reparationTitle[language],
                    entry.bookletParts(language, source), art = BookletArt.LILY),
                bookletRosary(spec.mystery, language, embedded = false),
                pause("with-mary", Words("With Mary", "Kasama ni Maria"),
                    Words("Stay with one of the ${spec.mystery.title(Language.EN)}.",
                        "Pagnilayan ang isa sa ${spec.mystery.title(Language.FIL)}.")[language],
                    BookletArt.LILY, minutes = 15),
            )
            else -> listOf(
                bookletSign(language),
                pause("intentions", Words("Our intentions", "Mga hangarin natin"),
                    Words("Remember someone who has asked you to pray.",
                        "Alalahanin ang taong humiling ng iyong panalangin.")[language],
                    BookletArt.LILY),
                entry.bookletResponses("devotion", heading.substringAfter(" · "), language, source),
                pause("thanksgiving", Words("In thanksgiving", "Sa pasasalamat"),
                    Words("Recall a prayer that was answered.", "Alalahanin ang isang panalanging dininig.")[language]),
                bookletSign(language, "closing"),
            )
        }
    }

    private fun novenaDay(
        spec: BookletSpec, language: Language, entry: Entry, heading: String, source: List<Cue>,
    ): BookletSection {
        val parts = entry.bookletParts(language, source)
        // Only the original Saint Joseph and Saint Jude prayers print their intention as
        // the first paragraph. Never discard a new first paragraph from a Studio edition.
        val printed = spec.id != BookletId.SANTO_NINO && parts.size > 1 &&
            heading == entry.title(language) && parts.first() == entry.bookletParts(language).first()
        val title = when {
            printed -> parts.first()
            spec.id == BookletId.SANTO_NINO -> heading.substringAfter(" · ")
            else -> heading
        }
        val day = Words("Day ${spec.day}", "Araw ${spec.day}")[language]
        return bookletPrayer("day", title, if (printed) parts.drop(1) else parts, day, BookletArt.LILY)
    }
}
