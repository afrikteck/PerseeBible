package com.afrikteck.perseebible.data

// Traductions bibliques intégrées — toutes sous domaine public :
//  - LSG1910 : Louis Segond 1910 (eBible.org, domaine public)
//  - JND : Bible J.N. Darby (eBible.org, domaine public)
//  - MARTIN1744 : Bible David Martin 1744 (scrollmapper, domaine public)
//  - OSTERVALD : Bible Ostervald (eBible.org, domaine public)
//  - CRAMPON1923 : Bible Augustin Crampon 1923 (scrollmapper, domaine public, 73 livres)
//  - SBL : Sainte Bible libre pour le monde (eBible.org, domaine public, 81 livres)
//  - PGR : Bible Perret-Gentil et Rilliet (scrollmapper, domaine public)
// Détail des licences : app/src/main/assets/NOTICE_BIBLES.txt et docs/RECHERCHE_BIBLES.md

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File

class BibleRepository(private val context: Context) {

    private val db: SQLiteDatabase

    init {
        val dbFile = File(context.filesDir, "persee_bible.db")
        val prefs = context.getSharedPreferences("persee_prefs", Context.MODE_PRIVATE)
        val installedVersion = prefs.getInt("db_version", 0)
        if (!dbFile.exists() || installedVersion < DB_VERSION) {
            context.assets.open("persee_bible.db").use { input ->
                dbFile.outputStream().use { output -> input.copyTo(output) }
            }
            prefs.edit().putInt("db_version", DB_VERSION).apply()
        }
        db = SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READONLY)
    }

    fun translations(): List<Translation> {
        val result = mutableListOf<Translation>()
        db.rawQuery(
            "SELECT id, code, name, short_name, license FROM translations ORDER BY sort_order",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                result += Translation(
                    id = c.getInt(0),
                    code = c.getString(1),
                    name = c.getString(2),
                    shortName = c.getString(3),
                    license = c.getString(4),
                )
            }
        }
        return result
    }

    fun books(): List<Book> {
        val result = mutableListOf<Book>()
        db.rawQuery(
            "SELECT id, code, name_fr, testament FROM books ORDER BY sort_order",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                result += Book(
                    id = c.getInt(0),
                    code = c.getString(1),
                    nameFr = c.getString(2),
                    testament = c.getString(3),
                )
            }
        }
        return result
    }

    fun bookIdsForTranslation(translationId: Int): Set<Int> {
        val result = mutableSetOf<Int>()
        db.rawQuery(
            "SELECT DISTINCT book_id FROM verses WHERE translation_id = ?",
            arrayOf(translationId.toString()),
        ).use { c ->
            while (c.moveToNext()) result += c.getInt(0)
        }
        return result
    }

    fun chapterCount(translationId: Int, bookId: Int): Int {
        db.rawQuery(
            "SELECT MAX(chapter) FROM verses WHERE translation_id = ? AND book_id = ?",
            arrayOf(translationId.toString(), bookId.toString()),
        ).use { c ->
            if (c.moveToFirst() && !c.isNull(0)) return c.getInt(0)
        }
        return 1
    }

    fun verses(translationId: Int, bookId: Int, chapter: Int): List<Verse> {
        val result = mutableListOf<Verse>()
        db.rawQuery(
            "SELECT id, translation_id, book_id, chapter, verse, text FROM verses " +
                "WHERE translation_id = ? AND book_id = ? AND chapter = ? ORDER BY verse",
            arrayOf(translationId.toString(), bookId.toString(), chapter.toString()),
        ).use { c ->
            while (c.moveToNext()) {
                result += Verse(
                    id = c.getLong(0),
                    translationId = c.getInt(1),
                    bookId = c.getInt(2),
                    chapter = c.getInt(3),
                    verse = c.getInt(4),
                    text = c.getString(5),
                )
            }
        }
        return result
    }

    fun verseNumbers(translationId: Int, bookId: Int, chapter: Int): List<Int> {
        val result = mutableListOf<Int>()
        db.rawQuery(
            "SELECT verse FROM verses WHERE translation_id = ? AND book_id = ? AND chapter = ? ORDER BY verse",
            arrayOf(translationId.toString(), bookId.toString(), chapter.toString()),
        ).use { c ->
            while (c.moveToNext()) result += c.getInt(0)
        }
        return result
    }

    fun search(translationId: Int, query: String, limit: Int = 120): List<SearchResult> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        val escaped = q.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
        val result = mutableListOf<SearchResult>()
        db.rawQuery(
            "SELECT v.translation_id, t.short_name, v.book_id, b.name_fr, b.code, " +
                "v.chapter, v.verse, v.text " +
                "FROM verses v JOIN translations t ON t.id = v.translation_id " +
                "JOIN books b ON b.id = v.book_id " +
                "WHERE v.translation_id = ? AND v.text LIKE ? ESCAPE '\\' " +
                "ORDER BY b.sort_order, v.chapter, v.verse LIMIT ?",
            arrayOf(translationId.toString(), "%$escaped%", limit.toString()),
        ).use { c ->
            while (c.moveToNext()) {
                result += SearchResult(
                    translationId = c.getInt(0),
                    translationShort = c.getString(1),
                    bookId = c.getInt(2),
                    bookNameFr = c.getString(3),
                    bookCode = c.getString(4),
                    chapter = c.getInt(5),
                    verse = c.getInt(6),
                    text = c.getString(7),
                )
            }
        }
        return result
    }

    fun favoriteVerse(key: String): FavoriteVerse? {
        val parts = key.split(":")
        if (parts.size != 4) return null
        val tid = parts[0].toIntOrNull() ?: return null
        val bid = parts[1].toIntOrNull() ?: return null
        val ch = parts[2].toIntOrNull() ?: return null
        val v = parts[3].toIntOrNull() ?: return null
        db.rawQuery(
            "SELECT t.short_name, b.name_fr, v.text FROM verses v " +
                "JOIN translations t ON t.id = v.translation_id " +
                "JOIN books b ON b.id = v.book_id " +
                "WHERE v.translation_id = ? AND v.book_id = ? AND v.chapter = ? AND v.verse = ?",
            arrayOf(tid.toString(), bid.toString(), ch.toString(), v.toString()),
        ).use { c ->
            if (c.moveToFirst()) {
                return FavoriteVerse(
                    key = key,
                    translationId = tid,
                    translationShort = c.getString(0),
                    bookId = bid,
                    bookNameFr = c.getString(1),
                    chapter = ch,
                    verse = v,
                    text = c.getString(2),
                )
            }
        }
        return null
    }

    fun close() {
        db.close()
    }

    companion object {
        const val DB_VERSION = 2
    }
}
