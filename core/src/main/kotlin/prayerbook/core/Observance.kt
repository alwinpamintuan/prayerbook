package prayerbook.core

private enum class Kind(val label: Words) {
    SOLEMNITY(Words("Solemnity", "Dakilang kapistahan")),
    FEAST(Words("Feast", "Kapistahan")),
    MEMORIAL(Words("Memorial", "Paggunita")),
    COMMEMORATION(Words("Commemoration", "Paggunita")),
    SUNDAY(Words("Sunday", "Linggo")),
    HOLY_WEEK(Words("Holy Week", "Mahal na Araw")),
    LENT(Words("Lent", "Kuwaresma")),
    ADVENT(Words("Advent", "Adbiyento")),
    PRAYER(Words("Day of prayer", "Araw ng panalangin")),
    HOME(Words("Home devotion", "Debosyon sa tahanan")),
}

/** Featured celebrations, prayer days and household devotions. The label describes the
 * observance. It makes no statement about obligations or participation in the liturgy. */
enum class Observance(en: String, fil: String, private val kind: Kind) {
    MOTHER_OF_GOD("Mary, Mother of God", "Maria, Ina ng Diyos", Kind.SOLEMNITY),
    EPIPHANY("Epiphany of the Lord", "Pagpapakita ng Panginoon", Kind.SOLEMNITY),
    NAZARENE("Jesus Nazareno", "Hesus Nazareno", Kind.FEAST),
    BAPTISM("Baptism of the Lord", "Pagbibinyag sa Panginoon", Kind.FEAST),
    SANTO_NINO("Santo Niño", "Santo Niño", Kind.FEAST),
    PRESENTATION("Presentation of the Lord", "Pagdadala kay Hesus sa Templo", Kind.FEAST),
    ASH_WEDNESDAY("Ash Wednesday", "Miyerkules ng Abo", Kind.LENT),
    JOSEPH("Saint Joseph", "San Jose", Kind.SOLEMNITY),
    ANNUNCIATION("Annunciation of the Lord", "Pagpapahayag ng Magandang Balita kay Maria", Kind.SOLEMNITY),
    PALM_SUNDAY("Palm Sunday", "Linggo ng Palaspas", Kind.HOLY_WEEK),
    HOLY_THURSDAY("Holy Thursday", "Huwebes Santo", Kind.HOLY_WEEK),
    GOOD_FRIDAY("Good Friday", "Biyernes Santo", Kind.HOLY_WEEK),
    HOLY_SATURDAY("Holy Saturday", "Sabado de Gloria", Kind.HOLY_WEEK),
    EASTER("Easter Sunday", "Linggo ng Muling Pagkabuhay", Kind.SOLEMNITY),
    DIVINE_MERCY("Divine Mercy Sunday", "Linggo ng Banal na Awa", Kind.SUNDAY),
    ASCENSION("Ascension of the Lord", "Pag-akyat ng Panginoon sa Langit", Kind.SOLEMNITY),
    PENTECOST("Pentecost", "Pentekostes", Kind.SOLEMNITY),
    TRINITY("Most Holy Trinity", "Santatlong Diyos", Kind.SOLEMNITY),
    CORPUS_CHRISTI("Body and Blood of Christ", "Kabanal-banalang Katawan at Dugo ni Kristo", Kind.SOLEMNITY),
    SACRED_HEART("Sacred Heart of Jesus", "Mahal na Puso ni Hesus", Kind.SOLEMNITY),
    ASSUMPTION("Assumption of Mary", "Pag-aakyat kay Maria sa Langit", Kind.SOLEMNITY),
    NATIVITY_OF_MARY("Nativity of Mary", "Kapanganakan ni Maria", Kind.FEAST),
    LORENZO_RUIZ("San Lorenzo Ruiz and companions", "San Lorenzo Ruiz at mga kasama", Kind.FEAST),
    OUR_LADY_OF_THE_ROSARY("Our Lady of the Rosary", "Mahal na Birhen ng Santo Rosaryo", Kind.MEMORIAL),
    MISSION_SUNDAY("World Mission Sunday", "Linggo ng Misyon", Kind.PRAYER),
    PEDRO_CALUNGSOD("San Pedro Calungsod", "San Pedro Calungsod", Kind.FEAST),
    SIMON_AND_JUDE("Saints Simon and Jude", "San Simon at San Judas Tadeo", Kind.FEAST),
    ALL_SAINTS("All Saints", "Lahat ng mga Santo", Kind.SOLEMNITY),
    ALL_SOULS("All Souls’ Day", "Paggunita sa mga Yumao", Kind.COMMEMORATION),
    CHRIST_THE_KING("Christ the King", "Kristong Hari", Kind.SOLEMNITY),
    ADVENT("First Sunday of Advent", "Unang Linggo ng Adbiyento", Kind.ADVENT),
    IMMACULATE_CONCEPTION("Immaculate Conception", "Kalinis-linisang Paglilihi kay Maria", Kind.SOLEMNITY),
    SIMBANG_GABI("Simbang Gabi", "Simbang Gabi", Kind.HOME),
    CHRISTMAS("Christmas Day", "Pasko ng Pagsilang", Kind.SOLEMNITY),
    HOLY_FAMILY("Holy Family", "Banal na Mag-anak", Kind.FEAST),
    FIRST_FRIDAY("First Friday", "Unang Biyernes", Kind.HOME),
    FIRST_SATURDAY("First Saturday", "Unang Sabado", Kind.HOME);

    private val nameText = Words(en, fil)
    fun title(language: Language): String = nameText[language]
    fun rank(language: Language): String = kind.label[language]
}

enum class Season(en: String, fil: String) {
    ADVENT("Advent", "Adbiyento"),
    CHRISTMAS("Christmas Time", "Panahon ng Pasko"),
    ORDINARY("Ordinary Time", "Karaniwang Panahon"),
    LENT("Lent", "Kuwaresma"),
    TRIDUUM("Paschal Triduum", "Triduo ng Pasko ng Pagkabuhay"),
    EASTER("Easter Time", "Panahon ng Muling Pagkabuhay");

    private val nameText = Words(en, fil)
    fun title(language: Language): String = nameText[language]
}
