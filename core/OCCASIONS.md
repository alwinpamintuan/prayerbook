# Prayer guides for family occasions

These five English and Filipino collections add 43 text entries to the [family catalog](CONTENT.md). All are available offline. The reference links below explain the editorial decisions. No text needs to be fetched at prayer time.

The editorial team should compare both languages with the family’s practice and seek pastoral and permissions review before public distribution. These household prayers make no claim of approval by a shrine or diocese. Keep the source and usage credit for each language when revising a guide.

## For the Departed

The 0.9.2 [family booklets](src/main/kotlin/prayerbook/core/DepartedBooklets.kt) combine the existing entries with [household readings and petitions](src/main/kotlin/prayerbook/core/DepartedReadings.kt). The short Undas option reads the installed text. The family and Rosary orders include two untimed moments of remembrance, reflections inspired by Psalm 130 and John 6:37–40, responses, Eternal Rest and a closing prayer. An embedded Rosary shares the booklet’s opening and closing. Its optional litany replaces shorter petitions. The family chooses the mystery set. Remember names aloud or silently.

The two Scripture reflections are paraphrases. Review the order, both translations and permissions with the family and a pastoral adviser before release. A household may follow a different order.

Studio retains the existing 13 entry IDs and all nine day keys. It can update the underlying catalog prayers. The booklet order and additional reflections ship with the shared Kotlin library. The editor does not yet author new booklet orders.

[Thirteen entries](src/main/kotlin/prayerbook/devotions/Departed.kt) cover a family gathering at a wake, nine prayers for the Pasiyam, the fortieth day, the first anniversary and a brief Undas visit to a grave. The family chooses when to begin the nine days. The forty-day prayer and anniversary mark occasions for remembrance without making claims about when a soul enters heaven.

The Filipino customs are described in [Katekistang Agapay-Alagad, printed page 105](https://www.cbcp-eccce.org/wp-content/uploads/2022/10/011722-KATEKISTANG-AGAPAY-ALAGAD-CEC-VEV-DIGITAL.pdf#page=133). The [Montalban parish](https://srapmontalban.org/services/funerals/) describes the practice of keeping vigil. The [USCCB guide](https://www.usccb.org/prayers/prayers-death-and-dying) distinguishes prayer with someone who is dying from prayer after death. This collection is for the latter. The wake recalls Jesus weeping for Lazarus in John 11. The Pasiyam reuses the Sign of the Cross, adds an original intention each day and concludes with a rendering of Eternal Rest. The wake’s nine exchanges are a family prayer outside the funeral rites.

## Mass & Adoration

In 0.9.4 the [Holy Hour](src/main/kotlin/prayerbook/core/CrossBooklets.kt) uses the four meditations and closing prayer from the six-part visit. The short visit retains the first paragraph about setting aside a few minutes. The hour alternates adoration, thanksgiving, listening and intercession with voluntary silence. No sound, required duration or record of sacramental participation is involved. Spiritual Communion, Anima Christi, Before Mass and Thanksgiving after Communion remain independent prayers.

[Five entries](src/main/kotlin/prayerbook/devotions/Eucharist.kt) offer personal preparation before Mass, thanksgiving after Communion, spiritual communion, a rendering of Anima Christi and a quiet visit to the Blessed Sacrament. The visit has six steps with room for silence at the reader’s own pace. It contains no instructions for conducting exposition or Benediction.

The [Compendium, Appendix A](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_en.html) gives the traditional Latin Anima Christi. The family edition renders its petitions freely in both languages. The [US Catholic Catechism for Adults](https://ccc.usccb.org/sites/default/files/flipbooks/uscca/files/assets/basic-html/page-562.html) and the [USCCB’s quiet reflection guide](https://www.usccb.org/beliefs-and-teachings/vocations/eucharistic-hour-for-church-vocations) inform the spiritual communion and silent prayer themes.

## Preparing for Confession

[Three private readings](src/main/kotlin/prayerbook/devotions/Confession.kt) offer a seven-step examination, a six-step guide to approaching a priest, and thanksgiving after the sacrament. The examination is a starting point. Readers can ask a priest for guidance. There is no field for entering sins and no text presented as a priest’s absolution. All three entries carry the private reading flag.

The order follows [the Catechism, 1480](https://www.vatican.va/content/catechism/en/part_two/section_two/chapter_two/article_4/xi_the_celebration_of_the_sacrament_of_penance.index.html). See also [the acts of the penitent](https://www.vatican.va/content/catechism/en/part_two/section_two/chapter_two/article_4/vii_the_acts_of_the_penitent.html), [canon 988](https://www.vatican.va/archive/cod-iuris-canonici/eng/documents/cic_lib4-cann959-997_en.html), [the USCCB’s examinations of conscience](https://www.usccb.org/prayer-and-worship/sacraments-and-sacramentals/penance/examinations-of-conscience) and [the Archdiocese of Washington’s practical guide](https://www.usccb.org/resources/ADW-Brochure.pdf#page=2).

## Shrine Devotions at Home

The [0.9.3 booklets](src/main/kotlin/prayerbook/core/ShrineBooklets.kt) add an opening and closing Sign of the Cross and pauses for intentions and thanksgiving to the weekly responses. Friday in Cebu remains its own prayer. Each Santo Niño, Saint Joseph or Saint Jude day uses a separate four-part order. First Friday joins the reflection to the Sacred Heart litany and silence. First Saturday includes a complete Rosary and an optional 15-minute meditation. A reader may leave at any time. The app keeps no record of Communion, Confession or consecutive Fridays or Saturdays.

[Fourteen entries](src/main/kotlin/prayerbook/devotions/Shrines.kt) include three weekly family prayers with responses, two monthly meditations and nine distinct prayers to the Santo Niño. The prior short prayers remain in Filipino Devotions. The new home texts are original compositions. Someone following a public celebration should use the shrine’s booklet to follow its exact wording, hymns and responses.

- [Baclaran](https://www.baclaranchurch.org/) offers Wednesday devotions. The family prayer recalls Mary’s intercession at Cana in John 2. Compare the shrine’s [English booklet](https://www.baclaranchurch.org/assets/revised-novena-english.pdf#page=1) and [Tagalog booklet](https://www.baclaranchurch.org/assets/revised-novena-tagalog.pdf#page=1).
- [Quiapo Church](https://quiapochurch.com.ph/devotion/friday-devotion/) describes Friday devotion to Jesus Nazareno. The family prayer recalls Simon of Cyrene’s help in Luke 23. The shrine publishes [English](https://quiapochurch.com.ph/wp-content/uploads/2025/01/ENGLISH-NOVENA.pdf) and [Tagalog](https://quiapochurch.com.ph/wp-content/uploads/2025/01/TAGALOG-NOVENA.pdf) editions.
- [The Cebu basilica](https://santoninodecebubasilica.org/chronicles/discovering-the-original-author-of-the-novenario-of-santo-nino/) distinguishes its [Friday perpetual novena](https://santoninodecebubasilica.org/pray/perpetual-novena-to-sto-nino/) from its [nine-day novena](https://santoninodecebubasilica.org/pray/9-days-novena-to-sto-nino-de-cebu/). Prayerbook separates its weekly prayer from its family novena. The nine original petitions draw on childhood scenes in Matthew 2 and Luke 2.
- The First Friday and First Saturday meditations draw on John 19 and Luke 2 respectively. See [Dilexit Nos, paragraph 84](https://www.vatican.va/content/francesco/en/encyclicals/documents/20241024-enciclica-dilexit-nos.html) and [the Shrine of Fátima](https://www.fatima.pt/en/pages/first-saturdays). These brief aids cover personal reflection. A screen completion records no sacramental participation.

## Life’s Moments

[Eight original household prayers](src/main/kotlin/prayerbook/devotions/Occasions.kt) cover birthdays, family members working overseas, a job search, examinations, a difficult decision, surgery, a typhoon or flood, and reconciliation after a family disagreement. They support people praying together or alone. The prayers give no medical or emergency instructions.

For context on families separated by work, see the [CBCP pastoral letter on Filipino migrant workers](https://cbcponline.net/comfort-my-people-comfort-them-isaias-401-a-pastoral-letter-on-filipino-migrant-workers/). The [USCCB collection on care for the sick](https://www.usccb.org/prayers/prayers-health-and-dignity-sick) gives context for accompanying someone before surgery. The family edition uses its own wording in both languages.

[Content tests](src/test/kotlin/prayerbook/devotions/GuidedCollectionsTest.kt) check the availability of both languages, intention coverage, privacy flags, cue boundaries, distinct daily prayers, schedules and responses.


## Editorial boundaries

The Psalm 130 and John 6 passages are devotional paraphrases. The ten petitions for the departed, additional instructions and closing texts are drafts. They require bilingual and pastoral review. The family's preferred order and publication permissions remain open. The church landscapes are decorative and do not depict exact buildings.

- The family order draws on the [Archdiocese of Manila’s circular](https://rcam.org.ph/family-prayer-for-the-faithful-departed-and-reminder-on-the-proper-and-reverent-treatment-of-cremated-remains/) and the [UST-hosted family prayer](https://www.ust.edu.ph/wp-content/uploads/2023/10/CI21-ATCH-Family-Prayer-for-the-Faithful-Departed.pdf). For variation in local practice, see the [Cavite family guide](https://static.s123-cdn.com/uploads/4127526/normal_5f8e6bfda21a2.pdf) and the [Directory on Popular Piety, §260](https://www.vatican.va/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20020513_vers-direttorio_en.html).
- The shrine guides are household adaptations. For public services consult the [Baclaran](https://www.baclaranchurch.org/assets/revised-novena-english.pdf), [Quiapo](https://quiapochurch.com.ph/wp-content/uploads/2025/01/TAGALOG-NOVENA.pdf) and [Cebu](https://santoninodecebubasilica.org/pray/9-days-novena-to-sto-nino-de-cebu/) publications. See the [series notes](SERIES.md).
