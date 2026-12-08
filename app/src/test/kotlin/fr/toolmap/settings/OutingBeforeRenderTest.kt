package fr.toolmap.settings

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import fr.toolmap.core.record.LiveStats
import fr.toolmap.core.record.RecorderProfile
import fr.toolmap.core.record.RecorderState
import fr.toolmap.core.record.TrackActivity
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.map.FollowChoice
import fr.toolmap.map.LocationMode
import fr.toolmap.map.MapBottomBar
import fr.toolmap.map.PositionMenuPanel
import fr.toolmap.map.PositionMenuState
import fr.toolmap.record.RecordStartDialog
import fr.toolmap.record.RecordingChip
import fr.toolmap.record.RecordingUi
import fr.toolmap.share.MainPage
import fr.toolmap.share.ShareSamples
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalAppSettings
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.TimeZone

/**
 * PNG renders of five screens as they are before P41.6 to P41.8 (`docs/previews/p41-sortie/`): « Réglages ▸
 * Alertes », the recording chip opened on its figures and buttons, the dialog « Enregistrer une trace », the Position
 * menu while walking and the sharing screen in a group. The last two are the samples of `PositionRenderTest` and
 * [ShareSamples], drawn here in French (Robolectric's default language gives « 4.82 km » and « 4 minutes ago »).
 * Made-up figures. Skipped unless the folder is given:
 * `./gradlew :app:testDebugUnitTest --tests '*OutingBeforeRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h760dp-xxhdpi")
class OutingBeforeRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val locale = Locale.getDefault()
    private val zone = TimeZone.getDefault()

    @Before
    fun setUp() {
        Locale.setDefault(Locale.FRANCE)
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Paris"))
    }

    @After
    fun tearDown() {
        Locale.setDefault(locale)
        TimeZone.setDefault(zone)
    }

    @Test
    fun alertsDay() {
        val out = folder()
        val vm = SettingsViewModel(SettingsStore(File.createTempFile("settings", ".json").apply { delete() }))
        vm.category = SettingsCategory.ALERTS
        rule.setContent {
            val settings: AppSettings by vm.settings.collectAsState()
            ToolMapTheme(darkTheme = false) {
                CompositionLocalProvider(LocalAppSettings provides settings, LocalFormats provides Formats(settings)) {
                    SettingsScreen(vm = vm, onBack = {}, onOpenBackup = {}, onOpenMultiZoom = {})
                }
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, "alerts-day")
    }

    @Test
    fun recordingOpenDay() {
        val out = folder()
        val ui =
            RecordingUi(
                phase = RecorderState.RECORDING,
                trackId = 1L,
                live =
                    LiveStats(
                        pointCount = 1_200,
                        segmentCount = 1,
                        distanceMeters = 5_200.0,
                        elapsedMillis = 145 * MINUTE,
                        movingMillis = 118 * MINUTE,
                        ascentMeters = 520.0,
                        descentMeters = 40.0,
                        currentSpeedMps = 0.9,
                    ),
            )
        rule.setContent {
            Themed {
                Box(Modifier.fillMaxSize().background(MAP)) {
                    Box(Modifier.align(Alignment.TopEnd).padding(horizontal = 10.dp, vertical = 12.dp)) {
                        RecordingChip(ui = ui, onPause = {}, onResume = {}, onStop = {})
                    }
                }
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, "recording-chip-day")
        rule.onNode(hasClickAction()).performClick()
        rule.waitForIdle()
        save(rule.onNode(isPopup()).captureToImage(), out, "recording-open-day")
    }

    @Test
    fun recordStartDay() {
        val out = folder()
        rule.setContent {
            Themed {
                RecordStartDialog(
                    initialProfile = RecorderProfile.WALK,
                    onStart = { _, _, _ -> },
                    onDismiss = {},
                    askActivity = true,
                    recentActivities =
                        listOf(TrackActivity.HIKE, TrackActivity.WALK, TrackActivity.TRAIL_RUN, TrackActivity.BICYCLE),
                    initialActivity = TrackActivity.HIKE,
                )
            }
        }
        rule.waitForIdle()
        save(rule.onNode(isDialog()).captureToImage(), out, "record-start-day")
    }

    @Test
    fun walkingDay() {
        val out = folder()
        val walking =
            PositionMenuState(
                realTime = true,
                follow = FollowChoice.FOLLOW,
                recording = true,
                recordedMeters = 4_820.0,
                recordedMillis = 72 * MINUTE,
                sharing = true,
                groupMembers = 3,
                barometerAvailable = true,
                barometer = true,
                accuracyMeters = 4.0,
                altitudeMeters = 297.0,
                altitudeFromBarometer = true,
                barometerCalibrated = true,
            )
        rule.setContent {
            Themed {
                Box(Modifier.fillMaxSize().background(MAP)) {
                    Column(Modifier.align(Alignment.BottomCenter)) {
                        Box(Modifier.padding(bottom = 10.dp)) {
                            PositionMenuPanel(
                                state = walking,
                                onFollow = {},
                                onRealTime = {},
                                onRecorder = {},
                                onShare = {},
                                onHelp = {},
                                maxHeight = 578.dp,
                                modifier = Modifier.padding(horizontal = 10.dp),
                            )
                        }
                        MapBottomBar(
                            locationMode = LocationMode.FOLLOW,
                            tracksOpen = false,
                            positionOpen = true,
                            onMenu = {},
                            onMaps = {},
                            onTracks = {},
                            onPosition = {},
                            onPositionLongPress = {},
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, "walking-day")
    }

    @Test
    fun groupDay() {
        val out = folder()
        val now = System.currentTimeMillis()
        rule.setContent {
            Themed {
                MainPage(
                    ui = ShareSamples.ui(now, inGroup = true),
                    snackbar = SnackbarHostState(),
                    onBack = {},
                    onToggle = {},
                    onSos = {},
                    onCancelSos = {},
                    onInvite = {},
                    onScan = {},
                    onPaste = {},
                    onSettings = {},
                    onHelp = {},
                    onLeave = {},
                    onProfile = {},
                    onMessages = {},
                    onOpenMember = {},
                    onShowOnMap = { _, _ -> },
                    onAlertBack = {},
                )
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, "group-day")
    }

    private fun folder(): File {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        return File(folder).apply { mkdirs() }
    }

    private fun save(
        image: ImageBitmap,
        out: File,
        name: String,
    ) {
        val bitmap = image.asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}

private val MAP = Color(0xFFE4EBCF)

@Composable
private fun Themed(content: @Composable () -> Unit) {
    ToolMapTheme(darkTheme = false) {
        CompositionLocalProvider(LocalFormats provides Formats(), content = content)
    }
}
