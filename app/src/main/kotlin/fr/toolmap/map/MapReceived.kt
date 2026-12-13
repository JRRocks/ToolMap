package fr.toolmap.map

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.toolmap.R
import fr.toolmap.altitude.AltitudeController
import fr.toolmap.core.altitude.AltitudeSource
import fr.toolmap.data.altitude.AltitudeStatus
import fr.toolmap.navigate.NavigationViewModel
import fr.toolmap.received.OpenByDefault
import fr.toolmap.received.OpenByDefaultCard
import fr.toolmap.received.ReceivedOverlay
import fr.toolmap.received.ReceivedText
import fr.toolmap.received.ReceivedViewModel
import fr.toolmap.received.WaypointPrefillFromText
import fr.toolmap.smsshare.SharePositionViewModel
import fr.toolmap.smsshare.SharedFix
import fr.toolmap.tracks.TracksViewModel
import fr.toolmap.ui.LocalFormats
import kotlinx.coroutines.delay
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

/** While « Partager ma position » covers the map, the GPS is read every second for it (P41.9.3). */
@Composable
internal fun SharePositionFeed(
    covered: Boolean,
    sharePosition: SharePositionViewModel?,
    controller: MapController,
    altitude: AltitudeController,
) {
    LaunchedEffect(covered, sharePosition) {
        val share = sharePosition ?: return@LaunchedEffect
        while (covered) {
            share.update(sharedFix(controller, altitude.status.value), locationOff = !controller.locationOn)
            delay(SHARE_FIX_REFRESH_MS)
        }
    }
}

/** The provisional markers of a received text, and the map on them (P41.10.4); the one chosen in the list. */
@Composable
internal fun ReceivedMarkers(
    controller: MapController,
    receivedText: ReceivedText?,
) {
    LaunchedEffect(controller.isReady, receivedText?.serial) {
        if (!controller.isReady) return@LaunchedEffect
        val positions = receivedText?.found?.positions.orEmpty()
        controller.showReceived(ReceivedLayers.geoJson(positions))
        if (positions.isNotEmpty()) {
            controller.fitBounds(
                positions.minOf { it.lat },
                positions.minOf { it.lon },
                positions.maxOf { it.lat },
                positions.maxOf { it.lon },
            )
        }
    }
    LaunchedEffect(controller.isReady, receivedText?.serial, receivedText?.selected) {
        val text = receivedText ?: return@LaunchedEffect
        val p = text.selected?.let { text.found.positions.getOrNull(it) }
        if (controller.isReady && p != null && text.found.positions.size > 1) {
            controller.fitBounds(p.lat, p.lon, p.lat, p.lon)
        }
    }
}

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
