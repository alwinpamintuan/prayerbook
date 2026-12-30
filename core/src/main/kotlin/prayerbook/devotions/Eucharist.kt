package prayerbook.devotions

import prayerbook.pack.Album
import prayerbook.pack.Guide
import prayerbook.pack.Occasion.*
import prayerbook.pack.ReadingLayout

internal fun eucharist(): Album = devotionalAlbum(
    "eucharist", "Mass & Adoration", "Misa at Adorasyon",
    listOf(
        reading(
            "before-mass", "Before Mass", "Bago ang Misa",
            """
                Lord Jesus, I have brought the noise of the day into this church. Help me grow quiet enough to hear Your word.

                I remember the person who asked me to pray, the one I find hard to love and the one who cannot be here today.

                At this Mass, unite my life with Your offering to the Father. Teach me to recognize my brothers and sisters in the people praying beside me. Amen.
            """,
            """
                Panginoong Hesus, dala ko pa sa simbahan ang ingay at gulo ng maghapon. Payapain Mo ang loob ko upang mapakinggan ko ang Iyong salita.

                Inaalala ko ang nagbilin sa aking ipagdasal siya, ang taong nahihirapan akong mahalin at ang hindi makadalo ngayon.

                Sa Misang ito, ilakip Mo ang buhay ko sa paghahandog Mo ng Iyong sarili sa Ama. Matutuhan ko nawang ituring na mga kapatid ang mga kasabay kong nananalangin. Amen.
            """,
            Guide(listOf(CHURCH)),
        ),
        reading(
            "thanksgiving", "Thanksgiving after Communion", "Pasasalamat Pagkatapos ng Komunyon",
            """
                Jesus, I have received You in Holy Communion. I thank You for giving Your very self to me. Let me stay with You in silence for a little while.

                Be with me when I return to the people who know me best. Let them hear a kinder voice when I answer and find a little more patience in me than yesterday.

                Make my life a thanksgiving to the Father, with You and in You. Amen.
            """,
            """
                Hesus, tinanggap Kita sa Banal na Komunyon. Salamat sa pagkakaloob Mo sa akin ng Iyong sarili. Hayaan Mo akong manahimik sandali sa Iyong piling.

                Samahan Mo ako sa pag-uwi ko sa mga taong lubos na nakakakilala sa akin. Maging mas magiliw nawa ang aking pagsagot at humaba pa ang pasensiya ko sa kanila.

                Maging pasasalamat nawa sa Ama ang buong buhay ko, kasama Mo at kaisa Mo. Amen.
            """,
            Guide(listOf(CHURCH, GRATITUDE)),
        ),
        reading(
            "spiritual-communion", "Spiritual Communion", "Espirituwal na Komunyon",
            """
                Lord Jesus, I believe You are truly present in the Blessed Sacrament. I love You and long to receive You.

                Since I cannot receive You sacramentally now, come into my heart in spirit. Draw me close to You and to the whole Church gathered around Your altar.

                Keep me faithful to You until I can receive You again in Holy Communion. Amen.
            """,
            """
                Panginoong Hesus, sumasampalataya akong tunay Kang naroroon sa Santísimo Sakramento. Mahal Kita at nasasabik akong tanggapin Ka.

                Dahil hindi ako makatatanggap ngayon ng Banal na Komunyon, pumarito Ka sa aking puso sa paraang espirituwal. Ilapit Mo ako sa Iyo at sa buong Simbahang nagkakatipon sa paligid ng Iyong altar.

                Tulungan Mo akong manatiling tapat sa Iyo hanggang sa muli Kitang matanggap sa Banal na Komunyon. Amen.
            """,
            Guide(listOf(CHURCH, HEALING)),
        ),
        reading(
            "anima-christi", "Anima Christi · Soul of Christ", "Anima Christi · Kaluluwa ni Kristo",
            """
                Soul of Christ, make me holy.
                Body of Christ, bring me salvation.
                Blood of Christ, fill me to overflowing.
                Water from the side of Christ, wash me clean.
                Passion of Christ, give me courage.

                Jesus, in Your goodness, hear my prayer.
                Shelter me within Your wounds.
                Never let me be parted from You.
                Defend me from the evil one.

                When death draws near, call me.
                Invite me to come to You,
                that I may join Your saints in praising You
                for ever and ever. Amen.
            """,
            """
                Kaluluwa ni Kristo, pabanalin Mo ako.
                Katawan ni Kristo, iligtas Mo ako.
                Dugo ni Kristo, puspusin Mo ako.
                Tubig na dumaloy sa tagiliran ni Kristo, hugasan Mo ako.
                Pagpapakasakit ni Kristo, palakasin Mo ang loob ko.

                Mabuting Hesus, dinggin Mo ang aking dalangin.
                Sa Iyong mga sugat, ikanlong Mo ako.
                Huwag Mong hayaang mawalay ako sa Iyo.
                Ipagtanggol Mo ako laban sa masama.

                Sa oras ng aking kamatayan, tawagin Mo ako.
                Anyayahan Mo akong lumapit sa Iyo,
                upang makiisa ako sa Iyong mga banal
                sa pagpupuri sa Iyo magpakailanman. Amen.
            """,
            Guide(listOf(CHURCH, DEVOTIONS, PROTECTION)),
        ),
        reading(
            "adoration", "A Visit to the Blessed Sacrament", "Pagdalaw sa Santísimo Sakramento",
            """
                Set aside five quiet minutes before the Blessed Sacrament, or stay longer if you wish. Pause after each prayer. Continue when you are ready.

                Jesus, here I am before You. You know how much is on my mind. For this moment, I want simply to be with You. I adore You, my Lord and my God.

                I recall a kindness I received today. Lord, help me recognize Your care in that small gift. In the silence I thank You for it.

                I bring You a decision I have been turning over in my mind. What am I afraid of losing? Help me listen for what love asks of me.

                I name before You someone who is tired, someone who has hurt me and someone who has no one to pray for them. Jesus, stay close to each of them.

                Before I leave, I think of one person I can serve today. Jesus, help me carry the peace of this visit to that person. Let all I do give glory to the Father. Amen.
            """,
            """
                Maglaan ng limang minutong tahimik sa harap ng Santísimo Sakramento. Maaari kang magtagal kung nais mo. Huminto sandali matapos ang bawat panalangin. Magpatuloy kapag handa ka na.

                Hesus, narito ako sa Iyong harapan. Alam Mo kung gaano karami ang iniisip ko. Sa sandaling ito, nais ko lamang na makapiling Ka. Sinasamba Kita, Panginoon ko at Diyos ko.

                Ginugunita ko ang isang kabutihang tinanggap ko ngayon. Panginoon, ipakita Mo sa akin ang pagkalinga Mo sa munting handog na iyon. Sa katahimikan, pinasasalamatan Kita.

                Inilalapit ko sa Iyo ang matagal ko nang pinag-iisipang pasiya. Ano ang natatakot akong mawala sa akin? Tulungan Mo akong pakinggan kung ano ang hinihingi sa akin ng pag-ibig.

                Binabanggit ko sa Iyo ang pangalan ng isang pagod na pagod, ng isang nakasakit sa akin at ng isang walang nagdarasal para sa kanya. Hesus, samahan Mo ang bawat isa sa kanila.

                Bago umalis, iisipin ko kung sino ang mapaglilingkuran ko ngayon. Hesus, tulungan Mo akong maibahagi sa kanya ang kapayapaang natagpuan ko rito. Maluwalhati nawa ang Ama sa lahat ng gagawin ko. Amen.
            """,
            Guide(listOf(CHURCH, PEACE, DECISIONS), layout = ReadingLayout.STEPS),
        ),
    ),
    attribution = "Private devotions. The Anima Christi is a devotional rendering of the Latin prayer in the Compendium of the Catechism, Appendix A.",
)
