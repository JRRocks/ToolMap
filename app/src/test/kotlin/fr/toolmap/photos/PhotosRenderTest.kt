package fr.toolmap.photos

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import fr.toolmap.alert.AlertUi
import fr.toolmap.backup.BackupPage
import fr.toolmap.backup.BackupUi
import fr.toolmap.backup.OfflineMapFile
import fr.toolmap.core.backup.BackupArea
import fr.toolmap.core.track.BearingQuality
import fr.toolmap.core.track.GalleryAccess
import fr.toolmap.core.track.GpxLink
import fr.toolmap.core.track.PhotoSource
import fr.toolmap.core.track.TrackJson
import fr.toolmap.core.track.Waypoint
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.data.sources.SourceRepository
import fr.toolmap.data.tracks.ItemKind
import fr.toolmap.data.tracks.ItemRef
import fr.toolmap.data.tracks.TrackLibrary
import fr.toolmap.data.tracks.WaypointEntity
import fr.toolmap.maps.MapThumbnails
import fr.toolmap.tracks.TappedItemSheet
import fr.toolmap.tracks.WaypointExportSheet
import fr.toolmap.tracks.WaypointShareSheet
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.ToolMapTheme
import fr.toolmap.waypoints.WaypointDialog
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertTrue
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
import kotlin.io.path.createTempDirectory
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * PNG renders of the photos of the waypoints (P41.14.2) for the comparison with the validated previews
 * (`docs/previews/p41-waypoints/img/01-fiche-A.png`, `01-fiche-A-sans-photo.png`, `02-dialogue.png`,
 * `03-visionneuse.png`, `14-galerie-effacee-B*.png`, `14-reinstallee-visionneuse.png`). The photos are drawn by the test
 * (no real photo). Skipped unless the folder is given:
 * `./gradlew :app:testDebugUnitTest --tests '*PhotosRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w411dp-h914dp-xxhdpi")
class PhotosRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val waypoint =
        WaypointEntity(
            id = 7,
            name = "Aiguille du Midi",
            desc = "Gare du telepherique",
            lat = 45.87861,
            lon = 6.88750,
            ele = 3842.0,
            sym = "Flag, Red",
            createdAt = 0,
        )

    private val shelter =
        WaypointEntity(
            id = 8,
            name = "Abri Simond",
            lat = 45.87498,
            lon = 6.88467,
            ele = 3600.0,
            sym = "Flag, Red",
            linksJson = TrackJson.encodeLinks(listOf(GpxLink("https://www.refuges.info/point/1", "Fiche de l'abri"))),
            createdAt = 0,
        )

    private val library = TrackLibrary(emptyList(), emptyList(), emptyList(), listOf(waypoint, shelter))

    private fun photo(
        id: Long,
        bearing: Double?,
        access: GalleryAccess = GalleryAccess.OWNED,
    ) = WaypointPhoto(
        id = id,
        waypointId = 7,
        order = id.toInt() - 1,
        galleryUri = "content://media/external/images/media/$id",
        galleryName = "ToolMap_20261208_10421$id.jpg",
        galleryAccess = access,
        widthPx = 4000,
        heightPx = 3000,
        bytes = 3_600_000,
        takenAtMillis = 1_796_722_920_000L,
        originLat = if (id == 1L) 45.87942 else null,
        originLon = if (id == 1L) 6.88951 else null,
        bearingDeg = bearing,
        bearingQuality = bearing?.let { BearingQuality.AIMED },
        source = PhotoSource.PHONE_CAMERA,
    )

    private val three = listOf(photo(1, 240.0), photo(2, 344.0), photo(3, null))

    @Before
    fun setUp() {
        PhotoImages.testImages = { p -> drawn(p.id) }
    }

    @After
    fun tearDown() {
        PhotoImages.testImages = null
    }

    @Test
    fun `the photo shown dark on the map is the first one with a cone`() {
        assertEquals(0, shownPhotoIndex(three))
        assertEquals(1, shownPhotoIndex(listOf(photo(1, 240.0, GalleryAccess.GONE), photo(2, 344.0))))
        assertEquals(-1, shownPhotoIndex(listOf(photo(3, null))))
    }

    @Test
    fun `only http and https links are shown, by their domain`() {
        assertEquals("refuges.info", domainOf("https://www.refuges.info/point/1"))
        assertEquals("example.org", domainOf("http://example.org"))
        assertNull(domainOf("file:///sdcard/x.gpx"))
        assertNull(domainOf("mailto:a@b.c"))
        assertNull(domainOf("not a link"))
    }

    @Test
    fun sheetDay() = renderSheet(night = false, "photos-sheet-day", three)

    @Test
    fun sheetNight() = renderSheet(night = true, "photos-sheet-night", three)

    @Test
    fun sheetDeleted() =
        renderSheet(
            night = false,
            "photos-sheet-deleted",
            listOf(photo(1, 240.0, GalleryAccess.GONE), photo(2, 344.0), photo(3, null)),
        )

    @Test
    fun sheetWithoutPhoto() = renderSheet(night = false, "photos-sheet-none", emptyList(), ref = 8)

    /** « Partager » and « Exporter » of a waypoint with photos (P41.14.5), beside `05-partage-A.png` and `05-exporter.png`. */
    @Test
    fun shareSheet() {
        val out = folder()
        rule.setContent {
            Themed(false) {
                OnMap {
                    WaypointShareSheet("Aiguille du Midi", 3, 10_800_000L, onPhotos = {
                    }, onKmz = {}, onGpx = {}, onDismiss = {}, onGroup = {})
                }
            }
        }
        rule.waitForIdle()
        save(out, "photos-share")
    }

    @Test
    fun exportSheet() {
        val out = folder()
        rule.setContent {
            Themed(false) {
                OnMap {
                    WaypointExportSheet("Aiguille du Midi", 3, 10_800_000L, onKmz = {}, onGpx = {}, onDismiss = {})
                }
            }
        }
        rule.waitForIdle()
        save(out, "photos-export")
    }

    @Test
    fun addSheet() {
        val out = folder()
        rule.setContent {
            Themed(false) { OnMap { AddPhotoSheet("Aiguille du Midi", 3, onPick = {}, onDismiss = {}) } }
        }
        rule.waitForIdle()
        save(out, "photos-add")
    }

    @Test
    @Config(qualifiers = "fr-rFR-w320dp-h700dp-xxhdpi")
    fun dialogDay() {
        val out = folder()
        rule.mainClock.autoAdvance = false
        rule.setContent {
            Themed(false) {
                OnMap {}
                WaypointDialog(
                    initial =
                        Waypoint(
                            45.87861,
                            6.88750,
                            ele = 3842.0,
                            name = "Aiguille du Midi",
                            desc = "Gare du telepherique",
                            sym = "Flag, Red",
                        ),
                    start = 45.87861 to 6.88750,
                    defaultName = "Waypoint 1",
                    center = { 45.87861 to 6.88750 },
                    terrainElevation = { _, _ -> 3842.0 },
                    onSave = {},
                    onSaveAndGo = {},
                    onDismiss = {},
                    photos = three,
                )
            }
        }
        rule.mainClock.advanceTimeBy(1_000L)
        save(out, "photos-dialog-day")
    }

    @Test
    fun direction() = renderDirection("photos-direction", 45.0, DirectionState.COMPASS)

    /** The three states validated on 2026-12-13 (`02-direction-etats.png`, A, B, C). */
    @Test
    fun directionByHand() = renderDirection("photos-direction-hand", 52.0, DirectionState.BY_HAND)

    @Test
    fun directionRough() = renderDirection("photos-direction-rough", 47.0, DirectionState.COMPASS_ROUGH)

    @Test
    fun directionFromExif() = renderDirection("photos-direction-exif", 120.0, DirectionState.FROM_EXIF)

    private fun renderDirection(
        name: String,
        bearing: Double,
        state: DirectionState,
    ) {
        val out = folder()
        var compass = false
        rule.setContent {
            Themed(false) {
                Box(Modifier.fillMaxSize().background(Color(0xFFE4EBCF))) {
                    PhotoDirectionPanel(
                        photo = photo(4, null),
                        bearingDeg = bearing,
                        onKeep = {},
                        onClose = {},
                        onHelp = {},
                        modifier = Modifier.align(Alignment.BottomCenter),
                        state = state,
                        onCompass = { compass = true },
                    )
                }
            }
        }
        rule.waitForIdle()
        save(out, name)
        if (state == DirectionState.BY_HAND || state == DirectionState.FROM_EXIF) {
            // The line of state puts the cone back on the compass.
            rule.onNodeWithText(
                if (state ==
                    DirectionState.BY_HAND
                ) {
                    "Réglée à la main"
                } else {
                    "Lue dans la photo"
                },
            ).performClick()
            assertTrue(compass)
        }
    }

    /** The « Sauvegarder » page with the photos (P41.14.7), to set beside `08-sauvegarde-A.png`. */
    @Test
    fun backup() {
        val out = folder()
        val thumbnails =
            MapThumbnails(
                OkHttpClient(),
                SourceRepository(File(createTempDirectory("sources").toFile(), "s"), emptyList()),
            )
        val ui =
            BackupUi(
                areaBytes =
                    mapOf(
                        BackupArea.DATABASE to 148_000L,
                        BackupArea.PHOTOS to 14_400_000L,
                        BackupArea.STATE to 897L,
                    ),
                photoCount = 4,
                offlineMaps =
                    listOf(
                        OfflineMapFile("osm.mbtiles", "OpenStreetMap", "osm", 7_200_000L),
                        OfflineMapFile("terrarium.mbtiles", "Terrarium (altitudes)", "terrarium", 296_000L),
                        OfflineMapFile("snow.mbtiles", "SnowBase Map", "snow", 192_000L),
                    ),
                tiles = setOf("osm.mbtiles"),
            )
        rule.setContent {
            Themed(false) {
                BackupPage(
                    ui = ui,
                    thumbnails = thumbnails,
                    snackbar = remember { SnackbarHostState() },
                    onBack = {},
                    onToggleAreas = {},
                    onToggleTiles = {},
                    onCreate = {},
                    onChoose = {},
                    onRestart = {},
                    onCancelPending = {},
                    onHideReport = {},
                )
            }
        }
        rule.waitForIdle()
        save(out, "photos-backup")
    }

    @Test
    fun viewer() = renderViewer("photos-viewer", three)

    @Test
    fun viewerDeleted() =
        renderViewer(
            "photos-viewer-deleted",
            listOf(photo(1, 240.0, GalleryAccess.GONE), photo(2, 344.0), photo(3, null)),
        )

    @Test
    fun viewerInGallery() =
        renderViewer("photos-viewer-lost", listOf(photo(1, 240.0, GalleryAccess.LOST), photo(2, 344.0), photo(3, null)))

    private fun renderSheet(
        night: Boolean,
        name: String,
        photos: List<WaypointPhoto>,
        ref: Long = 7,
    ) {
        val out = folder()
        rule.setContent {
            Themed(night) {
                OnMap {}
                TappedItemSheet(
                    ref = ItemRef(ItemKind.WAYPOINT, ref),
                    library = library,
                    from = 45.92530 to 6.86960,
                    onDetails = {},
                    onHide = {},
                    onEdit = {},
                    onGoTo = {},
                    onShare = { _, _ -> },
                    onExport = { _, _ -> },
                    onDelete = {},
                    alerts = AlertUi(),
                    onFollow = {},
                    onStopFollowing = {},
                    onWatch = {},
                    onDismiss = {},
                    photos = SheetPhotos(photos, onOpen = {}, onAdd = {}),
                )
            }
        }
        rule.waitForIdle()
        save(out, name)
    }

    private fun renderViewer(
        name: String,
        photos: List<WaypointPhoto>,
    ) {
        val out = folder()
        rule.setContent {
            Themed(false) {
                PhotoViewer(
                    waypointName = "Aiguille du Midi",
                    waypointLat = 45.87861,
                    waypointLon = 6.88750,
                    photos = photos,
                    startIndex = 0,
                    actions = PhotoViewerActions({}, {}, {}, {}, {}, {}),
                    onDismiss = {},
                )
            }
        }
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
    ) {
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** A drawn landscape (sky, a peak, snow), different for each photo: no real photo, no EXIF, no position. */
    private fun drawn(id: Long): Bitmap {
        val bitmap = Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val sky =
            Paint().apply {
                shader =
                    LinearGradient(0f, 0f, 0f, 300f, 0xFF3A74B8.toInt(), 0xFFA9CDEB.toInt(), Shader.TileMode.CLAMP)
            }
        canvas.drawRect(0f, 0f, 400f, 300f, sky)
        val rock = Paint().apply { color = if (id == 2L) 0xFF8FA3B0.toInt() else 0xFF7B7F86.toInt() }
        val peak =
            Path().apply {
                moveTo(120f + id * 20, 260f)
                lineTo(200f, 60f + id * 15)
                lineTo(280f - id * 10, 260f)
                close()
            }
        canvas.drawPath(peak, rock)
        canvas.drawRect(0f, 240f, 400f, 300f, Paint().apply { color = 0xFFF2F6FA.toInt() })
        return bitmap
    }
}

@Composable
private fun Themed(
    night: Boolean,
    content: @Composable () -> Unit,
) {
    ToolMapTheme(darkTheme = night) {
        CompositionLocalProvider(LocalFormats provides Formats(), content = content)
    }
}

@Composable
private fun OnMap(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xFFE4EBCF))) { content() }
}
