package fr.toolmap.core.relief

/**
 * A synthetic relief for the tests: [elevation] of the offset in metres (east, north) from ([lat], [lon]), in the
 * same local projection as the relief computations, so the tests check the algorithms rather than the geodesy.
 * [missing] says which tiles are not available; [reads] counts the tiles asked.
 */
class SyntheticRelief(
    private val lat: Double,
    private val lon: Double,
    private val missing: (z: Int, x: Int, y: Int) -> Boolean = { _, _, _ -> false },
    private val elevation: (eastM: Double, northM: Double) -> Double,
) : ReliefSampler {
    val reads = HashMap<Triple<Int, Int, Int>, Int>()

    override fun tile(
        z: Int,
        x: Int,
        y: Int,
    ): FloatArray? {
        reads.merge(Triple(z, x, y), 1, Int::plus)
        if (missing(z, x, y)) return null
        val size = ReliefSampler.TILE_SIZE
        val x0 = ReliefMath.pixelX(lon, z)
        val y0 = ReliefMath.pixelY(lat, z)
        val m = ReliefMath.metresPerPixel(lat, z)
        return FloatArray(size * size) { i ->
            val gx = x.toLong() * size + i % size
            val gy = y.toLong() * size + i / size
            elevation((gx + 0.5 - x0) * m, -(gy + 0.5 - y0) * m).toFloat()
        }
    }

    /** The tile of [z] holding the point at the offset (east, north). */
    fun tileOf(
        z: Int,
        eastM: Double,
        northM: Double,
    ): Pair<Int, Int> {
        val m = ReliefMath.metresPerPixel(lat, z)
        val gx = ReliefMath.pixelX(lon, z) + eastM / m
        val gy = ReliefMath.pixelY(lat, z) - northM / m
        return (gx / ReliefSampler.TILE_SIZE).toInt() to (gy / ReliefSampler.TILE_SIZE).toInt()
    }
}
