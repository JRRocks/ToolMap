package fr.toolmap.relief

import android.os.Handler
import android.os.Looper
import android.util.Log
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
    private const val STEP_MS = 6_000L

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
                "close" to { vm.close() },
            )
        steps.forEachIndexed { i, (name, action) ->
            main.postDelayed({
                // What the previous step left on the map, then the next step.
                if (i > 0) report(steps[i - 1].first)
                // The camera on the Tour before each step: an animation of the map may have taken it elsewhere.
                MapControllerDev.current?.get()?.centreNow(LAT, LON, ZOOM)
                action()
                Log.i(TAG, "step $name")
                if (i == steps.lastIndex) {
                    Log.i(TAG, "done")
                    running = false
                }
            }, i * STEP_MS)
            // Again halfway, so that the map has drawn the Tour when the next report reads it.
            main.postDelayed({ MapControllerDev.current?.get()?.centreNow(LAT, LON, ZOOM) }, i * STEP_MS + STEP_MS / 2)
        }
        return true
    }

    private fun report(step: String) {
        val lines = MapControllerDev.current?.get()?.reliefReport(LAT, LON) ?: listOf("no map controller")
        for (line in lines) Log.i(TAG, "$step: $line")
    }
}
