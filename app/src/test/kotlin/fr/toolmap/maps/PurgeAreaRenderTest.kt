package fr.toolmap.maps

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
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.tiles.TileMath
import fr.toolmap.data.storage.AreaFigures
import fr.toolmap.data.tiles.StoredTile
import fr.toolmap.data.tiles.TileKey
import fr.toolmap.storage.PurgeProgress
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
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

/**
 * « Effacer une zone » (P41.15.2, `docs/specs/library-create-purge.md` § 2): the frame and its figures, then the renders
 * of the sheet, its progress and its confirmation, to set beside the validated previews `12-purge-*.png`
 * (`-Ptoolmap.renders=<folder>`).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w411dp-h914dp-xxhdpi")
class PurgeAreaRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val fixture = MapsPanelFixture()

    // The part of the map seen above the sheet, around Chamonix.
    private val visible = ZoneShape.Rectangle(6.80, 45.85, 6.95, 45.97)

    @After
    fun tearDown() = fixture.close()

    /** Every tile of [visible] at zooms 7 to 17 in OpenStreetMap, a few in IGN Cartes. */
    private fun fill() {
        for (z in 7..17) {
            val a = TileMath.tileAt(visible.west, visible.north, z)
            val b = TileMath.tileAt(visible.east, visible.south, z)
            for (x in a.x..b.x) {
                for (y in a.y..b.y) fixture.store.put(TileKey("osm", z, x, y), StoredTile(TILE, "image/png", 1L))
            }
        }
        val c = TileMath.tileAt(6.87, 45.92, 16)
        fixture.store.put(TileKey("ign-maps", 16, c.x, c.y), StoredTile(TILE, "image/png", 1L))
    }

    /** The storage of the tiles of the map [sourceId] (a hashed id for a map that is not built in, ADR-031). */
    private fun storageOf(sourceId: String) = fixture.store.storageIdsOf(sourceId).single()

    /**
     * Opens the frame for the storage of [sourceId], shows [content] (the state of the sheet as it goes), and waits for
     * the figures.
     */
    private fun openFor(
        sourceId: String,
        content: @Composable (PurgeAreaUi) -> Unit = {},
    ): PurgeAreaUi {
        fill()
        val storageId = storageOf(sourceId)
        ShadowStatFs.registerStats(RuntimeEnvironment.getApplication().filesDir, 2_175_000, 1_490_000, 1_490_000)
        fixture.maps.refreshStorage()
        fixture.maps.purge.ask(storageId)
        fixture.maps.purge.open(visible)
        rule.setContent {
            Themed {
                Box(Modifier.fillMaxSize().background(MAP)) {
                    val ui by fixture.maps.purge.ui.collectAsState()
                    ui?.let { content(it) }
                }
            }
        }
        waitCounted()
        return fixture.maps.purge.ui.value!!
    }

    @Test
    fun `the frame counts the stored tiles of the storage it was opened for, from the default zooms`() {
        val ui = openFor("osm")
        assertEquals(7, ui.zoomFloor)
        assertEquals(17, ui.zoomCeiling)
        // The frame is about 7.3 km wide: 2 tiles across from zoom 12 (one tile of zoom 12 is 9.8 km there... and
        // 4.9 km at 13), so the default range starts where it covers 2 x 2.
        assertTrue(ui.zooms.first in 12..14)
        assertEquals(17, ui.zooms.last)
        val osm = ui.rows.first()
        assertEquals(storageOf("osm"), osm.storageId)
        assertTrue(osm.checked)
        val figures = assertNotNull(ui.figures).let { ui.figures!! }
        assertTrue(figures.tiles > 0)
        assertEquals(figures.tiles * TILE.size, figures.bytes)
        // IGN Cartes has one tile in the frame: it is offered, not checked.
        val ign = ui.shownRows().single { it.storageId == storageOf("ign-maps") }
        assertEquals(false, ign.checked)
        assertEquals(1L, ign.figures?.tiles)
        assertTrue(ui.canErase)
    }

    @Test
    fun `fewer zooms count fewer tiles, and nothing checked erases nothing`() {
        val before = openFor("osm").figures!!.tiles
        fixture.maps.purge.setZooms(16..17)
        waitCounted()
        val after = fixture.maps.purge.ui.value!!
        assertEquals(16..17, after.zooms)
        assertTrue(after.figures!!.tiles in 1 until before)
        fixture.maps.purge.setChecked(storageOf("osm"), false)
        waitCounted()
        assertEquals(false, fixture.maps.purge.ui.value!!.canErase)
    }

    private fun waitCounted() {
        val end = System.currentTimeMillis() + TIMEOUT_MS
        while (fixture.maps.purge.ui.value?.figures == null || fixture.maps.storageFigures.value == null) {
            check(System.currentTimeMillis() < end) { "Timed out waiting for the figures" }
            rule.waitForIdle()
            Thread.sleep(POLL_MS)
        }
    }

    @Test
    fun sheet() = render("purge-sheet") { it }

    @Test
    fun sheetUnfolded() = render("purge-sheet-unfolded", unfold = true) { it }

    @Test
    fun erasing() =
        render("purge-erasing") { ui ->
            ui.copy(progress = PurgeProgress(24, 36))
        }

    @Test
    fun compacting() =
        render("purge-compacting") { ui ->
            ui.copy(progress = PurgeProgress(36, 36, compacting = true))
        }

    @Test
    fun confirmation() {
        val out = folder()
        openFor("osm") { PurgeConfirmDialog(ui = sample(it), onDismiss = {}, onConfirm = {}) }
        rule.waitForIdle()
        save(out, "purge-confirmation", dialog = true)
    }

    @Test
    fun confirmationShared() {
        val out = folder()
        openFor("osm") { opened ->
            val ui =
                sample(opened).let { u ->
                    u.copy(rows = u.rows.map { if (it.checked) it.copy(sharedBy = 2) else it })
                }
            PurgeConfirmDialog(ui = ui, onDismiss = {}, onConfirm = {})
        }
        rule.waitForIdle()
        rule.onNodeWithText("Les 2 cartes qui partagent ces tuiles les perdent aussi.", substring = true).assertExists()
        save(out, "purge-confirmation-shared", dialog = true)
    }

    // The figures of the previews: 36 tiles, 1,0 Mo, zooms 13 to 17.
    private fun sample(ui: PurgeAreaUi) =
        ui.copy(
            zooms = 13..17,
            figures = AreaFigures(36, 1_048_576),
            rows =
                ui.rows.map {
                    if (it.checked) it.copy(name = "OpenStreetMap", figures = AreaFigures(36, 1_048_576)) else it
                },
        )

    private fun render(
        name: String,
        unfold: Boolean = false,
        edit: (PurgeAreaUi) -> PurgeAreaUi,
    ) {
        val out = folder()
        openFor("osm") { live ->
            Box(Modifier.fillMaxSize()) {
                PurgeAreaPanel(
                    ui = edit(sample(live)),
                    freeBytes = 6_120_000_000L,
                    onZooms = {},
                    onChecked = { _, _ -> },
                    onErase = {},
                    onClose = {},
                    onHelp = {},
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
        if (unfold) rule.onNodeWithText("Cartes").performClick()
        rule.waitForIdle()
        save(out, name)
    }

    private fun folder(): File {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        return File(folder).apply { mkdirs() }
    }

    private fun save(
        out: File,
        name: String,
        dialog: Boolean = false,
    ) {
        val node = if (dialog) rule.onNode(isDialog()) else rule.onRoot()
        val bitmap = node.captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}

private val MAP = Color(0xFFE4EBCF)
private val TILE = ByteArray(700) { it.toByte() }
private const val TIMEOUT_MS = 10_000L
private const val POLL_MS = 50L

@Composable
private fun Themed(content: @Composable () -> Unit) {
    ToolMapTheme(darkTheme = false, content = content)
}
