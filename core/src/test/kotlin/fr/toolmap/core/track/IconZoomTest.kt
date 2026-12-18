package fr.toolmap.core.track

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IconZoomTest {
    @Test
    fun `the waypoint wins, then its folder, then the parents, else never`() {
        assertEquals(12, IconZoom.resolve(12, listOf(14, 16)))
        assertEquals(IconZoom.NEVER, IconZoom.resolve(IconZoom.NEVER, listOf(14)))
        assertEquals(14, IconZoom.resolve(null, listOf(14, 16)))
        assertEquals(16, IconZoom.resolve(null, listOf(null, 16)))
        assertEquals(IconZoom.NEVER, IconZoom.resolve(null, listOf(null, IconZoom.NEVER, 16)))
        assertEquals(IconZoom.NEVER, IconZoom.resolve(null, listOf(null, null)))
        assertEquals(IconZoom.NEVER, IconZoom.resolve(null, emptyList()))
    }

    @Test
    fun `full size at and above the zoom, halved every two levels below, never under the floor`() {
        assertEquals(1.0, IconZoom.factor(15.0, 15))
        assertEquals(1.0, IconZoom.factor(18.5, 15))
        assertEquals(0.5, IconZoom.factor(13.0, 15), 1e-12)
        assertEquals(0.25.coerceAtLeast(IconZoom.MIN_FACTOR), IconZoom.factor(11.0, 15), 1e-12)
        assertEquals(IconZoom.MIN_FACTOR, IconZoom.factor(0.0, 15))
        val between = IconZoom.factor(14.0, 15)
        assertTrue(between < 1.0 && between > 0.5)
    }

    @Test
    fun `never shrinks at any zoom`() {
        for (z in IconZoom.MAP_ZOOMS) assertEquals(1.0, IconZoom.factor(z.toDouble(), IconZoom.NEVER))
    }

    @Test
    fun `a value from a file is kept only when the app offers it`() {
        assertEquals(12, IconZoom.sanitize(12))
        assertEquals(IconZoom.NEVER, IconZoom.sanitize(IconZoom.NEVER))
        assertNull(IconZoom.sanitize(null))
        assertNull(IconZoom.sanitize(-3))
        assertNull(IconZoom.sanitize(40))
    }

    @Test
    fun `the map points carry the setting`() {
        val text =
            TrackGeoJson.points(
                listOf(PointFeature(1, "a", 45.0, 6.0, fullSizeZoom = 14), PointFeature(2, "b", 45.0, 6.0)),
            )
        val features = Json.parseToJsonElement(text).jsonObject["features"]!!.jsonArray
        val fz = features.map { it.jsonObject["properties"]!!.jsonObject["fz"]!!.jsonPrimitive.int }
        assertEquals(listOf(14, IconZoom.NEVER), fz)
    }
}
