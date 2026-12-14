package fr.toolmap.core.terrain

import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TerrainMaskTest {
    @Test
    fun `the queries of elevation bands keep the form they had before slopes`() {
        assertEquals("alt=1500,", TerrainMask(1500, null).query())
        assertEquals("alt=,1200&whole=8,16", TerrainMask(null, 1200, 8..16).query())
        assertEquals(TerrainMask(1500, null), TerrainMask.parse("alt=1500,"))
        assertEquals(TerrainMask(null, 1200, 8..16), TerrainMask.parse("alt=,1200&whole=8,16"))
    }

    @Test
    fun `slopes and aspects travel in the tile URL query and back`() {
        assertEquals("slope=35,", TerrainMask(null, null, minSlope = 35).query())
        assertEquals("slope=,45", TerrainMask(null, null, maxSlope = 45).query())
        assertEquals("asp=87", TerrainMask(null, null, aspects = 0x87).query())
        assertEquals(
            "alt=1500,&slope=30,45&asp=1&whole=8,16",
            TerrainMask(1500, null, 8..16, 30, 45, TerrainMask.N).query(),
        )
        val masks =
            listOf(
                TerrainMask(1500, null),
                TerrainMask(null, null, minSlope = 35),
                TerrainMask(null, null, maxSlope = 60),
                TerrainMask(null, null, aspects = 0x87),
                TerrainMask(-50, 2000, 8..16, 0, 45, 0xF0),
                TerrainMask(null, null, 14..30, 30, null, TerrainMask.NW or TerrainMask.N or TerrainMask.NE),
            )
        for (mask in masks) assertEquals(mask, TerrainMask.parse(mask.query()))
        assertEquals(TerrainMask(null, null, aspects = 0xAB), TerrainMask.parse("asp=AB"))
    }

    @Test
    fun `a query without conditions or with a malformed one is a plain tile`() {
        val malformed =
            listOf(
                null,
                "",
                "apikey=abc",
                "alt=abc,",
                "alt=1500",
                "alt=1500,&whole=8",
                "slope=35",
                "slope=a,",
                "slope=61,",
                "slope=-1,",
                "slope=,35,40",
                "asp=",
                "asp=1ff",
                "asp=zz",
                "alt=1500,&slope=x,",
                "slope=35,&asp=g",
            )
        for (query in malformed) assertNull(TerrainMask.parse(query), "query $query")
    }

    @Test
    fun `a lower slope of 0 degrees and all eight aspects are no condition`() {
        assertFalse(TerrainMask(null, null, minSlope = 0).hasConditions)
        assertFalse(TerrainMask(null, null, aspects = TerrainMask.ALL_ASPECTS).hasConditions)
        assertTrue(TerrainMask(null, null, minSlope = 0).isWholeAt(12))
        assertTrue(TerrainMask(null, null, minSlope = 1).hasSlope)
        assertTrue(TerrainMask(null, null, maxSlope = 0).hasSlope)
        assertTrue(TerrainMask(null, null, aspects = TerrainMask.S).hasAspects)
    }

    @Test
    fun `tiles of the whole zooms are drawn whole`() {
        val mask = TerrainMask(null, null, 8..16, minSlope = 30)
        assertTrue(mask.isWholeAt(8))
        assertTrue(mask.isWholeAt(16))
        assertFalse(mask.isWholeAt(7))
        assertFalse(TerrainMask(null, null, aspects = TerrainMask.N).isWholeAt(12))
        assertTrue(TerrainMask(null, null).isWholeAt(12))
    }

    private fun tanOf(degrees: Double): Float = tan(Math.toRadians(degrees)).toFloat()

    @Test
    fun `coverage of a tile from its slope tangents`() {
        val steep = TerrainMask(null, null, minSlope = 30)
        assertEquals(TerrainMask.Coverage.NONE, steep.coverage(0f, 0f, tanOf(10.0), tanOf(29.0)))
        assertEquals(TerrainMask.Coverage.ALL, steep.coverage(0f, 0f, tanOf(31.0), tanOf(55.0)))
        assertEquals(TerrainMask.Coverage.PART, steep.coverage(0f, 0f, tanOf(20.0), tanOf(40.0)))
        // On the ramp: neither cleared nor whole.
        assertEquals(TerrainMask.Coverage.PART, steep.coverage(0f, 0f, tanOf(30.0), tanOf(30.0)))
        // Tangents not read: the pixels decide.
        assertEquals(TerrainMask.Coverage.PART, steep.coverage(0f, 0f))
        val gentle = TerrainMask(null, null, maxSlope = 25)
        assertEquals(TerrainMask.Coverage.NONE, gentle.coverage(0f, 0f, tanOf(26.0), tanOf(50.0)))
        assertEquals(TerrainMask.Coverage.ALL, gentle.coverage(0f, 0f, 0f, tanOf(24.0)))
    }

    @Test
    fun `one cleared condition clears the tile, aspects never keep it whole`() {
        val both = TerrainMask(1500, null, minSlope = 30)
        assertEquals(TerrainMask.Coverage.NONE, both.coverage(200f, 1400f, tanOf(35.0), tanOf(40.0)))
        assertEquals(TerrainMask.Coverage.NONE, both.coverage(1600f, 2000f, tanOf(5.0), tanOf(20.0)))
        assertEquals(TerrainMask.Coverage.ALL, both.coverage(1600f, 2000f, tanOf(35.0), tanOf(40.0)))
        val north = TerrainMask(1500, null, aspects = TerrainMask.N)
        assertEquals(TerrainMask.Coverage.PART, north.coverage(1600f, 2000f))
        assertEquals(TerrainMask.Coverage.NONE, north.coverage(200f, 1400f))
    }

    @Test
    fun `coverage of a tile from its lowest and highest elevations`() {
        val above = TerrainMask(1500, null)
        assertEquals(TerrainMask.Coverage.NONE, above.coverage(200f, 1499f))
        assertEquals(TerrainMask.Coverage.ALL, above.coverage(1500f, 2800f))
        assertEquals(TerrainMask.Coverage.PART, above.coverage(1200f, 1800f))
        val band = TerrainMask(1000, 2000)
        assertEquals(TerrainMask.Coverage.NONE, band.coverage(2100f, 3000f))
        assertEquals(TerrainMask.Coverage.ALL, band.coverage(1100f, 1900f))
        assertEquals(TerrainMask.Coverage.PART, band.coverage(1900f, 2100f))
    }

    @Test
    fun `the snow line and the opacities of the bulletin travel in the query`() {
        val snow = TerrainMask(1550, null, snow = true)
        assertEquals("alt=1550,&snow=1", snow.query())
        assertEquals(snow, TerrainMask.parse(snow.query()))
        val bop = TerrainMask(null, null, bop = BulletinOpacity(75, 55, 30))
        assertEquals("bop=75,55,30", bop.query())
        assertEquals(bop, TerrainMask.parse("bop=75,55,30&bra=20261208"))
        // The snow line may go below the fallback: a tile is never cleared nor kept whole by its elevations alone.
        assertEquals(TerrainMask.Coverage.PART, snow.coverage(200f, 1400f))
        assertNull(TerrainMask.parse("snow=2"))
        assertNull(TerrainMask.parse("bop=75,55"))
        assertNull(TerrainMask.parse("bop=75,155,30"))
    }
}
