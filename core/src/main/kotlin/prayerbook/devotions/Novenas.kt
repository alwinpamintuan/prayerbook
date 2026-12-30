package prayerbook.devotions

import prayerbook.core.Language
import prayerbook.core.Prayers
import prayerbook.pack.Album
import prayerbook.pack.Entry

internal fun novenas(): Album = devotionalAlbum(
    "novenas", "Novenas", "Mga Nobena",
    buildList {
        // Keep the Mercy shelf and this album on exactly the same edition of each petition.
        val en = Prayers.mercy(Language.EN).drop(2)
        val fil = Prayers.mercy(Language.FIL).drop(2)
        require(en.size == 9 && fil.size == 9)
        en.zip(fil).forEachIndexed { index, (english, filipino) ->
            require(english.id == filipino.id)
            add(
                reading(
                    "mercy-${index + 1}", english.title, filipino.title,
                    english.cues.joinToString("\n\n") { it.text },
                    filipino.cues.joinToString("\n\n") { it.text },
                ),
            )
        }
        addAll(saintDays("joseph", "Saint Joseph", "San Jose", joseph))
        addAll(saintDays("jude", "Saint Jude", "San Judas Tadeo", jude))
    },
)

private data class Day(
    val intentionEn: String,
    val intentionFil: String,
    val prayerEn: String,
    val prayerFil: String,
)

private fun saintDays(slug: String, en: String, fil: String, days: List<Day>): List<Entry> =
    days.mapIndexed { index, petition ->
        val number = index + 1
        reading(
            "$slug-$number", "$en · Day $number", "$fil · Araw $number",
            "${petition.intentionEn}\n\n$en, ${petition.prayerEn}\n\nPray for us. Amen.",
            "${petition.intentionFil}\n\n$fil, ${petition.prayerFil}\n\nIpanalangin mo kami. Amen.",
        )
    }

private val joseph = listOf(
    Day(
        "For a listening heart", "Para sa pusong marunong makinig",
        "you made room for the word of God in the quiet of a dream. Ask the Lord to quiet my fears so I can hear Him before I make a decision.",
        "pinakinggan mo ang salita ng Diyos sa katahimikan ng isang panaginip. Hilingin mo sa Panginoon na payapain ang takot ko upang marinig ko Siya bago ako magpasiya.",
    ),
    Day(
        "For those preparing a home", "Para sa mga bumubuo ng tahanan",
        "you welcomed Mary into your home. Pray for those beginning a life together, that they may speak honestly about their hopes and treat each other with tenderness.",
        "tinanggap mo si Maria sa iyong tahanan. Ipagdasal mo ang mga nagsisimulang magsama upang maging tapat sila sa pagsasabi ng kanilang mga pangarap at magiliw sa isa’t isa.",
    ),
    Day(
        "For families seeking shelter", "Para sa mga pamilyang naghahanap ng masisilungan",
        "you cared for Mary and the newborn Jesus in Bethlehem. Remember the family looking for a safe place tonight. Help me see what I can share with them.",
        "inalagaan mo si Maria at ang sanggol na si Hesus sa Betlehem. Alalahanin mo ang pamilyang naghahanap ng ligtas na matutuluyan ngayong gabi. Ipakita mo sa akin kung ano ang maibabahagi ko sa kanila.",
    ),
    Day(
        "For those who must leave home", "Para sa mga kailangang lumisan",
        "you carried the Child away from danger in the night. Walk with those forced to leave their country and pray for a generous welcome at the end of their journey.",
        "inilayo mo ang Sanggol sa panganib sa dilim ng gabi. Samahan mo ang mga napilitang lisanin ang sariling bayan. Ipagdasal mong may bukas-palad na tatanggap sa kanila sa kanilang pagdating.",
    ),
    Day(
        "For honest work and fair wages", "Para sa marangal na trabaho at makatarungang sahod",
        "you fed your family by the work of your hands. Bring the needs of the unemployed and underpaid before Jesus. Teach me to honor the labor behind my daily bread.",
        "sa gawa ng iyong mga kamay ay pinakain mo ang iyong pamilya. Idulog mo kay Hesus ang mga walang trabaho at kapos ang sahod. Matuto sana akong magpasalamat sa mga nagpagod para sa pagkaing nasa hapag ko.",
    ),
    Day(
        "For fathers and all raising children", "Para sa mga ama at lahat ng nagpapalaki ng bata",
        "Jesus grew up in your care. Ask God to give parents patience for small questions, time for play and the humility to apologize when they are wrong.",
        "lumaki si Hesus sa iyong pangangalaga. Hilingin mo sa Diyos na magkaroon ang mga magulang ng tiyagang sumagot sa mga tanong, oras na makipaglaro at kababaang-loob na humingi ng tawad kapag nagkamali.",
    ),
    Day(
        "For families waiting for news", "Para sa mga pamilyang naghihintay ng balita",
        "you searched for Jesus with Mary in Jerusalem. Stay beside those waiting for news of someone they love. Ask the Lord to guide those looking for the missing.",
        "kasama si Maria, hinanap mo si Hesus sa Jerusalem. Damayan mo ang mga naghihintay ng balita tungkol sa mahal nila. Hilingin mo sa Panginoon na gabayan ang mga naghahanap sa nawawala.",
    ),
    Day(
        "For a faithful Church", "Para sa katapatan ng Simbahan",
        "guardian of the Holy Family, pray for the Church in every land. May our parish have a place at the table for the poor, the newcomer and the forgotten.",
        "tagapag-ingat ng Banal na Mag-anak, ipagdasal mo ang Simbahan sa lahat ng dako. Maglaan sana ang aming parokya ng puwang sa hapag para sa dukha, sa bagong dating at sa nakalimutan.",
    ),
    Day(
        "For a peaceful death", "Para sa mapayapang pagpanaw",
        "I entrust to your prayers the person I have carried in my heart through these nine days. Ask Jesus to stay with us in our last hour and bring us home to the Father.",
        "ipinagkakatiwala ko sa iyong panalangin ang taong nasa puso ko sa loob ng siyam na araw na ito. Hilingin mo kay Hesus na samahan tayo sa ating huling sandali at iuwi tayo sa piling ng Ama.",
    ),
)

private val jude = listOf(
    Day(
        "For a need that seems impossible", "Para sa pangangailangang tila wala nang lunas",
        "friend and apostle of Jesus, I name before Him the burden I can scarcely put into words. Pray that I may trust His love even while I wait.",
        "kaibigan at apostol ni Hesus, inihaharap ko sa Kanya ang pasaning halos hindi ko masabi. Ipagdasal mo akong magtiwala sa Kanyang pag-ibig habang naghihintay.",
    ),
    Day(
        "For courage to ask a question", "Para sa lakas ng loob na magtanong",
        "at the supper you brought your question to Jesus. Help me bring Him my doubts in prayer and listen carefully to the answer He gives through the Gospel.",
        "sa hapunan ay nagtanong ka kay Hesus. Tulungan mo akong idulog sa Kanya ang mga alinlangan ko at makinig sa sagot Niya sa pamamagitan ng Ebanghelyo.",
    ),
    Day(
        "For those living with illness", "Para sa mga may karamdaman",
        "please intercede for the person whose diagnosis has changed our days. Ask Christ for healing, for relief from pain and for wisdom for those giving care.",
        "ipamagitan mo ang taong may sakit na nagpabago sa takbo ng aming buhay. Hilingin mo kay Kristo ang paggaling niya, ang ginhawa sa sakit at ang karunungan ng mga nag-aalaga sa kanya.",
    ),
    Day(
        "For those in debt", "Para sa mga nabibigatan sa utang",
        "pray for families choosing between food and the next bill. May they find trustworthy counsel, fair terms and a neighbor willing to help without judgment.",
        "ipagdasal mo ang mga pamilyang kailangang mamili sa pagitan ng pagkain at bayarin. Makahanap sana sila ng tapat na payo, makatarungang kasunduan at kapwang tutulong nang walang paghuhusga.",
    ),
    Day(
        "For a friendship in pain", "Para sa nasirang pagkakaibigan",
        "bring before Jesus the silence between me and someone I miss. Ask for the grace to admit my part, to listen and to respect the time the other person needs.",
        "idulog mo kay Hesus ang pananahimik namin ng kaibigang hinahanap-hanap ko. Humingi ka ng biyaya para sa akin na umamin sa pagkukulang, makinig at igalang ang panahong kailangan niya.",
    ),
    Day(
        "For those facing loneliness", "Para sa mga nangungulila",
        "remember the person who eats alone and waits for a call. Help me think of someone I can visit or speak with today, and give me the kindness to listen.",
        "alalahanin mo ang taong mag-isang kumakain at naghihintay ng tawag. Tulungan mo akong maalala kung sino ang madadalaw o makakausap ko ngayon at makinig ako nang buong puso.",
    ),
    Day(
        "For strength to begin again", "Para sa lakas na magsimulang muli",
        "pray for those discouraged by a setback in recovery. Ask the Lord for a safe person to confide in and the courage to take the next small step.",
        "ipagdasal mo ang mga pinanghihinaan ng loob dahil muling nahirapan sa pagbangon. Hilingin mo sa Panginoon na may matagpuan silang mapagkakatiwalaan at magkaroon sila ng tapang na muling humakbang.",
    ),
    Day(
        "For the grace to persevere", "Para sa biyaya ng pagtitiyaga",
        "apostle of the Lord, pray with me when the answer seems far away. Help me return to prayer tomorrow with an open heart and do the good I can do today.",
        "apostol ng Panginoon, samahan mo akong magdasal kapag tila malayo pa ang sagot. Bukas ay makabalik sana ako sa panalangin nang bukas ang puso at ngayon ay magawa ko ang kabutihang kaya ko.",
    ),
    Day(
        "In thanksgiving and trust", "Bilang pasasalamat at pagtitiwala",
        "I thank God for those who have carried my intention with me. Place it once more before Jesus. May the kindness I have received reach another person through me.",
        "nagpapasalamat ako sa Diyos para sa mga nakiisa sa aking kahilingan. Ihain mo itong muli kay Hesus. Maibahagi ko sana sa iba ang kabutihang tinanggap ko.",
    ),
)
