package fr.toolmap.share

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.p2p.GroupItemKind
import fr.toolmap.core.p2p.GroupPhoto
import fr.toolmap.core.p2p.GroupPhotos
import fr.toolmap.core.p2p.GroupPoint
import fr.toolmap.core.p2p.MemberStatus
import fr.toolmap.core.p2p.MemberView
import fr.toolmap.core.track.BearingQuality
import fr.toolmap.core.track.GalleryAccess
import fr.toolmap.core.track.PhotoSource
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.photos.GroupPhotoImages
import fr.toolmap.photos.PhotoImages
import fr.toolmap.ui.Formats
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
import java.util.Base64
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The photo of a waypoint sent to the group (P41.14.6): the reduced WebP, and the PNG renders of the dialog
 * « Envoyer au groupe » and of the sheet of a point received, to compare with `06-groupe-A.png` and
 * `06-groupe-recu.png`. The photos are drawn by the test (no real photo, no EXIF, no position). Renders:
 * `./gradlew :app:testDebugUnitTest --tests '*GroupPhotoRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w411dp-h914dp-xxhdpi")
class GroupPhotoRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private fun photo(
        id: Long,
        bearing: Double?,
    ) = WaypointPhoto(
        id = id,
        waypointId = 7,
        order = id.toInt() - 1,
        galleryUri = "content://media/external/images/media/$id",
        galleryAccess = GalleryAccess.OWNED,
        widthPx = 4000,
        heightPx = 3000,
        bearingDeg = bearing,
        bearingQuality = bearing?.let { BearingQuality.AIMED },
        fovDeg = 66.0,
        takenAtMillis = 1_796_722_920_000L,
        source = PhotoSource.PHONE_CAMERA,
    )

    @Before
    fun setUp() {
        PhotoImages.testImages = { p -> landscape(p.id, 1600, 1200) }
    }

    @After
    fun tearDown() {
        PhotoImages.testImages = null
    }

    @Test
    fun `the photo for the group is a small WebP that keeps its bearing, field and time`() {
        val fit = assertNotNull(GroupPhotoImages.encode(landscape(1, 1600, 1200, noise = true), photo(1, 240.0)))
        assertTrue(fit.photo.image.size <= GroupPhotos.MAX_IMAGE_BYTES, "${fit.photo.image.size}")
        assertTrue(maxOf(fit.widthPx, fit.heightPx) in GroupPhotos.SIDES)
        assertEquals(4f / 3f, fit.widthPx.toFloat() / fit.heightPx, 0.02f)
        assertEquals("RIFF", String(fit.photo.image, 0, 4, Charsets.US_ASCII))
        assertEquals("WEBP", String(fit.photo.image, 8, 4, Charsets.US_ASCII))
        assertEquals(240.0, fit.photo.bearingDeg)
        assertEquals(66.0, fit.photo.fovDeg)
        assertEquals(1_796_722_920L, fit.photo.takenSec)
        // It goes in the point and comes back as an image of the same size.
        val back = GroupPhotos.unpack(GroupPhotos.pack(fit.photo))
        val decoded = assertNotNull(GroupPhotoImages.decode(back.image))
        assertEquals(fit.widthPx, decoded.width)
        assertEquals(fit.widthPx to fit.heightPx, GroupPhotoImages.size(back.image))
    }

    @Test
    fun `a small photo is not enlarged, bytes that are no image give nothing`() {
        val fit = assertNotNull(GroupPhotoImages.encode(landscape(2, 300, 200), photo(2, null)))
        assertEquals(300 to 200, fit.widthPx to fit.heightPx)
        assertNull(fit.photo.bearingDeg)
        assertNull(GroupPhotoImages.decode(byteArrayOf(1, 2, 3)))
        assertNull(GroupPhotoImages.size(byteArrayOf(1, 2, 3)))
    }

    @Test
    fun `over ten photos the send waits for the switch off, without a readable photo it stays off`() {
        val full = GroupPhotoChoice(listOf(photo(1, 240.0), photo(2, null)), full = true)
        assertTrue(full.on)
        assertTrue(full.blocked)
        full.on = false
        assertFalse(full.blocked)
        assertNull(full.chosen)
        val none = GroupPhotoChoice(emptyList(), full = false)
        assertFalse(none.on)
        assertNull(none.chosen)
        val some = GroupPhotoChoice(listOf(photo(1, 240.0), photo(2, null), photo(3, 10.0)), full = false)
        some.next()
        some.next()
        some.next()
        assertEquals(1L, some.chosen?.id)
    }

    /**
     * The section « Joindre une photo » in a card of the dialog's width and colour: the whole dialog does not settle
     * under Robolectric (its name field keeps laying the dialog window out), the emulator shows it whole.
     */
    @Test
    fun sendDialog() {
        val out = folder()
        val photos = listOf(photo(1, 240.0), photo(2, 344.0), photo(3, null))
        rule.setContent {
            Themed {
                Back {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.align(Alignment.Center).width(320.dp),
                    ) {
                        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                stringResource(R.string.group_send_title),
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            GroupPhotoSection(remember { GroupPhotoChoice(photos, full = false) })
                        }
                    }
                }
            }
        }
        // The thumbnail and the reduced photo are made off the main thread.
        repeat(SETTLE_STEPS) {
            Thread.sleep(STEP_MS)
            rule.waitForIdle()
        }
        save(out, "group-send")
    }

    @Test
    fun sendDialogFull() {
        val out = folder()
        rule.setContent {
            Themed {
                Back {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.align(Alignment.Center).width(320.dp),
                    ) {
                        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GroupPhotoSection(remember { GroupPhotoChoice(listOf(photo(1, 240.0)), full = true) })
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        save(out, "group-send-full")
    }

    @Test
    fun receivedSheet() {
        val out = folder()
        val image = assertNotNull(GroupPhotoImages.encode(landscape(4, 1600, 1200), photo(4, 70.0))).photo
        val point =
            GroupPoint(
                id = 1,
                author = 2,
                rev = 1,
                lat = 45.9,
                lon = 6.9,
                name = "Crevasse ouverte",
                createdSec = NOW_S - 1200,
                expiresSec = NOW_S + 6000,
                shape = Base64.getEncoder().encodeToString(GroupPhotos.pack(GroupPhoto(image.image, 70.0))),
            )
        val member = MemberView(2, "Pixel 8", 0, MemberStatus.DIRECT, false, NOW_S * 1000, null, emptyList())
        val ui = ShareUi(inGroup = true, selfId = 1, members = listOf(member), points = listOf(point))
        rule.setContent {
            Themed {
                Back {
                    GroupItemSheet(point, ui, NOW_S * 1000, GroupItemActions({}, { _, _ -> }, { _, _ -> }, {}, {}), {})
                }
            }
        }
        rule.waitForIdle()
        save(out, "group-received")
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

    /** A drawn landscape (sky, a peak, snow); with [noise], grain as fine as foliage, which weighs the most. */
    private fun landscape(
        id: Long,
        width: Int,
        height: Int,
        noise: Boolean = false,
    ): Bitmap {
        val w = width.toFloat()
        val h = height.toFloat()
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val sky =
            Paint().apply {
                shader = LinearGradient(0f, 0f, 0f, h, 0xFF3A74B8.toInt(), 0xFFA9CDEB.toInt(), Shader.TileMode.CLAMP)
            }
        canvas.drawRect(0f, 0f, w, h, sky)
        val peak =
            Path().apply {
                moveTo(w * (0.3f + id * 0.02f), h * 0.87f)
                lineTo(w * 0.5f, h * 0.2f)
                lineTo(w * 0.7f, h * 0.87f)
                close()
            }
        canvas.drawPath(peak, Paint().apply { color = 0xFF7B7F86.toInt() })
        canvas.drawRect(0f, h * 0.8f, w, h, Paint().apply { color = 0xFFF2F6FA.toInt() })
        if (noise) {
            val random = Random(id)
            val dot = Paint()
            repeat(width * height / 8) {
                dot.color = 0xFF000000.toInt() or random.nextInt(0x1000000)
                canvas.drawPoint(random.nextFloat() * w, random.nextFloat() * h, dot)
            }
        }
        return bitmap
    }

    private companion object {
        const val NOW_S = 1_796_722_920L
        const val SETTLE_STEPS = 20
        const val STEP_MS = 100L
    }
}

@Composable
private fun Themed(content: @Composable () -> Unit) {
    ToolMapTheme(darkTheme = false) {
        CompositionLocalProvider(LocalFormats provides Formats(), content = content)
    }
}

@Composable
private fun Back(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xFFE4EBCF))) { content() }
}
