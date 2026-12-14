package fr.toolmap.relief

import android.os.Handler
import android.os.Looper
import android.util.Log
import fr.toolmap.map.MapControllerDev

/**
 * Testing tools only (`BuildConfig.DEV_TOOLS`): `adb shell dumpsys activity fr.toolmap/.MainActivity relief-marks`
 * opens « Soleil et vue » at the Tour (Chamonix), goes through its tabs and writes to logcat (tag [TAG]) the layers of
 * the style and how many marks MapLibre has placed in each (`tools/emulator/relief-marks.sh`). Placed, not seen: the
 * software rendering of the emulator of the CI (`-gpu swiftshader_indirect`) draws no symbol layer of MapLibre (icons,
 * text, dashes), whatever the app does (session maître, 2026-12-14: APK 0.4.292 neither); its captures never show one.
 * What is seen is checked on an emulator with `-gpu host`.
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

    @Volatile
    private var running = false

    fun start(vm: ReliefViewModel): Boolean {
        if (running) return false
        running = true
        val main = Handler(Looper.getMainLooper())
        val steps =
            listOf<Pair<String, () -> Unit>>(
                "open" to {
                    vm.open(ReliefOrigin(LAT, LON))
                },
                "sun" to { vm.closeSheet() },
                "view" to { vm.setTab(ReliefTab.VIEW) },
                "line" to {
                    vm.setTab(ReliefTab.LINE)
                    vm.aimB(LAT + 0.01, LON + 0.012)
                },
            )
        steps.forEachIndexed { i, (name, action) ->
            val zoom = if (name == "view") VIEW_ZOOM else ZOOM
            val start = i * STEP_MS
            main.postDelayed({
                // The camera on the Tour before each step: an animation of the map may have taken it elsewhere.
                MapControllerDev.current?.get()?.centreNow(LAT, LON, zoom)
                action()
                Log.i(TAG, "step $name")
            }, start)
            // Again halfway, so that the map has drawn the Tour when the report reads it.
            main.postDelayed({ MapControllerDev.current?.get()?.centreNow(LAT, LON, zoom) }, start + STEP_MS / 2)
            // What the step shows: the layers of the style and the features MapLibre has placed.
            main.postDelayed({ report(name) }, start + STEP_MS * 3 / 4)
        }
        main.postDelayed({
            vm.close()
            Log.i(TAG, "step close")
            Log.i(TAG, "done")
            running = false
        }, steps.size * STEP_MS)
        return true
    }

    private fun report(step: String) {
        val lines = MapControllerDev.current?.get()?.reliefReport(LAT, LON) ?: listOf("no map controller")
        for (line in lines) Log.i(TAG, "$step: $line")
    }
}
