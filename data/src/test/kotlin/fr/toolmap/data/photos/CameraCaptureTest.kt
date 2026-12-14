package fr.toolmap.data.photos

import android.provider.MediaStore
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The album entry the phone's camera writes into: created, confirmed, deleted (§ 5 and § 13). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CameraCaptureTest {
    private val context = RuntimeEnvironment.getApplication()
    private val resolver = shadowOf(context.contentResolver)

    private fun capture(length: Long) =
        CameraCapture(context, now = {
            1_796_722_920_000L
        }, lengthOf = { _, _ -> length })

    @Test
    fun `entry is created pending in the album`() {
        val uri = capture(0).createEntry()
        assertNotNull(uri)
        val values = resolver.insertStatements.single().contentValues
        assertEquals("DCIM/ToolMap/", values.getAsString(MediaStore.MediaColumns.RELATIVE_PATH))
        assertEquals(1, values.getAsInteger(MediaStore.MediaColumns.IS_PENDING))
        assertEquals("image/jpeg", values.getAsString(MediaStore.MediaColumns.MIME_TYPE))
        assertTrue(
            values.getAsString(
                MediaStore.MediaColumns.DISPLAY_NAME,
            ).matches(Regex("ToolMap_[0-9]+_[0-9]+\\.jpg")),
        )
    }

    @Test
    fun `photo written is published`() {
        val capture = capture(3_000_000)
        val uri = capture.createEntry()!!
        assertTrue(capture.confirm(uri))
        val update = resolver.updateStatements.single()
        assertEquals(uri, update.uri)
        assertEquals(0, update.contentValues.getAsInteger(MediaStore.MediaColumns.IS_PENDING))
        assertTrue(resolver.deletedUris.isEmpty())
    }

    @Test
    fun `empty entry is deleted`() {
        val capture = capture(0)
        val uri = capture.createEntry()!!
        assertFalse(capture.confirm(uri))
        assertEquals(listOf(uri), resolver.deletedUris)
        assertTrue(resolver.updateStatements.isEmpty())
    }

    @Test
    fun `cancelled entry is deleted`() {
        val capture = capture(0)
        val uri = capture.createEntry()!!
        capture.discard(uri)
        assertEquals(listOf(uri), resolver.deletedUris)
    }

    @Test
    fun `empty camera file is not published`() {
        val capture = capture(0)
        val file = capture.newCacheFile()!!
        file.writeBytes(ByteArray(0))
        assertNull(capture.publish(file))
        assertFalse(file.exists())
        assertTrue(resolver.insertStatements.isEmpty())
    }
}
