package fr.toolmap.download

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.layers.RangeLogic
import fr.toolmap.core.maps.AreaCorner
import fr.toolmap.data.storage.StorageManager
import fr.toolmap.data.tiles.MbTilesStore
import fr.toolmap.data.tiles.StoredTile
import fr.toolmap.data.tiles.TileKey
import fr.toolmap.maps.MapsPanelFixture
import fr.toolmap.maps.SaveAreaPanel
import fr.toolmap.maps.offlineOpenData
import fr.toolmap.storage.StorageScreen
import fr.toolmap.storage.StorageViewModel
import fr.toolmap.storage.TilePurgeScheduler
import fr.toolmap.testing.RenderTheme
import fr.toolmap.testing.stopTurningLooper
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowStatFs
import java.io.File
import java.io.FileOutputStream
import kotlin.test.assertTrue

/**
 * PNG renders of « Téléchargements et stockage » (P29.7, « Poids »): the sheet of the zone (folded and unfolded), the
 * downloads and the storage, by day and by night, for the comparison with the validated preview where no emulator is
 * at hand. Skipped unless the folder is given:
 * `./gradlew :app:testDebugUnitTest --tests '*OfflineRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h760dp-xxhdpi")
class OfflineRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val closing = ArrayList<() -> Unit>()

    @After
    fun tearDown() = closing.forEach { it() }

    @Test
    fun zoneDay() = renderZone(night = false, "zone-day")

    @Test
    fun zoneNight() = renderZone(night = true, "zone-night")

    @Test
    fun zoneUnfoldedDay() = renderZone(night = false, "zone-unfolded-day", unfold = true)

    /** P41.4.6, image 28 (question 10 a): « Altitudes (soleil, vue) » under « Altitudes (pour IGN Pentes (montagne)) ». */
    @Test
    fun zoneReliefUnfolded() = renderRelief("zone-relief-unfolded", unfold = true)

    /** P41.4.6, image 30 (question 11 a): folded, the summary names the elevation tiles and their weight. */
    @Test
    fun zoneReliefFolded() = renderRelief("zone-relief-folded", unfold = false)

    /** P41.4.6, image 32: four maps, the last name cut, « 4 sur 4 » and the mention whole. */
    @Test
    fun zoneReliefCut() = renderRelief("zone-relief-cut", unfold = false, under = listOf("ign-ortho", "osm"))

    @Test
    fun downloadsDay() = renderDownloads(night = false, "downloads-day")

    @Test
    fun downloadsNight() = renderDownloads(night = true, "downloads-night")

    @Test
    fun storageDay() = renderStorage(night = false, "storage-day")

    @Test
    fun storageNight() = renderStorage(night = true, "storage-night")

    @Test
    @Config(qualifiers = "fr-rFR-w411dp-h891dp-xhdpi")
    fun downloadsEraseMenu() = renderErase("downloads-erase-menu", confirm = false)

    @Test
    @Config(qualifiers = "fr-rFR-w411dp-h891dp-xhdpi")
    fun downloadsEraseConfirmation() = renderErase("downloads-erase-confirmation", confirm = true)

    // « Effacer ses tuiles » of a finished zone (P41.15.3), beside `img/13-telechargements-menu.png`.
    private fun renderErase(
        name: String,
        confirm: Boolean,
    ) {
        val out = folder()
        val fixture = DownloadFixture()
        closing += { fixture.close() }
        fixture.fillDone()
        rule.setContent { Themed(night = false) { DownloadScreen(vm = fixture.vm, onBack = {}, onSelectZone = {}) } }
        rule.onNodeWithContentDescription("Actions sur « Zone du 8 déc. 2026 à 18:11 »").performClick()
        rule.waitForIdle()
        if (!confirm) {
            save(out, name)
            return
        }
        rule.onNodeWithText("Effacer ses tuiles").performClick()
        rule.waitForIdle()
        val bitmap = rule.onNode(isDialog()).captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun folder(): File {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        return File(folder).apply { mkdirs() }
    }

    private fun renderZone(
        night: Boolean,
        name: String,
        unfold: Boolean = false,
    ) {
        val out = folder()
        val fixture = MapsPanelFixture(builtin = true)
        closing += { fixture.close() }
        ShadowStatFs.registerStats(RuntimeEnvironment.getApplication().filesDir, 1_250_000, 1_220_000, 1_220_000)
        // IGN Cartes and OpenTopoMap checked, the IGN slopes not: « 2 sur 3 », as in the preview.
        fixture.vm.addLayer("opentopomap")
        fixture.maps.openSaveArea(ZoneShape.Rectangle(5.90, 45.40, 6.00, 45.50), 13, fixture.vm.state.value.stack)
        fixture.maps.setAreaChecked("ign-pentes", false)
        rule.setContent {
            Themed(night) {
                Box(Modifier.fillMaxSize().background(MAP)) {
                    val area by fixture.maps.area.collectAsState()
                    area?.let { ui ->
                        SaveAreaPanel(
                            ui = ui,
                            currentTileZoom = 13.3,
                            maps = fixture.maps,
                            onSave = {},
                            onClose = {},
                            onHelp = {},
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
        val end = System.currentTimeMillis() + TIMEOUT_MS
        while (fixture.maps.area.value?.estimating != false || fixture.maps.storageFigures.value == null) {
            check(System.currentTimeMillis() < end) { "Timed out waiting for the estimate" }
            rule.waitForIdle()
            Thread.sleep(POLL_MS)
        }
        if (unfold) rule.onNodeWithText("Cartes").performClick()
        rule.waitForIdle()
        save(out, name)
    }

    private fun renderRelief(
        name: String,
        unfold: Boolean,
        under: List<String> = emptyList(),
    ) {
        val out = folder()
        val fixture = MapsPanelFixture(builtin = true)
        closing += { fixture.close() }
        ShadowStatFs.registerStats(RuntimeEnvironment.getApplication().filesDir, 1_250_000, 1_220_000, 1_220_000)
        // The maps of images 26 to 32: IGN Pentes (montagne) above 1500 m over OpenTopoMap, « Soleil et vue » used.
        val vm = fixture.vm
        for (layer in vm.state.value.stack.topToBottom()) vm.removeLayer(layer.id)
        for (id in under) vm.addLayer(id)
        vm.addLayer("opentopomap")
        vm.addLayer("ign-pentes")
        val slopes = vm.state.value.stack.topToBottom().first { it.sourceId == "ign-pentes" }
        vm.setElevationRange(slopes.id, SLOPES_FROM, null, RangeLogic.AND)
        fixture.settings.update { it.copy(maps = it.maps.copy(reliefUsed = true)) }
        // The zone of the renders of the session « sortie » (10 x 10 km, tools/relief/zone_tiles.py).
        fixture.maps.openSaveArea(ZoneShape.Rectangle(6.70, 45.80, 7.10, 46.10), 13, vm.state.value.stack)
        fixture.maps.dragCorner(AreaCorner.NORTH_WEST, 45.999432, 6.826288)
        fixture.maps.dragCorner(AreaCorner.SOUTH_EAST, 45.909449, 6.955427)
        fixture.maps.setAreaMaxZoom(15)
        rule.setContent {
            Themed(false) {
                Box(Modifier.fillMaxSize().background(MAP)) {
                    val area by fixture.maps.area.collectAsState()
                    area?.let { ui ->
                        SaveAreaPanel(
                            ui = ui,
                            currentTileZoom = 13.3,
                            maps = fixture.maps,
                            onSave = {},
                            onClose = {},
                            onHelp = {},
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
        val end = System.currentTimeMillis() + TIMEOUT_MS
        while (fixture.maps.area.value?.estimating != false || fixture.maps.storageFigures.value == null) {
            check(System.currentTimeMillis() < end) { "Timed out waiting for the estimate" }
            rule.waitForIdle()
            Thread.sleep(POLL_MS)
        }
        val ui = checkNotNull(fixture.maps.area.value)
        assertTrue(ui.rows.single { it.isRelief }.checked)
        if (unfold) {
            rule.onNodeWithText("Cartes").performClick()
            rule.waitForIdle()
            rule.onNodeWithText("Altitudes (soleil, vue)").performScrollTo()
        } else {
            // The mention is whole, whatever the names cut before it.
            rule.onNodeWithText("altitudes", substring = true).assertExists()
            rule.onNodeWithText(
                if (under.isEmpty()) "2\u00A0sur\u00A02" else "4\u00A0sur\u00A04",
                substring = true,
            ).assertExists()
        }
        rule.waitForIdle()
        save(out, name)
    }

    private fun renderDownloads(
        night: Boolean,
        name: String,
    ) {
        val out = folder()
        val fixture = DownloadFixture()
        closing += { fixture.close() }
        fixture.fill()
        rule.setContent { Themed(night) { DownloadScreen(vm = fixture.vm, onBack = {}, onSelectZone = {}) } }
        rule.waitForIdle()
        save(out, name)
    }

    private fun renderStorage(
        night: Boolean,
        name: String,
    ) {
        val out = folder()
        val fixture = DownloadFixture()
        val store = MbTilesStore(File(fixture.root, "storage-tiles"), fixture.repository)
        val app = RuntimeEnvironment.getApplication()
        // 10,4 Go in all, 5,0 Go free, as in the preview.
        ShadowStatFs.registerStats(app.filesDir, 2_539_062, 1_220_703, 1_220_703)
        val png = ByteArray(TILE_BYTES) { it.toByte() }
        for ((id, tiles) in listOf("ign-maps" to 60, "ign-scan25" to 30, "opentopomap" to 20, "osm" to 8)) {
            for (x in 0 until tiles) store.put(TileKey(id, 14, x, x), StoredTile(png, "image/png", 1L))
        }
        val vm =
            StorageViewModel(
                app,
                StorageManager(store, fixture.repository),
                fixture.repository,
                TilePurgeScheduler { error("no WorkManager") },
                offlineOpenData(File(fixture.root, "datasets"), store),
            )
        closing += {
            vm.stopTurningLooper()
            store.close()
            fixture.close()
        }
        rule.setContent { Themed(night) { StorageScreen(vm = vm, onBack = {}) } }
        val end = System.currentTimeMillis() + TIMEOUT_MS
        while (vm.state.value.busy || vm.state.value.usages.isEmpty()) {
            check(System.currentTimeMillis() < end) { "Timed out waiting for the storage" }
            rule.waitForIdle()
            Thread.sleep(POLL_MS)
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
}

private val MAP = Color(0xFFE4EBCF)
private const val TIMEOUT_MS = 10_000L
private const val POLL_MS = 50L
private const val SLOPES_FROM = 1500
private const val TILE_BYTES = 20_000

@Composable
private fun Themed(
    night: Boolean,
    content: @Composable () -> Unit,
) {
    RenderTheme(night = night, content = content)
}
