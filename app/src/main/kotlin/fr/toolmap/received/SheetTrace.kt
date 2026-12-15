package fr.toolmap.received

import android.os.SystemClock
import android.util.Log

/**
 * A diagnostic trace of the sheet « Position reçue » in logcat (tag [TAG]), nothing on the screen: the sheet seen 90 dp
 * too low once in two after the screen was made again (a change of theme), a cause not reproduced in the tests. Each
 * line has its order (`#n`) and its time in ms since the phone started (`t=`), then the event:
 *
 * - `screen.create recreated=true|false`: the activity is made (again);
 * - `theme.applied dark=true|false`: the theme the screen is drawn with;
 * - `map.ready`: the map can be framed;
 * - `sheet.content h=` / `sheet.window h=`: the height in px of the content of the sheet, of its window;
 * - `sheet.settled state= offset= expected= window= content= handle=`: the sheet stopped moving; `offset` is the top
 *   of the sheet in its window, `expected` the top at its full height (window − content − the 48 dp drag handle that
 *   the sheet draws above its content): equal when it is right, `offset` larger when the sheet sits too low;
 * - `sheet.reexpand reason=`: the guard of [fullSheetState] sends the sheet back to its full height.
 *
 * Read with `adb logcat -s ToolMapSheet`.
 */
internal object SheetTrace {
    const val TAG = "ToolMapSheet"
    private var count = 0

    fun log(
        event: String,
        details: String = "",
    ) {
        count += 1
        Log.i(TAG, "#$count t=${SystemClock.elapsedRealtime()} $event $details".trimEnd())
    }
}
