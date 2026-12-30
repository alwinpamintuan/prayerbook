package prayerbook.core

import java.io.File

/** Narration tooling lives outside the shipped library. */
fun main(args: Array<String>) {
    require(args.size == 1) { "Expected the path of the guide output directory" }
    for (language in Language.entries) {
        val directory = File(args.single(), language.name.lowercase())
        check(directory.mkdirs() || directory.isDirectory) { "Cannot create $directory" }
        val guides = buildList {
            if (language == Language.EN) add(Prayers.familiar(language).single { it.id == "hail-mary" })
            // Keep the longer scripts ready for later editions. A script alone never enables playback.
            Mystery.entries.forEach { add(Prayers.rosary(it, language)) }
            add(Prayers.chaplet(language))
        }
        for (guide in guides) {
            val target = File(directory, guide.id.removePrefix("rosary-") + ".tsv")
            val contents = guide.script()
            if (!target.isFile || target.readText() != contents) target.writeText(contents)
            println("${target.relativeTo(directory.parentFile)} (${guide.cues.size} cues)")
        }
    }
}

internal fun Prayer.script(): String = cues.joinToString("\n", postfix = "\n") { cue ->
    require(cue.text.none { it == '\t' || it == '\r' || it == '\n' }) {
        "Unsupported tab or line break in ${cue.id}"
    }
    "${cue.id}\t${cue.voice}\t${cue.text}"
}
