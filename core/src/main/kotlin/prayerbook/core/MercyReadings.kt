package prayerbook.core

internal val eternalFather = Reading(
    "eternal-father", Words("Eternal Father", "Amang Walang Hanggan"),
    lead(
        "Eternal Father, I offer You the Body and Blood, Soul and Divinity of Your dearly beloved Son, our Lord Jesus Christ,",
        "Amang walang hanggan, iniaalay ko sa Iyo ang Katawan at Dugo, Kaluluwa at Pagka-Diyos ng Iyong pinakamamahal na Anak, ang aming Panginoong Hesukristo,",
    ),
    response(
        "in atonement for our sins and those of the whole world.",
        "bilang bayad-puri sa aming mga kasalanan at sa kasalanan ng buong sanlibutan.",
    ),
)

internal val passion = Reading(
    "passion", Words("For the Sake of His Sorrowful Passion", "Alang-alang sa Kanyang Pagpapakasakit"),
    lead("For the sake of His sorrowful Passion,", "Alang-alang sa Kanyang masakit na pagpapakasakit,"),
    response("have mercy on us and on the whole world.", "maawa Ka sa amin at sa buong sanlibutan."),
)

internal val holyGod = Reading(
    "holy-god", Words("Holy God", "Banal na Diyos"),
    lead("Holy God, Holy Mighty One, Holy Immortal One,", "Banal na Diyos, Banal na Makapangyarihan, Banal na Walang Kamatayan,"),
    response("have mercy on us and on the whole world.", "maawa Ka sa amin at sa buong sanlibutan."),
)

internal val threeOClock = Reading(
    "three-oclock", Words("Three O’Clock Prayer", "Panalangin sa Ikatlo ng Hapon"),
    lead(
        "Lord Jesus, at this hour I stand with Mary at the foot of Your cross. I remember the thirst You bore and the pardon You offered to those who hurt You.",
        "Panginoong Hesus, sa oras na ito, kasama ko si Maria sa paanan ng Iyong krus. Inaalaala ko ang Iyong pagkauhaw at ang patawad Mo sa mga nanakit sa Iyo.",
    ),
    lead(
        "By the blood and water that flowed from Your heart, draw near to the dying and to those who have lost hope. Teach me to forgive as You forgave. Jesus, I trust in You. Amen.",
        "Sa dugo at tubig na dumaloy mula sa Iyong puso, damayan Mo ang mga naghihingalo at nawawalan ng pag-asa. Turuan Mo akong magpatawad gaya ng pagpapatawad Mo. Hesus, nagtitiwala ako sa Iyo. Amen.",
    ),
)

// Original petitions following the nine traditional intentions. Each precedes the same Chaplet.
internal val novena = listOf(
    Words(
        "Jesus, I bring You the whole human family, especially those of us burdened by sin. Give us courage to come home to You.",
        "Hesus, inilalapit ko sa Iyo ang lahat ng tao, lalo kaming nabibigatan sa kasalanan. Bigyan Mo kami ng lakas ng loob na magbalik sa Iyo.",
    ),
    Words(
        "Jesus, remember our priests and all who have taken religious vows. Sustain them when they grow weary in serving Your people.",
        "Hesus, alalahanin Mo ang mga pari at lahat ng nagtalaga ng sarili sa buhay-relihiyoso. Palakasin Mo sila kapag nanghihina sa paglilingkod sa Iyong bayan.",
    ),
    Words(
        "Jesus, bless those who follow You faithfully. Keep their love alive in the quiet duties of each day.",
        "Hesus, pagpalain Mo ang mga tapat na sumusunod sa Iyo. Panatilihin Mo ang kanilang pag-ibig sa mga munting gawain sa araw-araw.",
    ),
    Words(
        "Jesus, draw close to those who do not believe in God and those who have yet to know You. May they meet Your kindness through us.",
        "Hesus, lapitan Mo ang mga hindi naniniwala sa Diyos at ang mga hindi pa nakakakilala sa Iyo. Nawa’y madama nila ang Iyong kabutihan sa aming pakikitungo.",
    ),
    Words(
        "Jesus, remember those who have become separated from Your Church. Heal our divisions and bring us together in Your peace.",
        "Hesus, alalahanin Mo ang mga napahiwalay sa Iyong Simbahan. Hilumin Mo ang aming pagkakahati at pag-isahin kami sa Iyong kapayapaan.",
    ),
    Words(
        "Jesus, hold the little children and all who are gentle and humble in Your care. Help me to learn trust from them.",
        "Hesus, kalingain Mo ang mga bata at lahat ng maamo at mapagpakumbaba. Nawa’y matuto akong magtiwala sa Iyo gaya nila.",
    ),
    Words(
        "Jesus, I pray for those who honor Your mercy and make it known. Let their words and deeds bring comfort to a wounded heart today.",
        "Hesus, ipinagdarasal ko ang mga nagpaparangal at nagpapakilala ng Iyong awa. Sa kanilang salita at gawa, nawa’y maaliw ngayon ang pusong nasasaktan.",
    ),
    Words(
        "Jesus, I remember the souls in purgatory, especially those for whom no one prays. Bring them to the joy of seeing You face to face.",
        "Hesus, inaalala ko ang mga kaluluwa sa purgatoryo, lalo na ang mga walang nagdarasal para sa kanila. Ipagkaloob Mo sa kanila ang galak na makita Ka nang harapan.",
    ),
    Words(
        "Jesus, kindle love again in hearts that have grown cold, including my own. Give us a fresh desire to pray and to serve our neighbor.",
        "Hesus, pag-alabin Mong muli ang pag-ibig sa mga pusong nanlamig, pati na ang sa akin. Bigyan Mo kami ng panibagong sigla sa pagdarasal at paglilingkod sa kapwa.",
    ),
).mapIndexed { index, petition ->
    val day = index + 1
    Reading(
        "novena-$day", Words("Divine Mercy Novena · Day $day", "Nobena sa Banal na Awa · Araw $day"),
        Line(Voice.LEAD, petition),
        lead("Jesus, I trust in You. Amen.", "Hesus, nagtitiwala ako sa Iyo. Amen."),
    )
}
