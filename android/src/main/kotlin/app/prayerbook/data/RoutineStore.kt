package app.prayerbook.data

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import app.prayerbook.model.*
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

/** The small ordered catalog changes rarely. A page turn writes only that routine's bookmark. */
internal class RoutineStore(private val storage: SharedPreferences, private val onPlaceSaved: () -> Unit = {}) {
    private var entries by mutableStateOf(storage.getString(LIST, null)?.let(::decodeList) ?: starterRoutines)
    private val marks = mutableStateMapOf<String, RoutineMark>().apply {
        for (routine in this@RoutineStore.entries) {
            val value = storage.getString(key(routine.id), null) ?: continue
            decodeMark(value)?.let { put(routine.id, it) }
        }
    }

    fun choices(shelves: List<Shelf>, prefs: Preferences) = routineChoices(shelves, prefs, LocalDate.now())

    fun views(shelves: List<Shelf>, prefs: Preferences): List<RoutineView> {
        val available = choices(shelves, prefs)
        return entries.map { it.resolve(available, marks[it.id]) }
    }

    fun save(routine: Routine) {
        val old = entries.find { it.id == routine.id }
        if (old == null) {
            require(routine.id.isEmpty() && routine.name.isNotBlank())
            write(entries + routine.copy(id = UUID.randomUUID().toString()))
        } else {
            write(entries.map { if (it.id == routine.id) routine else it },
                clear = old.id.takeIf { old.ids != routine.ids })
        }
    }

    fun reorder(ids: List<String>) {
        val byId = entries.associateBy { it.id }
        require(ids.size == entries.size && ids.toSet() == byId.keys)
        write(ids.map(byId::getValue))
    }

    fun remove(id: String) = write(entries.filterNot { it.id == id }, clear = id)

    fun reset(id: String) {
        marks.remove(id)
        storage.edit { remove(key(id)) }
    }

    fun rememberPlace(id: String, mark: RoutineMark) {
        marks[id] = mark
        storage.edit { putString(key(id), mark.encode()) }
        onPlaceSaved()
    }

    private fun write(next: List<Routine>, clear: String? = null) {
        storage.edit {
            putString(LIST, JSONArray(next.map { routine ->
                JSONObject().put("id", routine.id).put("name", routine.name)
                    .put("moment", routine.moment.name).put("prayers", JSONArray(routine.ids))
            }).toString())
            if (clear != null) remove(key(clear))
        }
        if (clear != null) marks.remove(clear)
        entries = next
    }
}

private const val LIST = "routines-v1"
private fun key(id: String) = "position/$id"

private fun RoutineMark.encode() = JSONObject()
    .put("step", position.step).put("page", position.page).put("time", position.updatedAt)
    .put("item", prayerId).put("revision", revision).put("pages", pageCount).put("rosary", rosary)
    .toString()

private fun decodeMark(value: String): RoutineMark? = try {
    with(JSONObject(value)) {
        RoutineMark(RoutinePosition(getInt("step"), getInt("page"), getLong("time")),
            getString("item"), getInt("revision"), getInt("pages"),
            optString("rosary").takeIf { it.isNotEmpty() })
    }
} catch (_: JSONException) { null }

private fun decodeList(value: String): List<Routine>? = try {
    val array = JSONArray(value)
    List(array.length()) { i ->
        with(array.getJSONObject(i)) {
            val ids = getJSONArray("prayers")
            Routine(getString("id"), getString("name"), RoutineMoment.valueOf(getString("moment")),
                List(ids.length()) { ids.getString(it) })
        }
    }.distinctBy { it.id }
} catch (_: JSONException) { null }
  catch (_: IllegalArgumentException) { null }
