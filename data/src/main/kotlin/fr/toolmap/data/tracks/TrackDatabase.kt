package fr.toolmap.data.tracks

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities =
        [
            FolderEntity::class,
            TrackEntity::class,
            TrackChunkEntity::class,
            RouteEntity::class,
            WaypointEntity::class,
            SketchEntity::class,
            SketchStrokeEntity::class,
            WaypointPhotoEntity::class,
        ],
    // 2: the sketches of P28 (two new tables, nothing else changes).
    // 3: the shapes of P28.4 (two nullable columns of `sketch_strokes`).
    // 4: the photos of the waypoints of P41.14 (one new table, nothing else changes).
    // 5: the colour of a waypoint of its own (one nullable column of `waypoints`, 2026-12-17).
    // 6: how far out waypoint icons keep their size (one nullable column of `waypoints` and of `folders`, 2026-12-18).
    version = TrackDatabase.VERSION,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(
            from = 1,
            to = 2,
        ), AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4), AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
    ],
)
abstract class TrackDatabase : RoomDatabase() {
    abstract fun dao(): TrackDao

    abstract fun sketchDao(): SketchDao

    companion object {
        const val FILE_NAME = "tracks.db"

        /** The schema version; a restored database of a higher one is refused (`SqliteHeader`, P36 review). */
        const val VERSION = 6

        fun open(context: Context): TrackDatabase =
            Room.databaseBuilder(context.applicationContext, TrackDatabase::class.java, FILE_NAME).build()

        /** In-memory database for tests. */
        fun inMemory(context: Context): TrackDatabase =
            Room.inMemoryDatabaseBuilder(context, TrackDatabase::class.java).allowMainThreadQueries().build()
    }
}
