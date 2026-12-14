package fr.toolmap

import android.app.Application
import android.content.Context
import android.util.Log
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import fr.toolmap.core.eventlog.AppExtension
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.problem.catchReported
import fr.toolmap.crash.CrashReporter
import fr.toolmap.data.backup.PendingRestore
import fr.toolmap.data.photos.PhotoHousekeeping
import fr.toolmap.data.storage.StorageManager
import fr.toolmap.data.tiles.TileLocation
import fr.toolmap.data.weather.BarometerWatch
import fr.toolmap.engine.NativeEngine
import fr.toolmap.eventlog.AppEventLog
import fr.toolmap.eventlog.SystemEvents
import fr.toolmap.navigate.TurnaroundController
import fr.toolmap.outing.OutingController
import fr.toolmap.outing.WatchController
import fr.toolmap.perf.EngineBench
import fr.toolmap.problem.AppProblems
import fr.toolmap.problem.ProblemUpload
import fr.toolmap.record.PaceController
import fr.toolmap.record.WalkPace
import fr.toolmap.storage.TileStorages
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.maplibre.android.MapLibre
import org.maplibre.android.module.http.HttpRequestUtil
import org.maplibre.android.offline.OfflineManager
import java.io.IOException
import javax.inject.Inject

@HiltAndroidApp
class ToolMapApp : Application() {
    // Lazy: the report screen's process (CrashReporter) is also a ToolMapApp and must not build the HTTP stack.
    @Inject
    lateinit var tileHttpClient: Lazy<OkHttpClient>

    @Inject
    lateinit var storageManager: Lazy<StorageManager>

    /** The barometer's watch with the GPS off (P41.3): follows the settings and the GPS for as long as the process lives. */
    @Inject
    lateinit var barometerWatch: Lazy<BarometerWatch>

    @Inject
    lateinit var photoHousekeeping: Lazy<PhotoHousekeeping>

    /** The live-test tools (`:debugkit`); none since that module left the build (ADR-072). */
    @Inject
    lateinit var extensions: Lazy<Set<@JvmSuppressWildcards AppExtension>>

    /** Keeps the learned walking pace up to date (P41.6.2), in the main process. */
    @Inject
    lateinit var paceController: Lazy<PaceController>

    /** The walking pace of the screens, today's rhythm included (P41.6.5). */
    @Inject
    lateinit var walkPace: Lazy<WalkPace>

    @Inject
    lateinit var turnaround: Lazy<TurnaroundController>

    /** The walker's side of « Confier ma sortie » (P41.8.2). */
    @Inject
    lateinit var outing: Lazy<OutingController>

    /** The watcher's side of an outing (P41.8.3): its alarms are set as soon as the outing arrives. */
    @Inject
    lateinit var watch: Lazy<WatchController>

    private var mapLibreReady = false

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        if (CrashReporter.isCrashProcess(this)) return
        // First of all: from here on, an exception ends on the report screen instead of a silent exit.
        CrashReporter.install(this)
        // Then every problem the code catches is logged, and the unexpected ones are queued for GitHub (ADR-116).
        // In every process but the report screen's (the storage move runs in its own, ADR-042); only the main process
        // sends the reports (ProblemUpload), the others leave them in the queue for its next start.
        AppProblems.install(this) { CrashReporter.device(this) }
        // A restore chosen in the backup screen is put in place now, before anything opens the database or reads a file.
        catchReported("app.restore.pending") { PendingRestore.apply(TileStorages.backupLocations(this)) }
    }

    override fun onCreate() {
        super.onCreate() // Hilt injects the fields here
        if (CrashReporter.isCrashProcess(this)) return
        // Before anything else, so that the log also tells about the starts that stop at a crash report.
        if (CrashReporter.isMainProcess(this)) {
            startEventLog()
            // Reports wait in files/problems/queue: sent when there is a network (ProblemUpload).
            AppProblems.onQueued { ProblemUpload.schedule(this) }
        }
        CrashReporter.collectNativeCrash(this)
        if (CrashReporter.isMainProcess(this) && AppProblems.queue()?.isEmpty() == false) ProblemUpload.schedule(this)
        // A crash not yet seen: MainActivity opens its report, nothing that may crash again runs before.
        if (CrashReporter.hasPending(this)) return
        // A move of the offline maps is waiting: it runs in its own process first, so nothing here may open a tile file.
        if (TileLocation(filesDir).requestedMove() != null) return
        ensureMapLibre()
        migrateTileStorage()
        if (CrashReporter.isMainProcess(this)) {
            barometerWatch.get().start()
            paceController.get().start()
            walkPace.get().start()
            turnaround.get().start()
            outing.get().start()
            watch.get().start()
        }
        sweepPhotos()
    }

    /**
     * The photos of the waypoints (P41.14, `docs/specs/waypoint-photos.md` § 12): images no photo names any more,
     * gallery entries left pending by an abrupt stop, originals gone from the gallery, rights taken back.
     */
    private fun sweepPhotos() {
        Thread({
            catchReported("photos.sweep") { runBlocking { photoHousekeeping.get().sweep() } }.onSuccess {
                EventLog.event(
                    "photos.sweep",
                    "files" to it.filesDeleted,
                    "pending" to it.pendingDeleted,
                    "gone" to it.gone,
                    "lost" to it.lost,
                )
            }
        }, "photo-sweep").apply { priority = Thread.MIN_PRIORITY }.start()
    }

    /**
     * The native compute engine (Rust, ADR-119): loaded and checked against the Kotlin code off the main thread, then
     * in charge of the heavy pixel work of the tiles. Until it is, and whenever it cannot be, the Kotlin code works.
     * In charge in every build type since P38.6 (`BuildConfig.NATIVE_ENGINE`).
     */
    private fun startNativeEngine() {
        Thread({
            val state = NativeEngine.install(BuildConfig.NATIVE_ENGINE)
            Log.i(EngineBench.TAG, "engine ${NativeEngine.describe()}")
            EventLog.event("engine.state", "state" to state.name.lowercase(), "native" to NativeEngine.isActive)
        }, "native-engine").start()
    }

    /** The event log of the process (P21) and its sources outside the app's own code; then the test tools, if any. */
    private fun startEventLog() {
        AppEventLog.store(this)
        SystemEvents(this).start()
        for (extension in extensions.get()) {
            catchReported("app.extension.start") { extension.start() }
        }
    }

    /**
     * Tiles stored per map before ADR-031, or for an imported map that is now built in (ADR-069), move to the storage
     * they share with the maps serving the same tiles.
     */
    private fun migrateTileStorage() {
        Thread({
            catchExpected("app.tiles.migrate", IOException::class) { storageManager.get().migrateLegacyFiles() }
                .onSuccess { if (it > 0) Log.i(TAG, "$it tile files moved to shared storage") }
        }, "tile-storage-migration").apply { priority = Thread.MIN_PRIORITY }.start()
    }

    /**
     * Sets MapLibre up, once per process. Also called by [MainActivity] before the map, for a process whose [onCreate]
     * skipped it (a crash report was waiting, then the user restarted from the report screen).
     */
    fun ensureMapLibre() {
        if (mapLibreReady) return
        mapLibreReady = true
        // MapLibre first: setOkHttpClient loads HttpRequestImpl, whose static initializer reads MapLibre's context and
        // throws (killing the process before any window) when MapLibre is not initialized yet.
        MapLibre.getInstance(this)
        // Every MapLibre HTTP request (tiles, style...) now goes through our client and its TileInterceptor.
        // Must be set before the first MapView is created.
        HttpRequestUtil.setOkHttpClient(tileHttpClient.get())
        // MapLibre asks for no tile at all while the phone has no network (airplane mode), not even the stored ones:
        // always online for it, the TileInterceptor serves the store and reports what it cannot fetch.
        MapLibre.setConnected(true)
        disableAmbientCache()
        // The tiles MapLibre asks for are drawn in this process: the engine that draws them starts with it.
        if (CrashReporter.isMainProcess(this)) startNativeEngine()
    }

    // Tiles are stored by our own store (ADR-003): MapLibre's ambient cache would duplicate them.
    private fun disableAmbientCache() {
        OfflineManager.getInstance(this).setMaximumAmbientCacheSize(
            0L,
            object : OfflineManager.FileSourceCallback {
                override fun onSuccess() {
                    Log.i(TAG, "MapLibre ambient cache disabled")
                }

                override fun onError(message: String) {
                    Log.w(TAG, "Could not disable the MapLibre ambient cache: $message")
                }
            },
        )
    }

    private companion object {
        const val TAG = "ToolMap"
    }
}
