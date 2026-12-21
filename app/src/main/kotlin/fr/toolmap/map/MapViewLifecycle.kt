package fr.toolmap.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.problem.Problems
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicInteger

/**
 * A [MapView] whose lifecycle follows the current [androidx.lifecycle.LifecycleOwner], except that it is kept stopped
 * (no rendering, no location updates) while a full screen [covered] it: the map stays alive under that screen, so coming
 * back does not rebuild it (PF1). [beforeDestroy] runs just before the view is destroyed, while it still works.
 *
 * [textureMode] draws the map in a TextureView instead of a SurfaceView: it is drawn with the other views and takes
 * the red filter of the window (P41.16, `docs/specs/red-night-mode.md` § 3.2). Another value is another view.
 */
@Composable
fun rememberMapViewWithLifecycle(
    covered: Boolean = false,
    textureMode: Boolean = false,
    beforeDestroy: () -> Unit = {},
): MapView {
    val context = LocalContext.current
    val mapView =
        remember(textureMode) {
            if (textureMode) {
                MapView(context, MapLibreMapOptions.createFromAttributes(context).textureMode(true))
            } else {
                MapView(context)
            }
        }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val phases = remember(mapView) { MapViewPhases(MapViewSteps.of(mapView, textureMode)) }
    SideEffect {
        phases.beforeDestroy = beforeDestroy
        phases.covered = covered
        phases.follow(lifecycle.currentState)
    }
    DisposableEffect(lifecycle, mapView) {
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_CREATE -> phases.create()
                    Lifecycle.Event.ON_DESTROY -> phases.destroy()
                    else -> phases.follow(lifecycle.currentState)
                }
            }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            // Bring the view down to DESTROYED from wherever the owner currently is.
            phases.destroy()
        }
    }
    return mapView
}

/** The lifecycle calls of a [MapView], one by one, so that their order can be checked without MapLibre. */
internal interface MapViewSteps {
    fun create()

    fun start()

    fun resume()

    fun pause()

    fun stop()

    /** Waits until the renderer draws no more, once it is stopped and before the native map is destroyed. */
    fun drain()

    fun destroy()

    companion object {
        /** Map views alive and created since the start, for the event log (rotations in a row, monkey du 2026-12-21). */
        private val alive = AtomicInteger()
        private val created = AtomicInteger()

        fun of(
            mapView: MapView,
            textureMode: Boolean,
        ): MapViewSteps =
            object : MapViewSteps {
                override fun create() {
                    mapView.onCreate(null)
                    EventLog.event(
                        "map.view.create",
                        "texture" to textureMode,
                        "alive" to alive.incrementAndGet(),
                        "created" to created.incrementAndGet(),
                    )
                }

                override fun start() = mapView.onStart()

                override fun resume() = mapView.onResume()

                override fun pause() = mapView.onPause()

                override fun stop() = mapView.onStop()

                override fun drain() {
                    // Only the TextureView renderer needs it: GLSurfaceView.onPause already waits for its thread.
                    if (!textureMode) return
                    val start = System.nanoTime()
                    val drained = drainRenderThread(mapView::queueEvent)
                    EventLog.event(
                        "map.render.drain",
                        "ms" to TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start),
                        "drained" to drained,
                    )
                }

                override fun destroy() {
                    val start = System.nanoTime()
                    mapView.onDestroy()
                    EventLog.event(
                        "map.view.destroy",
                        "texture" to textureMode,
                        "alive" to alive.decrementAndGet(),
                        "ms" to TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start),
                    )
                }
            }
    }
}

/**
 * Waits, at most [timeoutMs], until the render thread has run everything before a marker [queue]d on it, the frame it
 * may still be drawing included; true when it has.
 *
 * In TextureView mode MapLibre (13.6) stops rendering by setting a flag, without waiting for the frame in progress, and
 * its `MapView.onDestroy` destroys the native map before it stops the render thread. On a rotation the activity is
 * stopped and destroyed in the same message, so a frame could still be drawn with a destroyed map: SIGSEGV in
 * `mln::android::MapRenderer::render` (monkey on 0.4.1232, essai du 2026-12-21). The render thread runs its queued
 * events even while paused, so the marker runs once that frame is done. A thread that has already ended never runs it:
 * the wait then ends at [timeoutMs], signalled.
 */
internal fun drainRenderThread(
    queue: (Runnable) -> Unit,
    timeoutMs: Long = DRAIN_TIMEOUT_MS,
): Boolean {
    val done = CountDownLatch(1)
    queue(Runnable { done.countDown() })
    val drained =
        try {
            done.await(timeoutMs, TimeUnit.MILLISECONDS)
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            Problems.expected("map.render.drain", e)
            return false
        }
    if (!drained) Problems.expected("map.render.drain", TimeoutException("render thread busy after $timeoutMs ms"))
    return drained
}

/** Long enough for a slow frame, short enough not to freeze the screen if the render thread is gone. */
internal const val DRAIN_TIMEOUT_MS = 1_000L

/** Where a [MapView] is in its lifecycle, so that it is moved one step at a time whatever the order of the calls. */
internal class MapViewPhases(
    private val steps: MapViewSteps,
) {
    var covered = false

    /** Called once, while the view still works, just before it is stopped and destroyed. */
    var beforeDestroy: () -> Unit = {}
    private var created = false
    private var level = STOPPED
    private var destroyed = false

    fun create() {
        if (created || destroyed) return
        created = true
        steps.create()
    }

    /** Moves the view to the phase the owner is in, or to the stopped one while covered. */
    fun follow(state: Lifecycle.State) {
        if (!created || destroyed) return
        val target =
            when {
                covered -> STOPPED
                state.isAtLeast(Lifecycle.State.RESUMED) -> RESUMED
                state.isAtLeast(Lifecycle.State.STARTED) -> STARTED
                else -> STOPPED
            }
        while (level < target) {
            level++
            if (level == STARTED) steps.start() else steps.resume()
        }
        while (level > target) {
            if (level == RESUMED) steps.pause() else steps.stop()
            level--
        }
    }

    fun destroy() {
        if (destroyed) return
        if (created) beforeDestroy()
        covered = true
        follow(Lifecycle.State.CREATED)
        if (created) {
            steps.drain()
            steps.destroy()
        }
        destroyed = true
    }

    private companion object {
        const val STOPPED = 0
        const val STARTED = 1
        const val RESUMED = 2
    }
}
