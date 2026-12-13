package fr.toolmap.data.photos

import fr.toolmap.core.track.GalleryAccess
import fr.toolmap.core.track.WaypointPhotos
import fr.toolmap.data.tracks.TrackRepository

/** What the start-up sweep did, for the event log. */
data class PhotoSweep(
    val filesDeleted: Int,
    val pendingDeleted: Int,
    val gone: Int,
    val lost: Int,
)

/**
 * The start-up sweep of the photos of the waypoints (`docs/specs/waypoint-photos.md` § 4.3, § 12): images of the
 * private folder no photo names any more, gallery entries left pending by an abrupt stop, originals that left the
 * gallery (`GONE`), rights to read that Android took back (`LOST`).
 */
class PhotoHousekeeping(
    private val repository: TrackRepository,
    private val media: PhotoMedia,
    private val now: () -> Long = System::currentTimeMillis,
) {
    suspend fun sweep(): PhotoSweep {
        val photos = repository.allPhotos()
        val referenced = photos.mapNotNull { it.file }.toSet()
        val orphans = WaypointPhotos.orphanFiles(media.files(), referenced, now())
        orphans.forEach { media.deleteFile(it) }
        val pending = media.deleteAbandonedPending(WaypointPhotos.ABANDONED_AFTER_MILLIS)
        val grants = media.heldGrants()
        var gone = 0
        var lost = 0
        for (photo in photos) {
            val uri = photo.galleryUri ?: continue
            if (!photo.galleryAccess.readsOriginal) continue
            val access =
                WaypointPhotos.checkedAccess(
                    photo,
                    originalExists = media.originalExists(uri),
                    permissionHeld = uri in grants,
                ) ?: continue
            repository.updatePhoto(photo.copy(galleryAccess = access))
            if (access == GalleryAccess.GONE) gone++ else lost++
        }
        return PhotoSweep(orphans.size, pending, gone, lost)
    }
}
