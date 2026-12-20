package com.example.noteapp


import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class NotesDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_NOTES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_CONTENT TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    fun clearDataBase() {
        writableDatabase.execSQL("DELETE FROM $TABLE_NOTES")
        writableDatabase.execSQL("DELETE FROM sqlite_sequence WHERE name = ?", arrayOf(TABLE_NOTES))
    }

    fun getAllNotesInString(): String {
        val builder = StringBuilder()
        readableDatabase.rawQuery("SELECT $COL_ID, $COL_TITLE, $COL_CONTENT FROM $TABLE_NOTES ORDER BY $COL_ID DESC",null
        ).use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(COL_ID)
            val titleIndex = cursor.getColumnIndexOrThrow(COL_TITLE)
            val contentIndex = cursor.getColumnIndexOrThrow(COL_CONTENT)

            while (cursor.moveToNext()) {
                val idInt = cursor.getInt(idIndex)
                val titleStr = cursor.getString(titleIndex)
                val contentStr = cursor.getString(contentIndex)
                builder.append("ID: $idInt | Текст: $titleStr | Заголовок: $contentStr \n\n")
            }
        }
        return builder.toString().ifEmpty { "База данных пуста" }
    }

    fun getAllNotes(): List<Note> {
        val result = mutableListOf<Note>()
        readableDatabase.rawQuery(
            "SELECT $COL_ID, $COL_TITLE, $COL_CONTENT FROM $TABLE_NOTES ORDER BY $COL_ID DESC",
            null
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(COL_ID)
            val titleIdx = cursor.getColumnIndexOrThrow(COL_TITLE)
            val contentIdx = cursor.getColumnIndexOrThrow(COL_CONTENT)

            while (cursor.moveToNext()) {
                result.add(
                    Note(
                        id = cursor.getInt(idIdx),
                        title = cursor.getString(titleIdx),
                        content = cursor.getString(contentIdx)
                    )
                )
            }
        }
        return result
    }

    fun insertNote(title: String, content: String): Note {
        val values = ContentValues().apply {
            put(COL_TITLE, title)
            put(COL_CONTENT, content)
        }
        val newId = writableDatabase.insertOrThrow(TABLE_NOTES, null, values)
        return Note(id = newId.toInt(), title = title, content = content)
    }

    fun deleteNote(id: Int) {
        writableDatabase.delete(TABLE_NOTES, "$COL_ID = ?", arrayOf(id.toString()))
    }

    companion object {
        private const val DATABASE_NAME = "notes.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NOTES = "notes"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_CONTENT = "content"
    }
}