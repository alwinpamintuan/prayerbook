package app.prayerbook.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import java.io.File
import kotlinx.coroutines.flow.Flow

internal const val PERSONAL_PREFIX = "personal-"

@Entity(tableName = "personal_items")
internal data class PersonalRow(
    @PrimaryKey val id: String,
    val title: String,
    val filename: String? = null,
    val youtube: String? = null,
    val video: Boolean = false,
    val addedAt: Long = System.currentTimeMillis(),
) {
    // Absolute paths can change between installations. Only store an app-generated basename.
    fun file(directory: File): File? = filename?.let {
        check(it != "." && it != ".." && it.isNotBlank() && File(it).name == it)
        File(directory, it)
    }

    fun item(directory: File) = PersonalItem(id, title, file(directory)?.absolutePath, youtube, video)
}

@Entity(tableName = "favorites")
internal data class FavoriteRow(@PrimaryKey val id: String)

@Entity(tableName = "playback")
internal data class ResumeRow(@Embedded val value: Checkpoint, @PrimaryKey val slot: Int = 1)

@Dao
internal abstract class LibraryDao {
    @Query("SELECT * FROM personal_items ORDER BY addedAt DESC, id ASC")
    abstract fun items(): Flow<List<PersonalRow>>

    @Query("SELECT id FROM favorites")
    abstract fun favorites(): Flow<List<String>>

    @Query("SELECT id, language, revision, positionMs FROM playback WHERE slot = 1")
    abstract fun checkpoint(): Flow<Checkpoint?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertResume(row: ResumeRow)

    @Query("DELETE FROM playback")
    abstract suspend fun clearCheckpoint()

    @Insert
    abstract suspend fun insert(row: PersonalRow)

    @Query("UPDATE personal_items SET title = :title WHERE id = :id")
    abstract suspend fun rename(id: String, title: String): Int

    @Query("SELECT * FROM personal_items WHERE id = :id")
    protected abstract suspend fun item(id: String): PersonalRow?

    @Query("DELETE FROM personal_items WHERE id = :id")
    protected abstract suspend fun deleteItem(id: String)

    @Query("DELETE FROM playback WHERE id = :id")
    protected abstract suspend fun deletePosition(id: String)

    @Query("DELETE FROM favorites WHERE id = :id")
    protected abstract suspend fun unfavorite(id: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun favorite(row: FavoriteRow)

    /** Report the actual removal within the transaction. The Compose snapshot may be behind. */
    @Transaction
    open suspend fun toggleFavorite(id: String): Boolean {
        if (unfavorite(id) != 0) return true
        if (canReference(id)) favorite(FavoriteRow(id))
        return false
    }

    /** Undo must neither toggle a re-added heart off nor resurrect a deleted recording. */
    @Transaction
    open suspend fun restoreFavorite(id: String) {
        if (canReference(id)) favorite(FavoriteRow(id))
    }

    // A player callback queued before removal must never resurrect a deleted personal item.
    @Transaction
    open suspend fun save(row: ResumeRow) {
        if (canReference(row.value.id)) insertResume(row)
    }

    private suspend fun canReference(id: String) = !id.startsWith(PERSONAL_PREFIX) || item(id) != null

    @Transaction
    open suspend fun addOrGet(row: PersonalRow): PersonalRow {
        item(row.id)?.let { return it }
        insert(row)
        return row
    }

    @Transaction
    open suspend fun remove(id: String): PersonalRow? {
        val row = item(id) ?: return null
        unfavorite(id)
        deletePosition(id)
        deleteItem(id)
        return row
    }
}

@Database(
    entities = [PersonalRow::class, FavoriteRow::class, ResumeRow::class],
    version = 1,
    exportSchema = true,
)
internal abstract class LibraryDatabase : RoomDatabase() {
    abstract fun library(): LibraryDao

    companion object {
        @Volatile private var instance: LibraryDatabase? = null

        fun open(context: Context): LibraryDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context, LibraryDatabase::class.java, "library.db")
                .build().also { instance = it }
        }
    }
}
