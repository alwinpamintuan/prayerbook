package prayerbook.devotions

import prayerbook.pack.Guide
import prayerbook.pack.Occasion
import prayerbook.pack.Occasion.*

/** Short household prayers that open directly from the occasion index. */
internal fun occasions() = devotionalAlbum(
    "occasions", "Life’s Moments", "Mga Sandali sa Buhay",
    listOf(
        reading(
            "birthday", "On a Birthday", "Sa Kaarawan",
            """
            Father, thank You for the life we celebrate today. We remember those who cared for our loved one from childhood, the people who taught us to love, and the years You have given us together.

            Bless the one whose birthday we celebrate. Send good friends along the way, give courage for the year ahead, and let our home always be a place of welcome. Through Christ our Lord. Amen.
            """,
            """
            Ama, salamat sa buhay na ipinagdiriwang namin ngayon. Naaalala namin ang mga kumalinga sa kaniya mula pagkabata, ang mga nagturo sa amin na magmahal, at ang mga taon ng aming pagsasama.

            Pagpalain Mo ang may kaarawan. Pagkalooban Mo siya ng mabubuting kaibigan at lakas ng loob sa darating na taon. Nawa’y lagi siyang makadama ng pagtanggap sa aming tahanan. Hinihiling namin ito sa pamamagitan ni Kristong aming Panginoon. Amen.
            """, intentions(CELEBRATIONS, FAMILY, GRATITUDE)
        ),
        reading(
            "abroad", "For Loved Ones Working Abroad", "Para sa mga Nagtatrabaho sa Ibang Bansa",
            """
            Jesus, You knew what it was to live far from home. Watch over the one we miss today, at work, on the road or at sea. Send a kind companion when the hours are long.

            Teach us to listen across the distance. Keep our family close in prayer until we sit together at one table again. Amen.
            """,
            """
            Hesus, naranasan Mo ring mamuhay nang malayo sa sariling bayan. Ingatan Mo ang mahal naming nasa ibang bansa, sa trabaho, sa paglalakbay o sa laot. Nawa’y may makasama siyang mabuting kaibigan sa mga oras ng pangungulila.

            Turuan Mo kaming makinig sa isa’t isa kahit magkalayo. Pagbuklurin Mo kami sa panalangin hanggang sa muli kaming magsalo sa iisang hapag. Amen.
            """, intentions(FAMILY, WORK, PROTECTION)
        ),
        reading(
            "work", "Looking for Work", "Sa Paghahanap ng Trabaho",
            """
            Saint Joseph, you earned your family’s bread with your hands. Pray for me as I look for honest work. Help me speak truthfully about what I can do and be willing to learn.

            Lord, sustain those who depend on me. When another day passes without an answer, give me strength to try again tomorrow. Amen.
            """,
            """
            San Jose, itinaguyod mo ang iyong pamilya sa sariling sikap at paggawa. Ipanalangin mo akong makahanap ng marangal na trabaho. Tulungan mo akong maging tapat tungkol sa aking kakayahan at maging handang matuto.

            Panginoon, kalingain Mo ang mga umaasa sa akin. Kapag lumipas na naman ang isang araw na walang sagot, bigyan Mo ako ng lakas na muling sumubok bukas. Amen.
            """, intentions(WORK, PEACE)
        ),
        reading(
            "exam", "Before an Exam", "Bago ang Pagsusulit",
            """
            Holy Spirit, quiet my thoughts. Help me read each question carefully, remember what I have learned and answer honestly.

            Thank You for my teachers and for everyone who made it possible for me to study. May I use what I learn in the service of others. Amen.
            """,
            """
            Espiritu Santo, payapain Mo ang aking isip. Tulungan Mo akong basahing mabuti ang bawat tanong, alalahanin ang aking pinag-aralan at sumagot nang tapat.

            Salamat sa aking mga guro at sa lahat ng tumulong upang ako’y makapag-aral. Magamit ko nawa ang aking natutuhan sa paglilingkod sa kapwa. Amen.
            """, intentions(WORK, PEACE)
        ),
        reading(
            "decision", "Facing a Difficult Decision", "Sa Mahirap na Pagpapasiya",
            """
            Lord, I bring You the choice before me. Let me be still long enough to notice whose needs I have overlooked. Give me the humility to ask for wise counsel.

            Show me the next loving thing I can do. Give me courage to choose it, even when it costs me something. Amen.
            """,
            """
            Panginoon, inilalapit ko sa Iyo ang pasiyang kailangan kong gawin. Sa katahimikan, tulungan Mo akong makita kung kaninong pangangailangan ang nakaligtaan ko. Bigyan Mo ako ng kababaang-loob na humingi ng mabuting payo.

            Ipakita Mo sa akin ang susunod na hakbang na magagawa ko nang may pagmamahal. Bigyan Mo ako ng tapang na piliin ito kahit may kaakibat na sakripisyo. Amen.
            """, intentions(DECISIONS, PEACE)
        ),
        reading(
            "surgery", "Before Surgery", "Bago Operahan",
            """
            Lord Jesus, stay beside our loved one as the doors close and we wait outside. Guide the hands of the surgical team and give each person caring for the sick a clear mind and a gentle heart.

            Help us hold one another up through the waiting and the days of recovery. In Your mercy, hear us. Amen.
            """,
            """
            Panginoong Hesus, samahan Mo ang mahal namin sa buhay habang hinihintay namin siya sa labas ng silid-opera. Gabayan Mo ang lahat ng mag-oopera sa kaniya. Pagkalooban Mo ng malinaw na isip at mapagkalingang puso ang bawat nag-aalaga sa kaniya.

            Tulungan Mo kaming magdamayan habang naghihintay at sa mga araw ng kaniyang pagpapagaling. Sa Iyong awa, dinggin Mo kami. Amen.
            """, intentions(HEALING, FAMILY)
        ),
        reading(
            "storm", "During a Typhoon or Flood", "Sa Gitna ng Bagyo o Baha",
            """
            Father, shelter the families who have left their homes. Protect our neighbors, the rescuers and those still on the road. Help us notice who may need a hand.

            Give us calm minds to follow good advice and generous hearts to share food, shelter and a place to rest. Amen.
            """,
            """
            Ama, kupkupin Mo ang mga pamilyang lumikas. Ingatan Mo ang aming mga kapitbahay, ang mga sumasagip at ang mga nasa daan pa. Tulungan Mo kaming makita kung sino ang nangangailangan ng tulong.

            Pagkalooban Mo kami ng mahinahong isip upang makasunod sa mabuting payo at ng pusong bukás sa pagbabahagi ng pagkain, masisilungan at mapagpapahingahan. Amen.
            """, intentions(PROTECTION, PEACE)
        ),
        reading(
            "reconciliation", "After a Family Argument", "Pagkatapos ng Alitan sa Pamilya",
            """
            Jesus, You heard the words I wish I could take back. Help me see the hurt I caused and apologize without making excuses.

            Give us patience when an answer takes time. Teach us to listen with respect, to tell the truth gently and to begin again in peace. Amen.
            """,
            """
            Hesus, narinig Mo ang mga salitang nais ko sanang bawiin. Tulungan Mo akong makita ang sakit na naidulot ko at humingi ng tawad nang walang pagdadahilan.

            Pagkalooban Mo kami ng pasensiya sa paghihintay ng tugon. Turuan Mo kaming makinig nang may paggalang, magsabi ng totoo nang may hinahon at magsimulang muli nang payapa. Amen.
            """, intentions(FORGIVENESS, FAMILY)
        )
    ),
    attribution = "Original household prayers in English and Filipino · Prayerbook family edition"
)

private fun intentions(vararg values: Occasion) = Guide(occasions = values.toList())
