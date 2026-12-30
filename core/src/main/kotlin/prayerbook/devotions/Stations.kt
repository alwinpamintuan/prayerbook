package prayerbook.devotions

import prayerbook.pack.Album

private data class Station(
    val titleEn: String,
    val titleFil: String,
    val reflectionEn: String,
    val reflectionFil: String,
    val prayerEn: String,
    val prayerFil: String,
)

internal fun stations(): Album = devotionalAlbum(
    "stations", "Stations of the Cross", "Daan ng Krus",
    wayOfTheCross.mapIndexed { index, station ->
        val number = index + 1
        reading(
            "station-${number.toString().padStart(2, '0')}",
            "$number. ${station.titleEn}", "$number. ${station.titleFil}",
            "${station.reflectionEn}\n\n${station.prayerEn} Amen.",
            "${station.reflectionFil}\n\n${station.prayerFil} Amen.",
        )
    },
)

private val wayOfTheCross = listOf(
    Station(
        "Jesus is condemned to death", "Hinatulan ng kamatayan si Hesus",
        "The crowd is loud. The One who knows each of them by name stands before the judge in silence.",
        "Maingay ang mga tao. Tahimik na nakatayo sa harap ng hukom si Hesus na nakakikilala sa bawat isa sa kanila.",
        "Jesus, forgive the times I judged a neighbor on hearsay. Give me courage to speak when someone is falsely accused.",
        "Hesus, patawarin Mo ako sa paghusga ko sa kapwa dahil sa sabi-sabi. Bigyan Mo ako ng tapang na ipagtanggol ang napagbibintangan.",
    ),
    Station(
        "Jesus takes up His cross", "Pinasan ni Hesus ang krus",
        "The hands that once blessed children now take hold of rough wood. Jesus sets out on the road.",
        "Ang mga kamay na nagbasbas sa mga bata ay humawak ngayon sa magaspang na kahoy. Nagsimulang maglakad si Hesus.",
        "Lord, walk with me into the duty I have been avoiding. Help me take the first step today.",
        "Panginoon, samahan Mo ako sa tungkuling iniiwasan ko. Tulungan Mo akong magsimula ngayon.",
    ),
    Station(
        "Jesus falls the first time", "Unang pagbagsak ni Hesus",
        "For a moment the road fills His sight. Jesus knows what it costs to get back on His feet.",
        "Sa pagbagsak Niya, lupa ang tumambad sa Kanyang paningin. Alam ni Hesus kung gaano kahirap muling tumayo.",
        "Jesus, when I fall into an old fault, turn my heart toward Your forgiveness and help me make amends.",
        "Hesus, kapag naulit ko ang dati kong pagkakamali, ilapit Mo ako sa Iyong awa at tulungan akong ituwid ang nagawa ko.",
    ),
    Station(
        "Jesus meets His mother", "Nagtagpo si Hesus at ang Kanyang Ina",
        "Mary sees the face she watched over in Bethlehem. She stays close to her Son on this crowded road.",
        "Nakita ni Maria ang mukhang binantayan niya sa Betlehem. Nanatili siyang malapit sa Anak sa gitna ng maraming tao.",
        "Jesus, comfort parents who watch a child suffer. Teach me to stay beside them when words fail.",
        "Hesus, aliwin Mo ang mga magulang na nakikitang nagdurusa ang kanilang anak. Turuan Mo akong manatili sa tabi nila kahit wala akong masabi.",
    ),
    Station(
        "Simon helps carry the cross", "Tumulong si Simon sa pagpasan ng krus",
        "Simon of Cyrene comes in from the fields. On his way home he finds himself sharing the weight of a stranger’s cross.",
        "Galing sa bukid si Simon na taga-Cirene. Sa pag-uwi niya, nakibahagi siya sa pasanin ng isang taong hindi niya kilala.",
        "Lord, show me whose work I can share today. Help me also to welcome the hand offered to me.",
        "Panginoon, ipakita Mo sa akin kung sino ang matutulungan ko ngayon. Matuto rin sana akong tumanggap ng tulong.",
    ),
    Station(
        "Veronica wipes the face of Jesus", "Pinunasan ni Veronica ang mukha ni Hesus",
        "Veronica steps forward with a cloth. In a street full of people looking on, she draws near enough to touch His face.",
        "Lumapit si Veronica na may dalang tela. Sa gitna ng mga nakatingin, siya ang naglakas-loob na punasan ang mukha ni Hesus.",
        "Jesus, bless those who wash and tend the sick. Give my hands their gentleness.",
        "Hesus, pagpalain Mo ang mga nagpapaligo at nag-aalaga sa maysakit. Tularan ko sana ang kanilang pag-iingat at lambing.",
    ),
    Station(
        "Jesus falls the second time", "Ikalawang pagbagsak ni Hesus",
        "The wood presses down again. Those walking beside Jesus must stop once more.",
        "Muling dumagan ang krus. Kinailangang huminto ulit ang mga kasama ni Hesus sa daan.",
        "Lord, keep me patient when someone needs the same help again. Let my voice remain kind.",
        "Panginoon, habaan Mo ang pasensiya ko kapag paulit-ulit na kailangan ang tulong ko. Nawa’y manatiling malumanay ang aking tinig.",
    ),
    Station(
        "Jesus speaks to the women of Jerusalem", "Kinausap ni Hesus ang mga babae ng Jerusalem",
        "Jesus hears the women weeping. Even now He thinks of them and of their children.",
        "Narinig ni Hesus ang pag-iyak ng mga babae. Sa gitna ng Kanyang hirap, inalala Niya ang mga ito at ang kanilang mga anak.",
        "Jesus, let my tears lead to a change of heart. Show me how to protect the children entrusted to us.",
        "Hesus, magbunga sana ng pagbabagong-loob ang aking mga luha. Ituro Mo sa akin kung paano iingatan ang mga batang ipinagkatiwala sa amin.",
    ),
    Station(
        "Jesus falls the third time", "Ikatlong pagbagsak ni Hesus",
        "The hill is close and His strength is nearly gone. I pause beside Jesus as He lies on the ground.",
        "Malapit na ang burol at halos ubos na ang Kanyang lakas. Sandali akong tumitigil sa tabi ni Hesus na nakahandusay sa lupa.",
        "Lord, stand by those too weary to ask for help. Bring a friend to their door today.",
        "Panginoon, damayan Mo ang mga pagod na pagod na at hindi na makapagsabi ng kailangan nila. Papuntahin Mo sa kanila ang isang kaibigan ngayon.",
    ),
    Station(
        "Jesus is stripped of His garments", "Hinubaran si Hesus ng Kanyang mga damit",
        "The soldiers divide His clothing. Jesus has known the pain of being exposed to the gaze of others.",
        "Pinaghati-hatian ng mga kawal ang Kanyang damit. Naranasan ni Hesus ang sakit ng mapahiya sa harap ng iba.",
        "Jesus, guard the dignity of those whose private sorrow has been made public. Help me keep what was shared in trust.",
        "Hesus, ipagtanggol Mo ang dangal ng mga nalantad ang lihim na paghihirap. Ingatan ko sana ang ipinagkatiwala sa akin.",
    ),
    Station(
        "Jesus is nailed to the cross", "Ipinako si Hesus sa krus",
        "The hands that opened blind eyes are fastened to the cross. Jesus prays for those who hurt Him.",
        "Ipinako sa krus ang mga kamay na nagmulat sa mga bulag. Ipinagdasal ni Hesus ang mga nanakit sa Kanya.",
        "Lord, protect those in danger. When anger fills my heart, guide me toward justice and away from revenge.",
        "Panginoon, iligtas Mo ang mga nasa panganib. Kapag puno ng galit ang puso ko, akayin Mo ako sa katarungan at ilayo sa paghihiganti.",
    ),
    Station(
        "Jesus dies on the cross", "Namatay si Hesus sa krus",
        "Jesus entrusts Himself to His Father and breathes His last. I keep a moment of silence at the foot of the cross.",
        "Ipinagkatiwala ni Hesus ang sarili sa Ama at nalagutan Siya ng hininga. Sandali akong nananahimik sa paanan ng krus.",
        "Jesus, receive those who die today. Be near to anyone facing death alone.",
        "Hesus, tanggapin Mo ang mga papanaw ngayon. Samahan Mo ang sinumang nag-iisang humaharap sa kamatayan.",
    ),
    Station(
        "Jesus is taken down from the cross", "Ibinaba si Hesus mula sa krus",
        "Friends lower His body into waiting arms. Mary receives the Son she once held as a newborn.",
        "Maingat na ibinaba ng mga kaibigan ang Kanyang katawan. Muling kinandong ni Maria ang Anak na inaruga niya noong sanggol pa.",
        "Lord, console those who have just lost someone. Help me remember them when the house grows quiet.",
        "Panginoon, aliwin Mo ang mga namatayan. Maalala ko sana silang dalawin kapag tahimik na ang kanilang bahay.",
    ),
    Station(
        "Jesus is laid in the tomb", "Inilagay si Hesus sa libingan",
        "They wrap His body in linen and roll a stone across the entrance. The women remember where they have laid Him.",
        "Binalot nila ng lino ang Kanyang katawan at tinakpan ng bato ang bukana ng libingan. Tinandaan ng mga babae kung saan Siya inilagay.",
        "Jesus, as I leave this place of silence, keep me faithful in waiting. May I share the hope of Your resurrection with those who grieve.",
        "Hesus, sa pag-alis ko sa tahimik na lugar na ito, panatilihin Mo akong tapat sa paghihintay. Maibahagi ko sana sa mga nagluluksa ang pag-asa sa Iyong muling pagkabuhay.",
    ),
)
