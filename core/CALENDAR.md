# Philippine household calendar · 0.10

[PhilippineCalendar](src/main/kotlin/prayerbook/core/PhilippineCalendar.kt) takes the local civil date as input. It returns [selected celebrations and home devotions](src/main/kotlin/prayerbook/core/Observance.kt) in English and Filipino. A date without a featured item can still have a liturgical observance. The [source notes](CALENDAR-SOURCES.md) explains why the day, the suggested prayer and the reader’s saved place are independent.

## Dates and precedence

The [annual calculations](src/main/kotlin/prayerbook/core/LiturgicalYear.kt) apply the current pattern to the chosen year. They support home prayer. Historical calendars, diocesan variations, evening vigils, Mass schedules and personal obligations are outside the scope of this family edition.

- The year follows the Roman seasons. The calendar and seasonal Rosary share the existing Gregorian Easter calculation and the four Sundays before Christmas. Holy Thursday through Holy Saturday carry the Triduum label at civil-day granularity. Easter Sunday opens Easter Time. Ordinary weeks count forward before Lent and backward from week 34 after Pentecost. [Universal Norms on the Liturgical Year and the Calendar, nos. 4–7, 18–44 and 59–60](https://www.liturgyoffice.org.uk/Calendar/Info/GNLY.pdf)
- The Philippine pattern observes Epiphany on the Sunday within January 2–8, Ascension on the seventh Sunday of Easter and Corpus Christi two Sundays after Pentecost. When Epiphany is January 7 or 8, the Baptism of the Lord follows on Monday. [CBCP complementary norms, canon 1246](https://cbcponline.net/updated-complementary-norms-to-the-1983-canon-law-of-the-cbcp/) · [Roman Missal rubric quoted in the 2024 calendar advisories](https://www.usccb.org/resources/newsletter-2023-11.pdf#page=4)
- When March 19 occurs during Holy Week, the study uses the Saturday before Palm Sunday for Saint Joseph. The Annunciation moves past the Easter octave when it falls in Holy Week or the octave. Outside those dates, solemnities impeded by a Sunday in Lent or Advent move to Monday. Sunday takes precedence over the selected saint feasts and memorials. All Saints and All Souls keep their dates. [Universal Norms, nos. 5, 56 and 60](https://www.liturgyoffice.org.uk/Calendar/Info/GNLY.pdf) · [Archdiocese of Manila notes for November](https://rcam.org.ph/12898-2/)
- The January 9 devotion to Jesus Nazareno at Quiapo and the third Sunday fiesta of the Santo Niño in Cebu reflect Philippine practices. The Baptism takes the featured position if it coincides with January 9. [Quiapo Church](https://quiapochurch.com.ph/devotion/traslacion/) · [Basilica Minore del Santo Niño](https://santoninodecebubasilica.org/chronicles/why-is-the-fiesta-senor-held-every-third-sunday-of-january/)
- September 28 features San Lorenzo Ruiz and companions. October 21 features San Pedro Calungsod with the Philippine rank of feast. World Mission Sunday is a pastoral observance on the penultimate Sunday of October. [Dominicans in the Philippines](https://sacerdotes.op.org/post/philippines-philippine-province-receives-profession-of-12-new-members) · [Manila circular 2026–99](https://rcam.org.ph/feast-of-san-pedro-calungsod/) · [World Mission Sunday](https://www.usccb.org/committees/divine-worship/special-observances)
- A coincident First Friday or First Saturday home devotion remains available below the primary celebration. These use the same [rhythm rules](src/main/kotlin/prayerbook/core/PrayerCalendar.kt) as the prayer shelves.

## Suggested home prayer windows

These are editorial suggestions. A date can suggest a particular day in a novena. Only an explicit action in the reader changes completion. Household plans do not track Mass attendance.

| Plan | Inclusive nine-day suggestion |
| --- | --- |
| Saint Jude | October 19–27, before the usual [feast of Simon and Jude](https://www.vatican.va/content/francesco/en/audiences/2015/documents/papa-francesco_20151028_udienza-generale.html). |
| Simbang Gabi | December 16–24 for nine dawn reflections. The calendar lists the opening once under upcoming dates. Evening Mass times vary by parish. [Manila guidance](https://rcam.org.ph/misa-de-aguinaldo-simbang-gabi-masses-2/) |
| Santo Niño de Cebu | Thursday ten days before the fiesta through the Friday preceding it. This home schedule follows the pattern of the [2027 Cebu program](https://santoninodecebubasilica.org/events/fiesta-senor-2027-2/). |
| Saint Joseph | Nine days ending the day before the calendar’s Saint Joseph celebration. |
| Divine Mercy | Good Friday through the Saturday before Divine Mercy Sunday. [Marian Fathers](https://thedivinemercy.org/library/faq-common) |

Before public distribution, check each year against the Philippine Ordo and dated local corrections, particularly transferred solemnities. Review the bilingual labels with the family. The [domain tests](src/test/kotlin/prayerbook/core/PhilippineCalendarTest.kt) exercise the approved date, precedence, moveable celebrations, year boundaries and nine-day ranges.
