package prayerbook.devotions

import prayerbook.pack.Album
import prayerbook.pack.Entry

internal fun filipino(): Album = devotionalAlbum(
    "filipino", "Filipino Devotions", "Mga Debosyong Pilipino",
    listOf(
        reading(
            "santo-nino", "Santo Niño", "Santo Niño",
            """
                Señor Santo Niño, Child Jesus, You let Mary carry You in her arms. I bring You the children of our family, calling each one to mind.

                Watch over the child who is ill, the child who is frightened and the child who goes unheard. Teach us to listen patiently, to keep our promises and to make our homes safe for them.

                Holy Child, when I am afraid, help me trust the Father as You did. Amen.
            """,
            """
                Señor Santo Niño, Batang Hesus, nagpabuhat Ka sa mga bisig ni Maria. Isa-isa kong inaalala at ipinagkakatiwala sa Iyo ang mga bata sa aming pamilya.

                Bantayan Mo ang mga batang may sakit, natatakot o walang makausap. Turuan Mo kaming makinig nang may tiyaga, tumupad sa pangako at tiyaking ligtas sila sa aming tahanan.

                Mahal na Santo Niño, kapag ako naman ang natatakot, tulungan Mo akong magtiwala sa Ama gaya Mo. Amen.
            """,
        ),
        reading(
            "jesus-nazareno", "Jesus Nazareno", "Poong Hesus Nazareno",
            """
                Lord Jesus of Nazareth, I see You bowed beneath the weight of the cross. You know the burden I have carried here.

                Stay with me when my strength fails. Give me the humility to let someone help me, as Simon helped You on the way to Calvary.

                Show me whose burden I can lighten today. May I recognize Your face in theirs. Amen.
            """,
            """
                Poong Hesus Nazareno, nakikita Kitang nakayuko sa bigat ng krus. Batid Mo ang pasaning dala ko sa paglapit sa Iyo.

                Samahan Mo ako kapag nanghihina na ako. Turuan Mo akong magpakumbaba at tumanggap ng tulong, gaya ng pagtanggap Mo sa tulong ni Simon sa daan patungong Kalbaryo.

                Ipakita Mo sa akin kung kaninong pasanin ang maaari kong pagaanin ngayon. Makilala ko nawa ang Iyong mukha sa aking kapwa. Amen.
            """,
        ),
        reading(
            "perpetual-help", "Our Mother of Perpetual Help", "Ina ng Laging Saklolo",
            """
                Mother of Perpetual Help, I see the little hands of Jesus holding yours. I come to you with a worry that I find hard to put into words.

                Bring my prayer to your Son. Ask Him to give me wisdom in the choice before me and patience while I wait.

                Mary, keep me close to Jesus. Help me reach out to someone who needs a hand today. Amen.
            """,
            """
                Ina ng Laging Saklolo, nakikita ko ang maliliit na kamay ni Hesus na nakakapit sa iyong kamay. Lumalapit ako sa iyo dala ang alalahaning hindi ko masabi.

                Idulog mo sa iyong Anak ang aking dalangin. Hilingin mo sa Kanya na bigyan ako ng karunungan sa pagpapasiya at ng tiyaga sa paghihintay.

                Maria, ilapit mo ako kay Hesus. Tulungan mo akong umalalay sa kapwang nangangailangan ngayon. Amen.
            """,
        ),
        simbangGabi(
            1, "An early start", "Maagang paggising",
            "Before the day fills with errands, there is a moment when the house is still. What would I like to tell God first?",
            "Tahimik pa ang bahay bago magsimula ang mga gawain. Ano ang gusto kong unang sabihin sa Diyos?",
            "Lord Jesus, here I am. I give You these first quiet minutes and all that will follow. Amen.",
            "Panginoong Hesus, narito ako. Iniaalay ko sa Iyo ang sandaling ito ng katahimikan at ang buong maghapon. Amen.",
        ),
        simbangGabi(
            2, "A light in the window", "Parol sa bintana",
            "A parol shines out toward the street. Who might need a sign that someone is waiting for them?",
            "Ang liwanag ng parol sa bintana ay umaabot hanggang sa daan. Sino kaya ang kailangang makadamang may naghihintay sa kanya?",
            "Jesus, light of the world, remind me to call someone who may feel forgotten this Christmas. Amen.",
            "Hesus, ilaw ng sanlibutan, ipaalala Mo sa akin na tawagan ang isang taong maaaring makadamang nakalimutan na siya ngayong Pasko. Amen.",
        ),
        simbangGabi(
            3, "Mary’s visit", "Ang pagdalaw ni Maria",
            "Mary went to Elizabeth in the hill country. A visit can make a long day bearable for someone who is ill or alone.",
            "Dinayo ni Maria si Elisabet sa kabundukan. Ang isang pagdalaw ay nakapagpapagaan ng loob ng maysakit o nag-iisa.",
            "Lord, help me make time to visit. Give me the patience to stay and listen. Amen.",
            "Panginoon, tulungan Mo akong maglaan ng panahon para dumalaw at matiyagang makinig. Amen.",
        ),
        simbangGabi(
            4, "Quiet work", "Tahimik na paglilingkod",
            "Someone opened the church doors and swept the floor before the first people arrived. Whose work have I taken for granted?",
            "May nagbukas ng pinto at nagwalis sa simbahan bago pa dumating ang mga tao. Kaninong pagod ang madalas kong hindi napapansin?",
            "Father, bless those who work while others sleep. Help me thank one of them by name. Amen.",
            "Ama, pagpalain Mo ang mga gumagawa habang tulog pa ang iba. Tulungan Mo akong lapitan at pasalamatan ang isa sa kanila. Amen.",
        ),
        simbangGabi(
            5, "Bread to share", "Pagkaing maibabahagi",
            "The smell of warm bibingka brings back memories of breakfast together. Is there someone I could invite to join us?",
            "Sa amoy ng bagong lutong bibingka, naaalala ko ang mga almusal na pinagsaluhan namin. Sino kaya ang maaari kong yayain na makisalo?",
            "Jesus, bless those who prepare our food. Teach me to notice who has gone without a meal. Amen.",
            "Hesus, pagpalain Mo ang mga naghahanda ng aming pagkain. Buksan Mo ang aking mga mata sa kapwang walang makain. Amen.",
        ),
        simbangGabi(
            6, "Far from home", "Malayo sa tahanan",
            "In another time zone, a loved one may be ending a shift just as we begin our day. I hold that person in prayer.",
            "Sa ibang panig ng mundo, pauwi pa lamang mula sa trabaho ang mahal natin sa buhay habang nagsisimula ang ating araw. Ipananalangin ko siya ngayon.",
            "Lord, keep our loved ones abroad safe. Give us words that bring us closer even across the distance. Amen.",
            "Panginoon, ingatan Mo ang aming mga mahal sa buhay sa ibang bansa. Sa bawat pag-uusap namin, paglapitin Mo ang aming mga puso. Amen.",
        ),
        simbangGabi(
            7, "Making peace", "Pakikipagkasundo",
            "An argument can linger long after the words are spoken. Is there an apology I owe someone?",
            "Matagal nang tapos ang pagtatalo pero baka may hinanakit pa rin. May dapat ba akong hingan ng tawad?",
            "Prince of Peace, give me the courage to admit my fault and the patience to let the other person speak. Amen.",
            "Prinsipe ng Kapayapaan, bigyan Mo ako ng tapang na aminin ang aking pagkakamali at ng tiyagang pakinggan ang aking kapwa. Amen.",
        ),
        simbangGabi(
            8, "An empty chair", "Ang bakanteng upuan",
            "As Christmas draws near, I remember someone who has died. I pause to give thanks for one kindness I received from them.",
            "Habang papalapit ang Pasko, naaalala ko ang isang mahal sa buhay na pumanaw na. Sandali akong magpapasalamat sa isang kabutihang ginawa niya sa akin.",
            "God of mercy, grant eternal rest to those we miss. Comfort our family as we remember them. Amen.",
            "Diyos na mahabagin, pagkalooban Mo ng walang hanggang kapahingahan ang mga mahal naming yumao. Aliwin Mo ang aming pamilya sa paggunita sa kanila. Amen.",
        ),
        simbangGabi(
            9, "A place for Jesus", "Lugar para kay Hesus",
            "Mary laid her newborn Son in a manger. As we finish our Christmas preparations, what can I set aside to welcome Him?",
            "Inihiga ni Maria sa sabsaban ang kanyang bagong silang na Anak. Sa gitna ng mga huling paghahanda para sa Pasko, ano ang maaari kong isantabi upang salubungin Siya?",
            "Come, Lord Jesus. Be welcome in our home, in our conversation and in the way we care for each other. Amen.",
            "Halina, Panginoong Hesus. Tuloy Ka sa aming tahanan. Manahan Ka sa aming mga pag-uusap at sa pagkalinga namin sa isa’t isa. Amen.",
        ),
    ),
)

private fun simbangGabi(
    day: Int,
    titleEn: String,
    titleFil: String,
    reflectionEn: String,
    reflectionFil: String,
    prayerEn: String,
    prayerFil: String,
): Entry = reading(
    "simbang-gabi-$day",
    "Simbang Gabi $day · $titleEn",
    "Simbang Gabi $day · $titleFil",
    "Personal reflection outside Mass\n\n$reflectionEn\n\n$prayerEn",
    "Pansariling pagninilay sa labas ng Misa\n\n$reflectionFil\n\n$prayerFil",
)
