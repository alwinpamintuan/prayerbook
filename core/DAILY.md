# Daily prayer and devotional readings

These three bilingual albums are for private family review. The wording is devotional. It carries no claim of Church approval. Before public distribution, check both languages with a Catholic editor, confirm Filipino terms with a native speaker and review permissions for the shared prayers in [the core text notes](CONTENT.md).

## Everyday Prayers

[Everyday.kt](src/main/kotlin/prayerbook/devotions/Everyday.kt) contains an original Morning Offering following the intentions of the [traditional offering](https://www.usccb.org/prayers/morning-offering). The two meal prayers, evening examination of conscience and night prayer are original.

The Angelus follows the [traditional pattern of three announcements and responses](https://www.usccb.org/prayers/angelus). The English and Filipino versions render its verses and closing prayer in our own words. The three Hail Marys and the final petition use the same wording as the Rosary.

## Marian Devotions

[Marian.kt](src/main/kotlin/prayerbook/devotions/Marian.kt) reuses the Hail Holy Queen directly from the Rosary. The Memorare and Regina Caeli are new devotional renderings of the traditional prayers. For structure and meaning see the [Memorare](https://www.usccb.org/prayers/memorare) and the Latin prayers in the [Compendium, Appendix A](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_en.html).

The Magnificat is a personal prayer paraphrase of Luke 1, verses 46–55. The [Family Psalter](https://www.usccb.org/resources/USCCB%20Family%20Psalter.pdf#page=20) identifies the passage. Its published translation is outside this edition.

## Filipino Devotions

[Filipino.kt](src/main/kotlin/prayerbook/devotions/Filipino.kt) contains original prayers inspired by the [Santo Niño of Cebu](https://santoninodecebubasilica.org/organizations/cofradia-del-sto-nino/), [Jesus Nazareno in Quiapo](https://quiapochurch.com.ph/devotion/hesus-nazareno/) and [Our Mother of Perpetual Help in Baclaran](https://www.baclaranchurch.org/). These short prayers are independent of the shrines’ own novenas.

The nine Simbang Gabi meditations accompany the [Filipino celebration before Christmas](https://www.vatican.va/content/francesco/en/homilies/2019/documents/papa-francesco_20191215_omelia-comunitacattolica-filippina.pdf#page=2). Each is an original personal reflection and prayer outside Mass. The sequence uses no lectionary or Mass texts.

Run `./gradlew :core:test --tests prayerbook.devotions.DailyTest` to check album sizes, bilingual text, shared Rosary wording and the nine-day sequence.
