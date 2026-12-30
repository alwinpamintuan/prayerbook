package prayerbook.devotions

import prayerbook.core.Language
import prayerbook.core.sign
import prayerbook.pack.Album
import prayerbook.pack.Entry
import prayerbook.pack.Guide
import prayerbook.pack.Occasion.*
import prayerbook.pack.ReadingLayout
import prayerbook.pack.Rhythm
import prayerbook.pack.SeriesDay

internal fun departed(): Album = devotionalAlbum(
    "departed", "For the Departed", "Para sa mga Yumao",
    listOf(
        reading(
            "wake", "At a Wake", "Sa Burol",
            """
                In the name of the Father, and of the Son, and of the Holy Spirit.
                Amen.

                Let us speak the name of our loved one and keep a moment of silence.
                Lord, You have known this name from the beginning.

                Jesus, You wept at the grave of Your friend Lazarus.
                Stay with us as we weep for the one we love.

                Father, for every kindness we received through this life,
                we give You thanks.

                For the wrongs our loved one did and the good left undone,
                we ask Your mercy, Lord.

                For relatives far away and those who keep watch through the night,
                we ask Your comfort, Lord.

                When the chairs have been put away and the house is quiet again,
                help us remember to come back and visit.

                Grant eternal rest to our loved one, O Lord.
                Let Your light shine forever upon our dear one.

                May the faithful departed rest in peace through the mercy of God.
                Amen.
            """,
            """
                Sa ngalan ng Ama, at ng Anak, at ng Espiritu Santo.
                Amen.

                Banggitin natin ang pangalan ng ating mahal na yumao at sandali tayong manahimik.
                Panginoon, noon pa ma’y kilala Mo na siya sa pangalan.

                Hesus, lumuha Ka sa libingan ng kaibigan Mong si Lazaro.
                Samahan Mo kami sa pagluha para sa aming mahal sa buhay.

                Ama, sa bawat kabutihang tinanggap namin sa pamamagitan niya,
                pinasasalamatan Ka namin.

                Sa mga kasalanan niya at sa mga kabutihang hindi niya nagawa,
                kahabagan Mo siya, Panginoon.

                Sa mga kamag-anak na nasa malayo at sa mga nagpupuyat sa pagbabantay,
                ipagkaloob Mo ang Iyong pagdamay, Panginoon.

                Kapag naitabi na ang mga upuan at tahimik na muli ang bahay,
                ipaalala Mo sa aming bumalik at dumalaw.

                Pagkalooban Mo siya, Panginoon, ng kapahingahang walang hanggan.
                Tanglawan Mo siya ng liwanag na walang katapusan.

                Sa awa ng Diyos, mamayapa nawa ang mga kaluluwa ng mga yumao.
                Amen.
            """,
            Guide(listOf(DEPARTED, FAMILY), layout = ReadingLayout.RESPONSES),
        ),
        pasiyam(
            1, "A name we love", "Pangalang mahal sa amin",
            "In the quiet, we say the name we have called so many times. Father, You loved this person before any of us knew how to say that name. Receive our dear one into Your care.",
            "Sa katahimikan, binabanggit namin ang pangalang kay dalas naming tawagin. Ama, minahal Mo na siya bago pa namin natutuhang bigkasin ang kanyang pangalan. Kupkupin Mo siya.",
        ),
        pasiyam(
            2, "A gift we received", "Isang kaloob sa amin",
            "We remember one small kindness that made an ordinary day easier. Thank You, Lord, for the good You did through our loved one. May that kindness live on in what we do for one another.",
            "Naaalala namin ang isang munting kabutihang nagpagaan ng aming araw. Salamat, Panginoon, sa kabutihang ipinadama Mo sa amin sa pamamagitan niya. Maipagpatuloy nawa namin ito sa pagkalinga sa isa’t isa.",
        ),
        pasiyam(
            3, "Mercy", "Awa",
            "God of mercy, You know the whole story of the one we mourn, even the struggles we never saw. Forgive every sin and cleanse our dear one of all that still stands in the way of seeing You.",
            "Diyos na mahabagin, batid Mo ang buong buhay ng aming yumao, pati ang mga pagtitiis na hindi namin nakita. Patawarin Mo ang kanyang mga kasalanan. Linisin Mo siya sa anumang humahadlang pa sa pagharap niya sa Iyo.",
        ),
        pasiyam(
            4, "The words left unsaid", "Mga salitang hindi nasabi",
            "Jesus, we bring You the apology or the word of thanks we wish we could still offer. Have mercy on our loved one and on us. Begin to heal the wounds we find hard to speak about.",
            "Hesus, sa Iyo namin ipinagkakatiwala ang paghingi ng tawad o pasasalamat na sana’y nasabi pa namin. Kahabagan Mo siya at kaming naiwan. Hilumin Mo ang mga sugat na mahirap pa naming ikuwento.",
        ),
        pasiyam(
            5, "The family at home", "Ang pamilyang naiwan",
            "Lord, grant our loved one peace. Sit with those who now wake up alone or set one fewer place at the table. Give us the patience to listen when the same story is told again.",
            "Panginoon, pagkalooban Mo ng kapayapaan ang aming yumao. Samahan Mo ang nagigising nang mag-isa at ang nagbabawas ng isang pinggan sa hapag. Matuto nawa kaming makinig kahit paulit-ulit ang kuwento.",
        ),
        pasiyam(
            6, "Those who could not come", "Mga hindi nakauwi",
            "Father, some of us said goodbye over a phone. Some never had the chance. Gather our voices in prayer, wherever we are, and welcome the one we miss into Your light.",
            "Ama, ang ilan sa amin ay sa telepono lamang nakapagpaalam. Ang iba’y hindi na nakapagpaalam. Saanman kami naroroon, pag-isahin Mo kami sa panalangin at tanggapin sa Iyong liwanag ang aming minamahal.",
        ),
        pasiyam(
            7, "Those who cared", "Mga nag-aruga",
            "Jesus, remember those who kept watch, prepared food and made room in their day to visit. Give them rest in their weariness. Bring the one they cared for into the joy of Your presence.",
            "Hesus, alalahanin Mo ang mga nagbantay, naghanda ng pagkain at naglaan ng oras para dumalaw. Pagkalooban Mo sila ng pahinga at ihatid sa ligaya ng Iyong piling ang kanilang inaruga.",
        ),
        pasiyam(
            8, "All who have died", "Lahat ng pumanaw",
            "Lord, as we pray for our own beloved dead, we remember those whose graves no one visits and those whose names are lost to us. May each find a home with You.",
            "Panginoon, sa pagdarasal namin para sa aming mga mahal na yumao, ginugunita rin namin ang mga walang dumadalaw sa puntod at ang mga hindi na namin matandaan ang pangalan. Kupkupin Mo silang lahat sa Iyong tahanan.",
        ),
        pasiyam(
            9, "Hope in the Resurrection", "Pag-asa sa muling pagkabuhay",
            "Risen Jesus, as we end these nine days, we entrust our loved one to You again. Let us keep praying for the dead and looking after the living until the day You gather us together.",
            "Hesus na muling nabuhay, sa pagtatapos ng siyam na araw na ito, muli naming ipinagkakatiwala sa Iyo ang aming yumao. Patuloy nawa naming ipagdasal ang mga patay at kalingain ang mga buhay hanggang sa araw na tipunin Mo kaming muli.",
        ),
        reading(
            "fortieth-day", "On the Fortieth Day", "Sa Ikaapatnapung Araw",
            """
                Forty days have passed, Lord, and we still turn to share a piece of news with the one we miss. We bring You our longing today.

                Forgive our loved one every sin and grant eternal rest. When the world expects us to have finished grieving, help us to be gentle with each other.

                Father, keep us united in the hope of the resurrection, through Christ our Lord. Amen.
            """,
            """
                Apatnapung araw na ang lumipas, Panginoon. Napapalingon pa rin kami para sana’y magbalita sa aming minamahal. Inilalapit namin sa Iyo ang aming pangungulila.

                Patawarin Mo ang kanyang mga kasalanan at pagkalooban siya ng kapahingahang walang hanggan. Kapag inaasahan ng iba na tapos na ang aming pagluluksa, matuto nawa kaming magdamayan.

                Ama, pag-isahin Mo kami sa pag-asa sa muling pagkabuhay, sa pamamagitan ni Kristong aming Panginoon. Amen.
            """,
            Guide(listOf(DEPARTED, FAMILY)),
        ),
        reading(
            "anniversary", "First Death Anniversary", "Babang-luksa",
            """
                Father, a year has passed since our loved one died. As we gather again, we pause to remember a word, a habit or a gesture we still hold dear.

                We thank You for the life we shared. In Your mercy bring our loved one into the fullness of life with You.

                Help us make time for someone who has spent much of this year alone. We ask this through Christ our Lord. Amen.
            """,
            """
                Ama, isang taon na mula nang pumanaw ang aming mahal sa buhay. Sa muli naming pagtitipon, sandali naming ginugunita ang isang salita, nakagawian o kilos niya na mahalaga pa rin sa amin.

                Salamat sa panahong pinagsamahan namin. Sa Iyong awa, ipagkaloob Mo sa kanya ang ganap na buhay sa Iyong piling.

                Tulungan Mo kaming maglaan ng panahon para sa madalas mapag-isa nitong nakaraang taon. Hinihiling namin ito sa pamamagitan ni Kristong aming Panginoon. Amen.
            """,
            Guide(listOf(DEPARTED, GRATITUDE)),
        ),
        reading(
            "undas", "Undas · At the Graveside", "Undas · Sa Puntod",
            """
                God of the living, You know every name we have come to remember. Forgive our loved ones and grant them eternal rest.

                We pray also for those buried here whose families cannot come. Let Your light shine on them all. Through Christ our Lord. Amen.
            """,
            """
                Diyos ng mga buhay, kilala Mo sa pangalan ang bawat isa sa aming ginugunita. Patawarin Mo ang aming mga mahal na yumao at pagkalooban sila ng kapahingahang walang hanggan.

                Ipinagdarasal din namin ang mga nakahimlay dito na hindi madalaw ng kanilang pamilya. Tanglawan Mo silang lahat ng Iyong liwanag. Sa pamamagitan ni Kristong aming Panginoon. Amen.
            """,
            Guide(listOf(DEPARTED), rhythm = Rhythm.UNDAS),
        ),
    ),
    attribution = "Original household prayers for Filipino customs. See CBCP, Katekistang Agapay-Alagad, p. 105. The wake recalls John 11 and Eternal Rest.",
)

private fun pasiyam(number: Int, en: String, fil: String, prayerEn: String, prayerFil: String): Entry =
    reading(
        "pasiyam-$number", "Pasiyam $number · $en", "Pasiyam $number · $fil",
        sign.cues(Language.EN).single().text + "\n\n" +
            "$prayerEn\n\nGrant our loved one eternal rest, O Lord. Let Your light shine forever upon our dear one. Amen.",
        sign.cues(Language.FIL).single().text + "\n\n" +
            "$prayerFil\n\nPagkalooban Mo siya, Panginoon, ng kapahingahang walang hanggan. Tanglawan Mo siya ng liwanag na walang katapusan. Amen.",
        Guide(listOf(DEPARTED), day = SeriesDay("pasiyam", "Pasiyam", "Pasiyam", number, 9)),
    )
