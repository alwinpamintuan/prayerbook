package prayerbook.core

import prayerbook.pack.Guide
import prayerbook.pack.Presentation
import prayerbook.pack.ReadingLayout
import prayerbook.pack.guideParagraphs

/** These layouts only project existing text. No content, audio or Studio cue IDs are rewritten. */
enum class PassageStyle { FAMILIAR, ANGELUS, LITANY, STATION, NOVENA, EXAMINATION }

data class PassageLayout(val style: PassageStyle, val pages: List<List<Cue>>) {
    fun chapter(index: Int) = (index / 2).coerceAtMost(3)
}

private fun String.linesForPrayer() = split('\n').filter(String::isNotBlank)

private fun paragraphs(lines: List<String>, response: Boolean = false) = lines.mapIndexed { i, text ->
    val voice = if (response && i == lines.lastIndex && i > 0) Voice.RESPONSE else Voice.LEAD
    Cue("line-$i", "", text, voice, beginsPrayer = i == 0)
}

private fun angelus(parts: List<String>, language: Language): PassageLayout? {
    if (parts.size != 9 || listOf(0, 2, 4).any { parts[it].linesForPrayer().size != 2 }) return null
    val ave = hailMary.cues(language)
    val petition = prayForUs.cues(language)
    // An edited edition keeps its actual wording even when a built-in response no longer matches.
    fun spoken(i: Int, reference: List<Cue>) =
        if (parts[i] == reference.joinToString(" ") { it.text }) reference
        else paragraphs(parts[i].linesForPrayer(), response = true)
    val pages = buildList {
        for (i in listOf(0, 2, 4)) {
            add(paragraphs(parts[i].linesForPrayer(), response = true))
            add(spoken(i + 1, ave))
        }
        add(spoken(6, petition))
        add(listOf(Cue("angelus-close", parts[7], parts[8], Voice.LEAD)))
    }
    return PassageLayout(PassageStyle.ANGELUS, pages)
}

/** Edition-specific defaults live here, so desktop preview and Android agree on the same passages.
 * Existing guides with other structures keep their exact validated layout. */
fun passageLayout(id: String, language: Language, text: String, guide: Guide?): PassageLayout? {
    val hint = guide?.presentation ?: Presentation.AUTOMATIC
    if (hint == Presentation.AUTOMATIC && (guide?.layout ?: ReadingLayout.PLAIN) != ReadingLayout.PLAIN)
        return null
    val parts = guideParagraphs(text)
    if (parts.isEmpty()) return null
    fun single(style: PassageStyle, response: Boolean = true) =
        PassageLayout(style, listOf(paragraphs(parts, response)))
    fun reflections() = PassageLayout(PassageStyle.EXAMINATION, parts.map { paragraphs(listOf(it)) })
    fun invocations() = if (parts.all { it.linesForPrayer().size == 2 })
        PassageLayout(PassageStyle.LITANY, parts.map { paragraphs(it.linesForPrayer(), response = true) })
    else null
    return when (hint) {
        Presentation.PRAYER -> single(PassageStyle.FAMILIAR, response = false)
        Presentation.REFLECTION -> reflections()
        Presentation.LITANY -> invocations()
        Presentation.NINE_DAYS -> single(PassageStyle.NOVENA)
        Presentation.AUTOMATIC -> when {
            id == "pack/prayerbook.everyday/examination-of-conscience" && guide?.privateReading == true -> reflections()
            guide?.privateReading == true -> null
            id == "pack/prayerbook.everyday/angelus" -> angelus(parts, language)
            id.startsWith("pack/prayerbook.litanies/") && parts.size > 1 -> invocations()
            station.matches(id) -> single(PassageStyle.STATION)
            nineDay.matches(id) -> single(PassageStyle.NOVENA)
            else -> null
        }
    }
}

private val station = Regex("pack/prayerbook[.]stations/station-(0[1-9]|1[0-4])")
private val nineDay = Regex("pack/prayerbook[.](novenas/(joseph|jude)|filipino/simbang-gabi|departed/pasiyam|shrines/santo-nino)-[1-9]")
