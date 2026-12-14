package fr.toolmap.weather

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import fr.toolmap.alert.AlertBanner
import fr.toolmap.alert.AlertUi
import fr.toolmap.alert.FollowHud
import fr.toolmap.core.alert.AlertEvent
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.settings.PressureUnit
import fr.toolmap.core.weather.PressurePoint
import fr.toolmap.core.weather.WeatherReading
import fr.toolmap.core.weather.WeatherState
import fr.toolmap.data.avalanche.BraClient
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.weather.WeatherStatus
import fr.toolmap.map.FollowChoice
import fr.toolmap.map.LocationMode
import fr.toolmap.map.MapBottomBar
import fr.toolmap.map.PositionMenuPanel
import fr.toolmap.map.PositionMenuState
import fr.toolmap.settings.FakePressureSource
import fr.toolmap.settings.SettingsCategory
import fr.toolmap.settings.SettingsScreen
import fr.toolmap.settings.SettingsViewModel
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalAppSettings
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.ToolMapTheme
import okhttp3.OkHttpClient
import org.json.JSONArray
import org.json.JSONObject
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

/**
 * PNG renders of the weather barometer (P41.3.5, P41.3.6) for the comparison with the previews retained on 2026-12-08
 * (`docs/previews/p41-barometre/`, 01, 06, 07 for the bubble, 09, 11, 12 and 13), where no emulator is at hand: the
 * screen by day, by night, in mmHg, over 3 days, with the bubble, before 3 hours and before any measure; the
 * « Pression » row of the positioning panel; the rows of Réglages ▸ Alertes; the banner of a drop over the map. The
 * curve is that of the previews, read from their page.
 * Skipped unless the folder is given:
 * `./gradlew :app:testDebugUnitTest --tests '*BarometerRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xxhdpi")
class BarometerRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val locale = Locale.getDefault()

    @Before
    fun setUp() = Locale.setDefault(Locale.FRANCE)

    @After
    fun tearDown() = Locale.setDefault(locale)

    @Test
    fun screenDay() = renderScreen("06-day", night = false)

    @Test
    fun screenNight() = renderScreen("06-night", night = true)

    @Test
    fun screenMmHg() = renderScreen("06-mmhg", night = false, AppSettings(pressure = PressureUnit.MMHG))

    @Test
    fun screenThreeDays() =
        renderScreen("09-three-days", night = false) {
            rule.onNodeWithText("3 jours").performClick()
        }

    @Test
    fun screenBubble() =
        renderScreen("07-bubble", night = false) {
            // 05:30, an hour before the last measure: 1380 of the 1440 minutes of the window.
            rule.onNodeWithContentDescription("Courbe des dernières 24 h", substring = true).performTouchInput {
                val left = 16.dp.toPx()
                val right = width - 59.dp.toPx()
                click(Offset(left + (right - left) * BUBBLE_MINUTE / DAY_MINUTES, height / 2f))
            }
        }

    @Test
    fun screenBubbleNight() =
        renderScreen("07-bubble-night", night = true) {
            rule.onNodeWithContentDescription("Courbe des dernières 24 h", substring = true).performTouchInput {
                val left = 16.dp.toPx()
                val right = width - 59.dp.toPx()
                click(Offset(left + (right - left) * BUBBLE_MINUTE / DAY_MINUTES, height / 2f))
            }
        }

    @Test
    fun screenLater() = renderScreen("state-later", night = false, status = WeatherStory.status(hours = 2))

    @Test
    fun screenEmpty() = renderScreen("state-empty", night = false, status = WeatherStatus(loaded = true))

    @Test
    fun panelDay() = renderPanel("01-panel-day", night = false)

    @Test
    fun panelNight() = renderPanel("01-panel-night", night = true)

    @Test
    fun alertsDay() = renderAlerts("12-alerts-day", night = false, barometer = true)

    @Test
    fun alertsNight() = renderAlerts("12-alerts-night", night = true, barometer = true)

    @Test
    fun alertsWatchOff() =
        renderAlerts("12-alerts-watch-off", night = false, barometer = true) {
            it.copy(alerts = it.alerts.copy(pressureWatchWithoutGps = false))
        }

    @Test
    fun alertsMmHg() =
        renderAlerts("12-alerts-mmhg", night = false, barometer = true) { it.copy(pressure = PressureUnit.MMHG) }

    @Test
    fun alertsNoBarometer() = renderAlerts("13-no-barometer", night = false, barometer = false)

    @Test
    fun bannerDay() = renderBanner("11-banner-day", night = false)

    @Test
    fun bannerNight() = renderBanner("11-banner-night", night = true)

    @Test
    fun bannerMmHg() = renderBanner("11-banner-mmhg", night = false, AppSettings(pressure = PressureUnit.MMHG))

    // The banner of a followed line, now drawn by the same code: as it was (« Actuel » of preview 11).
    @Test
    fun bannerFollowed() = renderBanner("11-follow-arrived", night = false, followed = true)

    private fun folder(): File {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        return File(folder).apply { mkdirs() }
    }

    private fun renderScreen(
        name: String,
        night: Boolean,
        settings: AppSettings = AppSettings(),
        status: WeatherStatus = previewStatus(),
        act: () -> Unit = {},
    ) {
        val out = folder()
        rule.setContent {
            Themed(night, settings) {
                BarometerScreen(
                    status = status,
                    thresholdHpa = settings.alerts.pressureDropHpa,
                    onBack = {},
                    onOpenAlerts = {},
                    zone = WeatherStory.zone,
                    nowMinute = WeatherStory.end,
                )
            }
        }
        act()
        rule.waitForIdle()
        save(out, name)
    }

    private fun renderPanel(
        name: String,
        night: Boolean,
    ) {
        val out = folder()
        val status = previewStatus()
        rule.setContent {
            Themed(night, AppSettings()) {
                Box(Modifier.fillMaxSize().background(MAP)) {
                    Column(Modifier.align(Alignment.BottomCenter)) {
                        Box(Modifier.padding(bottom = 10.dp)) {
                            PositionMenuPanel(
                                state =
                                    PositionMenuState(
                                        realTime = true,
                                        follow = FollowChoice.FREE,
                                        recording = false,
                                        barometerAvailable = true,
                                        barometer = true,
                                        accuracyMeters = 4.0,
                                        altitudeMeters = 2300.0,
                                        altitudeFromBarometer = true,
                                        barometerCalibrated = true,
                                        weather = WeatherReading.of(status.points, THRESHOLD_HPA),
                                    ),
                                onFollow = {},
                                onRealTime = {},
                                onRecorder = {},
                                onShare = {},
                                onHelp = {},
                                maxHeight = 800.dp,
                                modifier = Modifier.padding(horizontal = 10.dp),
                            )
                        }
                        MapBottomBar(
                            locationMode = LocationMode.FREE,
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
        save(out, name)
    }

    private fun renderAlerts(
        name: String,
        night: Boolean,
        barometer: Boolean,
        change: (AppSettings) -> AppSettings = { it },
    ) {
        val out = folder()
        val vm =
            SettingsViewModel(
                SettingsStore(File.createTempFile("settings", ".json").apply { delete() }),
                BraClient(OkHttpClient()),
                FakePressureSource(available = barometer),
            )
        vm.update(change)
        vm.openPage(SettingsCategory.ALERTS)
        rule.setContent {
            val settings: AppSettings by vm.settings.collectAsState()
            Themed(night, settings) {
                SettingsScreen(vm = vm, onBack = {}, onOpenBackup = {}, onOpenMultiZoom = {})
            }
        }
        rule.onNodeWithText("Vibration").performScrollTo()
        rule.waitForIdle()
        save(out, name)
    }

    /** A banner where preview 11 puts it, over the capture of the map its background comes from. */
    private fun renderBanner(
        name: String,
        night: Boolean,
        settings: AppSettings = AppSettings(),
        followed: Boolean = false,
    ) {
        val out = folder()
        val map =
            File(if (night) MAP_NIGHT else MAP_DAY)
                .takeIf { it.isFile }
                ?.let { BitmapFactory.decodeFile(it.path) }
                ?.asImageBitmap()
        rule.setContent {
            Themed(night, settings) {
                Box(Modifier.fillMaxSize().background(MAP)) {
                    if (map != null) {
                        Image(map, null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                    }
                    Column(Modifier.padding(start = 12.dp, end = 12.dp, top = BANNER_TOP)) {
                        if (followed) {
                            FollowHud(
                                ui = AlertUi(banner = AlertBanner(AlertEvent.Arrived, 0L)),
                                onReverse = {},
                                onStop = {},
                                onDismissBanner = {},
                            )
                        } else {
                            PressureAlertBanner(AlertEvent.PressureDrop(-3.2, 1013.68), onDismiss = {}, onOpen = {})
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        save(out, name)
    }

    private fun save(
        out: File,
        name: String,
    ) {
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /**
     * The curve of the previews: the simulated days of `docs/previews/p41-barometre/index.html` (minutes from 06:30
     * on 8 December, sea-level pressure, state), the barometer reading 763,38 hPa at the last one; the story of
     * [WeatherStory] when the page is not there.
     */
    private fun previewStatus(): WeatherStatus {
        val page = File(PREVIEW_PAGE).takeIf { it.isFile } ?: return WeatherStory.status(hours = 72)
        val text = page.readText()
        val start = text.indexOf("const S = ") + "const S = ".length
        val json = JSONObject(text.substring(start, text.indexOf("};", start) + 1))
        val origin = WeatherStory.minute(8, 6, 30)
        val points = ArrayList<PressurePoint>()
        for (key in listOf("before", "points")) {
            val list: JSONArray = json.getJSONArray(key)
            for (i in 0 until list.length()) {
                val p = list.getJSONArray(i)
                val state =
                    when (p.getString(2)) {
                        "WALK" -> WeatherState.WALK
                        "B", "BLIND" -> WeatherState.BLIND
                        else -> WeatherState.REST
                    }
                points.add(PressurePoint(origin + p.getLong(0), p.getDouble(1), null, state))
            }
        }
        val last = points.last()
        points[points.lastIndex] = last.copy(pressureHpa = WeatherStory.READ_HPA)
        return WeatherStatus(
            loaded = true,
            points = points,
            seaLevelHpa = last.seaLevelHpa,
            lastAlertMinute = WeatherStory.alert,
        )
    }

    private companion object {
        const val PREVIEW_PAGE = "../docs/previews/p41-barometre/index.html"

        // The captures under the previews, boxes included (0.4.293, 1080 × 2400 px), and 8 dp under their scale box.
        const val MAP_DAY = "../docs/previews/p41-barometre/img/fonds/carte-sans-repere.jpg"
        const val MAP_NIGHT = "../docs/previews/p41-barometre/img/fonds/carte-sombre-sans-repere.jpg"
        val BANNER_TOP = 90.dp
        const val THRESHOLD_HPA = 3.0
        const val BUBBLE_MINUTE = 1380f
        const val DAY_MINUTES = 1440f
        val MAP = Color(0xFFE4EBCF)
    }
}

@Composable
private fun Themed(
    night: Boolean,
    settings: AppSettings,
    content: @Composable () -> Unit,
) {
    ToolMapTheme(darkTheme = night) {
        CompositionLocalProvider(
            LocalFormats provides Formats(settings),
            LocalAppSettings provides settings,
            content = content,
        )
    }
}
