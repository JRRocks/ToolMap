package fr.toolmap.data.datasets

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.network.AntennaFile
import fr.toolmap.core.network.AntennaFormatException
import fr.toolmap.core.network.AntennaSite
import fr.toolmap.core.problem.Problems
import java.io.File
import java.io.InputStream
import java.time.LocalDate
import java.util.zip.GZIPInputStream

/**
 * The France file of the antennas on the device (P41.12.2, spec § 2.1 and § 3.3): `datasets/reseau.db`, one row per
 * support (its line of the file, with its position for the queries), and the date of the file. A new file is read into
 * a base beside it, which then takes its place: a file that fails keeps the previous one. Thread-safe.
 */
class AntennaStore(
    private val dir: File,
) {
    private val file = File(dir, FILE)
    private var db: SQLiteDatabase? = null

    @Synchronized
    private fun base(): SQLiteDatabase? {
        db?.let { return it }
        if (!file.exists()) return null
        return try {
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).also { db = it }
        } catch (e: SQLiteException) {
            // A damaged file is set aside: the next check downloads the file again.
            Problems.expected("donnees.reseau.ouverture", e)
            file.renameTo(File(dir, "$FILE.damaged"))
            null
        }
    }

    private fun meta(key: String): String? =
        catchSqlite {
            base()?.rawQuery("SELECT value FROM meta WHERE key = ?", arrayOf(key))?.use {
                if (it.moveToFirst()) it.getString(0) else null
            }
        }

    /** The date of the data of the file, or `null` when there is none on the device. */
    fun fileDate(): LocalDate? = meta(DATE)?.let(LocalDate::parse)

    /** The release the file came from (`donnees-anfr-<date>`). */
    fun tag(): String? = meta(TAG)

    /** When the releases were last looked at for a newer file. */
    fun checkedAt(): Long? = meta(CHECKED)?.toLongOrNull()

    @Synchronized
    fun setCheckedAt(time: Long) {
        catchSqlite { base()?.let { put(it, CHECKED, time.toString()) } }
    }

    fun count(): Int =
        catchSqlite {
            base()?.rawQuery("SELECT COUNT(*) FROM sites", null)?.use { if (it.moveToFirst()) it.getInt(0) else 0 }
        }
            ?: 0

    /** The supports in [box]. */
    fun sitesIn(box: LonLatBox): List<AntennaSite> =
        catchSqlite {
            base()
                ?.rawQuery(
                    "SELECT line FROM sites WHERE lat BETWEEN ? AND ? AND lon BETWEEN ? AND ?",
                    arrayOf(box.south, box.north, box.west, box.east).map { it.toString() }.toTypedArray(),
                )?.use { c -> buildList { while (c.moveToNext()) AntennaFile.site(c.getString(0))?.let(::add) } }
        }.orEmpty()

    /**
     * Reads the gzip file [input] of the release [tag] and puts it in place of the current one; returns the number of
     * supports. Lines that do not read are left out and reported once. @throws AntennaFormatException, IOException
     */
    @Synchronized
    fun import(
        input: InputStream,
        tag: String,
        time: Long,
    ): Int {
        dir.mkdirs()
        val part = File(dir, "$FILE.part")
        SQLiteDatabase.deleteDatabase(part)
        val next = SQLiteDatabase.openOrCreateDatabase(part, null)
        var kept = 0
        var skipped = 0
        try {
            next.execSQL(
                "CREATE TABLE sites (id INTEGER PRIMARY KEY, lat REAL NOT NULL, lon REAL NOT NULL, line TEXT NOT NULL)",
            )
            next.execSQL("CREATE TABLE meta (key TEXT PRIMARY KEY, value TEXT NOT NULL)")
            next.beginTransaction()
            try {
                GZIPInputStream(input).bufferedReader(Charsets.UTF_8).useLines { lines ->
                    val iterator = lines.iterator()
                    val date = AntennaFile.header(if (iterator.hasNext()) iterator.next() else null)
                    for (line in iterator) {
                        if (line.isEmpty()) continue
                        val site = AntennaFile.site(line)
                        if (site == null) {
                            skipped++
                            continue
                        }
                        next.insertWithOnConflict(
                            "sites",
                            null,
                            ContentValues().apply {
                                put("id", site.supportId)
                                put("lat", site.lat)
                                put("lon", site.lon)
                                put("line", line)
                            },
                            SQLiteDatabase.CONFLICT_REPLACE,
                        )
                        kept++
                    }
                    if (kept == 0) throw AntennaFormatException("antenna file without a support")
                    put(next, DATE, date.toString())
                    put(next, TAG, tag)
                    put(next, CHECKED, time.toString())
                }
                next.setTransactionSuccessful()
            } finally {
                next.endTransaction()
            }
            next.execSQL("CREATE INDEX sites_lat ON sites (lat)")
        } finally {
            next.close()
        }
        if (skipped > 0) Problems.expected("donnees.reseau.lignes", AntennaFormatException("$skipped lines left out"))
        db?.close()
        db = null
        SQLiteDatabase.deleteDatabase(file)
        if (!part.renameTo(file)) throw java.io.IOException("cannot replace $FILE")
        return kept
    }

    /** The size of the base on the device, for « Stockage » (P41.12.6). */
    fun bytes(): Long = listOf(file, File(file.path + "-wal")).filter { it.isFile }.sumOf { it.length() }

    private fun put(
        db: SQLiteDatabase,
        key: String,
        value: String,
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
            Problems.expected("donnees.reseau.lecture", e)
            null
        }

    companion object {
        const val FILE = "reseau.db"
        private const val DATE = "date"
        private const val TAG = "tag"
        private const val CHECKED = "checked"
    }
}
