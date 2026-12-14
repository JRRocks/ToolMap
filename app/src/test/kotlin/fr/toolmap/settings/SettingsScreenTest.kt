package fr.toolmap.settings

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import fr.toolmap.core.avalanche.KeyStatus
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.settings.BearingUnit
import fr.toolmap.core.settings.PressureUnit
import fr.toolmap.core.settings.ThemeMode
import fr.toolmap.data.avalanche.BraClient
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalAppSettings
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.ToolMapTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * « Réglages » since P29.9 (« Loupe »): the search over the ten categories, whose results are the settings themselves;
 * the pages of the categories with their tabs; switches, segmented choices and sliders in the rows; « Rétablir » with
 * « Annuler »; Back closing the page, then the search.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w412dp-h2400dp")
class SettingsScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val server = MockWebServer().apply { start() }

    private val vm =
        SettingsViewModel(
            SettingsStore(File.createTempFile("settings", ".json").apply { delete() }),
            BraClient(OkHttpClient(), server.url("/public/DPBRA/v1/")),
            FakePressureSource(available = true),
        )

    // « Vérifier » runs in the scope of the view model: on the test's thread, so that its answer is seen at once.
    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        server.shutdown()
    }

    private fun setContent(onBack: () -> Unit = {}) {
        rule.setContent {
            val settings: AppSettings by vm.settings.collectAsState()
            ToolMapTheme(darkTheme = false, gloves = settings.gloves) {
                CompositionLocalProvider(
                    LocalAppSettings provides settings,
                    LocalFormats provides Formats(settings),
                ) {
                    SettingsScreen(vm = vm, onBack = onBack, onOpenBackup = {}, onOpenMultiZoom = {})
                }
            }
        }
    }

    private fun search(text: String) {
        rule.onNode(hasSetTextAction()).performTextInput(text)
        rule.waitForIdle()
    }

    private fun pressBack() {
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
    }

    @Test
    fun `a page opened from the map goes back to the map with one Back, from the list to the list`() {
        var backs = 0
        vm.open(SettingsCategory.AVALANCHE)
        setContent(onBack = { backs++ })
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertEquals(1, backs)
        // From « Réglages… » of the menu: the page goes back to the list first, as before.
        vm.openList()
        vm.category = SettingsCategory.AVALANCHE
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertNull(vm.category)
        assertEquals(1, backs)
    }

    @Test
    fun `the list shows the search field and the ten categories, closed`() {
        setContent()
        rule.onAllNodesWithText("Rechercher un réglage").assertCountEquals(1)
        CATEGORIES.forEach { rule.onAllNodesWithText(it).assertCountEquals(1) }
        rule.onAllNodesWithText("Thème").assertCountEquals(0)
    }

    @Test
    fun `a category opens on its page, whose tabs lead to the others`() {
        setContent()
        rule.onNodeWithText("Affichage").performClick()
        rule.onAllNodesWithText("Thème").assertCountEquals(1)
        rule.onAllNodesWithText("Sombre").assertCountEquals(1)
        rule.onAllNodesWithText("Fond opaque des menus").assertCountEquals(1)
        rule.onNodeWithText("Carte").performClick()
        rule.onAllNodesWithText("Thème").assertCountEquals(0)
        rule.onAllNodesWithText("Zooms manquants").assertCountEquals(1)
        rule.onAllNodesWithText("Boutons + et − à gauche").assertCountEquals(1)
        rule.onAllNodesWithText("Complétés sur 3 niveaux").assertCountEquals(1)
        assertEquals(SettingsCategory.CANVAS, vm.category)
    }

    @Test
    fun `cap finds its category and four settings of three categories, with the category on their second line`() {
        setContent()
        search("cap")
        rule.onAllNodesWithText("Position et cap").assertCountEquals(1)
        rule.onAllNodesWithText("Catégorie").assertCountEquals(1)
        rule.onAllNodesWithText("Unité de cap").assertCountEquals(1)
        rule.onAllNodesWithText("Unités et coordonnées · Degrés (360° par tour)").assertCountEquals(1)
        rule.onAllNodesWithText("Affichage du cap GNSS").assertCountEquals(1)
        rule.onAllNodesWithText("Position et cap · Flèche de direction du déplacement").assertCountEquals(1)
        rule.onAllNodesWithText("Affichage du cap actuel").assertCountEquals(1)
        rule.onAllNodesWithText("Mode explorateur automatique").assertCountEquals(1)
        rule.onAllNodesWithText("Thème").assertCountEquals(0)
        // The names that hold the word first, then the setting found in its explanation.
        val top = { text: String -> rule.onNodeWithText(text).fetchSemanticsNode().boundsInRoot.top }
        assertTrue(top("Affichage du cap actuel") < top("Mode explorateur automatique"))
    }

    @Test
    fun `a result is the setting itself, usable in place`() {
        setContent()
        search("unite de cap")
        rule.onNodeWithText("Grades").performClick()
        rule.waitForIdle()
        assertEquals(BearingUnit.GRADIANS, vm.settings.value.bearing)
        rule.onAllNodesWithText("Unités et coordonnées · Grades (400 par tour)").assertCountEquals(1)
    }

    @Test
    fun `the search reads the explanations and the options, without accents`() {
        setContent()
        search("SOMBRE")
        rule.onAllNodesWithText("Thème").assertCountEquals(1)
        rule.onNodeWithContentDescription("Effacer la recherche").performClick()
        search("ecart tolere")
        rule.onAllNodesWithText("Écart toléré").assertCountEquals(1)
    }

    @Test
    fun `no result says so and offers to clear the search`() {
        setContent()
        search("zzzz")
        rule.onAllNodesWithText("Aucun réglage ne contient ce mot.").assertCountEquals(1)
        rule.onNodeWithText("Effacer la recherche").performClick()
        rule.waitForIdle()
        assertEquals("", vm.query)
        rule.onAllNodesWithText("Unités et coordonnées").assertCountEquals(1)
    }

    @Test
    fun `Back closes the page, then clears the search`() {
        setContent()
        search("cap")
        rule.onNodeWithText("Position et cap").performClick()
        rule.onAllNodesWithText("Recentrage automatique", substring = true).assertCountEquals(1)
        pressBack()
        assertNull(vm.category)
        assertEquals("cap", vm.query)
        pressBack()
        assertEquals("", vm.query)
    }

    @Test
    fun `the loupe of a page goes back to the search`() {
        setContent()
        rule.onNodeWithText("Alertes").performClick()
        rule.onNodeWithContentDescription("Rechercher un réglage").performClick()
        rule.waitForIdle()
        assertNull(vm.category)
        rule.onAllNodesWithText("Rechercher un réglage").assertCountEquals(1)
    }

    @Test
    fun `a switch toggles from anywhere on its row`() {
        setContent()
        rule.onNodeWithText("Affichage").performClick()
        rule.onNodeWithText("Mode gants").performClick()
        rule.waitForIdle()
        assertTrue(vm.settings.value.gloves)
    }

    @Test
    fun `the radius only shows while the proximity alert is on`() {
        setContent()
        rule.onNodeWithText("Alertes").performClick()
        rule.onAllNodesWithText("Rayon par défaut").assertCountEquals(1)
        rule.onNodeWithText("Alerte de proximité").performClick()
        rule.waitForIdle()
        rule.onAllNodesWithText("Rayon par défaut").assertCountEquals(0)
    }

    @Test
    fun `the pressure alert offers its threshold and the watch only while it is on`() {
        setContent()
        rule.onNodeWithText("Alertes").performClick()
        rule.onNodeWithText("Baromètre : prévient quand la pression baisse vite").assertExists()
        rule.onNodeWithText("Baisse qui déclenche l'alerte").assertExists()
        rule.onNodeWithText("3 hPa en 3 h").assertExists()
        rule.onNodeWithText("Mesurer aussi GPS éteint").assertExists()
        rule.onNodeWithText("Une mesure de 2 s toutes les 10 min : moins de 1 % de batterie par jour").assertExists()
        rule.onNodeWithText("Alerte de chute de pression").performScrollTo().performClick()
        rule.waitForIdle()
        assertFalse(vm.settings.value.alerts.pressureDropEnabled)
        rule.onAllNodesWithText("Baisse qui déclenche l'alerte").assertCountEquals(0)
        rule.onAllNodesWithText("Mesurer aussi GPS éteint").assertCountEquals(0)
    }

    @Test
    fun `the watch with the GPS off is the option B of the user, and the threshold follows the unit`() {
        val locale = Locale.getDefault()
        // The decimal comma of the French phones the previews show (« 2,3 mmHg »).
        Locale.setDefault(Locale.FRANCE)
        try {
            vm.update { it.copy(pressure = PressureUnit.MMHG) }
            setContent()
            rule.onNodeWithText("Alertes").performClick()
            rule.onNodeWithText("2,3 mmHg en 3 h (3 hPa)").assertExists()
            rule.onNodeWithText("Mesurer aussi GPS éteint").performScrollTo().performClick()
            rule.waitForIdle()
            assertFalse(vm.settings.value.alerts.pressureWatchWithoutGps)
            assertTrue(vm.settings.value.alerts.pressureDropEnabled)
        } finally {
            Locale.setDefault(locale)
        }
    }

    @Test
    fun `a phone without barometer shows the pressure alert greyed, with its reason`() {
        val bare =
            SettingsViewModel(
                SettingsStore(File.createTempFile("settings", ".json").apply { delete() }),
                BraClient(OkHttpClient(), server.url("/public/DPBRA/v1/")),
                FakePressureSource(available = false),
            )
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                CompositionLocalProvider(LocalFormats provides Formats(AppSettings())) {
                    SettingsScreen(vm = bare, onBack = {}, onOpenBackup = {}, onOpenMultiZoom = {})
                }
            }
        }
        rule.onNodeWithText("Alertes").performClick()
        rule.onNodeWithText("Ce téléphone n'a pas de baromètre").assertExists()
        rule.onNodeWithText("Alerte de chute de pression").assertIsNotEnabled()
        rule.onAllNodesWithText("Baisse qui déclenche l'alerte").assertCountEquals(0)
        rule.onAllNodesWithText("Mesurer aussi GPS éteint").assertCountEquals(0)
    }

    @Test
    fun `opened at the alerts from the barometer, Back goes back there`() {
        var backs = 0
        vm.openPage(SettingsCategory.ALERTS)
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                CompositionLocalProvider(LocalFormats provides Formats(AppSettings())) {
                    SettingsScreen(vm = vm, onBack = { backs++ }, onOpenBackup = {}, onOpenMultiZoom = {})
                }
            }
        }
        rule.onNodeWithText("Alerte de chute de pression").assertExists()
        pressBack()
        assertEquals(1, backs)
        assertNull(vm.category)
        assertNull(vm.openedAt)
    }

    @Test
    fun `Rétablir applies the defaults and Annuler brings the settings back`() {
        vm.update { it.copy(theme = ThemeMode.DARK) }
        setContent()
        rule.onNodeWithContentDescription("Plus d'options").performClick()
        rule.onNodeWithText("Rétablir les réglages par défaut").performClick()
        rule.waitForIdle()
        assertEquals(ThemeMode.SYSTEM, vm.settings.value.theme)
        rule.onAllNodesWithText("Réglages par défaut rétablis").assertCountEquals(1)
        rule.onNodeWithText("Annuler").performClick()
        rule.waitForIdle()
        assertEquals(ThemeMode.DARK, vm.settings.value.theme)
    }

    @Test
    fun `Annuler after Rétablir brings back the red night and leaves the lock screen as it was`() {
        vm.update { it.copy(maps = it.maps.copy(nightMode = true), showOverLockScreen = false) }
        assertTrue(vm.settings.value.maps.redNight)
        setContent()
        rule.onNodeWithContentDescription("Plus d'options").performClick()
        rule.onNodeWithText("Rétablir les réglages par défaut").performClick()
        rule.waitForIdle()
        assertFalse(vm.settings.value.maps.redNight)
        rule.onNodeWithText("Annuler").performClick()
        rule.waitForIdle()
        assertTrue(vm.settings.value.maps.redNight)
        assertFalse(vm.settings.value.showOverLockScreen)
    }

    @Test
    fun `the backup opens from the page of Stockage`() {
        var opened = 0
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                CompositionLocalProvider(LocalFormats provides Formats(AppSettings())) {
                    SettingsScreen(vm = vm, onBack = {}, onOpenBackup = { opened++ })
                }
            }
        }
        rule.onNodeWithText("Stockage et sauvegarde").performScrollTo().performClick()
        rule.onNodeWithText("Sauvegarde et restauration…").performClick()
        assertEquals(1, opened)
    }

    @Test
    fun `the avalanche key is masked, saved as typed and checked against Météo-France`() {
        setContent()
        rule.onNodeWithText("Avalanche").performClick()
        rule.onAllNodesWithText("Bulletins d'avalanche").assertCountEquals(1)
        rule.onAllNodesWithText("Météo-France · massifs français").assertCountEquals(1)
        rule.onNode(hasSetTextAction()).performTextReplacement(" $KEY\n")
        rule.waitForIdle()
        // Spaces and line breaks of a paste dropped; only the last 4 characters shown.
        assertEquals(KEY, vm.settings.value.avalanche.apiKey)
        rule.onAllNodesWithText("••••••••••••••••" + KEY.takeLast(4)).assertCountEquals(1)
        val field = rule.onNode(hasSetTextAction()).fetchSemanticsNode().config
        assertEquals("••••••••••••••••" + KEY.takeLast(4), field[SemanticsProperties.EditableText].text)
        assertTrue(SemanticsProperties.Password in field)

        server.enqueue(MockResponse().setResponseCode(403))
        rule.onNodeWithText("Vérifier").performClick()
        rule.waitUntil(WAIT_MS) { vm.settings.value.avalanche.keyCheck != null }
        assertEquals(KeyStatus.NO_SUBSCRIPTION, vm.settings.value.avalanche.keyCheck?.status)
        assertEquals(KEY, server.takeRequest().getHeader("apikey"))
        // The state is set before the screen shows it: wait for the text, not only for the state.
        rule.waitUntil(WAIT_MS) { rule.onAllNodesWithText("Abonnement manquant").fetchSemanticsNodes().size == 1 }

        server.enqueue(MockResponse().setResponseCode(401))
        rule.onNodeWithText("Vérifier").performClick()
        rule.waitUntil(WAIT_MS) { vm.settings.value.avalanche.keyCheck?.status == KeyStatus.REFUSED }
        // The state is set before the screen shows it: wait for the text, not only for the state.
        rule.waitUntil(WAIT_MS) { rule.onAllNodesWithText("Clé refusée").fetchSemanticsNodes().size == 1 }

        server.enqueue(MockResponse().setResponseCode(200))
        rule.onNodeWithText("Vérifier").performClick()
        rule.waitUntil(WAIT_MS) { vm.settings.value.avalanche.keyCheck?.status == KeyStatus.VALID }
        rule.waitUntil(WAIT_MS) {
            rule.onAllNodesWithText("Valable · vérifiée le ", substring = true).fetchSemanticsNodes().size == 1
        }

        // A new key forgets the answer about the old one.
        rule.onNode(hasSetTextAction()).performTextReplacement(KEY + "z")
        rule.waitForIdle()
        assertNull(vm.settings.value.avalanche.keyCheck)
        rule.onAllNodesWithText("Valable · vérifiée le ", substring = true).assertCountEquals(0)
    }

    @Test
    fun `the defaults keep the avalanche key`() {
        vm.setAvalancheKey(KEY)
        vm.update { it.copy(gloves = true) }
        vm.update { it.defaults() }
        assertEquals(KEY, vm.settings.value.avalanche.apiKey)
        assertEquals(false, vm.settings.value.gloves)
    }

    private companion object {
        /** A made-up key, of the shape of the real ones. */
        const val KEY = "eyJ0ZXN0IjoidG9vbG1hcCJ9.c2FtcGxlS2V5Rm9yVGVzdHM3ZjlhMTIz"
        const val WAIT_MS = 5_000L
        val CATEGORIES =
            listOf(
                "Unités et coordonnées",
                "Affichage",
                "Carte",
                "Grille et informations",
                "Repères et traces",
                "Position et cap",
                "Enregistreur de trace",
                "Alertes",
                "Avalanche",
                "Stockage et sauvegarde",
            )
    }
}
