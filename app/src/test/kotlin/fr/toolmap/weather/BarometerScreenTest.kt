package fr.toolmap.weather

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.settings.PressureUnit
import fr.toolmap.data.weather.WeatherStatus
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalAppSettings
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.ToolMapTheme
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
 * The « Baromètre » screen (P41.3.5, spec § 9.2, previews 06 and 09): the figures of the story in hPa and in mmHg, the
 * curve said to TalkBack, « 3 jours », the threshold that opens the alerts, before 3 hours and before any measure.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp")
class BarometerScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private var alerts = 0
    private val locale = Locale.getDefault()

    // The decimal comma of the French phones the previews show (« −4,4 hPa »).
    @Before
    fun setUp() = Locale.setDefault(Locale.FRANCE)

    @After
    fun tearDown() = Locale.setDefault(locale)

    private fun setScreen(
        status: WeatherStatus,
        settings: AppSettings = AppSettings(),
        now: Long = WeatherStory.end,
    ) {
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                CompositionLocalProvider(LocalFormats provides Formats(settings), LocalAppSettings provides settings) {
                    BarometerScreen(
                        status = status,
                        thresholdHpa = settings.alerts.pressureDropHpa,
                        onBack = {},
                        onOpenAlerts = { alerts++ },
                        zone = WeatherStory.zone,
                        nowMinute = now,
                    )
                }
            }
        }
    }

    @Test
    fun `the pressure, its tendency and the rows of the story`() {
        setScreen(WeatherStory.status())
        listOf(
            "Pression au niveau de la mer",
            "1010",
            "hPa",
            "−4,4 hPa en 3 h · baisse rapide",
            "24 h",
            "3 jours",
            "Dernière mesure",
            "06:30 · au repos",
            "Pression mesurée",
            "763,38 hPa à 2300 m",
            "Seuil d'alerte",
            "3 hPa en 3 h",
        ).forEach { rule.onNodeWithText(it).assertExists() }
        rule.onNodeWithText("Une tendance, pas une prévision", substring = true).assertExists()
    }

    @Test
    fun `the curve is said to TalkBack, with the time of the alert`() {
        setScreen(WeatherStory.status())
        rule
            .onNodeWithContentDescription(
                "Courbe des dernières 24 h : 1016 hPa au début, 1010 hPa à la fin, au plus bas 1010 hPa, " +
                    "au plus haut 1016 hPa. Alerte à 04:25.",
            ).assertExists()
    }

    @Test
    fun `in mmHg every figure follows the unit, and the threshold says its hectopascals`() {
        setScreen(WeatherStory.status(), AppSettings(pressure = PressureUnit.MMHG))
        listOf("758", "mmHg", "−3,3 mmHg en 3 h · baisse rapide", "572,58 mmHg à 2300 m", "2,3 mmHg en 3 h (3 hPa)")
            .forEach { rule.onNodeWithText(it).assertExists() }
    }

    @Test
    fun `3 jours shows the curve of the three days`() {
        setScreen(WeatherStory.status(hours = 72))
        rule.onNodeWithText("3 jours").performClick()
        rule.onNodeWithContentDescription("Courbe des 3 derniers jours : ", substring = true).assertExists()
    }

    @Test
    fun `the threshold row opens the alerts`() {
        setScreen(WeatherStory.status())
        rule.onNodeWithText("Seuil d'alerte").performScrollTo().performClick()
        assertEquals(1, alerts)
    }

    @Test
    fun `before 3 hours of measures the pill says when the tendency comes`() {
        setScreen(WeatherStory.status(hours = 2))
        rule.onNodeWithText("Tendance après 3 h de mesures").assertExists()
        rule.onAllNodesWithText(" en 3 h · ", substring = true).assertCountEquals(0)
    }

    @Test
    fun `before any measure the screen says so, without curve, and keeps the threshold`() {
        setScreen(WeatherStatus(loaded = true))
        rule.onNodeWithText("Pas encore de mesure").assertExists()
        rule.onAllNodesWithText("24 h").assertCountEquals(0)
        rule.onAllNodesWithText("Dernière mesure").assertCountEquals(0)
        rule.onNodeWithText("Seuil d'alerte").assertExists()
    }

    @Test
    fun `a last measure of another day gives its day`() {
        setScreen(WeatherStory.status(), now = WeatherStory.minute(10, 9, 0))
        rule.onNodeWithText("9 déc. 06:30 · au repos").assertExists()
    }
}
