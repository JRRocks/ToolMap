package fr.toolmap.data.photos

import fr.toolmap.core.track.WaypointPhoto
import java.io.IOException
import java.io.InputStream

/**
 * What lies behind the photos of the waypoints outside the database (P41.14, `docs/specs/waypoint-photos.md` § 4, § 12):
 * the images ToolMap keeps in its private `photos/` folder, and the links to the originals of the gallery. ToolMap
 * never deletes nor changes an original of the gallery (choice Q19 A): it only gives back the right to read it.
 */
interface PhotoMedia {
    /** Deletes an image of the private folder (by its name); nothing when it is not there. */
    fun deleteFile(name: String)

    /** Gives back the persisted right to read a photo picked in the gallery (`releasePersistableUriPermission`). */
    fun releaseGrant(uri: String)

    /** The images of the private folder: name → last change, in milliseconds since the epoch. */
    fun files(): Map<String, Long>

    /** Whether the gallery still has this original (only asked for the originals ToolMap reads). */
    fun originalExists(uri: String): Boolean

    /** The links ToolMap holds a persisted right to read. */
    fun heldGrants(): Set<String>

    /**
     * Deletes the gallery entries ToolMap created for the phone's camera and that stayed pending (an abrupt stop
     * while the camera was open) for longer than [olderThanMillis]. Returns how many were deleted.
     */
    fun deleteAbandonedPending(olderThanMillis: Long): Int

    /** Whether ToolMap can read this original now (after a restore: owned or granted still, § 11). */
    fun originalReadable(uri: String): Boolean = originalExists(uri)

    /** `MediaStore.getVersion` of the gallery; `null` before Android 10 (§ 11). */
    fun galleryVersion(): String? = null

    /** No files and no gallery: the tests of the library, and a repository built without Android. */
    object None : PhotoMedia {
        override fun deleteFile(name: String) = Unit

        override fun releaseGrant(uri: String) = Unit

        override fun files(): Map<String, Long> = emptyMap()

        override fun originalExists(uri: String): Boolean = true

        override fun heldGrants(): Set<String> = emptySet()

        override fun deleteAbandonedPending(olderThanMillis: Long): Int = 0
    }
}

/** The images of the photos, to send them out of ToolMap (KMZ, P41.14.5) and to keep those that come in. */
interface PhotoStore {
    /** The original ToolMap reads in the gallery, or the image it keeps; `null` when it reads neither. */
    fun open(photo: WaypointPhoto): InputStream?

    /** Keeps an image that came in (`jpg`, `png` or `webp`) in the private folder; its name and size. */
    fun keep(
        extension: String,
        source: InputStream,
    ): Pair<String, Long>

    /** No image: the tests of the library. */
    object None : PhotoStore {
        override fun open(photo: WaypointPhoto): InputStream? = null

        override fun keep(
            extension: String,
            source: InputStream,
        ): Pair<String, Long> = throw IOException("no photo folder")
    }
}
