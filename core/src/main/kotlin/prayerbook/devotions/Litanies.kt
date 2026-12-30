package prayerbook.devotions

import prayerbook.pack.Album
import prayerbook.pack.Entry

internal fun litanies(): Album = devotionalAlbum(
    "litanies", "Litanies", "Mga Litanya",
    listOf(
        litany(
            "loreto", "Litany of Loreto", "Litanya sa Loreto",
            opening + mary.map { Verse(it, pray) } + lambOfGod + marianConclusion,
        ),
        litany(
            "sacred-heart", "Litany of the Sacred Heart of Jesus", "Litanya sa Kabanal-banalang Puso ni Hesus",
            opening + heart.map { (en, fil) ->
                Verse(Phrase("Heart of Jesus, $en", "Puso ni Hesus, $fil"), mercy)
            } + lambOfGod + heartConclusion,
        ),
        litany(
            "saints", "Litany of the Saints", "Litanya ng mga Santo",
            kyrie + saints + deliverances.map { Verse(it, deliver) } + intentions.map { Verse(it, hear) } +
                saintsConclusion,
        ),
    ),
).copy(version = 2)

// Each unit is one call and one response. Both languages must have identical boundaries.
private data class Phrase(val en: String, val fil: String)
private data class Verse(val call: Phrase, val response: Phrase)

private fun litany(id: String, en: String, fil: String, verses: List<Verse>): Entry = reading(
    id, en, fil,
    verses.joinToString("\n\n") { "${it.call.en}\n${it.response.en}" },
    verses.joinToString("\n\n") { "${it.call.fil}\n${it.response.fil}" },
)

private val mercy = Phrase("have mercy on us.", "maawa Ka sa amin.")
private val pray = Phrase("pray for us.", "ipanalangin mo kami.")
private val prayTogether = Phrase("pray for us.", "ipanalangin ninyo kami.")
private val deliver = Phrase("deliver us, O Lord.", "iligtas Mo kami, Panginoon.")
private val hear = Phrase("we ask You, hear our prayer.", "isinasamo naming dinggin Mo kami.")
private val amen = Phrase("Amen.", "Amen.")

private val kyrie = listOf(
    Verse(Phrase("Lord,", "Panginoon,"), mercy),
    Verse(Phrase("Christ,", "Kristo,"), mercy),
    Verse(Phrase("Lord,", "Panginoon,"), mercy),
)

private val hearUs = Verse(
    Phrase("Christ, hear us.", "Kristo, pakinggan Mo kami."),
    Phrase("Christ, graciously hear us.", "Kristo, dinggin Mo kami."),
)

private val opening = kyrie + listOf(
    hearUs,
    Verse(Phrase("God, our heavenly Father,", "Diyos Amang nasa langit,"), mercy),
    Verse(Phrase("God the Son, who redeemed the world,", "Diyos Anak na tumubos sa sanlibutan,"), mercy),
    Verse(Phrase("God the Holy Spirit,", "Diyos Espiritu Santo,"), mercy),
    Verse(Phrase("Most Holy Trinity, one God,", "Kabanal-banalang Santatlo, iisang Diyos,"), mercy),
)

private val lamb = Phrase(
    "Lamb of God, who takes away the sins of the world,",
    "Kordero ng Diyos na nag-aalis ng mga kasalanan ng sanlibutan,",
)

private val lambOfGod = listOf(
    Verse(lamb, Phrase("spare us, O Lord.", "patawarin Mo kami, Panginoon.")),
    Verse(lamb, Phrase("graciously hear us, O Lord.", "dinggin Mo kami, Panginoon.")),
    Verse(lamb, mercy),
)

private val marianConclusion = listOf(
    Verse(
        Phrase("Pray for us, holy Mother of God.", "Ipanalangin mo kami, Banal na Ina ng Diyos."),
        Phrase(
            "May we be made worthy of what Christ has promised.",
            "Nawa’y maging karapat-dapat kami sa mga ipinangako ni Kristo.",
        ),
    ),
    Verse(
        Phrase(
            "Let us pray. Lord our God, keep us, Your servants, sound in body and soul. " +
                "Through the prayers of Mary, the blessed Virgin, free us from the sorrows that weigh on us today " +
                "and welcome us into everlasting joy. Through Christ our Lord.",
            "Manalangin tayo. Panginoon naming Diyos, ingatan Mo ang kalusugan ng aming katawan at kaluluwa. " +
                "Sa panalangin ng Mahal na Birheng Maria, palayain Mo kaming mga lingkod Mo sa pighati ngayon " +
                "at papasukin sa galak na walang hanggan. Sa pamamagitan ni Kristong aming Panginoon.",
        ),
        amen,
    ),
)

private val heartConclusion = listOf(
    Verse(
        Phrase("Jesus, gentle and lowly of heart,", "Hesus, maamo at mapagpakumbaba ang puso,"),
        Phrase("shape our hearts after Yours.", "gawin Mong katulad ng Iyong puso ang aming mga puso."),
    ),
    Verse(
        Phrase(
            "Let us pray. Eternal Father, look upon the Heart of Your beloved Son. " +
                "Remember the praise and the sacrifice He offered You for us. Forgive us as we seek Your mercy, " +
                "through Jesus Christ, Your Son, who lives and reigns with You in the unity of the Holy Spirit, " +
                "God for ever and ever.",
            "Manalangin tayo. Amang walang hanggan, masdan Mo ang Puso ng minamahal Mong Anak. " +
                "Alalahanin Mo ang papuri at sakripisyong inialay Niya sa Iyo para sa amin. " +
                "Patawarin Mo kaming dumudulog sa Iyong awa sa pamamagitan ng Iyong Anak na si Hesukristo, " +
                "na nabubuhay at naghaharing kasama Mo at ng Espiritu Santo, iisang Diyos magpasawalang hanggan.",
        ),
        amen,
    ),
)

private val mary = listOf(
    Phrase("Holy Mary,", "Santa Maria,"),
    Phrase("Holy Mother of God,", "Banal na Ina ng Diyos,"),
    Phrase("Holy Virgin of virgins,", "Banal na Birhen ng mga birhen,"),
    Phrase("Mother of Christ,", "Ina ni Kristo,"),
    Phrase("Mother of the Church,", "Ina ng Simbahan,"),
    Phrase("Mother of mercy,", "Ina ng awa,"),
    Phrase("Mother of divine grace,", "Ina ng biyaya ng Diyos,"),
    Phrase("Mother of hope,", "Ina ng pag-asa,"),
    Phrase("Mother most pure,", "Inang napakadalisay,"),
    Phrase("Mother most chaste,", "Inang kalinis-linisan,"),
    Phrase("Mother ever a virgin,", "Inang nanatiling birhen,"),
    Phrase("Mother free from stain,", "Inang walang bahid ng dungis,"),
    Phrase("Mother dearly loved,", "Inang lubos na minamahal,"),
    Phrase("Mother worthy of wonder,", "Inang kahanga-hanga,"),
    Phrase("Mother of good counsel,", "Ina ng mabuting payo,"),
    Phrase("Mother of our Creator,", "Ina ng Lumikha sa atin,"),
    Phrase("Mother of our Savior,", "Ina ng ating Tagapagligtas,"),
    Phrase("Virgin of great prudence,", "Birheng lubos na maingat,"),
    Phrase("Virgin worthy of reverence,", "Birheng karapat-dapat igalang,"),
    Phrase("Virgin of great renown,", "Birheng bantog sa lahat,"),
    Phrase("Virgin mighty in power,", "Birheng makapangyarihan,"),
    Phrase("Virgin rich in mercy,", "Birheng puspos ng awa,"),
    Phrase("Virgin ever faithful,", "Birheng laging tapat,"),
    Phrase("Mirror of justice,", "Salamin ng katarungan,"),
    Phrase("Seat of wisdom,", "Luklukan ng karunungan,"),
    Phrase("Cause of our joy,", "Dahilan ng aming kagalakan,"),
    Phrase("Spiritual vessel,", "Sisidlang espirituwal,"),
    Phrase("Vessel of honor,", "Sisidlan ng karangalan,"),
    Phrase("Vessel of singular devotion,", "Sisidlan ng bukod-tanging kabanalan,"),
    Phrase("Mystical rose,", "Rosang mistika,"),
    Phrase("Tower of David,", "Tore ni David,"),
    Phrase("Tower of ivory,", "Toreng garing,"),
    Phrase("House of gold,", "Bahay na ginto,"),
    Phrase("Ark of the covenant,", "Kaban ng tipan,"),
    Phrase("Gate of heaven,", "Pinto ng langit,"),
    Phrase("Morning star,", "Tala sa umaga,"),
    Phrase("Health of the sick,", "Kagalingan ng mga maysakit,"),
    Phrase("Refuge of sinners,", "Kanlungan ng mga makasalanan,"),
    Phrase("Comfort of migrants,", "Aliw ng mga nandarayuhan,"),
    Phrase("Consoler of those who suffer,", "Tagapag-aliw ng mga nagdurusa,"),
    Phrase("Help of Christians,", "Saklolo ng mga Kristiyano,"),
    Phrase("Queen of angels,", "Reyna ng mga anghel,"),
    Phrase("Queen of patriarchs,", "Reyna ng mga patriyarka,"),
    Phrase("Queen of prophets,", "Reyna ng mga propeta,"),
    Phrase("Queen of apostles,", "Reyna ng mga apostol,"),
    Phrase("Queen of martyrs,", "Reyna ng mga martir,"),
    Phrase("Queen of confessors of the faith,", "Reyna ng mga nagpahayag ng pananampalataya,"),
    Phrase("Queen of virgins,", "Reyna ng mga birhen,"),
    Phrase("Queen of all saints,", "Reyna ng lahat ng banal,"),
    Phrase("Queen conceived free from original sin,", "Reynang ipinaglihing walang kasalanang mana,"),
    Phrase("Queen taken up into heaven,", "Reynang iniakyat sa langit,"),
    Phrase("Queen of the most holy Rosary,", "Reyna ng kabanal-banalang Rosaryo,"),
    Phrase("Queen of families,", "Reyna ng mga pamilya,"),
    Phrase("Queen of peace,", "Reyna ng kapayapaan,"),
)

// Order follows the 33 invocations in Acta Sanctae Sedis, vol. 31, p. 191.
private val heart = listOf(
    Phrase("Son of the everlasting Father,", "Anak ng Amang walang hanggan,"),
    Phrase("formed by the Holy Spirit in the Virgin’s womb,", "hinubog ng Espiritu Santo sa sinapupunan ng Birhen,"),
    Phrase("united in being to the Word of God,", "kaisa ng Salita ng Diyos,"),
    Phrase("of boundless majesty,", "walang hanggan ang kamahalan,"),
    Phrase("sacred temple of the Lord,", "banal na templo ng Diyos,"),
    Phrase("dwelling of the Most High,", "tahanan ng Kataas-taasan,"),
    Phrase("house of God and heaven’s gate,", "bahay ng Diyos at pintuan ng langit,"),
    Phrase("burning furnace of charity,", "pugong nag-aalab sa pag-ibig,"),
    Phrase("abode of justice and love,", "tahanan ng katarungan at pag-ibig,"),
    Phrase("overflowing with kindness and love,", "nag-uumapaw sa kabutihan at pag-ibig,"),
    Phrase("fathomless depth of every virtue,", "di-masukat na lalim ng lahat ng kabutihang-asal,"),
    Phrase("worthy of every praise,", "karapat-dapat sa lahat ng papuri,"),
    Phrase("king and center of every heart,", "hari at sentro ng bawat puso,"),
    Phrase("in whom all wisdom and knowledge lie hidden,", "taglay ang lahat ng yaman ng dunong at kaalaman,"),
    Phrase("in whom the fullness of the Godhead dwells,", "tahanan ng kaganapan ng pagka-Diyos,"),
    Phrase("delight of the Father,", "kinalulugdan ng Ama,"),
    Phrase("from whose abundance we have all received,", "pinagkunan nating lahat ng saganang biyaya,"),
    Phrase("longing of the everlasting hills,", "pinananabikan ng mga burol na walang hanggan,"),
    Phrase("patient and rich in mercy,", "matiyaga at puspos ng awa,"),
    Phrase("generous to all who call upon You,", "bukas-palad sa lahat ng tumatawag sa Iyo,"),
    Phrase("wellspring of life and holiness,", "bukal ng buhay at kabanalan,"),
    Phrase("offered in atonement for our sins,", "inihandog na bayad-puri sa aming mga kasalanan,"),
    Phrase("covered with reproach,", "pinuspos ng paghamak,"),
    Phrase("crushed on account of our offenses,", "dinurog dahil sa aming mga sala,"),
    Phrase("obedient even unto death,", "masunurin hanggang kamatayan,"),
    Phrase("pierced by the lance,", "inulos ng sibat,"),
    Phrase("fount of every comfort,", "bukal ng lahat ng kaaliwan,"),
    Phrase("our life and resurrection,", "aming buhay at muling pagkabuhay,"),
    Phrase("our peace and reconciliation,", "aming kapayapaan at pagkakasundo,"),
    Phrase("victim offered for sinners,", "handog na sakripisyo para sa mga makasalanan,"),
    Phrase("salvation of those who hope in You,", "kaligtasan ng mga umaasa sa Iyo,"),
    Phrase("hope of those who die in You,", "pag-asa ng mga namamatay sa Iyo,"),
    Phrase("joy of all the saints,", "kagalakan ng lahat ng banal,"),
)

private fun saint(en: String, fil: String) = Verse(Phrase("$en,", "$fil,"), pray)
private fun group(en: String, fil: String) = Verse(Phrase("$en,", "$fil,"), prayTogether)

// The two Philippine martyrs belong with their fellow witnesses. Keep names in both languages
// together so that the response to a single person or to a group is always unambiguous.
private val saints = listOf(
    saint("Holy Mary, Mother of God", "Santa Maria, Ina ng Diyos"),
    saint("Saint Michael", "San Miguel"),
    saint("Saint Gabriel", "San Gabriel"),
    saint("Saint Raphael", "San Rafael"),
    group("All holy angels of God", "Lahat ng banal na anghel ng Diyos"),
    saint("Saint John the Baptist", "San Juan Bautista"),
    saint("Saint Joseph", "San Jose"),
    group("All holy patriarchs and prophets", "Lahat ng banal na patriyarka at propeta"),

    group("Saints Peter and Paul", "San Pedro at San Pablo"),
    saint("Saint Andrew", "San Andres"),
    saint("Saint James the Greater", "Santiago Mayor"),
    saint("Saint John", "San Juan"),
    saint("Saint Thomas", "Santo Tomas"),
    saint("Saint James the Less", "Santiago Menor"),
    saint("Saint Philip", "San Felipe"),
    saint("Saint Bartholomew", "San Bartolome"),
    saint("Saint Matthew", "San Mateo"),
    saint("Saint Simon", "San Simon"),
    saint("Saint Jude Thaddeus", "San Judas Tadeo"),
    saint("Saint Matthias", "San Matias"),
    saint("Saint Barnabas", "San Bernabe"),
    saint("Saint Luke", "San Lucas"),
    saint("Saint Mark", "San Marcos"),
    group("All holy apostles and evangelists", "Lahat ng banal na apostol at ebanghelista"),
    saint("Saint Mary Magdalene", "Santa Maria Magdalena"),
    group("All holy disciples of the Lord", "Lahat ng banal na alagad ng Panginoon"),

    group("Holy Innocents", "Mga Banal na Sanggol na Walang Malay"),
    saint("Saint Stephen", "San Esteban"),
    saint("Saint Ignatius of Antioch", "San Ignacio ng Antioquia"),
    saint("Saint Lawrence", "San Lorenzo"),
    group("Saints Perpetua and Felicity", "Santa Perpetua at Santa Felicitas"),
    saint("Saint Agnes", "Santa Ines"),
    saint("Saint Cecilia", "Santa Cecilia"),
    saint("Saint Lorenzo Ruiz", "San Lorenzo Ruiz"),
    saint("Saint Pedro Calungsod", "San Pedro Calungsod"),
    group("All holy martyrs", "Lahat ng banal na martir"),

    saint("Saint Gregory the Great", "San Gregorio Magno"),
    saint("Saint Ambrose", "San Ambrosio"),
    saint("Saint Augustine", "San Agustin"),
    saint("Saint Athanasius", "San Atanasio"),
    saint("Saint Basil", "San Basilio"),
    saint("Saint Martin of Tours", "San Martin ng Tours"),
    saint("Saint Jerome", "San Jeronimo"),
    group("All holy bishops and doctors of the Church", "Lahat ng banal na obispo at pantas ng Simbahan"),
    saint("Saint Benedict", "San Benito"),
    group("Saints Francis and Dominic", "San Francisco at Santo Domingo"),
    saint("Saint Francis Xavier", "San Francisco Javier"),
    saint("Saint John Vianney", "San Juan Maria Vianney"),
    group("All holy priests and deacons", "Lahat ng banal na pari at diyakono"),
    saint("Saint Clare of Assisi", "Santa Clara ng Asisi"),
    saint("Saint Catherine of Siena", "Santa Catalina ng Siena"),
    saint("Saint Teresa of Ávila", "Santa Teresa ng Avila"),
    saint("Saint Thérèse of Lisieux", "Santa Teresita ng Lisieux"),
    saint("Saint Faustina Kowalska", "Santa Faustina Kowalska"),
    group("All holy men and women in religious life", "Lahat ng banal na relihiyoso at relihiyosa"),
    group("Saints Joachim and Anne", "San Joaquin at Santa Ana"),
    saint("Saint Monica", "Santa Monica"),
    group("All holy men and women of God", "Lahat ng banal na lalaki at babae ng Diyos"),
)

private val deliverances = listOf(
    Phrase("In Your mercy,", "Sa Iyong awa,"),
    Phrase("From every evil,", "Sa lahat ng kasamaan,"),
    Phrase("From every sin,", "Sa lahat ng kasalanan,"),
    Phrase("From the snares of the devil,", "Sa mga patibong ng diyablo,"),
    Phrase("From anger, hatred and ill will,", "Sa galit, poot at masamang hangarin,"),
    Phrase("From hunger, sickness and war,", "Sa gutom, sakit at digmaan,"),
    Phrase("From everlasting death,", "Sa kamatayang walang hanggan,"),
    Phrase("By the mystery of Your becoming flesh,", "Sa misteryo ng Iyong pagkakatawang-tao,"),
    Phrase("By Your birth among us,", "Sa Iyong pagsilang sa piling namin,"),
    Phrase("By Your baptism and holy fasting,", "Sa Iyong binyag at banal na pag-aayuno,"),
    Phrase("By Your cross and suffering,", "Sa Iyong krus at pagpapakasakit,"),
    Phrase("By Your death and resurrection,", "Sa Iyong kamatayan at muling pagkabuhay,"),
    Phrase("By Your ascension in glory,", "Sa maluwalhati Mong pag-akyat sa langit,"),
    Phrase("By the outpouring of the Holy Spirit,", "Sa pagbuhos ng Espiritu Santo,"),
    Phrase("On the day of judgment,", "Sa araw ng paghuhukom,"),
)

private val intentions = listOf(
    Phrase("We sinners turn to You,", "Kaming makasalanan ay dumudulog sa Iyo,"),
    Phrase("Forgive us our sins,", "Patawarin Mo ang aming mga sala,"),
    Phrase("Lead us to a true change of heart,", "Akayin Mo kami sa tunay na pagbabagong-loob,"),
    Phrase("Guide and defend Your holy Church,", "Patnubayan at ipagtanggol Mo ang Iyong banal na Simbahan,"),
    Phrase("Keep the Pope and all the bishops faithful to the Gospel,", "Panatilihin Mong tapat sa Ebanghelyo ang Santo Papa at lahat ng obispo,"),
    Phrase("Strengthen all who serve at Your altar,", "Palakasin Mo ang mga naglilingkod sa Iyong dambana,"),
    Phrase("Bring those preparing for baptism to new life in You,", "Pagkalooban Mo ng bagong buhay sa Iyo ang mga naghahanda sa binyag,"),
    Phrase("Gather Your scattered children into one family,", "Pag-isahin Mo ang mga anak Mong nagkakawatak-watak,"),
    Phrase("Grant peace and justice to every nation,", "Ipagkaloob Mo ang kapayapaan at katarungan sa lahat ng bansa,"),
    Phrase("Give a safe home to those who have fled danger,", "Bigyan Mo ng ligtas na tahanan ang mga lumikas sa panganib,"),
    Phrase("Guard all who travel by land, air or sea,", "Ingatan Mo ang mga naglalakbay sa lupa, sa himpapawid at sa dagat,"),
    Phrase("Bless the harvest and the hands that feed us,", "Pagpalain Mo ang ani at ang mga nagpapakain sa amin,"),
    Phrase("Care for the poor, the sick and the lonely,", "Kalingain Mo ang mga dukha, maysakit at nag-iisa,"),
    Phrase("Comfort all who mourn,", "Aliwin Mo ang lahat ng nagdadalamhati,"),
    Phrase("Teach us to love even those who hurt us,", "Turuan Mo kaming mahalin maging ang mga nananakit sa amin,"),
    Phrase("Grant eternal rest to those who have died,", "Pagkalooban Mo ng walang hanggang kapahingahan ang mga yumao,"),
    Phrase("Jesus, Son of the living God,", "Hesus, Anak ng Diyos na buhay,"),
)

private val saintsConclusion = listOf(
    hearUs,
    Verse(
        Phrase(
            "Let us pray. Father, in every age You have called men and women to walk with Your Son. " +
                "By the prayers of all Your saints, give us courage to serve You here and bring us at last " +
                "to their company in heaven. Through Christ our Lord.",
            "Manalangin tayo. Ama, sa bawat panahon ay tumatawag Ka ng mga lalaki at babae upang sumunod sa Iyong Anak. " +
                "Sa panalangin ng lahat ng banal, bigyan Mo kami ng tapang na maglingkod sa Iyo rito sa lupa " +
                "at sa huli ay isama Mo kami sa kanila sa langit. Sa pamamagitan ni Kristong aming Panginoon.",
        ),
        amen,
    ),
)
