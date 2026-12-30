package prayerbook.devotions

import prayerbook.core.Language
import prayerbook.core.hailHolyQueen
import prayerbook.pack.Album
import prayerbook.pack.Entry

internal fun marian(): Album = devotionalAlbum(
    "marian", "Marian Devotions", "Mga Debosyon kay Maria",
    listOf(
        salveRegina(),
        reading(
            "memorare", "Memorare", "Alalahanin Mo",
            """
                Remember, most loving Virgin Mary, that no one ever heard of anyone being left unaided who sought shelter with you, begged your help or asked you to pray for them.

                With that trust I come to you, Virgin of virgins, my Mother. I stand before you, a sinner sorrowing for my sins.

                Mother of the Word made flesh, please do not turn away my petitions. In your mercy listen to me and answer my prayer. Amen.
            """,
            """
                Alalahanin mo, O Birheng Maria na puspos ng pag-ibig, na kailanma’y walang nabalitaang pinabayaan mo ang sinumang nagpakupkop sa iyo, humingi ng tulong o nakiusap na ipanalangin mo siya.

                Taglay ang tiwalang ito, lumalapit ako sa iyo, Birhen ng mga birhen, aking Ina. Narito ako sa iyong harapan, isang makasalanang nagsisisi.

                Ina ng Salitang nagkatawang-tao, huwag mo sanang talikuran ang aking mga kahilingan. Sa iyong habag, pakinggan mo ako at tugunin ang aking dalangin. Amen.
            """,
        ),
        reading(
            "regina-caeli", "Regina Caeli", "Reyna ng Langit",
            """
                Rejoice, O Queen of heaven, alleluia!
                The Son you were chosen to bear, alleluia,
                has risen, just as He promised, alleluia!
                Pray to God on our behalf, alleluia.

                Be glad, Virgin Mary, and sing for joy, alleluia!
                The Lord is indeed risen, alleluia!

                Let us pray.

                O God, You brought joy to the world by raising Your Son, our Lord Jesus Christ, from the dead. Through the prayers of His Mother, the Virgin Mary, let us share the joy of life eternal. Through Christ our Lord. Amen.
            """,
            """
                Magalak ka, Reyna ng langit, aleluya!
                Sapagkat ang Anak na iyong dinala sa sinapupunan, aleluya,
                ay muling nabuhay gaya ng Kanyang ipinangako, aleluya!
                Ipanalangin mo kami sa Diyos, aleluya.

                Matuwa ka at magalak, Birheng Maria, aleluya!
                Tunay na muling nabuhay ang Panginoon, aleluya!

                Manalangin tayo.

                O Diyos, naghatid Ka ng galak sa daigdig nang muli Mong buhayin ang Iyong Anak na si Hesukristong aming Panginoon. Sa panalangin ng Kanyang Inang si Birheng Maria, makibahagi nawa kami sa galak ng buhay na walang hanggan. Sa pamamagitan ni Kristong aming Panginoon. Amen.
            """,
        ),
        reading(
            "magnificat", "Magnificat", "Awit ni Maria",
            """
                Luke 1, verses 46–55

                With all my soul I praise the greatness of the Lord.
                My spirit delights in God who saves me.

                He has looked with favor on His lowly servant.
                From now on, people of every generation will count me blessed.
                The Mighty One has done great things for me.
                Holy is His name!

                His mercy reaches those who revere Him
                from one generation to the next.

                He has shown the power of His arm
                and scattered those whose hearts are proud.
                He has brought rulers down from their thrones
                and raised up the lowly.

                He has filled the hungry with good things
                and sent the rich away with empty hands.

                He has come to the aid of Israel, His servant,
                mindful of His mercy and His promise to our forebears,
                to Abraham and his descendants forever.
            """,
            """
                Lucas 1, mga talata 46–55

                Buong kaluluwa kong pinupuri ang kadakilaan ng Panginoon.
                Nagagalak ang aking diwa sa Diyos na aking Tagapagligtas.

                Nilingap Niya akong aba Niyang lingkod.
                Mula ngayon, tatawagin akong mapalad ng lahat ng salinlahi.
                Dakila ang mga ginawa sa akin ng Makapangyarihan.
                Banal ang Kanyang pangalan!

                Ang habag Niya sa mga gumagalang sa Kanya
                ay umaabot sa bawat salinlahi.

                Ipinamalas Niya ang lakas ng Kanyang bisig.
                Ikinalat Niya ang mga may palalong puso.
                Ibinaba Niya sa trono ang mga makapangyarihan
                at itinaas ang mga hamak.

                Binusog Niya ng mabubuting bagay ang mga gutom
                at pinaalis na walang dala ang mayayaman.

                Tinulungan Niya ang Israel na Kanyang lingkod.
                Inalaala Niya ang Kanyang habag at ang pangako Niya
                sa ating mga ninuno, kay Abraham at sa kanyang lahi magpakailanman.
            """,
        ),
    ),
)

private fun salveRegina(): Entry {
    val english = hailHolyQueen.prayer(Language.EN)
    val filipino = hailHolyQueen.prayer(Language.FIL)
    return reading(
        english.id, english.title, filipino.title,
        english.cues.joinToString("\n\n") { it.text },
        filipino.cues.joinToString("\n\n") { it.text },
    )
}
