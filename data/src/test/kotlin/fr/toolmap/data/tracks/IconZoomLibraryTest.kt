package fr.toolmap.data.tracks

import fr.toolmap.core.track.IconZoom
import fr.toolmap.core.track.Waypoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Battery of P41 (2026-12-20) around the icon size of waypoints when zooming out (0.4.1228): the inheritance waypoint →
 * folder → parents over random libraries (fixed seed), the moves and renames that must keep it, and the `fz` the map
 * gets from the database, values out of the list included.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class IconZoomLibraryTest {
    private lateinit var db: TrackDatabase
    private lateinit var repo: TrackRepository
    private val random = Random(1228)

    @Before
    fun setUp() {
        db = TrackDatabase.inMemory(RuntimeEnvironment.getApplication())
        repo = TrackRepository(db, now = { 1_000L })
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun run(block: suspend () -> Unit) = runBlocking { block() }

    private fun anySetting(): Int? =
        when (random.nextInt(5)) {
            0, 1 -> null
            2 -> IconZoom.NEVER
            3 -> random.nextInt(5, 19)
            else -> listOf(-4, 1, 3, 4, 19, 40, 99, Int.MAX_VALUE).random(random)
        }

    /** The setting in force, by hand: the first value offered from the waypoint up to the top folder. */
    private fun reference(
        lib: TrackLibrary,
        w: WaypointEntity,
    ): Int {
        if (IconZoom.sanitize(w.fullSizeZoom) != null) return w.fullSizeZoom!!
        var id = w.folderId
        var depth = 0
        while (id != null && depth < 64) {
            val f = lib.folders.first { it.id == id }
            IconZoom.sanitize(f.waypointFullSizeZoom)?.let { return it }
            id = f.parentId
            depth++
        }
        return IconZoom.NEVER
    }

    /** A random tree of [count] folders (each under a random earlier one, or at the top) and its waypoints. */
    private fun randomLibrary(
        count: Int,
        waypoints: Int,
    ): TrackLibrary {
        val folders = ArrayList<FolderEntity>()
        for (i in 1..count) {
            val parent = if (folders.isEmpty() || random.nextInt(4) == 0) null else folders.random(random).id
            folders +=
                FolderEntity(
                    id = i.toLong(),
                    parentId = parent,
                    name = "F$i",
                    createdAt = 0,
                    waypointFullSizeZoom = anySetting(),
                )
        }
        val points =
            List(waypoints) { i ->
                val folder = if (folders.isEmpty() || random.nextInt(5) == 0) null else folders.random(random).id
                WaypointEntity(
                    id = i + 1L,
                    folderId = folder,
                    lat = 45.0,
                    lon = 6.0,
                    createdAt = 0,
                    fullSizeZoom = anySetting(),
                )
            }
        return TrackLibrary(folders, emptyList(), emptyList(), points)
    }

    @Test
    fun `inheritance over random libraries matches a walk by hand and only gives values offered`() {
        repeat(300) {
            val lib = randomLibrary(count = random.nextInt(0, 40), waypoints = 50)
            for (w in lib.waypoints) {
                val resolved = lib.iconZoomOf(w)
                assertEquals(reference(lib, w), resolved, "waypoint ${w.id} in folder ${w.folderId}")
                assertTrue(resolved == IconZoom.NEVER || resolved in IconZoom.ZOOMS)
                // Stable: asking again, or on a copy of the same library, gives the same.
                assertEquals(resolved, lib.iconZoomOf(w))
                assertEquals(
                    resolved,
                    TrackLibrary(lib.folders.shuffled(random), emptyList(), emptyList(), listOf(w)).iconZoomOf(w),
                )
            }
        }
    }

    @Test
    fun `setting a folder changes only the waypoints that inherit it`() {
        repeat(200) {
            val lib = randomLibrary(count = 20, waypoints = 60)
            if (lib.folders.isEmpty()) return@repeat
            val target = lib.folders.random(random)
            val value = random.nextInt(5, 19)
            val changed =
                TrackLibrary(
                    lib.folders.map {
                        if (it.id ==
                            target.id
                        ) {
                            it.copy(waypointFullSizeZoom = value)
                        } else {
                            it
                        }
                    },
                    emptyList(),
                    emptyList(),
                    lib.waypoints,
                )
            val under = lib.descendants(target.id)
            for (w in lib.waypoints) {
                val before = lib.iconZoomOf(w)
                val after = changed.iconZoomOf(w)
                if (w.folderId !in under) assertEquals(before, after, "outside the folder: unchanged")
                if (after != before) assertEquals(value, after, "a change can only bring the new value")
            }
        }
    }

    @Test
    fun `a loop of folders or a chain deeper than the limit never hangs`() {
        val loop =
            listOf(
                FolderEntity(id = 1, parentId = 2, name = "a", createdAt = 0),
                FolderEntity(id = 2, parentId = 1, name = "b", createdAt = 0, waypointFullSizeZoom = 12),
            )
        val w = WaypointEntity(id = 1, folderId = 1, lat = 0.0, lon = 0.0, createdAt = 0)
        assertEquals(12, TrackLibrary(loop, emptyList(), emptyList(), listOf(w)).iconZoomOf(w))
        val unset = loop.map { it.copy(waypointFullSizeZoom = null) }
        assertEquals(IconZoom.NEVER, TrackLibrary(unset, emptyList(), emptyList(), listOf(w)).iconZoomOf(w))
        // A parent that does not exist (a database restored half-way): the chain stops there.
        val orphan = WaypointEntity(id = 2, folderId = 77, lat = 0.0, lon = 0.0, createdAt = 0)
        assertEquals(IconZoom.NEVER, TrackLibrary(loop, emptyList(), emptyList(), listOf(orphan)).iconZoomOf(orphan))
    }

    @Test
    fun `moving, renaming and hiding folders or waypoints keeps their own settings`() =
        run {
            val a = assertNotNull(repo.createFolder(null, "A"))
            val b = assertNotNull(repo.createFolder(null, "B"))
            val inner = assertNotNull(repo.createFolder(a, "Inner"))
            repo.setFolderIconZoom(a, 10)
            repo.setFolderIconZoom(b, 16)
            val own = repo.createWaypoint(Waypoint(name = "own", lat = 45.0, lon = 6.0, fullSizeZoom = 7), inner)
            val inherits = repo.createWaypoint(Waypoint(name = "inherits", lat = 45.0, lon = 6.0), inner)

            suspend fun zooms(): Pair<Int, Int> {
                val lib = repo.library.first()
                return lib.iconZoomOf(lib.waypoints.first { it.id == own }) to
                    lib.iconZoomOf(lib.waypoints.first { it.id == inherits })
            }
            assertEquals(7 to 10, zooms())
            assertTrue(repo.moveFolder(inner, b))
            assertEquals(7 to 16, zooms(), "the moved folder now inherits from B")
            repo.renameFolder(b, "B renamed")
            repo.setFolderVisible(b, false)
            repo.setFolderVisible(b, true)
            assertEquals(
                16,
                repo.library.first().folders.first {
                    it.id == b
                }.waypointFullSizeZoom,
                "kept by rename and hide",
            )
            assertTrue(repo.moveItem(ItemRef(ItemKind.WAYPOINT, inherits), null))
            assertEquals(7 to IconZoom.NEVER, zooms(), "at the top, nothing to inherit")
            assertTrue(repo.moveItem(ItemRef(ItemKind.WAYPOINT, own), a))
            assertEquals(7, zooms().first, "its own setting travels with it")
            // Editing the waypoint (name, notes) from the dialog keeps its setting.
            val loaded = assertNotNull(repo.loadWaypoint(own))
            repo.updateWaypoint(own, loaded.copy(name = "renamed", cmt = "note"))
            assertEquals(7, repo.loadWaypoint(own)?.fullSizeZoom)
        }

    @Test
    fun `every value a dialog can pick is stored and read back, anything else becomes « inherit »`() =
        run {
            val folder = assertNotNull(repo.createFolder(null, "F"))
            val id = repo.createWaypoint(Waypoint(name = "w", lat = 45.0, lon = 6.0), folder)
            val offered = listOf<Int?>(null, IconZoom.NEVER) + IconZoom.ZOOMS
            for (value in offered + listOf(-1, 1, 4, 19, 100, Int.MIN_VALUE)) {
                val w = assertNotNull(repo.loadWaypoint(id))
                repo.updateWaypoint(id, w.copy(fullSizeZoom = value))
                repo.setFolderIconZoom(folder, value)
                val expected = value.takeIf { it in offered }
                assertEquals(expected, repo.loadWaypoint(id)?.fullSizeZoom, "waypoint $value")
                assertEquals(
                    expected,
                    repo.library.first().folders.first {
                        it.id == folder
                    }.waypointFullSizeZoom,
                    "folder $value",
                )
            }
            // A missing folder or waypoint is not an error.
            repo.setFolderIconZoom(9_999, 12)
        }

    @Test
    fun `the map gets the setting in force of each shown point, a raw value out of the list inheriting`() =
        run {
            // A random library in the database: 15 folders, 120 waypoints, some folders hidden.
            val folders = ArrayList<Long>()
            repeat(15) {
                val parent = if (folders.isEmpty() || random.nextInt(3) == 0) null else folders.random(random)
                val id = assertNotNull(repo.createFolder(parent, "F$it"))
                repo.setFolderIconZoom(id, anySetting())
                folders += id
            }
            val dao = db.dao()
            repeat(120) {
                val folder = if (random.nextInt(4) == 0) null else folders.random(random)
                // Written as a restored database could hold it, without the sanitizing of the repository.
                dao.insertWaypoint(
                    WaypointEntity(
                        folderId = folder,
                        name = "W$it",
                        lat = 45.0,
                        lon = 6.0,
                        createdAt = 0,
                        fullSizeZoom = anySetting(),
                    ),
                )
            }
            folders.filter { random.nextInt(5) == 0 }.forEach { repo.setFolderVisible(it, false) }

            val lib = repo.library.first()
            val geo = JSONObject(TrackDisplay(repo).data.first().pointsGeoJson).getJSONArray("features")
            val shown = lib.waypoints.filter { lib.isShown(it.folderId, it.visible) }
            assertEquals(shown.size, geo.length())
            val fzByName =
                (0 until geo.length()).associate { i ->
                    geo.getJSONObject(i).getJSONObject("properties").let {
                        it.getString("name") to
                            it.getInt("fz")
                    }
                }
            for (w in shown) {
                val fz = assertNotNull(fzByName[w.name])
                assertEquals(reference(lib, w), fz, "${w.name}: own ${w.fullSizeZoom}, folder ${w.folderId}")
                assertTrue(
                    fz == IconZoom.NEVER || fz in IconZoom.ZOOMS,
                    "the map only gets values its expression knows",
                )
            }
        }
}
