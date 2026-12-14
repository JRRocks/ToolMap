package fr.toolmap.outing

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.OutingWay
import fr.toolmap.core.p2p.PeerFix
import fr.toolmap.core.sortie.RescueInfo
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * « Que faire » (P41.8.4, image 25): what it writes from what the watcher's phone received, and the permissions of the
 * app: the dialer opens, nothing is called by ToolMap (no `CALL_PHONE`, no contacts, docs/specs/sortie.md § 4.7).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class WhatToDoTest {
    private val app: Application = RuntimeEnvironment.getApplication()
    private val zone = java.time.ZoneId.systemDefault()

    private fun at(
        h: Int,
        m: Int,
    ) = java.time.ZonedDateTime
        .of(2026, 12, 12, h, m, 0, 0, zone)
        .toEpochSecond()

    private val outing =
        Outing(
            id = 0x51L,
            walker = 1L,
            watcher = 2L,
            walkerRev = 1,
            createdSec = at(9, 7),
            startSec = at(9, 7),
            returnSec = at(17, 0),
            marginMin = 30,
            startLat = 45.9237,
            startLon = 6.8694,
            persons = 1,
            wayText = "Par le Lac Vert",
            way = OutingWay.Target(LonLat(6.8813, 45.9381)),
            rescueText = RescueInfo("06 00 00 00 00", "Voiture grise au parking", "lampe frontale").pack(),
        )

    @Test
    fun `the last position, its age and what was planned`() {
        val fix = PeerFix(45.92824, 6.87491, altM = 1108, accuracyM = 8, timeSec = at(16, 42), battery = 4)
        val w = Watched(outing, "Pixel 7", AlarmKind.EXACT, at(17, 30), false, fix)
        val t = whatToDoTexts(app.resources, w, at(17, 31) * 1_000)
        assertEquals("Retour prévu 17:00 · alarme 17:30", t.subtitle)
        assertEquals("16:42, il y a 49 min", t.lastAt)
        assertEquals("45.92824, 6.87491", t.lastPosition)
        assertEquals("Précision ±8 m · altitude 1108 m · batterie 4 %", t.lastDetails)
        assertTrue(t.planned!!.endsWith("retour par le même chemin ; « Par le Lac Vert »"))
        assertEquals("06 00 00 00 00", t.phone)
        assertTrue(t.script.startsWith("Une personne seule n'est pas rentrée d'une randonnée."))
        assertTrue("à 16:42 : 45.92824, 6.87491, soit" in t.script)
        assertTrue("altitude 1108 m." in t.script)
        assertTrue(t.script.endsWith("Voiture grise au parking. Équipement : lampe frontale."))
    }

    @Test
    fun `without a position or a number, the lines are left out`() {
        val w = Watched(outing.copy(rescueText = ""), "Pixel 7", AlarmKind.EXACT, at(17, 30), false, null)
        val t = whatToDoTexts(app.resources, w, at(17, 31) * 1_000)
        assertNull(t.lastAt)
        assertNull(t.lastPosition)
        assertNull(t.phone)
        assertFalse("dernière position" in t.script)
    }

    @Test
    fun `ToolMap calls nobody by itself`() {
        val info = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
        val asked = info.requestedPermissions.orEmpty().toSet()
        assertTrue(Manifest.permission.SCHEDULE_EXACT_ALARM in asked)
        assertTrue(Manifest.permission.USE_FULL_SCREEN_INTENT in asked)
        assertFalse(Manifest.permission.CALL_PHONE in asked)
        assertFalse(Manifest.permission.READ_CONTACTS in asked)
        assertFalse(Manifest.permission.USE_EXACT_ALARM in asked)
    }
}
