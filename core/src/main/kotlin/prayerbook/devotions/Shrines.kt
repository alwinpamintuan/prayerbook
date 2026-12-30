package prayerbook.devotions

import prayerbook.pack.Album
import prayerbook.pack.Entry
import prayerbook.pack.Guide
import prayerbook.pack.Occasion.*
import prayerbook.pack.ReadingLayout
import prayerbook.pack.Rhythm
import prayerbook.pack.SeriesDay

/** Original family devotions. The Friday prayer and the nine days before the feast have separate identities. */
internal fun shrines(): Album = devotionalAlbum(
    "shrines", "Shrine Devotions at Home", "Mga Debosyon sa Tahanan",
    listOf(
        reading(
            "baclaran", "Baclaran · Our Mother of Perpetual Help", "Baclaran · Ina ng Laging Saklolo",
            """
                This Wednesday we join in spirit the families who come to Baclaran.
                Mother of Perpetual Help, pray for us.

                Mary, the Child in your arms holds tightly to your hand.
                Teach us to turn to Jesus when we are afraid.

                We pause to remember a prayer that has been answered.
                With you, Mary, we give thanks to the Lord.

                We bring to your Son the need we find hardest to speak of.
                Mother of Perpetual Help, pray for us.

                For those waiting at a hospital door or far from home,
                Mother of Perpetual Help, pray for us.

                For parents who do not yet know how to provide for tomorrow,
                Mother of Perpetual Help, pray for us.

                Mary, at Cana you noticed what was missing at the feast.
                Help us notice what a neighbor needs today.

                Jesus, hear the prayers we bring through the intercession of Your mother.
                Give us the grace to do as You ask. Amen.
            """,
            """
                Ngayong Miyerkules, nakikiisa tayo sa panalangin ng mga pamilyang dumudulog sa Baclaran.
                Ina ng Laging Saklolo, ipanalangin mo kami.

                Maria, mahigpit ang kapit sa iyong kamay ng Sanggol na iyong karga.
                Turuan mo kaming lumapit kay Hesus kapag kami’y natatakot.

                Sandali nating alalahanin ang isang panalanging dininig ng Diyos.
                Kasama mo, Maria, nagpapasalamat kami sa Panginoon.

                Idinudulog namin sa iyong Anak ang pangangailangang hirap kaming sabihin.
                Ina ng Laging Saklolo, ipanalangin mo kami.

                Para sa mga naghihintay sa ospital o nasa malayo sa kanilang pamilya,
                Ina ng Laging Saklolo, ipanalangin mo kami.

                Para sa mga magulang na hindi pa alam kung saan kukunin ang ikabubuhay bukas,
                Ina ng Laging Saklolo, ipanalangin mo kami.

                Maria, sa kasalan sa Cana ay napansin mong naubos ang alak.
                Tulungan mo kaming mapansin ang kailangan ng aming kapwa ngayon.

                Hesus, dinggin Mo ang aming mga dalangin sa tulong ng panalangin ng Iyong Ina.
                Pagkalooban Mo kami ng biyayang makasunod sa kalooban Mo. Amen.
            """,
            Guide(listOf(DEVOTIONS, FAMILY, HEALING), Rhythm.WEDNESDAY, ReadingLayout.RESPONSES),
        ),
        reading(
            "quiapo", "Quiapo · Jesus Nazareno", "Quiapo · Poong Hesus Nazareno",
            """
                On this Friday we join our prayer at home to the prayers of the faithful in Quiapo.
                Jesus Nazareno, have mercy on us.

                Lord, You bore the weight of the cross for love of us.
                We lay before You the burden we carry today.

                For the worker setting out before dawn and the one still seeking work,
                Jesus Nazareno, walk with them.

                For the sick who long to visit Your shrine and those who stay home to care for them,
                Jesus Nazareno, stay by their side.

                For those who have fallen back into an old sin and are afraid to begin again,
                Jesus Nazareno, raise them up.

                Simon of Cyrene put his shoulder to Your cross.
                Show us whose load we can lighten today.

                Lord, bring our families through suffering into the hope of Your resurrection.
                We place our trust in You, Jesus Nazareno. Amen.
            """,
            """
                Ngayong Biyernes, iniuugnay natin ang dasal sa ating tahanan sa panalangin ng mga deboto sa Quiapo.
                Poong Hesus Nazareno, maawa Ka sa amin.

                Panginoon, pinasan Mo ang krus dahil sa pag-ibig Mo sa amin.
                Inilalapit namin sa Iyo ang pasanin namin ngayon.

                Para sa maagang bumabangon upang pumasok sa trabaho at sa naghahanap pa ng hanapbuhay,
                Poong Hesus Nazareno, samahan Mo sila sa daan.

                Para sa mga maysakit na sabik dumalaw sa Iyong dambana at sa mga nag-aaruga sa kanila sa bahay,
                Poong Hesus Nazareno, manatili Ka sa kanilang tabi.

                Para sa mga muling nahulog sa dating kasalanan at takot magsimulang muli,
                Poong Hesus Nazareno, ibangon Mo sila.

                Tumulong si Simon na taga-Cirene sa pagpasan ng Iyong krus.
                Ipakita Mo sa amin kung kaninong pasan ang mapagagaan namin ngayon.

                Panginoon, sa gitna ng pagdurusa, pag-alabin Mo sa aming pamilya ang pag-asa sa Iyong muling pagkabuhay.
                Sa Iyo kami nagtitiwala, Poong Hesus Nazareno. Amen.
            """,
            Guide(listOf(DEVOTIONS, WORK, FORGIVENESS), Rhythm.FRIDAY, ReadingLayout.RESPONSES),
        ),
        reading(
            "cebu", "Cebu · Friday with the Santo Niño", "Cebu · Biyernes kasama ang Santo Niño",
            """
                This Friday we remember the pilgrims who come to the Santo Niño in Cebu.
                Holy Child Jesus, be welcome in our home.

                Jesus, You entrusted Yourself to Mary and Joseph.
                Teach us to be worthy of a child’s trust.

                For children growing up far from one or both parents,
                Santo Niño, surround them with faithful care.

                For a child who fears going to school or returning home,
                Santo Niño, send someone who will listen and protect.

                For grandparents who begin another day of looking after little ones,
                Santo Niño, renew their strength.

                For the times we have been too busy to hear what a child was trying to say,
                Santo Niño, forgive us and help us make time today.

                Son of God, You made Yourself small enough to be held in our arms.
                Make our home a place of peace for the little ones You love. Amen.
            """,
            """
                Ngayong Biyernes, ginugunita natin ang mga namamanata sa Santo Niño sa Cebu.
                Batang Hesus, malugod Ka naming tinatanggap sa aming tahanan.

                Hesus, ipinagkatiwala Mo ang Iyong sarili kina Maria at Jose.
                Turuan Mo kaming maging karapat-dapat sa tiwala ng isang bata.

                Para sa mga batang lumalaki nang malayo sa ama o ina o sa kanilang dalawa,
                Santo Niño, palibutan Mo sila ng mga taong tapat na mag-aaruga sa kanila.

                Para sa batang takot pumasok sa paaralan o umuwi sa bahay,
                Santo Niño, magpadala Ka ng makikinig at magtatanggol sa kanya.

                Para sa mga lolo at lola na maghapon na namang mag-aalaga ng mga apo,
                Santo Niño, panibaguhin Mo ang kanilang lakas.

                Sa mga pagkakataong naging abala kami at hindi napakinggan ang sinasabi ng isang bata,
                Santo Niño, patawarin Mo kami at tulungan kaming maglaan ng oras ngayon.

                Anak ng Diyos, nagpakaliit Ka upang makarga Ka namin.
                Maging payapa nawa ang aming tahanan para sa maliliit na mahal Mo. Amen.
            """,
            Guide(listOf(DEVOTIONS, FAMILY, PROTECTION), Rhythm.FRIDAY, ReadingLayout.RESPONSES),
        ),
        reading(
            "first-friday", "First Friday · Sacred Heart of Jesus", "Unang Biyernes · Mahal na Puso ni Hesus",
            """
                Lord Jesus, on this first Friday I remember Your heart pierced on the cross. You loved us to the end. In silence I let myself be loved by You.

                I recall a time I met Your love with indifference, perhaps in the face of someone who needed me. Jesus, I am sorry. Show me how to make amends.

                Today I offer You a small act of love in reparation. Whom can I visit, forgive or serve?

                Sacred Heart of Jesus, make my heart more like Yours. Keep me close to You in the Eucharist and faithful in the care of my neighbor. Amen.
            """,
            """
                Panginoong Hesus, ngayong unang Biyernes ay ginugunita ko ang Iyong pusong tinusok ng sibat noong Ikaw ay nasa krus. Minahal Mo kami hanggang wakas. Sa katahimikan, binubuksan ko ang puso ko sa Iyong pagmamahal.

                Naaalala ko ang pagkakataong ipinagwalang-bahala ko ang Iyong pag-ibig, marahil nang may lumapit sa akin na nangangailangan. Hesus, pinagsisisihan ko ito. Ipakita Mo sa akin kung paano makababawi.

                Bilang pagbabayad-puri, iniaalay ko sa Iyo ngayon ang isang munting gawa ng pag-ibig. Sino ang madadalaw, mapapatawad o mapaglilingkuran ko?

                Mahal na Puso ni Hesus, gawin Mong katulad ng sa Iyo ang puso ko. Ilapit Mo ako sa Iyo sa Eukaristiya at tulungan Mo akong maging tapat sa pagkalinga sa kapwa. Amen.
            """,
            Guide(listOf(DEVOTIONS, FORGIVENESS), Rhythm.FIRST_FRIDAY, ReadingLayout.STEPS),
        ),
        reading(
            "first-saturday", "First Saturday · Immaculate Heart of Mary", "Unang Sabado · Kalinis-linisang Puso ni Maria",
            """
                Mary, on this first Saturday I remember how you kept the events of Jesus’ life in your heart. Help me stay with one mystery of the Rosary today.

                I picture the people in this mystery. What does Jesus do for them? I pause to notice what I might have passed over in a hurry.

                Mother of Jesus, I offer this time of prayer in reparation for the offenses against your Immaculate Heart. Pray that I may turn away from sin and draw closer to your Son.

                Mary, when I leave this quiet place, help me remember what Jesus has shown me. Lead me to Him in the sacraments and help me follow Him at home. Amen.
            """,
            """
                Maria, ngayong unang Sabado ay inaalala ko kung paano mo iningatan sa iyong puso ang mga nangyari sa buhay ni Hesus. Samahan mo ako sa pagninilay sa isang misteryo ng Rosaryo ngayon.

                Inilalarawan ko sa isip ko ang mga taong naroon sa misteryong ito. Ano ang ginagawa ni Hesus para sa kanila? Sandali akong mananahimik upang mapansin ang maaaring nalampasan ko sa pagmamadali.

                Ina ni Hesus, iniaalay ko ang oras na ito ng panalangin bilang pagbabayad-puri sa mga pagkakasala laban sa iyong Kalinis-linisang Puso. Ipanalangin mo akong tumalikod sa kasalanan at mapalapit sa iyong Anak.

                Maria, pag-alis ko sa tahimik na lugar na ito, tulungan mo akong maalala ang ipinakita sa akin ni Hesus. Akayin mo ako sa Kanya sa mga sakramento at tulungan mo akong sumunod sa Kanya sa aming tahanan. Amen.
            """,
            Guide(listOf(DEVOTIONS, PEACE), Rhythm.FIRST_SATURDAY, ReadingLayout.STEPS),
        ),
        holyChild(
            1, "A place for the Child", "Lugar para sa Sanggol",
            "At Bethlehem, Mary laid You in a manger. Make room in our day for someone who has been waiting for a little of our time.",
            "Sa Betlehem, inihiga Ka ni Maria sa sabsaban. Tulungan Mo kaming maglaan ng sandali para sa matagal nang naghihintay ng kaunting oras namin.",
        ),
        holyChild(
            2, "Shepherds on watch", "Mga pastol na nagbabantay",
            "Shepherds heard the good news while keeping watch at night. Remember the people at work while our family sleeps. Bring them safely home.",
            "Habang nagbabantay sa gabi, narinig ng mga pastol ang mabuting balita. Alalahanin Mo ang mga nagtatrabaho habang natutulog ang aming pamilya. Pauwiin Mo silang ligtas.",
        ),
        holyChild(
            3, "Mary’s heart", "Puso ni Maria",
            "Mary kept the shepherds’ words in her heart. Teach us to listen to a child all the way to the end of a story before we answer.",
            "Iningatan ni Maria sa kanyang puso ang sinabi ng mga pastol. Turuan Mo kaming pakinggan hanggang dulo ang kuwento ng isang bata bago kami sumagot.",
        ),
        holyChild(
            4, "The gifts of the Magi", "Mga handog ng mga pantas",
            "The wise men opened their treasures before You. Show us one thing we have been keeping for ourselves that could answer a neighbor’s need.",
            "Binuksan ng mga pantas ang kanilang mga kayamanan sa Iyong harapan. Ipakita Mo sa amin kung ano sa mga itinatabi namin para sa sarili ang makatutugon sa pangangailangan ng kapwa.",
        ),
        holyChild(
            5, "A family in flight", "Pamilyang lumikas",
            "Joseph took You and Mary to safety in Egypt. Stay with families who have had to leave in the night. Help us welcome them when they arrive with very little.",
            "Dinala Ka ni Jose sa Ehipto kasama si Maria upang ilayo Ka sa panganib. Samahan Mo ang mga pamilyang napilitang lumikas sa gabi. Tulungan Mo kaming tanggapin sila sa kanilang pagdating, gaano man kakaunti ang dala nila.",
        ),
        holyChild(
            6, "In Simeon’s arms", "Sa mga bisig ni Simeon",
            "Simeon took You in his arms and blessed God. Give the older people in our family the joy of time together with the young.",
            "Kinarga Ka ni Simeon at nagpuri siya sa Diyos. Pagkalooban Mo ang mga nakatatanda sa aming pamilya ng ligayang makasama ang mga bata.",
        ),
        holyChild(
            7, "Anna’s prayer", "Panalangin ni Ana",
            "Anna gave thanks when she saw You in the Temple. Bless those who have prayed for us through the years. Help us tell them how much their prayers mean to us.",
            "Nagpasalamat si Ana nang makita Ka sa Templo. Pagpalain Mo ang mga nagdasal para sa amin sa loob ng maraming taon. Masabi nawa namin sa kanila kung gaano kahalaga sa amin ang kanilang panalangin.",
        ),
        holyChild(
            8, "A long search", "Mahabang paghahanap",
            "Mary and Joseph searched for You in sorrow. Give courage to those waiting for news of a missing loved one. Show us how to stand beside them.",
            "Balisa sina Maria at Jose habang hinahanap Ka. Palakasin Mo ang loob ng mga naghihintay ng balita tungkol sa nawawalang mahal sa buhay. Ipakita Mo sa amin kung paano sila dadamayan.",
        ),
        holyChild(
            9, "Growing in Nazareth", "Paglaki sa Nazaret",
            "You grew in wisdom in the home of Mary and Joseph. As these nine days end, let our love for You grow in the small tasks we do for each other.",
            "Lumago Ka sa karunungan sa tahanan nina Maria at Jose. Sa pagtatapos ng siyam na araw na ito, lumago nawa ang pag-ibig namin sa Iyo sa maliliit na paglilingkod namin sa isa’t isa.",
        ),
    ),
    attribution = "Original household prayers inspired by Baclaran, Quiapo, Cebu and the two Hearts. The nine days draw on Matthew 2 and Luke 2. No official shrine edition.",
)

private fun holyChild(number: Int, en: String, fil: String, prayerEn: String, prayerFil: String): Entry =
    reading(
        "santo-nino-$number", "Santo Niño $number · $en", "Santo Niño $number · $fil",
        "Señor Santo Niño, Son of the living God, hear our prayer today.\n\n" +
            "$prayerEn\n\nChild Jesus, help us love You in the smallest among us. Amen.",
        "Señor Santo Niño, Anak ng Diyos na buhay, dinggin Mo ang aming dasal ngayon.\n\n" +
            "$prayerFil\n\nBatang Hesus, tulungan Mo kaming mahalin Ka sa pinakamaliit sa amin. Amen.",
        Guide(
            listOf(DEVOTIONS),
            day = SeriesDay("santo-nino", "Novena to the Santo Niño", "Nobena sa Santo Niño", number, 9),
        ),
    )
