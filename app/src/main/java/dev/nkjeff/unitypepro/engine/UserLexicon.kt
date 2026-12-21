package dev.nkjeff.unitypepro.engine

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Stores only local usage counts. No sync or network code exists. */
class UserLexicon(context: Context) : SQLiteOpenHelper(context, "user_lexicon.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE phrases (pinyin TEXT NOT NULL, phrase TEXT NOT NULL, frequency INTEGER NOT NULL DEFAULT 1, PRIMARY KEY(pinyin, phrase))")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun learn(pinyin: String, phrase: String) {
        if (pinyin.isBlank() || phrase.isBlank()) return
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL(
                "UPDATE phrases SET frequency = frequency + 1 WHERE pinyin = ? AND phrase = ?",
                arrayOf(pinyin.lowercase(), phrase)
            )
            if (android.database.DatabaseUtils.longForQuery(
                    db,
                    "SELECT changes()",
                    null
                ) == 0L) {
                db.execSQL(
                    "INSERT INTO phrases(pinyin, phrase, frequency) VALUES(?, ?, 1)",
                    arrayOf(pinyin.lowercase(), phrase)
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun candidates(pinyin: String, limit: Int = 8): List<String> {
        val result = mutableListOf<String>()
        readableDatabase.rawQuery(
            "SELECT phrase FROM phrases WHERE pinyin = ? ORDER BY frequency DESC LIMIT ?",
            arrayOf(pinyin.lowercase(), limit.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) result += cursor.getString(0)
        }
        return result
    }
}
