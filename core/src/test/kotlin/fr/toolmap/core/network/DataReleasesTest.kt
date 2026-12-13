package fr.toolmap.core.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DataReleasesTest {
    private fun release(
        tag: String,
        asset: String = DataReleases.ANFR_ASSET,
        draft: Boolean = false,
    ) = """{"tag_name":"$tag","draft":$draft,"assets":[{"name":"$asset",""" +
        """"browser_download_url":"https://github.com/JRRocks/ToolMap/releases/download/$tag/$asset","size":2500000}]}"""

    @Test
    fun `the newest antenna file among the releases of the app`() {
        val body =
            "[" +
                listOf(
                    release("android-0.4.505", "ToolMap-release-0.4.505.apk"),
                    release("donnees-anfr-2026-11-03"),
                    release("donnees-anfr-2026-12-03"),
                    release("donnees-anfr-2027-01-03", draft = true),
                    release("donnees-arcep-2026-T3", "arcep.mbtiles"),
                ).joinToString(",") + "]"
        val newest = DataReleases.newest(body)!!
        assertEquals("donnees-anfr-2026-12-03", newest.tag)
        assertEquals(2_500_000L, newest.size)
        assertEquals(
            "https://github.com/JRRocks/ToolMap/releases/download/donnees-anfr-2026-12-03/antennes-france.tsv.gz",
            newest.url,
        )
    }

    @Test
    fun `no antenna release, or not a list of releases`() {
        assertNull(DataReleases.newest("[" + release("android-0.4.505", "ToolMap-release-0.4.505.apk") + "]"))
        assertNull(DataReleases.newest("""{"message":"API rate limit exceeded"}"""))
        assertNull(DataReleases.newest("[" + release("donnees-anfr-2026-12-03", "autre.gz") + "]"))
    }
}
