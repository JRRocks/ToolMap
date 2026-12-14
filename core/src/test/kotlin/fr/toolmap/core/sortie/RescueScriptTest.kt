package fr.toolmap.core.sortie

import fr.toolmap.core.record.TrackActivity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RescueScriptTest {
    private val nb = ' '

    private val example =
        RescueFacts(
            persons = 1,
            activity = TrackActivity.HIKE,
            returnAt = "17:00",
            startPlace = "au parking des Granges, à Chamonix",
            lastAt = "16:42",
            lastLat = 45.92824,
            lastLon = 6.87491,
            lastEle = 1108.0,
            target = "la Pointe de la Combe",
            sameWayBack = true,
            way = "par le Lac Vert",
            vehicle = "voiture grise au parking",
            equipment = "lampe frontale, couverture de survie",
        )

    @Test
    fun `the example of image 25, character for character`() {
        val expected =
            "Une personne seule n'est pas rentrée d'une randonnée. Elle devait être de retour à 17:00 " +
                "au parking des Granges, à Chamonix. Sa dernière position connue, à 16:42 : " +
                "45.92824, 6.87491, soit 45°${nb}55'${nb}41.7\"${nb}N, 6°${nb}52'${nb}29.7\"${nb}E, " +
                "altitude 1108 m. Elle allait vers la Pointe de la Combe, retour par le même chemin, " +
                "par le Lac Vert. Voiture grise au parking. Équipement : lampe frontale, couverture de survie."
        assertEquals(expected, RescueScript.write(example))
    }

    @Test
    fun `without phone, place or last position the fields are left out`() {
        val bare =
            RescueScript.write(
                RescueFacts(returnAt = "17:00", startLat = 45.9237, startLon = 6.8694),
            )
        assertEquals(
            "Une personne seule n'est pas rentrée d'une randonnée. Elle devait être de retour à 17:00. " +
                "Son point de départ : 45.92370, 6.86940, soit 45°${nb}55'${nb}25.3\"${nb}N, " +
                "6°${nb}52'${nb}09.8\"${nb}E.",
            bare,
        )
        assertTrue("dernière position" !in bare)
    }

    @Test
    fun `a start named by a waypoint keeps its coordinates`() {
        val text =
            RescueScript.write(
                RescueFacts(
                    returnAt = "17:00",
                    startPlace = "à « Parking des Granges »",
                    startLat = 45.9237,
                    startLon = 6.8694,
                ),
            )
        assertTrue("de retour à 17:00 à « Parking des Granges ». Son point de départ : 45.92370, 6.86940" in text)
    }

    @Test
    fun `several people`() {
        val text = RescueScript.write(example.copy(persons = 3, activity = TrackActivity.SNOWSHOE))
        assertTrue(text.startsWith("Trois personnes ne sont pas rentrées d'une sortie en raquettes. Elles devaient"))
        assertTrue("Leur dernière position connue" in text)
        assertTrue("Elles allaient vers" in text)
    }
}
