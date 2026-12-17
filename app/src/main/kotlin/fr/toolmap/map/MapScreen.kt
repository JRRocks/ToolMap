package fr.toolmap.map

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import fr.toolmap.BuildConfig
import fr.toolmap.R
import fr.toolmap.about.HelpSection
import fr.toolmap.alert.AlertController
import fr.toolmap.alert.AlertUi
import fr.toolmap.alert.FollowHud
import fr.toolmap.alert.FollowUi
import fr.toolmap.alert.WatchDialog
import fr.toolmap.altitude.AltitudeController
import fr.toolmap.altitude.AltitudeDialog
import fr.toolmap.avalanche.AvalancheMapViewModel
import fr.toolmap.avalanche.BulletinBanner
import fr.toolmap.avalanche.BulletinSheet
import fr.toolmap.avalanche.RISK_DAY
import fr.toolmap.avalanche.RISK_TIME
import fr.toolmap.avalanche.putAwayBanner
import fr.toolmap.avalanche.riskLevelsText
import fr.toolmap.avalanche.showsLegendPill
import fr.toolmap.core.alert.AlertEvent
import fr.toolmap.core.alert.AlertGeoJson
import fr.toolmap.core.altitude.AltitudeSource
import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.avalanche.MassifLabels
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.core.datalayer.DataLayers
import fr.toolmap.core.datalayer.DataLegend
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.LegendKind
import fr.toolmap.core.datalayer.LegendSection
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.datalayer.QuietParams
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.geo.Bounds
import fr.toolmap.core.geo.GridFigureLine
import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.geo.LonLatZoom
import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.geo.Navigation
import fr.toolmap.core.geo.ScaleBar
import fr.toolmap.core.geo.ScreenGrid
import fr.toolmap.core.geo.ScreenGridPlan
import fr.toolmap.core.geo.ZoomMapping
import fr.toolmap.core.layers.AppliedLayer
import fr.toolmap.core.layers.CoverageSpans
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.layers.RiskTiles
import fr.toolmap.core.layers.StackToStyle
import fr.toolmap.core.network.AntennaSite
import fr.toolmap.core.network.AntennaSummary
import fr.toolmap.core.network.CoverageClass
import fr.toolmap.core.p2p.GroupItemKind
import fr.toolmap.core.p2p.MemberStatus
import fr.toolmap.core.p2p.PeerState
import fr.toolmap.core.p2p.ShareGeoJson
import fr.toolmap.core.print.CameraFit
import fr.toolmap.core.print.PrintViewport
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.quiet.QuietPractice
import fr.toolmap.core.quiet.QuietZone
import fr.toolmap.core.record.PositionTrail
import fr.toolmap.core.record.RecorderProfile
import fr.toolmap.core.record.RecorderState
import fr.toolmap.core.relief.Eye
import fr.toolmap.core.route.AvoidZone
import fr.toolmap.core.settings.BearingFormat
import fr.toolmap.core.settings.GridStyle
import fr.toolmap.core.settings.HeadingDisplay
import fr.toolmap.core.settings.LongPressAction
import fr.toolmap.core.settings.NorthReferenceMath
import fr.toolmap.core.settings.barometerOn
import fr.toolmap.core.settings.withBarometer
import fr.toolmap.core.sketch.Sketch
import fr.toolmap.core.sketch.SketchScale
import fr.toolmap.core.sketch.XY
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.sortie.ReturnLeft
import fr.toolmap.core.source.Credits
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.state.CameraState
import fr.toolmap.core.state.WorkState
import fr.toolmap.core.terrain.TerrainPoint
import fr.toolmap.core.track.NameDates
import fr.toolmap.core.track.TrackFormat
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.core.track.Waypoint
import fr.toolmap.core.track.WaypointNames
import fr.toolmap.core.tutorial.TutorialFlow
import fr.toolmap.core.tutorial.TutorialPanel
import fr.toolmap.core.weather.WeatherReading
import fr.toolmap.core.zone.CountryMap
import fr.toolmap.core.zone.CountryNames
import fr.toolmap.core.zone.ZoneKind
import fr.toolmap.crash.CrashReporter
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.data.tiles.TileOutcome
import fr.toolmap.data.tracks.ItemKind
import fr.toolmap.data.tracks.ItemRef
import fr.toolmap.data.tracks.SavedSketch
import fr.toolmap.data.tracks.TrackLibrary
import fr.toolmap.data.tracks.TrackSelection
import fr.toolmap.data.weather.WeatherStatus
import fr.toolmap.datalayers.AntennaSheet
import fr.toolmap.datalayers.ArcepDownloadNotice
import fr.toolmap.datalayers.LegendActions
import fr.toolmap.datalayers.LegendFacts
import fr.toolmap.datalayers.LegendPanel
import fr.toolmap.datalayers.NetworkFacts
import fr.toolmap.datalayers.NetworkSettingsPanel
import fr.toolmap.datalayers.NetworkWork
import fr.toolmap.datalayers.QuietSettingsPanel
import fr.toolmap.datalayers.QuietZoneFacts
import fr.toolmap.datalayers.QuietZoneSheet
import fr.toolmap.datalayers.antennaText
import fr.toolmap.datalayers.operatorName
import fr.toolmap.datalayers.rememberSunFacts
import fr.toolmap.datalayers.rememberSunQuery
import fr.toolmap.datalayers.simOperator
import fr.toolmap.download.ZoneEstimate
import fr.toolmap.download.formatBytes
import fr.toolmap.draw.DrawBar
import fr.toolmap.draw.DrawViewModel
import fr.toolmap.draw.FreehandLayer
import fr.toolmap.draw.RouteHooks
import fr.toolmap.draw.RouteNoticeSnackbar
import fr.toolmap.draw.RouteNoticeVisuals
import fr.toolmap.draw.RouteStatsCard
import fr.toolmap.draw.SegmentChooser
import fr.toolmap.draw.ZoneSizeHandle
import fr.toolmap.draw.installBRouter
import fr.toolmap.draw.openBRouter
import fr.toolmap.maps.DisplayConditionsPanel
import fr.toolmap.maps.HelpDialog
import fr.toolmap.maps.LayerZoneSheet
import fr.toolmap.maps.LocalToday
import fr.toolmap.maps.MapsIcons
import fr.toolmap.maps.MapsPage
import fr.toolmap.maps.MapsRootActions
import fr.toolmap.maps.MapsRootPanel
import fr.toolmap.maps.MapsViewModel
import fr.toolmap.maps.MinSlopeLine
import fr.toolmap.maps.PurgeAreaPanel
import fr.toolmap.maps.PurgeAreaUi
import fr.toolmap.maps.PurgeConfirmDialog
import fr.toolmap.maps.RiskSheetLine
import fr.toolmap.maps.RootView
import fr.toolmap.maps.SaveAreaOverlay
import fr.toolmap.maps.SaveAreaPanel
import fr.toolmap.maps.SaveAreaUi
import fr.toolmap.maps.SaveCorridorOverlay
import fr.toolmap.maps.SaveRefusal
import fr.toolmap.maps.SketchZones
import fr.toolmap.maps.SnowBulletin
import fr.toolmap.maps.ZoneFormOverlay
import fr.toolmap.maps.tilesText
import fr.toolmap.measure.MeasureBar
import fr.toolmap.measure.MeasureViewModel
import fr.toolmap.navigate.GoToStartSheet
import fr.toolmap.navigate.NavigationViewModel
import fr.toolmap.navigate.TargetHud
import fr.toolmap.navigate.TurnBand
import fr.toolmap.navigate.TurnChoices
import fr.toolmap.navigate.TurnaroundSheet
import fr.toolmap.navigate.TurnaroundTexts
import fr.toolmap.outing.EntrustDraft
import fr.toolmap.outing.EntrustSheet
import fr.toolmap.outing.MyOutingSheet
import fr.toolmap.outing.OutingController
import fr.toolmap.outing.outingLine
import fr.toolmap.perf.MapPerfLog
import fr.toolmap.photos.PhotoFix
import fr.toolmap.photos.PhotoHost
import fr.toolmap.photos.PhotoHostWindows
import fr.toolmap.photos.PhotoWaypoint
import fr.toolmap.photos.PhotosViewModel
import fr.toolmap.photos.SheetPhotos
import fr.toolmap.photos.rememberPhotoHost
import fr.toolmap.print.PrintActions
import fr.toolmap.print.PrintConfirmSheet
import fr.toolmap.print.PrintFrameActions
import fr.toolmap.print.PrintFrameBar
import fr.toolmap.print.PrintFrameOverlay
import fr.toolmap.print.PrintOutcome
import fr.toolmap.print.PrintOutcomeDialog
import fr.toolmap.print.PrintPagesOverlay
import fr.toolmap.print.PrintSetupPanel
import fr.toolmap.print.PrintSheetPage
import fr.toolmap.print.PrintStage
import fr.toolmap.print.PrintTrackActions
import fr.toolmap.print.PrintUi
import fr.toolmap.print.PrintViewModel
import fr.toolmap.print.pageCorners
import fr.toolmap.received.ReceivedOverlay
import fr.toolmap.received.ReceivedViewModel
import fr.toolmap.received.WaypointPrefillFromText
import fr.toolmap.record.LocalWalkPace
import fr.toolmap.record.RecordStartDialog
import fr.toolmap.record.RecordingChip
import fr.toolmap.record.RecordingRecoveryDialog
import fr.toolmap.record.RecordingUi
import fr.toolmap.record.RecordingViewModel
import fr.toolmap.record.SatelliteCount
import fr.toolmap.record.labelRes
import fr.toolmap.relief.ReliefOrigin
import fr.toolmap.relief.ReliefPanel
import fr.toolmap.relief.ReliefTab
import fr.toolmap.relief.ReliefViewModel
import fr.toolmap.share.MemberSheet
import fr.toolmap.share.ShareHud
import fr.toolmap.share.ShareUi
import fr.toolmap.share.ShareViewModel
import fr.toolmap.share.serverUp
import fr.toolmap.sketch.SketchLayers
import fr.toolmap.sketch.SketchMode
import fr.toolmap.sketch.SketchRow
import fr.toolmap.sketch.SketchSpacePanel
import fr.toolmap.sketch.SketchTool
import fr.toolmap.sketch.SketchViewModel
import fr.toolmap.smsshare.SharePositionViewModel
import fr.toolmap.smsshare.SharedFix
import fr.toolmap.sources.ImportDialog
import fr.toolmap.tracks.TappedItemSheet
import fr.toolmap.tracks.TrackSharing
import fr.toolmap.tracks.TracksViewModel
import fr.toolmap.tracks.rememberWaypointSharing
import fr.toolmap.tutorial.MapTutorial
import fr.toolmap.tutorial.rememberTutorialState
import fr.toolmap.ui.LocalAppSettings
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.rememberNotificationAsk
import fr.toolmap.ui.theme.AlertDialog
import fr.toolmap.ui.theme.DropdownMenu
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.update.UpdateBanner
import fr.toolmap.update.UpdateController
import fr.toolmap.update.UpdateHeldDialog
import fr.toolmap.update.UpdateHold
import fr.toolmap.update.UpdateInstalledBanner
import fr.toolmap.update.UpdateNotForPhoneDialog
import fr.toolmap.update.UpdatePermissionDialog
import fr.toolmap.update.UpdateProgressDialog
import fr.toolmap.update.UpdateRefusedDialog
import fr.toolmap.update.UpdateUnfitBanner
import fr.toolmap.update.UpdatesDialog
import fr.toolmap.update.updateMenuSubtitle
import fr.toolmap.waypoints.WaypointDialog
import fr.toolmap.weather.PressureAlertBanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.ln
import kotlin.math.roundToInt
import fr.toolmap.core.relief.AltitudeSource as EyeAltitude

/** The main screen: the map and its controls (position, compass, scale, layers, menu). */
@Composable
fun MapScreen(
    vm: MapViewModel,
    onOpenDiagnostics: () -> Unit,
    onOpenUpdateTexts: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenStorage: () -> Unit,
    /** The download form for a zone drawn on the map (the surface of the measure tool, F10). */
    onDownloadZone: (ZoneShape) -> Unit = {},
    maps: MapsViewModel,
    onOpenAvailable: () -> Unit,
    /** « Partager des favoris » (P25.2), with the favorite on the map ticked. */
    onShareFavorites: (applied: String?) -> Unit = {},
    tracks: TracksViewModel,
    /** The photos of the waypoints (P41.14.2): the strip of the sheet, the picker, the viewer. */
    photos: PhotosViewModel,
    onOpenTracks: () -> Unit,
    onOpenTrackDetail: (Long) -> Unit,
    /** « Importer un fichier… » of the tracks panel: the picker of track files (GPX, KML, GeoJSON). */
    onImportTracks: () -> Unit,
    draw: DrawViewModel,
    /** The sketches (P28): the « Croquis » space of the flag and the pen. */
    sketch: SketchViewModel,
    recording: RecordingViewModel,
    navigation: NavigationViewModel,
    print: PrintViewModel,
    share: ShareViewModel,
    onOpenShare: () -> Unit,
    measure: MeasureViewModel,
    /** « Soleil et vue » (P41.4.5): the sun, the shadow of the relief, the view and the line of sight. */
    relief: ReliefViewModel,
    onOpenSettings: () -> Unit,
    /** Réglages ▸ Avalanche: a setting that follows the bulletin turned on without a key (P41.1.8.3, spec § 5.3). */
    onOpenAvalancheSettings: () -> Unit,
    /** « Partager l'app » (P40.1): the page of the link and QR code of the newest release. */
    onOpenShareApp: () -> Unit,
    /** « Nouveautés », a full page (P41.18.6). */
    onOpenWhatsNew: () -> Unit,
    /** The help page, at the section of the panel whose « ? » was touched (`null`: the main menu, at the top). */
    onOpenAbout: (HelpSection?) -> Unit,
    /** Opens « Recherche », with the user's position when known. */
    onOpenSearch: (Pair<Double, Double>?) -> Unit,
    alerts: AlertController,
    altitude: AltitudeController,
    /** « Confier ma sortie » (P41.8.2). */
    outing: OutingController,
    /** The update of the app from GitHub (P31): banner, menu row, dialogs. */
    updates: UpdateController,
    /** The avalanche bulletins of the risk layer (P41.1.7): rounds and the `bra=` of its tiles. */
    avalanche: AvalancheMapViewModel,
    /** « Bulletin complet » of the bulletin sheet: its full page (P41.1.7.5.2). */
    onOpenFullBulletin: () -> Unit = {},
    /** A full screen is open over the map: it is kept alive and stopped, not rebuilt on return (PF1). */
    covered: Boolean = false,
    /** The weather barometer (P41.3.5): its history, for the « Pression » row of the positioning panel. */
    weather: StateFlow<WeatherStatus>? = null,
    /** The « Baromètre » screen, opened from that row. */
    onOpenBarometer: () -> Unit = {},
    /** A drop of the pressure found while ToolMap was on screen (P41.3.6): its banner, until « Compris ». */
    pressureAlert: StateFlow<AlertEvent.PressureDrop?>? = null,
    onDismissPressureAlert: () -> Unit = {},
    /** The position received from another app (P41.10): marker, sheet, list or « Aucune position ». */
    received: ReceivedViewModel? = null,
    /** « Chercher « mots » » of a text without position: « Recherche » with those words, nothing sent yet. */
    onSearchWords: (String) -> Unit = {},
    /** « Partager ma position » (P41.9.3): the position of the GPS given to its screen while it is open. */
    sharePosition: SharePositionViewModel? = null,
    onOpenSharePosition: () -> Unit = {},
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val state by vm.state.collectAsStateWithLifecycle()
    val updateUi by updates.ui.collectAsStateWithLifecycle()
    val pressureDrop = pressureAlert?.collectAsStateWithLifecycle()?.value
    val sources by vm.sources.collectAsStateWithLifecycle()
    val importPreview by vm.importPreview.collectAsStateWithLifecycle()
    val coverage by vm.coverage.collectAsStateWithLifecycle()
    val trackData by tracks.mapData.collectAsStateWithLifecycle()
    val trackCursor by tracks.cursor.collectAsStateWithLifecycle()
    val mapRequest by tracks.mapRequest.collectAsStateWithLifecycle()
    val tapped by tracks.tapped.collectAsStateWithLifecycle()
    val library by tracks.library.collectAsStateWithLifecycle()
    val tappedWaypointId = tapped?.takeIf { it.kind == ItemKind.WAYPOINT }?.id
    val tappedPhotos by remember(tappedWaypointId) {
        tappedWaypointId?.let { photos.photos(it) } ?: flowOf(emptyList())
    }.collectAsStateWithLifecycle(emptyList())
    LaunchedEffect(tappedWaypointId, tappedPhotos.isEmpty()) { photos.verify(tappedPhotos) }
    // The height of the sheet of the waypoint touched, for the slide of the map above it (P41.14.4).
    var tappedSheetHeight by remember(tappedWaypointId) { mutableIntStateOf(0) }
    val drawUi by draw.ui.collectAsStateWithLifecycle()
    val editOverlay by draw.overlay.collectAsStateWithLifecycle()
    val drawCursor by draw.cursor.collectAsStateWithLifecycle()
    val sketchUi by sketch.ui.collectAsStateWithLifecycle()
    val savedSketches by sketch.sketches.collectAsStateWithLifecycle()
    val recordingUi by recording.state.collectAsStateWithLifecycle()
    val navTarget by navigation.target.collectAsStateWithLifecycle()
    val navGuidance by navigation.guidance.collectAsStateWithLifecycle()
    val navPosition by navigation.position.collectAsStateWithLifecycle()
    val goToUi by navigation.ui.collectAsStateWithLifecycle()
    val turnUi by navigation.turn.collectAsStateWithLifecycle()
    val turnPreview by navigation.turnPreview.collectAsStateWithLifecycle()
    val returnTurn by navigation.returnTurn.collectAsStateWithLifecycle()
    val myOuting by outing.mine.collectAsStateWithLifecycle()
    var entrustDraft by remember { mutableStateOf<EntrustDraft?>(null) }
    var outingSheet by remember { mutableStateOf(false) }
    val outingScope = rememberCoroutineScope()
    val turnSheetRequested by navigation.turnSheetRequested.collectAsStateWithLifecycle()
    var turnSheet by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(turnSheetRequested) {
        if (turnSheetRequested) {
            turnSheet = true
            navigation.turnSheetShown()
        }
    }
    val alertUi by alerts.ui.collectAsStateWithLifecycle()
    val altitudeStatus by altitude.status.collectAsStateWithLifecycle()
    var showAltitude by remember { mutableStateOf(false) }
    var watchDraft by remember { mutableStateOf<ItemRef?>(null) }
    val printUi by print.ui.collectAsStateWithLifecycle()
    val shareUi by share.ui.collectAsStateWithLifecycle()
    val selectedMember by share.selected.collectAsStateWithLifecycle()
    val measureUi by measure.ui.collectAsStateWithLifecycle()
    val measureOverlay by measure.overlay.collectAsStateWithLifecycle()
    val reliefUi by relief.ui.collectAsStateWithLifecycle()
    val reliefOverlay by relief.overlay.collectAsStateWithLifecycle()
    val receivedFlow = remember(received) { received?.state ?: MutableStateFlow(null) }
    val receivedText by receivedFlow.collectAsStateWithLifecycle()
    val appSettings = LocalAppSettings.current
    val formats = LocalFormats.current
    val targetPointName = stringResource(R.string.target_point_name)

    // The red night draws the map in a TextureView (P41.16): another view, so another controller, the camera and the
    // position kept by the view model and by `keptLocation` below.
    val redMap = appSettings.maps.redNight
    val controller =
        remember(redMap) {
            MapController(context.applicationContext, redNight = redMap, initialCamera = vm.state.value.camera)
        }
    // The app's own receiver first, the one whose accuracy the map shows: the marker's last fix may come from the
    // network (± 75 m, ± 100 m) and ages while a full screen covers the map (essai du 2026-12-15).
    val lastFix =
        remember(controller, altitude) {
            {
                altitude.lastFix()?.let {
                    PhotoFix(
                        it.lat,
                        it.lon,
                        it.accuracyMeters?.toFloat() ?: Float.MAX_VALUE,
                        System.currentTimeMillis() - it.timeMillis,
                    )
                } ?: controller.lastFix()?.let {
                    PhotoFix(
                        it.latitude,
                        it.longitude,
                        if (it.hasAccuracy()) it.accuracy else Float.MAX_VALUE,
                        (SystemClock.elapsedRealtimeNanos() - it.elapsedRealtimeNanos) / 1_000_000,
                    )
                }
            }
        }
    val photoHost = rememberPhotoHost(photos, lastFix)
    DisposableEffect(lastFix) {
        vm.lastFix = lastFix
        onDispose { vm.lastFix = { null } }
    }
    val openEntrust: () -> Unit = {
        outingScope.launch {
            val at = navPosition?.let { it.lat to it.lon } ?: controller.lastPosition()
            entrustDraft = outing.draft(at?.let { LonLat(it.second, it.first) })
        }
    }
    // The reference north « Nord de référence »: the map and the compass turn with it (P11.8). It is read where it is
    // used (P15.7): read here, the whole screen would be composed again at every frame of a camera move.
    val northSetting by rememberUpdatedState(appSettings.north)
    val northOffset by remember(controller) {
        derivedStateOf {
            NorthOffsets.offsetDegrees(northSetting, controller.liveCamera.lat, controller.liveCamera.lon)
        }
    }
    // « Affichage du cap actuel » as a number: the magnetic heading of the phone, turned to the true north and then to
    // the reference north.
    val showHeadingNumber = appSettings.heading == HeadingDisplay.NUMBER || appSettings.heading == HeadingDisplay.BOTH
    val headingSensor = remember { HeadingSensor(context) }
    // The sensors below are listened to only while the map is on screen, not with the app in the background or the
    // screen off, where nothing shows them (P36 review: they ran for as long as the activity lived).
    val lifecycleOwner = LocalLifecycleOwner.current
    val magneticHeading by produceState<Double?>(null, showHeadingNumber, covered, lifecycleOwner) {
        if (showHeadingNumber && !covered) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                headingSensor.magneticHeadings().collect { value = it }
            }
        }
    }
    val currentFormats by rememberUpdatedState(formats)
    val headingText by remember(controller) {
        derivedStateOf {
            magneticHeading?.let { magnetic ->
                val declination =
                    NorthOffsets.declinationDegrees(controller.liveCamera.lat, controller.liveCamera.lon)
                val relative =
                    NorthReferenceMath.relative(BearingFormat.normalize(magnetic + declination), northOffset)
                "${currentFormats.bearing(relative)} ${Navigation.compassPoint(relative)}"
            }
        }
    }
    // The satellites seen and used by the GPS, listened to only while the location is on (and the map on screen).
    val satellites by produceState<SatelliteCount?>(null, controller.locationOn, covered, lifecycleOwner) {
        value = null
        if (controller.locationOn && !covered) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.satellites().collect { value = it }
            }
        }
    }
    // The zoom of the base map, the "/18" after the zoom shown in the top left corner.
    val baseMaxZoom =
        state.stack.baseLayer(vm::isBase)?.sourceId?.let { id -> sources.firstOrNull { it.id == id }?.maxZoom }
    val mapView = rememberMapViewWithLifecycle(covered, textureMode = redMap, beforeDestroy = controller::detach)
    // Timing of the return to the map after a full screen (debug and benchmark builds only).
    val perfLog = remember { arrayOfNulls<MapPerfLog>(1) }
    var wasCovered by remember { mutableStateOf(false) }
    LaunchedEffect(covered) {
        if (covered) {
            wasCovered = true
        } else if (wasCovered) {
            wasCovered = false
            perfLog[0]?.returned()
        }
    }
    val mapsPage by maps.page.collectAsStateWithLifecycle()
    val saveArea by maps.area.collectAsStateWithLifecycle()
    var showAreaHelp by remember { mutableStateOf(false) }
    var saveAreaPanelHeight by remember { mutableIntStateOf(0) }
    // « Effacer une zone » (P41.15.2): the frame of « Enregistrer une zone » over the map, its own sheet.
    val purgeArea by maps.purge.ui.collectAsStateWithLifecycle()
    var purgePanelHeight by remember { mutableIntStateOf(0) }
    val zoneMode = mapsPage == MapsPage.SAVE_AREA || purgeArea != null
    val conditionsLayerId by maps.conditionsLayer.collectAsStateWithLifecycle()
    val conditionsLayer = conditionsLayerId?.let { state.stack[it] }?.takeIf { mapsPage == MapsPage.CONDITIONS }
    // The settings of a data layer (« Zones affichées », P41.13.2), at the bottom of the map like the conditions.
    val dataLayer = conditionsLayerId?.let { state.stack[it] }?.takeIf { mapsPage == MapsPage.DATA }
    var dataPanelHeight by remember { mutableIntStateOf(0) }
    var conditionsPanelHeight by remember { mutableIntStateOf(0) }
    // The « Légende » panel of the data layers (P41.12, spec § 3.6): opened by its pill under the boxes.
    var legendOpen by rememberSaveable { mutableStateOf(false) }
    var legendPanelHeight by remember { mutableIntStateOf(0) }
    var showMenu by remember { mutableStateOf(false) }
    // « Guide », the page « Où est quoi » of « Plus » (P41.17.5), in the place of the menu.
    var showGuide by remember { mutableStateOf(false) }
    // The tutorial of a first installation, and a line of the guide played alone (P41.17.2, P41.17.3).
    val tutorial = rememberTutorialState(appSettings.welcomeSeen)
    // The positioning panel of the position button (P11.9): it closes like the main menu does.
    var showPositioning by remember { mutableStateOf(false) }
    // The tracks and waypoints panel of the flag (P14.3), and the quick menu of the centre point (F1, ADR-043).
    var showTracks by remember { mutableStateOf(false) }
    // The « Croquis » space (P28.6), which takes the place of the tracks panel, its back arrow returning to it.
    var showSketches by remember { mutableStateOf(false) }
    var pointMenu by remember { mutableStateOf(false) }
    // « Partager l'app » comes back to the main menu (P40.1, `docs/previews/partager-app/`, « ← revient au menu »).
    var menuOnReturn by rememberSaveable { mutableStateOf(false) }
    // The menus and panels that lead to a full screen are closed behind it, as when the map was rebuilt on return.
    LaunchedEffect(covered) {
        if (covered) {
            showMenu = false
            showGuide = false
            showPositioning = false
            showTracks = false
            showSketches = false
            pointMenu = false
        } else if (menuOnReturn) {
            menuOnReturn = false
            showMenu = true
        }
    }
    // A received position opens its sheet over the map alone (`docs/previews/p41-sans-reseau/img/n12-5.png`): the
    // menus and panels open behind it close, as behind a full screen (« Guide » too, in the place of the menu).
    val receivedSerial = receivedText?.serial
    LaunchedEffect(receivedSerial) {
        if (receivedSerial != null) {
            showMenu = false
            showGuide = false
            showPositioning = false
            showTracks = false
            showSketches = false
            pointMenu = false
        }
    }
    // « Masquer les commandes » and « Verrouiller l'écran » of the main menu (P11.6), kept across a rotation.
    var chromeHidden by rememberSaveable { mutableStateOf(false) }
    var locked by rememberSaveable { mutableStateOf(false) }
    var barHeight by remember { mutableIntStateOf(0) }
    var waypointDraft by remember { mutableStateOf<WaypointDraft?>(null) }
    var showRecordStart by remember { mutableStateOf(false) }
    var recoveryDismissed by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    // The height of the panel open above the bar, so that a message stands over it rather than on its last rows.
    var barPanelHeight by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    var printPanelHeight by remember { mutableIntStateOf(0) }
    // The height of the panel of a tool (drawing, route, measure, print confirmation), above the bar since P29.10.
    var toolPanelHeight by remember { mutableIntStateOf(0) }
    var gridPlan by remember { mutableStateOf<ScreenGridPlan?>(null) }
    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    // Where the info boxes end on screen (pixels), for the zone selection to start clear of them (V2).
    var infoBoxesEnd by remember { mutableStateOf(IntOffset.Zero) }
    // The bottom of the top boxes and the top of the tool panel (pixels): the map between them is where the centre
    // point goes while a drawing or measuring tool is open (`docs/previews/p19-reticule.html`).
    var topChromeBottom by remember { mutableIntStateOf(0) }
    var toolPanelTop by remember { mutableIntStateOf(0) }
    // The top of the open panel of the map (« Légende », « Conditions d'affichage »...), in the root, in pixels.
    var mapPanelTop by remember { mutableIntStateOf(0) }
    // The top of the bar and the buttons over the map, in the root: the figures of the UTM grid keep clear of them.
    var barTop by remember { mutableIntStateOf(0) }
    var endButtons by remember { mutableStateOf(Rect.Zero) }
    var leftZoom by remember { mutableStateOf(Rect.Zero) }
    // The room of the pills of the top (its top, and the right edge of the boxes, of the panels and of the chip of the
    // corner, 0 when empty) and the size of the column of the right, measured even while it makes way: a panel of the
    // map stops under them (question 10 of the test version, answer A, 2026-12-15).
    // The top of the map in the root (pixels): the parts measured in the root are shifted by it.
    var rootTop by remember { mutableIntStateOf(0) }
    var topChromeTop by remember { mutableIntStateOf(0) }
    var topBoxesRight by remember { mutableIntStateOf(0) }
    var topPanelsRight by remember { mutableIntStateOf(0) }
    var topCornerBottom by remember { mutableIntStateOf(0) }
    var endSize by remember { mutableStateOf(IntSize.Zero) }
    // Each stop of the camera, a slide of its centre included (a tool panel opened or closed): the numbers of the
    // massifs are placed again then, the target of the camera being the same.
    var cameraIdles by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val safe = WindowInsets.safeDrawing.asPaddingValues()
    val directionQueued by photos.direction.collectAsStateWithLifecycle()
    // « Direction de la photo » (P41.14.3, § 5): after a photo taken with the phone's camera, once the waypoint's dialog
    // is closed.
    val directionPhoto = directionQueued?.takeIf { waypointDraft == null }
    var directionPanelHeight by remember { mutableIntStateOf(0) }
    val bottomClearance =
        when {
            mapsPage == MapsPage.SAVE_AREA -> {
                with(density) { saveAreaPanelHeight.toDp() }
            }

            purgeArea != null -> {
                with(density) { purgePanelHeight.toDp() }
            }

            directionPhoto != null -> {
                with(density) { directionPanelHeight.toDp() }
            }

            // No other panel stands under the place of the bar: the panels of the map open above it (rule of the user,
            // 2026-12-14, [aboveBarPanel]). Those above hide the bar while they are open.

            // While the sheet is chosen and the frame placed the bar is hidden: their panel stands at the bottom (P29.10,
            // P17.8).
            printUi.stage == PrintStage.FRAME || printUi.stage == PrintStage.SETUP -> {
                with(density) { printPanelHeight.toDp() } + 12.dp
            }

            else -> {
                0.dp
            }
        }

    // Tiles are drawn about one tile pixel per screen pixel, like AlpineQuest, unless the settings say otherwise
    // (ADR-032): this also sets the zoom shown to the user.
    val tileMagnification by vm.tileMagnification.collectAsStateWithLifecycle()
    val mapping =
        remember(density.density, tileMagnification) {
            ZoomMapping.forScreen(density.density.toDouble(), tileMagnification)
        }
    // The tile zoom under the camera, for the panels that show it: read here, the camera itself would recompose the
    // whole screen at every frame of a pan (P15.7); this changes only when the zoom does (P36 review).
    val liveTileZoom by remember(controller, mapping) {
        derivedStateOf { mapping.toTileZoom(controller.liveCamera.zoom) }
    }
    // The data layers drawn at the zoom of the map, from the top of the stack down: the sections of the legend, and
    // whether its pill shows (P41.12, spec § 3.6). Recomputed when the zoom changes, kept when the list does not.
    // Out of its season a layer is not drawn (P41.2.4).
    val legendDay = LocalToday.current
    val legendSections by remember(state.stack, sources, legendDay) {
        derivedStateOf {
            DataLegend.sections(state.stack, liveTileZoom, { id -> sources.firstOrNull { it.id == id } }, legendDay)
        }
    }
    // The quiet zones (P41.13): asked for the screen, alert on entry, taps on a zone; out of this (too long) function.
    QuietZoneEffects(controller, vm, alerts, state.stack, legendSections, state.camera) {
        navPosition?.let { it.lat to it.lon } ?: controller.lastPosition()
    }
    // The antennas of the network layer (P41.12.5): from zoom 13, a tap opens the sheet of the support.
    AntennaEffects(
        controller = controller,
        vm = vm,
        params = legendSections.firstOrNull { it.dataSet == DataSet.NETWORK }?.params,
        camera = state.camera,
        from = { navPosition?.let { it.lat to it.lon } ?: controller.lastPosition() },
        navigation = navigation,
        alerts = alerts,
        tracks = tracks,
    ) { waypointDraft = WaypointDraft(null, it.lat to it.lon, prefill = it) }

    // The style is rebuilt incrementally from the layer stack whenever the stack or the catalogue changes.
    // « Carte sombre » darkens the maps alone (F14); « Tout en rouge » draws them in negative (P41.16).
    val darkening = appSettings.maps.darkening
    // New quiet zones on the device: the layers that draw them ask their tiles again (P41.13.2).
    val quietGeneration by vm.quietZonesVersion.collectAsStateWithLifecycle()
    val riskStamp by avalanche.stamp.collectAsStateWithLifecycle()
    val bannersHidden by avalanche.bannersHidden.collectAsStateWithLifecycle()
    val minSlope by avalanche.minSlope.collectAsStateWithLifecycle()
    // The seasons of the layers (P41.2.4) are read on the date of the phone: a new day can turn a layer on or off.
    val today = LocalToday.current
    val negative = appSettings.maps.redNight
    val desired =
        desiredStyle(
            vm,
            state.stack,
            sources,
            mapping,
            darkening,
            quietGeneration,
            RiskTiles(riskStamp, minSlope),
            today,
            negative,
            state.camera,
            reliefUi.active,
        )
    // The bulletins of the massifs on screen (spec P41, § 5.4): when the risk layer comes on, and at each return to
    // the foreground; the camera asks for the massifs that come on screen ([MapController.onCameraIdle] below).
    val followsBulletin = remember(state.stack) { BulletinTargets.follows(state.stack) }
    // The layers of the user that follow the bulletin need it too (P41.1.8.3), without the banner of the risk layer.
    val needsBulletins = remember(state.stack) { BulletinTargets.needs(state.stack) }
    LaunchedEffect(controller.isReady, needsBulletins) {
        if (controller.isReady && needsBulletins) avalanche.onScreen(vm.state.value.stack, controller.visibleArea())
    }
    // The banner of the risk layer says the bulletin of the massif at the centre (P41.1.7.4.3), again when the camera
    // stops and when the bulletins change.
    var riskCentre by remember { mutableStateOf<RiskBulletins.Centre?>(null) }
    // A key set or taken away changes the banner without a bulletin (« Pas de clé Météo-France »).
    val hasKey = LocalAppSettings.current.avalanche.hasKey
    LaunchedEffect(needsBulletins, state.camera, riskStamp, hasKey) {
        riskCentre = if (needsBulletins) avalanche.centre(state.camera.lat, state.camera.lon) else null
    }
    // The « Légende » pill: for a data layer without a banner of its own, or for the banner of the risk layer (or of IGN
    // Pentes « selon le bulletin ») put away by its ✕ (answer « Pente 35 », b, aperçu `66-B-range`), even when that
    // layer is the only data layer on screen; a level that rises takes the banner out again (spec § 5.12).
    val legendPill = showsLegendPill(legendSections, putAwayBanner(state.stack, riskCentre, bannersHidden))
    // Without the pill there is no legend: no data layer, or only those that keep their banner (choice 19 a).
    if (legendOpen && !legendPill) legendOpen = false
    DisposableEffect(lifecycleOwner, controller) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event ==
                    Lifecycle.Event.ON_START
                ) {
                    avalanche.foreground(vm.state.value.stack, controller.visibleArea())
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val scaling by vm.scaling.collectAsStateWithLifecycle()
    LaunchedEffect(controller.isReady, desired, sources, scaling, mapping) {
        if (controller.isReady) {
            perfLog[0]?.restyled()
            controller.sync(desired, scaling, mapping) { id -> sources.firstOrNull { it.id == id } }
        }
    }
    // « Verrouiller l'écran » stops every gesture on the map until the locked screen is unlocked.
    LaunchedEffect(controller.isReady, locked) {
        if (controller.isReady) controller.setGesturesEnabled(!locked)
    }
    // « Positionnement » and « Orientation »: the position marker, the camera after a pause, the trail (P11.8).
    LaunchedEffect(controller.isReady, appSettings.positioning, appSettings.heading) {
        if (controller.isReady) controller.applyPositioning(appSettings.positioning, appSettings.heading)
    }
    // The real-time position and the way the map follows it outlive a recreated activity: the dark theme of the
    // system switching at sunset, or a turned phone, brought a new controller with the position off (P29.5).
    var keptLocation by rememberSaveable { mutableStateOf<LocationMode?>(null) }
    LaunchedEffect(controller.isReady) {
        if (!controller.isReady) return@LaunchedEffect
        val kept = keptLocation
        val granted =
            listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).any {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        if (kept != null && !controller.locationOn && granted) controller.applyLocationMode(kept)
        snapshotFlow { controller.locationMode.takeIf { controller.locationOn } }.collect { keptLocation = it }
    }
    val positionTrail = remember { PositionTrail() }
    LaunchedEffect(navPosition, appSettings.positioning.showTrail) {
        val now = System.currentTimeMillis()
        navPosition?.let { positionTrail.add(it.lat, it.lon, now) }
        if (controller.isReady) {
            val points =
                if (appSettings.positioning.showTrail) {
                    positionTrail.points(now).map { it.lat to it.lon }
                } else {
                    emptyList()
                }
            controller.showTrail(points)
        }
    }
    // The « Placemarks » settings: sizes, arrows, contours, borders, shadows and the target colour.
    LaunchedEffect(controller.isReady, appSettings.placemarks) {
        if (controller.isReady) controller.applyPlacemarks(appSettings.placemarks)
    }
    LaunchedEffect(appSettings.placemarks.defaultColor) {
        draw.setDefaultColor(appSettings.placemarks.defaultColor)
    }
    // The gestures of the « Map canvas settings » (pinch zoom, manual rotation, perspective).
    LaunchedEffect(controller.isReady, appSettings.canvas) {
        if (controller.isReady) controller.applyCanvas(appSettings.canvas)
    }

    // The coverage overlay follows, zoom by zoom, the base map drawn at that zoom.
    val coverageSpans = if (coverage) CoverageSpans.of(state.stack, vm::isBase) else emptyList()
    LaunchedEffect(controller.isReady, coverageSpans) {
        if (!controller.isReady) return@LaunchedEffect
        controller.showCoverage(coverageSpans)
        if (coverageSpans.isEmpty()) return@LaunchedEffect
        // A tile shown while the overlay is on is stored just after its coverage was asked, so it stayed red: the
        // overlay is drawn again once the downloads pause.
        vm.tileStats.state
            .map { it.count(TileOutcome.NETWORK_OK) }
            .distinctUntilChanged()
            .drop(1)
            .collectLatest {
                delay(COVERAGE_REFRESH_DELAY_MS)
                controller.showCoverage(coverageSpans)
            }
    }

    // Tracks, routes and waypoints are data of two GeoJSON sources, refreshed whenever the library changes.
    LaunchedEffect(controller.isReady, trackData) {
        if (controller.isReady) trackData?.let(controller::showTracks)
    }
    LaunchedEffect(controller.isReady, trackCursor, drawCursor) {
        if (controller.isReady) controller.showCursor(drawCursor ?: trackCursor)
    }

    SharePositionFeed(covered, sharePosition, controller, altitude)
    LaunchedEffect(controller.isReady, mapRequest) {
        val request = mapRequest
        if (controller.isReady && request != null) {
            controller.fitBounds(request.south, request.west, request.north, request.east)
            tracks.fitMapTo(null)
        }
    }

    // The measure tool's line, fill and points; the coordinate grid follows the visible region.
    LaunchedEffect(controller.isReady, measureOverlay) {
        if (controller.isReady) {
            controller.showMeasure(
                measureOverlay?.lineGeoJson,
                measureOverlay?.fillGeoJson,
                measureOverlay?.verticesGeoJson,
            )
        }
    }
    // The layers of « Soleil et vue »: the shadow or the visible, the night, the marks (P41.4.5).
    LaunchedEffect(controller.isReady, reliefOverlay) {
        if (controller.isReady) controller.showRelief(reliefOverlay)
    }
    // The altitude chip follows the position, but only while the screen is on: the sensor and the GPS stop with it.
    LaunchedEffect(controller.locationOn, lifecycleOwner, appSettings.positioning.disableInBackground, covered) {
        if (controller.locationOn && !covered) {
            if (appSettings.positioning.disableInBackground) {
                lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { altitude.watch() }
            } else {
                altitude.watch()
            }
        }
    }
    LaunchedEffect(controller.isReady, alertUi.places) {
        if (controller.isReady) controller.showWatches(AlertGeoJson.circles(alertUi.places))
    }
    LaunchedEffect(controller.isReady, appSettings.canvas.gridStyle) {
        if (controller.isReady) controller.setGridDashed(appSettings.canvas.gridStyle == GridStyle.DASHED)
    }
    LaunchedEffect(controller.isReady, appSettings.screenGrid, appSettings.canvas.gridDensity, state.camera) {
        if (!controller.isReady) return@LaunchedEffect
        val area = controller.visibleArea()
        val plan =
            if (area == null) {
                ScreenGridPlan.none(appSettings.screenGrid)
            } else {
                withContext(Dispatchers.Default) {
                    ScreenGrid.plan(
                        appSettings.screenGrid,
                        Bounds(area.west, area.south, area.east, area.north),
                        appSettings.canvas.gridDensity.spacing,
                    )
                }
            }
        gridPlan = plan
        controller.showGrid(plan.geoJson, plan.labelsGeoJson)
    }
    LaunchedEffect(measure) {
        measure.messages.collect { message ->
            snackbar.showSnackbar(resources.getString(message.resId, *message.args.toTypedArray()))
        }
    }

    // The line being drawn, and the way to the target.
    LaunchedEffect(controller.isReady, editOverlay) {
        if (controller.isReady) {
            controller.showEdit(
                editOverlay?.lineGeoJson,
                editOverlay?.handlesGeoJson,
                editOverlay?.icons ?: emptySet(),
                editOverlay?.elasticGeoJson,
                editOverlay?.zonesGeoJson,
            )
        }
    }
    // The sign of an avoided zone keeps clear of the position dot and the stops (P41.13.4): read every second.
    val hasAreas = drawUi.route?.plan?.areas?.isNotEmpty() == true
    LaunchedEffect(hasAreas, controller.isReady) {
        if (!hasAreas || !controller.isReady) return@LaunchedEffect
        while (true) {
            val at = controller.lastPosition()
            draw.keepSignsClear(at?.let { TrackPoint(it.first, it.second) }, controller.metersFor(SIGN_CLEAR_DP))
            delay(SIGN_CLEAR_MS)
        }
    }
    // A point of interest taken at the crosshair (« Déplacer », P30.1) follows the camera until it is put down.
    LaunchedEffect(drawUi.movingPoi) {
        if (drawUi.movingPoi == null) return@LaunchedEffect
        snapshotFlow { controller.liveCamera }.collect { draw.followPoi(it.lat, it.lon) }
    }
    // A stop taken at the crosshair (« Prendre l'étape ») follows the camera until it is put down.
    LaunchedEffect(drawUi.taken) {
        if (drawUi.taken == null) return@LaunchedEffect
        snapshotFlow { controller.liveCamera }.collect { draw.followCrosshair(it.lat, it.lon) }
    }
    // The zone to avoid under the crosshair (P30.4): drawn with a solid edge and given the handle of its size. A stop
    // under the crosshair comes first, as for the tiles of the panel; nothing while a stop or a new zone is in hand.
    val routePlan = drawUi.route?.plan
    val hoveredZone by remember(routePlan, drawUi.active, drawUi.routed, drawUi.taken, drawUi.zoneRadius) {
        derivedStateOf {
            if (!drawUi.active || !drawUi.routed || routePlan == null ||
                (routePlan.zones.isEmpty() && routePlan.areas.isEmpty()) ||
                drawUi.taken != null || drawUi.zoneRadius != null
            ) {
                null
            } else {
                val c = controller.liveCamera
                draw.zoneUnder(c.lat, c.lon)?.takeIf {
                    draw.stopUnder(c.lat, c.lon, controller.metersFor(TAP_REACH_DP)) == null
                }
            }
        }
    }
    LaunchedEffect(hoveredZone) { draw.hoverZone(hoveredZone) }
    // A zone to avoid being placed (« Éviter une zone », P19.8): its circle follows the camera until it is placed.
    LaunchedEffect(drawUi.zoneRadius) {
        if (drawUi.zoneRadius == null) return@LaunchedEffect
        snapshotFlow { controller.liveCamera }.collect { draw.followZone(it.lat, it.lon) }
    }
    // The labels of the legs drawn by hand or being computed, in the language of the app (P19).
    val legComputing = stringResource(R.string.route_leg_computing)
    val legByHand = stringResource(R.string.route_leg_by_hand)
    LaunchedEffect(draw, legComputing, legByHand) { draw.setLegLabels(legComputing, legByHand) }
    // The other members of the sharing group: keyed on the documents so that an unchanged second changes nothing.
    // The members come anew every second; the shared items (tracks to decode) only when they or the colours change.
    val shareColors = remember(shareUi.members) { shareUi.members.associate { it.id to it.color } }
    val shareItems = remember(shareUi.points, shareColors) { ShareGeoJson.items(shareUi.points, shareColors) }
    val shareData =
        remember(shareUi.members, shareUi.sos, shareUi.settings.showTrails, shareItems) {
            share.mapData(shareUi, shareItems)
        }
    LaunchedEffect(controller.isReady, shareData.membersGeoJson, shareData.trailsGeoJson, shareData.itemsGeoJson) {
        if (controller.isReady) controller.showShare(shareData)
    }
    LaunchedEffect(share) {
        share.messages.collect { message ->
            snackbar.showSnackbar(resources.getString(message.resId, *message.args.toTypedArray()))
        }
    }
    // The target, and the way to it while « Aller vers un point » follows the ways (P30.3), grey while off it.
    val goToWay = goToUi.remaining?.takeIf { goToUi.routed && !goToUi.arrived }
    val goToPale = goToUi.routed && goToUi.progress?.offRoute == true
    LaunchedEffect(controller.isReady, navTarget, navPosition, goToWay, goToPale) {
        if (controller.isReady) {
            controller.showTarget(
                navPosition?.let { it.lat to it.lon },
                navTarget?.let { it.lat to it.lon },
                goToWay,
                goToPale,
            )
        }
    }
    SideEffect {
        controller.onDrawTap =
            when {
                // A tap places a point of a shape (P28.4), as in the measure; a tap on a track under a sketch does not open
                // it: the sketch keeps the map.
                sketchUi.active && sketchUi.mode == SketchMode.SHAPE -> {
                    { lat, lon ->
                        val zoom = controller.liveCamera.zoom
                        sketch.addShapePoint(
                            XY.of(LonLat(lon, lat)),
                            zoom,
                            TAP_REACH_DP * SketchScale.metersPerPixel(zoom),
                        )
                    }
                }

                sketchUi.active -> {
                    { _, _ -> }
                }

                drawUi.active && drawUi.chooseSegment == null && !drawUi.freehand -> {
                    { lat, lon -> draw.onMapTap(lat, lon, controller.metersFor(TAP_REACH_DP)) }
                }

                measureUi.active -> {
                    { lat, lon -> measure.addAt(lat, lon) }
                }

                // In the Sun tab, a touch makes the point touched the point of the tool and opens its sheet (spec § 1).
                reliefUi.active && reliefUi.tab == ReliefTab.SUN -> {
                    { lat, lon -> relief.touch(lat, lon) }
                }

                else -> {
                    null
                }
            }
        // A locked screen takes no gesture at all: a long press in a pocket must not add a waypoint.
        controller.onLongPress = { lat, lon ->
            if (!locked && !drawUi.active && !measureUi.active && !reliefUi.active && !sketchUi.active) {
                when (appSettings.canvas.longPress) {
                    LongPressAction.NONE -> {
                        Unit
                    }

                    LongPressAction.WAYPOINT -> {
                        waypointDraft = WaypointDraft(null, lat to lon)
                    }

                    LongPressAction.MEASURE -> {
                        measure.open()
                        measure.addAt(lat, lon)
                    }

                    LongPressAction.TARGET -> {
                        navigation.setTarget(NavTarget(lat, lon, targetPointName))
                    }
                }
            }
        }
    }

    // The print shows the layers on screen.
    LaunchedEffect(printUi.active, state.stack) {
        if (printUi.active) print.onLayers(state.stack.layers)
    }
    LaunchedEffect(print) {
        print.messages.collect { message ->
            snackbar.showSnackbar(resources.getString(message.resId, *message.args.toTypedArray()))
        }
    }
    BackHandler(enabled = printUi.active) {
        when {
            printUi.stage == PrintStage.CONFIRM && printUi.sheetPage != PrintSheetPage.MAIN -> {
                print.openSheetPage(PrintSheetPage.MAIN)
            }

            printUi.stage == PrintStage.CONFIRM -> {
                print.backToFrame()
            }

            else -> {
                print.close()
            }
        }
    }
    BackHandler(enabled = mapsPage == MapsPage.SAVE_AREA) { maps.close() }
    BackHandler(enabled = purgeArea != null) { maps.purge.close() }
    BackHandler(enabled = directionPhoto != null) { directionPhoto?.let(photos::closeDirection) }
    // Back from the conditions comes back to the maps panel, the line of the layer still unfolded (P29.3).
    BackHandler(enabled = mapsPage == MapsPage.CONDITIONS || mapsPage == MapsPage.DATA) { maps.closeConditions() }
    BackHandler(enabled = legendOpen) { legendOpen = false }
    SideEffect {
        maps.thumbnails.around =
            state.camera.let { LonLatZoom(it.lon, it.lat, mapping.toTileZoom(it.zoom).toInt().coerceAtLeast(0)) }
    }
    val createPdf =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
            if (uri != null) print.export(uri)
        }
    // « Exporter » of the sheet of a track, a route or a waypoint (F8): the GPX in a file the user picks.
    var pendingGpx by remember { mutableStateOf<TrackSelection?>(null) }
    val saveGpx =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(TrackSharing.GPX_MIME)) { uri ->
            val selection = pendingGpx
            pendingGpx = null
            if (uri != null && selection != null) tracks.exportTo(context.contentResolver, uri, selection)
        }
    // The frame takes about 70 % of the map left between the band of chips and the buttons (P17, Q4), centred on it.
    LaunchedEffect(printUi.fitRequest) {
        val ui = printUi
        if (ui.stage != PrintStage.FRAME || ui.alongTrack || rootSize == IntSize.Zero) return@LaunchedEffect
        val widthDp = rootSize.width / density.density.toDouble()
        val heightDp = rootSize.height / density.density.toDouble()
        val availableHeight = (heightDp - PRINT_FIT_RESERVE_DP).coerceAtLeast(PRINT_MIN_FIT_DP)
        val zoom =
            PrintViewport.zoomToFit(
                ui.template.page,
                ui.template.scale,
                ui.centerLat,
                widthDp * PRINT_FIT_RATIO,
                availableHeight * PRINT_FIT_RATIO,
            )
        controller.flyTo(ui.centerLat, ui.centerLon, zoom)
    }
    // The pages along a track (F9) take the same room, north up, once they are counted for the size and scale asked.
    var fittedPages by remember { mutableIntStateOf(-1) }
    LaunchedEffect(printUi.fitRequest, printUi.plan) {
        val ui = printUi
        val plan = ui.plan
        if (ui.stage != PrintStage.FRAME || !ui.alongTrack || fittedPages == ui.fitRequest) return@LaunchedEffect
        if (plan == null || plan.template != ui.template.sanitized() || rootSize == IntSize.Zero) return@LaunchedEffect
        val widthDp = rootSize.width / density.density.toDouble()
        val heightDp = rootSize.height / density.density.toDouble()
        val availableHeight = (heightDp - PRINT_FIT_RESERVE_DP).coerceAtLeast(PRINT_MIN_FIT_DP)
        val fit =
            PrintViewport.fit(
                plan.pageCorners().flatten(),
                widthDp * PRINT_FIT_RATIO,
                availableHeight * PRINT_FIT_RATIO,
            ) ?: return@LaunchedEffect
        fittedPages = ui.fitRequest
        controller.flyTo(fit.lat, fit.lon, fit.zoom, bearing = northOffset)
    }
    // On the confirmation sheet the frame stays in sight, fitted to the map left above the sheet; so does it above the
    // panel where the sheet is chosen (P17.8, variant E), fitted again when the sheet or the scale change. The short wait
    // lets the panel take its height (it replaces the buttons of the frame, measured in the same place).
    LaunchedEffect(printUi.stage, printPanelHeight, printUi.fitRequest) {
        val ui = printUi
        val above = ui.stage == PrintStage.CONFIRM || ui.stage == PrintStage.SETUP
        if (!above || rootSize == IntSize.Zero || printPanelHeight == 0) return@LaunchedEffect
        delay(PRINT_CONFIRM_SETTLE_MS)
        val widthDp = rootSize.width / density.density.toDouble()
        val heightDp = rootSize.height / density.density.toDouble()
        // The panel of the confirmation stands above the bar since P29.10; the bar is hidden while the sheet is chosen.
        val bar = if (ui.stage == PrintStage.CONFIRM) barHeight else 0
        val sheetDp = (printPanelHeight + bar) / density.density.toDouble() + PRINT_CONFIRM_GAP_DP
        val availableWidth = (widthDp - 2 * PRINT_CONFIRM_SIDE_DP).coerceAtLeast(PRINT_MIN_FIT_DP)
        val availableHeight =
            (heightDp - sheetDp - PRINT_CONFIRM_TOP_DP - PRINT_CONFIRM_BOTTOM_DP).coerceAtLeast(PRINT_MIN_FIT_DP)
        // A print along a track keeps all its pages in sight (F9).
        val pages = if (ui.alongTrack) ui.plan?.pageCorners()?.flatten() else null
        val fit =
            if (pages != null) {
                PrintViewport.fit(pages, availableWidth, availableHeight) ?: return@LaunchedEffect
            } else {
                CameraFit(
                    ui.centerLat,
                    ui.centerLon,
                    PrintViewport.zoomToFit(
                        ui.template.page,
                        ui.template.scale,
                        ui.centerLat,
                        availableWidth,
                        availableHeight,
                    ),
                )
            }
        // The middle of the room left is (sheet + bottom - top) / 2 above the middle of the screen.
        val shiftDp = (sheetDp + PRINT_CONFIRM_BOTTOM_DP - PRINT_CONFIRM_TOP_DP) / 2
        val shiftLat = ScaleBar.metersPerDp(fit.lat, fit.zoom) * shiftDp / METERS_PER_DEGREE_OF_LATITUDE
        controller.flyTo(fit.lat - shiftLat, fit.lon, fit.zoom)
    }
    // The camera a single-page print leaves behind, with its frame shown above the panel: « Imprimer » again from that very
    // view puts the frame back on the same ground, not on the centre of the screen, which lies south of it (the frame
    // moved 12 km south at each print).
    var printLeftCamera by remember { mutableStateOf<CameraState?>(null) }
    var printSinglePage by remember { mutableStateOf(false) }
    LaunchedEffect(printUi.active) {
        if (printUi.active) {
            printSinglePage = !printUi.alongTrack
        } else if (printSinglePage) {
            printLeftCamera = controller.liveCamera
            printSinglePage = false
        }
    }
    // « Annuler » of the sheet choice and of the frame puts the map back where it was before « Imprimer » (P17.10, P1).
    val cancelPrint: () -> Unit =
        remember(print) { { print.cancel()?.let { controller.flyTo(it.lat, it.lon, it.zoom, it.bearing) } } }
    val printActions =
        remember(print) {
            PrintActions(
                onUpdate = print::update,
                onRotate = print::rotate,
                onChooseZone = print::chooseZone,
                onNext = print::confirm,
                onBack = print::backToFrame,
                onPage = print::openSheetPage,
                onClose = print::close,
                onCancel = cancelPrint,
                onDownload = print::downloadMissing,
                onExport = { createPdf.launch(print.suggestedFileName()) },
                onCancelJob = print::cancelJob,
            )
        }

    LaunchedEffect(vm) {
        vm.messages.collect { message ->
            snackbar.showSnackbar(resources.getString(message.resId, *message.args.toTypedArray()))
        }
    }
    // The messages of the tracks (« Fichier GPX écrit » of F8) while the map is in front: the explorer shows its own.
    LaunchedEffect(tracks, covered) {
        if (covered) return@LaunchedEffect
        tracks.messages.collect { message ->
            snackbar.showSnackbar(resources.getString(message.resId, *message.args.toTypedArray()))
        }
    }
    LaunchedEffect(photos) {
        photos.messages.collect { message ->
            snackbar.showSnackbar(resources.getString(message.resId, *message.args.toTypedArray()))
        }
    }
    LaunchedEffect(draw) {
        draw.messages.collect { message ->
            snackbar.showSnackbar(resources.getString(message.resId, *message.args.toTypedArray()))
        }
    }
    LaunchedEffect(draw) {
        draw.notices.collect { notice -> snackbar.showSnackbar(RouteNoticeVisuals.of(resources, notice)) }
    }
    // The end of a recording says where the track went, and « Reprendre » opens it again in a new segment (P29.5): a
    // stop by mistake is undone without a question first.
    LaunchedEffect(recordingUi.finishedTrackId) {
        val id = recordingUi.finishedTrackId
        if (id != null) {
            val answer =
                snackbar.showSnackbar(
                    resources.getString(R.string.record_finished),
                    actionLabel = resources.getString(R.string.record_resume),
                    duration = SnackbarDuration.Long,
                )
            recording.acknowledgeFinished()
            if (answer == SnackbarResult.ActionPerformed) recording.reopen(id)
        }
    }
    // « Avertissement de perte de signal » (P11.8): a message when the GNSS has been silent for a minute, and when it is back.
    val signalLostText = stringResource(R.string.settings_lost_signal_notice)
    val signalBackText = stringResource(R.string.settings_lost_signal_back)
    var signalWasLost by remember { mutableStateOf(false) }
    LaunchedEffect(recordingUi.signalLost) {
        val wasLost = signalWasLost
        signalWasLost = recordingUi.signalLost
        if (recordingUi.signalLost) {
            snackbar.showSnackbar(signalLostText)
        } else if (wasLost) {
            snackbar.showSnackbar(signalBackText)
        }
    }
    // « Mode tableau de bord » (P11.8): the recording pauses when the app is hidden and resumes when it is back.
    val dashboardMode by rememberUpdatedState(appSettings.recorder.dashboardMode)
    val recordingPhase by rememberUpdatedState(recordingUi.phase)
    var pausedByDashboard by remember { mutableStateOf(false) }
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP && dashboardMode && recordingPhase == RecorderState.RECORDING) {
                    recording.pause()
                    pausedByDashboard = true
                } else if (event == Lifecycle.Event.ON_START && pausedByDashboard) {
                    pausedByDashboard = false
                    recording.resume()
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // The action waiting for the location permission: it runs once the system has answered (P11.9).
    var locationAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
            val action = locationAction
            locationAction = null
            if (grants.values.any { it }) {
                action?.invoke()
            } else {
                vm.notify(R.string.location_permission_denied)
            }
        }
    // Runs [action] with the location permission, asking for it first when the phone does not have it yet.
    val withLocationPermission: (() -> Unit) -> Unit = { action ->
        val granted =
            listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).any {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        if (granted) {
            action()
        } else {
            locationAction = action
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
            )
        }
    }
    // A long press on the position button cycles the way the map follows the position, as before P11.9.
    val onPositionLongPress: () -> Unit = {
        withLocationPermission { controller.applyLocationMode(controller.locationMode.next()) }
    }
    // The ticks of the positioning panel (P11.9), each one doing what the matching line of AlpineQuest does.
    val onRealTime: (Boolean) -> Unit = { on ->
        if (on) {
            withLocationPermission { controller.applyLocationMode(LocationMode.FOLLOW) }
        } else {
            controller.disableLocation(northOffset)
        }
    }
    // « Activer la position » of « Partager ma position » (P41.9.3): the position on, the map left where it is; the
    // location settings of the phone when its location is off.
    LaunchedEffect(sharePosition) {
        sharePosition?.locationRequests?.drop(1)?.collect {
            withLocationPermission {
                controller.applyLocationMode(LocationMode.FREE)
                if (!deviceLocationOn(context)) openLocationSettings(context)
            }
        }
    }
    // « La carte suit » (R4): the four ways to follow, the position turned on first when it is off.
    val onFollow: (FollowChoice) -> Unit = { choice ->
        withLocationPermission {
            when (choice) {
                FollowChoice.FREE -> {
                    controller.applyFollow(LocationMode.FREE, explorer = false, northOffset)
                }

                FollowChoice.FOLLOW -> {
                    controller.applyFollow(LocationMode.FOLLOW, explorer = false, northOffset)
                }

                FollowChoice.COMPASS -> {
                    controller.applyFollow(
                        LocationMode.FOLLOW_COMPASS,
                        explorer = false,
                        northOffset,
                    )
                }

                FollowChoice.EXPLORER -> {
                    controller.applyFollow(
                        LocationMode.FOLLOW_COMPASS,
                        explorer = true,
                        northOffset,
                    )
                }
            }
        }
    }
    val onRecorder: (Boolean) -> Unit = { on ->
        if (on) {
            showRecordStart = true
        } else {
            recording.stop()
        }
    }
    // Recording needs the precise location; the notification permission (API 33+) only affects the notification.
    val recordPermissions =
        remember {
            buildList {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
            }.toTypedArray()
        }
    var pendingRecord by remember { mutableStateOf<Pair<String, RecorderProfile>?>(null) }
    val askNotifications = rememberNotificationAsk(R.string.background_ask_recording)
    val recordPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
            val pending = pendingRecord
            pendingRecord = null
            if (pending != null && grants[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
                recording.start(pending.first, pending.second)
                askNotifications()
            } else if (pending != null) {
                vm.notify(R.string.record_permission_denied)
            }
        }
    val startWithPermission = { name: String, profile: RecorderProfile ->
        val fine =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        if (fine) {
            recording.start(name, profile)
            askNotifications()
        } else {
            pendingRecord = name to profile
            recordPermissionLauncher.launch(recordPermissions)
        }
    }
    val attribution =
        remember(state.stack, sources) {
            Credits.short(
                state.stack.layers
                    .filter { it.visible && it.opacity > 0f }
                    .mapNotNull { layer ->
                        sources.firstOrNull { it.id == layer.sourceId }?.let { DataLayers.copyright(layer, it) }
                    },
            )
        }

    // The main menu (P11.6): what it shows, and what its commands and options do. A command closes the menu.
    val menuState =
        MainMenuState(
            showCoordinates = appSettings.showCoordinates,
            nightMode = appSettings.maps.nightMode,
            nightPercent = appSettings.maps.nightPercent,
            nightKind = appSettings.maps.nightKind,
            measureAllowed = !drawUi.active && !measureUi.active && !reliefUi.active && !printUi.active,
            printAllowed = !drawUi.active && !measureUi.active && !reliefUi.active && !printUi.active,
            diagnostics = BuildConfig.DEV_TOOLS,
            updateSubtitle = updateMenuSubtitle(updateUi),
        )
    val trackLibrary = library
    val tracksState =
        TracksMenuState(
            drawAllowed = !drawUi.active && !measureUi.active && !reliefUi.active && !sketchUi.active,
            waypointAllowed = !drawUi.active && !sketchUi.active,
            tracks = trackLibrary?.tracks?.size ?: 0,
            routes = trackLibrary?.routes?.size ?: 0,
            waypoints = trackLibrary?.waypoints?.size ?: 0,
            allVisible =
                trackLibrary == null ||
                    (
                        trackLibrary.folders.all { it.visible } && trackLibrary.tracks.all { it.visible } &&
                            trackLibrary.routes.all { it.visible } && trackLibrary.waypoints.all { it.visible }
                    ),
        )
    // The quick menu of the centre point works where the map is only looked at: not while drawing, measuring,
    // printing, saving an area, or while the screen is locked.
    val pointMenuAllowed =
        !locked && !drawUi.active && !measureUi.active && !reliefUi.active && !printUi.active && !zoneMode &&
            directionPhoto == null
    val pointCopiedText = stringResource(R.string.point_copied)
    val pointChooserTitle = stringResource(R.string.point_open_title)
    val pointNoAppMessage = stringResource(R.string.point_open_none)
    val openGuided = rememberPointGuide { message -> scope.launch { snackbar.showSnackbar(message) } }
    LaunchedEffect(pointMenuAllowed) {
        if (!pointMenuAllowed) pointMenu = false
    }
    // A recording goes on in the background when the screen is left (ADR-053): the exit dialog names it.
    val recordingOn = recordingUi.phase != RecorderState.IDLE
    var exitAsked by remember { mutableStateOf(false) }
    // « Signaler une erreur » (asked, then built off the main thread) (P16.3).
    var reportAsked by remember { mutableStateOf(false) }
    var updatesShown by remember { mutableStateOf(false) }
    val runMenuAction: (MenuAction) -> Unit = { action ->
        showMenu = false
        when (action) {
            MenuAction.GUIDE -> {
                showGuide = true
            }

            MenuAction.WHATS_NEW -> {
                menuOnReturn = true
                onOpenWhatsNew()
            }

            MenuAction.REPORT_ERROR -> {
                reportAsked = true
            }

            MenuAction.UPDATES -> {
                updatesShown = true
            }

            MenuAction.SHARE_APP -> {
                menuOnReturn = true
                onOpenShareApp()
            }

            MenuAction.HIDE -> {
                chromeHidden = !chromeHidden
            }

            MenuAction.LOCK -> {
                locked = true
            }

            MenuAction.PRINT -> {
                // Read before the map turns north: « Annuler » comes back to this camera, bearing included.
                val c = controller.liveCamera
                controller.resetNorth(northOffset)
                val left = printLeftCamera
                val sameView =
                    left != null && abs(left.lat - c.lat) < SAME_VIEW_DEGREES &&
                        abs(left.lon - c.lon) < SAME_VIEW_DEGREES &&
                        abs(left.zoom - c.zoom) < SAME_VIEW_ZOOM
                val lat = if (sameView) printUi.centerLat else c.lat
                val lon = if (sameView) printUi.centerLon else c.lon
                print.open(lat, lon, state.stack.layers, formats.coordinates, before = c)
            }

            MenuAction.SETTINGS -> {
                onOpenSettings()
            }

            MenuAction.ABOUT -> {
                onOpenAbout(null)
            }

            MenuAction.SEARCH -> {
                onOpenSearch(navPosition?.let { it.lat to it.lon } ?: controller.lastPosition())
            }

            MenuAction.SKETCH -> {
                // The space of the sketches, or the pen at once while there is none (P28, 2026-11-03).
                if (savedSketches.isEmpty()) {
                    sketch.startNew(
                        resources.getString(
                            R.string.sketch_default_name,
                            NameDates.formatDay(System.currentTimeMillis()),
                        ),
                    )
                } else {
                    showSketches = true
                }
            }

            MenuAction.DRAW_ROUTE -> {
                draw.startNewRoute()
            }

            MenuAction.MEASURE -> {
                measure.open()
            }

            MenuAction.WAYPOINT -> {
                // « Waypoint ici » records at once (P29.4, « Repère »); its message opens the dialog to change it.
                val c = controller.liveCamera
                val prefix = resources.getString(R.string.waypoint_default_prefix)
                val next = WaypointNames.nextNumber(library?.waypoints.orEmpty().map { it.name }, prefix)
                val name = resources.getString(R.string.waypoint_default_name, prefix, next)
                scope.launch {
                    val made = tracks.quickWaypoint(c.lat, c.lon, name)
                    val text =
                        made.waypoint.ele?.let {
                            resources.getString(R.string.waypoint_quick_saved, name, formats.elevation(it))
                        }
                            ?: resources.getString(R.string.waypoint_quick_saved_bare, name)
                    val answer =
                        snackbar.showSnackbar(
                            text,
                            actionLabel = resources.getString(R.string.tracks_edit_waypoint),
                            duration = SnackbarDuration.Long,
                        )
                    if (answer == SnackbarResult.ActionPerformed) {
                        waypointDraft = WaypointDraft(made.id to made.waypoint, made.waypoint.lat to made.waypoint.lon)
                    }
                }
            }

            MenuAction.SHARE -> {
                onOpenShare()
            }

            MenuAction.DIAGNOSTICS -> {
                onOpenDiagnostics()
            }

            MenuAction.UPDATE_TEXTS -> {
                onOpenUpdateTexts()
            }

            MenuAction.IMPORT_TRACKS -> {
                onImportTracks()
            }
        }
    }
    // The option of the menu switches without closing it.
    val onCoordinates: (Boolean) -> Unit = { on -> vm.updateSettings { it.copy(showCoordinates = on) } }
    val chromeShown = !locked && !chromeHidden
    // While the print frame is placed, only the format band, Annuler / Suivant and an SOS stay over the map (preview
    // validated on 2026-10-26, docs/previews/cadre-impression.html, variant A); while the sheet is chosen, the frame
    // drawn on the map and the panel of the sheets (P17.8, variant E).
    // A sketch is open the same way (P28.3, variant D): its band and its panel take the place of everything else.
    val framing = printUi.stage == PrintStage.FRAME || printUi.stage == PrintStage.SETUP || sketchUi.active
    val barDp = with(density) { barHeight.toDp() }
    // The panel stays below the top of the screen, and above the bar.
    val menuMaxHeight =
        (
            with(density) {
                rootSize.height.toDp()
            } - bottomClearance - barDp - 96.dp
        ).coerceAtLeast(160.dp)

    // The tutorial opens the panel of each step itself, by the navigation state that exists, and closes what it opened
    // (P41.17.3, § 3.1).
    fun showTutorialPanel(panel: TutorialPanel) {
        showGuide = false
        showSketches = false
        showMenu = panel == TutorialPanel.MENU || panel == TutorialPanel.MENU_MORE
        showPositioning = panel == TutorialPanel.POSITION
        showTracks = panel == TutorialPanel.TRACKS
        if (panel == TutorialPanel.FIRST_LAYER) {
            maps.open(MapsPage.ROOT)
            // The first map of the stack, counted from the top (§ 3.1).
            state.stack.layers.lastOrNull()?.let { maps.show(RootView(it.id)) }
        } else if (mapsPage == MapsPage.ROOT) {
            maps.close()
        }
    }
    BackHandler(enabled = showMenu) { showMenu = false }
    BackHandler(enabled = showGuide) { showGuide = false }
    BackHandler(enabled = showPositioning) { showPositioning = false }
    BackHandler(enabled = showTracks) { showTracks = false }
    BackHandler(enabled = showSketches) {
        showSketches = false
        showTracks = true
    }
    BackHandler(enabled = mapsPage == MapsPage.ROOT && !covered) { maps.close() }
    // A locked screen keeps the app open: Back only says how to unlock it.
    BackHandler(enabled = locked && !showMenu) {
        scope.launch { snackbar.showSnackbar(resources.getString(R.string.lock_hint)) }
    }
    // Hidden controls come back with Back, before anything leaves the map.
    BackHandler(enabled = chromeHidden && !locked && !showMenu) { chromeHidden = false }
    // Leaving the app from the map asks first when the setting is on. The menus, panels and tools close before that
    // (the drawing and measure bars hold their own handlers); the handlers are exclusive, so the order in which they
    // were registered does not matter.
    BackHandler(
        enabled =
            appSettings.confirmExit && !exitAsked && !showMenu && !showGuide && !showPositioning && !showTracks &&
                !showSketches &&
                !sketchUi.active &&
                !printUi.active && !zoneMode && mapsPage != MapsPage.ROOT &&
                mapsPage != MapsPage.CONDITIONS && mapsPage != MapsPage.DATA && !locked &&
                !chromeHidden && directionPhoto == null &&
                !drawUi.active && !measureUi.active && !reliefUi.active,
    ) { exitAsked = true }
    if (exitAsked) {
        val activity = context as? Activity
        // Built only while the dialog shows: its figures change with each fix of a recording (P36 review).
        val runningServices = runningServices(recordingUi, shareUi, alertUi)
        ExitDialog(running = runningServices, onExit = { activity?.finish() }, onDismiss = { exitAsked = false })
    }

    // The update (P31): the banner closes by itself after 15 s; Android's confirmation is started once the map is shown.
    LaunchedEffect(updateUi.banner) {
        if (updateUi.banner) {
            delay(UPDATE_BANNER_MILLIS)
            updates.dismissBanner()
        }
    }
    // The banners « 🎉 … installée » and « 📵 … ne va pas » close by themselves too, as the one of the offer (§ 3.4).
    LaunchedEffect(updateUi.installedBanner) {
        if (updateUi.installedBanner != null) {
            delay(UPDATE_BANNER_MILLIS)
            updates.dismissInstalledBanner()
        }
    }
    LaunchedEffect(updateUi.unfitBanner) {
        if (updateUi.unfitBanner) {
            delay(UPDATE_BANNER_MILLIS)
            updates.dismissUnfitBanner()
        }
    }
    LaunchedEffect(updateUi.confirm) {
        val confirm = updateUi.confirm ?: return@LaunchedEffect
        catchExpected("map.update.confirm", ActivityNotFoundException::class) {
            context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        updates.confirmStarted()
    }
    if (updatesShown) {
        UpdatesDialog(
            ui = updateUi,
            onCheck = { updates.check() },
            onUpdate = {
                updatesShown = false
                updates.startDownload()
            },
            onCheckOnLaunch = updates::setCheckOnLaunch,
            onDismiss = { updatesShown = false },
        )
    }
    updateUi.download?.takeIf { it.shown }?.let { download ->
        UpdateProgressDialog(
            download = download,
            failed = updateUi.failed,
            noSpace = updateUi.noSpace,
            interrupted = updateUi.interrupted,
            installing = updateUi.installing,
            onHide = updates::hideProgress,
            onCancel = updates::cancelDownload,
            onRetry = updates::startDownload,
            onDismissFailed = updates::dismissFailed,
        )
    }
    // What an installation would stop (P41.18.4): told to the update, whose held APK comes back at its end.
    val updateHold =
        when {
            recordingOn -> UpdateHold.RECORDING
            shareUi.sharing -> UpdateHold.SHARING
            navTarget != null && !goToUi.previewing -> UpdateHold.GUIDING
            else -> UpdateHold.NONE
        }
    LaunchedEffect(updateHold) { updates.setHold(updateHold) }
    if (updateUi.permission) {
        UpdatePermissionDialog(
            onLater = updates::dismissPermission,
            onSettings = {
                val settings = updates.permissionSettings()
                catchExpected("map.update.permission", ActivityNotFoundException::class) {
                    context.startActivity(settings)
                }
            },
        )
    }
    updateUi.held?.takeIf { it.shown }?.let { held ->
        UpdateHeldDialog(held = held, onLater = updates::postponeHeld, onInstall = updates::installHeld)
    }
    updateUi.notForPhone?.let { version ->
        UpdateNotForPhoneDialog(
            version = version,
            installed = updateUi.installed,
            onDismiss = updates::dismissNotForPhone,
        )
    }
    if (updateUi.refused) {
        UpdateRefusedDialog(
            version = updateUi.available?.version?.toString().orEmpty(),
            onDismiss = updates::dismissRefused,
        )
    }

    if (reportAsked) {
        val subject = stringResource(R.string.report_subject)
        val chooser = stringResource(R.string.report_share)
        AlertDialog(
            onDismissRequest = { reportAsked = false },
            title = { Text(stringResource(R.string.report_title)) },
            text = { Text(stringResource(R.string.report_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        reportAsked = false
                        scope.launch {
                            val text = withContext(Dispatchers.IO) { CrashReporter.errorReport(context) }
                            val send =
                                Intent(Intent.ACTION_SEND)
                                    .setType("text/plain")
                                    .putExtra(Intent.EXTRA_SUBJECT, subject)
                                    .putExtra(Intent.EXTRA_TEXT, text)
                            catchExpected("map.report.share", ActivityNotFoundException::class) {
                                context.startActivity(Intent.createChooser(send, chooser))
                            }
                        }
                    },
                ) { Text(stringResource(R.string.report_share)) }
            },
            dismissButton = {
                TextButton(onClick = { reportAsked = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }

    val boxesShown by rememberUpdatedState(appSettings.showCoordinates)
    val rootActions =
        remember(maps, controller, mapping) {
            MapsRootActions(
                onOpenAvailable = onOpenAvailable,
                onSaveArea = {
                    // The zone starts in the part of the screen the info boxes leave free (V2).
                    val boxesEnd = if (boxesShown) infoBoxesEnd else IntOffset.Zero
                    val free = ChromePlacement.freeOfBoxes(rootSize.width, rootSize.height, boxesEnd.x, boxesEnd.y)
                    val area = controller.screenArea(free.left, free.top, free.right, free.bottom)
                    (area ?: controller.visibleArea())?.let { visible ->
                        val tileZoom = mapping.toTileZoom(controller.liveCamera.zoom).toInt().coerceAtLeast(0)
                        maps.openSaveArea(visible, tileZoom, vm.state.value.stack)
                    }
                },
                // Left open behind the full screen (hidden while it covers the map): back from Downloads or
                // Storage returns to this panel, where the user came from.
                onOpenDownloads = onOpenDownloads,
                onOpenStorage = onOpenStorage,
                onHelp = { onOpenAbout(HelpSection.MAPS) },
                onShareFavorites = onShareFavorites,
                visibleArea = { controller.visibleArea()?.toBox() },
                mapReady = { controller.isReady },
                onFavoriteDeleted = { favorite ->
                    scope.launch {
                        val answer =
                            snackbar.showSnackbar(
                                resources.getString(R.string.maps_favorite_deleted, favorite.name),
                                actionLabel = resources.getString(R.string.action_cancel),
                                duration = SnackbarDuration.Short,
                            )
                        if (answer == SnackbarResult.ActionPerformed) vm.restoreWorkspace(favorite)
                    }
                },
                onFavoriteUpdated = { previous ->
                    scope.launch {
                        val answer =
                            snackbar.showSnackbar(
                                resources.getString(R.string.maps_favorite_updated, previous.name),
                                actionLabel = resources.getString(R.string.action_cancel),
                                duration = SnackbarDuration.Short,
                            )
                        if (answer == SnackbarResult.ActionPerformed) vm.revertFavorite(previous)
                    }
                },
                onFavoriteRenamed = { previous, name ->
                    scope.launch {
                        val answer =
                            snackbar.showSnackbar(
                                resources.getString(R.string.maps_favorite_renamed, name),
                                actionLabel = resources.getString(R.string.action_cancel),
                                duration = SnackbarDuration.Short,
                            )
                        if (answer == SnackbarResult.ActionPerformed) vm.revertFavorite(previous)
                    }
                },
            )
        }
    PurgeAreaEffects(maps, controller.isReady && rootSize.width > 0, purgeArea != null, onOpenStorage) {
        val boxesEnd = if (boxesShown) infoBoxesEnd else IntOffset.Zero
        val free = ChromePlacement.freeOfBoxes(rootSize.width, rootSize.height, boxesEnd.x, boxesEnd.y)
        controller.screenArea(free.left, free.top, free.right, free.bottom) ?: controller.visibleArea()
    }
    // « Sélectionner une zone » of an empty « Cartes hors ligne » screen: start the selection once the map is laid out.
    val saveAreaAsked by maps.saveAreaAsked.collectAsStateWithLifecycle()
    LaunchedEffect(saveAreaAsked, controller.isReady, rootSize) {
        if (saveAreaAsked && controller.isReady && rootSize.width > 0) {
            maps.saveAreaStarted()
            rootActions.onSaveArea()
        }
    }
    val barPanelOpen =
        showMenu || showGuide || showTracks || showSketches || showPositioning ||
            (mapsPage == MapsPage.ROOT && !covered)
    // The saved sketches on the map, again when the zoom makes one appear or disappear (thinner than a pixel, ADR-110).
    val sketchesThick by remember(savedSketches) {
        derivedStateOf {
            val zoom = controller.liveCamera.zoom
            savedSketches.filter { s -> s.sketch.minVisibleZoom()?.let { zoom >= it } == true }.map { it.id }
        }
    }
    // While a print is framed, the sketches it prints stay drawn even when thinner than a pixel: the paper shows them
    // (P28.11).
    val printsSketches = printUi.active && printUi.template.dressing.sketches
    // The sketches shared with the group (P27) are drawn with the saved ones.
    val groupSketches =
        remember(shareUi.points) {
            shareUi.points
                .filter { it.kind == GroupItemKind.SKETCH }
                .map { SavedSketch(it.id, visible = true, it.createdSec, it.updatedSec, Sketch(it.name, it.sketch())) }
        }
    LaunchedEffect(
        controller.isReady,
        savedSketches,
        sketchesThick,
        groupSketches,
        sketchUi.editingId,
        sketchUi.active,
        printsSketches,
    ) {
        if (controller.isReady) {
            controller.showSketches(
                SketchLayers.geoJson(
                    savedSketches + groupSketches,
                    controller.liveCamera.zoom,
                    sketchUi.editingId.takeIf { sketchUi.active },
                    minPixels = if (printsSketches) PRINT_SKETCH_MIN_PX else 0.0,
                ),
            )
        }
    }
    // The panel of a tool floats above the bar as the panels of the bar do (P29.10, « Équerre »); a panel of the bar
    // opened meanwhile covers it, and it comes back when that one closes.
    val toolOpen =
        (drawUi.active && drawUi.chooseSegment == null) || measureUi.active || reliefUi.active ||
            printUi.stage == PrintStage.CONFIRM
    val toolShown = toolOpen && !barPanelOpen
    val toolLift = if (toolShown) with(density) { toolPanelHeight.toDp() } + 12.dp else 0.dp
    // Panels reduced to their band (question 9 of the test version, answer A, 2026-12-15: « les douze »): each keeps
    // its own while a panel of the bar covers it, and opens unfolded again once closed by ✕.
    var legendFolded by rememberSaveable(legendOpen) { mutableStateOf(false) }
    var measureFolded by rememberSaveable(measureUi.active) { mutableStateOf(false) }
    var drawFolded by rememberSaveable(drawUi.active) { mutableStateOf(false) }
    var printFolded by rememberSaveable(printUi.stage == PrintStage.CONFIRM) { mutableStateOf(false) }
    // The panels of the map (« Conditions d'affichage » and « Zone du calque », « Réseau affiché », « Zones affichées »,
    // « Légende ») open above the bar and the panel of a tool, never under the bar, which stays at the bottom (rule of
    // the user, 2026-12-14: « Remet tout onglet au dessus des menus »). As the panel of a tool, a panel of the bar or the
    // sheet of a bulletin opened meanwhile covers them, and they come back as they were when it closes.
    val bulletinSheet by avalanche.sheet.collectAsStateWithLifecycle()
    // Hidden under « Conditions d'affichage », « Réseau affiché » and « Zones affichées », back when they close.
    val legendShown = legendOpen && conditionsLayer == null && dataLayer == null && mapsPage != MapsPage.SAVE_AREA
    val mapPanelShown =
        (conditionsLayer != null || dataLayer != null || legendShown) && !barPanelOpen && bulletinSheet == null &&
            !framing && !zoneMode && directionPhoto == null
    val mapPanelKind =
        when {
            conditionsLayer != null -> MAP_PANEL_CONDITIONS
            dataLayer != null -> MAP_PANEL_DATA
            else -> MAP_PANEL_LEGEND
        }
    val mapPanelHeight =
        when (mapPanelKind) {
            MAP_PANEL_CONDITIONS -> conditionsPanelHeight
            MAP_PANEL_DATA -> dataPanelHeight
            else -> legendPanelHeight
        }
    val mapPanelLift = if (mapPanelShown) with(density) { mapPanelHeight.toDp() } + 12.dp else 0.dp
    // Under the pills of the top and a line of credits, the buttons of the right beside the pills when these leave them
    // the width, else under them (question 10 of the test version, answer A, 2026-12-15: « à côté des pastilles »).
    val mapPanelMost = (menuMaxHeight - toolLift).coerceAtLeast(MAP_PANEL_MIN_HEIGHT)
    // The line of credits as AttributionText lays it out (its text, 1 dp above and under), counted even while faded.
    val creditsMeasurer = rememberTextMeasurer()
    val creditsStyle = MaterialTheme.typography.labelSmall
    val creditsLine =
        remember(creditsMeasurer, creditsStyle, density) {
            creditsMeasurer.measure("©", creditsStyle, maxLines = 1).size.height + with(density) { 2.dp.roundToPx() }
        }
    val endRoom =
        ChromePlacement.endRoom(
            boxesRight = topBoxesRight,
            panelsRight = topPanelsRight,
            cornerBottom = topCornerBottom,
            chromeTop = topChromeTop,
            gap = with(density) { 8.dp.roundToPx() },
        )
    val chromeRight = rootSize.width - with(density) { (safe.calculateEndPadding(layoutDirection) + 12.dp).roundToPx() }
    val endBeside =
        ChromePlacement.endBesidePills(
            endRoom.pillsRight,
            chromeRight - endSize.width,
            with(density) {
                8.dp.roundToPx()
            },
        )
    val mapPanelMaxHeight =
        if (rootSize.height == 0 || barHeight == 0 || topChromeBottom == 0) {
            mapPanelMost
        } else {
            with(density) {
                val chromeBottom = rootTop + rootSize.height - (safe.calculateBottomPadding() + 12.dp).roundToPx()
                ChromePlacement
                    .mapPanelMaxHeight(
                        panelBottom = chromeBottom - barHeight - (12.dp + toolLift).roundToPx(),
                        roomTop = endRoom.roomTop,
                        pillsBottom = topChromeBottom,
                        beside = endBeside,
                        endHeight = endSize.height,
                        creditsHeight = creditsLine,
                        creditsGap = 6.dp.roundToPx(),
                        gap = 8.dp.roundToPx(),
                        least = MAP_PANEL_MIN_HEIGHT.roundToPx(),
                        most = mapPanelMost.roundToPx(),
                    ).toDp()
            }
        }
    // On the smallest screens the panel keeps its least height: the buttons of the right make way while it is open.
    val endMakesWay =
        mapPanelShown && mapPanelTop > 0 &&
            !ChromePlacement.endFitsAbovePanel(
                panelTop = mapPanelTop,
                roomTop = endRoom.roomTop,
                pillsBottom = topChromeBottom,
                beside = endBeside,
                endHeight = endSize.height,
                gap = with(density) { 8.dp.roundToPx() },
            )
    // The massif numbers and the figures of the grid stop at the top of that panel, as they did when the bar stood on it.
    val chromeTop = if (mapPanelShown && mapPanelTop > 0) mapPanelTop else barTop
    val toolMaxHeight =
        (with(density) { rootSize.height.toDp() } - barDp - TOOL_PANEL_TOP_ROOM).coerceAtLeast(TOOL_PANEL_MIN_HEIGHT)
    // While a drawing or measuring panel is open, the centre point and the camera target go to the middle of the map
    // left between the top boxes and the panel, so that the panel never covers the point « Ajouter ici » aims at.
    val centreTop = (topChromeBottom - rootTop).coerceAtLeast(0)
    // The markers of a received text, framed between the top boxes and the open sheet (a4-4a).
    val receivedBoxes = appSettings.showCoordinates && infoBoxesEnd.y > 0
    ReceivedMarkers(
        controller,
        receivedText,
        top = if (receivedBoxes) maxOf(centreTop, infoBoxesEnd.y - rootTop) else centreTop,
        chromeTop = centreTop,
        boxesRight = if (receivedBoxes) infoBoxesEnd.x else 0,
    )
    // « Télécharger autour » (P30.2): the map is fitted once to the band, in the room the boxes and the panel leave.
    val corridorPath = saveArea?.corridor?.path
    LaunchedEffect(corridorPath, saveAreaPanelHeight > 0, controller.isReady) {
        val box = saveArea?.selection
        if (corridorPath != null && box != null && saveAreaPanelHeight > 0 && controller.isReady) {
            controller.fitBoundsInside(
                box.south,
                box.west,
                box.north,
                box.east,
                top = centreTop,
                bottom = saveAreaPanelHeight,
            )
        }
    }
    TappedSlideEffect(
        controller = controller,
        id = tappedWaypointId,
        point = library?.waypoints?.firstOrNull { it.id == tappedWaypointId }?.let { it.lat to it.lon },
        top = centreTop,
        sheetHeight = tappedSheetHeight,
        size = rootSize,
    )
    val centreBottom = (rootSize.height - (toolPanelTop - rootTop)).coerceAtLeast(0)
    val centreShifted =
        toolShown && (drawUi.active || measureUi.active || reliefUi.active) && toolPanelTop > 0 &&
            rootSize.height - centreTop - centreBottom >= with(density) { CENTRE_MIN_ROOM.roundToPx() }
    // Until the panel of a tool that moves the centre is measured, two images after a screen is made anew (another
    // theme, another text size), the room it had before stands for it: the new map, often ready before that, opens with
    // it instead of sliding there in 300 ms, up to 100 dp with « Soleil et vue » (essai du 2026-12-15, R1).
    val keptInsets = rememberSaveable { intArrayOf(0, 0) }
    val roomMeasured =
        !(toolShown && (drawUi.active || measureUi.active || reliefUi.active)) ||
            (toolPanelTop > 0 && rootSize.height > 0)
    val (insetTop, insetBottom) = centreInsets(roomMeasured, centreShifted, centreTop, centreBottom, keptInsets)
    SideEffect {
        if (roomMeasured) {
            keptInsets[0] = insetTop
            keptInsets[1] = insetBottom
        }
    }
    // Asked before the map is ready too: a screen made anew comes back with that room at once (essai du 2026-12-15).
    LaunchedEffect(insetTop, insetBottom, controller.isReady) { controller.setCentreInsets(insetTop, insetBottom) }
    // Below the risk layer's pixel zoom, the number of each massif (P41.1.7.4.2, aperçu `10-massifs`), where neither
    // the boxes and the banner of the top, nor the buttons, nor the bar, nor the panel of a tool cover it; again at each
    // stop of the camera, after the slide of its centre too.
    val riskNumbers = followsBulletin && mapping.requestedTileZoom(state.camera.zoom) < RiskLayer.PIXEL_ZOOM
    val riskLeftZoom = chromeShown && appSettings.canvas.zoomButtons && appSettings.canvas.menusLeftHanded
    LaunchedEffect(
        controller.isReady,
        riskNumbers,
        state.camera,
        riskStamp,
        cameraIdles,
        rootSize,
        topChromeBottom,
        chromeTop,
        toolShown,
        toolPanelTop,
        endButtons,
        leftZoom,
        riskLeftZoom,
    ) {
        if (!controller.isReady) return@LaunchedEffect
        val width = rootSize.width.toFloat()
        val height = rootSize.height.toFloat()
        val corners =
            listOf(0f to 0f, width to 0f, 0f to height).map { (x, y) -> controller.screenToLatLon(x, y) }
        if (!riskNumbers || width <= 0f || height <= 0f || corners.any { it == null }) {
            controller.showRiskLabels(MassifLabels.EMPTY_GEOJSON)
            return@LaunchedEffect
        }
        val (tl, tr, bl) = corners.map { doubleArrayOf(it!!.lon, it.lat) }
        val shift = Offset(0f, -rootTop.toFloat())
        val free =
            with(density) {
                val margin = RISK_NUMBER_MARGIN.toPx()
                // The top of the bar, or of a panel of the map standing on it (chromeTop), and the top of a tool panel.
                val bottom =
                    riskNumbersBottom(
                        barTop = if (chromeTop > 0) chromeTop - rootTop else 0,
                        toolTop = (toolPanelTop - rootTop).takeIf { toolShown && toolPanelTop > 0 },
                        fallback = height - safe.calculateBottomPadding().toPx(),
                    )
                MassifLabels.Free(
                    left = safe.calculateStartPadding(layoutDirection).toPx() + margin,
                    top = (topChromeBottom - rootTop) + margin,
                    right = width - safe.calculateEndPadding(layoutDirection).toPx() - margin,
                    bottom = bottom - margin,
                    blocked =
                        listOfNotNull(endButtons.takeIf { !endMakesWay }, leftZoom.takeIf { riskLeftZoom })
                            .filter { it != Rect.Zero }
                            .map { r -> r.translate(shift).let { floatArrayOf(it.left, it.top, it.right, it.bottom) } },
                )
            }
        val screen = MassifLabels.Screen(width, height, tl, tr, bl)
        controller.showRiskLabels(avalanche.labels(screen, free, density.density))
    }
    val centreOffset by animateIntAsState((insetTop - insetBottom) / 2, tween(CENTRE_SHIFT_MILLIS), label = "centre")
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .onSizeChanged { rootSize = it }
                .onGloballyPositioned { rootTop = it.positionInRoot().y.roundToInt() },
    ) {
        key(mapView) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = {
                    controller.onCameraIdle = { camera ->
                        cameraIdles++
                        vm.setCamera(camera)
                        avalanche.onScreen(vm.state.value.stack, controller.visibleArea())
                    }
                    controller.onItemTap = tracks::onMapTap
                    controller.onMemberTap = share::select
                    controller.onEmptyTap = { lat, lon ->
                        // A tap that only closes the sheet of an item does not open a bulletin.
                        if (tracks.tapped.value == null && BulletinTargets.follows(vm.state.value.stack)) {
                            avalanche.openBulletinAt(lat, lon)
                        }
                    }
                    mapView.also {
                        controller.attach(it, vm.state.value.camera)
                        // Timing lines for the measures of P15 (debug and benchmark builds only).
                        if (BuildConfig.PERF_LOG) perfLog[0] = MapPerfLog.watch(it, vm.tileStats)
                    }
                },
            )
        }
        val figureLines = gridPlan?.figureLines.orEmpty()
        if (figureLines.isNotEmpty() && !framing && !zoneMode) {
            // The boxes, the bar and the buttons are measured in the root; the map view starts at rootTop.
            val shift = Offset(0f, -rootTop.toFloat())
            val leftZoomShown = chromeShown && appSettings.canvas.zoomButtons && appSettings.canvas.menusLeftHanded
            val frame =
                with(density) {
                    GridFigureFrame(
                        left = safe.calculateStartPadding(layoutDirection).toPx() + FIGURE_MARGIN.toPx(),
                        top = (topChromeBottom - rootTop) + FIGURE_MARGIN.toPx(),
                        right =
                            rootSize.width -
                                safe.calculateEndPadding(
                                    layoutDirection,
                                ).toPx() - FIGURE_MARGIN.toPx(),
                        bottom =
                            if (chromeTop > 0) {
                                (chromeTop - rootTop).toFloat()
                            } else {
                                rootSize.height - safe.calculateBottomPadding().toPx()
                            },
                        blocked =
                            listOfNotNull(
                                endButtons.takeIf { !endMakesWay }?.translate(shift),
                                leftZoom.translate(shift).takeIf {
                                    leftZoomShown
                                },
                            ),
                    )
                }
            LiveGridFigures(controller = controller, lines = figureLines, frame = frame)
        }
        if (printUi.active) PrintFrameLayer(controller, printUi, print)
        if (!framing) {
            CenterPoint(
                menuEnabled = pointMenuAllowed,
                menuOpen = pointMenu,
                // A waypoint, a track or a member under the finger opens as anywhere else on the map (G12).
                onTap = { dx, dy -> if (pointMenu || !controller.tapNearCentre(dx, dy)) pointMenu = !pointMenu },
                onMenu = { pointMenu = true },
                onDismiss = { pointMenu = false },
                menu = {
                    val centre = controller.liveCamera
                    val network = centerNetwork(vm, maps, legendSections, controller, navigation, snackbar)
                    CenterQuickMenu(
                        network = network,
                        lat = centre.lat,
                        lon = centre.lon,
                        terrainElevation = tracks::terrainElevation,
                        terrainSlope = tracks::terrainSlope,
                        onTarget = {
                            pointMenu = false
                            val c = controller.liveCamera
                            navigation.setTarget(NavTarget(c.lat, c.lon, targetPointName))
                        },
                        onWaypoint = {
                            pointMenu = false
                            val c = controller.liveCamera
                            waypointDraft = WaypointDraft(null, c.lat to c.lon)
                        },
                        onMeasure = {
                            pointMenu = false
                            val c = controller.liveCamera
                            measure.open()
                            measure.addAt(c.lat, c.lon)
                        },
                        onRelief = {
                            pointMenu = false
                            // The point of the tool (spec § 1): the position the map follows, a waypoint under the
                            // centre, or the centre.
                            val c = controller.liveCamera
                            val fix = navPosition
                            if (fix != null && controller.locationOn && controller.locationMode != LocationMode.FREE) {
                                val altitude = Eye.positionAltitude(fix.ele, fix.verticalAccuracyMeters)
                                relief.open(ReliefOrigin(fix.lat, fix.lon, null, altitude, EyeAltitude.POSITION))
                            } else {
                                relief.open(ReliefOrigin(c.lat, c.lon), controller.waypointAtCentre())
                            }
                        },
                        onCopy = { text ->
                            pointMenu = false
                            copyToClipboard(context, text)
                            scope.launch { snackbar.showSnackbar(pointCopiedText) }
                        },
                        onOpenWith = {
                            pointMenu = false
                            val c = controller.liveCamera
                            val inApp: ((String) -> Unit)? =
                                if (appSettings.maps.redNight) {
                                    { message -> scope.launch { snackbar.showSnackbar(message) } }
                                } else {
                                    null
                                }
                            openPoint(
                                context,
                                c.lat,
                                c.lon,
                                appSettings.pointApp,
                                pointChooserTitle,
                                pointNoAppMessage,
                                inApp,
                            )
                        },
                    )
                },
                modifier = Modifier.align(Alignment.Center).offset { IntOffset(0, centreOffset) },
                // « Poser : Point d'intérêt » of a route (P30.1): the point is a pin.
                pin = drawUi.active && drawUi.isRoute && drawUi.poiMode && drawUi.pointCount > 0,
            )
        }
        if (drawUi.active && drawUi.freehand && !drawUi.routed && drawUi.chooseSegment == null) {
            FreehandLayer(
                toPoint = controller::screenToLatLon,
                onStroke = { stroke -> draw.addStroke(stroke, controller.metersFor(STROKE_TOLERANCE_DP)) },
            )
        }

        // The handle that changes the size of the zone under the crosshair (P30.4), under the panels.
        val sized = hoveredZone
        val sizedZone = sized?.let { routePlan?.zones?.getOrNull(it) }
        if (sized != null && sizedZone != null) {
            LiveZoneSizeHandle(
                controller = controller,
                zone = sizedZone,
                onPreview = { r -> draw.previewZoneSize(sized, r) },
                onResize = { r -> draw.resizeZone(sized, r) },
            )
        }

        saveArea?.takeIf { mapsPage == MapsPage.SAVE_AREA }?.let { area ->
            SaveAreaLayer(controller, area, maps, handles = false)
        }
        purgeArea?.let { area -> PurgeAreaLayer(controller, area, maps, handles = false) }

        BoxPart {
            Box(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
                // The parts of the map push each other instead of covering each other (V2, MapChromeLayout).
                MapTopParts(
                    boxesModifier = Modifier.onGloballyPositioned { topBoxesRight = it.rightIfShown() },
                    boxes = {
                        val route = drawUi.route
                        if (drawUi.active && drawUi.routed && route != null && route.plan.stops.size >= 2) {
                            // Variant A of P19: the length, climb and time of the route take the place of the boxes.
                            RouteStatsCard(route = route, modifier = Modifier.fillMaxWidth())
                        } else if (appSettings.showCoordinates && !framing) {
                            MapInfoBoxes(
                                camera = controller.liveCamera,
                                grid = gridPlan,
                                mapping = mapping,
                                baseMaxZoom = baseMaxZoom,
                                gps = altitudeStatus.takeIf { controller.locationOn },
                                satellites = satellites?.used,
                                targetMeters =
                                    if (navTarget != null) {
                                        goToUi.progress?.takeIf { goToUi.routed }?.remainingMeters
                                            ?: navGuidance?.distanceMeters
                                    } else {
                                        null
                                    },
                                heading = headingText,
                                onAltitudeClick = { showAltitude = true },
                                positionActions =
                                    PositionBoxActions(
                                        onCopy = { text ->
                                            copyToClipboard(context, text)
                                            scope.launch { snackbar.showSnackbar(pointCopiedText) }
                                        },
                                        // « Partager ma position » (P41.9.3): the GPS position, not the centre shown.
                                        onShare = { _ ->
                                            sharePosition?.update(
                                                sharedFix(controller, altitudeStatus),
                                                locationOff = !controller.locationOn,
                                            )
                                            onOpenSharePosition()
                                        },
                                        onNextFormat = {
                                            vm.updateSettings {
                                                it.copy(coordinates = nextCoordinateSystem(it.coordinates))
                                            }
                                        },
                                    ),
                                modifier =
                                    Modifier.onGloballyPositioned {
                                        val end = it.boundsInRoot().bottomRight
                                        infoBoxesEnd = IntOffset(end.x.roundToInt(), end.y.roundToInt())
                                    },
                            )
                        }
                    },
                    legendPill =
                        if (legendPill && !framing) {
                            { LegendPill(onClick = { legendOpen = true }) }
                        } else {
                            null
                        },
                    panels = {
                        Column(
                            modifier = Modifier.onGloballyPositioned { topPanelsRight = it.rightIfShown() },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (printUi.stage == PrintStage.FRAME) {
                                PrintFrameBar(ui = printUi, onUpdate = print::update, onRotate = print::rotate)
                            }
                            if (updateUi.banner && !framing) {
                                UpdateBanner(
                                    ui = updateUi,
                                    onUpdate = updates::startDownload,
                                    onDismiss = updates::dismissBanner,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            val installedVersion = updateUi.installedBanner
                            if (installedVersion != null && !framing) {
                                UpdateInstalledBanner(
                                    version = installedVersion,
                                    onWhatsNew = {
                                        updates.dismissInstalledBanner()
                                        onOpenWhatsNew()
                                    },
                                    onDismiss = updates::dismissInstalledBanner,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (updateUi.unfitBanner && !framing) {
                                UpdateUnfitBanner(
                                    ui = updateUi,
                                    onDismiss = updates::dismissUnfitBanner,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            ShareHud(
                                ui = shareUi,
                                onOpen = onOpenShare,
                                onShowSos = { alert ->
                                    alert.fix?.let { controller.fitBounds(it.lat, it.lon, it.lat, it.lon) }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                sosOnly = framing,
                            )
                            if (!framing) {
                                pressureDrop?.let { drop ->
                                    PressureAlertBanner(
                                        drop,
                                        onDismiss = onDismissPressureAlert,
                                        onOpen = onOpenBarometer,
                                    )
                                }
                                if (navTarget != null && !goToUi.previewing) {
                                    TargetHud(
                                        ui = goToUi,
                                        mapBearing = controller.liveCamera.bearing,
                                        onStop = navigation::clearTarget,
                                        onProfile = { profile ->
                                            navigation.choose(true, profile, goToUi.intervalMinutes)
                                        },
                                        turn = turnUi,
                                        onTurnDetails = { turnSheet = true },
                                        onContinue = navigation::continueOuting,
                                        onReturn = { recordingUi.trackId?.let(navigation::returnSameWay) },
                                    )
                                }
                                FollowHud(
                                    ui = alertUi,
                                    onReverse = alerts::reverseFollow,
                                    onStop = alerts::stopFollowing,
                                    onDismissBanner = alerts::dismissBanner,
                                    band =
                                        returnTurn?.let { turn ->
                                            {
                                                val texts = TurnaroundTexts(LocalResources.current)
                                                TurnBand(texts.tone(turn.state), texts.band(turn.state), onClick = {
                                                    turnSheet =
                                                        true
                                                })
                                            }
                                        },
                                )
                                // Under the pills, 8 dp below the third (spec § 5.6). While the « Légende » pill is on
                                // screen, the banner gives way to its section of the legend (§ 5.12, choice 19 a); its ✕
                                // puts it there (answer « Pente 35 », b): see [legendPill].
                                if (!legendPill) {
                                    BulletinBanner(
                                        stack = state.stack,
                                        centre = riskCentre,
                                        minSlope = minSlope,
                                        onBulletin = { avalanche.openBulletin(it) },
                                        onRetry = avalanche::retry,
                                        onSettings = onOpenAvalancheSettings,
                                        hidden = bannersHidden,
                                        onHide = avalanche::hideBanner,
                                        onShow = avalanche::showBanner,
                                    )
                                }
                            }
                        }
                    },
                    // P29.1, « Pastilles »: the recording is a chip of the top right corner, its figures under a tap.
                    cornerModifier = Modifier.onGloballyPositioned { topCornerBottom = it.bottomIfShown() },
                    recording = {
                        if (!framing) {
                            RecordingChip(
                                ui = recordingUi,
                                onPause = recording::pause,
                                onResume = recording::resume,
                                onStop = recording::stop,
                            )
                        }
                    },
                    modifier =
                        Modifier.onGloballyPositioned {
                            val bounds = it.boundsInRoot()
                            topChromeTop = bounds.top.roundToInt()
                            topChromeBottom = bounds.bottom.roundToInt()
                        },
                )
                if (chromeShown && !framing && appSettings.canvas.zoomButtons && appSettings.canvas.menusLeftHanded) {
                    MapZoomButtons(
                        onZoomIn = { controller.zoomBy(appSettings.canvas.zoomStep.levels) },
                        onZoomOut = { controller.zoomBy(-appSettings.canvas.zoomStep.levels) },
                        modifier =
                            Modifier.align(Alignment.CenterStart).onGloballyPositioned { leftZoom = it.boundsInRoot() },
                    )
                }
                MapBottomChrome(
                    modifier = Modifier.padding(bottom = bottomClearance),
                    // The heights of the panels read where the credits are placed, as measured in the same pass: the
                    // credits stand above a panel from the image it opens or changes in (essai du 2026-12-15, D2).
                    lift = {
                        with(density) {
                            val tool = if (toolShown) toolPanelHeight.toDp() + 12.dp else 0.dp
                            val panel =
                                when {
                                    !mapPanelShown -> null
                                    mapPanelKind == MAP_PANEL_CONDITIONS -> conditionsPanelHeight
                                    mapPanelKind == MAP_PANEL_DATA -> dataPanelHeight
                                    else -> legendPanelHeight
                                }
                            tool + if (panel != null) panel.toDp() + 12.dp else 0.dp
                        }
                    },
                    // From the top of this chrome, which starts where the top chrome starts (the same padded box):
                    // the line of credits kept under the pills by mapPanelMaxHeight stays shown (question 10, A).
                    ceiling = topChromeBottom - topChromeTop,
                    attribution = { if (!framing) AttributionText(attribution) },
                    bar = {
                        when {
                            locked -> {
                                LockedPill(
                                    onUnlock = { locked = false },
                                    modifier =
                                        Modifier.onGloballyPositioned {
                                            barTop = it.boundsInRoot().top.roundToInt()
                                        },
                                )
                            }

                            framing -> {}

                            // A framing too (P29.7, « Poids »): the bar comes back with ✕ or Back.
                            zoneMode -> {}

                            // « Direction de la photo » is a tool on the map like « Enregistrer une zone » (§ 5).
                            directionPhoto != null -> {}

                            chromeHidden -> {
                                MenuLogoButton(
                                    onClick = { chromeHidden = false },
                                    modifier =
                                        Modifier.onSizeChanged { barHeight = it.height }.onGloballyPositioned {
                                            barTop = it.boundsInRoot().top.roundToInt()
                                        },
                                )
                            }

                            else -> {
                                // The width of the screen and down to its bottom edge (P29.0, « Crête »), through the
                                // margin of the chrome; it stops at the panel under it (drawing, measure, print...).
                                val bottomBleed =
                                    if (bottomClearance > 0.dp) 0.dp else safe.calculateBottomPadding() + 12.dp
                                MapBottomBar(
                                    locationMode = controller.locationMode,
                                    tracksOpen = showTracks,
                                    positionOpen = showPositioning,
                                    mapsOpen = mapsPage == MapsPage.ROOT,
                                    menuOpen = showMenu || showGuide,
                                    menuBadge = updateUi.available != null,
                                    onMenu = { showMenu = true },
                                    onMaps = {
                                        if (mapsPage == MapsPage.ROOT) maps.close() else maps.open(MapsPage.ROOT)
                                    },
                                    onTracks = { showTracks = !showTracks },
                                    onPosition = { showPositioning = !showPositioning },
                                    onPositionLongPress = onPositionLongPress,
                                    bottomBleed = bottomBleed,
                                    modifier =
                                        Modifier
                                            .onSizeChanged { barHeight = it.height }
                                            .onGloballyPositioned { barTop = it.boundsInRoot().top.roundToInt() }
                                            .bleed(
                                                start = safe.calculateStartPadding(layoutDirection) + 12.dp,
                                                end = safe.calculateEndPadding(layoutDirection) + 12.dp,
                                                bottom = bottomBleed,
                                            ),
                                )
                            }
                        }
                    },
                    end = {
                        Column(
                            modifier =
                                Modifier
                                    .placedIf(!endMakesWay)
                                    .onSizeChanged { endSize = it }
                                    .onGloballyPositioned { endButtons = it.boundsInRoot() },
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (chromeShown && !framing) {
                                // Out of the bar since P29.0; shown only while the map does not point north.
                                CompassButton(
                                    bearing = controller.liveCamera.bearing - northOffset,
                                    onClick = { controller.resetNorth(northOffset) },
                                )
                                if (state.swapTarget() != null) {
                                    val swapLabel = stringResource(R.string.a11y_swap_base)
                                    SmallFloatingActionButton(
                                        onClick = vm::swapBase,
                                        modifier =
                                            Modifier.minimumInteractiveComponentSize().semantics {
                                                contentDescription = swapLabel
                                            },
                                    ) {
                                        Text(
                                            stringResource(R.string.swap_base_short),
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.clearAndSetSemantics { },
                                        )
                                    }
                                }
                                if (appSettings.canvas.zoomButtons && !appSettings.canvas.menusLeftHanded) {
                                    MapZoomButtons(
                                        onZoomIn = { controller.zoomBy(appSettings.canvas.zoomStep.levels) },
                                        onZoomOut = { controller.zoomBy(-appSettings.canvas.zoomStep.levels) },
                                    )
                                }
                            }
                        }
                    },
                )
            }
        }
        // The handles of the zone stand over the info boxes, so that a corner taken under them can still be moved (V2).
        saveArea?.takeIf { mapsPage == MapsPage.SAVE_AREA }?.let { area ->
            SaveAreaLayer(controller, area, maps, shade = false)
        }
        purgeArea?.let { area -> PurgeAreaLayer(controller, area, maps, shade = false) }
        BoxPart {
            if (showMenu) {
                Box(
                    modifier =
                        Modifier.fillMaxSize().clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { showMenu = false },
                )
                Box(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
                    MainMenuPanel(
                        state = menuState,
                        onAction = runMenuAction,
                        onCoordinates = onCoordinates,
                        onNightMode = { on -> vm.updateSettings { it.copy(maps = it.maps.copy(nightMode = on)) } },
                        unfoldMore = tutorial.flow?.step?.panel == TutorialPanel.MENU_MORE,
                        maxHeight = menuMaxHeight,
                        modifier =
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(bottom = bottomClearance + barDp + 12.dp)
                                .onSizeChanged { barPanelHeight = it.height },
                    )
                }
            }
            if (showGuide) {
                Box(
                    modifier =
                        Modifier.fillMaxSize().clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { showGuide = false },
                )
                Box(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
                    GuidePanel(
                        maxHeight = menuMaxHeight,
                        // The line closes the guide and plays its step alone: panel, highlight, bubble (§ 4).
                        onStep = { step ->
                            showGuide = false
                            tutorial.set(TutorialFlow.line(step))
                        },
                        onClose = { showGuide = false },
                        modifier =
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(bottom = bottomClearance + barDp + 12.dp)
                                .onSizeChanged { barPanelHeight = it.height },
                    )
                }
            }
            if (showTracks) {
                Box(
                    modifier =
                        Modifier.fillMaxSize().clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { showTracks = false },
                )
                Box(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
                    TracksMenuPanel(
                        state = tracksState,
                        // The commands run from the panel, which closes like the menu does.
                        onAction = { action ->
                            showTracks = false
                            runMenuAction(action)
                        },
                        onExplorer = {
                            showTracks = false
                            onOpenTracks()
                        },
                        onShowAll = tracks::setAllVisible,
                        onHelp = {
                            showTracks = false
                            onOpenAbout(HelpSection.TRACKS)
                        },
                        maxHeight = menuMaxHeight,
                        modifier =
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(bottom = bottomClearance + barDp + 12.dp)
                                .onSizeChanged { barPanelHeight = it.height },
                    )
                }
            }
            if (showSketches) {
                Box(
                    modifier =
                        Modifier.fillMaxSize().clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { showSketches = false },
                )
                Box(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
                    SketchSpacePanel(
                        rows =
                            savedSketches.map { s ->
                                val from = s.sketch.minVisibleZoom()
                                SketchRow(
                                    s,
                                    hiddenHere = s.id !in sketchesThick,
                                    visibleFromZoom =
                                        from?.let {
                                            ceil(it).toInt()
                                        },
                                )
                            },
                        onBack = {
                            showSketches = false
                            showTracks = true
                        },
                        onHelp = {
                            showSketches = false
                            onOpenAbout(HelpSection.TRACKS)
                        },
                        onNew = {
                            showSketches = false
                            sketch.startNew(
                                resources.getString(
                                    R.string.sketch_default_name,
                                    NameDates.formatDay(System.currentTimeMillis()),
                                ),
                            )
                        },
                        onOpen = { id ->
                            showSketches = false
                            sketch.open(id)
                        },
                        onShow = sketch::setVisible,
                        onRename = sketch::rename,
                        onDelete = sketch::delete,
                        maxHeight = menuMaxHeight,
                        modifier =
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(bottom = bottomClearance + barDp + 12.dp)
                                .onSizeChanged { barPanelHeight = it.height },
                    )
                }
            }
            if (showPositioning) {
                // Read only while the panel is open: the satellites and the barometer change several times a second,
                // and each change recomposed the whole screen for a panel that was closed (P36 review).
                val weatherStatus = weather?.collectAsStateWithLifecycle()?.value
                val threshold = appSettings.alerts.pressureDropHpa
                val weatherReading =
                    remember(weatherStatus?.points, threshold) {
                        weatherStatus?.let { WeatherReading.of(it.points, threshold) }
                    }
                val positionState =
                    PositionMenuState(
                        realTime = controller.locationOn,
                        follow =
                            when {
                                !controller.locationOn -> null
                                controller.locationMode == LocationMode.FREE -> FollowChoice.FREE
                                controller.locationMode == LocationMode.FOLLOW -> FollowChoice.FOLLOW
                                controller.tilted -> FollowChoice.EXPLORER
                                else -> FollowChoice.COMPASS
                            },
                        recording = recordingUi.phase != RecorderState.IDLE,
                        recordingPaused = recordingUi.phase == RecorderState.PAUSED,
                        recordedMeters = recordingUi.live.distanceMeters,
                        recordedMillis = recordingUi.live.elapsedMillis,
                        returnLine = returnLine(recordingUi, alertUi.follow, LocalWalkPace.current),
                        outingLine = outingLine(myOuting, outing.canEntrust(shareUi)),
                        sharing = shareUi.sharing,
                        groupMembers = if (shareUi.inGroup) shareUi.members.size else 0,
                        barometerAvailable = altitudeStatus.barometerAvailable,
                        barometer = appSettings.altitude.barometerOn(),
                        accuracyMeters = altitudeStatus.accuracyMeters.takeIf { controller.locationOn },
                        altitudeMeters = altitudeStatus.altitude?.meters.takeIf { controller.locationOn },
                        altitudeFromBarometer = altitudeStatus.altitude?.source == AltitudeSource.BAROMETER,
                        satellitesSeen = satellites?.seen,
                        barometerCalibrated = altitudeStatus.calibrated,
                        weather = weatherReading,
                    )
                Box(
                    modifier =
                        Modifier.fillMaxSize().clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { showPositioning = false },
                )
                Box(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
                    PositionMenuPanel(
                        state = positionState,
                        onFollow = onFollow,
                        onRealTime = onRealTime,
                        onRecorder = onRecorder,
                        onBarometer = { on -> vm.updateSettings { it.copy(altitude = it.altitude.withBarometer(on)) } },
                        onShare = {
                            showPositioning = false
                            onOpenShare()
                        },
                        onHelp = {
                            showPositioning = false
                            onOpenAbout(HelpSection.POSITIONING)
                        },
                        onCalibrate = { showAltitude = true },
                        onOpenBarometer = {
                            showPositioning = false
                            onOpenBarometer()
                        },
                        onReturn = {
                            showPositioning = false
                            recordingUi.trackId?.let(navigation::returnSameWay)
                        },
                        onOuting = {
                            showPositioning = false
                            if (myOuting != null) outingSheet = true else openEntrust()
                        },
                        maxHeight = menuMaxHeight,
                        modifier =
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(bottom = bottomClearance + barDp + 12.dp)
                                .onSizeChanged { barPanelHeight = it.height },
                    )
                }
            }
            if (mapsPage == MapsPage.ROOT && !covered) {
                MapsRootLayer(
                    state = state,
                    maps = maps,
                    vm = vm,
                    actions = rootActions,
                    currentZoom = liveTileZoom,
                    maxHeight = menuMaxHeight,
                    riskCentre = riskCentre,
                    avalanche = avalanche,
                    onOpenAvalancheSettings = onOpenAvalancheSettings,
                    bottom = bottomClearance + barDp + 12.dp,
                    onPanelHeight = { barPanelHeight = it },
                )
            }
            // P41.1.7.5.1: the sheet of a massif's bulletin, above the bar like its panels (and over the sheet of the risk
            // layer, P41.1.7.5.3), its top at 370 dp at most.
            BackHandler(enabled = bulletinSheet != null && !covered) { avalanche.closeBulletin() }
            bulletinSheet?.takeIf { !covered }?.let { sheet ->
                Box(
                    modifier =
                        Modifier.fillMaxSize().clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { avalanche.closeBulletin() },
                )
                BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
                    val bottom = bottomClearance + barDp + 12.dp
                    BulletinSheet(
                        sheet = sheet,
                        maxHeight = (maxHeight - bottom - BULLETIN_SHEET_TOP + 12.dp).coerceAtLeast(BULLETIN_SHEET_MIN),
                        // ← back to where it was opened from: the map, or the sheet of the layer still open under it.
                        onBack = avalanche::closeBulletin,
                        onClose = {
                            if (avalanche.bulletinFromSheet.value) maps.close()
                            avalanche.closeBulletin()
                        },
                        onFull = onOpenFullBulletin,
                        onUpdate = { avalanche.updateBulletin(sheet.details.summary.massif) },
                        modifier = Modifier.align(Alignment.BottomStart).padding(bottom = bottom),
                    )
                }
            }
            saveArea?.takeIf { mapsPage == MapsPage.SAVE_AREA }?.let { area ->
                SaveAreaSheet(
                    area,
                    liveTileZoom,
                    maps,
                    vm,
                    onHelp = { showAreaHelp = true },
                    Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                        ).onSizeChanged { saveAreaPanelHeight = it.height },
                )
            }
            purgeArea?.let { area ->
                PurgeAreaSheet(
                    maps,
                    area,
                    Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                        ).onSizeChanged { purgePanelHeight = it.height },
                )
            }
            PhotoMapLayers(
                controller = controller,
                mapping = mapping,
                photos = photos,
                waypoints = library?.waypoints,
                waypointId = tappedWaypointId,
                waypointPhotos = tappedPhotos,
                toolOpen = directionPhoto != null,
            )
            directionPhoto?.let { photo ->
                PhotoDirectionTool(
                    photo = photo,
                    waypoints = library?.waypoints,
                    controller = controller,
                    mapping = mapping,
                    photos = photos,
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                            ).onSizeChanged { directionPanelHeight = it.height },
                )
            }
            // Above the bar and the panel of a tool (rule of the user, 2026-12-14), measured even while covered.
            val mapPanelPlace =
                Modifier
                    .align(Alignment.BottomCenter)
                    .placedIf(mapPanelShown)
                    .aboveBarPanel(
                        bottom = barDp + 12.dp + toolLift,
                        maxHeight = mapPanelMaxHeight,
                        shape = MaterialTheme.shapes.extraLarge,
                    ).onGloballyPositioned { mapPanelTop = it.boundsInRoot().top.roundToInt() }
            if (legendShown) {
                LegendLayer(
                    controller,
                    vm,
                    legendSections,
                    state,
                    quietGeneration,
                    RiskFacts(
                        riskCentre,
                        minSlope,
                        LegendActions(
                            onBulletin = { avalanche.openBulletin(it) },
                            onRetry = avalanche::retry,
                            onSettings = onOpenAvalancheSettings,
                        ),
                    ),
                    { legendOpen = false },
                    mapPanelPlace,
                    relief,
                    mapping,
                    PanelFold(legendFolded, { legendFolded = it }),
                ) { legendPanelHeight = it }
            }
            dataLayer?.let { layer ->
                DataSettingsLayer(layer, vm, maps, state.camera, quietGeneration, mapPanelPlace, controller) {
                    dataPanelHeight = it
                }
            }
            conditionsLayer?.let { layer ->
                ConditionsPanelLayer(
                    controller = controller,
                    layer = layer,
                    mapping = mapping,
                    maps = maps,
                    vm = vm,
                    tracks = tracks,
                    avalanche = avalanche,
                    sketch = sketch,
                    onOpenAvalancheSettings = onOpenAvalancheSettings,
                    place = mapPanelPlace,
                    onHeight = { conditionsPanelHeight = it },
                )
            }
            if (sketchUi.active) {
                SketchTool(
                    ui = sketchUi,
                    vm = sketch,
                    controller = controller,
                    onSaved = { id ->
                        if (id != null) {
                            scope.launch { snackbar.showSnackbar(resources.getString(R.string.sketch_saved)) }
                        }
                    },
                    groupColor = shareUi.self?.argb,
                    onSendToGroup = share::shareSketch,
                )
            }
            // The messages stand over the panels (P29.5): « Enregistrement terminé » and its « Reprendre » stay in sight when
            // the recording is stopped from the positioning panel; drawing, measure and print controls stay over them.
            Box(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
                SnackbarHost(
                    snackbar,
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = bottomClearance + if (chromeShown) barDp else 0.dp)
                            .padding(
                                bottom =
                                    if (barPanelOpen) {
                                        with(density) {
                                            barPanelHeight.toDp()
                                        } + 12.dp
                                    } else {
                                        0.dp
                                    },
                            )
                            .padding(bottom = toolLift + mapPanelLift),
                ) { data ->
                    val visuals = data.visuals
                    if (visuals is RouteNoticeVisuals) {
                        RouteNoticeSnackbar(
                            visuals = visuals,
                            onAllByHand = {
                                data.dismiss()
                                draw.setRouting(false)
                            },
                            onOpenBRouter = {
                                data.dismiss()
                                openBRouter(context)
                            },
                        )
                    } else {
                        Snackbar(data)
                    }
                }
            }
        }
        BoxPart {
            if (toolShown || framing) {
                Box(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
                    val toolModifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = if (framing) 0.dp else barDp + 12.dp)
                            .onHeightForChrome { toolPanelHeight = it }
                            .onGloballyPositioned { toolPanelTop = it.boundsInRoot().top.roundToInt() }
                    if (drawUi.active && drawUi.chooseSegment == null) {
                        DrawBar(
                            ui = drawUi,
                            vm = draw,
                            groupColor = shareUi.self?.argb,
                            onSendToGroup = share::shareTrack,
                            center = { controller.liveCamera.let { it.lat to it.lon } },
                            maxHeight = toolMaxHeight,
                            modifier = toolModifier,
                            backEnabled = !locked,
                            fold = PanelFold(drawFolded, { drawFolded = it }),
                            hooks =
                                RouteHooks(
                                    insertLegAt = {
                                        val camera = controller.liveCamera
                                        draw.insertLegAt(camera.lat, camera.lon, controller.metersFor(TAP_REACH_DP))
                                    },
                                    stopUnder = {
                                        val camera = controller.liveCamera
                                        draw.stopUnder(camera.lat, camera.lon, controller.metersFor(TAP_REACH_DP))
                                    },
                                    zoneUnder = {
                                        val camera = controller.liveCamera
                                        draw.zoneUnder(camera.lat, camera.lon)
                                    },
                                    poiUnder = {
                                        val camera = controller.liveCamera
                                        draw.poiUnder(camera.lat, camera.lon, controller.metersFor(TAP_REACH_DP))
                                    },
                                    reachMeters = { controller.metersFor(TAP_REACH_DP) },
                                    position = { navPosition?.let { it.lat to it.lon } ?: controller.lastPosition() },
                                    onCenter = { lat, lon -> controller.flyTo(lat, lon) },
                                    onInstall = { installBRouter(context) },
                                    // « Voir » (P41.13.4): the zones in the room the boxes and the panel leave, measured
                                    // from the top of the panel (its lift and the system bar below it included).
                                    onFrame = { box ->
                                        controller.fitBoundsInside(
                                            box.south,
                                            box.west,
                                            box.north,
                                            box.east,
                                            top = centreTop,
                                            bottom = maxOf(centreBottom, toolPanelHeight),
                                        )
                                    },
                                ),
                        )
                    }
                    if (reliefUi.active) {
                        ReliefPanel(
                            ui = reliefUi,
                            vm = relief,
                            center = { controller.liveCamera.let { it.lat to it.lon } },
                            maxHeight = toolMaxHeight,
                            modifier = toolModifier,
                            backEnabled = !locked,
                        )
                    }
                    if (measureUi.active) {
                        MeasureBar(
                            ui = measureUi,
                            vm = measure,
                            center = { controller.liveCamera.let { it.lat to it.lon } },
                            maxHeight = toolMaxHeight,
                            modifier = toolModifier,
                            backEnabled = !locked,
                            onDownloadArea = onDownloadZone,
                            fold = PanelFold(measureFolded, { measureFolded = it }),
                        )
                    }
                    if (printUi.active) {
                        val printModifier = toolModifier.onSizeChanged { printPanelHeight = it.height }
                        if (printUi.stage == PrintStage.SETUP) {
                            PrintSetupPanel(
                                ui = printUi,
                                actions = printActions,
                                maxHeight = toolMaxHeight,
                                modifier = printModifier,
                            )
                        } else if (printUi.stage == PrintStage.FRAME && printUi.alongTrack) {
                            PrintTrackActions(
                                ui = printUi,
                                onCancel = cancelPrint,
                                onNext = print::confirm,
                                maxHeight = toolMaxHeight,
                                modifier = printModifier,
                            )
                        } else if (printUi.stage == PrintStage.FRAME) {
                            PrintFrameActions(
                                onCancel = cancelPrint,
                                onNext = print::confirm,
                                maxHeight = toolMaxHeight,
                                modifier = printModifier,
                            )
                        } else {
                            PrintConfirmSheet(
                                ui = printUi,
                                actions = printActions,
                                maxHeight = toolMaxHeight,
                                modifier = printModifier,
                                fold = PanelFold(printFolded, { printFolded = it }),
                            )
                        }
                    }
                }
            }
        }
        MapTutorial(
            state = tutorial,
            vm = vm,
            maps = maps,
            covered = covered,
            bottomPadding = bottomClearance + barDp + 12.dp,
            showPanel = ::showTutorialPanel,
            onGuide = { showGuide = true },
            showArea = { a, bottom -> controller.fitBoundsInside(a.south, a.west, a.north, a.east, 0, bottom) },
        )
    }
    drawUi.chooseSegment?.let { sizes ->
        SegmentChooser(sizes = sizes, onPick = draw::chooseSegment, onCancel = draw::cancel)
    }

    // « Partager » and « Exporter » of a waypoint with photos open their sheets (P41.14.5); the rest, the GPX.
    val sharing =
        rememberWaypointSharing(
            tracks,
            onGpxShare = { ref, name ->
                scope.launch {
                    tracks
                        .exportToCache(TrackSharing.directory(context), TrackSharing.fileName(name), ref.selection())
                        ?.let { TrackSharing.share(context, it, resources.getString(R.string.tracks_share)) }
                }
            },
            onGpxExport = { ref, name ->
                pendingGpx = ref.selection()
                saveGpx.launch(TrackSharing.fileName(name))
            },
            group = share,
        )
    // The sheets and dialogs are windows of their own: they would stay on top of the screen that covers the map.
    Part {
        if (!covered) {
            if (showAreaHelp) {
                HelpDialog(stringResource(R.string.sa_help_text), title = stringResource(R.string.sa_band)) {
                    showAreaHelp = false
                }
            }
            val tappedRef = tapped
            val lib = library
            if (tappedRef != null && lib != null && directionPhoto == null) {
                TappedItemSheet(
                    ref = tappedRef,
                    library = lib,
                    from = navPosition?.let { it.lat to it.lon } ?: controller.lastPosition(),
                    onShare = { ref, name ->
                        tracks.onMapTap(null)
                        sharing.share(ref, name)
                    },
                    onExport = { ref, name ->
                        tracks.onMapTap(null)
                        sharing.export(ref, name)
                    },
                    onDelete = { ref -> tracks.delete(ref) },
                    onDetails = { id ->
                        tracks.onMapTap(null)
                        onOpenTrackDetail(id)
                    },
                    onHide = { ref ->
                        tracks.setVisible(ref, false)
                        tracks.onMapTap(null)
                    },
                    onEdit = { ref ->
                        tracks.onMapTap(null)
                        when (ref.kind) {
                            ItemKind.TRACK -> {
                                draw.startEditTrack(ref.id)
                            }

                            ItemKind.ROUTE -> {
                                draw.startEditRoute(ref.id)
                            }

                            ItemKind.WAYPOINT -> {
                                scope.launch {
                                    tracks.waypoint(ref.id)?.let { w ->
                                        waypointDraft = WaypointDraft(ref.id to w, w.lat to w.lon)
                                    }
                                }
                            }
                        }
                    },
                    onOpenWith = { ref ->
                        lib.waypoints.firstOrNull { it.id == ref.id }?.let { openGuided(it.lat, it.lon) }
                    },
                    onGoTo = { ref ->
                        tracks.onMapTap(null)
                        scope.launch {
                            // « Aller vers ce point »: the start sheet first (P30.3, variant C).
                            tracks.waypoint(ref.id)?.let {
                                navigation.askTarget(NavTarget(it.lat, it.lon, it.name, it.sym))
                            }
                        }
                    },
                    alerts = alertUi,
                    onFollow = { ref ->
                        tracks.onMapTap(null)
                        alerts.follow(ref)
                    },
                    onStopFollowing = {
                        tracks.onMapTap(null)
                        alerts.stopFollowing()
                    },
                    onWatch = { ref ->
                        tracks.onMapTap(null)
                        watchDraft = ref
                    },
                    onConvert = { ref, label ->
                        tracks.onMapTap(null)
                        scope.launch {
                            if (tracks.convertRouteToTrack(ref.id)) {
                                snackbar.showSnackbar(resources.getString(R.string.route_converted, label))
                            }
                        }
                    },
                    onConvertSketch = { ref, label ->
                        tracks.onMapTap(null)
                        scope.launch {
                            val message =
                                if (tracks.convertRouteToSketch(ref.id, label)) {
                                    resources.getString(R.string.route_converted_sketch, label)
                                } else {
                                    resources.getString(R.string.route_convert_sketch_failed)
                                }
                            snackbar.showSnackbar(message)
                        }
                    },
                    onDownloadAround = { ref, label ->
                        tracks.onMapTap(null)
                        scope.launch {
                            val path = tracks.corridorPath(ref)
                            if (path.size >= 2) maps.openCorridor(label, path, vm.state.value.stack)
                        }
                    },
                    onDismiss = { tracks.onMapTap(null) },
                    profileOf = tracks::profileOf,
                    onHeight = { tappedSheetHeight = it },
                    photos =
                        tappedWaypointId?.let { id ->
                            SheetPhotos(
                                photos = tappedPhotos,
                                onOpen = { index -> photoHost.open(id, index) },
                                onAdd = { photoHost.add(id) },
                            )
                        },
                )
            }
            if (received != null && waypointDraft == null && !goToUi.previewing) {
                ReceivedHost(
                    received = received,
                    text = receivedText,
                    from = navPosition?.let { it.lat to it.lon } ?: controller.lastPosition(),
                    tracks = tracks,
                    navigation = navigation,
                    snackbar = snackbar,
                    onSave = { prefill -> waypointDraft = WaypointDraft(null, prefill.lat to prefill.lon, prefill) },
                    onSearchWords = onSearchWords,
                )
            }
            if (showAltitude) {
                AltitudeDialog(
                    status = altitudeStatus,
                    onCalibrate = altitude::calibrate,
                    onDismiss = { showAltitude = false },
                )
            }
            watchDraft?.let { ref ->
                val waypoint = library?.waypoints?.firstOrNull { it.id == ref.id }
                val current = alertUi.watches.firstOrNull { it.waypointId == ref.id }
                WatchDialog(
                    name = waypoint?.name,
                    currentRadius = current?.radiusMeters,
                    watched = current != null,
                    onConfirm = { radius ->
                        watchDraft = null
                        alerts.watch(ref.id, radius)
                    },
                    onDisable = {
                        watchDraft = null
                        alerts.unwatch(ref.id)
                    },
                    onDismiss = { watchDraft = null },
                )
            }
            // « Aller vers ce point » of a waypoint: the start sheet, the way drawn behind it (P30.3, variant C).
            // « Heure de demi-tour » (P41.6.7): opened by the band or by « Détails » of a notification.
            entrustDraft?.let { draft ->
                EntrustSheet(
                    initial = draft,
                    watchers = outing.watchers(shareUi),
                    nowMs = System.currentTimeMillis(),
                    serverUp = serverUp(shareUi),
                    withReturn = outing::withReturn,
                    onSend = {
                        outing.entrust(it)
                        entrustDraft = null
                    },
                    onDismiss = { entrustDraft = null },
                )
            }
            val mineShown = myOuting
            if (outingSheet && mineShown != null) {
                MyOutingSheet(
                    mine = mineShown,
                    onFinish = {
                        outing.finish()
                        outingSheet = false
                    },
                    onChangeReturn = outing::changeReturn,
                    onCancel = {
                        outing.cancel()
                        outingSheet = false
                    },
                    onOtherWatcher = {
                        outingSheet = false
                        openEntrust()
                    },
                    onDismiss = { outingSheet = false },
                )
            }
            val turnShown = turnUi ?: returnTurn
            if (turnSheet && turnShown != null) {
                TurnaroundSheet(
                    turn = turnShown,
                    choices = TurnChoices.of(appSettings.alerts),
                    pace = LocalWalkPace.current,
                    onChange = navigation::setTurnChoices,
                    onDismiss = { turnSheet = false },
                )
            }
            if (goToUi.previewing) {
                GoToStartSheet(
                    ui = goToUi,
                    onChoose = navigation::choose,
                    onGo = navigation::go,
                    onDismiss = navigation::cancelStart,
                    turn = turnPreview,
                )
            }
            waypointDraft?.let { draft ->
                WaypointDraftWindow(
                    draft = draft,
                    library = library,
                    photos = photos,
                    photoHost = photoHost,
                    controller = controller,
                    tracks = tracks,
                    navigation = navigation,
                    onSaved = { scope.launch { snackbar.showSnackbar(resources.getString(R.string.waypoint_saved)) } },
                    onClose = { waypointDraft = null },
                    onReceivedSaved = { received?.dismiss() },
                )
            }
            PhotoHostWindows(
                host = photoHost,
                vm = photos,
                waypointOf = { id ->
                    library?.waypoints?.firstOrNull { it.id == id }?.let { w ->
                        PhotoWaypoint(w.name ?: resources.getString(R.string.tracks_unnamed), w.lat, w.lon)
                    }
                },
                onShowOnMap = { photo, waypoint ->
                    // The cone of the photo, the map saying 17 at least (§ 7, § 8).
                    val lat = photo.originLat ?: waypoint.lat
                    val lon = photo.originLon ?: waypoint.lon
                    val minZoom = mapping.toCameraZoom(CONE_SHOWN_ZOOM)
                    controller.flyTo(lat, lon, maxOf(controller.liveCamera.zoom, minZoom))
                },
                newWaypointName = { resources.getString(R.string.waypoint_title_new) },
            )
            if (showRecordStart) {
                // One dialog (P29.5): the activity (« Demander l'activité »), the name and the precision of the points.
                RecordStartDialog(
                    initialProfile = remember { recording.lastProfile() },
                    askActivity = appSettings.recorder.askActivity,
                    recentActivities = remember { recording.recentActivities() },
                    initialActivity =
                        remember {
                            recording.recentActivities().first().takeIf { recording.hasRecentActivity() }
                        },
                    onStart = { name, profile, activity ->
                        showRecordStart = false
                        activity?.let(recording::rememberActivity)
                        recording.startingFor(activity, profile)
                        val named =
                            activity?.let {
                                resources.getString(R.string.record_named, resources.getString(it.labelRes()), name)
                            }
                        startWithPermission(named ?: name, profile)
                    },
                    onDismiss = { showRecordStart = false },
                )
            }
            val recoverable = recordingUi.recoverable
            if (recoverable != null && !recoveryDismissed) {
                RecordingRecoveryDialog(
                    onResume = recording::resumeRecovered,
                    onKeep = recording::finishRecovered,
                    onDismiss = { recoveryDismissed = true },
                )
            }
            printUi.outcome?.let { outcome ->
                PrintOutcomeDialog(
                    outcome = outcome,
                    onDismiss = {
                        print.dismissOutcome()
                        // A saved PDF ends the print; after a failure the sheet stays to try again.
                        if (outcome is PrintOutcome.Exported) print.close()
                    },
                )
            }
            selectedMember?.let { id ->
                val member = shareUi.members.firstOrNull { it.id == id }
                if (member == null) {
                    share.select(null)
                } else {
                    val fix = member.fix
                    CompositionLocalProvider(
                        LocalScreenMessage provides { m ->
                            scope.launch { snackbar.showSnackbar(m) }
                        },
                    ) {
                        MemberSheet(
                            member = member,
                            state = PeerState.of(member, System.currentTimeMillis(), serverUp(shareUi)),
                            onShowOnMap =
                                fix?.let { f ->
                                    {
                                        share.select(null)
                                        controller.fitBounds(f.lat, f.lon, f.lat, f.lon)
                                    }
                                },
                            onGoTo =
                                fix?.takeIf { !member.isSelf }?.let { f ->
                                    {
                                        share.select(null)
                                        navigation.setTarget(NavTarget(f.lat, f.lon, member.name))
                                    }
                                },
                            onSaveTrail = {
                                share.saveTrail(member)
                                share.select(null)
                            },
                            onRemove = { share.removeMember(member.id) },
                            onDismiss = { share.select(null) },
                        )
                    }
                }
            }
            importPreview?.let { preview ->
                ImportDialog(preview = preview, onConfirm = vm::confirmImport, onDismiss = vm::dismissImport)
            }
        }
    }
}

/**
 * Composes [content] in a method of its own. With every function of P41 together, MapScreen passed the 64 KB of
 * bytecode a JVM method may hold (« Method too large »): its biggest blocks run in these, nothing changes on screen.
 */
@Composable
private fun Part(content: @Composable () -> Unit) = content()

/** [Part] for a block of the map's [Box] that places its children in it. */
@Composable
private fun BoxScope.BoxPart(content: @Composable BoxScope.() -> Unit) = content()

/** The figures of the screen grid, projected at each camera move: it reads the camera itself (P15.7, P36 review). */
@Composable
private fun LiveGridFigures(
    controller: MapController,
    lines: List<GridFigureLine>,
    frame: GridFigureFrame,
) {
    GridFigures(camera = controller.liveCamera, lines = lines, project = controller::latLonToScreen, frame = frame)
}

/** The size handle of the zone under the crosshair (P30.4): it reads the camera itself (P15.7, P36 review). */
@Composable
private fun LiveZoneSizeHandle(
    controller: MapController,
    zone: AvoidZone,
    onPreview: (Int) -> Unit,
    onResize: (Int) -> Unit,
) {
    ZoneSizeHandle(
        zone = zone,
        camera = controller.liveCamera,
        project = controller::latLonToScreen,
        unproject = controller::screenToLatLon,
        onPreview = onPreview,
        onResize = onResize,
    )
}

/**
 * « Cartes et calques » over the map (P34), out of [MapScreen] whose method had grown past the size the JVM allows: the
 * lines of the risk layer's sheet (P41.1.7.5) and « Selon le bulletin » of IGN Pentes (P41.1.8.3).
 */
@Composable
private fun MapsRootLayer(
    state: WorkState,
    maps: MapsViewModel,
    vm: MapViewModel,
    actions: MapsRootActions,
    currentZoom: Double,
    maxHeight: Dp,
    riskCentre: RiskBulletins.Centre?,
    avalanche: AvalancheMapViewModel,
    onOpenAvalancheSettings: () -> Unit,
    /** Above the bar: where the panel ends. */
    bottom: Dp,
    onPanelHeight: (Int) -> Unit,
) {
    val minSlope by avalanche.minSlope.collectAsStateWithLifecycle()
    val bulletinsOn by avalanche.enabled.collectAsStateWithLifecycle()
    Box(
        modifier =
            Modifier.fillMaxSize().clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { maps.close() },
    )
    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
        MapsRootPanel(
            state = state,
            maps = maps,
            vm = vm,
            actions = actions,
            currentZoom = currentZoom,
            maxHeight = maxHeight,
            riskLine =
                riskCentre?.summary?.let { summary ->
                    RiskSheetLine(
                        title =
                            stringResource(
                                R.string.bulletin_sheet_title,
                                RiskSummary.ofMassif(summary.name),
                            ),
                        subtitle =
                            stringResource(
                                R.string.risk_sheet_line_sub,
                                riskLevelsText(summary.split),
                                RISK_DAY.format(summary.issued),
                                RISK_TIME.format(summary.issued),
                            ),
                        onClick = { avalanche.openBulletin(summary.massif, fromSheet = true) },
                    )
                },
            minSlopeLine = MinSlopeLine(minSlope, avalanche::setMinSlope),
            onBulletinOpacity =
                { id: String, on: Boolean ->
                    vm.setBulletinOpacity(id, on)
                    // Without a key, Réglages ▸ Avalanche first (spec § 5.3).
                    if (on && !avalanche.hasKey) onOpenAvalancheSettings()
                }.takeIf { bulletinsOn },
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = bottom)
                    .onSizeChanged { onPanelHeight(it.height) },
        )
    }
}

/**
 * « Conditions d'affichage » of [layer] (P20): the zoom and the ground under the centre follow the camera, read here so
 * that a pan recomposes the panel alone (P15.7, P36 review).
 */
@Composable
private fun BoxScope.ConditionsPanelLayer(
    controller: MapController,
    layer: LayerConfig,
    mapping: ZoomMapping,
    maps: MapsViewModel,
    vm: MapViewModel,
    tracks: TracksViewModel,
    avalanche: AvalancheMapViewModel,
    sketch: SketchViewModel,
    onOpenAvalancheSettings: () -> Unit,
    /** Where the panel stands: above the bar ([aboveBarPanel]). */
    place: Modifier,
    onHeight: (Int) -> Unit,
) {
    val sources by maps.sources.collectAsStateWithLifecycle()
    val camera = controller.liveCamera
    val name =
        sources.firstOrNull { it.id == layer.sourceId }?.name
            ?: stringResource(R.string.layers_missing_source, layer.sourceId)
    val panelModifier = place.onHeightForChrome(onHeight)
    // « Zone du calque » in place of the panel (P41.2.3): ← comes back to it.
    var zoneOpen by rememberSaveable(layer.id) { mutableStateOf(false) }
    // Each reduced to its band (question 9 of the test version), until closed; « Zone du calque » opens unfolded.
    var conditionsFolded by rememberSaveable(layer.id) { mutableStateOf(false) }
    var zoneFolded by rememberSaveable(layer.id, zoneOpen) { mutableStateOf(false) }
    if (zoneOpen) {
        ZoneSheetLayer(
            controller,
            layer,
            name,
            vm,
            sketch,
            onBack = { zoneOpen = false },
            onClose = maps::closeConditions,
            modifier = panelModifier,
            fold = PanelFold(zoneFolded, { zoneFolded = it }),
        )
        return
    }
    val bulletinsOn by avalanche.enabled.collectAsStateWithLifecycle()
    val riskStamp by avalanche.stamp.collectAsStateWithLifecycle()
    // What the bulletin of the massif at the centre says of the snow, under « Neige du bulletin » (P41.1.8.3).
    val snowBulletin by produceState<SnowBulletin?>(
        null,
        camera.lat,
        camera.lon,
        layer.displaySnowLine,
        riskStamp,
    ) {
        if (!layer.displaySnowLine) {
            value = null
            return@produceState
        }
        delay(CENTER_ELEVATION_DELAY_MS)
        val centre = avalanche.centre(camera.lat, camera.lon)
        val summary = centre?.summary
        value =
            summary?.let {
                SnowBulletin(
                    massif = it.name,
                    day = RISK_DAY.format(it.issued),
                    north = centre.snow?.northLimit,
                    south = centre.snow?.southLimit,
                )
            }
    }
    // The ground under the centre of the map, marked on the elevation bar once the map stops moving.
    val centerElevation by produceState<Double?>(null, camera.lat, camera.lon) {
        delay(CENTER_ELEVATION_DELAY_MS)
        value = tracks.terrainElevation(camera.lat, camera.lon)
    }
    // Its slope and aspect, marked on the slope bar and the rose (P41.1), from the same elevation tiles.
    val centerTerrain by produceState<TerrainPoint?>(null, camera.lat, camera.lon) {
        delay(CENTER_ELEVATION_DELAY_MS)
        value = tracks.terrainSlope(camera.lat, camera.lon)
    }
    DisplayConditionsPanel(
        layer = layer,
        name = name,
        currentZoom = mapping.toTileZoom(camera.zoom),
        centerElevation = centerElevation,
        centerTerrain = centerTerrain,
        onZoomRange = { min, max -> vm.setZoomRange(layer.id, min, max) },
        onElevationRange = { min, max, logic -> vm.setElevationRange(layer.id, min, max, logic) },
        onSlopeRange = { min, max -> vm.setSlopeRange(layer.id, min, max) },
        onAspects = { aspects -> vm.setAspects(layer.id, aspects) },
        onClose = maps::closeConditions,
        snowOffered = bulletinsOn,
        snowBulletin = snowBulletin,
        onSnowLine = { on ->
            vm.setSnowLine(layer.id, on)
            // Without a key, Réglages ▸ Avalanche first (spec § 5.3).
            if (on && !avalanche.hasKey) onOpenAvalancheSettings()
        },
        onOpenZone = { zoneOpen = true },
        onZone = { vm.setZone(layer.id, it) },
        onSeason = { vm.setSeason(layer.id, it) },
        modifier = panelModifier,
        fold = PanelFold(conditionsFolded, { conditionsFolded = it }),
    )
}

/**
 * « Zone du calque » of [layer] (P41.2.3): the countries near the centre of the map when it opens first, then all of
 * them in alphabetical order; the zones of Croquis; and over the map, the contour of the Croquis zone chosen.
 */
@Composable
private fun BoxScope.ZoneSheetLayer(
    controller: MapController,
    layer: LayerConfig,
    name: String,
    vm: MapViewModel,
    sketch: SketchViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier,
    fold: PanelFold,
) {
    val countryNames = remember { CountryNames() }
    val countries by produceState(emptyList<String>(), layer.id) {
        val centre = controller.liveCamera
        val ticked = layer.displayZone?.takeIf { it.kind == ZoneKind.COUNTRY }?.ids.orEmpty()
        value =
            withContext(Dispatchers.Default) {
                val world = CountryMap.WORLD
                val near = world.nearby(centre.lat, centre.lon, ZONE_NEAR_KM).map { it.first }
                (ticked + near + countryNames.sorted(world.codes)).distinct()
            }
    }
    val sketches by sketch.sketches.collectAsStateWithLifecycle()
    val sketchZones = remember(sketches) { SketchZones.of(sketches) }
    val zone = layer.displayZone
    val form = zone?.form?.takeIf { zone.kind == ZoneKind.FORM }
    if (form != null) {
        ZoneFormOverlay(
            form = form,
            style = sketchZones.firstOrNull { it.form == form },
            camera = controller.liveCamera,
            project = controller::latLonToScreen,
        )
    }
    LayerZoneSheet(
        zone = zone,
        name = name,
        countries = countries,
        countryNames = countryNames,
        sketchZones = sketchZones,
        onZone = { vm.setZone(layer.id, it) },
        onBack = onBack,
        onClose = onClose,
        modifier = modifier,
        fold = fold,
    )
}

/** The countries this near the centre of the map come first in the tab Pays (P41.2.3). */
private const val ZONE_NEAR_KM = 300.0

/**
 * The frame of the print, fixed on the ground: it reads the camera itself, so a move recomposes it alone (P15.7). While
 * it is placed, a finger moves it and two fingers zoom the map.
 */
@Composable
private fun PrintFrameLayer(
    controller: MapController,
    ui: PrintUi,
    print: PrintViewModel,
) {
    if (ui.alongTrack) {
        val pages = remember(ui.plan) { ui.plan?.pageCorners().orEmpty() }
        PrintPagesOverlay(camera = controller.liveCamera, pages = pages, project = controller::latLonToScreen)
        return
    }
    PrintFrameOverlay(
        camera = controller.liveCamera,
        template = ui.template,
        centerLat = ui.centerLat,
        centerLon = ui.centerLon,
        project = controller::latLonToScreen,
        unproject = controller::screenToLatLon,
        onMove = if (ui.stage == PrintStage.FRAME) print::moveFrame else null,
        onZoom = { factor ->
            val c = controller.liveCamera
            controller.moveTo(c.copy(zoom = c.zoom + ln(factor.toDouble()) / ln(2.0)))
        },
    )
}

/**
 * The zone being saved, with its corners projected on the screen: it reads the camera itself (P15.7). A band around a
 * track or a route (P30.2) has no handles: its width is set in the panel.
 */
@Composable
private fun SaveAreaLayer(
    controller: MapController,
    area: SaveAreaUi,
    maps: MapsViewModel,
    shade: Boolean = true,
    handles: Boolean = true,
) {
    val corridor = area.corridor
    if (corridor != null) {
        if (shade) SaveCorridorOverlay(corridor, controller.liveCamera, controller::latLonToScreen)
        return
    }
    SaveAreaOverlay(
        selection = area.selection,
        camera = controller.liveCamera,
        project = controller::latLonToScreen,
        unproject = controller::screenToLatLon,
        onDrag = maps::dragCorner,
        shade = shade,
        handles = handles,
    )
}

/** What the exit dialog names, with the figures and the stop button of ToolMap's notification (P29.2). */
@Composable
private fun runningServices(
    recordingUi: RecordingUi,
    shareUi: ShareUi,
    alertUi: AlertUi,
): List<RunningService> {
    val formats = LocalFormats.current
    val recordingOn = recordingUi.phase != RecorderState.IDLE
    return buildList {
        if (recordingOn) {
            val paused = (recordingUi.phase == RecorderState.PAUSED)
            add(
                RunningService(
                    if (paused) RunningService.Kind.RECORDING_PAUSED else RunningService.Kind.RECORDING,
                    stringResource(if (paused) R.string.exit_recording_paused else R.string.exit_recording),
                    TrackFormat.duration(recordingUi.live.elapsedMillis) + " · " +
                        formats.distance(recordingUi.live.distanceMeters),
                    stringResource(R.string.background_stop_recording),
                ),
            )
        }
        if (shareUi.sharing) {
            val linked = shareUi.others.count { it.status == MemberStatus.DIRECT }
            add(
                RunningService(
                    RunningService.Kind.SHARING,
                    stringResource(R.string.exit_sharing),
                    pluralStringResource(R.plurals.share_notification_members, linked, linked),
                    stringResource(R.string.background_stop_sharing),
                ),
            )
        }
        val follow = alertUi.follow
        if (follow != null) {
            val name = follow.name ?: stringResource(R.string.tracks_unnamed)
            add(
                RunningService(
                    RunningService.Kind.ALERTS,
                    stringResource(R.string.exit_following),
                    follow.status?.let {
                        stringResource(R.string.exit_following_left, name, formats.distance(it.remainingMeters))
                    } ?: name,
                    stringResource(R.string.background_stop_following),
                ),
            )
        } else if (alertUi.watches.isNotEmpty()) {
            add(
                RunningService(
                    RunningService.Kind.ALERTS,
                    stringResource(R.string.exit_alerts),
                    pluralStringResource(
                        R.plurals.alert_service_watching,
                        alertUi.watches.size,
                        alertUi.watches.size,
                    ),
                    stringResource(R.string.background_stop_alerts),
                ),
            )
        }
    }
}

/** The sheet of « Enregistrer une zone »: « Enregistrer la zone » queues the download and says so. */
@Composable
private fun SaveAreaSheet(
    area: SaveAreaUi,
    liveTileZoom: Double,
    maps: MapsViewModel,
    vm: MapViewModel,
    onHelp: () -> Unit,
    modifier: Modifier,
) {
    val resources = LocalResources.current
    // Reduced to its band at the bottom edge (question 9 of the test version), until closed.
    var folded by rememberSaveable { mutableStateOf(false) }
    SaveAreaPanel(
        ui = area,
        currentTileZoom = liveTileZoom,
        maps = maps,
        fold = PanelFold(folded, { folded = it }),
        onSave = {
            val name =
                area.corridor?.let { resources.getString(R.string.sa_job_corridor, it.name) }
                    ?: resources.getString(R.string.sa_job_name, NameDates.format(System.currentTimeMillis()))
            when (maps.saveArea(name)) {
                null -> {
                    val ready = area.estimate as? ZoneEstimate.Ready
                    vm.notify(
                        R.string.sa_started,
                        tilesText(resources, ready?.missing ?: 0L),
                        formatBytes(ready?.bytes ?: 0L),
                    )
                    maps.close()
                }

                SaveRefusal.OFFLINE -> {
                    vm.notify(R.string.download_offline_warning)
                }

                SaveRefusal.NOTHING -> {
                    vm.notify(R.string.sa_no_maps)
                }
            }
        },
        onClose = maps::close,
        onHelp = onHelp,
        modifier = modifier,
    )
}

/**
 * « Effacer une zone… » of the storage screen: the frame opens once the map is laid out ([ready]), over [visible], as for
 * a save; the erasing done, back to the storage screen, which says what was erased (§ 2, `12-purge-fin.png`).
 */
@Composable
private fun PurgeAreaEffects(
    maps: MapsViewModel,
    ready: Boolean,
    open: Boolean,
    onOpenStorage: () -> Unit,
    visible: () -> ZoneShape.Rectangle?,
) {
    val asked by maps.purge.asked.collectAsStateWithLifecycle()
    val latestVisible by rememberUpdatedState(visible)
    LaunchedEffect(asked, ready) {
        if (asked != null && ready) {
            maps.close()
            latestVisible()?.let { maps.purge.open(it) }
            maps.refreshStorage()
        }
    }
    val latestOpen by rememberUpdatedState(open)
    val latestOnOpenStorage by rememberUpdatedState(onOpenStorage)
    LaunchedEffect(maps) {
        maps.purge.results.collect {
            if (latestOpen) {
                maps.purge.close()
                latestOnOpenStorage()
            }
        }
    }
}

/** The sheet of « Effacer une zone », its confirmation and its help. */
@Composable
private fun PurgeAreaSheet(
    maps: MapsViewModel,
    area: PurgeAreaUi,
    modifier: Modifier,
) {
    val figures by maps.storageFigures.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    var help by remember { mutableStateOf(false) }
    // Reduced to its band at the bottom edge (question 9 of the test version), until closed.
    var folded by rememberSaveable { mutableStateOf(false) }
    PurgeAreaPanel(
        ui = area,
        fold = PanelFold(folded, { folded = it }),
        freeBytes = figures?.freeBytes,
        onZooms = maps.purge::setZooms,
        onChecked = maps.purge::setChecked,
        onErase = { confirm = true },
        onClose = maps.purge::close,
        onHelp = { help = true },
        modifier = modifier,
    )
    if (confirm) {
        PurgeConfirmDialog(
            ui = area,
            onDismiss = { confirm = false },
            onConfirm = {
                confirm = false
                maps.purge.erase()
            },
        )
    }
    if (help) {
        HelpDialog(stringResource(R.string.purge_help_text), title = stringResource(R.string.purge_band)) {
            help = false
        }
    }
}

/** The frame of « Effacer une zone » (P41.15.2): the same overlay and handles as a save. */
@Composable
private fun PurgeAreaLayer(
    controller: MapController,
    area: PurgeAreaUi,
    maps: MapsViewModel,
    shade: Boolean = true,
    handles: Boolean = true,
) {
    SaveAreaOverlay(
        selection = area.selection,
        camera = controller.liveCamera,
        project = controller::latLonToScreen,
        unproject = controller::screenToLatLon,
        onDrag = maps.purge::dragCorner,
        shade = shade,
        handles = handles && area.progress == null,
    )
}

/** « Voir sur la carte » of a photo moves the map to this zoom at least, where the cones show (§ 8). */
internal const val CONE_SHOWN_ZOOM = 17.0

/** A waypoint being created at [at] or edited ([existing] = id and value). */
private class WaypointDraft(
    val existing: Pair<Long, Waypoint>?,
    val at: Pair<Double, Double>,
    /** Filled from a received text (P41.10.5): its label, the text, its altitude; saved, the marker goes. */
    val received: WaypointPrefillFromText? = null,
    /** The fields of a new waypoint made from an antenna (P41.12.5). */
    val prefill: Waypoint? = null,
)

/** The banner of a new version stays this long over the map (P31, variant D). */
private const val UPDATE_BANNER_MILLIS = 15_000L

/** A tap selects a vertex when it falls within this distance of it. */
private const val TAP_REACH_DP = 24f

/** Half the sign of an avoided zone and half the position dot or a stop, with a little room: closer, they hide it. */
private const val SIGN_CLEAR_DP = 28f

/** How often the position is read to keep the signs of the avoided zones clear of it. */
private const val SIGN_CLEAR_MS = 1_000L

/** The elevation of the map centre is looked up once the map has stood still this long (P20 panel). */
private const val CENTER_ELEVATION_DELAY_MS = 300L

/** Pause in the downloads after which the coverage overlay is drawn again (ADR-109). */
private const val COVERAGE_REFRESH_DELAY_MS = 1_000L

/** The one track, route or waypoint of a sheet, as the GPX writer takes it (« Partager », « Exporter »). */
private fun ItemRef.selection(): TrackSelection =
    when (kind) {
        ItemKind.TRACK -> TrackSelection(trackIds = listOf(id))
        ItemKind.ROUTE -> TrackSelection(routeIds = listOf(id))
        ItemKind.WAYPOINT -> TrackSelection(waypointIds = listOf(id))
    }

/** Free-hand strokes are thinned to this tolerance. */
private const val STROKE_TOLERANCE_DP = 4f

/** The frame takes this share of the room it is fitted in (P17, Q4). */
private const val PRINT_FIT_RATIO = 0.7

/** Two cameras this close show the same view: the one a print left is still there (about a centimeter on the ground). */
private const val SAME_VIEW_DEGREES = 1e-7
private const val SAME_VIEW_ZOOM = 1e-3

/** The narrowest a printed sketch is drawn while its print is framed, in map pixels (P28.11). */
private const val PRINT_SKETCH_MIN_PX = 1.5

/** Room taken by the band of chips above and the buttons below the frame when fitting the zoom, in dp. */
private const val PRINT_FIT_RESERVE_DP = 220.0
private const val PRINT_MIN_FIT_DP = 120.0

/**
 * Above the confirmation sheet, the room kept clear of the frame: the info boxes at the top, the bottom bar and its
 * credits, the column of zoom buttons on each side (to stay centred); then the wait for the sheet to take its height.
 */
private const val PRINT_CONFIRM_TOP_DP = 96.0
private const val PRINT_CONFIRM_BOTTOM_DP = 110.0
private const val PRINT_CONFIRM_SIDE_DP = 72.0
private const val PRINT_CONFIRM_SETTLE_MS = 150L
private const val PRINT_CONFIRM_GAP_DP = 12.0

/** The highest top of the bulletin sheet, under the banner of the risk layer (spec P41 § 5.6, aperçu `06-bulletin`). */
private val BULLETIN_SHEET_TOP = 370.dp
private val BULLETIN_SHEET_MIN = 200.dp

/** Room left over a tool panel at the top of the screen, for the pill of the route figures (P29.10). */
private val TOOL_PANEL_TOP_ROOM = 140.dp
private val TOOL_PANEL_MIN_HEIGHT = 200.dp

/** The right edge of a part of the top in the root, in pixels; 0 while it shows nothing. */
private fun LayoutCoordinates.rightIfShown(): Int =
    if (size.width > 0 && size.height > 0) boundsInRoot().right.roundToInt() else 0

/** The bottom edge of a part of the top in the root, in pixels; 0 while it shows nothing. */
private fun LayoutCoordinates.bottomIfShown(): Int =
    if (size.width > 0 && size.height > 0) boundsInRoot().bottom.roundToInt() else 0

/** The least height of a panel of the map above the bar (that of the panels of the bar, [menuMaxHeight]). */
private val MAP_PANEL_MIN_HEIGHT = 160.dp

/**
 * Which panel of the map is open, the one whose height lifts the credits: « Conditions d'affichage », that of a data
 * layer, « Légende ».
 */
private const val MAP_PANEL_CONDITIONS = 0
private const val MAP_PANEL_DATA = 1
private const val MAP_PANEL_LEGEND = 2

/**
 * The room of the centre given to the camera, [top] and [bottom] px of the map: that of the panel of a tool which moves
 * the centre ([shifted]: measured, and leaving the map room enough), else none. Until that panel is measured ([measured]
 * false: two images after a screen is made anew), the room [kept] from before it (essai du 2026-12-15, R1).
 */
internal fun centreInsets(
    measured: Boolean,
    shifted: Boolean,
    top: Int,
    bottom: Int,
    kept: IntArray,
): Pair<Int, Int> =
    when {
        !measured -> kept[0] to kept[1]
        shifted -> top to bottom
        else -> 0 to 0
    }

/** Below this much map between the top boxes and a tool panel, the centre point stays in the middle of the screen. */
private val CENTRE_MIN_ROOM = 96.dp

/** The figures of the UTM grid keep this far from the edge of the screen and from the boxes (variant A, 2026-10-28). */
private val FIGURE_MARGIN = 5.dp

/**
 * The bottom of the map left free for the numbers of the massifs, in pixels from the top of the map: the top of the
 * panel of a tool when one is shown ([toolTop]), else the top of the bar ([barTop], 0 before it is measured), else
 * [fallback].
 */
internal fun riskNumbersBottom(
    barTop: Int,
    toolTop: Int?,
    fallback: Float,
): Float {
    val bar = if (barTop > 0) barTop.toFloat() else fallback
    return if (toolTop != null) minOf(bar, toolTop.toFloat()) else bar
}

/** The margin of the numbers of the massifs at the edges of the free map (6 dp in aperçu `10-massifs`). */
private val RISK_NUMBER_MARGIN = 6.dp

private const val METERS_PER_DEGREE_OF_LATITUDE = 111_320.0

/** The screen as a rectangle of the index of the data layers. */
private fun ZoneShape.Rectangle.toBox() = LonLatBox(west, south, east, north)

/**
 * The style wanted for [stack]: data layers carry the generation of their data, so that new quiet zones, levels
 * computed or ARCEP tiles downloaded on demand are asked again (P41.13.2, P41.12.6). The avalanche risk follows its
 * bulletins ([risk], P41.1.7), the layers their season ([today], P41.2.4), and « Tout en rouge » draws every map in
 * negative ([negative], P41.16). The sun layer « Ombre du soleil » draws the shadow of now, seen from the centre of
 * the [camera] (relief spec § 13); while the « Soleil et vue » tool is open ([reliefOpen]) the tool draws its own, at
 * the time of its slider, and the layer comes back to now when it closes.
 */
@Composable
private fun desiredStyle(
    vm: MapViewModel,
    stack: LayerStack,
    sources: List<TileSource>,
    mapping: ZoomMapping,
    darkening: Float,
    quietGeneration: Long,
    risk: RiskTiles,
    today: LocalDate?,
    negative: Boolean,
    camera: CameraState,
    reliefOpen: Boolean,
): List<AppliedLayer> {
    val networkGeneration = vm.networkWork.state.collectAsStateWithLifecycle().value.generation
    val sunShown = !reliefOpen && stack.layers.any { it.sourceId == DataLegend.SUN_SOURCE_ID && it.visible }
    val sunQuery = rememberSunQuery(sunShown, camera.lat, camera.lon)
    return remember(
        stack,
        sources,
        mapping,
        darkening,
        quietGeneration,
        networkGeneration,
        risk,
        today,
        negative,
        sunQuery,
    ) {
        val generation = { id: String ->
            when (id) {
                DataSet.QUIET_ZONES.sourceId -> quietGeneration
                DataSet.NETWORK.sourceId -> networkGeneration
                else -> 0L
            }
        }
        StackToStyle.desired(stack, mapping, darkening, generation, risk, today, negative, sunQuery) { id ->
            sources.any { it.id == id }
        }
    }
}

/**
 * The quiet zones of the screen (P41.13): asked while their layer is drawn (P41.13.1, spec § 3.5), at each stop of the
 * [camera], the service being asked at most once a day for each cell of the index; the alert on entry follows the
 * switch of the top quiet layer of the [stack], shown or not (P41.13.5); a tap on a zone opens its sheet.
 */
@Composable
private fun QuietZoneEffects(
    controller: MapController,
    vm: MapViewModel,
    alerts: AlertController,
    stack: LayerStack,
    sections: List<LegendSection>,
    camera: Any?,
    from: () -> Pair<Double, Double>?,
) {
    val quietShown = sections.any { it.dataSet == DataSet.QUIET_ZONES }
    LaunchedEffect(quietShown, camera) {
        if (quietShown) controller.visibleArea()?.let { vm.refreshQuietZones(it.toBox()) }
    }
    val quietAlertOn =
        stack.layers
            .firstOrNull { it.sourceId == DataSet.QUIET_ZONES.sourceId }
            ?.let { QuietParams.alert(DataParams.parse(it.dataParams)) } == true
    LaunchedEffect(quietAlertOn) { alerts.setQuietAlert(quietAlertOn) }
    QuietZoneTaps(controller, vm, sections.firstOrNull { it.dataSet == DataSet.QUIET_ZONES }?.params, from)
}

/**
 * A tap on a quiet zone drawn with the settings [params] of the top quiet layer opens its sheet (P41.13.2, spec § 3.4,
 * § 5.3); [from] gives the position of the user, when known.
 */
@Composable
private fun QuietZoneTaps(
    controller: MapController,
    vm: MapViewModel,
    params: DataParams?,
    from: () -> Pair<Double, Double>?,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var tapped by remember { mutableStateOf<Pair<QuietZone, QuietZoneFacts>?>(null) }
    SideEffect {
        controller.onDataTap = { lat, lon ->
            if (params != null) {
                scope.launch {
                    val zone = vm.quietZoneAt(lat, lon, params) ?: return@launch
                    val (names, time) = vm.quietFacts(lat, lon)
                    val month = QuietParams.month(params) ?: LocalDate.now().monthValue
                    val day = time?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate() }
                    tapped = zone to QuietZoneFacts(month, names, day, from())
                }
            }
        }
    }
    tapped?.let { (zone, facts) ->
        QuietZoneSheet(
            zone = zone,
            facts = facts,
            onOpenPage = { page ->
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(page)))
                } catch (e: ActivityNotFoundException) {
                    // No browser on the phone: the menu does nothing.
                    Problems.expected("donnees.quietude.page", e)
                }
            },
            onDismiss = { tapped = null },
        )
    }
}

/**
 * The antennas of the « Réseau mobile » layer drawn with [params] (P41.12.5, spec § 4.7): from zoom 13, those of the
 * screen, again when the camera stops; hidden by the switch of « Réseau affiché » and in the ARCEP mode. A tap opens
 * the sheet of the support (aperçu 06-fiche-antenne).
 */
@Composable
private fun AntennaEffects(
    controller: MapController,
    vm: MapViewModel,
    params: DataParams?,
    camera: CameraState,
    from: () -> Pair<Double, Double>?,
    navigation: NavigationViewModel,
    alerts: AlertController,
    tracks: TracksViewModel,
    onCreateWaypoint: (Waypoint) -> Unit,
) {
    val context = LocalContext.current
    val sim = remember { NetworkParams.operatorOfSim(simOperator(context)) }
    val shown = params?.takeIf { NetworkParams.antennas(it) }?.let { NetworkParams.operatorShown(it, sim) }
    val near = camera.zoom >= AntennaLayers.MIN_ZOOM
    LaunchedEffect(shown, near, camera) {
        val area = controller.visibleArea()
        val sites = if (shown != null && near && area != null) vm.antennasIn(area.toBox()) else emptyList()
        controller.showAntennas(AntennaSummary.geoJson(sites, shown ?: NetworkParams.Operator.ALL))
    }
    val scope = rememberCoroutineScope()
    var tapped by remember { mutableStateOf<Pair<AntennaSite, LocalDate?>?>(null) }
    SideEffect { controller.onAntennaTap = { id -> scope.launch { tapped = vm.antennaSite(id) } } }
    // « Alerte de proximité »: alerts follow waypoints, so the antenna becomes one once the radius is confirmed.
    var watching by remember { mutableStateOf<Waypoint?>(null) }
    watching?.let { waypoint ->
        WatchDialog(
            name = waypoint.name,
            currentRadius = null,
            watched = false,
            onConfirm = { radius ->
                watching = null
                scope.launch { alerts.watch(tracks.createWaypoint(waypoint), radius) }
            },
            onDisable = { watching = null },
            onDismiss = { watching = null },
        )
    }
    val (site, fileDate) = tapped ?: return
    val text = antennaText(site, shown ?: NetworkParams.Operator.ALL, fileDate)
    val waypoint = Waypoint(site.lat, site.lon, name = text.title, desc = text.description)
    AntennaSheet(
        site = site,
        text = text,
        from = from(),
        onGoTo = {
            tapped = null
            navigation.askTarget(NavTarget(site.lat, site.lon, text.title, null))
        },
        onWatch = {
            tapped = null
            watching = waypoint
        },
        onCreateWaypoint = {
            tapped = null
            onCreateWaypoint(waypoint)
        },
        onDismiss = { tapped = null },
    )
}

/** What the sections of the risk and of IGN Pentes « selon le bulletin » show and do (slope spec § 5.12). */
private class RiskFacts(
    val centre: RiskBulletins.Centre?,
    val minSlope: Int,
    val actions: LegendActions,
)

/**
 * The « Légende » panel (spec § 3.6), with the dates and the network of the centre of the screen, the bulletin of its
 * massif ([risk]) and the shadow of the sun layer.
 */
@Composable
private fun BoxScope.LegendLayer(
    controller: MapController,
    vm: MapViewModel,
    legendSections: List<LegendSection>,
    state: WorkState,
    quietGeneration: Long,
    risk: RiskFacts,
    onClose: () -> Unit,
    /** Where the panel stands: above the bar ([aboveBarPanel]). */
    place: Modifier,
    /** The tiles of the shadow: « Altitudes manquantes ici » of the sun layer (relief spec § 13). */
    relief: ReliefViewModel,
    mapping: ZoomMapping,
    /** The panel reduced to its band (question 9 of the test version). */
    fold: PanelFold,
    onHeight: (Int) -> Unit,
) {
    val context = LocalContext.current
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val sim = remember { NetworkParams.operatorOfSim(simOperator(context)) }
    // The date of the zones of the screen (spec § 5.5): read again when zones are stored or the camera stops.
    val quietDate by produceState<LocalDate?>(null, quietGeneration, state.camera) {
        value =
            controller.visibleArea()?.let { vm.quietDataTime(it.toBox()) }?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
            }
    }
    val networkGeneration = vm.networkWork.state.collectAsStateWithLifecycle().value.generation
    val network by produceState(NetworkFacts(), state.camera, networkGeneration) {
        value = vm.networkFacts(state.camera.lat, state.camera.lon)
    }
    // The shadow tile at the centre, at the zoom MapLibre asks, read again when a tile is left undrawn.
    val missingTiles by relief.missingTiles.collectAsStateWithLifecycle()
    val sunMissing =
        missingTiles > 0 &&
            relief.missingAt(state.camera.lat, state.camera.lon, mapping.requestedTileZoom(state.camera.zoom))
    val sun =
        rememberSunFacts(
            legendSections.any { it.kind == LegendKind.SUN },
            state.camera.lat,
            state.camera.lon,
            sunMissing,
        )
    val facts =
        LegendFacts(
            antennasDate = network.antennasDate,
            arcepDate = network.arcepDate,
            networkHere = network.computedHere,
            arcepHere = network.arcepHere,
            quietDate = quietDate,
            sim = sim,
            riskCentre = risk.centre,
            minSlope = risk.minSlope,
            sun = sun,
        )
    LegendPanel(
        sections = legendSections,
        favoriteName = favorites.firstOrNull { it.matches(state.stack) }?.name,
        facts = facts,
        onClose = onClose,
        actions = risk.actions,
        modifier = place.onHeightForChrome(onHeight),
        fold = fold,
    )
}

/** « Zones affichées » of a quiet zones [layer] (P41.13.2, aperçu 08-zones-affichees), at the bottom of the map. */
@Composable
private fun BoxScope.DataSettingsLayer(
    layer: LayerConfig,
    vm: MapViewModel,
    maps: MapsViewModel,
    camera: CameraState,
    generation: Long,
    /** Where the panel stands: above the bar ([aboveBarPanel]). */
    place: Modifier,
    controller: MapController,
    onHeight: (Int) -> Unit,
) {
    val panelModifier = place.onHeightForChrome(onHeight)
    // Reduced to its band (question 9 of the test version), until closed.
    var folded by rememberSaveable(layer.id) { mutableStateOf(false) }
    val fold = PanelFold(folded, { folded = it })
    val sources by vm.sources.collectAsStateWithLifecycle()
    if (DataLayers.dataSetOf(sources.firstOrNull { it.id == layer.sourceId }) == DataSet.NETWORK) {
        val context = LocalContext.current
        val sim = remember { NetworkParams.operatorOfSim(simOperator(context)) }
        val work by vm.networkWork.state.collectAsStateWithLifecycle()
        val offline by vm.networkWork.offlineMode.collectAsStateWithLifecycle()
        val network by produceState(NetworkFacts(), camera, work.generation) {
            value = vm.networkFacts(camera.lat, camera.lon)
        }
        val params = DataParams.parse(layer.dataParams)
        // « Pas de carte de l'ARCEP ici » and its weight, in the ARCEP mode only (aperçu 04-reseau-affiche-arcep).
        val arcepMode = NetworkParams.mode(params) == NetworkParams.Mode.ARCEP
        // Read again when the map is ready: after a change of theme the screen is made anew, the camera unchanged.
        val area = remember(camera, controller.isReady) { controller.visibleArea()?.toBox() }
        val estimate by produceState<Pair<Int, Long>?>(null, area, arcepMode, work.generation) {
            value =
                area?.takeIf { arcepMode }?.let {
                    withContext(Dispatchers.IO) { vm.networkWork.arcepEstimate(it) }
                }
        }
        NetworkSettingsPanel(
            params = params,
            sim = sim,
            facts = network,
            arcepNotice =
                estimate?.takeIf { (!network.arcepHere || work.running != null) && it.first > 0 }?.let { (n, bytes) ->
                    {
                        ArcepDownloadNotice(
                            tiles = n,
                            bytes = bytes,
                            offline = offline,
                            running = work.running,
                            onDownload = { area?.let(vm.networkWork::downloadArcep) },
                            failure = work.failure?.takeIf { it == NetworkWork.Failure.ARCEP },
                        )
                    }
                },
            onParams = { vm.setDataParams(layer.id, it) },
            onClose = maps::closeConditions,
            modifier = panelModifier,
            fold = fold,
        )
        return
    }
    var facts by remember { mutableStateOf<Pair<Map<Int, String>, Long?>>(emptyMap<Int, String>() to null) }
    LaunchedEffect(generation, camera) { facts = vm.quietFacts(camera.lat, camera.lon) }
    QuietSettingsPanel(
        params = DataParams.parse(layer.dataParams),
        practices = facts.first.map { (id, name) -> QuietPractice(id, name) },
        dataDate = facts.second?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate() },
        onParams = { vm.setDataParams(layer.id, it) },
        onClose = maps::closeConditions,
        modifier = panelModifier,
        fold = fold,
    )
}

/**
 * « Vers le départ · 5,20 km · 2 h 23 » of « Revenir par le même chemin » (P41.7): the way back that « Retour au
 * départ » follows ([RecordingUi.wayBack]), walked back at the pace of the times on foot (its climbs become descents);
 * while it is followed, what is left of it, as its panel says. `null` before 2 points and 50 m.
 */
@Composable
private fun returnLine(
    ui: RecordingUi,
    follow: FollowUi?,
    pace: PaceModel,
): String? {
    if (ui.phase == RecorderState.IDLE || ui.whole.pointCount < 2) return null
    val left = ReturnLeft.of(ui.wayBack, follow?.takeIf { it.returning }?.status) ?: return null
    val back = pace.walkMillis(left.meters, left.descent, left.ascent)
    return stringResource(
        R.string.position_return_sub,
        LocalFormats.current.distance(left.meters),
        TrackFormat.duration(back),
    )
}

/**
 * At the opening of the sheet of a waypoint, the map slides (short animation, same zoom) to put the waypoint in the
 * middle of the band between the boxes at the top and the top of the sheet ([top] to [bottom] px of the view), so that
 * the sheet hides neither it nor its cones (`docs/specs/waypoint-photos.md` § 7, P41.14.4). Once per waypoint, and
 * again when its cones come, so that they are framed with it.
 */
@Composable
private fun TappedSlideEffect(
    controller: MapController,
    id: Long?,
    point: Pair<Double, Double>?,
    top: Int,
    sheetHeight: Int,
    size: IntSize,
) {
    val bottom = size.height - sheetHeight
    val ready = point != null && sheetHeight > 0 && size.width > 0 && bottom > top && controller.isReady
    // Again when the cones of the waypoint come, so that they are framed too.
    LaunchedEffect(id, ready, controller.coneCount) {
        if (point != null && ready) controller.slideToShow(point.first, point.second, top, bottom, size.width)
    }
}

/** The dialog of a waypoint created or edited from the map, with its photos (moved out of [MapScreen]: its size). */
@Composable
private fun WaypointDraftWindow(
    draft: WaypointDraft,
    library: TrackLibrary?,
    photos: PhotosViewModel,
    photoHost: PhotoHost,
    controller: MapController,
    tracks: TracksViewModel,
    navigation: NavigationViewModel,
    onSaved: () -> Unit,
    onClose: () -> Unit,
    /** A waypoint filled from a received text (P41.10.5) is saved: its marker goes. */
    onReceivedSaved: () -> Unit = {},
) {
    val resources = LocalResources.current
    val existingId = draft.existing?.first
    val savedPhotos by remember(existingId) {
        existingId?.let { photos.photos(it) } ?: flowOf(emptyList())
    }.collectAsStateWithLifecycle(emptyList())
    val draftPhotos = if (existingId == null) photoHost.pendingPhotos() else savedPhotos
    val defaultName =
        remember(draft) {
            val prefix = resources.getString(R.string.waypoint_default_prefix)
            val next = WaypointNames.nextNumber(library?.waypoints.orEmpty().map { it.name }, prefix)
            resources.getString(R.string.waypoint_default_name, prefix, next)
        }
    WaypointDialog(
        initial = draft.existing?.second,
        start = draft.at,
        defaultName = draft.received?.name ?: defaultName,
        center = { controller.liveCamera.let { it.lat to it.lon } },
        terrainElevation = tracks::terrainElevation,
        onSave = { waypoint ->
            onClose()
            tracks.saveWaypoint(draft.existing?.first, waypoint) { id -> photoHost.settlePending(photos, id) }
            if (draft.received != null) onReceivedSaved()
            onSaved()
        },
        onSaveAndGo = { waypoint ->
            onClose()
            tracks.saveWaypoint(draft.existing?.first, waypoint) { id -> photoHost.settlePending(photos, id) }
            if (draft.received != null) onReceivedSaved()
            navigation.setTarget(NavTarget(waypoint.lat, waypoint.lon, waypoint.name, waypoint.sym))
        },
        onDismiss = {
            onClose()
            photoHost.settlePending(photos, null)
        },
        photos = draftPhotos,
        onAddPhoto = { photoHost.add(draft.existing?.first ?: PhotoHost.NEW) },
        onOpenPhoto = { index -> draft.existing?.first?.let { photoHost.open(it, index) } },
        initialDescription = draft.received?.description.orEmpty(),
        initialAltitude = draft.received?.altitude,
        prefill = draft.prefill,
    )
}

/**
 * The network line of the centre point (P41.12.8, spec § 4.8), when the network layer is drawn: its classes, « Réseau
 * le plus proche » (the target of « Aller vers »), « Tous les opérateurs ici », « Calculer ici » and « Réseau affiché… ».
 */
@Composable
private fun centerNetwork(
    vm: MapViewModel,
    maps: MapsViewModel,
    sections: List<LegendSection>,
    controller: MapController,
    navigation: NavigationViewModel,
    snackbar: SnackbarHostState,
): CenterNetwork? {
    val section = sections.firstOrNull { it.dataSet == DataSet.NETWORK } ?: return null
    val context = LocalContext.current
    val sim = remember { NetworkParams.operatorOfSim(simOperator(context)) }
    val operator = NetworkParams.operatorShown(section.params, sim)
    val work by vm.networkWork.state.collectAsStateWithLifecycle()
    val offline by vm.networkWork.offlineMode.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val name = operatorName(operator)
    val target = stringResource(R.string.center_network_target, name)
    val none = stringResource(R.string.center_network_none, name)
    val words =
        mapOf(
            CoverageClass.GOOD to stringResource(R.string.network_class_good),
            CoverageClass.FAIR to stringResource(R.string.network_class_medium),
        )
    val hereText = stringResource(R.string.center_network_here, name, "%s")
    val camera = controller.liveCamera
    val box = remember(camera.lat, camera.lon) { controller.visibleArea()?.toBox() }
    val weight = box?.let { vm.networkWork.reliefEstimate(it).second } ?: 0L
    return CenterNetwork(
        facts = { lat, lon -> vm.centerNetwork(lat, lon, section.params, operator) },
        computeBytes = weight,
        computeEnabled = !offline && work.running == null && box != null,
        generation = work.generation,
        onNearest = {
            val c = controller.liveCamera
            scope.launch {
                val here = vm.centerNetwork(c.lat, c.lon, section.params, operator).classes[operator]
                val word = here?.let { words[it] }
                if (word != null) {
                    // Already « moyen » or better at the centre: said, without guidance (spec § 4.8).
                    snackbar.showSnackbar(hereText.replace("%s", word))
                    return@launch
                }
                val found = vm.nearestNetwork(c.lat, c.lon, section.params, operator)
                if (found == null) {
                    snackbar.showSnackbar(none)
                } else {
                    navigation.setTarget(NavTarget(found.lat, found.lon, target))
                }
            }
        },
        onCompute = { box?.let(vm.networkWork::computeHere) },
        onSettings = { maps.openDataSettings(section.layerId) },
    )
}
