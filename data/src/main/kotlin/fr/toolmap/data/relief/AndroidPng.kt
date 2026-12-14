package fr.toolmap.data.relief

import android.graphics.Bitmap
import fr.toolmap.core.compute.Compute
import java.io.ByteArrayOutputStream

/** A tile drawn here, shown and never stored: written fast by the native engine, else by Android (ADR-119). */
object AndroidPng {
    fun encode(
        pixels: IntArray,
        size: Int,
    ): ByteArray? =
        Compute.fastPng(pixels, size, size) ?: run {
            val bitmap = Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
            try {
                ByteArrayOutputStream(BUFFER).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, QUALITY, out)
                    out.toByteArray()
                }
            } finally {
                bitmap.recycle()
            }
        }

    private const val BUFFER = 64 * 1024
    private const val QUALITY = 100
}
