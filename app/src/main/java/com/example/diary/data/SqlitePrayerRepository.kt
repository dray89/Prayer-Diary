package com.example.diary.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val DATABASE_NAME = "prayer_diary.db"
private const val DATABASE_VERSION = 1

private const val TABLE_ENTRIES = "entries"
private const val COL_ID = "id"
private const val COL_TITLE = "title"
private const val COL_BODY = "body"
private const val COL_CATEGORY = "category"
private const val COL_STATUS = "status"
private const val COL_CREATED_AT = "created_at"
private const val COL_ANSWERED_AT = "answered_at"

private const val TABLE_UPDATES = "entry_updates"
private const val COL_UPDATE_ID = "id"
private const val COL_UPDATE_ENTRY_ID = "entry_id"
private const val COL_UPDATE_NOTE = "note"
private const val COL_UPDATE_CREATED_AT = "created_at"

class SqlitePrayerRepository(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION),
    PrayerRepository {

    private val _entries = MutableStateFlow<List<PrayerEntry>>(emptyList())
    override val entries: StateFlow<List<PrayerEntry>> = _entries.asStateFlow()

    init {
        refresh()
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_ENTRIES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_BODY TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_STATUS TEXT NOT NULL,
                $COL_CREATED_AT INTEGER NOT NULL,
                $COL_ANSWERED_AT INTEGER
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLE_UPDATES (
                $COL_UPDATE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_UPDATE_ENTRY_ID INTEGER NOT NULL,
                $COL_UPDATE_NOTE TEXT NOT NULL,
                $COL_UPDATE_CREATED_AT INTEGER NOT NULL,
                FOREIGN KEY ($COL_UPDATE_ENTRY_ID) REFERENCES $TABLE_ENTRIES($COL_ID) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        seedStarterEntries(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future migrations go here
    }

    private fun seedStarterEntries(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val oneDayMs = 86_400_000L

        val welcomeValues = ContentValues().apply {
            put(COL_TITLE, "Clarity & peace for the year ahead")
            put(COL_BODY, "Asking for calm focus, patience, and good discernment as I plan what matters most this season. (Sample entry — edit or delete anytime.)")
            put(COL_CATEGORY, PrayerCategory.GUIDANCE.label)
            put(COL_STATUS, PrayerStatus.ACTIVE.storageValue)
            put(COL_CREATED_AT, now - oneDayMs * 2)
        }
        val firstId = db.insert(TABLE_ENTRIES, null, welcomeValues)
        if (firstId != -1L) {
            val followUp = ContentValues().apply {
                put(COL_UPDATE_ENTRY_ID, firstId)
                put(COL_UPDATE_NOTE, "Took a quiet walk this morning and felt much more grounded.")
                put(COL_UPDATE_CREATED_AT, now - oneDayMs)
            }
            db.insert(TABLE_UPDATES, null, followUp)
        }

        val gratitudeValues = ContentValues().apply {
            put(COL_TITLE, "Small mercies & steady progress")
            put(COL_BODY, "Grateful for supportive moments, restful mornings, and the freedom to keep learning new things.")
            put(COL_CATEGORY, PrayerCategory.GRATITUDE.label)
            put(COL_STATUS, PrayerStatus.ANSWERED.storageValue)
            put(COL_CREATED_AT, now - oneDayMs * 5)
            put(COL_ANSWERED_AT, now - oneDayMs * 3)
        }
        db.insert(TABLE_ENTRIES, null, gratitudeValues)
    }

    override fun addEntry(title: String, body: String, category: PrayerCategory): Long {
        val values = ContentValues().apply {
            put(COL_TITLE, title.trim())
            put(COL_BODY, body.trim())
            put(COL_CATEGORY, category.label)
            put(COL_STATUS, PrayerStatus.ACTIVE.storageValue)
            put(COL_CREATED_AT, System.currentTimeMillis())
            putNull(COL_ANSWERED_AT)
        }
        val id = writableDatabase.insert(TABLE_ENTRIES, null, values)
        refresh()
        return id
    }

    override fun updateEntry(id: Long, title: String, body: String, category: PrayerCategory) {
        val values = ContentValues().apply {
            put(COL_TITLE, title.trim())
            put(COL_BODY, body.trim())
            put(COL_CATEGORY, category.label)
        }
        writableDatabase.update(TABLE_ENTRIES, values, "$COL_ID = ?", arrayOf(id.toString()))
        refresh()
    }

    override fun updateStatus(id: Long, newStatus: PrayerStatus) {
        val values = ContentValues().apply {
            put(COL_STATUS, newStatus.storageValue)
            if (newStatus == PrayerStatus.ANSWERED) {
                put(COL_ANSWERED_AT, System.currentTimeMillis())
            } else {
                putNull(COL_ANSWERED_AT)
            }
        }
        writableDatabase.update(TABLE_ENTRIES, values, "$COL_ID = ?", arrayOf(id.toString()))
        refresh()
    }

    override fun deleteEntry(id: Long) {
        writableDatabase.delete(TABLE_ENTRIES, "$COL_ID = ?", arrayOf(id.toString()))
        refresh()
    }

    override fun addFollowUpNote(entryId: Long, note: String) {
        val clean = note.trim()
        if (clean.isEmpty()) return
        val values = ContentValues().apply {
            put(COL_UPDATE_ENTRY_ID, entryId)
            put(COL_UPDATE_NOTE, clean)
            put(COL_UPDATE_CREATED_AT, System.currentTimeMillis())
        }
        writableDatabase.insert(TABLE_UPDATES, null, values)
        refresh()
    }

    override fun deleteFollowUpNote(noteId: Long) {
        writableDatabase.delete(TABLE_UPDATES, "$COL_UPDATE_ID = ?", arrayOf(noteId.toString()))
        refresh()
    }

    private fun refresh() {
        val db = readableDatabase
        val updatesByEntry = mutableMapOf<Long, MutableList<EntryUpdate>>()

        db.query(
            TABLE_UPDATES,
            arrayOf(COL_UPDATE_ID, COL_UPDATE_ENTRY_ID, COL_UPDATE_NOTE, COL_UPDATE_CREATED_AT),
            null,
            null,
            null,
            null,
            "$COL_UPDATE_CREATED_AT ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val update = EntryUpdate(
                    id = cursor.getLong(0),
                    entryId = cursor.getLong(1),
                    note = cursor.getString(2),
                    createdAtMillis = cursor.getLong(3)
                )
                updatesByEntry.getOrPut(update.entryId) { mutableListOf() }.add(update)
            }
        }

        val loaded = mutableListOf<PrayerEntry>()
        db.query(
            TABLE_ENTRIES,
            arrayOf(
                COL_ID,
                COL_TITLE,
                COL_BODY,
                COL_CATEGORY,
                COL_STATUS,
                COL_CREATED_AT,
                COL_ANSWERED_AT
            ),
            null,
            null,
            null,
            null,
            "$COL_CREATED_AT DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val entryId = cursor.getLong(0)
                val answeredAt = if (cursor.isNull(6)) null else cursor.getLong(6)
                loaded.add(
                    PrayerEntry(
                        id = entryId,
                        title = cursor.getString(1),
                        body = cursor.getString(2),
                        category = PrayerCategory.fromLabel(cursor.getString(3)),
                        status = PrayerStatus.fromStorage(cursor.getString(4)),
                        createdAtMillis = cursor.getLong(5),
                        answeredAtMillis = answeredAt,
                        updates = updatesByEntry[entryId].orEmpty()
                    )
                )
            }
        }

        _entries.value = loaded
    }
}
