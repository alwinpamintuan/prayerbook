package prayerbook.devotions

import prayerbook.pack.Album
import prayerbook.pack.Guide
import prayerbook.pack.Occasion.*
import prayerbook.pack.ReadingLayout

internal fun confession(): Album = devotionalAlbum(
    "confession", "Preparing for Confession", "Paghahanda sa Kumpisal",
    listOf(
        reading(
            "examination", "Examination before Confession", "Pagsusuri ng Budhi Bago Magkumpisal",
            """
                Come, Holy Spirit. Help me see my thoughts, words, actions and omissions since my last confession. Give me the courage to be honest and to trust in God’s mercy.

                How have I loved God? Have I made time for prayer and Sunday Mass? Have I used God’s name to wound someone or to justify my own wishes?

                How have I treated the people at home? Have I listened to those in my care? Have I humiliated someone with a joke, an angry word or a long silence?

                Have I respected life and the dignity of each person, including my own? Have I been faithful to my commitments and chaste in my thoughts and actions?

                Have I been honest with money, time and the things entrusted to me? Have I kept what belongs to another, spread a rumor or let envy shape my words?

                Whose need did I see and pass by when I could have helped? Is there harm I can repair or a wrong I must stop doing?

                Father, I am sorry for the ways I have turned away from You. Help me tell the truth in Confession, make amends and begin again with Your grace. Amen.
            """,
            """
                Halina, Espiritu Santo. Tulungan Mo akong suriin ang aking mga iniisip, sinasabi, ginagawa at ipinagkukulang mula noong huli akong nagkumpisal. Bigyan Mo ako ng tapang na magtapat at magtiwala sa awa ng Diyos.

                Paano ko minahal ang Diyos? Naglaan ba ako ng oras sa pananalangin at pagsisimba tuwing Linggo? Ginamit ko ba ang pangalan ng Diyos upang manakit o upang maipilit ang sariling kagustuhan?

                Paano ko pinakitunguhan ang mga kasama ko sa bahay? Pinakinggan ko ba ang mga nasa pangangalaga ko? May pinahiya ba ako sa pagbibiro, pagsigaw o matagal na hindi pagkibo?

                Iginalang ko ba ang buhay at dangal ng bawat tao, pati na ang sarili ko? Naging tapat ba ako sa aking mga pangako at malinis sa isip at gawa?

                Naging tapat ba ako sa paggamit ng salapi, oras at mga bagay na ipinagkatiwala sa akin? Inangkin ko ba ang sa iba? Nagkalat ba ako ng tsismis o nagsalita nang dahil sa inggit?

                Sino ang nakita kong nangangailangan ngunit nilampasan ko kahit kaya ko siyang tulungan? May pinsala ba akong dapat ayusin o maling gawa na kailangang itigil?

                Ama, pinagsisisihan ko ang mga pagkakataong tinalikuran Kita. Tulungan Mo akong magtapat sa Kumpisal, ituwid ang aking mga pagkakamali at magsimulang muli sa tulong ng Iyong biyaya. Amen.
            """,
            Guide(listOf(FORGIVENESS), layout = ReadingLayout.STEPS, privateReading = true),
        ),
        reading(
            "confession-guide", "How to Go to Confession", "Gabay sa Pagkukumpisal",
            """
                Before you go, ask God to help you remember your sins and turn away from them. If it has been a long time, you can ask the priest to guide you through the sacrament.

                When the priest welcomes you, make the Sign of the Cross. Tell him roughly how long it has been since your last confession, or that this is your first. He may read a short passage of Scripture.

                Tell the priest your own sins honestly. Include every grave sin you remember that you have yet to confess. Say what you did and how often, as best you can recall. If you are unsure, ask him for help.

                Listen to the priest’s counsel and accept the penance he gives you. If you do not understand it or cannot do it, tell him before you leave.

                When invited, pray an Act of Contrition. Tell God you are sorry for your sins and that, with His help, you intend to turn away from them.

                Listen as the priest gives absolution. Respond “Amen.” After the dismissal, give thanks to God, do your penance and take a first step toward repairing any harm.
            """,
            """
                Bago magtungo sa pari, hilingin sa Diyos na tulungan kang alalahanin at talikuran ang iyong mga kasalanan. Kung matagal ka nang hindi nagkukumpisal, maaari mong hilingin sa pari na gabayan ka sa pagtanggap ng sakramento.

                Pagbati sa iyo ng pari, mag-antanda ng Krus. Sabihin kung gaano na katagal mula nang huli kang magkumpisal, o kung ito ang unang pagkakataon mo. Maaaring bumasa ang pari ng maikling sipi sa Banal na Kasulatan.

                Matapat na sabihin sa pari ang sarili mong mga kasalanan. Isama ang lahat ng naaalala mong mabibigat na kasalanang hindi mo pa naipagkumpisal. Sabihin kung ano ang ginawa mo at kung ilang beses, sa abot ng iyong alaala. Kung nag-aalinlangan ka, magpatulong sa pari.

                Pakinggan ang payo ng pari at tanggapin ang ibibigay niyang penitensiya. Kung hindi mo ito nauunawaan o hindi mo kayang tuparin, sabihin sa kanya bago ka umalis.

                Kapag hiniling ng pari, dasalin ang Panalangin ng Pagsisisi. Sabihin sa Diyos na pinagsisisihan mo ang iyong mga kasalanan at ipinapasiya mong talikuran ang mga ito sa tulong Niya.

                Pakinggan ang pari sa pagbibigay niya ng absolusyon. Tumugon ng “Amen.” Pagkaalis mo, magpasalamat sa Diyos, tuparin ang iyong penitensiya at simulang ituwid ang pinsalang nagawa mo.
            """,
            Guide(listOf(FORGIVENESS), layout = ReadingLayout.STEPS, privateReading = true),
        ),
        reading(
            "after-confession", "Thanksgiving after Confession", "Pasasalamat Pagkatapos Magkumpisal",
            """
                Merciful Father, thank You for welcoming me home and reconciling me to You and to Your Church.

                When I face the same temptation again, remind me that I can turn to You. Give me the courage to do my penance, to return what I owe and to speak the apology I have put off.

                As I have received Your mercy, help me show mercy to others. Through Christ our Lord. Amen.
            """,
            """
                Amang mahabagin, salamat sa muli Mong pagtanggap sa akin at sa pakikipagkasundo ko sa Iyo at sa Iyong Simbahan.

                Kapag naharap akong muli sa dating tukso, ipaalala Mo sa akin na maaari akong lumapit sa Iyo. Bigyan Mo ako ng tapang na tuparin ang aking penitensiya, bayaran ang pagkakautang ko at humingi na ng tawad sa taong nasaktan ko.

                Kung paanong kinahabagan Mo ako, tulungan Mo rin akong mahabag sa aking kapwa. Sa pamamagitan ni Kristong aming Panginoon. Amen.
            """,
            Guide(listOf(FORGIVENESS, GRATITUDE), privateReading = true),
        ),
    ),
    attribution = "Private preparation and thanksgiving. Original reflections on the Catechism of the Catholic Church, 1450–1460 and 1480.",
)
