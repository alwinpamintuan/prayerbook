package prayerbook.core

internal val sign = Reading(
    "sign", Words("Sign of the Cross", "Tanda ng Krus"),
    lead(
        "In the name of the Father, and of the Son, and of the Holy Spirit. Amen.",
        "Sa ngalan ng Ama, at ng Anak, at ng Espiritu Santo. Amen.",
    ),
)

internal val ourFather = Reading(
    "our-father", Words("Our Father", "Ama Namin"),
    lead(
        "Our Father, who art in heaven, hallowed be thy name. Thy kingdom come, thy will be done on earth as it is in heaven.",
        "Ama namin, sumasalangit Ka. Sambahin ang ngalan Mo. Mapasaamin ang kaharian Mo. Sundin ang loob Mo dito sa lupa para nang sa langit.",
    ),
    response(
        "Give us this day our daily bread, and forgive us our trespasses, as we forgive those who trespass against us. And lead us not into temptation, but deliver us from evil. Amen.",
        "Bigyan Mo kami ngayon ng aming kakanin sa araw-araw, at patawarin Mo kami sa aming mga sala, para nang pagpapatawad namin sa nagkakasala sa amin. At huwag Mo kaming ipahintulot sa tukso, at iadya Mo kami sa lahat ng masama. Amen.",
    ),
)

internal val hailMary = Reading(
    "hail-mary", Words("Hail Mary", "Aba Ginoong Maria"),
    lead(
        "Hail Mary, full of grace, the Lord is with thee. Blessed art thou among women, and blessed is the fruit of thy womb, Jesus.",
        "Aba Ginoong Maria, napupuno ka ng grasya. Ang Panginoon ay sumasaiyo. Bukod kang pinagpala sa babaeng lahat, at pinagpala naman ang iyong anak na si Hesus.",
    ),
    response(
        "Holy Mary, Mother of God, pray for us sinners, now and at the hour of our death. Amen.",
        "Santa Maria, Ina ng Diyos, ipanalangin mo kaming makasalanan, ngayon at kung kami’y mamamatay. Amen.",
    ),
)

internal val glory = Reading(
    "glory", Words("Glory Be", "Luwalhati sa Ama"),
    lead(
        "Glory be to the Father, and to the Son, and to the Holy Spirit.",
        "Luwalhati sa Ama, at sa Anak, at sa Espiritu Santo.",
    ),
    response(
        "As it was in the beginning, is now, and ever shall be, world without end. Amen.",
        "Kapara noong unang-una, ngayon at magpakailanman, at magpasawalang hanggan. Amen.",
    ),
)

internal val creed = Reading(
    "creed", Words("Apostles’ Creed", "Sumasampalataya"),
    lead(
        "I believe in God, the Father almighty, Creator of heaven and earth. And in Jesus Christ, His only Son, our Lord, who was conceived by the Holy Spirit, born of the Virgin Mary,",
        "Sumasampalataya ako sa Diyos Amang makapangyarihan sa lahat, na may gawa ng langit at lupa. Sumasampalataya ako kay Hesukristo, iisang Anak ng Diyos, Panginoon nating lahat.",
    ),
    lead(
        "suffered under Pontius Pilate, was crucified, died and was buried. He descended into hell. The third day He arose again from the dead.",
        "Nagkatawang-tao Siya lalang ng Espiritu Santo, ipinanganak ni Santa Mariang Birhen. Pinagpakasakit ni Poncio Pilato, ipinako sa krus, namatay, inilibing. Nanaog sa kinaroroonan ng mga yumao.",
    ),
    lead(
        "He ascended into heaven, sitteth at the right hand of God, the Father almighty. From thence He shall come to judge the living and the dead.",
        "Nang may ikatlong araw, nabuhay na mag-uli. Umakyat sa langit. Naluluklok sa kanan ng Diyos Amang makapangyarihan sa lahat. Doon magmumulang paririto at huhukom sa nangabubuhay at nangamatay na tao.",
    ),
    response(
        "I believe in the Holy Spirit, the holy Catholic Church, the communion of saints, the forgiveness of sins, the resurrection of the body, and life everlasting. Amen.",
        "Sumasampalataya naman ako sa Diyos Espiritu Santo, sa banal na Simbahang Katolika, sa kasamahan ng mga banal, sa kapatawaran ng mga kasalanan, sa pagkabuhay na muli ng nangamatay na tao, at sa buhay na walang hanggan. Amen.",
    ),
)

internal val contrition = Reading(
    "contrition", Words("Act of Contrition", "Pagsisisi"),
    lead(
        "O my God, I am heartily sorry for having offended Thee. I detest all my sins because I dread the loss of heaven and the pains of hell, but most of all because they offend Thee, my God, who art all good and deserving of all my love.",
        "Diyos ko, buong puso kong pinagsisisihan ang aking mga kasalanan. Kinasusuklaman ko ang mga ito sapagkat natatakot akong mapawalay sa Iyo at maparusahan sa impiyerno. Higit sa lahat, nasaktan Kita, Diyos kong ubod ng buti at karapat-dapat sa buo kong pagmamahal.",
    ),
    lead(
        "I firmly resolve, with the help of Thy grace, to confess my sins, to do penance, and to amend my life. Amen.",
        "Sa tulong ng Iyong biyaya, ipinapasiya kong mangumpisal, magpenitensiya at magbagong-buhay. Amen.",
    ),
)

internal val guardianAngel = Reading(
    "guardian-angel", Words("Guardian Angel Prayer", "Panalangin sa Anghel na Tagatanod"),
    lead(
        "Angel of God, my guardian dear, to whom God’s love commits me here, ever this day be at my side, to light and guard, to rule and guide. Amen.",
        "Anghel ng Diyos, mahal kong tagatanod, sa iyo ako ipinagkatiwala ng Diyos sa Kanyang pag-ibig. Samahan mo ako sa maghapong ito. Tanglawan mo ako, ingatan, akayin at patnubayan. Amen.",
    ),
)
