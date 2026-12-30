# Prayer texts and recording scripts

These English and Filipino texts are a family review edition. Before public distribution, check each language against the family's preferred prayers and obtain an editorial and permissions review for the text, translations and recordings. This edition has no claim of church approval.

## What the app presents

| Source file | Contents and editorial choices |
| --- | --- |
| [Booklets for the departed](src/main/kotlin/prayerbook/core/DepartedBooklets.kt) | Bilingual family orders combine catalog entries, the existing Rosary, and [local reflections and responses](src/main/kotlin/prayerbook/core/DepartedReadings.kt). See the [source and adaptation notes](OCCASIONS.md). |
| [Shrines and novenas](src/main/kotlin/prayerbook/core/ShrineBooklets.kt) | Reuse the Shrine Devotions, Novenas and Litanies albums and the four Rosary sets. Studio supplies the prayer texts. Core defines the household order and pause prompts. These views add no duplicate entries to the catalog. |
| [Cross and Adoration](src/main/kotlin/prayerbook/core/CrossBooklets.kt) | Bring the fourteen ordered station texts and five Mass and Adoration entries into the same booklet reader. The optional hour is a second way to pray the short visit. Its four meditations and closing follow the installed text. |
| [Familiar readings](src/main/kotlin/prayerbook/core/FamiliarReadings.kt) | Seven prayers use traditional Catholic forms. The Filipino Act of Contrition and Guardian Angel Prayer use plain-language adaptations. The first five readings also appear in the Rosary. |
| [Mysteries](src/main/kotlin/prayerbook/core/Mysteries.kt) | Four sets of five mystery titles. The guide announces each subject, includes the optional Fatima prayer after each decade and finishes with the Hail Holy Queen, a response, closing prayer and Sign of the Cross. |
| [Mystery reflections](src/main/kotlin/prayerbook/core/MysteryReflections.kt) | Each mystery has an original bilingual scene, question and short prayer. The scenes summarize [Scripture](https://bible.usccb.org/bible) in our own words. For the Assumption and Coronation, Luke 1 and Revelation 12 offer images for meditation as in the [Holy See’s Glorious Mysteries](https://www.vatican.va/special/rosary/documents/misteri_gloriosi_en.html). The reflections leave the recited prayers and bookmarks unchanged. |
| [Divine Mercy readings](src/main/kotlin/prayerbook/core/MercyReadings.kt) | The Chaplet uses the five-decade sequence and three concluding invocations. It omits the optional long prayers from the Diary. The Three O’Clock Prayer and nine brief petitions are original prayers for this edition. Each petition is meant to precede the same Chaplet. |
| [Schedule](src/main/kotlin/prayerbook/core/RosarySchedule.kt) | The weekly calendar follows the Holy See. The seasonal setting changes only four Advent Sundays and the six Sundays of Lent through Palm Sunday. |
| [Philippine calendar](CALENDAR.md) | Bilingual feast and season labels, selected household devotions and suggested novena dates point to existing prayers. The date never sets progress. |

The [Holy See’s weekly schedule](https://press.vatican.va/special/rosary/documents/misteri_en.html) and the [US bishops’ guide](https://www.usccb.org/how-to-pray-the-rosary) informed the mystery sets, order and seasonal options. The [Dominican Rosary Center](https://www.rosarycenter.org/how-to-pray-the-rosary-prayers-of-the-rosary) provides a Tagalog reference for comparison. A Filipino reader should check regional phrasing and pronunciation.

The Marian Fathers describe the [order of the Chaplet](https://thedivinemercy.org/message/devotions/pray-the-chaplet), [nine intentions](https://thedivinemercy.org/message/devotions/novena) and [permissions process](https://thedivinemercy.org/house/copyright). Treat those references as editorial guidance. Document the exact source, permission and attribution for the final Chaplet wording before publishing.

## Fourteen Studio collections

The [shared catalog](src/main/kotlin/prayerbook/devotions/Devotions.kt) contains 125 entries. Together with 22 built-in items and nine shared Divine Mercy petitions, the app has 138 distinct items across 17 collections. The nine petitions appear under two headings with shared progress and favorites. The bundled Litanies are revision 2. The other thirteen Studio albums are revision 1. All have family-only credit records. Previously installed family edits of Litanies at revision 2 keep priority. Publishing a change in Studio advances the revision. English and Filipino refer to the same entry.

| Collection | Editorial basis |
| --- | --- |
| Everyday, Marian and Filipino devotions | [Source notes](DAILY.md) identify the adaptations, traditional forms and nine original Simbang Gabi meditations for use outside Mass. |
| Novenas, Litanies and Stations | [Series notes](SERIES.md) document the three expanded home litanies with 208 exchanges in each language. They remain private devotional adaptations. |
| [Healing & Comfort](src/main/kotlin/prayerbook/devotions/Healing.kt) | Four family prayers. The first recalls Mark 5. The last includes a personal rendering of Eternal Rest. |
| [Family & Protection](src/main/kotlin/prayerbook/devotions/Family.kt) | Three original prayers and a traditional Saint Michael prayer with a Filipino rendering for review. The prayer for married couples draws on John 2. |
| [Liturgical Seasons](src/main/kotlin/prayerbook/devotions/Seasons.kt) | Eight original prayers for home use, including four weeks of Advent, a Christmas blessing at the crib, Lent, Holy Week and Easter. The garden and Easter reflections draw on Matthew 26 and John 20. |
| For the Departed, Mass & Adoration, Preparing for Confession, Shrine Devotions at Home and Life’s Moments | [Editorial notes](OCCASIONS.md) describe 43 bilingual items, including two new nine-day series, prayers with group responses, private preparation for Confession and short prayers for family occasions. |

These texts are for private devotion. Obtain language, editorial and rights review before wider distribution. Revisit each item's source record when introducing a different translation or a recording.

## From readings to audio

Run `./gradlew :core:exportGuides` from the repo root. Windows users can run `.\gradlew.bat :core:exportGuides`. The [exporter](src/test/kotlin/prayerbook/core/ExportGuides.kt) writes the English Hail Mary sample script to `.work/guides/en/hail-mary.tsv`. The ten bilingual Rosary and Chaplet scripts in `.work/guides/{en,fil}/` are for future narration. Each UTF-8 TSV row has a clip ID, speaker and text, with no header. One row corresponds to one occurrence in the final recording.

In [Prayers](src/main/kotlin/prayerbook/core/Prayers.kt), a prayer ID identifies the same devotion across languages. A clip ID can repeat within an edition. Use the language, recording revision and cue index to resume at the correct occurrence. Keep a decade and bead unchanged through the lead and response. Bead zero marks a phrase outside the small beads. Decade zero covers opening or closing phrases.

After a text or sequence change, export again and regenerate affected audio and cue timings under a new recording revision. Run `./gradlew :core:test --tests 'prayerbook.core.*'`. The [checks](src/test/kotlin/prayerbook/core/PrayersTest.kt) cover prayer order, bilingual alignment, clip reuse, the narration script and calendar boundaries. Listen to both editions before accepting a recording.
