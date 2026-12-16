package fr.toolmap.relief

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.toolmap.core.relief.AltitudeSource
import fr.toolmap.core.relief.Horizon
import fr.toolmap.core.relief.LineOfSight
import fr.toolmap.core.relief.LineOfSightResult
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefSampler
import fr.toolmap.core.relief.TerrainSun
import fr.toolmap.core.relief.Viewshed
import fr.toolmap.core.sun.Sun
import fr.toolmap.core.sun.SunDay
import fr.toolmap.core.sun.SunPosition
import fr.toolmap.core.sun.SunSheet
import fr.toolmap.data.relief.ReliefTiles
import fr.toolmap.data.relief.SunParam
import fr.toolmap.data.relief.ViewParam
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.map.ReliefLayers
import fr.toolmap.map.ReliefOverlay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/** The three tabs of the tool (spec § 1). */
enum class ReliefTab { SUN, VIEW, LINE }

/**
 * The point the tool starts from (spec § 1): the centre of the map, a waypoint under it (its name and altitude), or the
 * position followed by the map (its altitude less its uncertainty).
 */
data class ReliefOrigin(
    val lat: Double,
    val lon: Double,
    val name: String? = null,
    val knownAltitudeM: Double? = null,
    val source: AltitudeSource = AltitudeSource.RELIEF,
)

/** The sheet of a point (aperçu 9): its horizon, then the day's sun behind the ridges. */
data class SunSheetUi(
    val lat: Double,
    val lon: Double,
    val loading: Boolean = true,
    val horizon: Horizon? = null,
    val sheet: SunSheet? = null,
)

/** The View tab (aperçu 11). */
data class ViewUi(
    val eyeM: Double = Viewshed.PERSON_M,
    val seeGround: Boolean = false,
    val radiusM: Double = Viewshed.DEFAULT_RADIUS_M,
    val share: Double? = null,
    val computing: Boolean = false,
    val reliefM: Double? = null,
)

/** The Line of sight tab (aperçu 14): B, aimed with the crosshair, and the result. */
data class LineUi(
    val a: ReliefOrigin? = null,
    val b: ReliefOrigin? = null,
    val result: LineOfSightResult? = null,
    val computing: Boolean = false,
)

/** What the screen shows of the tool. */
data class ReliefUi(
    val active: Boolean = false,
    val tab: ReliefTab = ReliefTab.SUN,
    val origin: ReliefOrigin = ReliefOrigin(0.0, 0.0),
    val date: LocalDate = LocalDate.now(),
    /** The time of the shadow on the map, minutes after midnight, by steps of 5. */
    val minute: Int = 0,
    /** The time under the finger while the slider is dragged, `null` otherwise. */
    val dragMinute: Int? = null,
    val day: SunDay? = null,
    val sheet: SunSheetUi? = null,
    val view: ViewUi = ViewUi(),
    val line: LineUi = LineUi(),
    /** Tiles not drawn for want of elevations since the tool opened (« Altitudes manquantes ici »). */
    val missing: Boolean = false,
    /** The panel reduced to its band, the map left free (aperçu 42, variant A, chosen on 2026-12-14). */
    val folded: Boolean = false,
    /** The time runs by itself, a minute of the day each second (aperçus 45 to 47, variant A, chosen on 2026-12-15). */
    val playing: Boolean = false,
    /** The minute the playback reached, to the minute; the shadow, [minute], follows it by steps of 5 minutes. */
    val playMinute: Int? = null,
) {
    val shownMinute: Int get() = dragMinute ?: playMinute ?: minute
}

/**
 * The « Soleil et vue » tool (P41.4.5, P41.5.3, `docs/specs/relief-soleil-vue.md`): the sun and the shadow of the relief
 * at a chosen time, the sheet of a point, what is visible from the point, and the line of sight between A and B.
 */
@HiltViewModel
class ReliefViewModel
    @Inject
    constructor(
        private val sampler: ReliefSampler,
        private val tiles: ReliefTiles,
        private val repository: TrackRepository,
        private val settingsStore: SettingsStore,
    ) : ViewModel() {
        private val mutableUi = MutableStateFlow(ReliefUi())
        val ui: StateFlow<ReliefUi> = mutableUi.asStateFlow()

        private val mutableOverlay = MutableStateFlow(ReliefOverlay())

        /** What the map draws for the tool; empty when it is closed. */
        val overlay: StateFlow<ReliefOverlay> = mutableOverlay.asStateFlow()

        /**
         * The shadow tiles left undrawn for want of elevations so far: the legend of the sun layer reads [missingAt]
         * again when it moves (relief spec § 13).
         */
        val missingTiles: StateFlow<Int> get() = tiles.missing

        /**
         * Whether the shadow tile under ([lat], [lon]) at the tile [zoom] was left undrawn for want of elevations:
         * « Altitudes manquantes ici » in the legend of the sun layer (relief spec § 13, `SunFacts.missing`).
         */
        fun missingAt(
            lat: Double,
            lon: Double,
            zoom: Int,
        ): Boolean = tiles.missingAt(lat, lon, zoom)

        private var missingAtOpen = 0
        private var sheetJob: Job? = null
        private var viewJob: Job? = null
        private var lineJob: Job? = null
        private var playJob: Job? = null

        init {
            viewModelScope.launch {
                tiles.missing.collect { count ->
                    if (mutableUi.value.active && count > missingAtOpen) mutableUi.update { it.copy(missing = true) }
                }
            }
        }

        private val zone: ZoneId get() = ZoneId.systemDefault()

        /**
         * Opens the tool on [origin] (the line « Soleil et vue d'ici » of the menu of a point), in the Sun tab at the
         * time of now, with the sheet of the point open (spec § 1). [waypointId] fills the name and the altitude.
         */
        fun open(
            origin: ReliefOrigin,
            waypointId: Long? = null,
        ) {
            missingAtOpen = tiles.missing.value
            // « Enregistrer une zone » then offers the elevation tiles of the tool checked (spec § 9).
            settingsStore.update { s -> s.copy(maps = s.maps.copy(reliefUsed = true)) }
            val now = System.currentTimeMillis()
            val local = Instant.ofEpochMilli(now).atZone(zone)
            mutableUi.value =
                ReliefUi(
                    active = true,
                    origin = origin,
                    date = local.toLocalDate(),
                    minute = (local.hour * 60 + local.minute) / STEP_MINUTES * STEP_MINUTES,
                    line = LineUi(a = origin),
                )
            refreshDay()
            openSheet(origin.lat, origin.lon)
            if (waypointId != null) {
                viewModelScope.launch {
                    val w = repository.loadWaypoint(waypointId) ?: return@launch
                    val o = ReliefOrigin(w.lat, w.lon, w.name, w.ele, AltitudeSource.WAYPOINT)
                    mutableUi.update { it.copy(origin = o, line = it.line.copy(a = o)) }
                    refreshDay()
                    openSheet(o.lat, o.lon)
                }
            }
        }

        fun close() {
            tiles.show(null)
            playJob?.cancel()
            sheetJob?.cancel()
            viewJob?.cancel()
            lineJob?.cancel()
            mutableUi.value = ReliefUi()
            mutableOverlay.value = ReliefOverlay()
        }

        fun setTab(tab: ReliefTab) {
            if (tab != mutableUi.value.tab) pause()
            mutableUi.update {
                it.copy(tab = tab, sheet = if (tab == ReliefTab.SUN) it.sheet else null, folded = false)
            }
            when (tab) {
                ReliefTab.VIEW -> computeView()
                ReliefTab.LINE -> computeLine()
                ReliefTab.SUN -> Unit
            }
            publish()
        }

        fun shiftDay(days: Long) {
            stop()
            mutableUi.update { it.copy(date = it.date.plusDays(days)) }
            refreshDay()
            refreshSheet()
        }

        /** « Maintenant »: today, the time of now. */
        fun now() {
            stop()
            val local = Instant.ofEpochMilli(System.currentTimeMillis()).atZone(zone)
            mutableUi.update {
                it.copy(
                    date = local.toLocalDate(),
                    minute = (local.hour * 60 + local.minute) / STEP_MINUTES * STEP_MINUTES,
                    dragMinute = null,
                )
            }
            refreshDay()
            refreshSheet()
        }

        /** The slider moves: the time follows the finger, the shadow stays until it is let go (spec § 6.2). */
        fun drag(minute: Int) {
            stop()
            mutableUi.update { it.copy(dragMinute = snap(minute)) }
        }

        /**
         * ▶ or ‖ (spec § 6.2): the time runs from the cursor, or from sunrise when the sun is down there, a minute of
         * the day each second, and stops at sunset (at 24:00 on a day without sunset); ▶ at sunset starts again at
         * sunrise. The shadow follows by its steps of 5 minutes.
         */
        fun togglePlay() {
            if (mutableUi.value.playing) {
                pause()
                return
            }
            val ui = mutableUi.value
            val (rise, set) = playSpan(ui.day) ?: return
            val at = ui.shownMinute
            val start = if (at < rise || at >= set) rise else at
            mutableUi.update {
                it.copy(playing = true, playMinute = start, minute = start.floorStep(), dragMinute = null)
            }
            publish()
            playJob?.cancel()
            playJob =
                viewModelScope.launch {
                    while (mutableUi.value.playing) {
                        delay(PLAY_TICK_MS)
                        playStep()
                    }
                }
        }

        /** Stops the playback where it is; the bubble keeps its minute. */
        fun pause() {
            playJob?.cancel()
            playJob = null
            if (mutableUi.value.playing) mutableUi.update { it.copy(playing = false) }
        }

        /** Stops the playback and lets the time go back to the cursor's steps (another day, « Maintenant », a drag). */
        private fun stop() {
            pause()
            mutableUi.update { it.copy(playMinute = null) }
        }

        /** One second of playback: a minute more, the shadow at each step of 5 minutes, the end at sunset. */
        internal fun playStep() {
            val ui = mutableUi.value
            if (!ui.playing) return
            val (_, set) = playSpan(ui.day) ?: return pause()
            val next = ((ui.playMinute ?: ui.minute) + 1).coerceAtMost(set)
            val step = next.floorStep()
            mutableUi.update { it.copy(playMinute = next, minute = step, playing = next < set) }
            if (step != ui.minute) publish()
            if (next >= set) {
                playJob?.cancel()
                playJob = null
            }
        }

        /** The minutes of sunrise and sunset of the day shown at the tool's point; null when the sun stays down. */
        private fun playSpan(day: SunDay?): Pair<Int, Int>? {
            day ?: return null
            return when (day.polar) {
                SunDay.Polar.NIGHT -> {
                    null
                }

                SunDay.Polar.DAY -> {
                    0 to DAY_MINUTES - 1
                }

                SunDay.Polar.NONE -> {
                    val rise = day.sunrise ?: return null
                    val set = day.sunset ?: return null
                    val ui = mutableUi.value
                    val start = dayStart(ui.date)
                    val riseMinute = ceil((rise - start) / MINUTE_MS.toDouble()).toInt().coerceIn(0, DAY_MINUTES - 1)
                    val setMinute = ((set - start) / MINUTE_MS).toInt().coerceIn(riseMinute, DAY_MINUTES - 1)
                    riseMinute to setMinute
                }
            }
        }

        private fun Int.floorStep(): Int = this / STEP_MINUTES * STEP_MINUTES

        fun release() {
            mutableUi.update { it.copy(minute = it.dragMinute ?: it.minute, dragMinute = null) }
            publish()
        }

        /** A touch on the map in the Sun tab: the sheet of the point touched (spec § 1). */
        fun openSheet(
            lat: Double,
            lon: Double,
        ) {
            pause()
            sheetJob?.cancel()
            mutableUi.update { it.copy(sheet = SunSheetUi(lat, lon)) }
            publish()
            val origin = mutableUi.value.origin
            val known = if (lat == origin.lat && lon == origin.lon) origin.knownAltitudeM else null
            sheetJob =
                viewModelScope.launch {
                    val horizon =
                        withContext(Dispatchers.Default) {
                            Horizon.of(ReliefGrid(sampler), lat, lon, knownAltitudeM = known)
                        }
                    mutableUi.update { ui ->
                        ui.sheet?.takeIf {
                            it.lat == lat && it.lon == lon
                        }?.let { ui.copy(sheet = it.copy(horizon = horizon)) }
                            ?: ui
                    }
                    refreshSheet()
                }
        }

        /**
         * A touch on the map in the Sun tab (choices of 2026-12-14): the point touched becomes the point of the tool,
         * the eye of Vue and A of Ligne de vue; its sheet opens and the red pin stays on it.
         */
        fun touch(
            lat: Double,
            lon: Double,
        ) {
            val ui = mutableUi.value
            if (lat != ui.origin.lat || lon != ui.origin.lon) {
                val point = ReliefOrigin(lat, lon)
                mutableUi.update {
                    it.copy(
                        origin = point,
                        line = it.line.copy(a = point, result = null),
                        view = it.view.copy(share = null, reliefM = null),
                    )
                }
                refreshDay()
            }
            openSheet(lat, lon)
        }

        /** Reduces the panel to its band, or opens it again; what the map shows does not change. */
        fun fold(folded: Boolean) {
            mutableUi.update { it.copy(folded = folded) }
        }

        fun closeSheet() {
            sheetJob?.cancel()
            mutableUi.update { it.copy(sheet = null) }
            publish()
        }

        fun setEye(meters: Double) {
            mutableUi.update { it.copy(view = it.view.copy(eyeM = meters.coerceIn(0.0, MAX_EYE_M))) }
            computeView()
            computeLine()
        }

        fun setSeeGround(ground: Boolean) {
            mutableUi.update { it.copy(view = it.view.copy(seeGround = ground)) }
            computeView()
            computeLine()
        }

        fun setRadius(meters: Double) {
            mutableUi.update { it.copy(view = it.view.copy(radiusM = meters)) }
            computeView()
        }

        /** « Viser B ici »: B at the crosshair. */
        fun aimB(
            lat: Double,
            lon: Double,
        ) {
            mutableUi.update { it.copy(line = it.line.copy(b = ReliefOrigin(lat, lon))) }
            computeLine()
        }

        fun swap() {
            mutableUi.update { it.copy(line = it.line.copy(a = it.line.b, b = it.line.a)) }
            computeLine()
        }

        /** The instant of the shadow on the map. */
        fun instantOf(
            date: LocalDate,
            minute: Int,
        ): Long =
            date
                .atStartOfDay()
                .plusMinutes(minute.toLong())
                .atZone(zone)
                .toInstant()
                .toEpochMilli()

        /** The sun at the tool's point at the time shown. */
        fun sunShown(): SunPosition {
            val ui = mutableUi.value
            return Sun.position(instantOf(ui.date, ui.shownMinute), ui.origin.lat, ui.origin.lon)
        }

        /** The height of the sun at the tool's point at [minute] of the day shown: the colours of the slider. */
        fun elevationAt(minute: Int): Double {
            val ui = mutableUi.value
            return Sun.position(instantOf(ui.date, minute), ui.origin.lat, ui.origin.lon).elevationDeg
        }

        private fun dayStart(date: LocalDate): Long = date.atStartOfDay(zone).toInstant().toEpochMilli()

        private fun refreshDay() {
            val ui = mutableUi.value
            mutableUi.update { it.copy(day = SunDay.of(dayStart(ui.date), ui.origin.lat, ui.origin.lon)) }
            publish()
        }

        private fun refreshSheet() {
            val ui = mutableUi.value
            val s = ui.sheet ?: return
            val horizon = s.horizon ?: return
            val start = dayStart(ui.date)
            val end = dayStart(ui.date.plusDays(1))
            viewModelScope.launch {
                val sheet =
                    withContext(Dispatchers.Default) {
                        val day = SunDay.of(start, s.lat, s.lon)
                        SunSheet(day, TerrainSun.directSun(horizon, s.lat, s.lon, start, end))
                    }
                mutableUi.update { now ->
                    now.sheet?.takeIf { it.lat == s.lat && it.lon == s.lon }?.let {
                        now.copy(sheet = it.copy(loading = false, sheet = sheet))
                    } ?: now
                }
            }
        }

        private fun viewParam(): ViewParam {
            val ui = mutableUi.value
            val o = ui.origin
            return ViewParam(
                lat = o.lat,
                lon = o.lon,
                eyeM = ui.view.eyeM,
                targetM = if (ui.view.seeGround) Viewshed.GROUND_M else Viewshed.PERSON_M,
                radiusM = ui.view.radiusM,
                knownAltitudeM = o.knownAltitudeM,
            )
        }

        private fun computeView() {
            if (mutableUi.value.tab != ReliefTab.VIEW) return
            viewJob?.cancel()
            val param = viewParam()
            val origin = mutableUi.value.origin
            mutableUi.update { it.copy(view = it.view.copy(computing = true, share = null)) }
            publish()
            viewJob =
                viewModelScope.launch {
                    val (share, relief) =
                        withContext(Dispatchers.Default) {
                            tiles.visibleShare(param, sampler) to ReliefGrid(sampler).elevation(origin.lat, origin.lon)
                        }
                    mutableUi.update {
                        it.copy(
                            view =
                                it.view.copy(
                                    computing = false,
                                    share = share,
                                    reliefM =
                                        relief.takeIf { r ->
                                            !r.isNaN()
                                        },
                                ),
                        )
                    }
                }
        }

        private fun computeLine() {
            val ui = mutableUi.value
            if (ui.tab != ReliefTab.LINE) return
            val a = ui.line.a ?: return
            val b = ui.line.b ?: return
            lineJob?.cancel()
            mutableUi.update { it.copy(line = it.line.copy(computing = true)) }
            publish()
            val target = if (ui.view.seeGround) Viewshed.GROUND_M else Viewshed.PERSON_M
            lineJob =
                viewModelScope.launch {
                    val result =
                        withContext(Dispatchers.Default) {
                            LineOfSight.between(
                                ReliefGrid(sampler),
                                a.lat,
                                a.lon,
                                a.knownAltitudeM,
                                ui.view.eyeM,
                                b.lat,
                                b.lon,
                                b.knownAltitudeM,
                                target,
                                aSource = a.source,
                                bSource = b.source,
                            )
                        }
                    mutableUi.update { it.copy(line = it.line.copy(result = result, computing = false)) }
                    publish()
                }
        }

        /** The layers of the map for the tab shown (spec § 6.2, § 7). */
        private fun publish() {
            val ui = mutableUi.value
            if (!ui.active) {
                tiles.show(null)
                mutableOverlay.value = ReliefOverlay()
                return
            }
            val sun = Sun.position(instantOf(ui.date, ui.minute), ui.origin.lat, ui.origin.lon)
            val param = SunParam.of(sun.azimuthDeg, sun.elevationDeg)
            val sunTab = ui.tab == ReliefTab.SUN
            // The shadow tiles of another time, still waiting, are given up (essai 19 of 2026-12-16).
            tiles.show(if (sunTab && param.isUp) param else null)
            val features = ArrayList<String>()
            var radius: String? = null
            when (ui.tab) {
                ReliefTab.SUN -> {
                    // The studied point keeps its red pin, sheet open or closed (aperçus 34 and 35, chosen on
                    // 2026-12-14): the sheet's point, else the point of the tool.
                    val pin = ui.sheet?.let { it.lat to it.lon } ?: (ui.origin.lat to ui.origin.lon)
                    features += point("pin", pin.first, pin.second)
                }

                ReliefTab.VIEW -> {
                    features += point("eye", ui.origin.lat, ui.origin.lon)
                    radius = circle(ui.origin.lat, ui.origin.lon, ui.view.radiusM)
                }

                ReliefTab.LINE -> {
                    val a = ui.line.a
                    val b = ui.line.b
                    val result = ui.line.result
                    val t =
                        if (result != null && !result.visible && result.lengthM > 0.0) {
                            (result.obstacleDistanceM / result.lengthM).takeUnless { it.isNaN() }?.coerceIn(0.0, 1.0)
                        } else {
                            null
                        }
                    if (a != null && b != null && t != null) {
                        // As in aperçu 14: seen up to the obstacle, hidden (red, dashed) after it; a straight line
                        // between the two, a few metres off the great circle at most at these distances.
                        val k = ReliefOrigin(a.lat + (b.lat - a.lat) * t, a.lon + (b.lon - a.lon) * t)
                        features += segment(a, k, "ab")
                        features += segment(k, b, "ab-hidden")
                        features += point("obstacle", k.lat, k.lon)
                    } else if (a != null && b != null) {
                        features += segment(a, b, "ab")
                    }
                    a?.let { features += point("a", it.lat, it.lon) }
                    b?.let { features += point("b", it.lat, it.lon) }
                }
            }
            val previous = mutableOverlay.value
            val overlay =
                ReliefOverlay(
                    shadowTemplate = if (sunTab && param.isUp) ReliefTiles.shadowTemplate(param) else null,
                    night = sunTab && !param.isUp,
                    viewTemplate = if (ui.tab == ReliefTab.VIEW) ReliefTiles.viewTemplate(viewParam()) else null,
                    marksGeoJson = """{"type":"FeatureCollection","features":[${features.joinToString(",")}]}""",
                    radiusGeoJson = radius?.let { """{"type":"FeatureCollection","features":[$it]}""" },
                )
            if (overlay.shadowTemplate != previous.shadowTemplate || overlay.viewTemplate != previous.viewTemplate) {
                // Other tiles: « Altitudes manquantes ici » says what these lack, not what the previous ones lacked.
                missingAtOpen = tiles.missing.value
                mutableUi.update { it.copy(missing = false) }
            }
            mutableOverlay.value = overlay
        }

        private fun point(
            kind: String,
            lat: Double,
            lon: Double,
        ): String {
            val image =
                when (kind) {
                    "pin" -> ReliefLayers.PIN_IMAGE
                    "eye" -> ReliefLayers.EYE_IMAGE
                    "a" -> ReliefLayers.A_IMAGE
                    "obstacle" -> ReliefLayers.OBSTACLE_IMAGE
                    else -> ReliefLayers.B_IMAGE
                }
            return """{"type":"Feature","properties":{"kind":"$kind","img":"$image"},""" +
                """"geometry":{"type":"Point","coordinates":[$lon,$lat]}}"""
        }

        private fun segment(
            a: ReliefOrigin,
            b: ReliefOrigin,
            kind: String,
        ) = """{"type":"Feature","properties":{"kind":"$kind"},"geometry":{"type":"LineString",""" +
            """"coordinates":[[${a.lon},${a.lat}],[${b.lon},${b.lat}]]}}"""

        private fun circle(
            lat: Double,
            lon: Double,
            radiusM: Double,
        ): String {
            val points =
                (0..CIRCLE_POINTS).joinToString(",") { i ->
                    val a = 2 * PI * i / CIRCLE_POINTS
                    val dLat = radiusM * cos(a) / METRES_PER_DEGREE
                    val dLon = radiusM * sin(a) / (METRES_PER_DEGREE * cos(lat * PI / 180))
                    "[${lon + dLon},${lat + dLat}]"
                }
            return """{"type":"Feature","properties":{"kind":"radius"},""" +
                """"geometry":{"type":"LineString","coordinates":[$points]}}"""
        }

        companion object {
            const val STEP_MINUTES = 5
            const val PLAY_TICK_MS = 1_000L
            private const val MINUTE_MS = 60_000L
            const val DAY_MINUTES = 24 * 60
            const val MAX_EYE_M = 100.0
            const val EYE_STEP_M = 0.1
            private const val CIRCLE_POINTS = 96
            private const val METRES_PER_DEGREE = 111_320.0

            /** [minute] on the nearest step of 5 minutes, within the day. */
            fun snap(minute: Int): Int =
                (floor(minute / STEP_MINUTES.toDouble() + 0.5).toInt() * STEP_MINUTES)
                    .coerceIn(0, DAY_MINUTES - STEP_MINUTES)
        }
    }
