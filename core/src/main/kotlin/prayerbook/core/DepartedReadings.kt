package prayerbook.core

/** Household prayers for family review. The psalm and Gospel meditations are paraphrases. */
internal class DepartedReadings(private val language: Language) {
    fun remembrance() = reading(
        "remembrance", Words("Remembering them", "Paggunita sa kanila"),
        Words(
            "Say the names of those you love, aloud or in your heart. Stay here for as long as you need.",
            "Bigkasin ang mga pangalan ng inyong mga mahal sa buhay, nang malakas o sa puso lamang. Manahimik hangga’t nais ninyo.",
        ),
        kind = BookletKind.PAUSE, art = BookletArt.CANDLE,
    )

    fun psalm(): BookletSection {
        val refrain = Words("In You, Lord, I place my hope.", "Sa Iyo, Panginoon, ako umaasa.")
        return responses(
            "psalm", Words("Psalm 130", "Salmo 130"),
            listOf(
                Words(
                    "From the depths I call to You. Lord, listen to my voice.",
                    "Mula sa kailaliman ay tumatawag ako sa Iyo. Panginoon, pakinggan Mo ang aking tinig.",
                ),
                Words(
                    "If You kept count of every fault, who could stand before You? Yet You forgive.",
                    "Kung bibilangin Mo ang bawat sala, sino ang makatatayo sa harap Mo? Ngunit Ikaw ay nagpapatawad.",
                ),
                Words(
                    "I wait for You more eagerly than the watchman waits for dawn.",
                    "Higit pa sa bantay na naghihintay sa bukang-liwayway ang pananabik ko sa Iyo.",
                ),
                Words(
                    "With the Lord there is faithful love and the power to set us free.",
                    "Sa Panginoon ang tapat na pag-ibig at ang kapangyarihang magpalaya.",
                ),
            ).map { it to refrain },
            subtitle = Words("A reflection on the psalm", "Pagninilay sa salmo")[language],
            reader = true,
            art = BookletArt.LILY,
        )
    }

    fun gospel() = reading(
        "gospel", Words("John 6:37–40", "Juan 6:37–40"),
        Words(
            "Jesus welcomes everyone the Father entrusts to Him. He came to do His Father’s will, " +
                "to lose none of them and to raise them up on the last day.",
            "Tinatanggap ni Hesus ang lahat ng ipinagkatiwala sa Kanya ng Ama. Naparito Siya upang tuparin ang " +
                "kalooban ng Ama, nang walang mawala sa kanila at muli Niya silang buhayin sa huling araw.",
        ),
        subtitle = Words("Gospel reflection", "Pagninilay sa Mabuting Balita")[language],
        art = BookletArt.CROSS,
    )

    fun memory() = reading(
        "memory", Words("A memory to share", "Isang alaala"),
        Words(
            "Recall a small kindness you received from someone you miss. Share it with your family or hold it quietly in your heart.",
            "Alalahanin ang munting kabutihang ginawa sa iyo ng isang mahal na yumao. Ibahagi ito sa pamilya o ingatan sa puso.",
        ),
        kind = BookletKind.PAUSE, art = BookletArt.LILY,
    )

    fun petitions(): BookletSection {
        val reply = Words("Lord, hear our prayer.", "Panginoon, dinggin Mo ang aming panalangin.")
        return responses(
            "petitions", Words("Prayers of the family", "Mga kahilingan ng pamilya"),
            listOf(
                Words(
                    "For our loved ones who have died, that they may rest in God’s light.",
                    "Para sa aming mga mahal na yumao, nawa’y mamahinga sila sa liwanag ng Diyos.",
                ),
                Words(
                    "For those whose graves go unvisited, that they may be remembered today.",
                    "Para sa mga walang dumadalaw sa kanilang puntod, nawa’y magunita rin sila ngayon.",
                ),
                Words(
                    "For all who are grieving, that they may find a friend beside them.",
                    "Para sa lahat ng nagdadalamhati, nawa’y may karamay sila.",
                ),
                Words(
                    "For our family, that we may care for one another while we are together.",
                    "Para sa aming pamilya, nawa’y kalingain namin ang isa’t isa habang kami’y magkakasama.",
                ),
            ).map { it to reply },
        )
    }

    fun litany(): BookletSection {
        val mercy = Words("Have mercy on them.", "Kaawaan Mo sila.")
        val peace = Words("Grant them peace.", "Pagkalooban Mo sila ng kapayapaan.")
        return responses(
            "litany", litanyTitle,
            listOf(
                Words("Jesus, who wept for Lazarus,", "Hesus, na tumangis para kay Lazaro,") to mercy,
                Words("Jesus, who bore our sorrows,", "Hesus, na pumasan sa aming mga dalamhati,") to mercy,
                Words("Jesus, who forgave upon the cross,", "Hesus, na nagpatawad sa krus,") to mercy,
                Words("Jesus, who rose from the dead,", "Hesus, na muling nabuhay,") to mercy,
                Words("For our parents and grandparents,", "Para sa aming mga magulang at lolo’t lola,") to peace,
                Words("For the friends we miss,", "Para sa mga kaibigang kinasasabikan namin,") to peace,
                Words("For those who died far from home,", "Para sa mga pumanaw sa malayong lugar,") to peace,
                Words("For those who died alone,", "Para sa mga pumanaw na nag-iisa,") to peace,
                Words("For those whose names we do not know,", "Para sa mga hindi namin kilala sa pangalan,") to peace,
                Words("For all the faithful departed,", "Para sa lahat ng yumaong mananampalataya,") to peace,
            ),
            kind = BookletKind.LITANY,
        )
    }

    fun rest() = responses(
        "rest", restTitle,
        listOf(
            Words(
                "Eternal rest grant unto them, O Lord.",
                "Pagkalooban Mo sila, Panginoon, ng kapahingahang walang hanggan.",
            ) to Words(
                "And let perpetual light shine upon them.",
                "At tanglawan Mo sila ng liwanag na walang katapusan.",
            ),
            Words("May they rest in peace.", "Mamayapa nawa sila.") to Words("Amen.", "Amen."),
        ),
    )

    fun closing() = reading(
        "closing", Words("Closing prayer", "Pangwakas na panalangin"),
        Words(
            "Father, we place those we love in Your hands. Keep us close to one another until You gather us together " +
                "in the joy of the Resurrection. Through Christ our Lord. Amen.",
            "Ama, ipinagkakatiwala namin sa Iyo ang aming mga minamahal. Pagbuklurin Mo kami hanggang sa tipunin Mo " +
                "kaming muli sa galak ng muling pagkabuhay. Sa pamamagitan ni Kristong aming Panginoon. Amen.",
        ),
        art = BookletArt.DOVE,
    )

    private fun reading(
        id: String,
        title: Words,
        words: Words,
        kind: BookletKind = BookletKind.PRAYER,
        subtitle: String = "",
        art: BookletArt? = null,
    ): BookletSection {
        val cue = Cue("$id-lead", title[language], words[language], Voice.LEAD)
        return BookletSection(id, title[language], kind, listOf(listOf(cue)), subtitle, art = art)
    }

    private fun responses(
        id: String,
        title: Words,
        pairs: List<Pair<Words, Words>>,
        kind: BookletKind = BookletKind.RESPONSE,
        subtitle: String = "",
        reader: Boolean = false,
        art: BookletArt? = null,
    ): BookletSection {
        val pages = pairs.mapIndexed { i, (call, response) ->
            listOf(
                Cue("$id-$i-lead", title[language], call[language], Voice.LEAD),
                Cue("$id-$i-response", title[language], response[language], Voice.RESPONSE, beginsPrayer = false),
            )
        }
        return BookletSection(id, title[language], kind, pages, subtitle, reader, art)
    }

    companion object {
        val litanyTitle = Words("Litany for the departed", "Litanya para sa mga yumao")
        val restTitle = Words("Eternal Rest", "Kapahingahang Walang Hanggan")
    }
}
