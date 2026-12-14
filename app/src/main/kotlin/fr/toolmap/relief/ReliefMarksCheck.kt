package fr.toolmap.relief

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Window
import fr.toolmap.map.MapControllerDev

/**
 * Testing tools only (`BuildConfig.DEV_TOOLS`): `adb shell dumpsys activity fr.toolmap/.MainActivity relief-marks`
 * opens « Soleil et vue » at the Tour (Chamonix), goes through its tabs and writes to logcat (tag [TAG]) the layers of
 * the style and how many marks MapLibre has drawn in each: the essai of 2026-12-13 saw no pin, no circle, no A or B
 * on the emulator, and nothing of it can be seen without one (`tools/emulator/relief-marks.sh`).
 */
object ReliefMarksCheck {
    const val DUMP_ARGUMENT = "relief-marks"
    const val TAG = "ToolMapRelief"
    private const val LAT = 46.0
    private const val LON = 6.937
    private const val ZOOM = 13.5

    /**
     * The view tab: the circle of the radius (5 km) is wider than the screen of the emulator at [ZOOM] (320 × 640 px), so
     * MapLibre had no part of it to give back (run of f00ea61); zoom 11 shows it whole.
     */
    private const val VIEW_ZOOM = 11.0
    private const val STEP_MS = 8_000L
    private const val NUDGE_DEG = 0.0003

    @Volatile
    private var running = false

    fun start(
        vm: ReliefViewModel,
        window: Window,
    ): Boolean {
        if (running) return false
        running = true
        val main = Handler(Looper.getMainLooper())
        val steps =
            listOf<Pair<String, () -> Unit>>(
                "open" to {
                    vm.open(ReliefOrigin(LAT, LON))
                    MapControllerDev.current?.get()?.reliefProbes(remove = false)
                },
                "sun" to { vm.closeSheet() },
                "view" to { vm.setTab(ReliefTab.VIEW) },
                "line" to {
                    vm.setTab(ReliefTab.LINE)
                    vm.aimB(LAT + 0.01, LON + 0.012)
                },
                // The view again, with no fading in of the symbols (the last step: it changes the whole map).
                "view-nofade" to {
                    MapControllerDev.current?.get()?.reliefNoFade()
                    vm.setTab(ReliefTab.VIEW)
                },
            )
        steps.forEachIndexed { i, (name, action) ->
            val zoom = if (name.startsWith("view")) VIEW_ZOOM else ZOOM
            val start = i * STEP_MS
            main.postDelayed({
                // The camera on the Tour before each step: an animation of the map may have taken it elsewhere.
                MapControllerDev.current?.get()?.centreNow(LAT, LON, zoom)
                action()
                Log.i(TAG, "step $name")
            }, start)
            // Again halfway, so that the map has drawn the Tour when the report reads it.
            main.postDelayed({ MapControllerDev.current?.get()?.centreNow(LAT, LON, zoom) }, start + STEP_MS / 2)
            // What the step shows: the layers and features, then the pixels of the map and of the screen.
            main.postDelayed({
                report(name)
                pixels("$name still", window)
                // A small move of the map, then the pixels again: a mark that only shows once the map draws anew.
                MapControllerDev.current?.get()?.centreNow(LAT + NUDGE_DEG, LON, zoom)
            }, start + STEP_MS * 3 / 4)
            main.postDelayed({ pixels("$name moved", window) }, start + STEP_MS * 9 / 10)
        }
        main.postDelayed({
            MapControllerDev.current?.get()?.reliefProbes(remove = true)
            vm.close()
            Log.i(TAG, "step close")
            Log.i(TAG, "done")
            running = false
        }, steps.size * STEP_MS)
        return true
    }

    private fun pixels(
        step: String,
        window: Window,
    ) {
        val controller = MapControllerDev.current?.get() ?: return Log.i(TAG, "$step: no map controller").let { }
        controller.reliefPixels(window) { lines -> for (line in lines) Log.i(TAG, "$step: $line") }
    }

    private fun report(step: String) {
        val lines = MapControllerDev.current?.get()?.reliefReport(LAT, LON) ?: listOf("no map controller")
        for (line in lines) Log.i(TAG, "$step: $line")
    }
}
