package fr.toolmap.map

import androidx.lifecycle.Lifecycle
import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.LinkedList
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Native crash of the red night map (monkey on 0.4.1232, essai du 2026-12-21: SIGSEGV in
 * `mln::android::MapRenderer::render` right after the activity was stopped, amid rotations): in TextureView mode
 * MapLibre stops its render thread by a flag, without waiting for the frame in progress, and destroys the native map
 * before it stops the thread. The view is now destroyed only once its render thread has finished drawing.
 */
class MapViewRenderDrainTest {
    private val problems = ArrayList<Problem>()

    @Before
    fun catchProblems() {
        Problems.sink = Problems.Sink { synchronized(problems) { problems += it } }
    }

    @After
    fun releaseProblems() {
        Problems.sink = Problems.stderr
    }

    /** Records the calls, in order. */
    private class Recorder : MapViewSteps {
        val calls = ArrayList<String>()

        override fun create() {
            calls += "create"
        }

        override fun start() {
            calls += "start"
        }

        override fun resume() {
            calls += "resume"
        }

        override fun pause() {
            calls += "pause"
        }

        override fun stop() {
            calls += "stop"
        }

        override fun drain() {
            calls += "drain"
        }

        override fun destroy() {
            calls += "destroy"
        }
    }

    @Test
    fun `a resumed view is paused, stopped, drained, then destroyed, once`() {
        val steps = Recorder()
        val phases = MapViewPhases(steps)
        phases.create()
        phases.follow(Lifecycle.State.RESUMED)
        phases.destroy()
        phases.destroy()
        phases.follow(Lifecycle.State.RESUMED)
        assertEquals(listOf("create", "start", "resume", "pause", "stop", "drain", "destroy"), steps.calls)
    }

    @Test
    fun `a covered view is drained before it is destroyed, and a view never created is left alone`() {
        val covered = Recorder()
        MapViewPhases(covered).apply {
            create()
            this.covered = true
            follow(Lifecycle.State.RESUMED)
            destroy()
        }
        assertEquals(listOf("create", "drain", "destroy"), covered.calls)

        val never = Recorder()
        MapViewPhases(never).destroy()
        assertTrue(never.calls.isEmpty())
    }

    @Test
    fun `the drain returns once the frame being drawn is done`() {
        val renderThread = Executors.newSingleThreadExecutor()
        try {
            val frameDone = AtomicBoolean(false)
            renderThread.execute {
                Thread.sleep(200)
                frameDone.set(true)
            }
            assertTrue(drainRenderThread({ renderThread.execute(it) }))
            assertTrue(frameDone.get(), "the frame in progress ended before the drain returned")
            assertTrue(problems.isEmpty())
        } finally {
            renderThread.shutdownNow()
        }
    }

    @Test
    fun `a render thread that is gone does not freeze the screen and is signalled`() {
        val start = System.nanoTime()
        assertFalse(drainRenderThread({ /* dropped: the thread has ended */ }, timeoutMs = 50))
        val ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)
        assertTrue(ms < 2_000, "waited $ms ms")
        assertEquals(listOf("map.render.drain"), problems.map { it.where })
        assertTrue(problems.single().expected)
    }

    /**
     * A render thread built like MapLibre's GLTextureViewRenderThread (13.6): queued events first, even while paused,
     * then a frame when not paused, the flag read under the lock and the frame drawn outside it. The frame reads the
     * native map, as `MapRenderer::render` does; destroying the view frees it, as `NativeMapView.destroy` does.
     */
    private class TextureRenderLoop : Thread("TextureViewRend-test") {
        private val lock = ReentrantLock()
        private val changed = lock.newCondition()
        private val events = LinkedList<Runnable>()
        private var paused = false
        private var shouldExit = false

        @Volatile
        var nativeMap: IntArray? = IntArray(256)
        val frames = AtomicInteger()
        val crashes = AtomicInteger()

        override fun run() {
            while (true) {
                var event: Runnable? = null
                lock.withLock {
                    while (true) {
                        if (shouldExit) return
                        if (events.isNotEmpty()) {
                            event = events.removeFirst()
                            break
                        }
                        if (!paused && nativeMap != null) break
                        changed.await()
                    }
                }
                val toRun = event
                if (toRun != null) {
                    toRun.run()
                    continue
                }
                draw()
            }
        }

        private fun draw() {
            val map = nativeMap ?: return
            var sum = 0
            for (pass in 0 until 200) {
                if (nativeMap == null) {
                    crashes.incrementAndGet()
                    return
                }
                for (i in map.indices) sum += map[i] xor pass
            }
            if (sum == Int.MIN_VALUE) yield()
            frames.incrementAndGet()
        }

        fun queue(event: Runnable) =
            lock.withLock {
                events += event
                changed.signalAll()
            }

        fun pause(value: Boolean) =
            lock.withLock {
                paused = value
                changed.signalAll()
            }

        fun exit() {
            lock.withLock {
                shouldExit = true
                changed.signalAll()
            }
            join(5_000)
        }
    }

    @Test
    fun `no frame reads a destroyed map, over many stop and destroy in a row`() {
        repeat(300) { round ->
            val loop = TextureRenderLoop().apply { start() }
            val steps =
                object : MapViewSteps {
                    override fun create() = Unit

                    override fun start() = loop.pause(false)

                    override fun resume() = Unit

                    override fun pause() = Unit

                    // MapLibre's TextureViewMapRenderer.onStop: a flag, no wait.
                    override fun stop() = loop.pause(true)

                    override fun drain() {
                        assertTrue(drainRenderThread(loop::queue), "round $round")
                    }

                    // MapView.onDestroy: the native map first, the render thread after.
                    override fun destroy() {
                        loop.nativeMap = null
                        loop.exit()
                    }
                }
            val phases = MapViewPhases(steps)
            phases.create()
            phases.follow(Lifecycle.State.RESUMED)
            while (loop.frames.get() < 2) Thread.yield()
            phases.destroy()
            assertEquals(0, loop.crashes.get(), "round $round: a frame read the map after it was destroyed")
        }
        assertTrue(problems.isEmpty())
    }
}
