package app.prayerbook.data

import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.core.content.edit
import app.prayerbook.model.BookletMark
import prayerbook.core.BookletId
import prayerbook.core.BookletSpec

/** Most recently opened first, with one place per booklet (or day). */
internal class BookletStore(private val store: SharedPreferences, private val onPlaceSaved: () -> Unit = {}) {
    private var marks by mutableStateOf(store.getString("places", null).orEmpty().lines()
        .mapNotNull(BookletMark::decode))

    fun all(): List<BookletMark> = marks

    fun restartNovena(id: BookletId) {
        require(id.isNovena || id == BookletId.PASIYAM)
        save(marks.filterNot { it.spec.id == id })
    }

    fun previous(spec: BookletSpec) = marks.firstOrNull { it.spec.id == spec.id && it.spec.day == spec.day }

    fun update(spec: BookletSpec, mark: BookletMark?) {
        save(listOfNotNull(mark) + marks.filterNot { it.spec.id == spec.id && it.spec.day == spec.day })
        if (mark != null) onPlaceSaved()
    }

    private fun save(value: List<BookletMark>) {
        marks = value
        store.edit { putString("places", marks.joinToString("\n") { it.encode() }) }
    }
}
