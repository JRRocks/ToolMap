package fr.toolmap.core.relief

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToInt

/**
 * The horizon of a point as kept with an outing (spec relief-soleil-vue § 11.1): the angle of each ray in hundredths of
 * a degree and the state of each ray (complete, or read up to where), less than 3 KB for 720 rays. It does not depend on
 * the date: the turnaround alert recomputes only the course of the sun, without elevations nor network. The distances
 * and elevations of the crests are not kept (NaN once decoded): the sun times do not read them.
 */
object HorizonCodec {
    private const val MAGIC: Short = 0x484F // "HO"
    private const val VERSION: Byte = 1
    private const val CENTI = 100.0
    private const val READ_UNIT_M = 10.0
    private const val MAX_READ = 0xFFFF

    /** The bytes of [horizon]. */
    fun encode(horizon: Horizon): ByteArray {
        val rays = horizon.rays
        val incomplete = (0 until rays).filter { !horizon.complete[it] }
        val size = HEADER + rays * 2 + (rays + 7) / 8 + 2 + incomplete.size * 4
        val out = ByteBuffer.allocate(size).order(ByteOrder.BIG_ENDIAN)
        out.putShort(MAGIC).put(VERSION)
        out.putShort(rays.toShort())
        out.putFloat(horizon.stepDeg.toFloat())
        out.putFloat(horizon.groundM.toFloat())
        out.putFloat(horizon.eyeAltitudeM.toFloat())
        out.putFloat(horizon.maxDistanceM.toFloat())
        for (a in horizon.anglesDeg) out.putShort((a * CENTI).roundToInt().coerceIn(-9_000, 9_000).toShort())
        val bits = ByteArray((rays + 7) / 8)
        for (r in 0 until rays) if (horizon.complete[r]) bits[r / 8] = (bits[r / 8].toInt() or (1 shl (r % 8))).toByte()
        out.put(bits)
        out.putShort(incomplete.size.toShort())
        for (r in incomplete) {
            out.putShort(r.toShort())
            out.putShort((horizon.readToM[r] / READ_UNIT_M).toInt().coerceIn(0, MAX_READ).toShort())
        }
        return out.array()
    }

    /**
     * The horizon of [bytes]; `null` for bytes this version did not write (an outing written by a newer version, or
     * damaged): the caller computes the horizon again from the elevations.
     */
    fun decode(bytes: ByteArray): Horizon? {
        if (bytes.size < HEADER) return null
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        if (buffer.short != MAGIC || buffer.get() != VERSION) return null
        val rays = buffer.short.toInt() and 0xFFFF
        if (rays == 0 || bytes.size < HEADER + rays * 2 + (rays + 7) / 8 + 2) return null
        val step = buffer.float.toDouble()
        val ground = buffer.float.toDouble()
        val eye = buffer.float.toDouble()
        val max = buffer.float.toDouble()
        val angles = DoubleArray(rays) { buffer.short / CENTI }
        val bits = ByteArray((rays + 7) / 8).also(buffer::get)
        val complete = BooleanArray(rays) { (bits[it / 8].toInt() shr (it % 8)) and 1 == 1 }
        val readTo = DoubleArray(rays) { max }
        val incomplete = buffer.short.toInt() and 0xFFFF
        if (buffer.remaining() < incomplete * 4) return null
        repeat(incomplete) {
            val r = buffer.short.toInt() and 0xFFFF
            val d = (buffer.short.toInt() and 0xFFFF) * READ_UNIT_M
            if (r >= rays) return null
            readTo[r] = d
        }
        val unknown = DoubleArray(rays) { Double.NaN }
        return Horizon(step, angles, unknown, unknown.copyOf(), complete, readTo, ground, eye, max)
    }

    /** Magic, version, ray count, step, ground, eye, reach. */
    private const val HEADER = 2 + 1 + 2 + 4 * 4
}
