package fr.toolmap.map

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import androidx.annotation.VisibleForTesting
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import fr.toolmap.BuildConfig
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.geo.MapShift
import fr.toolmap.core.geo.ScaleBar
import fr.toolmap.core.geo.ScreenDisc
import fr.toolmap.core.geo.SlideFrame
import fr.toolmap.core.geo.ZoomMapping
import fr.toolmap.core.layers.AppliedLayer
import fr.toolmap.core.layers.BandSwap
import fr.toolmap.core.layers.CoverageSpan
import fr.toolmap.core.layers.StyleDiff
import fr.toolmap.core.layers.StyleOp
import fr.toolmap.core.layers.StyleSources
import fr.toolmap.core.night.RedNight
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.settings.CourseDisplay
import fr.toolmap.core.settings.HeadingDisplay
import fr.toolmap.core.settings.MapCanvasSettings
import fr.toolmap.core.settings.PlacemarkSettings
import fr.toolmap.core.settings.PositionSettings
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.state.CameraState
import fr.toolmap.core.tiles.ScalingPolicy
import fr.toolmap.core.track.TrackGeoJson
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.data.tracks.DisplayData
import fr.toolmap.data.tracks.ItemKind
import fr.toolmap.data.tracks.ItemRef
import fr.toolmap.share.ShareMapData
import fr.toolmap.sketch.SketchLayers
import fr.toolmap.waypoints.WaypointGlyphs
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdate
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.OnCameraTrackingChangedListener
import org.maplibre.android.location.engine.LocationEngineRequest
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.location.modes.RenderMode
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.lang.ref.WeakReference

/** How the camera behaves with respect to the user's position. */
enum class LocationMode {
    /** Position shown (once enabled) but the camera is free. */
    FREE,

    /** The camera follows the position, north up. */
    FOLLOW,

    /** The camera follows the position and rotates with the compass heading. */
    FOLLOW_COMPASS,

    ;

    /** The mode a long press on the position button goes to: free, then following, then following with the compass. */
    fun next(): LocationMode =
        when (this) {
            FREE -> FOLLOW
            FOLLOW -> FOLLOW_COMPASS
            FOLLOW_COMPASS -> FREE
        }
}

/** What [MapController.showTarget] last drew, drawn again with a new style or new placemark settings. */
private class NavShown(
    val from: Pair<Double, Double>?,
    val target: Pair<Double, Double>?,
    val way: List<TrackPoint>?,
    val pale: Boolean,
)

/**
 * The thin layer between the Compose UI and MapLibre (ADR-011): everything MapLibre-specific for the main map
 * lives here, so the rest of the app talks to it with plain types. Single-threaded: used from the main thread.
 */
class MapController(
    private val appContext: Context,
    /** The red night (P41.16): black background where no tile is drawn, tracks as a light line on a dark border. */
    private val redNight: Boolean = false,
    /**
     * The camera the map opens on, [liveCamera] until the style is loaded: a screen made anew (another theme, another
     * text size) showed the boxes, the scale and the « Légende » pill of the default view 1 to 2 s (essai du
     * 2026-12-15).
     */
    initialCamera: CameraState = CameraState(),
) {
    private var map: MapLibreMap? = null
    private var style: Style? = null

    /**
     * The style while the map still owns it. When the screen is recreated (another theme, another text size), the map
     * view is destroyed before the screen's effects end: MapLibre clears the style, and every call on it then throws
     * (essai du 2026-12-14, « Direction de la photo » open). What was asked stays kept and is drawn on the next map.
     */
    private val liveStyle: Style? get() = style?.takeIf { it.isFullyLoaded }

    /** Gives the controller a [loaded] style without a map view, for the tests that the JVM cannot draw. */
    @VisibleForTesting
    internal fun useStyle(loaded: Style) {
        style = loaded
    }

    private var applied: List<AppliedLayer> = emptyList()
    private var appliedSignatures: Map<String, String?> = emptyMap()

    /** Layers rebuilt on a new elevation band, by id, with their previous state drawn below them meanwhile (P20). */
    private val ghosts = mutableMapOf<String, AppliedLayer>()
    private var ghostFrameSeen = false
    private var mapping: ZoomMapping = ZoomMapping.STANDARD
    private var locationActivated = false

    /** True once the view was destroyed ([detach]), until a view is attached again. */
    private var detached = false

    /** The « Map canvas settings » the gestures follow (P11.8), and whether the user locked the screen. */
    private var canvas = MapCanvasSettings()
    private var gesturesLocked = false

    /** The « Placemarks » settings: sizes, arrows, contours, borders, shadows and the target colour (P11.8). */
    private var placemarks = PlacemarkSettings()
    private var gridDashed = false

    /** « Positionnement » and « Orientation » (P11.8): the puck, the camera after a pause, the trail. */
    private var positioning = PositionSettings()
    private var headingDisplay = HeadingDisplay.ARROW
    private var trail: List<Pair<Double, Double>> = emptyList()

    /** The mode to come back to after the user moved the map, and whether the auto relock is waiting for it. */
    private var followMode = LocationMode.FOLLOW

    /** The view of the map, for its size (framing in a band of it). */
    private var mapView: MapView? = null
    private var relockArmed = false
    private var movedByUser = false
    private val relockHandler = Handler(Looper.getMainLooper())
    private val relock =
        Runnable {
            if (relockArmed && positioning.autoRelock && locationOn && locationMode == LocationMode.FREE) {
                relockArmed = false
                applyLocationMode(followMode)
            }
        }
    private var coverage: List<CoverageSpan> = emptyList()
    private var relief = ReliefOverlay()
    private var reliefShown: ReliefOverlay? = null

    /** The shadow drawn and the one loading (essai 19 of 2026-12-16): the old one stays until the new one is ready. */
    private val shadowSwap = ShadowSwap()
    private var shadowFrameSeen = false
    private var findSource: (String) -> TileSource? = { null }
    private var tracks: DisplayData? = null

    /** What [showTracks] last sent to MapLibre, and the style it was sent to. */
    private var tracksShown: DisplayData? = null
    private var tracksShownOn: Style? = null
    private var cursor: TrackPoint? = null
    private var edit: EditShown? = null
    private var nav: NavShown? = null
    private var share: ShareMapData? = null
    private var measure: Triple<String, String, String>? = null
    private var grid: Pair<String, String>? = null
    private var watches: String? = null
    private var riskLabels: String? = null
    private var received: String? = null
    private var photoTool: PhotoCone? = null
    private var photoCones: Pair<List<PhotoCone>, Float> = emptyList<PhotoCone>() to 0f

    /** Number of cones drawn for the waypoint of the sheet: the slide above the sheet frames them once they come. */
    var coneCount by mutableIntStateOf(0)
        private set
    private var photoBadges: Set<Long> = emptySet()
    private var antennas: String? = null
    private var receivedStrong = false
    private var sketches: String? = null

    /** True once the style is loaded and layers can be synchronised. */
    var isReady by mutableStateOf(false)
        private set

    /** Camera as it is right now (updated continuously while the user moves the map). */
    var liveCamera by mutableStateOf(initialCamera)
        private set

    /**
     * The room a tool panel leaves at the top and at the bottom of the map ([setCentreInsets]), in px. Asked before the
     * style is loaded, it is given to the camera at once when it is, with the camera the map opens on.
     */
    @VisibleForTesting
    internal var centreInsets = 0 to 0
        private set

    var locationMode by mutableStateOf(LocationMode.FREE)
        private set

    /** Whether the position is shown (from the first tap on the locate button); it stays on after that. */
    var locationOn by mutableStateOf(false)
        private set

    /** The map is tilted into perspective (the explorer mode, or a two-finger tilt). */
    var tilted by mutableStateOf(false)
        private set

    /** Called when the camera stops moving: the place to persist it. */
    var onCameraIdle: (CameraState) -> Unit = {}

    /** Called with the track, route or waypoint under a tap, or `null` for a tap on the bare map. */
    var onItemTap: (ItemRef?) -> Unit = {}

    /** A tap on no waypoint, track or member: the data layers say what is there (P41.13.2, spec § 3.4). */
    var onDataTap: (lat: Double, lon: Double) -> Unit = { _, _ -> }

    /** A tap on an antenna of the « Réseau mobile » layer (P41.12.5): the number of its support. */
    var onAntennaTap: (Long) -> Unit = {}

    /** Called with the id of the group member whose disc was tapped. */
    var onMemberTap: (Long) -> Unit = {}

    /** A tap on the map that finds no item: the bulletin of the massif under the finger (P41.1.7.5.1). */
    var onEmptyTap: (lat: Double, lon: Double) -> Unit = { _, _ -> }

    /** While set (drawing mode) taps go here, with the latitude and longitude, instead of selecting items. */
    var onDrawTap: ((lat: Double, lon: Double) -> Unit)? = null

    /** A long press on the map, with its latitude and longitude. */
    var onLongPress: (lat: Double, lon: Double) -> Unit = { _, _ -> }

    fun attach(
        mapView: MapView,
        initial: CameraState,
    ) {
        // The previous drawing of a re-banded layer goes once the map has drawn its new state completely.
        this.mapView = mapView
        mapView.addOnDidFinishRenderingFrameListener { _, _, _ -> if (ghosts.isNotEmpty()) ghostFrameSeen = true }
        mapView.addOnDidBecomeIdleListener { if (ghostFrameSeen) dropGhosts() }
        // The shadow of a new time of the sun takes the place of the old one once its tiles are all loaded.
        mapView.addOnDidFinishRenderingFrameListener { _, _, _ ->
            if (shadowSwap.loading != null) shadowFrameSeen = true
        }
        mapView.addOnDidBecomeIdleListener { if (shadowFrameSeen) revealShadow() }
        detached = false
        liveCamera = initial
        mapView.getMapAsync { m ->
            // A view destroyed before its map was ready: nothing to do with that map.
            if (detached) return@getMapAsync
            map = m
            if (BuildConfig.DEV_TOOLS) MapControllerDev.current = WeakReference(this)
            m.uiSettings.apply {
                // The app draws its own compass, attribution and scale bar.
                isCompassEnabled = false
                isLogoEnabled = false
                isAttributionEnabled = false
            }
            applyGestures()
            m.setMaxZoomPreference(MAX_CAMERA_ZOOM)
            m.setStyle(Style.Builder().fromJson(StyleApplier.BASE_STYLE)) { loaded ->
                if (detached) return@setStyle
                style = loaded
                // The room of an open tool panel first, at once: the map comes back where it was instead of sliding
                // there once ready, and what is placed when it is ready (the numbers of the massifs) is placed for that
                // camera (essai du 2026-12-15: a number 14 dp off after a change of theme).
                val (top, bottom) = centreInsets
                if (top != 0 || bottom != 0) {
                    m.moveCamera(CameraUpdateFactory.paddingTo(0.0, top.toDouble(), 0.0, bottom.toDouble()))
                }
                moveTo(initial)
                m.addOnCameraMoveListener {
                    liveCamera = readCamera(m)
                    tilted = m.cameraPosition.tilt >= TILTED_DEGREES
                }
                m.addOnCameraMoveStartedListener { reason ->
                    if (reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE) {
                        movedByUser = true
                        // Another gesture restarts the 10 s of « Recentrage automatique ».
                        relockHandler.removeCallbacks(relock)
                    }
                }
                m.addOnCameraIdleListener {
                    liveCamera = readCamera(m)
                    tilted = m.cameraPosition.tilt >= TILTED_DEGREES
                    if (movedByUser) {
                        movedByUser = false
                        if (relockArmed && positioning.autoRelock) relockHandler.postDelayed(relock, RELOCK_DELAY_MS)
                    }
                    // Pitching the map down with two fingers starts the explorer mode, when the location is on.
                    if (canvas.explorerAuto && canvas.perspective && locationOn &&
                        locationMode != LocationMode.FOLLOW_COMPASS &&
                        m.cameraPosition.tilt >= EXPLORER_TILT_DEGREES
                    ) {
                        applyLocationMode(LocationMode.FOLLOW_COMPASS)
                    }
                    onCameraIdle(liveCamera)
                }
                liveCamera = readCamera(m)
                installTracks(m, loaded)
                reliefShown = null
                showRelief(relief)
                isReady = true
            }
        }
    }

    /**
     * Lets go of the map just before its view is destroyed (the screen recreated for another theme, another text size,
     * essai du 2026-12-15): the position marker is switched off, which stops its location updates and its animations,
     * and nothing of this controller reaches the destroyed map any more (MapLibre logged « after the MapView was
     * destroyed » many times a second, `getMetersPerPixelAtLatitude`, `jumpTo`). What is drawn stays kept, for a
     * controller that would attach again.
     */
    @SuppressLint("MissingPermission")
    fun detach() {
        detached = true
        relockHandler.removeCallbacks(relock)
        val m = map
        if (m != null && locationActivated) {
            catchReported("map.location.detach") { m.locationComponent.isLocationComponentEnabled = false }
        }
        map = null
        style = null
        locationActivated = false
        isReady = false
    }

    /**
     * Brings the style in line with [desired] (bottom to top), changing as little as possible. A map whose
     * definition changed (a multi-zoom map edited, another overscaling setting: its zoom range in MapLibre changes,
     * ADR-031) or another tile sharpness ([mapping], ADR-032) cannot be updated in place: the style is rebuilt.
     */
    fun sync(
        desired: List<AppliedLayer>,
        scaling: ScalingPolicy = ScalingPolicy(),
        mapping: ZoomMapping = ZoomMapping.STANDARD,
        find: (String) -> TileSource?,
    ) {
        findSource = find
        val s = liveStyle ?: return
        val signatures =
            desired.map { it.sourceId }.distinct().associateWith { id ->
                find(StyleSources.sourceOf(id))?.let { StyleApplier.signature(it, scaling, mapping) }
            }
        val mappingChanged = mapping != this.mapping
        this.mapping = mapping
        val changed = mappingChanged || appliedSignatures.any { (id, old) -> id in signatures && signatures[id] != old }
        if (!changed) {
            val ops = StyleDiff.compute(applied, desired)
            if (ops.isEmpty()) return
            try {
                keepWhileLoading(s, desired)
                // A source still drawn by a previous drawing stays; one back in use is there already.
                val kept = ghosts.values.map { it.sourceId }.toSet()
                val run =
                    ops.filterNot { op ->
                        (op is StyleOp.RemoveSource && op.sourceId in kept) ||
                            (op is StyleOp.AddSource && s.getSource(op.sourceId) != null)
                    }
                StyleApplier.apply(s, run, find, scaling, mapping)
                applied = desired
                appliedSignatures = signatures
                return
            } catch (e: RuntimeException) {
                // A half-applied update would leave `applied` wrong: rebuild everything from scratch.
                Problems.report("map.style.update", e, "layers" to desired.size, "ops" to ops.size)
            }
        }
        StyleApplier.clear(s)
        ghosts.clear()
        applied = emptyList()
        appliedSignatures = emptyMap()
        catchReported("map.style.rebuild") {
            StyleApplier.apply(s, StyleDiff.compute(emptyList(), desired), find, scaling, mapping)
            applied = desired
            appliedSignatures = signatures
        }
        showCoverage(coverage)
        reliefShown = null
        showRelief(relief)
    }

    /**
     * Before the layers whose elevation band changed are rebuilt on their new source (P20): their current drawing is
     * kept below them ([StyleApplier.addGhost]) until the map has drawn the new one, so that the map does not go
     * blank meanwhile ([BandSwap] says which).
     */
    private fun keepWhileLoading(
        s: Style,
        desired: List<AppliedLayer>,
    ) {
        val needed = desired.map { it.sourceId }.toSet()
        for (id in BandSwap.stale(ghosts, desired)) dropGhost(s, id, needed)
        for (old in BandSwap.newGhosts(applied, desired, ghosts.keys)) {
            StyleApplier.addGhost(s, old)
            ghosts[old.id] = old
            ghostFrameSeen = false
        }
    }

    private fun dropGhosts() {
        val s = liveStyle ?: return
        val needed = applied.map { it.sourceId }.toSet()
        for (id in ghosts.keys.toList()) dropGhost(s, id, needed)
        ghostFrameSeen = false
    }

    /** Removes the previous drawing of layer [id], and its source unless [needed] or still drawn by another one. */
    private fun dropGhost(
        s: Style,
        id: String,
        needed: Set<String>,
    ) {
        val ghost = ghosts.remove(id) ?: return
        s.removeLayer(StyleApplier.ghostId(id))
        if (ghost.sourceId !in needed && ghosts.values.none { it.sourceId == ghost.sourceId }) {
            s.removeSource(ghost.sourceId)
        }
    }

    /** Draws the visible tracks, routes and waypoints; applied as soon as the style exists. */
    fun showTracks(data: DisplayData) {
        tracks = data
        val s = liveStyle ?: return
        // The documents this style already shows are not sent again: MapLibre would parse them anew. The library is
        // read again when the app comes back to the screen and at each write, also one that changes neither document,
        // like a batch of the recorder (P36 review). A new style (another base map) has shown nothing yet.
        val before = tracksShown?.takeIf { tracksShownOn === s }
        catchReported("map.overlay.tracks") {
            if (data.linesGeoJson != before?.linesGeoJson) TrackOverlay.setLines(s, data.linesGeoJson)
            if (data.pointsGeoJson != before?.pointsGeoJson || data.pointIcons != before?.pointIcons) {
                TrackOverlay.setPoints(s, data.pointsGeoJson, data.pointIcons) {
                    WaypointGlyphs.render(appContext, it)
                }
            }
            tracksShown = data
            tracksShownOn = s
        }
    }

    /** The marker that follows the elevation profile cursor; `null` removes it. */
    fun showCursor(point: TrackPoint?) {
        cursor = point
        val s = liveStyle ?: return
        catchReported("map.overlay.cursor") {
            TrackOverlay.setCursor(s, point?.let { TrackGeoJson.point(it.lat, it.lon) })
        }
    }

    /**
     * The line being drawn, its handles, the elastic lines of a stop being moved and the zones to avoid (P19.8); `null`
     * clears them. A line that is the same string as before is not sent again: while a stop or a zone follows the
     * crosshair, only its handle and elastic lines, or the circle, change.
     */
    fun showEdit(
        lineGeoJson: String?,
        handlesGeoJson: String?,
        icons: Set<String> = emptySet(),
        elasticGeoJson: String? = null,
        zonesGeoJson: String? = null,
    ) {
        val before = edit
        val next =
            if (lineGeoJson != null && handlesGeoJson != null) {
                EditShown(lineGeoJson, handlesGeoJson, icons, elasticGeoJson, zonesGeoJson)
            } else {
                null
            }
        edit = next
        val s = liveStyle ?: return
        if (next == null) {
            catchReported("map.overlay.edit_clear") { EditLayers.show(s, null, null) }
        } else {
            drawEdit(s, next, keepLine = next.line === before?.line)
        }
    }

    private fun drawEdit(
        s: Style,
        e: EditShown,
        keepLine: Boolean,
    ) {
        catchReported("map.overlay.edit") {
            TrackOverlay.addGlyphs(s, e.icons) { WaypointGlyphs.render(appContext, it) }
            EditLayers.show(s, e.line, e.handles, e.elastic, keepLine, e.zones)
        }
    }

    private class EditShown(
        val line: String,
        val handles: String,
        val icons: Set<String>,
        val elastic: String?,
        val zones: String?,
    )

    /**
     * The ring on the target and the line to it from [from], or the [way] to it (P30.3, [pale] while the walker is
     * off it); a `null` [target] hides them all.
     */
    fun showTarget(
        from: Pair<Double, Double>?,
        target: Pair<Double, Double>?,
        way: List<TrackPoint>? = null,
        pale: Boolean = false,
    ) {
        nav = NavShown(from, target, way, pale)
        val s = liveStyle ?: return
        catchReported("map.overlay.target") {
            NavLayers.show(s, from, target, placemarks.targetColor, way, pale)
        }
    }

    /** The other members of the sharing group and their trails, as GeoJSON; applied as soon as the style exists. */
    fun showShare(data: ShareMapData) {
        share = data
        val s = liveStyle ?: return
        catchReported("map.overlay.share") { ShareLayers.show(appContext, s, data) }
    }

    /** The measure tool's line, fill and vertices; `null` clears them. */
    fun showMeasure(
        lineGeoJson: String?,
        fillGeoJson: String?,
        verticesGeoJson: String?,
    ) {
        measure =
            if (lineGeoJson != null && fillGeoJson != null && verticesGeoJson != null) {
                Triple(lineGeoJson, fillGeoJson, verticesGeoJson)
            } else {
                null
            }
        val s = liveStyle ?: return
        catchReported("map.overlay.measure") {
            MeasureLayers.show(s, lineGeoJson, fillGeoJson, verticesGeoJson)
        }
    }

    /** The saved sketches (P28), as GeoJSON from [fr.toolmap.sketch.SketchLayers.geoJson]. */
    fun showSketches(geoJson: String) {
        sketches = geoJson
        val s = liveStyle ?: return
        catchReported("map.overlay.sketches") { SketchLayers.show(s, geoJson) }
    }

    /** The cone of « Direction de la photo » (P41.14.3), or none; applied as soon as the style exists. */
    fun showPhotoTool(cone: PhotoCone?) {
        photoTool = cone
        val s = liveStyle ?: return
        catchReported("map.overlay.photos") { PhotoConeLayers.showTool(s, cone) }
    }

    /** The cones of the waypoint whose sheet is open, drawn from the camera zoom [minZoom] (P41.14.4). */
    fun showPhotoCones(
        cones: List<PhotoCone>,
        minZoom: Float,
    ) {
        photoCones = cones to minZoom
        coneCount = cones.size
        val s = liveStyle ?: return
        catchReported("map.overlay.cones") { PhotoConeLayers.showCones(s, cones, minZoom) }
    }

    /** The pastille of the waypoints that have photos (P41.14.4). */
    fun showPhotoBadges(ids: Set<Long>) {
        photoBadges = ids
        val s = liveStyle ?: return
        catchReported("map.overlay.badges") {
            PhotoConeLayers.showBadges(s, ids, placemarks.size.factor.toFloat())
        }
    }

    /** The radius circles of the watched waypoints, as GeoJSON; applied as soon as the style exists. */
    fun showWatches(geoJson: String) {
        watches = geoJson
        val s = liveStyle ?: return
        catchReported("map.overlay.watches") { AlertLayers.show(s, geoJson) }
    }

    /** The numbers of the massifs below the risk layer's pixel zoom (P41.1.7.4.2), as GeoJSON points. */
    fun showRiskLabels(geoJson: String) {
        riskLabels = geoJson
        val s = liveStyle ?: return
        catchReported("map.overlay.risk_labels") { RiskLabelLayers.show(s, geoJson) }
    }

    /**
     * The provisional markers of a received position (P41.10), as [ReceivedLayers.geoJson]; [strong] draws the numbered
     * ones in the darker teal of the light theme (q-contraste-turquoise, B).
     */
    fun showReceived(
        geoJson: String,
        strong: Boolean = receivedStrong,
    ) {
        received = geoJson
        receivedStrong = strong
        val s = liveStyle ?: return
        catchReported("map.overlay.received") { ReceivedLayers.show(s, geoJson, strong) }
    }

    /** The antennas of the « Réseau mobile » layer, as GeoJSON (P41.12.5); applied as soon as the style exists. */
    fun showAntennas(geoJson: String) {
        antennas = geoJson
        val s = liveStyle ?: return
        catchReported("map.overlay.antennas") { AntennaLayers.show(s, geoJson) }
    }

    /** The coordinate grid as GeoJSON lines, and its names as points; applied as soon as the style exists. */
    fun showGrid(
        geoJson: String,
        labelsGeoJson: String,
    ) {
        grid = geoJson to labelsGeoJson
        val s = liveStyle ?: return
        catchReported("map.overlay.grid") { GridLayers.show(s, geoJson, labelsGeoJson) }
    }

    /** Position under a screen point (pixels in the map view), or `null` before the map is ready. */
    fun screenToLatLon(
        x: Float,
        y: Float,
    ): TrackPoint? {
        val p = map?.projection?.fromScreenLocation(android.graphics.PointF(x, y)) ?: return null
        return TrackPoint(p.latitude, p.longitude)
    }

    /**
     * The ground under the part of the screen from [left], [top] to [right], [bottom] (pixels in the map view), as the
     * rectangle that holds its four corners; `null` before the map is ready.
     */
    fun screenArea(
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
    ): ZoneShape.Rectangle? {
        val corners =
            listOf(left to top, right to top, right to bottom, left to bottom).map { (x, y) ->
                screenToLatLon(x.toFloat(), y.toFloat()) ?: return null
            }
        return ZoneShape.Rectangle(
            corners.minOf { it.lon },
            corners.minOf { it.lat },
            corners.maxOf { it.lon },
            corners.maxOf { it.lat },
        )
    }

    /** Screen position (pixels in the map view) of a point on the ground, or `null` before the map is ready. */
    fun latLonToScreen(
        lat: Double,
        lon: Double,
    ): Offset? {
        val p = map?.projection?.toScreenLocation(LatLng(lat, lon)) ?: return null
        return Offset(p.x, p.y)
    }

    /** Ground meters under [dp] density-independent pixels at the centre of the map. */
    fun metersFor(dp: Float): Double = ScaleBar.metersPerDp(liveCamera.lat, liveCamera.zoom) * dp

    /** Frames a box, or flies to its centre when it is as small as a point. */
    fun fitBounds(
        south: Double,
        west: Double,
        north: Double,
        east: Double,
    ) {
        val m = map ?: return
        if (north - south < MIN_FIT_SPAN && east - west < MIN_FIT_SPAN) {
            m.animateCamera(
                CameraUpdateFactory.newLatLngZoom(LatLng((south + north) / 2, (west + east) / 2), POINT_ZOOM),
            )
            return
        }
        val bounds = LatLngBounds.Builder().include(LatLng(south, west)).include(LatLng(north, east)).build()
        val padding = (FIT_PADDING_DP * appContext.resources.displayMetrics.density).toInt()
        m.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
    }

    /**
     * Frames a box between [top] and [bottom] pixels of the view (the boxes above, a sheet below), without leaving a
     * padding on the camera: the zoom that fits the box in that room, then the camera target moved so that the box sits
     * in its middle (received positions, a4-4a). The camera keeps its bearing. A camera that follows the position stops
     * following it, as after a drag but without the relock: the map stays on the box (« centrée sur le point »,
     * docs/specs/sans-reseau.md § 2.3), the position button follows again.
     */
    fun fitBoundsBetween(
        south: Double,
        west: Double,
        north: Double,
        east: Double,
        top: Int,
        bottom: Int,
        chromeTop: Int = top,
        boxesRight: Int = 0,
    ) {
        stopFollowingForFrame()
        val m = map ?: return
        val view = mapView ?: return
        if (view.width <= 0 || view.height <= 0) return
        val density = appContext.resources.displayMetrics.density.toDouble()
        val width = view.width / density
        val height = view.height / density
        // The band left between the boxes and the sheet, its padding shrunk when it is narrow (the card « Ouvrir par
        // défaut » over the sheet leaves about 100 dp): the box keeps a street zoom there, never the whole world.
        val band = MapShift.band(height, top / density, bottom / density, FIT_PADDING_DP.toDouble())
        val zoom =
            MapShift.fitZoom(
                south,
                west,
                north,
                east,
                width - 2 * FIT_PADDING_DP,
                height - band.topDp - band.bottomDp - 2 * band.padDp,
                m.maxZoomLevel,
            )
        // Where the box goes: never under the boxes nor the bars, right of the boxes when the band is too narrow.
        val (x, y) =
            MapShift.spot(
                width,
                height,
                top / density,
                bottom / density,
                chromeTop / density,
                boxesRight / density,
            )
        val bearing = m.cameraPosition.bearing
        val target =
            MapShift.offset(
                (south + north) / 2,
                (west + east) / 2,
                zoom,
                x - width / 2,
                y - height / 2,
                bearing,
            )
        m.animateCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder().target(
                    LatLng(target.first, target.second),
                ).zoom(zoom).bearing(bearing).build(),
            ),
        )
    }

    /**
     * A received position is framed (dd4a05f, rapport § 32): the camera stops following the position, as after a drag but
     * without the relock, so that the next fix does not take the map back to the user; the position button follows again.
     */
    private fun stopFollowingForFrame() {
        if (!locationOn || locationMode == LocationMode.FREE) return
        followMode = locationMode
        relockHandler.removeCallbacks(relock)
        relockArmed = false
        map?.locationComponent?.cameraMode = CameraMode.NONE
        locationMode = LocationMode.FREE
    }

    /** Tests: the position shown and followed in [mode], as after the position button, without a map. */
    @VisibleForTesting
    internal fun assumeFollowing(mode: LocationMode) {
        locationOn = true
        locationMode = mode
    }

    /**
     * Frames a box in the part of the map left between [top] and [bottom] pixels of the view (the boxes above, a panel
     * below): the band of « Télécharger autour » over « Enregistrer une zone » (P30.2).
     */
    fun fitBoundsInside(
        south: Double,
        west: Double,
        north: Double,
        east: Double,
        top: Int,
        bottom: Int,
    ) {
        val m = map ?: return
        val bounds = LatLngBounds.Builder().include(LatLng(south, west)).include(LatLng(north, east)).build()
        val padding = (FIT_PADDING_DP * appContext.resources.displayMetrics.density).toInt()
        m.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding, top + padding, padding, bottom + padding))
    }

    private fun installTracks(
        m: MapLibreMap,
        s: Style,
    ) {
        // Below the tracks and the points: the numbers belong to the risk layer.
        catchReported("map.install.risk_labels") {
            RiskLabelLayers.install(s, appContext.resources.displayMetrics.density)
        }
        riskLabels?.let { RiskLabelLayers.show(s, it) }
        catchReported("map.install.tracks") { TrackOverlay.install(s) }
        TrackOverlay.applyStyle(s, placemarks)
        if (redNight) {
            catchReported("map.install.red") {
                StyleApplier.setBackground(s, RedNight.MAP_BACKGROUND)
                TrackOverlay.applyRed(s)
            }
        }
        catchReported("map.install.edit") { EditLayers.install(s) }
        catchReported("map.install.target") { NavLayers.install(s) }
        catchReported("map.install.share") { ShareLayers.install(s) }
        ShareLayers.showLabels(s, placemarks.labels)
        catchReported("map.install.sketches") { SketchLayers.install(s) }
        sketches?.let { SketchLayers.show(s, it) }
        catchReported("map.install.measure") { MeasureLayers.install(s) }
        catchReported("map.install.grid") { GridLayers.install(s) }
        catchReported("map.install.watches") { AlertLayers.install(s) }
        catchReported("map.install.antennas") { AntennaLayers.install(s) }
        catchReported("map.install.received") { ReceivedLayers.install(s) }
        catchReported("map.install.photos") { PhotoConeLayers.install(s) }
        photoTool?.let(::showPhotoTool)
        showPhotoCones(photoCones.first, photoCones.second)
        showPhotoBadges(photoBadges)
        tracks?.let(::showTracks)
        showCursor(cursor)
        edit?.let { drawEdit(s, it, keepLine = false) }
        nav?.let { showTarget(it.from, it.target, it.way, it.pale) }
        share?.let(::showShare)
        measure?.let { showMeasure(it.first, it.second, it.third) }
        grid?.let { showGrid(it.first, it.second) }
        GridLayers.setDashed(s, gridDashed)
        TrailLayers.install(s)
        TrailLayers.show(s, trail)
        watches?.let(::showWatches)
        received?.let { showReceived(it) }
        antennas?.let(::showAntennas)
        m.addOnMapClickListener { point ->
            val drawing = onDrawTap
            if (drawing != null) {
                drawing(point.latitude, point.longitude)
                return@addOnMapClickListener true
            }
            memberAt(m, point)?.let {
                onMemberTap(it)
                return@addOnMapClickListener true
            }
            val ref = itemAt(m, point)
            // Before onItemTap, which closes the sheet of an item: the callee can tell a tap that only closes it.
            if (ref == null) onEmptyTap(point.latitude, point.longitude)
            onItemTap(ref)
            if (ref != null) return@addOnMapClickListener true
            antennaAt(m, point)?.let {
                onAntennaTap(it)
                return@addOnMapClickListener true
            }
            onDataTap(point.latitude, point.longitude)
            false
        }
        m.addOnMapLongClickListener { point ->
            onLongPress(point.latitude, point.longitude)
            true
        }
    }

    /** The member whose disc is under [point], if any. */
    private fun memberAt(
        m: MapLibreMap,
        point: LatLng,
    ): Long? {
        val screen = m.projection.toScreenLocation(point)
        val reach = TAP_REACH_DP * appContext.resources.displayMetrics.density
        val box = RectF(screen.x - reach, screen.y - reach, screen.x + reach, screen.y + reach)
        return m
            .queryRenderedFeatures(box, ShareLayers.MEMBERS_LAYER)
            .firstOrNull()
            ?.getStringProperty("mid")
            ?.toLongOrNull()
    }

    /**
     * A tap on the centre point, [dx], [dy] px from the middle of the map: the member or the item drawn under the
     * finger opens as a tap on the map would open it. Returns false when there is none (the point opens its menu).
     */
    fun tapNearCentre(
        dx: Float,
        dy: Float,
    ): Boolean {
        val m = map ?: return false
        if (onDrawTap != null) return false
        val camera = liveCamera
        val centre = m.projection.toScreenLocation(LatLng(camera.lat, camera.lon))
        val point = m.projection.fromScreenLocation(android.graphics.PointF(centre.x + dx, centre.y + dy))
        memberAt(m, point)?.let {
            onMemberTap(it)
            return true
        }
        val ref = itemAt(m, point) ?: return false
        onItemTap(ref)
        return true
    }

    /** The item drawn under [point] (a finger is about 20 dp wide), points before lines. */
    private fun itemAt(
        m: MapLibreMap,
        point: LatLng,
    ): ItemRef? {
        val screen = m.projection.toScreenLocation(point)
        val reach = TAP_REACH_DP * appContext.resources.displayMetrics.density
        val box = RectF(screen.x - reach, screen.y - reach, screen.x + reach, screen.y + reach)
        for (layer in TrackOverlay.TAPPABLE) {
            val id = m.queryRenderedFeatures(box, layer).firstOrNull()?.getNumberProperty("id")?.toLong() ?: continue
            TrackOverlay.refOf(layer, id)?.let { return it }
        }
        return null
    }

    private fun antennaAt(
        m: MapLibreMap,
        point: LatLng,
    ): Long? {
        val screen = m.projection.toScreenLocation(point)
        val reach = TAP_REACH_DP * appContext.resources.displayMetrics.density
        val box = RectF(screen.x - reach, screen.y - reach, screen.x + reach, screen.y + reach)
        return m.queryRenderedFeatures(box, AntennaLayers.LAYER).firstOrNull()?.getNumberProperty("id")?.toLong()
    }

    /** The area currently on screen, or `null` before the map is ready. */
    fun visibleArea(): ZoneShape.Rectangle? {
        val b = map?.projection?.visibleRegion?.latLngBounds ?: return null
        return ZoneShape.Rectangle(b.getLonWest(), b.getLatSouth(), b.getLonEast(), b.getLatNorth())
    }

    /** Shows the stored coverage of the maps of [spans] over the map, or hides it when empty. */
    fun showCoverage(spans: List<CoverageSpan>) {
        coverage = spans
        val s = liveStyle ?: return
        catchReported("map.overlay.coverage") {
            StyleApplier.setCoverage(s, spans, findSource, mapping, System.currentTimeMillis())
        }
    }

    /** The layers of the « Soleil et vue » tool (P41.4.5): computed tiles, night and marks. */
    fun showRelief(overlay: ReliefOverlay) {
        relief = overlay
        val s = liveStyle ?: return
        catchReported("map.overlay.relief") {
            ReliefLayers.show(s, overlay, reliefShown, mapping, shadowSwap)
            reliefShown = overlay
        }
    }

    private fun revealShadow() {
        shadowFrameSeen = false
        val s = liveStyle ?: return
        catchReported("map.overlay.relief_shadow") { ReliefLayers.idle(s, mapping, shadowSwap) }
    }

    /** Testing tools only (`ReliefMarksCheck`): the camera on [lat], [lon] at [zoom] at once, no animation to stop. */
    fun centreNow(
        lat: Double,
        lon: Double,
        zoom: Double,
    ) {
        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(lat, lon), zoom))
    }

    /**
     * Testing tools only (`ReliefMarksCheck`): the layers of the style, bottom to top, and for each layer of « Soleil et
     * vue » its visibility and the features MapLibre has drawn on screen, and where ([lat], [lon]) is on screen.
     */
    fun reliefReport(
        lat: Double,
        lon: Double,
    ): List<String> {
        val m = map ?: return listOf("no map")
        val s = style ?: return listOf("no style")
        val out = ArrayList<String>()
        out += "camera " + m.cameraPosition.target + " zoom " + m.cameraPosition.zoom
        out += "layers " + s.layers.joinToString(" ") { it.id }
        out +=
            "images " +
            listOf(
                ReliefLayers.PIN_IMAGE,
                ReliefLayers.EYE_IMAGE,
                ReliefLayers.A_IMAGE,
                ReliefLayers.B_IMAGE,
                ReliefLayers.OBSTACLE_IMAGE,
            ).joinToString(" ") {
                "$it=" + (s.getImage(it)?.let { b -> "${b.width}x${b.height}" } ?: "none")
            }
        out += "marks " + (relief.marksGeoJson?.take(MARKS_SHOWN) ?: "null")
        val screen = RectF(0f, 0f, m.width, m.height)
        for (layer in s.layers.filter { it.id.startsWith("tm-relief") }) {
            val drawn = m.queryRenderedFeatures(screen, layer.id).size
            out += "layer ${layer.id} visibility=${layer.visibility.value} drawn=$drawn"
        }
        out += "point on screen " + m.projection.toScreenLocation(LatLng(lat, lon)) + " of " + m.width + "x" + m.height
        return out
    }

    /** The waypoint drawn under the centre point, where a touch would open it (spec § 1), or `null`. */
    fun waypointAtCentre(): Long? {
        val m = map ?: return null
        val camera = liveCamera
        return itemAt(m, LatLng(camera.lat, camera.lon))?.takeIf { it.kind == ItemKind.WAYPOINT }?.id
    }

    fun moveTo(camera: CameraState) {
        map?.moveCamera(CameraUpdateFactory.newCameraPosition(position(camera)))
    }

    /** Moves the camera to [lat], [lon], at [zoom] when given, turned to [bearing] when given. */
    fun flyTo(
        lat: Double,
        lon: Double,
        zoom: Double? = null,
        bearing: Double? = null,
    ) {
        val m = map ?: return
        val target = LatLng(lat, lon)
        m.animateCamera(
            when {
                bearing != null -> {
                    CameraUpdateFactory.newCameraPosition(
                        CameraPosition
                            .Builder()
                            .target(target)
                            .zoom(zoom ?: m.cameraPosition.zoom)
                            .bearing(bearing)
                            .build(),
                    )
                }

                zoom == null -> {
                    CameraUpdateFactory.newLatLng(target)
                }

                else -> {
                    CameraUpdateFactory.newLatLngZoom(target, zoom)
                }
            },
        )
    }

    /**
     * Puts the centre of the map (camera target, centre point) in the middle of what a tool panel leaves visible:
     * [top] px under the top of the map, [bottom] px above its bottom (`docs/previews/p19-reticule.html`). The point
     * under the centre stays under it: the map slides with it. Both 0 bring it back to the middle of the screen. Before
     * the style is loaded, kept for the camera the map opens on ([attach]).
     */
    fun setCentreInsets(
        top: Int,
        bottom: Int,
    ) {
        centreInsets = top to bottom
        if (!isReady) return
        val m = map ?: return
        val padding = m.cameraPosition.padding
        if (padding != null && padding[1] == top.toDouble() && padding[3] == bottom.toDouble()) return
        m.animateCamera(
            CameraUpdateFactory.paddingTo(0.0, top.toDouble(), 0.0, bottom.toDouble()),
            CENTRE_SHIFT_MILLIS,
        )
    }

    /**
     * Slides the map, at the same zoom, so that the waypoint at [lat], [lon] and the cones drawn for it show in the band
     * from [top] to [bottom] px of the view, [width] px wide (`docs/specs/waypoint-photos.md` § 7, P41.14.4): the box
     * of the waypoint and of its cones is centred there, or the waypoint alone when the box does not fit.
     */
    fun slideToShow(
        lat: Double,
        lon: Double,
        top: Int,
        bottom: Int,
        width: Int,
    ) {
        val m = map ?: return
        val density = appContext.resources.displayMetrics.density.toDouble()
        val now = m.projection.toScreenLocation(LatLng(lat, lon))
        val (cones, minZoom) = photoCones
        val shown = cones.takeIf { m.cameraPosition.zoom >= minZoom }.orEmpty()
        val discs =
            shown.map { cone ->
                val at = m.projection.toScreenLocation(LatLng(cone.originLat, cone.originLon))
                ScreenDisc(at.x.toDouble(), at.y.toDouble(), PhotoConeLayers.CONE_LENGTH_DP * density)
            }
        val anchor = ScreenDisc(now.x.toDouble(), now.y.toDouble(), WAYPOINT_ROOM_DP * density)
        val (x, y) = SlideFrame.target(anchor, discs, top.toDouble(), bottom.toDouble(), width.toDouble())
        val camera = m.cameraPosition.target ?: return
        val centre = m.projection.toScreenLocation(camera)
        val target =
            m.projection.fromScreenLocation(
                android.graphics.PointF(centre.x + now.x - x.toFloat(), centre.y + now.y - y.toFloat()),
            )
        m.animateCamera(CameraUpdateFactory.newLatLng(target), SLIDE_MILLIS)
    }

    /** One zoom level in or out, from the + and − buttons. */
    fun zoomBy(levels: Double) {
        map?.animateCamera(CameraUpdateFactory.zoomBy(levels))
    }

    /** Stops or restores every gesture on the map (the main menu's « Verrouiller l'écran »). */
    fun setGesturesEnabled(enabled: Boolean) {
        gesturesLocked = !enabled
        applyGestures()
    }

    /** « Style des grilles »: dashed or solid lines. */
    fun setGridDashed(dashed: Boolean) {
        gridDashed = dashed
        liveStyle?.let { GridLayers.setDashed(it, dashed) }
    }

    /** Brings the placemarks in line with the « Placemarks » settings, the target included. */
    fun applyPlacemarks(settings: PlacemarkSettings) {
        placemarks = settings
        liveStyle?.let {
            TrackOverlay.applyStyle(it, settings)
            ShareLayers.showLabels(it, settings.labels)
        }
        nav?.let { showTarget(it.from, it.target, it.way, it.pale) }
        showPhotoBadges(photoBadges)
    }

    /** Brings the gestures in line with the « Map canvas settings » (pinch zoom, manual rotation, perspective). */
    fun applyCanvas(settings: MapCanvasSettings) {
        canvas = settings
        applyGestures()
    }

    private fun applyGestures() {
        val ui = map?.uiSettings ?: return
        ui.setAllGesturesEnabled(!gesturesLocked)
        if (!gesturesLocked) {
            ui.isZoomGesturesEnabled = canvas.pinchZoom
            ui.isRotateGesturesEnabled = canvas.manualRotation
            ui.isTiltGesturesEnabled = canvas.perspective
        }
    }

    /** Turns the map so that the reference north ([offsetDegrees] from true north, « Nord de référence ») is up. */
    fun resetNorth(offsetDegrees: Double = 0.0) {
        map?.animateCamera(CameraUpdateFactory.bearingTo(offsetDegrees))
    }

    /** Switches the position behaviour; the caller must hold the location permission. */
    @SuppressLint("MissingPermission")
    fun applyLocationMode(mode: LocationMode) {
        val m = map ?: return
        val s = liveStyle ?: return
        val component = m.locationComponent
        if (!locationActivated) {
            val request =
                LocationEngineRequest
                    .Builder(LOCATION_INTERVAL_MS)
                    .setFastestInterval(LOCATION_FASTEST_INTERVAL_MS)
                    .setPriority(LocationEngineRequest.PRIORITY_HIGH_ACCURACY)
                    .build()
            component.activateLocationComponent(
                LocationComponentActivationOptions
                    .builder(appContext, s)
                    .useDefaultLocationEngine(true)
                    .locationEngineRequest(request)
                    .build(),
            )
            component.addOnCameraTrackingChangedListener(
                object : OnCameraTrackingChangedListener {
                    override fun onCameraTrackingDismissed() {
                        // The user dragged the map: stop following, and come back to the mode if the auto relock is on.
                        if (locationMode != LocationMode.FREE) {
                            followMode = locationMode
                            relockArmed = true
                        }
                        locationMode = LocationMode.FREE
                    }

                    override fun onCameraTrackingChanged(currentMode: Int) = Unit
                },
            )
            locationActivated = true
        }
        component.isLocationComponentEnabled = true
        component.cameraMode =
            when (mode) {
                LocationMode.FREE -> CameraMode.NONE
                LocationMode.FOLLOW -> CameraMode.TRACKING
                LocationMode.FOLLOW_COMPASS -> CameraMode.TRACKING_COMPASS
            }
        component.renderMode = puckMode()
        if (mode == LocationMode.FREE) relockArmed = false
        locationMode = mode
        locationOn = true
    }

    /**
     * The last fix of the marker while the real-time position is on, with its accuracy and its age: the place of a photo
     * taken now when the photo does not say it (P41.14.3).
     */
    @SuppressLint("MissingPermission")
    fun lastFix(): android.location.Location? {
        if (!locationOn || !locationActivated) return null
        return map?.locationComponent?.lastKnownLocation
    }

    /** The last position of the marker while the real-time position is on, or null. */
    @SuppressLint("MissingPermission")
    fun lastPosition(): Pair<Double, Double>? {
        if (!locationOn || !locationActivated) return null
        return map?.locationComponent?.lastKnownLocation?.let { it.latitude to it.longitude }
    }

    /** The last fix of the marker while the real-time position is on (accuracy, time), or null (P41.9.3). */
    @SuppressLint("MissingPermission")
    fun lastLocation(): android.location.Location? {
        if (!locationOn || !locationActivated) return null
        return map?.locationComponent?.lastKnownLocation
    }

    /**
     * Turns the position off (« Position en temps réel », P11.9): the marker stops and the camera no longer follows it.
     * The track recorder and the sharing have their own location and carry on. An explorer mode that was on ends too:
     * the map goes back flat and north up ([northDegrees] from true north, the reference north).
     */
    @SuppressLint("MissingPermission")
    fun disableLocation(northDegrees: Double) {
        val m = map ?: return
        if (!locationOn) return
        val wasExplorer = locationMode == LocationMode.FOLLOW_COMPASS
        relockHandler.removeCallbacks(relock)
        relockArmed = false
        m.locationComponent.isLocationComponentEnabled = false
        locationMode = LocationMode.FREE
        locationOn = false
        if (wasExplorer) m.animateCamera(flatNorth(northDegrees))
    }

    /**
     * The explorer mode (P11.9), as the two-finger tilt starts it: the camera follows the position, turns with the
     * heading and is tilted into perspective. The caller holds the location permission, as for [applyLocationMode].
     */
    fun enterExplorer() {
        applyLocationMode(LocationMode.FOLLOW_COMPASS)
        map?.animateCamera(CameraUpdateFactory.tiltTo(EXPLORER_VIEW_TILT_DEGREES))
    }

    /** Leaves the explorer mode: the camera keeps following the position, but flat and north up. */
    fun leaveExplorer(northDegrees: Double) {
        applyLocationMode(LocationMode.FOLLOW)
        map?.animateCamera(flatNorth(northDegrees))
    }

    /**
     * « La carte suit » of the positioning panel (R4, P14.10): [mode], tilted into perspective when [explorer]. Leaving
     * the perspective lays the map flat; it also goes back north up, but for the compass, which turns it anyway.
     */
    fun applyFollow(
        mode: LocationMode,
        explorer: Boolean,
        northDegrees: Double,
    ) {
        if (explorer) {
            enterExplorer()
            return
        }
        applyLocationMode(mode)
        if (tilted) {
            map?.animateCamera(
                if (mode == LocationMode.FOLLOW_COMPASS) CameraUpdateFactory.tiltTo(0.0) else flatNorth(northDegrees),
            )
        }
    }

    private fun flatNorth(northDegrees: Double): CameraUpdate =
        CameraUpdateFactory.newCameraPosition(CameraPosition.Builder().tilt(0.0).bearing(northDegrees).build())

    /**
     * The look of the position marker (P11.8): the compass cone when the heading is drawn as a cone, else the course
     * arrow when the GNSS course is shown, else a plain dot.
     */
    private fun puckMode(): Int =
        when {
            headingDisplay == HeadingDisplay.ARROW || headingDisplay == HeadingDisplay.BOTH -> RenderMode.COMPASS
            positioning.course == CourseDisplay.ARROW -> RenderMode.GPS
            else -> RenderMode.NORMAL
        }

    /** Brings the position marker, the camera after a pause and the trail in line with the settings (P11.8). */
    fun applyPositioning(
        settings: PositionSettings,
        heading: HeadingDisplay,
    ) {
        positioning = settings
        headingDisplay = heading
        if (!settings.autoRelock) relockHandler.removeCallbacks(relock)
        if (locationOn) applyLocationMode(locationMode)
    }

    /** The last positions of the device, oldest first, as latitude and longitude pairs. */
    fun showTrail(points: List<Pair<Double, Double>>) {
        trail = points
        liveStyle?.let { TrailLayers.show(it, points) }
    }

    private fun readCamera(m: MapLibreMap): CameraState {
        val p = m.cameraPosition
        val target = p.target ?: return liveCamera
        return CameraState(target.latitude, target.longitude, p.zoom, p.bearing)
    }

    private fun position(camera: CameraState) =
        CameraPosition
            .Builder()
            .target(LatLng(camera.lat, camera.lon))
            .zoom(camera.zoom)
            .bearing(camera.bearing)
            .build()

    private companion object {
        const val MARKS_SHOWN = 300

        const val MAX_CAMERA_ZOOM = 22.0
        const val MIN_FIT_SPAN = 1e-4
        const val POINT_ZOOM = 15.0
        const val FIT_PADDING_DP = 48
        const val TAP_REACH_DP = 20
        const val LOCATION_INTERVAL_MS = 1000L
        const val LOCATION_FASTEST_INTERVAL_MS = 500L

        /** Pitch from which the map is in perspective, and the explorer mode starts (P11.8). */
        const val EXPLORER_TILT_DEGREES = 20.0

        /** Pitch of the explorer mode when the positioning panel starts it (P11.9); MapLibre allows up to 60. */
        const val EXPLORER_VIEW_TILT_DEGREES = 60.0

        /** Above this tilt the map counts as in perspective, for the choice shown in the positioning panel. */
        private const val TILTED_DEGREES = 1.0

        /** « Recentrage automatique »: the camera goes back to the position after this idle time (P11.8). */
        const val RELOCK_DELAY_MS = 10_000L
    }
}

/** The slide of the map when a tool panel opens or closes; the centre point moves as long. */
internal const val CENTRE_SHIFT_MILLIS = 300

/** The map controller shown, for the testing tools only (`BuildConfig.DEV_TOOLS`, `ReliefMarksCheck`). */
object MapControllerDev {
    @Volatile
    var current: WeakReference<MapController>? = null
}

// The short slide of the map under the sheet of a waypoint (P41.14.4).
private const val SLIDE_MILLIS = 250

// The room a waypoint icon takes around its point, for the slide above its sheet.
private const val WAYPOINT_ROOM_DP = 24.0
