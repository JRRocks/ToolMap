package fr.toolmap.map

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.toolmap.R
import fr.toolmap.altitude.AltitudeController
import fr.toolmap.core.altitude.AltitudeSource
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.record.Fix
import fr.toolmap.data.altitude.AltitudeStatus
import fr.toolmap.navigate.NavigationViewModel
import fr.toolmap.received.OpenByDefault
import fr.toolmap.received.OpenByDefaultCard
import fr.toolmap.received.ReceivedOverlay
import fr.toolmap.received.ReceivedText
import fr.toolmap.received.ReceivedViewModel
import fr.toolmap.received.SheetTrace
import fr.toolmap.received.WaypointPrefillFromText
import fr.toolmap.record.AndroidLocationSource
import fr.toolmap.record.isGpsRefusal
import fr.toolmap.smsshare.SharePositionViewModel
import fr.toolmap.smsshare.SharedFix
import fr.toolmap.tracks.TracksViewModel
import fr.toolmap.ui.LocalFormats
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/*
 * What the map does for the positions that come and go without the network (P41.9, P41.10): kept out of MapScreen, whose
 * single method is at the size limit of the JVM.
 */

/** The position of the GPS as « Partager ma position » shows it, or `null` while the real-time position is off. */
internal fun sharedFix(
    controller: MapController,
    status: AltitudeStatus,
): SharedFix? =
    controller.lastLocation()?.let { l ->
        val altitude = status.altitude
        SharedFix(
            lat = l.latitude,
            lon = l.longitude,
            accuracyMeters = l.accuracy.toDouble().takeIf { l.hasAccuracy() },
            altitudeMeters = altitude?.meters ?: l.altitude.takeIf { l.hasAltitude() },
            altitudeFromBarometer = altitude?.source == AltitudeSource.BAROMETER,
            timeMillis = l.time,
        )
    }

/**
 * While « Partager ma position » covers the map, its position is read every second (P41.9.3). The map is stopped
 * behind a full screen, and its position with it: the screen has a GPS of its own while the position is on. The
 * position counts as off when the location of the phone is (« GPS coupé : « Activer la position » », spec § 3.1).
 */
@Composable
internal fun SharePositionFeed(
    covered: Boolean,
    sharePosition: SharePositionViewModel?,
    controller: MapController,
    altitude: AltitudeController,
) {
    val context = LocalContext.current
    var own by remember { mutableStateOf<SharedFix?>(null) }
    LaunchedEffect(covered, sharePosition, controller.locationOn) {
        own = null
        if (sharePosition == null || !covered || !controller.locationOn) return@LaunchedEffect
        AndroidLocationSource(context)
            .fixes(SHARE_FIX_REFRESH_MS, 0f)
            .catch { e -> if (e.isGpsRefusal()) Problems.expected("sms.share.gps", e) else throw e }
            .collect { f -> own = sharedFix(f, altitude.status.value) }
    }
    LaunchedEffect(covered, sharePosition) {
        val share = sharePosition ?: return@LaunchedEffect
        while (covered) {
            val off = !controller.locationOn || !deviceLocationOn(context)
            share.update(own ?: sharedFix(controller, altitude.status.value), locationOff = off)
            delay(SHARE_FIX_REFRESH_MS)
        }
    }
}

private fun sharedFix(
    f: Fix,
    status: AltitudeStatus,
): SharedFix {
    val altitude = status.altitude
    return SharedFix(
        lat = f.lat,
        lon = f.lon,
        accuracyMeters = f.accuracyMeters,
        altitudeMeters = altitude?.meters ?: f.ele,
        altitudeFromBarometer = altitude?.source == AltitudeSource.BAROMETER,
        timeMillis = f.timeMillis,
    )
}

/** Whether the location of the phone is on (true when the phone cannot say). */
internal fun deviceLocationOn(context: Context): Boolean =
    context.getSystemService(LocationManager::class.java)?.let { LocationManagerCompat.isLocationEnabled(it) } ?: true

/** The location settings of the phone, where its location is turned back on. */
internal fun openLocationSettings(context: Context) {
    catchExpected("sms.share.location.settings", ActivityNotFoundException::class) {
        context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
    }
}

/**
 * The provisional markers of a received text, and the map on them (P41.10.4), framed above the open sheet once it is
 * measured: all of them for the list (`img/a4-4a.png`), the one whose sheet is open otherwise (`img/a4-3a.png`).
 */
@Composable
internal fun ReceivedMarkers(
    controller: MapController,
    receivedText: ReceivedText?,
    /** Pixels of the map under the boxes of its top. */
    top: Int = 0,
    /** Pixels of the map under the bars of its top, the boxes left out. */
    chromeTop: Int = top,
    /** Pixels from the left of the map to the right of the boxes: a narrow band puts the position right of them. */
    boxesRight: Int = 0,
) {
    LaunchedEffect(controller.isReady) { if (controller.isReady) SheetTrace.log("map.ready") }
    // By day the numbered markers take the darker teal of the list (q-contraste-turquoise, B); by night they stay.
    val strong = MaterialTheme.colorScheme.surface.luminance() >= HALF_LUMINANCE
    LaunchedEffect(controller.isReady, receivedText?.serial, strong) {
        if (!controller.isReady) return@LaunchedEffect
        controller.showReceived(ReceivedLayers.geoJson(receivedText?.found?.positions.orEmpty()), strong)
    }
    FrameReceived(
        ready = controller.isReady,
        locationOn = controller.locationOn,
        receivedText = receivedText,
        room = ReceivedRoom(top, chromeTop, boxesRight),
        frame = { box, room, bottom ->
            controller.fitBoundsBetween(
                box.south,
                box.west,
                box.north,
                box.east,
                top = room.top,
                bottom = bottom,
                chromeTop = room.chromeTop,
                boxesRight = room.boxesRight,
            )
        },
    )
}

/** The box a received text frames, in degrees. */
internal data class FrameBox(
    val south: Double,
    val west: Double,
    val north: Double,
    val east: Double,
)

/**
 * Frames the positions of [receivedText] above its sheet, by [frame]: again when the sheet, the bottom of the boxes, or
 * the position of the phone changes. The bars and the right of the boxes are read when framing, not a reason to frame
 * again (the box of the coordinates widens as the map moves), except when they become known: at the first link, the
 * sheet can be measured before the boxes, whose right then counted 0 and put the position under them (essai of
 * 0.4.1214, C2-a).
 */
@Composable
internal fun FrameReceived(
    ready: Boolean,
    locationOn: Boolean,
    receivedText: ReceivedText?,
    room: ReceivedRoom,
    frame: (box: FrameBox, room: ReceivedRoom, bottom: Int) -> Unit,
) {
    val roomNow by rememberUpdatedState(room)
    // Framed again when the position comes on after it (the first launch): following it would have taken the camera.
    LaunchedEffect(
        ready,
        locationOn,
        receivedText?.serial,
        receivedText?.selected,
        receivedText?.sheetPx,
        room.top,
        room.chromeTop > 0,
        room.boxesRight > 0,
    ) {
        val text = receivedText ?: return@LaunchedEffect
        val positions = text.found.positions
        if (!ready || positions.isEmpty() || text.sheetPx <= 0) return@LaunchedEffect
        val p = text.selected?.let { positions.getOrNull(it) }
        val box =
            if (p != null) {
                FrameBox(
                    p.lat - POINT_HALF_SPAN,
                    p.lon - POINT_HALF_SPAN,
                    p.lat + POINT_HALF_SPAN,
                    p.lon + POINT_HALF_SPAN,
                )
            } else {
                FrameBox(
                    positions.minOf { it.lat },
                    positions.minOf { it.lon },
                    positions.maxOf { it.lat },
                    positions.maxOf { it.lon },
                )
            }
        frame(box, roomNow, text.sheetPx)
    }
}

/** The room of the map around a received position, in pixels: see [ReceivedMarkers]. */
internal data class ReceivedRoom(
    val top: Int,
    val chromeTop: Int,
    val boxesRight: Int,
)

/** Half the side of the box framed around one position, in degrees (≈ 250 m): about zoom 15, as before. */
private const val POINT_HALF_SPAN = 0.0025

/** The sheet, the list or « Aucune position » of a received text, and what their buttons do on the map (P41.10.5). */
@Composable
internal fun ReceivedHost(
    received: ReceivedViewModel,
    text: ReceivedText?,
    from: Pair<Double, Double>?,
    tracks: TracksViewModel,
    navigation: NavigationViewModel,
    snackbar: SnackbarHostState,
    onSave: (WaypointPrefillFromText) -> Unit,
    onSearchWords: (String) -> Unit,
) {
    text ?: return
    val context = LocalContext.current
    val resources = LocalResources.current
    val formats = LocalFormats.current
    val scope = rememberCoroutineScope()
    val copied = stringResource(R.string.point_copied)
    val chooserTitle = stringResource(R.string.point_open_title)
    val noApp = stringResource(R.string.point_open_none)
    // « Ouvrir par défaut » (question 24 B): once, over the sheet of a position that came through the page.
    var openByDefault by remember(text.serial) { mutableStateOf(OpenByDefault.offer(context, text.text)) }
    ReceivedOverlay(
        received = text,
        from = from,
        terrainElevation = tracks::terrainElevation,
        onSelect = received::select,
        onSheetHeight = received::sheetHeight,
        onGoTo = { target ->
            received.dismiss()
            navigation.askTarget(target)
        },
        onSave = onSave,
        onSaveAll = { waypoints ->
            received.dismiss()
            waypoints.forEach { tracks.saveWaypoint(null, it) }
            scope.launch {
                snackbar.showSnackbar(
                    resources.getQuantityString(R.plurals.received_saved_all, waypoints.size, waypoints.size),
                )
            }
        },
        onCopy = { p ->
            copyToClipboard(context, formats.position(p.lat, p.lon).text)
            scope.launch { snackbar.showSnackbar(copied) }
        },
        onOpenWith = { p -> openPoint(context, p.lat, p.lon, null, chooserTitle, noApp) },
        onOpenLink = { link ->
            received.dismiss()
            openLink(context, link)
        },
        onSearch = { words ->
            received.dismiss()
            onSearchWords(words)
        },
        onDismiss = received::dismiss,
        banner =
            if (openByDefault) {
                {
                    OpenByDefaultCard(
                        onLater = { openByDefault = false },
                        onSettings = {
                            openByDefault = false
                            OpenByDefault.openSettings(context)
                        },
                    )
                }
            } else {
                null
            },
    )
}

/** « Partager ma position » reads the GPS this often while it is open (P41.9.3). */
private const val SHARE_FIX_REFRESH_MS = 1_000L

private const val HALF_LUMINANCE = 0.5f
