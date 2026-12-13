package fr.toolmap.data.photos

import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.track.GalleryAccess
import fr.toolmap.core.track.WaypointPhotos
import fr.toolmap.data.tracks.TrackRepository
import java.io.File
import java.io.IOException

/** What the start-up sweep did, for the event log. */
data class PhotoSweep(
    val filesDeleted: Int,
    val pendingDeleted: Int,
    val gone: Int,
    val lost: Int,
    /** Photos sorted after a restore (§ 11). */
    val restored: Int = 0,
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
    /** Left by a restore of the database: the gallery version of its backup ([fr.toolmap.data.backup.BackupLocations]). */
    private val restoreMarker: File? = null,
) {
    suspend fun sweep(): PhotoSweep {
        val restored = sortRestored()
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
        return PhotoSweep(orphans.size, pending, gone, lost, restored)
    }

    /**
     * After a restore (§ 11), each photo against the gallery of this phone: a readable original stays as it is (its
     * copy from the backup goes); an unreadable one of the same gallery is « Dans la galerie », shown from the backup's
     * copy when there is one; one of another gallery loses its link. Runs once, then the marker goes.
     */
    private suspend fun sortRestored(): Int {
        val marker = restoreMarker?.takeIf { it.isFile } ?: return 0
        val backupGallery = catchExpected("photos.restore.marker", IOException::class) { marker.readText() }.getOrNull()
        val current = media.galleryVersion().orEmpty()
        val sameGallery = !backupGallery.isNullOrEmpty() && backupGallery == current
        val files = media.files().keys
        var count = 0
        for (photo in repository.allPhotos()) {
            val name = WaypointPhotos.backupName(photo)
            val copy = name.takeIf { photo.galleryUri != null && it in files }
            val readable = photo.galleryUri?.let { media.originalReadable(it) } ?: false
            val sorted =
                WaypointPhotos.afterRestore(
                    photo,
                    originalReadable = readable,
                    sameGallery = sameGallery,
                    restoredFile = copy,
                    fileExists = photo.file != null && photo.file in files,
                )
            if (sorted == null) {
                if (readable && copy != null) media.deleteFile(copy)
                continue
            }
            repository.updatePhoto(sorted)
            count++
        }
        if (!marker.delete()) Problems.expected("photos.restore.marker", IOException("marker kept"))
        return count
    }
}
