package fr.toolmap.data.relief

import fr.toolmap.core.datalayer.DataLegend
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The section « Ombre du soleil » of the legend (layers spec § 3.6, relief spec § 13) is that of the layer drawn by the
 * shadow tiles of the relief: `:core` names their source without depending on `:data`.
 */
class SunLegendSourceTest {
    @Test
    fun `the legend knows the sun layer by the id of the shadow tiles`() {
        assertEquals(ReliefTiles.SHADOW_SOURCE_ID, DataLegend.SUN_SOURCE_ID)
    }
}
