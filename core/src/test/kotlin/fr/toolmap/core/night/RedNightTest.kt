package fr.toolmap.core.night

import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.layers.StackToStyle
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.settings.AppSettingsCodec
import fr.toolmap.core.settings.MapDisplaySettings
import fr.toolmap.core.settings.NightKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RedNightTest {
    @Test
    fun `white becomes pure red, black stays black, the alpha is kept and no green nor blue is left`() {
        assertEquals(0xFFFF0000.toInt(), RedNight.apply(0xFFFFFFFF.toInt()))
        assertEquals(0xFF000000.toInt(), RedNight.apply(0xFF000000.toInt()))
        assertEquals(0x80FF0000.toInt(), RedNight.apply(0x80FFFFFF.toInt()))
        for (c in listOf(0xFF00FF00, 0xFF0000FF, 0xFF5CC9C2, 0xFF1E88E5, 0xFFE53935)) {
            assertEquals(0, RedNight.apply(c.toInt()) and 0xFFFF)
        }
        // Pure green keeps its luminance on red: 0.7152 × 255.
        assertEquals(182, (RedNight.apply(0xFF00FF00.toInt()) shr 16) and 0xFF)
    }

    @Test
    fun `the matrix holds the weights of a zero saturation on the red row only`() {
        val m = RedNight.MATRIX
        assertEquals(20, m.size)
        assertEquals(1f, m[0] + m[1] + m[2], 1e-4f)
        assertTrue((5 until 15).all { m[it] == 0f })
        assertEquals(1f, m[18])
    }

    @Test
    fun `the window keeps the phone's brightness unless one is chosen`() {
        assertEquals(RedNight.PHONE_BRIGHTNESS, RedNight.windowBrightness(null))
        assertEquals(0f, RedNight.windowBrightness(0))
        assertEquals(0.35f, RedNight.windowBrightness(35), 1e-6f)
        assertEquals(1f, RedNight.windowBrightness(140))
    }

    @Test
    fun `an old settings file reads with the red by default and the phone's brightness`() {
        val old = """{"maps":{"nightMode":true,"nightPercent":40}}"""
        val maps = AppSettingsCodec.decodeOrDefault(old).maps
        assertEquals(NightKind.RED, maps.nightKind)
        assertNull(maps.redBrightness)
        assertTrue(maps.redNight)
        assertEquals(0f, maps.darkening)
        val s = AppSettings(maps = MapDisplaySettings(nightKind = NightKind.DARK_MAP, redBrightness = 20))
        assertEquals(s, AppSettingsCodec.decodeOrDefault(AppSettingsCodec.encode(s)))
    }

    @Test
    fun `in red every map gets its brightness range turned over, whatever the darkening percent`() {
        val stack = LayerStack().add("osm").add("otm")
        for (percent in listOf(20, 60, 90)) {
            val maps = MapDisplaySettings(nightMode = true, nightKind = NightKind.RED, nightPercent = percent)
            val applied =
                StackToStyle.desired(stack, darkening = maps.darkening, negative = maps.redNight) { true }
            assertEquals(2, applied.size)
            applied.forEach {
                assertEquals(1f, it.props.brightnessMin)
                assertEquals(0f, it.props.brightnessMax)
            }
        }
    }

    @Test
    fun `outside the red the darkening of the dark map is unchanged`() {
        val stack = LayerStack().add("osm")
        val dark = MapDisplaySettings(nightMode = true, nightKind = NightKind.DARK_MAP)
        assertFalse(dark.redNight)
        val props = StackToStyle.desired(stack, darkening = dark.darkening, negative = dark.redNight) { true }
        assertEquals(0f, props.single().props.brightnessMin)
        assertEquals(0.4f, props.single().props.brightnessMax, 1e-6f)
        assertFalse(MapDisplaySettings(nightMode = false).redNight)
    }

    @Test
    fun `an inverted map comes back to its positive in red`() {
        val stack = LayerStack().add("osm").setInverted("l1", true)
        val props = StackToStyle.desired(stack, negative = true) { true }.single().props
        assertEquals(0f, props.brightnessMin)
        assertEquals(1f, props.brightnessMax)
    }
}
