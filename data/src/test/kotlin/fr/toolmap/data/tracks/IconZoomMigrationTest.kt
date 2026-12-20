package fr.toolmap.data.tracks

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import fr.toolmap.core.backup.BackupFailure
import fr.toolmap.core.backup.SqliteHeader
import fr.toolmap.core.track.IconZoom
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Battery of P41 (2026-12-20), migration and persistence of the icon size of waypoints (0.4.1228, base 5 → 6): a
 * library of version 3, 4 or 5 opens as version 6 with everything kept and the new settings « inherit »; the settings
 * survive a close, a copy of the file as the backup makes it, and its restore; a file of a newer version is refused.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class IconZoomMigrationTest {
    private val context = RuntimeEnvironment.getApplication()

    /** Creates the database [name] with the schema of [version], as exported by Room, and the rows of [rows]. */
    private fun create(
        name: String,
        version: Int,
        rows: (SQLiteDatabase) -> Unit,
    ) {
        context.deleteDatabase(name)
        val schema = File(System.getProperty("user.dir"), "schemas/fr.toolmap.data.tracks.TrackDatabase/$version.json")
        val database = JSONObject(schema.readText()).getJSONObject("database")
        val raw =
            SQLiteDatabase.openOrCreateDatabase(
                context.getDatabasePath(name).apply {
                    parentFile?.mkdirs()
                },
                null,
            )
        val entities = database.getJSONArray("entities")
        for (i in 0 until entities.length()) {
            val entity = entities.getJSONObject(i)
            val table = entity.getString("tableName")
            raw.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
            val indices = entity.optJSONArray("indices") ?: continue
            for (j in 0 until indices.length()) {
                raw.execSQL(indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table))
            }
        }
        val setup = database.getJSONArray("setupQueries")
        for (i in 0 until setup.length()) raw.execSQL(setup.getString(i))
        rows(raw)
        raw.version = version
        raw.close()
    }

    private fun open(name: String): TrackDatabase =
        Room.databaseBuilder(context, TrackDatabase::class.java, name).allowMainThreadQueries().build()

    /** Two folders, one inside the other, and three waypoints: one per folder and one at the top. */
    private fun library(raw: SQLiteDatabase) {
        raw.execSQL("INSERT INTO folders (id, parentId, name, visible, createdAt) VALUES (1, NULL, 'Randos', 1, 10)")
        raw.execSQL("INSERT INTO folders (id, parentId, name, visible, createdAt) VALUES (2, 1, 'Jour 1', 0, 11)")
        raw.execSQL(
            "INSERT INTO waypoints (id, folderId, name, cmt, lat, lon, ele, sym, visible, createdAt) VALUES " +
                "(5, 2, 'Refuge', 'eau', 45.1, 6.2, 2100.0, 'Lodge', 1, 1), " +
                "(6, 1, 'Col', NULL, 45.2, 6.3, NULL, NULL, 0, 2), " +
                "(7, NULL, 'Gîte', NULL, 45.3, 6.4, NULL, NULL, 1, 3)",
        )
    }

    private fun migratesFrom(version: Int) {
        val name = "tracks-v$version-iconzoom.db"
        create(name, version) { raw ->
            library(raw)
            if (version >= 5) raw.execSQL("UPDATE waypoints SET colorArgb = ${0xFF43A047.toInt()} WHERE id = 6")
        }
        val db = open(name)
        try {
            val repo = TrackRepository(db)
            runBlocking {
                val lib = repo.library.first()
                assertEquals(TrackDatabase.VERSION, db.openHelper.readableDatabase.version)
                // Everything kept.
                assertEquals(listOf("Randos", "Jour 1"), lib.folders.sortedBy { it.id }.map { it.name })
                assertEquals(listOf(true, false), lib.folders.sortedBy { it.id }.map { it.visible })
                assertEquals(1L, lib.folders.first { it.id == 2L }.parentId)
                val refuge = assertNotNull(repo.loadWaypoint(5))
                assertEquals("Refuge", refuge.name)
                assertEquals("eau", refuge.cmt)
                assertEquals(2100.0, refuge.ele)
                assertEquals(listOf(5L, 6L, 7L), lib.waypoints.map { it.id }.sorted())
                assertEquals(if (version >= 5) 0xFF43A047.toInt() else null, repo.loadWaypoint(6)?.colorArgb)
                // The new settings start as « comme le dossier » everywhere: the icons look as before.
                assertEquals(listOf(null, null), lib.folders.map { it.waypointFullSizeZoom })
                assertEquals(listOf(null, null, null), lib.waypoints.map { it.fullSizeZoom })
                assertEquals(List(3) { IconZoom.NEVER }, lib.waypoints.map(lib::iconZoomOf))
                // Then they can be set, and are inherited.
                repo.setFolderIconZoom(1, 13)
                val after = repo.library.first()
                assertEquals(listOf(13, 13, IconZoom.NEVER), after.waypoints.sortedBy { it.id }.map(after::iconZoomOf))
            }
        } finally {
            db.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun `a version 3 library opens as version 6, its data kept`() = migratesFrom(3)

    @Test
    fun `a version 4 library opens as version 6, its data kept`() = migratesFrom(4)

    @Test
    fun `a version 5 library opens as version 6, its data and colours kept`() = migratesFrom(5)

    @Test
    fun `the settings survive a close, a copy of the file as the backup makes it, and its restore`() {
        val name = "tracks-iconzoom-live.db"
        val restored = "tracks-iconzoom-restored.db"
        context.deleteDatabase(name)
        context.deleteDatabase(restored)
        val db = open(name)
        val (folder, waypoint) =
            runBlocking {
                val repo = TrackRepository(db)
                val folder = assertNotNull(repo.createFolder(null, "Sommets"))
                repo.setFolderIconZoom(folder, 11)
                val id =
                    repo.createWaypoint(
                        fr.toolmap.core.track.Waypoint(name = "Pic", lat = 45.0, lon = 6.0, fullSizeZoom = 17),
                        folder,
                    )
                folder to id
            }
        db.close()
        // The backup copies the database file while it is frozen: here, closed.
        val bytes = context.getDatabasePath(name).readBytes()
        assertNull(SqliteHeader.refusal(bytes.copyOf(SqliteHeader.SIZE), TrackDatabase.VERSION), "version 6 restores")
        context.getDatabasePath(restored).writeBytes(bytes)
        val back = open(restored)
        try {
            runBlocking {
                val repo = TrackRepository(back)
                assertEquals(17, repo.loadWaypoint(waypoint)?.fullSizeZoom)
                val lib = repo.library.first()
                assertEquals(11, lib.folders.first { it.id == folder }.waypointFullSizeZoom)
                assertEquals(17, lib.iconZoomOf(lib.waypoints.first { it.id == waypoint }))
            }
        } finally {
            back.close()
            context.deleteDatabase(name)
            context.deleteDatabase(restored)
        }
    }

    @Test
    fun `a backup of version 5 restores and migrates, one of a newer version than 6 is refused`() {
        val name = "tracks-v5-header.db"
        create(name, 5, ::library)
        val header = context.getDatabasePath(name).readBytes().copyOf(SqliteHeader.SIZE)
        context.deleteDatabase(name)
        assertNull(SqliteHeader.refusal(header, TrackDatabase.VERSION))
        // user_version is the big-endian integer at offset 60 of the header.
        val newer = header.copyOf().apply { this[63] = (TrackDatabase.VERSION + 1).toByte() }
        assertEquals(BackupFailure.UNSUPPORTED_VERSION, SqliteHeader.refusal(newer, TrackDatabase.VERSION))
    }
}
