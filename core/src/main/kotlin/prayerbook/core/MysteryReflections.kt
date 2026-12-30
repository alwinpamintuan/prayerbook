package prayerbook.core

/** Original devotional text, separate from the spoken cues and their saved positions. */
data class MysteryReflection(
    val reference: String,
    val scene: String,
    val question: String,
    val prayer: String,
)

/** Look up the same mystery for the announcement and every prayer of its decade. */
fun mysteryReflection(prayerId: String, decade: Int, language: Language): MysteryReflection? {
    val set = mysteries.entries.firstOrNull { "rosary-${it.value.id}" == prayerId }?.key ?: return null
    val reflections = when (set) {
        Mystery.JOYFUL -> joyful
        Mystery.LUMINOUS -> luminous
        Mystery.SORROWFUL -> sorrowful
        Mystery.GLORIOUS -> glorious
    }
    return reflections.getOrNull(decade - 1)?.inLanguage(language)
}

private class Meditation(
    val reference: Words,
    val scene: Words,
    val question: Words,
    val prayer: Words,
) {
    fun inLanguage(language: Language) = MysteryReflection(
        reference[language], scene[language], question[language], prayer[language],
    )
}

private val joyful = listOf(
    Meditation(
        Words("Luke 1:26–38", "Lucas 1:26–38"),
        Words(
            "In Nazareth, Gabriel tells Mary that she will bear a son, Jesus. She asks how this can be. She listens and freely says yes to God.",
            "Ibinalita ni Gabriel kay Maria na isisilang niya si Hesus. Nagtanong si Maria, nakinig at bukal sa loob na tumugon sa Diyos.",
        ),
        Words("What can I entrust to God today?", "Ano ang maipagkakatiwala ko sa Diyos ngayon?"),
        Words(
            "Mary, help me say yes to God even when I cannot see what lies ahead.",
            "Maria, tulungan mo akong tumugon ng oo sa Diyos kahit hindi ko pa alam ang mangyayari.",
        ),
    ),
    Meditation(
        Words("Luke 1:39–45", "Lucas 1:39–45"),
        Words(
            "Mary hurries to the hills to visit Elizabeth. At the sound of Mary’s greeting, the child in Elizabeth’s womb leaps for joy.",
            "Nagmamadaling pumunta si Maria sa kabundukan upang dalawin si Elisabet. Sa bati ni Maria, napalundag sa tuwa ang sanggol sa sinapupunan ni Elisabet.",
        ),
        Words("Who would be glad to hear my voice today?", "Sino ang matutuwang marinig ang tinig ko ngayon?"),
        Words(
            "Mary, teach me to bring the joy of Jesus to someone who is alone.",
            "Maria, turuan mo akong dalhin ang galak ni Hesus sa isang taong nag-iisa.",
        ),
    ),
    Meditation(
        Words("Luke 2:4–16", "Lucas 2:4–16"),
        Words(
            "Mary wraps her newborn son and lays him in a manger. Shepherds leave their fields and find the child there with Mary and Joseph.",
            "Binalot ni Maria sa lampin ang sanggol at inihiga sa sabsaban. Doon Siya natagpuan ng mga pastol, kasama sina Maria at Jose.",
        ),
        Words("Where can I make room for Jesus?", "Saan ako makapagbibigay ng puwang para kay Hesus?"),
        Words(
            "Lord Jesus, help me welcome You in the person at my door.",
            "Panginoong Hesus, tulungan Mo akong tanggapin Ka sa taong kumakatok sa aming pinto.",
        ),
    ),
    Meditation(
        Words("Luke 2:22–38", "Lucas 2:22–38"),
        Words(
            "Mary and Joseph bring Jesus to the temple. Simeon takes the child in his arms and praises God. Anna gives thanks and tells others about him.",
            "Dinala nina Maria at Jose si Hesus sa templo. Kinarga Siya ni Simeon at nagpuri ito sa Diyos. Nagpasalamat si Ana at ibinalita sa iba ang tungkol sa bata.",
        ),
        Words("What am I still waiting for in prayer?", "Ano pa ang hinihintay ko sa aking pananalangin?"),
        Words(
            "Father, give me Simeon’s patience and Anna’s grateful heart.",
            "Ama, pagkalooban Mo ako ng tiyaga ni Simeon at ng mapagpasalamat na puso ni Ana.",
        ),
    ),
    Meditation(
        Words("Luke 2:41–52", "Lucas 2:41–52"),
        Words(
            "After three days of searching, Mary and Joseph find Jesus in the temple among the teachers. Mary keeps these things in her heart.",
            "Matapos ang tatlong araw na paghahanap, natagpuan nina Maria at Jose si Hesus sa templo sa piling ng mga guro. Iningatan ni Maria sa puso ang lahat ng ito.",
        ),
        Words("Where do I look for Jesus when I feel lost?", "Saan ko hinahanap si Hesus kapag naliligaw ako?"),
        Words(
            "Mary, pray for all who wait for a loved one to come home.",
            "Maria, ipanalangin mo ang mga naghihintay sa pag-uwi ng kanilang mahal sa buhay.",
        ),
    ),
)

private val luminous = listOf(
    Meditation(
        Words("Matthew 3:13–17", "Mateo 3:13–17"),
        Words(
            "Jesus comes to John at the Jordan to be baptized. As Jesus rises from the water, the Spirit descends like a dove and the Father calls him his beloved Son.",
            "Nagpabinyag si Hesus kay Juan sa Jordan. Pag-ahon Niya, bumaba ang Espiritu na gaya ng kalapati at ipinahayag ng Ama na si Hesus ang minamahal Niyang Anak.",
        ),
        Words("How can I live out my baptism today?", "Paano ko maisasabuhay ngayon ang aking binyag?"),
        Words(
            "Father, remind me that in baptism You made me Your child.",
            "Ama, ipaalala Mo sa akin na sa binyag ay ginawa Mo akong anak Mo.",
        ),
    ),
    Meditation(
        Words("John 2:1–11", "Juan 2:1–11"),
        Words(
            "At a wedding in Cana, Mary notices that the wine has run out. At Jesus’ word the servants fill the jars with water. The steward tastes wine.",
            "Sa isang kasalan sa Cana, napansin ni Maria na ubos na ang alak. Sa utos ni Hesus, pinuno ng mga lingkod ng tubig ang mga tapayan. Alak ang natikman ng tagapangasiwa.",
        ),
        Words("Whose quiet need might I have missed?", "Kaninong pangangailangan ang hindi ko napansin?"),
        Words(
            "Mary, help me notice what others need and do what Jesus asks.",
            "Maria, tulungan mo akong makita ang kailangan ng iba at sundin ang bilin ni Hesus.",
        ),
    ),
    Meditation(
        Words("Mark 1:14–15", "Marcos 1:14–15"),
        Words(
            "In Galilee Jesus announces that the kingdom of God is near. He calls those who hear him to turn back to God and believe the good news.",
            "Sa Galilea, ipinahayag ni Hesus na malapit na ang kaharian ng Diyos. Tinawag Niya ang mga nakikinig na magsisi at maniwala sa Mabuting Balita.",
        ),
        Words("Where is Jesus inviting me to change?", "Ano ang inaanyayahan ni Hesus na baguhin ko?"),
        Words(
            "Jesus, give me courage to ask forgiveness and make amends.",
            "Hesus, bigyan Mo ako ng lakas ng loob na humingi ng tawad at bumawi sa aking pagkukulang.",
        ),
    ),
    Meditation(
        Words("Matthew 17:1–8", "Mateo 17:1–8"),
        Words(
            "On the mountain the face of Jesus shines before Peter, James and John. A voice urges them to listen to him. Jesus touches them and calms their fear.",
            "Sa bundok, nagliwanag ang mukha ni Hesus sa harap nina Pedro, Santiago at Juan. Isang tinig ang nagbilin na makinig sila sa Kanya. Hinipo sila ni Hesus at pinawi ang kanilang takot.",
        ),
        Words("What keeps me from listening to Jesus?", "Ano ang humahadlang sa pakikinig ko kay Hesus?"),
        Words(
            "Lord, let the light of Your face stay with me when I am afraid.",
            "Panginoon, tanglawan Mo ako ng liwanag ng Iyong mukha sa oras ng takot.",
        ),
    ),
    Meditation(
        Words("Luke 22:14–20", "Lucas 22:14–20"),
        Words(
            "At supper Jesus gives thanks and breaks the bread. He gives his disciples his Body and offers the cup of the new covenant in his Blood.",
            "Sa hapunan, nagpasalamat si Hesus at pinagpira-piraso ang tinapay. Ibinigay Niya sa mga alagad ang Kanyang Katawan at inialay ang kopa ng bagong tipan sa Kanyang Dugo.",
        ),
        Words("How can I share what I have received?", "Paano ko maibabahagi ang aking natanggap?"),
        Words(
            "Jesus, draw me closer to You in the Eucharist.",
            "Hesus, ilapit Mo ako sa Iyo sa Banal na Eukaristiya.",
        ),
    ),
)

private val sorrowful = listOf(
    Meditation(
        Words("Matthew 26:36–46", "Mateo 26:36–46"),
        Words(
            "In Gethsemane Jesus asks his friends to keep watch. He tells his Father of his anguish and trusts himself to the Father’s will.",
            "Sa Getsemani, hiniling ni Hesus sa mga kaibigan Niya na magbantay. Ipinagtapat Niya sa Ama ang Kanyang hinagpis at ipinaubaya ang sarili sa kalooban ng Ama.",
        ),
        Words("What sorrow can I bring to the Father?", "Anong dalamhati ang mailalapit ko sa Ama?"),
        Words(
            "Jesus, stay with me tonight and with all who lie awake in sorrow.",
            "Hesus, samahan Mo ako ngayong gabi at ang lahat ng hindi makatulog sa lungkot.",
        ),
    ),
    Meditation(
        Words("John 19:1", "Juan 19:1"),
        Words(
            "Pilate orders Jesus to be scourged. We pause before the wounds of Christ and remember people who suffer violence today.",
            "Ipinahagupit ni Pilato si Hesus. Sa pagninilay sa mga sugat ni Kristo, alalahanin natin ang mga dumaranas ng karahasan ngayon.",
        ),
        Words("Who needs my protection or care?", "Sino ang nangangailangan ng aking kalinga o pagtatanggol?"),
        Words(
            "Jesus, shelter those who are hurt and guide us to help them.",
            "Hesus, kupkupin Mo ang mga sinasaktan at gabayan Mo kami sa pagtulong sa kanila.",
        ),
    ),
    Meditation(
        Words("John 19:2–5", "Juan 19:2–5"),
        Words(
            "The soldiers put a crown of thorns and a purple cloak on Jesus. They mock him as a king. Still wearing the crown, he comes before the people.",
            "Pinutungan ng mga kawal si Hesus ng koronang tinik at binihisan ng balabal na kulay ube. Nilait nila Siya bilang hari. Humarap Siya sa mga tao na suot pa rin ang korona.",
        ),
        Words("Have my words wounded someone?", "May nasaktan ba ako sa aking mga salita?"),
        Words(
            "Jesus, keep me from joining in when someone is mocked.",
            "Hesus, tulungan Mo akong huwag makisali sa pangungutya sa kapwa.",
        ),
    ),
    Meditation(
        Words("Luke 23:26–28", "Lucas 23:26–28"),
        Words(
            "On the road to Calvary, Simon of Cyrene is made to carry the cross behind Jesus. Jesus turns to speak to the women who mourn for him.",
            "Sa daan patungong Kalbaryo, ipinasan kay Simon na taga-Cirene ang krus at pinasunod siya kay Hesus. Lumingon si Hesus at kinausap ang mga babaeng tumatangis para sa Kanya.",
        ),
        Words("Whose burden can I help carry?", "Kaninong pasanin ang maaari kong pagaanin?"),
        Words(
            "Lord, help me walk beside someone who is weary.",
            "Panginoon, tulungan Mo akong samahan ang taong pagod na sa paglalakbay.",
        ),
    ),
    Meditation(
        Words("Luke 23:33–46", "Lucas 23:33–46"),
        Words(
            "From the cross Jesus promises paradise to the man who turns to him. In the darkness, Jesus entrusts his spirit to the Father and dies.",
            "Mula sa krus, ipinangako ni Hesus ang paraiso sa lalaking lumapit sa Kanya sa panalangin. Sa gitna ng dilim, ipinagkatiwala Niya sa Ama ang Kanyang espiritu at nalagutan ng hininga.",
        ),
        Words("Whom shall I remember at the foot of the cross?", "Sino ang aalalahanin ko sa paanan ng krus?"),
        Words(
            "Jesus, be close to the dying and receive those we love into Your mercy.",
            "Hesus, samahan Mo ang mga naghihingalo at yakapin sa Iyong awa ang aming mga mahal sa buhay.",
        ),
    ),
)

private val glorious = listOf(
    Meditation(
        Words("Luke 24:1–10", "Lucas 24:1–10"),
        Words(
            "At dawn the women bring spices to the tomb. The stone has been rolled away. They hear that Jesus has risen and hurry back to tell the others.",
            "Madaling-araw nang magdala ng mga pabango ang mga babae sa libingan. Naigulong na ang bato. Nabalitaan nilang muling nabuhay si Hesus at bumalik sila upang ibalita ito sa iba.",
        ),
        Words("Where do I need the hope of Easter?", "Saan ko kailangan ang pag-asa ng Pasko ng Pagkabuhay?"),
        Words(
            "Risen Lord, bring hope to every home where someone is grieving.",
            "Panginoong muling nabuhay, maghatid Ka ng pag-asa sa bawat tahanang nagluluksa.",
        ),
    ),
    Meditation(
        Words("Luke 24:50–53", "Lucas 24:50–53"),
        Words(
            "Near Bethany, Jesus raises his hands in blessing. As he blesses the disciples, he is taken up to heaven. They return to Jerusalem with joy.",
            "Malapit sa Betania, itinaas ni Hesus ang Kanyang mga kamay. Habang binabasbasan ang mga alagad, iniakyat Siya sa langit. Masaya silang bumalik sa Jerusalem.",
        ),
        Words("Who needs a word of blessing today?", "Sino ang nais kong hingan ng basbas ng Diyos ngayon?"),
        Words(
            "Jesus, bless the people I cannot be with today.",
            "Hesus, basbasan Mo ang mga hindi ko makasama ngayon.",
        ),
    ),
    Meditation(
        Words("Acts 2:1–11", "Mga Gawa 2:1–11"),
        Words(
            "At Pentecost the sound of a mighty wind fills the house. The Holy Spirit fills the disciples. Visitors hear of God’s works in their own languages.",
            "Noong Pentekostes, napuno ang bahay ng ugong na tila malakas na hangin. Napuspos ng Espiritu Santo ang mga alagad. Narinig ng mga dayo sa sarili nilang wika ang mga gawa ng Diyos.",
        ),
        Words("Whom do I long to understand more deeply?", "Sino ang nais kong higit pang maunawaan?"),
        Words(
            "Come, Holy Spirit. Give me words of peace and a heart ready to listen.",
            "Halina, Espiritu Santo. Bigyan Mo ako ng mga salitang maghahatid ng kapayapaan at ng pusong handang makinig.",
        ),
    ),
    // The last two passages accompany the mysteries through prayer and imagery.
    // Neither is a historical narrative of Mary's Assumption or Coronation.
    Meditation(
        Words("Luke 1:48–49", "Lucas 1:48–49"),
        Words(
            "Mary praises God for the great things he has done for her. With her song in our hearts, we contemplate God taking Mary, body and soul, into heaven.",
            "Nagpuri si Maria sa Diyos dahil sa mga dakilang bagay na ginawa Niya para sa kanya. Kasabay ng awit ni Maria, pagnilayan natin ang pag-aakyat sa kanya ng Diyos sa langit, katawan at kaluluwa.",
        ),
        Words("What gift from God do I want to give thanks for?", "Anong kaloob ng Diyos ang nais kong ipagpasalamat?"),
        Words(
            "Mary, pray for us as we look forward to the resurrection of the body.",
            "Maria, ipanalangin mo kami habang hinihintay namin ang muling pagkabuhay ng katawan.",
        ),
    ),
    Meditation(
        Words("Revelation 12:1", "Pahayag 12:1"),
        Words(
            "John sees a woman in heaven with a crown of twelve stars. As we ponder this image, we honor Mary as our Queen and ask her to pray for us.",
            "Sa pangitain ni Juan, may isang babae sa langit na may koronang labindalawang bituin. Sa pagninilay sa larawang ito, pinararangalan natin si Maria bilang Reyna at hinihiling ang kanyang panalangin.",
        ),
        Words("Whom shall I entrust to Mary’s prayers?", "Sino ang ipagdarasal ko sa tulong ni Maria?"),
        Words(
            "Mary, Queen of Peace, pray for our family and for the whole world.",
            "Maria, Reyna ng Kapayapaan, ipanalangin mo ang aming pamilya at ang buong daigdig.",
        ),
    ),
)
