package fr.toolmap.weather

import fr.toolmap.core.weather.PressurePoint
import fr.toolmap.core.weather.WeatherState
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

/**
 * The histories the testing tools put in place of the weather barometer's (P41.3.7, `BuildConfig.DEV_TOOLS` only,
 * `docs/specs/barometer-weather.md` § 11.2): the story of the previews, and a drop or a rise over the last 3 hours.
 * Pure: [WeatherTestTool] hands them to the weather service.
 */
object WeatherTrial {
    /** Where the story is, in the assets of the debug APK (written by `tools/baro-sim/story_asset.py`). */
    const val STORY_ASSET = "weather/story.json"

    /** The story of the previews: its points, oldest first, and the minute of its alert (the bell of the curve). */
    class Story(
        val points: List<PressurePoint>,
        val alertMinute: Long,
    )

    /** What [change] puts in place: the history, then the point taken as a measure's would be (tendency, alert). */
    class Change(
        val history: List<PressurePoint>,
        val last: PressurePoint,
    )

    /**
     * The story of [json] (the asset [STORY_ASSET]), its last point at [endMinute]: the minutes of the file count from
     * its last point. Each point of the file: minute, sea-level pressure, pressure read (or null), state, measured by
     * the watch.
     */
    fun story(
        json: String,
        endMinute: Long,
    ): Story {
        val root = Json.parseToJsonElement(json).jsonObject
        val points =
            root.getValue("points").jsonArray.map { element ->
                val fields = element.jsonArray
                PressurePoint(
                    minute = endMinute + fields[0].jsonPrimitive.long,
                    seaLevelHpa = fields[1].jsonPrimitive.doubleOrNull,
                    pressureHpa = fields[2].jsonPrimitive.doubleOrNull,
                    state = WeatherState.valueOf(fields[3].jsonPrimitive.content),
                    fromWatch = fields[4].jsonPrimitive.boolean,
                )
            }
        return Story(points, endMinute + root.getValue("alertMinute").jsonPrimitive.long)
    }

    /**
     * [history] up to [nowMinute] − 3 h 35 min, then a point every 5 min at rest: steady at the sea-level pressure of
     * the last point kept for 35 min, a straight change of [deltaHpa] over 2 h 45 min, steady again over the last
     * 15 min; the last point at [nowMinute]. The 3-hour tendency at that point is [deltaHpa] (spec § 6.2): a drop of
     * the alert threshold or more fires the alert when it is armed, a rise arms it again (§ 6.3). The pressure read
     * keeps the altitude of the last point kept, when it had one (« Pression mesurée »).
     */
    fun change(
        history: List<PressurePoint>,
        nowMinute: Long,
        deltaHpa: Double,
    ): Change {
        val start = nowMinute - REBUILT_MINUTES
        val kept = history.filter { it.minute <= start }
        val from = kept.lastOrNull { it.seaLevelHpa != null } ?: history.lastOrNull { it.seaLevelHpa != null }
        val level = from?.seaLevelHpa ?: STANDARD_HPA
        val ratio = from?.pressureHpa?.let { it / level }

        fun point(minute: Long): PressurePoint {
            val progress = ((minute - (nowMinute - TENDENCY_MINUTES)) / CHANGE_MINUTES).coerceIn(0.0, 1.0)
            val seaLevel = level + deltaHpa * progress
            return PressurePoint(minute, seaLevel, ratio?.let { seaLevel * it }, WeatherState.REST, fromWatch = true)
        }
        val rebuilt = (start + STEP_MINUTES until nowMinute step STEP_MINUTES).map(::point)
        return Change(kept + rebuilt, point(nowMinute))
    }

    /** The last 3 h 15 min that the tendency reads (spec § 6.2), and 20 min more: rebuilt by [change]. */
    private const val REBUILT_MINUTES = 215L
    private const val TENDENCY_MINUTES = 180L

    /** From 3 h before to 15 min before: the tendency compares the medians of the 15 minutes at both ends. */
    private const val CHANGE_MINUTES = 165.0
    private const val STEP_MINUTES = 5L

    /** The level of a history without any sea-level pressure (the standard atmosphere's). */
    private const val STANDARD_HPA = 1013.25
}
