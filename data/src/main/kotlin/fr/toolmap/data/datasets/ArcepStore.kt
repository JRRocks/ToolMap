package fr.toolmap.data.datasets

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import fr.toolmap.core.problem.Problems
import java.io.File

/**
 * The ARCEP maps on the device (P41.12.7, ADR-173): `datasets/arcep.db`, the index of the newest quarter, its
 * release, when the releases were last looked at, and the tiles downloaded for the zones (one zlib block per tile, as in
 * the release). A new quarter empties the tiles, which are downloaded again with the zones. Thread-safe.
 */
class ArcepStore(
    private val dir: File,
) {
    private val file = File(dir, FILE)
    private var db: SQLiteDatabase? = null

    @Synchronized
    private fun base(create: Boolean = false): SQLiteDatabase? {
        db?.let { return it }
        if (!file.exists() && !create) return null
        return try {
            dir.mkdirs()
            SQLiteDatabase.openOrCreateDatabase(file, null).also {
                it.execSQL("CREATE TABLE IF NOT EXISTS meta (key TEXT PRIMARY KEY, value BLOB NOT NULL)")
                it.execSQL(
                    "CREATE TABLE IF NOT EXISTS tiles (x INTEGER NOT NULL, y INTEGER NOT NULL, data BLOB NOT NULL, " +
                        "PRIMARY KEY (x, y))",
                )
                db = it
            }
        } catch (e: SQLiteException) {
            // A damaged file is set aside: the next check downloads the index again.
            Problems.expected("donnees.arcep.ouverture", e)
            file.renameTo(File(dir, "$FILE.damaged"))
            null
        }
    }

    private fun meta(key: String): ByteArray? =
        catchSqlite {
            base()?.rawQuery("SELECT value FROM meta WHERE key = ?", arrayOf(key))?.use {
                if (it.moveToFirst()) it.getBlob(0) else null
            }
        }

    /** The unzipped index of the quarter on the device. */
    fun index(): ByteArray? = meta(INDEX)

    /** The release of the index (`donnees-arcep-<quarter>`). */
    fun tag(): String? = meta(TAG)?.decodeToString()

    /** The link of the tiles file of that release. */
    fun tilesUrl(): String? = meta(TILES_URL)?.decodeToString()

    fun checkedAt(): Long? = meta(CHECKED)?.decodeToString()?.toLongOrNull()

    @Synchronized
    fun setCheckedAt(time: Long) {
        catchSqlite { base(create = true)?.let { put(it, CHECKED, time.toString().toByteArray()) } }
    }

    /** Puts the index of a new quarter in place, and empties the tiles of the previous one. @throws SQLiteException */
    @Synchronized
    fun setIndex(
        index: ByteArray,
        tag: String,
        tilesUrl: String,
        time: Long,
    ) {
        val base = base(create = true) ?: throw SQLiteException("cannot open $FILE")
        base.beginTransaction()
        try {
            if (tag != tag()) base.delete("tiles", null, null)
            put(base, INDEX, index)
            put(base, TAG, tag.toByteArray())
            put(base, TILES_URL, tilesUrl.toByteArray())
            put(base, CHECKED, time.toString().toByteArray())
            base.setTransactionSuccessful()
        } finally {
            base.endTransaction()
        }
    }

    fun hasTile(
        x: Int,
        y: Int,
    ): Boolean = tile(x, y) != null

    /** The zlib block of the tile ([x], [y]), or `null` when it is not on the device. */
    fun tile(
        x: Int,
        y: Int,
    ): ByteArray? =
        catchSqlite {
            base()?.rawQuery("SELECT data FROM tiles WHERE x = ? AND y = ?", arrayOf(x.toString(), y.toString()))?.use {
                if (it.moveToFirst()) it.getBlob(0) else null
            }
        }

    /** @throws SQLiteException */
    @Synchronized
    fun putTile(
        x: Int,
        y: Int,
        data: ByteArray,
    ) {
        val base = base(create = true) ?: throw SQLiteException("cannot open $FILE")
        base.insertWithOnConflict(
            "tiles",
            null,
            ContentValues().apply {
                put("x", x)
                put("y", y)
                put("data", data)
            },
            SQLiteDatabase.CONFLICT_REPLACE,
        )
    }

    fun tileCount(): Int =
        catchSqlite {
            base()?.rawQuery("SELECT COUNT(*) FROM tiles", null)?.use { if (it.moveToFirst()) it.getInt(0) else 0 }
        } ?: 0

    /** The size of the base on the device, for « Stockage » (P41.12.6). */
    fun bytes(): Long = listOf(file, File(file.path + "-wal")).filter { it.isFile }.sumOf { it.length() }

    private fun put(
        db: SQLiteDatabase,
        key: String,
        value: ByteArray,
    ) {
        db.insertWithOnConflict(
            "meta",
            null,
            ContentValues().apply {
                put("key", key)
                put("value", value)
            },
            SQLiteDatabase.CONFLICT_REPLACE,
        )
    }

    /** A query on a base damaged since it was opened: reported, read as no data. */
    private inline fun <T> catchSqlite(block: () -> T?): T? =
        try {
            block()
        } catch (e: SQLiteException) {
            Problems.expected("donnees.arcep.lecture", e)
            null
        }

    companion object {
        const val FILE = "arcep.db"
        private const val INDEX = "index"
        private const val TAG = "tag"
        private const val TILES_URL = "tiles"
        private const val CHECKED = "checked"
    }
}
