package prayerbook.core

import java.time.LocalDate

enum class Language { EN, FIL }
enum class Mystery { JOYFUL, LUMINOUS, SORROWFUL, GLORIOUS }
enum class Voice { LEAD, RESPONSE }

/**
 * A spoken phrase. The same clip id can recur in several places. Its source language
 * and recording revision belong to the audio edition, not the clip id.
 *
 * Decades and beads start at 1. A zero marks a phrase outside a decade or its ten
 * small beads. The three introductory Hail Marys use beads 1–3 with decade 0.
 * A true [beginsPrayer] marks the start of a reading group, including each repetition.
 */
data class Cue(
    val id: String,
    val title: String,
    val text: String,
    val voice: Voice,
    val decade: Int = 0,
    val bead: Int = 0,
    val mystery: String? = null,
    val beginsPrayer: Boolean = true,
)

/** Use the cue index to distinguish individual occurrences of a repeated prayer. */
data class Prayer(val id: String, val title: String, val cues: List<Cue>)

object Prayers {
    /** The caller supplies the phone's local date so a running prayer never changes at midnight. */
    fun today(date: LocalDate, seasonal: Boolean = false): Mystery =
        RosarySchedule.forDate(date, seasonal)

    fun rosary(mystery: Mystery, language: Language): Prayer {
        val set = mysteries.getValue(mystery)
        val cues = buildList {
            fun recite(text: Reading, decade: Int = 0, bead: Int = 0, subject: String? = null) {
                addAll(text.cues(language, decade, bead, subject))
            }

            recite(sign)
            recite(creed)
            recite(ourFather)
            for (bead in 1..3) recite(hailMary, bead = bead)
            recite(glory)

            set.subjects.forEachIndexed { index, name ->
                val decade = index + 1
                val subject = name[language]
                add(
                    Cue(
                        id = "${set.id}-$decade-lead",
                        title = set.title[language],
                        text = subject,
                        voice = Voice.LEAD,
                        decade = decade,
                        mystery = subject,
                    ),
                )
                recite(ourFather, decade, subject = subject)
                for (bead in 1..10) recite(hailMary, decade, bead, subject)
                recite(glory, decade, subject = subject)
                recite(fatima, decade, subject = subject)
            }

            recite(hailHolyQueen)
            recite(prayForUs)
            recite(rosaryClosing)
            recite(sign)
        }
        return Prayer("rosary-${set.id}", set.title[language], cues)
    }

    fun chaplet(language: Language): Prayer {
        val cues = buildList {
            addAll(sign.cues(language))
            addAll(ourFather.cues(language))
            addAll(hailMary.cues(language))
            addAll(creed.cues(language))
            for (decade in 1..5) {
                addAll(eternalFather.cues(language, decade))
                for (bead in 1..10) addAll(passion.cues(language, decade, bead))
            }
            repeat(3) { addAll(holyGod.cues(language)) }
            addAll(sign.cues(language))
        }
        return Prayer("chaplet", Words("Divine Mercy Chaplet", "Koronilya ng Banal na Awa")[language], cues)
    }

    fun familiar(language: Language): List<Prayer> =
        listOf(sign, ourFather, hailMary, glory, creed, contrition, guardianAngel).map { it.prayer(language) }

    fun mercy(language: Language): List<Prayer> = buildList {
        add(chaplet(language))
        add(threeOClock.prayer(language))
        novena.forEach { add(it.prayer(language)) }
    }

    fun all(language: Language): List<Prayer> =
        Mystery.entries.map { rosary(it, language) } + mercy(language) + familiar(language)
}

internal data class Words(val en: String, val fil: String) {
    operator fun get(language: Language) = when (language) {
        Language.EN -> en
        Language.FIL -> fil
    }
}

internal data class Line(val voice: Voice, val words: Words)

internal fun lead(en: String, fil: String) = Line(Voice.LEAD, Words(en, fil))
internal fun response(en: String, fil: String) = Line(Voice.RESPONSE, Words(en, fil))

internal class Reading(private val id: String, private val title: Words, vararg lines: Line) {
    // Allocate each clip id once, so repeated beads reuse the original string.
    private val clips = buildList {
        val uses = mutableMapOf<Voice, Int>()
        for (line in lines) {
            val n = uses.getOrDefault(line.voice, 0) + 1
            uses[line.voice] = n
            val suffix = if (n == 1) "" else "-$n"
            add("$id-${line.voice.name.lowercase()}$suffix" to line)
        }
    }

    fun prayer(language: Language) = Prayer(id, title[language], cues(language))

    fun cues(language: Language, decade: Int = 0, bead: Int = 0, mystery: String? = null): List<Cue> =
        clips.mapIndexed { index, (clipId, line) ->
            Cue(
                id = clipId,
                title = title[language],
                text = line.words[language],
                voice = line.voice,
                decade = decade,
                bead = bead,
                mystery = mystery,
                beginsPrayer = index == 0,
            )
        }
}
