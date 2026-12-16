package fr.toolmap.data.datasets

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import fr.toolmap.core.datalayer.DataCell
import fr.toolmap.core.datalayer.DataGrid
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.quiet.BiodivSportsParser
import fr.toolmap.core.quiet.ParsedZone
import fr.toolmap.core.quiet.QuietFormatException
import fr.toolmap.core.quiet.QuietPractice
import fr.toolmap.core.quiet.QuietZone
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * The quiet zones on the device (P41.13.1, spec § 3.3): `datasets/quietude.db`, each zone as the service sent it, and
 * the cells of the index ([DataGrid]) with the time they were asked; a cell asked and empty is kept too (« Aucune zone
 * ici » is not « pas de données »). Thread-safe: SQLite serialises the writes, the zones read are kept in memory.
 */
class QuietZoneStore(
    private val file: File,
) {
    private val db: SQLiteDatabase by lazy {
        file.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(file, null).also(::create)
    }
    private val zones = ConcurrentHashMap<Long, QuietZone>()

    private fun create(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS zones (id INTEGER PRIMARY KEY, feature TEXT NOT NULL, " +
                "west REAL NOT NULL, south REAL NOT NULL, east REAL NOT NULL, north REAL NOT NULL)",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS cells (x INTEGER NOT NULL, y INTEGER NOT NULL, fetched INTEGER NOT NULL, " +
                "PRIMARY KEY (x, y))",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS zone_cells (x INTEGER NOT NULL, y INTEGER NOT NULL, id INTEGER NOT NULL, " +
                "PRIMARY KEY (x, y, id))",
        )
        db.execSQL("CREATE TABLE IF NOT EXISTS practices (id INTEGER PRIMARY KEY, name TEXT NOT NULL)")
    }

    /** True while no cell was ever asked: the file is there, but holds nothing. */
    fun isEmpty(): Boolean = db.rawQuery("SELECT 1 FROM cells LIMIT 1", null).use { !it.moveToFirst() }

    /** When [cell] was asked to the service, or `null` when it never was. */
    fun fetchedAt(cell: DataCell): Long? =
        db
            .rawQuery("SELECT fetched FROM cells WHERE x = ? AND y = ?", arrayOf(cell.x.toString(), cell.y.toString()))
            .use { if (it.moveToFirst()) it.getLong(0) else null }

    /**
     * The date of the data of [cells] (spec § 3.3): the oldest time one was asked, or `null` when one of them never
     * was (no data there).
     */
    fun dataTime(cells: List<DataCell>): Long? {
        var oldest = Long.MAX_VALUE
        for (cell in cells) oldest = minOf(oldest, fetchedAt(cell) ?: return null)
        return oldest.takeIf { cells.isNotEmpty() }
    }

    /** Keeps what the service answered for [cell] at [time]: its zones, and the cell itself, even empty. */
    fun putCell(
        cell: DataCell,
        found: List<ParsedZone>,
        time: Long,
    ) {
        db.beginTransactionNonExclusive()
        try {
            val args = arrayOf(cell.x.toString(), cell.y.toString())
            db.delete("zone_cells", "x = ? AND y = ?", args)
            for (parsed in found) {
                val box = parsed.zone.shape.box
                db.insertWithOnConflict(
                    "zones",
                    null,
                    ContentValues().apply {
                        put("id", parsed.zone.id)
                        put("feature", parsed.json)
                        put("west", box.west)
                        put("south", box.south)
                        put("east", box.east)
                        put("north", box.north)
                    },
                    SQLiteDatabase.CONFLICT_REPLACE,
                )
                db.insertWithOnConflict(
                    "zone_cells",
                    null,
                    ContentValues().apply {
                        put("x", cell.x)
                        put("y", cell.y)
                        put("id", parsed.zone.id)
                    },
                    SQLiteDatabase.CONFLICT_IGNORE,
                )
                zones[parsed.zone.id] = parsed.zone
            }
            db.insertWithOnConflict(
                "cells",
                null,
                ContentValues().apply {
                    put("x", cell.x)
                    put("y", cell.y)
                    put("fetched", time)
                },
                SQLiteDatabase.CONFLICT_REPLACE,
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /** The zones whose rectangle meets [box], each once (a whole country at a small zoom: a few thousand at most). */
    fun zonesIn(box: LonLatBox): List<QuietZone> {
        val ids = ArrayList<Long>()
        db
            .rawQuery(
                "SELECT id FROM zones WHERE west <= ? AND east >= ? AND south <= ? AND north >= ?",
                arrayOf(box.east, box.west, box.north, box.south).map { it.toString() }.toTypedArray(),
            ).use { c -> while (c.moveToNext()) ids += c.getLong(0) }
        return ids.mapNotNull(::zone)
    }

    /** How many zones meet [box], and the size of their features in bytes (the weight of a saved zone). */
    fun weightIn(box: LonLatBox): Pair<Int, Long> =
        db
            .rawQuery(
                "SELECT COUNT(*), COALESCE(SUM(LENGTH(feature)), 0) FROM zones " +
                    "WHERE west <= ? AND east >= ? AND south <= ? AND north >= ?",
                arrayOf(box.east, box.west, box.north, box.south).map { it.toString() }.toTypedArray(),
            ).use { c -> if (c.moveToFirst()) c.getInt(0) to c.getLong(1) else 0 to 0L }

    /** One zone, read from memory or from its feature; a feature that no longer reads is reported and left out. */
    fun zone(id: Long): QuietZone? {
        zones[id]?.let { return it }
        val json =
            db.rawQuery("SELECT feature FROM zones WHERE id = ?", arrayOf(id.toString())).use {
                if (it.moveToFirst()) it.getString(0) else null
            } ?: return null
        return try {
            BiodivSportsParser.parseZone(json).also { zones[id] = it }
        } catch (e: QuietFormatException) {
            Problems.expected("donnees.quietude.lecture", e, "zone" to id)
            null
        }
    }

    fun putPractices(practices: List<QuietPractice>) {
        db.beginTransactionNonExclusive()
        try {
            for (p in practices) {
                db.insertWithOnConflict(
                    "practices",
                    null,
                    ContentValues().apply {
                        put("id", p.id)
                        put("name", p.name)
                    },
                    SQLiteDatabase.CONFLICT_REPLACE,
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun practices(): List<QuietPractice> =
        db.rawQuery("SELECT id, name FROM practices ORDER BY id", null).use { c ->
            buildList { while (c.moveToNext()) add(QuietPractice(c.getInt(0), QuietPractice.label(c.getString(1)))) }
        }

    /**
     * Forgets the cells asked before [before] that [keep] does not hold (the cells of the saved zones, P41.13.3), and
     * the zones no cell holds any more: what was seen online out of a saved zone is a cache (7 days, spec § 3.3).
     */
    fun purge(
        before: Long,
        keep: Set<DataCell> = emptySet(),
    ) {
        db.beginTransactionNonExclusive()
        try {
            val old =
                db.rawQuery("SELECT x, y FROM cells WHERE fetched < ?", arrayOf(before.toString())).use { c ->
                    buildList { while (c.moveToNext()) add(DataCell(c.getInt(0), c.getInt(1))) }
                }.filterNot { it in keep }
            for (cell in old) {
                val args = arrayOf(cell.x.toString(), cell.y.toString())
                db.delete("cells", "x = ? AND y = ?", args)
                db.delete("zone_cells", "x = ? AND y = ?", args)
            }
            db.execSQL("DELETE FROM zones WHERE id NOT IN (SELECT id FROM zone_cells)")
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        zones.clear()
    }

    /** The size of the base on the device, for « Stockage » (P41.12.6). */
    fun bytes(): Long = listOf(file, File(file.path + "-wal")).filter { it.isFile }.sumOf { it.length() }

    companion object {
        const val FILE = "quietude.db"

        /** Opens the store, or reports a damaged file and starts again from an empty one. */
        fun open(dir: File): QuietZoneStore {
            val file = File(dir, FILE)
            val store = QuietZoneStore(file)
            return try {
                store.fetchedAt(DataCell(0, 0))
                store
            } catch (e: SQLiteException) {
                // A damaged file is set aside: the zones are asked again to the service.
                Problems.expected("donnees.quietude.ouverture", e)
                file.renameTo(File(dir, "$FILE.damaged"))
                QuietZoneStore(file)
            }
        }
    }
}
