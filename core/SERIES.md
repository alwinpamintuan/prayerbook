# Stations, novenas and litanies

These three albums contain bilingual text for private prayer. They have no audio or timing cues. Each language needs a pastoral, editorial and permissions review before public distribution.

## Stations of the Cross

The [0.9.4 booklet](src/main/kotlin/prayerbook/core/CrossBooklets.kt) frames the fourteen meditations with the household opening and closing. Each station begins with the same brief call and response. A complete Studio edition supplies each station's name and paragraphs in numeric order. Incomplete or mixed editions retain their individual readers, including media and custom step layouts.

[Stations.kt](src/main/kotlin/prayerbook/devotions/Stations.kt) follows the fourteen traditional stations in the [Holy See’s 2010 Way of the Cross](https://www.vatican.va/news_services/liturgy/2010/documents/ns_lit_doc_20100402_via-crucis_en.html). It uses the traditional three falls, Veronica and burial as the last station. Each reflection and short prayer was written for Prayerbook in English and Filipino.

## Novenas

[Novenas.kt](src/main/kotlin/prayerbook/devotions/Novenas.kt) keeps the nine days of each devotion together. The first series reuses the [Divine Mercy petitions](src/main/kotlin/prayerbook/core/MercyReadings.kt), following the [nine intentions described by the Marian Fathers](https://thedivinemercy.org/message/devotions/novena). Each petition can precede the Chaplet from the Divine Mercy collection. See the [text review notes](CONTENT.md) for provenance.

The nine days for each saint are original household devotions. The order and daily intentions are editorial choices. Joseph’s petitions draw on the Gospel themes of [Patris corde](https://www.vatican.va/content/francesco/en/apost_letters/documents/papa-francesco-lettera-ap_20201208_patris-corde.html). Jude’s prayer about asking questions recalls his exchange with Jesus in John 14, discussed in [Benedict XVI’s audience on Simon and Jude](https://www.vatican.va/content/benedict-xvi/en/audiences/2006/documents/hf_ben-xvi_aud_20061011.html).

## Litanies

[Litanies.kt](src/main/kotlin/prayerbook/devotions/Litanies.kt) defines revision 2 of `prayerbook.litanies`. It preserves all three entry IDs and expands the earlier selections. The English and Filipino prayers use traditional titles with new renderings and closing prayers for family use. Use the authorized liturgical books for public rites.

| Entry | Reading units | Order |
| --- | --- | --- |
| `loreto` | 67 | 8 opening exchanges, 54 Marian titles, 3 appeals to the Lamb of God, a final petition and a prayer |
| `sacred-heart` | 46 | 8 opening exchanges, 33 invocations, 3 appeals to the Lamb of God, a final petition and a prayer |
| `saints` | 95 | 3 opening exchanges, 58 calls to the saints, 15 prayers for deliverance, 17 intercessions, a plea to Christ and a prayer |

**Loreto.** The titles follow the [Holy See’s Litany of Loreto](https://www.vatican.va/special/rosary/documents/litanie-lauretane_en.html). The [2020 circular on three additions](https://press.vatican.va/content/salastampa/it/bollettino/pubblico/2020/06/20/0350/00805.html) fixes the positions of the petitions for mercy, hope and migrants.

**Sacred Heart.** The numbered Latin invocations in [Acta Sanctae Sedis, volume 31, page 191](https://www.vatican.va/archive/ass/documents/ASS-31-1898-99-ocr.pdf#page=191) supply the order and the three distinct replies to the Lamb of God. The [US bishops’ prayer](https://www.usccb.org/prayers/litany-sacred-heart-jesus) provides a modern reference for the closing exchange.

**Saints.** The [Holy See’s 2025 Easter Vigil booklet, pages 45–48](https://www.vatican.va/news_services/liturgy/libretti/2025/20250419-libretto-veglia-pasquale.pdf#page=45) provides the sequence of the Kyrie, saints, deliverances, petitions and conclusion. This household form includes every saint named there and adds other witnesses, including the Philippine martyrs [Lorenzo Ruiz](https://www.vatican.va/content/john-paul-ii/en/speeches/1987/october/documents/hf_jp-ii_spe_19871018_comunita-filippina.html) and [Pedro Calungsod](https://www.vatican.va/content/benedict-xvi/en/homilies/2012/documents/hf_ben-xvi_hom_20121021_canonizzazioni.html). The family petitions include work, travel, illness, bereavement and peace.

**Reader format.** Each unit has two lines, the call followed by the response. One empty line separates units. The two languages use the same boundaries. A plural Filipino response accompanies a group of saints. Preserve the revision with a saved reading position because the earlier edition has different boundaries.

The [series tests](src/test/kotlin/prayerbook/devotions/SeriesTest.kt) check album validation, IDs, order, both languages, responses and parity with the existing Mercy petitions.
