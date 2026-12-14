package fr.toolmap.map

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PhotoConeLayersTest {
    private fun cone(
        bearing: Double,
        far: Boolean,
        dark: Boolean,
    ) = PhotoCone(
        waypointLat = 45.87861,
        waypointLon = 6.88750,
        originLat = if (far) 45.8770 else 45.87861,
        originLon = 6.88750,
        bearingDeg = bearing,
        fovDeg = 67.0,
        colorArgb = 0xFFE53935.toInt(),
        originShown = far,
        dark = dark,
    )

    @Test
    fun `cones carry their angle, bearing, colour and shade`() {
        val json =
            PhotoConeLayers.geoJson(
                listOf(cone(240.0, far = false, dark = true), cone(344.0, far = true, dark = false)),
            )
        assertTrue(json.contains(""""angle":"60","bearing":240.0000000,"color":"#E53935","dark":true"""))
        assertTrue(json.contains(""""bearing":344.0000000,"color":"#E53935","dark":false"""))
        // One dashed line and one pastille, for the photo taken more than 30 m away only.
        assertEquals(1, Regex(""""kind":"line"""").findAll(json).count())
        assertEquals(1, Regex(""""kind":"origin"""").findAll(json).count())
    }

    @Test
    fun `nearest prepared angle`() {
        assertEquals(40, PhotoConeLayers.nearestAngle(30.0))
        assertEquals(60, PhotoConeLayers.nearestAngle(53.0))
        assertEquals(80, PhotoConeLayers.nearestAngle(100.0))
    }

    @Test
    fun `no cone, no feature`() {
        assertFalse(PhotoConeLayers.geoJson(emptyList()).contains("Feature\""))
    }
}
