package fr.toolmap

import android.content.Intent
import android.net.Uri
import android.os.BadParcelableException
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.core.content.IntentCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import fr.toolmap.R
import fr.toolmap.about.AboutScreen
import fr.toolmap.about.HelpSection
import fr.toolmap.alert.AlertController
import fr.toolmap.altitude.AltitudeController
import fr.toolmap.avalanche.AvalancheMapViewModel
import fr.toolmap.avalanche.FullBulletinScreen
import fr.toolmap.avalanche.RiskIntroDialog
import fr.toolmap.avalanche.openPage
import fr.toolmap.backup.BackupScreen
import fr.toolmap.backup.BackupViewModel
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.geo.CoordinateSystem
import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.geo.LonLatZoom
import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.geo.ZoomMapping
import fr.toolmap.core.layers.FavoritesExport
import fr.toolmap.core.layers.FavoritesFileCodec
import fr.toolmap.core.maps.OnlineCatalog
import fr.toolmap.core.night.RedNight
import fr.toolmap.core.p2p.RelayConfig
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.settings.ThemeMode
import fr.toolmap.core.sms.SmsText
import fr.toolmap.core.track.NameDates
import fr.toolmap.core.track.TrackImporter
import fr.toolmap.crash.CrashActivity
import fr.toolmap.crash.CrashReporter
import fr.toolmap.data.avalanche.BulletinTrial
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.data.hierarchy.HierarchyKeysCheck
import fr.toolmap.data.hierarchy.HierarchyOperationCheck
import fr.toolmap.data.hierarchy.OperationEndToEnd
import fr.toolmap.data.sortie.PaceRepository
import fr.toolmap.data.sources.SourceRepository
import fr.toolmap.data.tiles.OfflineMode
import fr.toolmap.data.tiles.TileLocation
import fr.toolmap.data.tiles.TileStats
import fr.toolmap.data.tracks.ItemKind
import fr.toolmap.data.tracks.ItemRef
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.data.weather.BarometerWatch
import fr.toolmap.data.weather.WeatherService
import fr.toolmap.debug.SpikeScreen
import fr.toolmap.download.DownloadScreen
import fr.toolmap.download.DownloadViewModel
import fr.toolmap.download.ZoneQueue
import fr.toolmap.draw.DrawViewModel
import fr.toolmap.map.MapScreen
import fr.toolmap.map.MapViewModel
import fr.toolmap.maps.AvailableMapsActions
import fr.toolmap.maps.AvailableMapsScreen
import fr.toolmap.maps.FavoritesImportViewModel
import fr.toolmap.maps.FavoritesShareViewModel
import fr.toolmap.maps.FavoritesToGroup
import fr.toolmap.maps.LocalToday
import fr.toolmap.maps.MapKeyDialog
import fr.toolmap.maps.MapsViewModel
import fr.toolmap.maps.ReceiveFavoritesSheet
import fr.toolmap.maps.ShareFavoritesScreen
import fr.toolmap.maps.rememberToday
import fr.toolmap.measure.MeasureViewModel
import fr.toolmap.multizoom.MultiZoomScreen
import fr.toolmap.multizoom.MultiZoomViewModel
import fr.toolmap.navigate.NavigationViewModel
import fr.toolmap.navigate.TurnaroundController
import fr.toolmap.operation.OperationFeature
import fr.toolmap.operation.OperationRequest
import fr.toolmap.outing.OutingController
import fr.toolmap.p2p.FileAuthStore
import fr.toolmap.p2p.FirebaseRelayFactory
import fr.toolmap.perf.EngineBench
import fr.toolmap.perf.PerfIntent
import fr.toolmap.photos.PhotosViewModel
import fr.toolmap.print.PrintViewModel
import fr.toolmap.received.ReceivedViewModel
import fr.toolmap.received.SheetTrace
import fr.toolmap.record.LocalWalkPace
import fr.toolmap.record.RecordingViewModel
import fr.toolmap.record.SortieDump
import fr.toolmap.record.WalkPace
import fr.toolmap.relief.ReliefMarksCheck
import fr.toolmap.relief.ReliefViewModel
import fr.toolmap.search.SearchScreen
import fr.toolmap.search.SearchViewModel
import fr.toolmap.settings.SettingsCategory
import fr.toolmap.settings.SettingsScreen
import fr.toolmap.settings.SettingsViewModel
import fr.toolmap.share.AlertLiftedDialog
import fr.toolmap.share.GroupAlertDialog
import fr.toolmap.share.ShareScreen
import fr.toolmap.share.ShareService
import fr.toolmap.share.ShareViewModel
import fr.toolmap.sketch.SketchViewModel
import fr.toolmap.smsshare.SharePositionScreen
import fr.toolmap.smsshare.SharePositionViewModel
import fr.toolmap.sources.UriReader
import fr.toolmap.storage.StorageMoveActivity
import fr.toolmap.storage.StorageScreen
import fr.toolmap.storage.StorageViewModel
import fr.toolmap.storage.TileMoves
import fr.toolmap.tracks.MapRequest
import fr.toolmap.tracks.TrackDetailScreen
import fr.toolmap.tracks.TracksScreen
import fr.toolmap.tracks.TracksViewModel
import fr.toolmap.tutorial.LocalTutorialTargets
import fr.toolmap.tutorial.TutorialLaunch
import fr.toolmap.tutorial.TutorialTargets
import fr.toolmap.ui.BackStack
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalAppSettings
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.RedNightWindow
import fr.toolmap.ui.theme.ToolMapTheme
import fr.toolmap.update.ShareAppScreen
import fr.toolmap.update.UpdateController
import fr.toolmap.update.UpdateTextsScreen
import fr.toolmap.update.WhatsNewScreen
import fr.toolmap.weather.BarometerScreen
import fr.toolmap.weather.PressureAlerts
import fr.toolmap.weather.WeatherTestTool
import fr.toolmap.wizard.SourceWizardScreen
import fr.toolmap.wizard.SourceWizardViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileDescriptor
import java.io.PrintWriter
import java.time.ZoneId
import javax.inject.Inject

/** The app's screens; swapped in place over the map, kept in a back stack (no navigation library, RS1). */
private enum class Screen {
    MAP,
    AVAILABLE,
    DOWNLOADS,
    STORAGE,
    DIAGNOSTICS,
    UPDATE_TEXTS,
    WIZARD,
    TRACKS,
    TRACK_DETAIL,
    SHARE,
    SETTINGS,
    SEARCH,
    BACKUP,
    ABOUT,
    MULTI_ZOOM,
    SHARE_FAVORITES,

    /** « Partager l'app » (P40.1). */
    SHARE_APP,

    /** « Nouveautés », a full page (P41.18.6). */
    WHATS_NEW,

    /** « Nouvelle opération » (P39.8). */
    OPERATION_NEW,

    /** The full bulletin of a massif (P41.1.7.5.2). */
    BULLETIN,

    /** « Baromètre » (P41.3.5): the curve of the sea-level pressure, from the positioning panel. */
    BAROMETER,

    /** « Partager ma position » (P41.9.3). */
    SHARE_POSITION,
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var repository: SourceRepository

    @Inject
    lateinit var tileStats: TileStats

    @Inject
    lateinit var offlineMode: OfflineMode

    @Inject
    lateinit var zoneQueue: ZoneQueue

    // Injected for its side effect too: building it brings back what was being watched before the app was closed.
    @Inject
    lateinit var alertController: AlertController

    @Inject
    lateinit var altitudeController: AltitudeController

    @Inject
    lateinit var outingController: OutingController

    @Inject
    lateinit var updateController: UpdateController

    // The « Opération » mode (P39.8, ADR-146), in every build type.
    @Inject
    lateinit var operation: OperationFeature

    // The rounds of bulletins: here for the testing tools' bulletin (`… avalanche-trial`, debug only).
    @Inject
    lateinit var riskBulletins: RiskBulletins

    @Inject
    lateinit var barometerWatch: BarometerWatch

    @Inject
    lateinit var weather: WeatherService

    // The notification and the banner of a pressure drop (P41.3.6).
    @Inject
    lateinit var pressureAlerts: PressureAlerts

    /** The testing tools of the weather barometer (`dumpsys … weather`, P41.3.7): made only when a test asks. */
    @Inject
    lateinit var weatherTrial: dagger.Lazy<WeatherTestTool>

    @Inject
    lateinit var paceRepository: PaceRepository

    @Inject
    lateinit var trackRepository: TrackRepository

    @Inject
    lateinit var walkPace: WalkPace

    @Inject
    lateinit var turnaround: TurnaroundController

    private val viewModel: MapViewModel by viewModels()
    private val avalancheViewModel: AvalancheMapViewModel by viewModels()
    private val downloadViewModel: DownloadViewModel by viewModels()
    private val storageViewModel: StorageViewModel by viewModels()
    private val wizardViewModel: SourceWizardViewModel by viewModels()
    private val mapsViewModel: MapsViewModel by viewModels()
    private val tracksViewModel: TracksViewModel by viewModels()
    private val receivedViewModel: ReceivedViewModel by viewModels()
    private val sharePositionViewModel: SharePositionViewModel by viewModels()
    private val photosViewModel: PhotosViewModel by viewModels()
    private val drawViewModel: DrawViewModel by viewModels()
    private val sketchViewModel: SketchViewModel by viewModels()
    private val recordingViewModel: RecordingViewModel by viewModels()
    private val navigationViewModel: NavigationViewModel by viewModels()
    private val printViewModel: PrintViewModel by viewModels()
    private val shareViewModel: ShareViewModel by viewModels()
    private val measureViewModel: MeasureViewModel by viewModels()
    private val reliefViewModel: ReliefViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()
    private val searchViewModel: SearchViewModel by viewModels()
    private val backupViewModel: BackupViewModel by viewModels()
    private val multiZoomViewModel: MultiZoomViewModel by viewModels()
    private val favoritesViewModel: FavoritesShareViewModel by viewModels()
    private val favoritesImport: FavoritesImportViewModel by viewModels()

    /** The map can be used over the lock screen: a call from API 27, the window flag before it (minSdk 26). */
    @Suppress("DEPRECATION")
    private fun showOverLockScreen(on: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(on)
        } else if (on) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The report of a crash not yet seen comes before the map, which may be what crashed.
        if (CrashReporter.hasPending(this)) {
            startActivity(CrashActivity.intent(this))
            finish()
            return
        }
        // A move of the offline maps waits for this start: it runs first, in its own process, before any tile is opened.
        if (TileLocation(filesDir).requestedMove() != null) {
            startActivity(Intent(this, StorageMoveActivity::class.java))
            finish()
            return
        }
        (application as ToolMapApp).ensureMapLibre()
        // A new start of the app asks GitHub for a newer version (P31); a turned screen is not a start.
        if (savedInstanceState == null) updateController.checkAtLaunch()
        // A start that does not show the tutorial deletes the pictures an interrupted one left (P41.17, § 3.4); the
        // welcome and the steps are drawn over the map screen (`MapTutorial`, ADR-229).
        if (savedInstanceState == null &&
            !TutorialLaunch.showTutorial(this, settingsViewModel.settings.value.welcomeSeen)
        ) {
            TutorialLaunch.clearLeftovers(this)
        }
        SheetTrace.log("screen.create", "recreated=${savedInstanceState != null}")
        enableEdgeToEdge()
        setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            // The red night takes the dark palette whatever the theme: under the filter, the white of the light
            // theme would become the brightest red (P41.16, `docs/specs/red-night-mode.md` § 3.8).
            val redNight = settings.maps.redNight
            val dark =
                redNight ||
                    when (settings.theme) {
                        ThemeMode.SYSTEM -> systemDark
                        ThemeMode.LIGHT -> false
                        ThemeMode.DARK -> true
                    }
            // The bars follow the theme the user chose, not only the system's.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle =
                        SystemBarStyle.auto(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        ) {
                            dark
                        },
                    navigationBarStyle = SystemBarStyle.auto(NAV_BAR_LIGHT_SCRIM, NAV_BAR_DARK_SCRIM) { dark },
                )
                onDispose {}
            }
            val formats = Formats(settings)
            val pace by walkPace.model.collectAsState()
            LaunchedEffect(dark) { SheetTrace.log("theme.applied", "dark=$dark") }
            ToolMapTheme(
                darkTheme = dark,
                wallpaperColors = settings.wallpaperColors,
                gloves = settings.gloves,
                redNight = redNight,
            ) {
                // Where the elements the tutorial shows are on the screen (P41.17.3).
                val tutorialTargets = remember { TutorialTargets() }
                CompositionLocalProvider(
                    LocalFormats provides formats,
                    LocalAppSettings provides settings,
                    LocalToday provides rememberToday(),
                    LocalWalkPace provides pace,
                    LocalTutorialTargets provides tutorialTargets,
                ) {
                    RedNightWindow()
                    // The brightness of the window while red: the phone's, or lower (§ 3.6).
                    val brightness = if (redNight) RedNight.windowBrightness(settings.maps.redBrightness) else null
                    DisposableEffect(brightness) {
                        window.attributes =
                            window.attributes.apply {
                                screenBrightness = brightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                            }
                        onDispose {}
                    }
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        // The screens opened from the map, the shown one last: Back shows the one it was opened from.
                        var stack by rememberSaveable(stateSaver = ScreenStackSaver) {
                            mutableStateOf(listOf(Screen.MAP))
                        }
                        val screen = stack.last()
                        LaunchedEffect(screen) {
                            EventLog.event("ui.screen", "screen" to screen, "depth" to stack.size)
                        }

                        fun open(next: Screen) {
                            stack = BackStack.open(stack, next, Screen.MAP)
                        }

                        fun back() {
                            stack = BackStack.back(stack)
                        }

                        fun toMap() {
                            stack = listOf(Screen.MAP)
                        }
                        // The screens' own handlers (wizard steps, editors, dialogs) are registered after this one, so
                        // they come first.
                        BackHandler(enabled = stack.size > 1) { back() }
                        val scope = rememberCoroutineScope()
                        val picker =
                            rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                                if (uri != null) scope.launch(Dispatchers.IO) { readForImport(uri, tracksOnly = false) }
                            }
                        // « Importer un fichier (.aqx, .mbtiles) » of « Cartes disponibles » (P29.6): one picker, a
                        // package goes to the storage screen, which asks where it goes; anything else is tried as a map.
                        val mapPicker =
                            rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                                if (uri != null) {
                                    scope.launch {
                                        val mbTiles =
                                            withContext(Dispatchers.IO) { UriReader.isMbTiles(this@MainActivity, uri) }
                                        if (mbTiles) {
                                            storageViewModel.stage(uri)
                                            open(Screen.STORAGE)
                                        } else {
                                            mapsViewModel.close()
                                            toMap()
                                            withContext(Dispatchers.IO) { readForImport(uri, tracksOnly = false) }
                                        }
                                    }
                                }
                            }
                        val trackPicker =
                            rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                                if (uri != null) scope.launch(Dispatchers.IO) { readForImport(uri, tracksOnly = true) }
                            }
                        var detailId by rememberSaveable { mutableLongStateOf(NO_TRACK) }
                        // « Partager des favoris » opened from « Partager dans le groupe » sends to the group (P25.4).
                        var favoritesFromGroup by rememberSaveable { mutableStateOf(false) }
                        // The panel whose « ? » opened the help, which then starts at its section (R5, F11).
                        var helpSection by rememberSaveable { mutableStateOf<HelpSection?>(null) }
                        val openWizard = { sourceId: String? ->
                            val camera = viewModel.state.value.camera
                            val mapping =
                                ZoomMapping.forScreen(
                                    resources.displayMetrics.density.toDouble(),
                                    viewModel.tileMagnification.value,
                                )
                            val zoom = mapping.toTileZoom(camera.zoom).toInt().coerceAtLeast(0)
                            wizardViewModel.start(sourceId, LonLatZoom(camera.lon, camera.lat, zoom))
                            open(Screen.WIZARD)
                        }
                        // Opened from the catalogue, the editor is all the screen is: cancelling it closes the screen.
                        var multiZoomEditorOnly by rememberSaveable { mutableStateOf(false) }

                        fun openMultiZoom(
                            editorOnly: Boolean,
                            start: MultiZoomViewModel.() -> Unit,
                        ) {
                            multiZoomViewModel.start()
                            multiZoomEditorOnly = editorOnly
                            open(Screen.MULTI_ZOOM)
                        }
                        LaunchedEffect(Unit) {
                            // A finished import (from the library, or from "open with") shows the library.
                            tracksViewModel.imported.collect { open(Screen.TRACKS) }
                        }
                        LaunchedEffect(Unit) {
                            // A position received from another app shows the map, where its sheet opens (P41.10.4).
                            receivedViewModel.state.collect { if (it != null) toMap() }
                        }
                        LaunchedEffect(Unit) {
                            // A pairing link opened from a message or a browser shows the sharing screen.
                            shareViewModel.openRequests.collect { open(Screen.SHARE) }
                        }
                        LaunchedEffect(Unit) {
                            // The notification of a pressure drop, or its « Voir la courbe », shows the curve.
                            pressureAlerts.openRequests.collect { open(Screen.BAROMETER) }
                        }
                        LaunchedEffect(Unit) {
                            // An invitation to an operation, the demonstration or a capture (testing tools only).
                            operation.requests.collect { request ->
                                when (request) {
                                    OperationRequest.SHARE -> {
                                        stack = BackStack.open(listOf(Screen.MAP), Screen.SHARE, Screen.MAP)
                                    }

                                    OperationRequest.CREATE -> {
                                        open(Screen.OPERATION_NEW)
                                    }
                                }
                            }
                        }
                        val incomingFavorites by favoritesImport.incoming.collectAsStateWithLifecycle()
                        val keysToType by favoritesImport.keysToType.collectAsStateWithLifecycle()
                        // A `.toolmap` file opened from another app: its sheet is over the map, and so is its message
                        // (P25.3).
                        LaunchedEffect(incomingFavorites != null) { if (incomingFavorites != null) toMap() }
                        LaunchedEffect(Unit) {
                            favoritesImport.messages.collect { viewModel.notify(it.resId, *it.args.toTypedArray()) }
                        }
                        val sources by repository.sources.collectAsStateWithLifecycle()
                        val shareUi by shareViewModel.ui.collectAsStateWithLifecycle()
                        val view = LocalView.current
                        val keepOn = settings.keepScreenOn && screen == Screen.MAP
                        DisposableEffect(keepOn) {
                            view.keepScreenOn = keepOn
                            onDispose { view.keepScreenOn = false }
                        }
                        // The bars are hidden on the map only. A swipe from an edge shows them for a moment.
                        // While red, on every screen: the system draws them out of the red (§ 3.4, answer 4 a).
                        val hideStatus = redNight || (settings.hideStatusBar && screen == Screen.MAP)
                        val hideNavigation = redNight || (settings.hideNavigationBar && screen == Screen.MAP)
                        DisposableEffect(hideStatus, hideNavigation) {
                            val insets = WindowCompat.getInsetsController(window, view)
                            insets.systemBarsBehavior =
                                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                            val bars = WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars()
                            val hidden =
                                (if (hideStatus) WindowInsetsCompat.Type.statusBars() else 0) or
                                    (if (hideNavigation) WindowInsetsCompat.Type.navigationBars() else 0)
                            if (hidden != 0) insets.hide(hidden)
                            if ((bars and hidden.inv()) != 0) insets.show(bars and hidden.inv())
                            onDispose {}
                        }
                        val showOverLock = settings.showOverLockScreen
                        DisposableEffect(showOverLock) {
                            showOverLockScreen(showOverLock)
                            onDispose {}
                        }
                        // The map stays composed under the full screens, stopped while covered (PF1).
                        val covered = screen != Screen.MAP
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Hidden from the screen readers and not drawn while a screen covers it.
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { alpha = if (covered) 0f else 1f }
                                        .then(if (covered) Modifier.clearAndSetSemantics {} else Modifier),
                            ) {
                                MapScreen(
                                    vm = viewModel,
                                    onOpenDiagnostics = { open(Screen.DIAGNOSTICS) },
                                    onOpenUpdateTexts = { open(Screen.UPDATE_TEXTS) },
                                    onOpenDownloads = {
                                        downloadViewModel.clearPending()
                                        open(Screen.DOWNLOADS)
                                    },
                                    onOpenStorage = {
                                        storageViewModel.refresh()
                                        open(Screen.STORAGE)
                                    },
                                    onDownloadZone = { shape ->
                                        downloadViewModel.prepare(
                                            viewModel.pendingZone(shape, CORRIDOR_MIN_ZOOM, CORRIDOR_MAX_ZOOM),
                                        )
                                        open(Screen.DOWNLOADS)
                                    },
                                    maps = mapsViewModel,
                                    onOpenAvailable = { open(Screen.AVAILABLE) },
                                    onShareFavorites = { applied ->
                                        favoritesViewModel.open(applied)
                                        favoritesFromGroup = false
                                        open(Screen.SHARE_FAVORITES)
                                    },
                                    tracks = tracksViewModel,
                                    photos = photosViewModel,
                                    onOpenTracks = { open(Screen.TRACKS) },
                                    onImportTracks = { trackPicker.launch(arrayOf("*/*")) },
                                    onOpenTrackDetail = { id ->
                                        detailId = id
                                        open(Screen.TRACK_DETAIL)
                                    },
                                    draw = drawViewModel,
                                    sketch = sketchViewModel,
                                    recording = recordingViewModel,
                                    navigation = navigationViewModel,
                                    print = printViewModel,
                                    share = shareViewModel,
                                    onOpenShare = { open(Screen.SHARE) },
                                    measure = measureViewModel,
                                    relief = reliefViewModel,
                                    onOpenSettings = {
                                        settingsViewModel.openList()
                                        open(Screen.SETTINGS)
                                    },
                                    onOpenAvalancheSettings = {
                                        settingsViewModel.open(SettingsCategory.AVALANCHE)
                                        open(Screen.SETTINGS)
                                    },
                                    onOpenShareApp = { open(Screen.SHARE_APP) },
                                    onOpenWhatsNew = { open(Screen.WHATS_NEW) },
                                    onOpenAbout = { section ->
                                        helpSection = section
                                        open(Screen.ABOUT)
                                    },
                                    alerts = alertController,
                                    altitude = altitudeController,
                                    outing = outingController,
                                    updates = updateController,
                                    avalanche = avalancheViewModel,
                                    onOpenFullBulletin = { open(Screen.BULLETIN) },
                                    onOpenSearch = { here ->
                                        val camera = viewModel.state.value.camera
                                        searchViewModel.open(camera.lat, camera.lon, here)
                                        open(Screen.SEARCH)
                                    },
                                    covered = covered,
                                    weather = weather.status,
                                    onOpenBarometer = { open(Screen.BAROMETER) },
                                    pressureAlert = pressureAlerts.banner,
                                    onDismissPressureAlert = pressureAlerts::dismiss,
                                    received = receivedViewModel,
                                    onSearchWords = { words ->
                                        val camera = viewModel.state.value.camera
                                        searchViewModel.open(camera.lat, camera.lon)
                                        searchViewModel.onQueryChange(words)
                                        open(Screen.SEARCH)
                                    },
                                    sharePosition = sharePositionViewModel,
                                    onOpenSharePosition = {
                                        sharePositionViewModel.open()
                                        open(Screen.SHARE_POSITION)
                                    },
                                )
                            }
                            if (covered) {
                                // Registered when a screen opens, after the map's handlers: Back leaves the screen.
                                BackHandler(enabled = stack.size > 1) { back() }
                                Surface(
                                    modifier = Modifier.fillMaxSize(),
                                    color = MaterialTheme.colorScheme.background,
                                ) {
                                    when (screen) {
                                        Screen.SEARCH -> {
                                            SearchScreen(
                                                vm = searchViewModel,
                                                onBack = ::back,
                                                onShow = { result ->
                                                    val b = result.bounds
                                                    tracksViewModel.fitMapTo(
                                                        if (b == null) {
                                                            MapRequest(result.lat, result.lon, result.lat, result.lon)
                                                        } else {
                                                            MapRequest(b.minY, b.minX, b.maxY, b.maxX)
                                                        },
                                                    )
                                                    toMap()
                                                },
                                                onGoTo = { result ->
                                                    val name = result.title.ifBlank { null }
                                                    val target = NavTarget(result.lat, result.lon, name)
                                                    navigationViewModel.setTarget(target)
                                                    toMap()
                                                },
                                            )
                                        }

                                        Screen.SETTINGS -> {
                                            SettingsScreen(
                                                vm = settingsViewModel,
                                                onBack = ::back,
                                                onOpenBackup = {
                                                    backupViewModel.refresh()
                                                    open(Screen.BACKUP)
                                                },
                                                onOpenMultiZoom = { openMultiZoom(editorOnly = false) { cancel() } },
                                                onMoveTiles = { target ->
                                                    TileMoves.request(this@MainActivity, target)
                                                },
                                            )
                                        }

                                        Screen.MULTI_ZOOM -> {
                                            MultiZoomScreen(
                                                vm = multiZoomViewModel,
                                                onBack = ::back,
                                                editorOnly = multiZoomEditorOnly,
                                                onShow = { id ->
                                                    if (viewModel.isBase(id)) {
                                                        viewModel.replaceBase(id)
                                                    } else {
                                                        viewModel.addLayer(id)
                                                    }
                                                    val name = repository.find(id)?.name ?: id
                                                    if (multiZoomEditorOnly) {
                                                        // Saved from « Cartes disponibles »: back there, as the wizard.
                                                        mapsViewModel.notice(getString(R.string.am_shown, name))
                                                        back()
                                                    } else {
                                                        viewModel.notify(R.string.mz_shown, name)
                                                        mapsViewModel.close()
                                                        toMap()
                                                    }
                                                },
                                            )
                                        }

                                        Screen.BACKUP -> {
                                            BackupScreen(
                                                vm = backupViewModel,
                                                thumbnails = mapsViewModel.thumbnails,
                                                onBack = ::back,
                                            )
                                        }

                                        Screen.SHARE_FAVORITES -> {
                                            ShareFavoritesScreen(
                                                vm = favoritesViewModel,
                                                thumbnails = mapsViewModel.thumbnails,
                                                sources = sources,
                                                onClose = ::back,
                                                toGroup =
                                                    if (shareUi.inGroup) {
                                                        FavoritesToGroup(shareUi.members.size, favoritesFromGroup)
                                                    } else {
                                                        null
                                                    },
                                                onSendToGroup = { name, duration, file ->
                                                    val camera = viewModel.state.value.camera
                                                    shareViewModel.shareFavorites(
                                                        name,
                                                        file.text,
                                                        LonLat(camera.lon, camera.lat),
                                                        duration,
                                                    )
                                                },
                                            )
                                        }

                                        Screen.ABOUT -> {
                                            AboutScreen(onBack = ::back, section = helpSection)
                                        }

                                        Screen.BULLETIN -> {
                                            val sheet by avalancheViewModel.sheet.collectAsStateWithLifecycle()
                                            sheet?.let {
                                                FullBulletinScreen(
                                                    it,
                                                    onBack = {
                                                        // Opened by the window of the first activation: back to it,
                                                        // and the map keeps no sheet of the bulletin.
                                                        if (avalancheViewModel.bulletinFromIntro.value) {
                                                            avalancheViewModel.closeBulletin()
                                                        }
                                                        back()
                                                    },
                                                )
                                            }
                                        }

                                        Screen.BAROMETER -> {
                                            val weatherStatus by weather.status.collectAsStateWithLifecycle()
                                            BarometerScreen(
                                                status = weatherStatus,
                                                thresholdHpa = settings.alerts.pressureDropHpa,
                                                onBack = ::back,
                                                // « Seuil d'alerte »: the page of the alerts, which Back leaves for
                                                // this screen again.
                                                onOpenAlerts = {
                                                    settingsViewModel.openPage(SettingsCategory.ALERTS)
                                                    open(Screen.SETTINGS)
                                                },
                                            )
                                        }

                                        Screen.SHARE_POSITION -> {
                                            SharePositionScreen(vm = sharePositionViewModel, onBack = ::back)
                                        }

                                        Screen.SHARE_APP -> {
                                            val updateUi by updateController.ui.collectAsStateWithLifecycle()
                                            ShareAppScreen(onBack = ::back, line = updateController.shareLine(updateUi))
                                        }

                                        Screen.UPDATE_TEXTS -> {
                                            UpdateTextsScreen(onBack = ::back)
                                        }

                                        Screen.WHATS_NEW -> {
                                            WhatsNewScreen(onBack = ::back)
                                        }

                                        Screen.DIAGNOSTICS -> {
                                            SpikeScreen(
                                                sources = sources,
                                                stats = tileStats,
                                                offline = offlineMode,
                                                onBack = ::back,
                                            )
                                        }

                                        Screen.DOWNLOADS -> {
                                            DownloadScreen(
                                                vm = downloadViewModel,
                                                onBack = ::back,
                                                onSelectZone = {
                                                    mapsViewModel.askSaveArea()
                                                    toMap()
                                                },
                                            )
                                        }

                                        Screen.STORAGE -> {
                                            StorageScreen(
                                                vm = storageViewModel,
                                                onBack = ::back,
                                                onSelectZone = {
                                                    mapsViewModel.askSaveArea()
                                                    toMap()
                                                },
                                                onPurgeArea = { storageId ->
                                                    mapsViewModel.purge.ask(storageId)
                                                    toMap()
                                                },
                                            )
                                        }

                                        Screen.WIZARD -> {
                                            SourceWizardScreen(
                                                vm = wizardViewModel,
                                                onClose = { addedId ->
                                                    if (addedId != null) {
                                                        viewModel.addLayer(addedId)
                                                        val name = repository.find(addedId)?.name ?: addedId
                                                        viewModel.notify(R.string.wizard_saved, name)
                                                    }
                                                    back()
                                                },
                                            )
                                        }

                                        Screen.TRACKS -> {
                                            TracksScreen(
                                                vm = tracksViewModel,
                                                onBack = ::back,
                                                onImport = { trackPicker.launch(arrayOf("*/*")) },
                                                onOpenDetail = { id ->
                                                    detailId = id
                                                    open(Screen.TRACK_DETAIL)
                                                },
                                                onShowOnMap = { request ->
                                                    tracksViewModel.fitMapTo(request)
                                                    toMap()
                                                },
                                                onOpenOnMap = { ref, request ->
                                                    tracksViewModel.fitMapTo(request)
                                                    tracksViewModel.onMapTap(ref)
                                                    toMap()
                                                },
                                                onDrawRoute = {
                                                    drawViewModel.startNewRoute()
                                                    toMap()
                                                },
                                                mapCenter = { viewModel.state.value.camera.let { it.lat to it.lon } },
                                                group = shareViewModel,
                                                onNewTrack = { folder ->
                                                    drawViewModel.startNewTrack(folder)
                                                    toMap()
                                                },
                                                onNewRoute = { folder ->
                                                    drawViewModel.startNewRoute(folder)
                                                    toMap()
                                                },
                                                lastFix = { viewModel.lastFix() },
                                                photos = photosViewModel,
                                                onGoTo = { w ->
                                                    // « Aller vers ce point »: the start sheet on the map (P30.3).
                                                    navigationViewModel.askTarget(
                                                        NavTarget(w.lat, w.lon, w.name, w.sym),
                                                    )
                                                    toMap()
                                                },
                                            )
                                        }

                                        Screen.TRACK_DETAIL -> {
                                            TrackDetailScreen(
                                                vm = tracksViewModel,
                                                trackId = detailId,
                                                onBack = ::back,
                                                onShowOnMap = { request ->
                                                    tracksViewModel.fitMapTo(request)
                                                    toMap()
                                                },
                                                onDownloadAround = { id, name ->
                                                    downloadAround(id, name) { toMap() }
                                                },
                                                onPrintAlong = { id ->
                                                    printAlong(id, settings.coordinates) { toMap() }
                                                },
                                                onEdit = { id ->
                                                    drawViewModel.startEditTrack(id)
                                                    toMap()
                                                },
                                                onFollow = { id ->
                                                    alertController.follow(
                                                        ItemRef(ItemKind.TRACK, id),
                                                        recordingTrackId = recordingViewModel.state.value.trackId,
                                                    )
                                                    toMap()
                                                },
                                            )
                                        }

                                        Screen.SHARE -> {
                                            val inOperation by operation.active.collectAsStateWithLifecycle()
                                            if (inOperation) {
                                                operation.OperationScreen(onBack = ::back)
                                            } else {
                                                ShareScreen(
                                                    vm = shareViewModel,
                                                    onBack = ::back,
                                                    onShowOnMap = { lat, lon ->
                                                        tracksViewModel.fitMapTo(MapRequest(lat, lon, lat, lon))
                                                        toMap()
                                                    },
                                                    onGoTo = { lat, lon, name ->
                                                        navigationViewModel.setTarget(NavTarget(lat, lon, name))
                                                        toMap()
                                                    },
                                                    mapCenter = {
                                                        viewModel.state.value.camera
                                                            .let { LonLat(it.lon, it.lat) }
                                                    },
                                                    onShowArea = { point ->
                                                        tracksViewModel.fitMapTo(shareViewModel.areaOf(point))
                                                        toMap()
                                                    },
                                                    onNewGroupTrack = {
                                                        drawViewModel.startGroupTrack()
                                                        toMap()
                                                    },
                                                    onNewGroupSketch = {
                                                        sketchViewModel.startForGroup(
                                                            resources.getString(
                                                                R.string.sketch_default_name,
                                                                NameDates.formatDay(System.currentTimeMillis()),
                                                            ),
                                                        )
                                                        toMap()
                                                    },
                                                    onShareFavorites = {
                                                        favoritesViewModel.open(null)
                                                        favoritesFromGroup = true
                                                        open(Screen.SHARE_FAVORITES)
                                                    },
                                                    onAddFavorites = { point ->
                                                        point.favoritesText()?.let {
                                                            favoritesImport.receive(
                                                                it,
                                                                FavoritesExport.fileName(point.name),
                                                            )
                                                        }
                                                    },
                                                    operationEntry =
                                                        operation.shareEntry(onCreate = { open(Screen.OPERATION_NEW) }),
                                                )
                                                operation.ShareDialogs(
                                                    setName = { shareViewModel.ui.value.settings.name },
                                                )
                                            }
                                        }

                                        Screen.OPERATION_NEW -> {
                                            operation.CreateScreen(
                                                defaultName = { shareViewModel.ui.value.myName },
                                                onClose = ::back,
                                                onCreated = ::back,
                                            )
                                        }

                                        Screen.AVAILABLE -> {
                                            AvailableMapsScreen(
                                                maps = mapsViewModel,
                                                vm = viewModel,
                                                actions =
                                                    AvailableMapsActions(
                                                        onBack = ::back,
                                                        onOpenWizard = { sourceId -> openWizard(sourceId) },
                                                        onImport = { mapPicker.launch(arrayOf("*/*")) },
                                                        onOpenStorage = {
                                                            storageViewModel.refresh()
                                                            open(Screen.STORAGE)
                                                        },
                                                        onNewMultiZoom = {
                                                            openMultiZoom(editorOnly = true) { startNew() }
                                                        },
                                                        onEditMultiZoom = { id ->
                                                            openMultiZoom(editorOnly = true) { edit(id) }
                                                        },
                                                        onDeriveMultiZoom = { id ->
                                                            openMultiZoom(editorOnly = true) { derive(id) }
                                                        },
                                                        onSaveZone = { id ->
                                                            mapsViewModel.askSaveArea(only = id)
                                                            toMap()
                                                        },
                                                        onNewMap = { kind ->
                                                            openWizard(null)
                                                            wizardViewModel.chooseKind(kind)
                                                        },
                                                        onShowRisk = avalancheViewModel::askIntro,
                                                    ),
                                            )
                                            val intro by avalancheViewModel.intro.collectAsStateWithLifecycle()
                                            val minSlope by avalancheViewModel.minSlope.collectAsStateWithLifecycle()
                                            if (intro) {
                                                RiskIntroDialog(
                                                    minSlope = minSlope,
                                                    onBulletin = {
                                                        val camera = viewModel.state.value.camera
                                                        scope.launch {
                                                            val found =
                                                                avalancheViewModel.introBulletin(camera.lat, camera.lon)
                                                            if (found.shown) {
                                                                open(Screen.BULLETIN)
                                                            } else {
                                                                openPage(this@MainActivity, found.page)
                                                            }
                                                        }
                                                    },
                                                    onShow = {
                                                        viewModel.addLayer(RiskLayer.SOURCE_ID)
                                                        // Without a key, Réglages ▸ Avalanche first (spec § 5.3).
                                                        if (!avalancheViewModel.acceptIntro()) {
                                                            settingsViewModel.open(SettingsCategory.AVALANCHE)
                                                            open(Screen.SETTINGS)
                                                        }
                                                    },
                                                    onDismiss = avalancheViewModel::cancelIntro,
                                                )
                                            }
                                        }

                                        Screen.MAP -> {
                                            Unit
                                        }
                                    }
                                }
                            }
                        }
                        // « Départ non reçu » of the « Opération » mode (P39.14.5, M4 A), whatever screen ToolMap opens on.
                        operation.AppDialogs()
                        incomingFavorites?.let { incoming ->
                            ReceiveFavoritesSheet(
                                incoming = incoming,
                                sources = sources,
                                thumbnails = mapsViewModel.thumbnails,
                                onToggle = favoritesImport::toggle,
                                onAdd = favoritesImport::add,
                                onDismiss = favoritesImport::dismiss,
                            )
                        }
                        keysToType.firstOrNull()?.let { map ->
                            MapKeyDialog(
                                source = map,
                                keyParams = OnlineCatalog.keyParams(map),
                                onConfirm = favoritesImport::setKey,
                                onDismiss = favoritesImport::skipKey,
                            )
                        }
                        // An alert of the group comes before everything else, on whichever screen is showing; once
                        // lifted before it was seen, « Alerte levée » takes its place until « OK » (P22, variant C).
                        shareUi.sosLifted.firstOrNull { it.dialog }?.let { lifted ->
                            AlertLiftedDialog(lifted, onOk = { shareViewModel.acknowledgeLift(lifted.memberId) })
                        }
                        shareUi.sos.firstOrNull { !it.acknowledged }?.let { alert ->
                            GroupAlertDialog(
                                alert = alert,
                                from = shareUi.self?.fix,
                                onAcknowledge = { shareViewModel.acknowledgeSos(alert.memberId) },
                                onShowOnMap =
                                    alert.fix?.let { f ->
                                        {
                                            tracksViewModel.fitMapTo(MapRequest(f.lat, f.lon, f.lat, f.lon))
                                            toMap()
                                        }
                                    },
                            )
                        }
                    }
                }
            }
        }
        if (savedInstanceState == null) handleIntent(intent)
    }

    /**
     * `adb shell dumpsys activity fr.toolmap/.MainActivity engine-bench` times the native engine against the Kotlin
     * code on this device ([EngineBench], lines in logcat). Only `adb` and the system may ask an activity to dump,
     * debuggable build or not; only the builds with the timing lines listen (debug and benchmark, never a release).
     */
    override fun dump(
        prefix: String,
        fd: FileDescriptor?,
        writer: PrintWriter,
        args: Array<out String>?,
    ) {
        // `… operation-e2e <command> …`: the end-to-end trial of the « Opération » mode on the real coordination server,
        // between two devices (P39.12, ADR-134), debug only. It answers alone (nothing else of the dump is written):
        // the script asks it every second.
        val trial = args?.indexOf(OperationEndToEnd.DUMP_ARGUMENT) ?: -1
        if (BuildConfig.DEV_TOOLS && trial >= 0) {
            OperationEndToEnd.dump(
                this,
                args.orEmpty().drop(trial + 1),
                writer,
                { client -> FirebaseRelayFactory(FileAuthStore(File(filesDir, OperationEndToEnd.AUTH_FILE)), client) },
                RelayConfig.of(BuildConfig.FIREBASE_DB_URL, BuildConfig.FIREBASE_API_KEY).takeIf(RelayConfig::isUsable),
            )
            return
        }
        // `… weather <command>`: the testing tools of the weather barometer (P41.3.7, tools/emulator/baro.sh), debug
        // only. It answers alone, on one line.
        if (BuildConfig.DEV_TOOLS && args?.firstOrNull() == WeatherTestTool.DUMP_ARGUMENT) {
            weatherTrial.get().dump(args, writer)
            return
        }
        super.dump(prefix, fd, writer, args)
        if (BuildConfig.PERF_LOG && args?.contains(EngineBench.DUMP_ARGUMENT) == true) {
            val started = EngineBench.start()
            writer.println("$prefix${EngineBench.DUMP_ARGUMENT} ${if (started) "started" else "already running"}")
        }
        // `… relief-marks`: the marks of « Soleil et vue » drawn on the map, checked on the emulator (essai du 2026-12-13).
        if (BuildConfig.DEV_TOOLS && args?.contains(ReliefMarksCheck.DUMP_ARGUMENT) == true) {
            val started = ReliefMarksCheck.start(reliefViewModel)
            writer.println("$prefix${ReliefMarksCheck.DUMP_ARGUMENT} ${if (started) "started" else "already running"}")
        }
        // `… hierarchy-keys`: the check of the Keystore keys of the « Opération » mode (P39.6, ADR-128), debug only.
        if (BuildConfig.DEV_TOOLS && args?.contains(HierarchyKeysCheck.DUMP_ARGUMENT) == true) {
            val started = HierarchyKeysCheck.start(this)
            writer.println(
                "$prefix${HierarchyKeysCheck.DUMP_ARGUMENT} ${if (started) "started" else "already running"}",
            )
        }
        // `… hierarchy-operation`: the check of the « Opération » controller on one device, no server (P39.7, ADR-129).
        if (BuildConfig.DEV_TOOLS && args?.contains(HierarchyOperationCheck.DUMP_ARGUMENT) == true) {
            val started = HierarchyOperationCheck.start(this)
            writer.println(
                "$prefix${HierarchyOperationCheck.DUMP_ARGUMENT} ${if (started) "started" else "already running"}",
            )
        }
        // `… avalanche-trial`: a made-up bulletin of the Mont-Blanc, valid now, kept as just received (P41, testing tools
        // only): the screens that need a bulletin can be tried without a key or a network.
        if (BuildConfig.DEV_TOOLS && args?.contains(BulletinTrial.DUMP_ARGUMENT) == true) {
            // On the main thread: written in the background, the answer in the event log (« avalanche.trial »).
            lifecycleScope.launch {
                val kept = withContext(Dispatchers.IO) { riskBulletins.trial() }
                EventLog.event("avalanche.trial", "kept" to kept)
            }
            writer.println("$prefix${BulletinTrial.DUMP_ARGUMENT} started")
        }
        // `… sortie [relearn]`: the learned pace and a turnaround time on the newest track (P41.6), debug only.
        if (BuildConfig.DEV_TOOLS && args?.contains(SortieDump.DUMP_ARGUMENT) == true) {
            dumpSortie(args.contains(SortieDump.RELEARN_ARGUMENT), writer)
        }
        // `… operation-screens …`: the demonstration and the screens of the « Opération » mode, for the captures of
        // the CI (P39.8, tools/emulator/operation-screens.sh); testing tools only (ADR-146).
        if (BuildConfig.DEV_TOOLS && args != null) operation.dump(args, writer)
    }

    /** On the dump's binder thread: reading the library and a track takes a few milliseconds. */
    private fun dumpSortie(
        relearn: Boolean,
        writer: PrintWriter,
    ) = runBlocking {
        val file = if (relearn) paceRepository.relearn(force = true) else paceRepository.paces.value
        val newest =
            trackRepository.library
                .first()
                .tracks
                .filter { it.startTimeMillis != null && it.endTimeMillis != null }
                .maxByOrNull { it.endTimeMillis!! }
        val points = newest?.let { t -> trackRepository.loadTrack(t.id)?.segments?.flatten() }
        val track = if (newest != null && points != null && points.size >= 2) newest.id to points else null
        for (line in SortieDump.lines(file, track, System.currentTimeMillis(), ZoneId.systemDefault())) {
            writer.println(line)
        }
    }

    override fun onStart() {
        super.onStart()
        // Back from Android's « Installer des applis inconnues », or a held update (P41.18.1, P41.18.4).
        updateController.onShown()
        // Back on screen: what Android refused out of sight is asked again (the service of an operation, P39.14.8).
        operation.onAppShown()
        // The barometer's watch goes on for 48 h after ToolMap was last on screen (P41.3).
        barometerWatch.onAppOpened()
        // The history of the weather barometer, read for the « Pression » row before any measure comes (P41.3.5).
        weather.load()
        // A drop found from now on shows its banner too (P41.3.6).
        pressureAlerts.onScreen(true)
    }

    override fun onStop() {
        super.onStop()
        updateController.onHidden()
        // Out of sight: a drop only shows its notification.
        pressureAlerts.onScreen(false)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    /** "Open with" / "Share" of an `.aqx` map definition or of a GPX, KML, KMZ or GeoJSON file from another app. */
    private fun handleIntent(intent: Intent?) {
        // Reopened from the recent apps after « Quitter »: Android gives back the intent the task was started with,
        // link or file included. It was handled then: handling it again joined anew a group that had been left (an
        // invitation is good for seven days) and imported the same file twice (P36 audit).
        if (IncomingIntent.isReplay(intent?.flags ?: 0)) {
            EventLog.event("app.intent", "action" to intent?.action, "history" to true)
            return
        }
        // The fixed starting points of the measure scripts (tools/perf): benchmark build only, and only from an explicit
        // launch (`am start -n … --es`), never from a link a browser or a message opens.
        if (BuildConfig.PERF_INTENT && intent?.hasCategory(Intent.CATEGORY_BROWSABLE) != true && intent?.data == null) {
            PerfIntent.handle(intent, viewModel, zoneQueue)
        }
        // « Détails » of a notification of the turnaround time (P41.6.7): the sheet « Heure de demi-tour ».
        if (intent?.getBooleanExtra(TurnaroundController.EXTRA_DETAILS, false) == true) turnaround.requestSheet()
        val data = intent?.data
        EventLog.event("app.intent", "action" to intent?.action, "scheme" to data?.scheme)
        // A position received from another app (P41.10.4): a `geo:` link, the ToolMap page or its button, a shared or a
        // selected text. Before the other links: `toolmap://p` shares the scheme of the pairing links.
        receivedText(intent)?.let {
            receivedViewModel.receive(it)
            return
        }
        // An invitation to an operation (`toolmap://operation?d=…`, P39.8).
        if (intent?.action == Intent.ACTION_VIEW && data?.scheme == PAIR_SCHEME &&
            operation.onLink(data.toString())
        ) {
            return
        }
        if (intent?.action == Intent.ACTION_VIEW && data?.scheme == PAIR_SCHEME) {
            shareViewModel.onLink(data.toString())
            return
        }
        if (intent?.action == ShareService.ACTION_OPEN) {
            shareViewModel.requestOpen()
            return
        }
        // The notification of a pressure drop, or its « Voir la courbe » (P41.3.6).
        if (intent?.action == PressureAlerts.ACTION_OPEN) {
            pressureAlerts.requestOpen()
            return
        }
        val uri: Uri? =
            when (intent?.action) {
                Intent.ACTION_VIEW -> intent.data
                Intent.ACTION_SEND -> intent.streamExtra()
                else -> null
            }
        if (uri != null) lifecycleScope.launch(Dispatchers.IO) { readForImport(uri, tracksOnly = false) }
    }

    /** The text that carries a received position, or `null` when [intent] is not one (docs/specs/sans-reseau.md § 2.1). */
    private fun receivedText(intent: Intent?): String? {
        intent ?: return null
        val data = intent.data
        return when (intent.action) {
            Intent.ACTION_VIEW -> {
                data?.toString()?.takeIf { ReceivedLinks.isPositionLink(it) }
            }

            Intent.ACTION_SEND, ACTION_RECEIVED_TEXT -> {
                if (intent.type?.startsWith("text/") == true || intent.action == ACTION_RECEIVED_TEXT) {
                    catchExpected("intent.position", BadParcelableException::class, ClassCastException::class) {
                        intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
                    }.getOrNull()?.takeIf { it.isNotBlank() }
                } else {
                    null
                }
            }

            else -> {
                null
            }
        }
    }

    /**
     * The content decides what a file is: favorites (`.toolmap`, P25.3) open their sheet, a track file goes to the
     * library, anything else is tried as a map.
     */
    private fun readForImport(
        uri: Uri,
        tracksOnly: Boolean,
    ) {
        val read =
            try {
                UriReader.readBytes(this, uri, TrackImporter.MAX_BYTES)
            } catch (e: java.io.IOException) {
                Problems.expected("import.uri.read", e)
                return reportReadError(e, tracksOnly)
            } catch (e: SecurityException) {
                Problems.expected("import.uri.read", e)
                return reportReadError(e, tracksOnly)
            } catch (e: IllegalArgumentException) {
                // Another app's provider may refuse its own address in other ways than an IOException: before P36,
                // any app could stop ToolMap this way by sending it a file. Now the usual read error.
                Problems.expected("import.uri.read", e)
                return reportReadError(e, tracksOnly)
            } catch (e: IllegalStateException) {
                Problems.expected("import.uri.read", e)
                return reportReadError(e, tracksOnly)
            } catch (e: UnsupportedOperationException) {
                Problems.expected("import.uri.read", e)
                return reportReadError(e, tracksOnly)
            }
        try {
            // Before the tracks: a `.toolmap` file is JSON, which they would take for GeoJSON.
            val favorites =
                read.bytes
                    .takeIf { !tracksOnly && it.size <= FavoritesFileCodec.MAX_BYTES }
                    ?.let { String(it, Charsets.UTF_8) }
                    ?.takeIf(FavoritesFileCodec::looksLike)
            when {
                favorites != null -> {
                    favoritesImport.receive(favorites, read.name)
                }

                tracksOnly || TrackImporter.detect(read.bytes) != null -> {
                    tracksViewModel.import(read.bytes, read.name)
                }

                read.bytes.size > UriReader.DEFAULT_MAX_BYTES -> {
                    viewModel.reportImportReadError("File too large (over 6 MB)")
                }

                else -> {
                    viewModel.previewImport(String(read.bytes, Charsets.UTF_8), read.name)
                }
            }
        } catch (e: java.io.IOException) {
            Problems.expected("import.read", e)
            reportReadError(e, tracksOnly)
        } catch (e: SecurityException) {
            Problems.expected("import.read", e)
            reportReadError(e, tracksOnly)
        }
    }

    private fun reportReadError(
        e: Exception,
        tracksOnly: Boolean,
    ) {
        val reason = e.message ?: e.javaClass.simpleName
        if (tracksOnly) tracksViewModel.reportReadError(reason) else viewModel.reportImportReadError(reason)
    }

    /**
     * « Télécharger autour de cette trace » (P30.2): the track is shown and the band around it opens in « Enregistrer
     * une zone » on the map, for the layers on screen.
     */
    private fun downloadAround(
        trackId: Long,
        name: String,
        onReady: () -> Unit,
    ) {
        lifecycleScope.launch {
            val path = tracksViewModel.corridorPath(trackId)
            if (path.size < 2) return@launch
            tracksViewModel.setVisible(ItemRef(ItemKind.TRACK, trackId), true)
            mapsViewModel.openCorridor(name, path, viewModel.state.value.stack)
            onReady()
        }
    }

    /**
     * « Imprimer le long de cette trace… » (F9): the track is shown (it is printed with the map), then the two questions
     * of the print, over the map.
     */
    private fun printAlong(
        trackId: Long,
        coordinates: CoordinateSystem,
        onReady: () -> Unit,
    ) {
        lifecycleScope.launch {
            val path = tracksViewModel.corridorPath(trackId)
            if (path.size < 2) return@launch
            tracksViewModel.setVisible(ItemRef(ItemKind.TRACK, trackId), true)
            printViewModel.openAlongTrack(
                path.map { LonLat(it.lon, it.lat) },
                viewModel.state.value.stack.layers,
                coordinates,
                // The camera of the map when it last stopped: « Annuler » comes back to it (P17.10, variant P1).
                before = viewModel.state.value.camera,
            )
            onReady()
        }
    }

    /**
     * The file another app shares. What the sender put there is checked to be an address on every Android version,
     * and an extra that cannot be read is no file: before, any app could take ToolMap down with one (P36 audit).
     */
    private fun Intent.streamExtra(): Uri? =
        catchExpected("import.intent.extra", BadParcelableException::class) {
            IntentCompat.getParcelableExtra(this, Intent.EXTRA_STREAM, Uri::class.java)
        }.getOrNull()

    companion object {
        /** A text selected in another app, handed over by [fr.toolmap.received.ProcessTextActivity] (P41.10.4). */
        const val ACTION_RECEIVED_TEXT = "fr.toolmap.action.RECEIVED_TEXT"
    }
}

/** The links that open a received position rather than a file or an invitation (P41.10.4). */
internal object ReceivedLinks {
    fun isPositionLink(link: String): Boolean {
        val lower = link.lowercase()
        return lower.startsWith("geo:") ||
            lower.startsWith("toolmap://p?") ||
            lower == "toolmap://p" ||
            lower.startsWith(SmsText.PAGE.lowercase())
    }
}

/** What an intent given to [MainActivity] says about its own delivery. */
internal object IncomingIntent {
    /** Whether an intent with these [flags] is one Android gives back from the recent apps, already handled once. */
    fun isReplay(flags: Int): Boolean = flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
}

/** The back stack is saved by the names of its screens. */
private val ScreenStackSaver =
    Saver<List<Screen>, ArrayList<String>>(
        save = { stack -> ArrayList(stack.map { it.name }) },
        restore = { names -> names.map(Screen::valueOf) },
    )

/** Scrims behind the navigation bar when it is not transparent (3-button navigation). */
private const val NAV_BAR_LIGHT_SCRIM = 0xE6FFFFFF.toInt()
private const val NAV_BAR_DARK_SCRIM = 0x801B1B1B.toInt()

/** The scheme of the pairing links of the position sharing (`toolmap://pair?d=…`). */
private const val PAIR_SCHEME = "toolmap"

/** No track selected in the statistics screen. */
private const val NO_TRACK = -1L

/** A zone sent to the download form (the polygon of the measure) starts at the zooms a walker uses. */
private const val CORRIDOR_MIN_ZOOM = 12
private const val CORRIDOR_MAX_ZOOM = 16
