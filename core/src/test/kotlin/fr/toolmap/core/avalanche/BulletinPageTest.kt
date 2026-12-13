package fr.toolmap.core.avalanche

import kotlin.test.Test
import kotlin.test.assertEquals

class BulletinPageTest {
    @Test
    fun `the page of the region of the massif`() {
        assertEquals("https://meteofrance.com/meteo-montagne/alpes-du-nord/risques-avalanche", BulletinPage.url(3))
        assertEquals("alpes-du-nord", BulletinPage.region(15))
        assertEquals("alpes-du-sud", BulletinPage.region(16))
        assertEquals("alpes-du-sud", BulletinPage.region(23))
        assertEquals("corse", BulletinPage.region(41))
        assertEquals("pyrenees", BulletinPage.region(64))
        assertEquals("pyrenees", BulletinPage.region(74))
    }
}
