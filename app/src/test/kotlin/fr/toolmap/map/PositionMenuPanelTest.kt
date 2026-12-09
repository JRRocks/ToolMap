package fr.toolmap.map

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import fr.toolmap.core.weather.Tendency
import fr.toolmap.core.weather.TendencyWord
import fr.toolmap.core.weather.WeatherReading
import fr.toolmap.core.weather.WeatherState
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale
import kotlin.test.assertEquals

/**
 * The positioning panel: the barometer row only on a phone that has a barometer, and it reports the switch (P16.2);
 * « La carte suit » offers the four ways to follow the position (R4, P14.10). Since P29.5 (« Sentier »): a help line
 * under the choices, the time before the distance, « alt. », the satellites seen, « Caler l'altitude… ». Since
 * P41.3.5: « Pression », the sea-level pressure and its tendency, which opens the « Baromètre » screen.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class PositionMenuPanelTest {
    @get:Rule
    val rule = createComposeRule()

    private val barometer = mutableListOf<Boolean>()
    private val locale = Locale.getDefault()

    // The decimal comma of the French phones the previews show (« −4,4 hPa »).
    @Before
    fun setUp() = Locale.setDefault(Locale.FRANCE)

    @After
    fun tearDown() = Locale.setDefault(locale)

    private val follow = mutableListOf<FollowChoice>()

    @Test
    fun `the barometer row is hidden when the phone has no barometer`() {
        setContent(PositionMenuState(realTime = true, follow = FollowChoice.FREE, recording = false))
        rule.onAllNodesWithText("Baromètre").assertCountEquals(0)
        rule.onAllNodesWithText("Pression", substring = true).assertCountEquals(0)
    }

    @Test
    fun `the pressure row gives the sea-level pressure and its tendency, and opens the barometer screen`() {
        setContent(
            PositionMenuState(
                realTime = true,
                follow = FollowChoice.FREE,
                recording = false,
                barometerAvailable = true,
                barometer = true,
                weather = reading(Tendency(-4.4, TendencyWord.FALLING_FAST)),
            ),
        )
        rule.onNodeWithText("Baisse rapide : −4,4 hPa en 3 h").assertExists()
        rule.onNodeWithText("Pression · 1010 hPa").performScrollTo().performClick()
        assertEquals(1, barometerScreens)
    }

    @Test
    fun `the pressure row names the other tendencies, and waits for 3 hours of measures`() {
        val words =
            mapOf(
                Tendency(0.4, TendencyWord.STABLE) to "Stable sur 3 h",
                Tendency(-1.8, TendencyWord.FALLING) to "En baisse : −1,8 hPa en 3 h",
                Tendency(1.2, TendencyWord.RISING) to "En hausse : +1,2 hPa en 3 h",
                Tendency(3.4, TendencyWord.RISING_FAST) to "Hausse rapide : +3,4 hPa en 3 h",
                null to "Tendance après 3 h de mesures",
            )
        var tendency by mutableStateOf<Tendency?>(null)
        rule.setContent {
            PositionMenuPanel(
                state =
                    PositionMenuState(
                        realTime = true,
                        follow = FollowChoice.FREE,
                        recording = false,
                        barometerAvailable = true,
                        weather = reading(tendency),
                    ),
                onFollow = {},
                onRealTime = {},
                onRecorder = {},
                onShare = {},
                onHelp = {},
                maxHeight = 2000.dp,
            )
        }
        words.forEach { (shown, text) ->
            tendency = shown
            rule.waitForIdle()
            rule.onNodeWithText(text).assertExists()
        }
    }

    @Test
    fun `before the first measure the pressure row says so`() {
        setContent(
            PositionMenuState(realTime = false, follow = null, recording = false, barometerAvailable = true),
        )
        rule.onNodeWithText("Pression").assertExists()
        rule.onNodeWithText("Pas encore de mesure").assertExists()
    }

    private fun reading(tendency: Tendency?) =
        WeatherReading(
            minute = 0,
            seaLevelHpa = 1010.05,
            pressureHpa = 763.38,
            altitudeMeters = 2300.0,
            state = WeatherState.REST,
            tendency = tendency,
        )

    @Test
    fun `a tap on the barometer row sets it when it is off`() {
        setContent(
            PositionMenuState(
                realTime = true,
                follow = FollowChoice.FREE,
                recording = false,
                barometerAvailable = true,
            ),
        )
        rule.onNodeWithText("Baromètre").performClick()
        assertEquals(listOf(true), barometer)
    }

    @Test
    fun `a tap on the barometer row clears it when it is on`() {
        setContent(
            PositionMenuState(
                realTime = true,
                follow = FollowChoice.FREE,
                recording = false,
                barometerAvailable = true,
                barometer = true,
            ),
        )
        rule.onNodeWithText("Baromètre").performClick()
        assertEquals(listOf(false), barometer)
    }

    @Test
    fun `the four ways to follow are offered and report the choice`() {
        setContent(PositionMenuState(realTime = true, follow = FollowChoice.FOLLOW, recording = false))
        rule.onNodeWithText("Libre").performClick()
        rule.onNodeWithText("Boussole").performClick()
        rule.onNodeWithText("Explorer").performClick()
        assertEquals(listOf(FollowChoice.FREE, FollowChoice.COMPASS, FollowChoice.EXPLORER), follow)
    }

    @Test
    fun `the recorder row says what it is doing`() {
        setContent(PositionMenuState(realTime = true, follow = null, recording = false))
        rule.onNodeWithText("Arrêté").assertExists()
    }

    @Test
    fun `while recording the time comes before the distance, as on the chip`() {
        setContent(
            PositionMenuState(
                realTime = true,
                follow = FollowChoice.FOLLOW,
                recording = true,
                recordedMeters = 4820.0,
                recordedMillis = 72 * 60_000L,
            ),
        )
        rule.onNodeWithText("En cours · 1 h 12 · ", substring = true).assertExists()
    }

    @Test
    fun `a help line says what choosing a way to follow does`() {
        setContent(PositionMenuState(realTime = false, follow = null, recording = false))
        rule.onNodeWithText("Choisir un mode allume la position.").assertExists()
    }

    @Test
    fun `the help line says what the chosen way does, and the altitude is named`() {
        setContent(
            PositionMenuState(
                realTime = true,
                follow = FollowChoice.FOLLOW,
                recording = false,
                accuracyMeters = 4.0,
                altitudeMeters = 297.0,
            ),
        )
        rule.onNodeWithText("La carte vous suit, nord en haut.").assertExists()
        rule.onNodeWithText("alt. 297 m", substring = true).assertExists()
    }

    @Test
    fun `while waiting the panel says how many satellites are seen`() {
        setContent(
            PositionMenuState(realTime = true, follow = FollowChoice.FOLLOW, recording = false, satellitesSeen = 3),
        )
        rule.onNodeWithText("En attente du GPS… · 3 satellites vus").assertExists()
    }

    @Test
    fun `Caler l'altitude sits under the barometer, greyed while the position is off`() {
        setContent(
            PositionMenuState(
                realTime = false,
                follow = null,
                recording = false,
                barometerAvailable = true,
                barometer = true,
            ),
        )
        rule.onNodeWithText("Caler l'altitude…").assertIsNotEnabled()
        rule.onNodeWithText("Allumez la position pour caler").assertExists()
    }

    @Test
    fun `Caler l'altitude opens the calibration, and the barometer says when it is calibrated`() {
        setContent(
            PositionMenuState(
                realTime = true,
                follow = FollowChoice.FOLLOW,
                recording = false,
                barometerAvailable = true,
                barometer = true,
                barometerCalibrated = true,
            ),
        )
        rule.onNodeWithText("Corrige l'altitude du GPS · calée").assertExists()
        rule.onNodeWithText("Caler l'altitude…").performScrollTo().performClick()
        assertEquals(1, calibrations)
    }

    private var calibrations = 0
    private var barometerScreens = 0

    private fun setContent(state: PositionMenuState) {
        rule.setContent {
            PositionMenuPanel(
                state = state,
                onFollow = { follow += it },
                onRealTime = {},
                onRecorder = {},
                onBarometer = { barometer += it },
                onShare = {},
                onHelp = {},
                maxHeight = 2000.dp,
                onCalibrate = { calibrations++ },
                onOpenBarometer = { barometerScreens++ },
            )
        }
    }
}
