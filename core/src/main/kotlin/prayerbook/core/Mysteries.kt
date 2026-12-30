package prayerbook.core

internal class MysterySet(val id: String, val title: Words, vararg val subjects: Words)

/** Outlines and pickers need the names, without constructing a full Rosary. */
fun Mystery.title(language: Language): String = mysteries.getValue(this).title[language]

fun Mystery.firstSubject(language: Language): String = mysteries.getValue(this).subjects.first()[language]

internal val mysteries = mapOf(
    Mystery.JOYFUL to MysterySet(
        "joyful", Words("Joyful Mysteries", "Mga Misteryo ng Tuwa"),
        Words("The Annunciation", "Ang Pagbati ng Anghel kay Maria"),
        Words("The Visitation", "Ang Pagdalaw ni Maria kay Elisabet"),
        Words("The Nativity", "Ang Pagsilang ni Hesus"),
        Words("The Presentation in the Temple", "Ang Paghahandog kay Hesus sa Templo"),
        Words("The Finding of Jesus in the Temple", "Ang Pagkakita kay Hesus sa Templo"),
    ),
    Mystery.LUMINOUS to MysterySet(
        "luminous", Words("Luminous Mysteries", "Mga Misteryo ng Liwanag"),
        Words("The Baptism of Jesus in the Jordan", "Ang Pagbibinyag kay Hesus sa Ilog Jordan"),
        Words("The Wedding at Cana", "Ang Kasalan sa Cana"),
        Words("The Proclamation of the Kingdom of God", "Ang Pagpapahayag ng Kaharian ng Diyos"),
        Words("The Transfiguration", "Ang Pagbabagong-anyo ni Hesus"),
        Words("The Institution of the Eucharist", "Ang Pagtatatag ng Banal na Eukaristiya"),
    ),
    Mystery.SORROWFUL to MysterySet(
        "sorrowful", Words("Sorrowful Mysteries", "Mga Misteryo ng Hapis"),
        Words("The Agony in the Garden", "Ang Pananalangin ni Hesus sa Halamanan"),
        Words("The Scourging at the Pillar", "Ang Paghahagupit kay Hesus"),
        Words("The Crowning with Thorns", "Ang Pagpuputong ng Koronang Tinik kay Hesus"),
        Words("The Carrying of the Cross", "Ang Pagpapasan ni Hesus ng Krus"),
        Words("The Crucifixion and Death of Jesus", "Ang Pagpapako at Pagkamatay ni Hesus sa Krus"),
    ),
    Mystery.GLORIOUS to MysterySet(
        "glorious", Words("Glorious Mysteries", "Mga Misteryo ng Luwalhati"),
        Words("The Resurrection", "Ang Muling Pagkabuhay ni Hesus"),
        Words("The Ascension", "Ang Pag-akyat ni Hesus sa Langit"),
        Words("The Descent of the Holy Spirit", "Ang Pagbaba ng Espiritu Santo"),
        Words("The Assumption of Mary", "Ang Pag-aakyat kay Maria sa Langit"),
        Words("The Coronation of Mary as Queen of Heaven and Earth", "Ang Pagpuputong kay Maria bilang Reyna ng Langit at Lupa"),
    ),
)

internal val fatima = Reading(
    "fatima", Words("Fatima Prayer", "Panalangin sa Fatima"),
    lead(
        "O my Jesus, forgive us our sins, save us from the fires of hell.",
        "O Hesus ko, patawarin Mo kami sa aming mga sala at iligtas Mo kami sa apoy ng impiyerno.",
    ),
    response(
        "Lead all souls to heaven, especially those in most need of Thy mercy. Amen.",
        "Dalhin Mo sa langit ang lahat ng kaluluwa, lalo na ang mga higit na nangangailangan ng Iyong awa. Amen.",
    ),
)

internal val hailHolyQueen = Reading(
    "hail-holy-queen", Words("Hail, Holy Queen", "Aba, Poong Santa Maria"),
    lead(
        "Hail, Holy Queen, Mother of mercy, our life, our sweetness and our hope. To thee do we cry, poor banished children of Eve.",
        "Aba, Poong Santa Maria, Ina ng awa, ikaw ang buhay at katamisan, ikaw ang pag-asa namin. Aba, ikaw ang tinatawagan namin, kaming ipinatapong anak ni Eva.",
    ),
    response(
        "To thee do we send up our sighs, mourning and weeping in this valley of tears. Turn then, most gracious advocate, thine eyes of mercy toward us.",
        "Sa iyo kami dumaraing, nananambitan at tumatangis sa lupang bayang kahapis-hapis. Kaya nga, pintakasi namin, ilingon mo sa amin ang iyong mga matang maawain.",
    ),
    response(
        "And after this our exile, show unto us the blessed fruit of thy womb, Jesus. O clement, O loving, O sweet Virgin Mary. Amen.",
        "At saka kung matapos yaring pagkatapon sa amin, ipakita mo sa amin si Hesus na pinagpalang bunga ng iyong sinapupunan. O maawain, O mapagmahal, O matamis na Birheng Maria. Amen.",
    ),
)

internal val prayForUs = Reading(
    "pray-for-us", Words("Pray for Us", "Ipanalangin Mo Kami"),
    lead("Pray for us, O holy Mother of God.", "Ipanalangin mo kami, Santang Ina ng Diyos."),
    response(
        "That we may be made worthy of the promises of Christ.",
        "Nang kami’y maging marapat makinabang sa mga pangako ni Kristo.",
    ),
)

internal val rosaryClosing = Reading(
    "rosary-closing", Words("Closing Prayer", "Pangwakas na Panalangin"),
    lead(
        "Let us pray. O God, whose only begotten Son, by His life, death and resurrection, has purchased for us the rewards of eternal life,",
        "Manalangin tayo. O Diyos, sa buhay, kamatayan at muling pagkabuhay ng Iyong bugtong na Anak ay nakamtan namin ang gantimpala ng buhay na walang hanggan.",
    ),
    lead(
        "grant, we beseech Thee, that meditating upon the mysteries of the most holy Rosary of the Blessed Virgin Mary, we may imitate what they contain and obtain what they promise. Through Christ our Lord. Amen.",
        "Sa pagninilay namin sa mga misteryo ng banal na Rosaryo ni Birheng Maria, nawa’y matularan namin ang kanilang halimbawa at makamit ang kanilang ipinangako. Sa pamamagitan ni Kristong aming Panginoon. Amen.",
    ),
)
