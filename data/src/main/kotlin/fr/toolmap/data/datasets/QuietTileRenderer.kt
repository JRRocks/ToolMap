package fr.toolmap.data.datasets

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import fr.toolmap.core.datalayer.DataGrid
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.datalayer.QuietParams
import fr.toolmap.core.quiet.QuietLook
import fr.toolmap.core.quiet.QuietZone
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.tan

/**
 * Draws the tiles of « Zones de quiétude de la faune » (P41.13.2, spec § 5.2; aperçu 07-quietude-carte-A): in force
 * in the month shown, light green with dots and a solid outline; out of their period, a grey dashed outline; the
 * regulated areas, violet hatches and outline, always. The patterns are anchored on the world, not on the tile, so
 * that they join from one tile to the next (like the sketch fills, ADR-114). `null` when nothing is in the tile.
 */
class QuietTileRenderer(
    private val zones: QuietZones,
    private val currentMonth: () -> Int = { LocalDate.now().monthValue },
) : DataTileRenderer {
    override fun render(
        set: DataSet,
        z: Int,
        x: Int,
        y: Int,
        params: DataParams,
    ): ByteArray? {
        val box = DataGrid.boxOfTile(z, x, y).grown(MARGIN_PX.toDouble() / SIZE)
        val month = QuietParams.month(params) ?: currentMonth()
        val practices = QuietParams.practices(params).mapNotNull { it.toIntOrNull() }.toSet()
        val drawn =
            zones
                .zonesIn(box)
                .map { it to QuietLook.of(it, month, practices) }
                .filter { it.second != QuietLook.HIDDEN }
                .sortedBy { it.second.order }
        if (drawn.isEmpty()) return null
        val bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val origin = WorldOrigin(z, x, y)
        for ((zone, look) in drawn) draw(canvas, path(zone, origin), look, origin)
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, out)
        bitmap.recycle()
        return out.toByteArray()
    }

    private val QuietLook.order: Int
        get() =
            when (this) {
                QuietLook.OTHER_SEASON -> 0
                QuietLook.ACTIVE -> 1
                QuietLook.RULE -> 2
                QuietLook.HIDDEN -> 3
            }

    private fun draw(
        canvas: Canvas,
        path: Path,
        look: QuietLook,
        origin: WorldOrigin,
    ) {
        when (look) {
            QuietLook.ACTIVE -> {
                canvas.drawPath(path, fill)
                canvas.save()
                canvas.clipPath(path)
                dots(canvas, origin)
                canvas.restore()
                canvas.drawPath(path, activeLine)
            }

            QuietLook.OTHER_SEASON -> {
                canvas.drawPath(path, otherLine)
            }

            QuietLook.RULE -> {
                canvas.save()
                canvas.clipPath(path)
                hatches(canvas, origin)
                canvas.restore()
                canvas.drawPath(path, ruleLine)
            }

            QuietLook.HIDDEN -> {
                Unit
            }
        }
    }

    /** Dots on a square grid of the world. */
    private fun dots(
        canvas: Canvas,
        origin: WorldOrigin,
    ) {
        val startX = DOT_GAP - Math.floorMod(origin.worldX, DOT_GAP.toLong()).toFloat()
        val startY = DOT_GAP - Math.floorMod(origin.worldY, DOT_GAP.toLong()).toFloat()
        var py = startY - DOT_GAP
        while (py < SIZE + DOT_GAP) {
            var px = startX - DOT_GAP
            while (px < SIZE + DOT_GAP) {
                canvas.drawCircle(px, py, DOT_RADIUS, dot)
                px += DOT_GAP
            }
            py += DOT_GAP
        }
    }

    /** Lines going up to the right, `x + y` a multiple of the gap in world pixels. */
    private fun hatches(
        canvas: Canvas,
        origin: WorldOrigin,
    ) {
        val phase = Math.floorMod(origin.worldX + origin.worldY, HATCH_GAP.toLong()).toFloat()
        var k = -phase
        while (k < 2 * SIZE + HATCH_GAP) {
            // The line x + y = k in tile pixels, from the left edge to the top edge.
            canvas.drawLine(-HATCH_GAP, k + HATCH_GAP, k + HATCH_GAP, -HATCH_GAP, hatch)
            k += HATCH_GAP
        }
    }

    private fun path(
        zone: QuietZone,
        origin: WorldOrigin,
    ): Path {
        val path = Path()
        path.fillType = Path.FillType.EVEN_ODD
        for (polygon in zone.shape.polygons) {
            for (ring in polygon.rings) {
                if (ring.size < 3) continue
                for (i in 0 until ring.size) {
                    val px = origin.x(ring.lon(i))
                    val py = origin.y(ring.lat(i))
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
            }
        }
        return path
    }

    /** The world pixel of the top-left corner of tile [x], [y] at zoom [z], and the projection into the tile. */
    private class WorldOrigin(
        z: Int,
        x: Int,
        y: Int,
    ) {
        private val worldSize = SIZE.toDouble() * (1L shl z)
        val worldX = x.toLong() * SIZE
        val worldY = y.toLong() * SIZE

        fun x(lon: Double): Float = ((lon + HALF_TURN) / FULL_TURN * worldSize - worldX).toFloat()

        fun y(lat: Double): Float {
            val rad = lat.coerceIn(-MAX_LAT, MAX_LAT) * PI / HALF_TURN
            val merc = ln(tan(PI / 4 + rad / 2))
            return ((1 - merc / PI) / 2 * worldSize - worldY).toFloat()
        }
    }

    private val fill = paint(FILL, Paint.Style.FILL)
    private val dot = paint(GREEN_DARK, Paint.Style.FILL)
    private val activeLine = paint(GREEN_DARK, Paint.Style.STROKE).apply { strokeWidth = LINE }
    private val otherLine =
        paint(GREY, Paint.Style.STROKE).apply {
            strokeWidth = LINE
            pathEffect = DashPathEffect(floatArrayOf(DASH, GAP), 0f)
        }
    private val ruleLine = paint(VIOLET, Paint.Style.STROKE).apply { strokeWidth = LINE }
    private val hatch = paint(VIOLET, Paint.Style.STROKE).apply { strokeWidth = HATCH_WIDTH }

    private fun paint(
        color: Int,
        style: Paint.Style,
    ) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        this.style = style
        strokeJoin = Paint.Join.ROUND
    }

    private fun LonLatBox.grown(fraction: Double): LonLatBox {
        val dx = (east - west) * fraction
        val dy = (north - south) * fraction
        return LonLatBox(west - dx, south - dy, east + dx, north + dy)
    }

    companion object {
        const val SIZE = 256
        private const val MARGIN_PX = 4
        private const val PNG_QUALITY = 100
        private const val LINE = 3f
        private const val DASH = 10f
        private const val GAP = 7f
        private const val DOT_GAP = 12f
        private const val DOT_RADIUS = 2f
        private const val HATCH_GAP = 14f
        private const val HATCH_WIDTH = 2.5f
        private const val HALF_TURN = 180.0
        private const val FULL_TURN = 360.0
        private const val MAX_LAT = 85.05112878

        // The colours of the legend (LegendSwatch) and of the aperçus: #43A047 light, #2E7D32, #6B7478, #8E24AA.
        private const val FILL = 0x2943A047
        private const val GREEN_DARK = 0xFF2E7D32.toInt()
        private const val GREY = 0xFF6B7478.toInt()
        private const val VIOLET = 0xFF8E24AA.toInt()
    }
}
