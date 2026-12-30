package prayerbook.devotions

import prayerbook.core.Language
import prayerbook.core.hailMary
import prayerbook.core.prayForUs
import prayerbook.pack.Album
import prayerbook.pack.Entry

internal fun everyday(): Album = devotionalAlbum(
    "everyday", "Everyday Prayers", "Mga Panalangin sa Araw-araw",
    listOf(
        reading(
            "morning-offering", "Morning Offering", "Pag-aalay sa Umaga",
            """
                Lord Jesus, thank You for the light of another day. Through the Immaculate Heart of Mary I offer You my prayers, my work, my joys and my troubles.

                I unite them with Your offering at every Mass today. Receive them for the forgiveness of sins, for the needs of Your Church and for the intentions of the Holy Father.

                Help me to love the first person I meet this morning and the last person I see tonight. Amen.
            """,
            """
                Panginoong Hesus, salamat po sa panibagong araw. Sa pamamagitan ng Kalinis-linisang Puso ni Maria, iniaalay ko sa Iyo ang aking mga panalangin, gawain, tuwa at hirap.

                Inilalakip ko ang mga ito sa Iyong paghahandog sa bawat Misa ngayong araw. Tanggapin Mo ang mga ito para sa ikapagpapatawad ng mga kasalanan, sa mga pangangailangan ng Iyong Simbahan at sa mga layunin ng Santo Papa.

                Turuan Mo akong magmahal mula sa unang taong makakasalubong ko ngayong umaga hanggang sa huling makikita ko mamayang gabi. Amen.
            """,
        ),
        angelus(),
        reading(
            "before-meals", "Grace Before Meals", "Bago Kumain",
            """
                Father, bless us and the food You give us. Bless the hands that grew it, brought it here and prepared it. Make us willing to share our table with those who are hungry. Through Christ our Lord. Amen.
            """,
            """
                Ama namin, pagpalain Mo kami at ang pagkaing kaloob Mo. Pagpalain Mo rin ang mga nagtanim, naghatid at naghanda nito. Matuto nawa kaming magbahagi sa mga nagugutom. Hinihiling namin ito sa pamamagitan ni Kristong aming Panginoon. Amen.
            """,
        ),
        reading(
            "after-meals", "Grace After Meals", "Pagkatapos Kumain",
            """
                We thank You, Lord, for this meal and for all Your gifts. Give us strength to serve one another. Remember those who once sat at this table with us and welcome them into Your peace. Amen.
            """,
            """
                Salamat po, Panginoon, sa aming pinagsaluhan at sa lahat ng Iyong biyaya. Bigyan Mo kami ng lakas upang maglingkod sa isa’t isa. Alalahanin Mo rin ang mga yumao na dati naming kasalo sa hapag. Patuluyin Mo sila sa Iyong kapayapaan. Amen.
            """,
        ),
        reading(
            "examination-of-conscience", "Examination of Conscience", "Pagsusuri ng Budhi",
            """
                Holy Spirit, help me look back on this day with honesty and trust.

                When did I sense God’s care? Let me pause and give thanks.

                Did I make time for prayer? Did I speak truthfully, keep my promises and treat others with respect?

                Whom did I hurt by what I said or left undone? What can I do to make amends?

                Lord Jesus, I am sorry for my sins. Give me the courage to ask forgiveness and to begin again. Amen.
            """,
            """
                Espiritu Santo, tulungan Mo akong balikan nang buong katapatan at pagtitiwala ang araw na ito.

                Kailan ko nadama ang pagkalinga ng Diyos? Sandali akong tatahimik upang magpasalamat.

                Naglaan ba ako ng oras sa panalangin? Nagsabi ba ako ng totoo, tumupad sa pangako at gumalang sa kapwa?

                Sino ang nasaktan ko sa aking sinabi o sa aking pagkukulang? Ano ang maaari kong gawin upang maituwid ito?

                Panginoong Hesus, pinagsisisihan ko ang aking mga kasalanan. Bigyan Mo ako ng lakas ng loob na humingi ng tawad at magsimulang muli. Amen.
            """,
        ),
        reading(
            "night-prayer", "Night Prayer", "Panalangin sa Gabi",
            """
                Father, I place this day in Your hands. Take care of the people I love, especially those far from home.

                Be close to those who cannot sleep, to those who work through the night and to those keeping watch at a bedside. Grant us rest in Your peace. Through Christ our Lord. Amen.
            """,
            """
                Ama, ipinagkakatiwala ko sa Iyo ang nagdaang araw. Ingatan Mo ang mga mahal ko sa buhay, lalo na ang mga malayo sa amin.

                Samahan Mo ang mga hindi makatulog, ang mga nagtatrabaho sa gabi at ang mga nagbabantay sa maysakit. Pagkalooban Mo kami ng payapang pahinga. Sa pamamagitan ni Kristong aming Panginoon. Amen.
            """,
        ),
    ),
)

// Repeat the whole prayer so the reader never has to leave the Angelus.
private fun angelus(): Entry {
    fun ave(language: Language) = hailMary.cues(language).joinToString(" ") { it.text }
    fun petition(language: Language) = prayForUs.cues(language).joinToString(" ") { it.text }
    val en = ave(Language.EN)
    val fil = ave(Language.FIL)
    return reading(
        "angelus", "The Angelus", "Ang Orasyon",
        """
            The Lord’s angel brought the news to Mary.
            And by the Holy Spirit she conceived.

            $en

            Here I am, the handmaid of the Lord.
            May it happen to me as you have said.

            $en

            And the Word became flesh.
            And He made His home among us.

            $en

            ${petition(Language.EN)}

            Let us pray.

            Lord, fill our hearts with Your grace. An angel brought us the news that Christ Your Son became man. Lead us through His suffering and His cross to the glory of His resurrection. We ask this through Christ our Lord. Amen.
        """.trimIndent(),
        """
            Ibinalita ng anghel ng Panginoon kay Maria.
            At naglihi siya sa kapangyarihan ng Espiritu Santo.

            $fil

            Narito ang lingkod ng Panginoon.
            Maganap nawa sa akin ang iyong sinabi.

            $fil

            At ang Salita ay nagkatawang-tao.
            At nanirahan Siya sa piling natin.

            $fil

            ${petition(Language.FIL)}

            Manalangin tayo.

            Panginoon, punuin Mo ng Iyong grasya ang aming mga puso. Sa pahayag ng anghel ay nalaman naming nagkatawang-tao si Kristong Anak Mo. Sa pamamagitan ng Kanyang pagpapakasakit at krus, akayin Mo kami sa kaluwalhatian ng Kanyang muling pagkabuhay. Hinihiling namin ito sa pamamagitan ni Kristong aming Panginoon. Amen.
        """.trimIndent(),
    )
}
