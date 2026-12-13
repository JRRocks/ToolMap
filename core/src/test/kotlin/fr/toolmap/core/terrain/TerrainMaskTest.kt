package fr.toolmap.core.terrain

import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.LayerElevation
import fr.toolmap.core.layers.RangeLogic
import kotlinx.serialization.json.Json
import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TerrainMaskTest {
    @Test
    fun `slope and aspect conditions travel in the tile URL query and back`() {
        val masks =
            listOf(
                TerrainMask(null, null, minSlope = 35),
                TerrainMask(null, null, maxSlope = 45),
                TerrainMask(null, null, aspects = Aspect.N or Aspect.NE or Aspect.E or Aspect.NW),
                TerrainMask(1500, null, 8..16, minSlope = 30, maxSlope = 60, aspects = Aspect.ALL),
                TerrainMask(-50, 2000, minSlope = 0),
            )
        for (mask in masks) assertEquals(mask, TerrainMask.parse(mask.query()))
        assertEquals("slope=35,", TerrainMask(null, null, minSlope = 35).query())
        assertEquals("slope=,45", TerrainMask(null, null, maxSlope = 45).query())
        assertEquals("asp=87", TerrainMask(null, null, aspects = 0x87).query())
        assertEquals("alt=1500,&slope=30,60&asp=ff&whole=8,16", masks[3].query())
    }

    @Test
    fun `a band of elevation alone keeps the query it always had`() {
        assertEquals("alt=1500,", TerrainMask(1500, null).query())
        assertEquals("alt=,1200&whole=8,16", TerrainMask(null, 1200, 8..16).query())
        assertEquals("alt=,", TerrainMask(null, null).query())
    }

    @Test
    fun `broken slope or aspect conditions are a plain tile`() {
        assertNull(TerrainMask.parse("slope=35"))
        assertNull(TerrainMask.parse("slope=a,"))
        assertNull(TerrainMask.parse("slope=61,"))
        assertNull(TerrainMask.parse("slope=,-1"))
        assertNull(TerrainMask.parse("asp=0"))
        assertNull(TerrainMask.parse("asp=100"))
        assertNull(TerrainMask.parse("asp=zz"))
        assertNull(TerrainMask.parse("alt=1500,&asp=zz"))
        assertNull(TerrainMask.parse("slope=30,&whole=8,9,10"))
        assertNull(TerrainMask.parse("whole=8,16"))
    }

    @Test
    fun `a slope or an aspect condition is never drawn whole outside the whole zooms`() {
        assertFalse(TerrainMask(null, null, minSlope = 30).isWholeAt(14))
        assertFalse(TerrainMask(null, null, aspects = Aspect.N).isWholeAt(14))
        assertTrue(TerrainMask(null, null, 10..12, aspects = Aspect.N).isWholeAt(11))
    }

    @Test
    fun `thresholds are slope tangents with a one-degree ramp`() {
        val t = TerrainMask(null, null, minSlope = 30, maxSlope = 45, aspects = Aspect.N).thresholds()
        assertEquals(tan(Math.toRadians(30.0)).toFloat(), t.minTan)
        assertEquals((tan(Math.toRadians(30.5)) - tan(Math.toRadians(29.5))).toFloat(), t.minWidth)
        assertEquals(tan(Math.toRadians(45.0)).toFloat(), t.maxTan)
        assertEquals(Aspect.N, t.aspects)
        assertEquals(tan(Math.toRadians(22.5)).toFloat(), TerrainThresholds.TAN_SECTOR)
        val none = TerrainMask(1500, null).thresholds()
        assertTrue(none.minTan.isNaN() && none.maxTan.isNaN())
    }

    @Test
    fun `gradient coverage tells only what interpolated pixels cannot change`() {
        val above30 = TerrainMask(null, null, minSlope = 30)
        val t30 = above30.thresholds()
        assertEquals(TerrainMask.Coverage.NONE, above30.gradientCoverage(0.3f, t30))
        assertEquals(TerrainMask.Coverage.PART, above30.gradientCoverage(2f, t30))
        val below45 = TerrainMask(null, null, maxSlope = 45)
        val t45 = below45.thresholds()
        assertEquals(TerrainMask.Coverage.ALL, below45.gradientCoverage(0.5f, t45))
        assertEquals(TerrainMask.Coverage.PART, below45.gradientCoverage(1.5f, t45))
        val north = TerrainMask(null, null, aspects = Aspect.N)
        assertEquals(TerrainMask.Coverage.PART, north.gradientCoverage(0.5f, north.thresholds()))
        val band = TerrainMask(1500, null)
        assertEquals(TerrainMask.Coverage.ALL, band.gradientCoverage(9f, band.thresholds()))
    }

    @Test
    fun `coverages combine with « ET »`() {
        val (none, part, all) = Triple(TerrainMask.Coverage.NONE, TerrainMask.Coverage.PART, TerrainMask.Coverage.ALL)
        assertEquals(none, all.and(none))
        assertEquals(none, part.and(none))
        assertEquals(part, all.and(part))
        assertEquals(all, all.and(all))
    }

    @Test
    fun `a layer's slope and aspects become its mask`() {
        val layer = LayerConfig("a", "ign-pentes", displayMinSlope = 30, displayAspects = Aspect.N or Aspect.NE)
        assertEquals(TerrainMask(null, null, minSlope = 30, aspects = 3), LayerElevation.maskOf(layer))
        val zero = LayerConfig("b", "osm", displayMinSlope = 0)
        assertNull(LayerElevation.maskOf(zero))
        val or =
            LayerConfig(
                "c",
                "osm",
                displayMinZoom = 8,
                displayMaxZoom = 12,
                displayMaxSlope = 45,
                rangeLogic = RangeLogic.OR,
            )
        assertEquals(TerrainMask(null, null, 8..12, maxSlope = 45), LayerElevation.maskOf(or))
        assertFalse(LayerElevation.limitsZoom(or))
    }

    @Test
    fun `a layer saved before slopes and aspects reads as before`() {
        val old =
            """{"id":"x","sourceId":"OSMSNOWM","opacity":0.8,"displayMinElevation":1550,"rangeLogic":"AND"}"""
        val layer = Json.decodeFromString(LayerConfig.serializer(), old)
        assertNull(layer.displayMinSlope)
        assertNull(layer.displayMaxSlope)
        assertEquals(0, layer.displayAspects)
        assertFalse(layer.hasSlopeConditions)
        assertEquals(TerrainMask(1550, null), LayerElevation.maskOf(layer))
        assertEquals("alt=1550,", LayerElevation.maskOf(layer)?.query())
    }
}
