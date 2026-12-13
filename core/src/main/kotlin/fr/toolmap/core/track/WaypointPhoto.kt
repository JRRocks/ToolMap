package fr.toolmap.core.track

/**
 * What ToolMap may do with the original of a photo in the phone's gallery (P41.14, `docs/specs/waypoint-photos.md`
 * § 3). ToolMap keeps only the link to a gallery photo, never a copy (choice Q17 B), so this tells whether it can show
 * the photo at all.
 */
enum class GalleryAccess {
    /** Gallery entry ToolMap created for a photo taken from ToolMap: read without any permission. */
    OWNED,

    /** Photo picked in the gallery: read through a persisted URI permission. */
    GRANTED,

    /** The original is probably still there but ToolMap cannot read it any more (reinstall, permission taken back). */
    LOST,

    /** The original left the gallery (deleted, or freed by an online backup app). */
    GONE,

    /** There is no original in the gallery: photo received from the group, image of an imported KMZ... */
    NONE,
    ;

    /** ToolMap reads the original itself, so it can check whether it is still there (§ 4.3). */
    val readsOriginal: Boolean get() = this == OWNED || this == GRANTED
}

/** Where the bearing of a photo comes from (§ 3, § 5). */
enum class BearingQuality {
    /** Aimed with the phone on « Direction de la photo ». */
    AIMED,

    /** Aimed while the compass asked to be calibrated. */
    AIMED_ROUGH,

    /** Turned by hand on the map. */
    SET_BY_HAND,

    /** Read from the photo's EXIF (`GPSImgDirection`). */
    FROM_EXIF,
}

/** How the photo came to the waypoint. */
enum class PhotoSource {
    PHONE_CAMERA,
    GALLERY,
    IMPORT,
    GROUP,
}

/** What the viewer and the strip show for a photo (§ 7): its image, or why ToolMap cannot show it. */
enum class PhotoAvailability {
    /** ToolMap reads the original in the gallery, or keeps the image itself. */
    READABLE,

    /** « Effacée » : the original left the gallery. */
    DELETED,

    /** « Dans la galerie » : the original is there, but ToolMap cannot read it any more. */
    IN_GALLERY,

    /** « Absente » : neither a readable original nor an image kept by ToolMap. */
    MISSING,
}

/**
 * A photo joined to a waypoint. ToolMap keeps the link to the original in the gallery ([galleryUri]) and what it knows
 * of it; [file] (a name in the private `photos/` folder) only holds an image with no readable original in the gallery
 * (received from the group, imported from a KMZ, restored from a backup).
 */
data class WaypointPhoto(
    val id: Long = 0,
    val waypointId: Long,
    /** Rank in the strip; 0 is the first photo (the one sent to the group by default). */
    val order: Int,
    val galleryUri: String? = null,
    val galleryName: String? = null,
    val galleryAccess: GalleryAccess = GalleryAccess.NONE,
    val file: String? = null,
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val bytes: Long = 0,
    val takenAtMillis: Long? = null,
    val originLat: Double? = null,
    val originLon: Double? = null,
    /** True bearing (geographic north), clockwise, in degrees; `null` when unknown. */
    val bearingDeg: Double? = null,
    val bearingQuality: BearingQuality? = null,
    /** Field of view along the horizontal side of the photo, in degrees. */
    val fovDeg: Double? = null,
    val source: PhotoSource,
) {
    val availability: PhotoAvailability
        get() =
            when {
                galleryAccess.readsOriginal -> PhotoAvailability.READABLE
                file != null -> PhotoAvailability.READABLE
                galleryAccess == GalleryAccess.GONE -> PhotoAvailability.DELETED
                galleryAccess == GalleryAccess.LOST -> PhotoAvailability.IN_GALLERY
                else -> PhotoAvailability.MISSING
            }

    /** Whether ToolMap can show, share or send it. */
    val readable: Boolean get() = availability == PhotoAvailability.READABLE

    /**
     * Whether a cone is drawn for it on the map (§ 8): a known bearing, and not « Effacée » nor « Absente » (a photo
     * « Dans la galerie » keeps its cone: its bearing is in the base and the original is probably still there).
     */
    val hasCone: Boolean
        get() =
            bearingDeg != null &&
                (availability == PhotoAvailability.READABLE || availability == PhotoAvailability.IN_GALLERY)

    companion object {
        /** At most this many photos on one waypoint (§ 4.2). */
        const val MAX_PER_WAYPOINT = 20

        /** A larger image is refused, as for the profile picture (§ 4.2). */
        const val MAX_PIXELS = 64_000_000L

        /** Field of view when the EXIF does not give the focal length (§ 3). */
        const val DEFAULT_FOV_DEG = 60.0
    }
}

/** Pure rules of the photos of the waypoints that do not need Android (P41.14.1). */
object WaypointPhotos {
    /** Files and pending gallery entries older than this are swept at start-up (§ 12). */
    const val ABANDONED_AFTER_MILLIS = 24L * 60 * 60 * 1000

    /** Whether an image of this size may be joined (§ 4.2). */
    fun acceptsSize(
        widthPx: Int,
        heightPx: Int,
    ): Boolean = widthPx > 0 && heightPx > 0 && widthPx.toLong() * heightPx <= WaypointPhoto.MAX_PIXELS

    /**
     * The files of the private folder to delete at start-up (§ 12): those no photo row names, left for more than a
     * day (an abandoned photo, a partial restore). A younger file may belong to a photo being written.
     */
    fun orphanFiles(
        files: Map<String, Long>,
        referenced: Set<String>,
        nowMillis: Long,
    ): List<String> =
        files
            .filter { (name, modified) -> name !in referenced && nowMillis - modified > ABANDONED_AFTER_MILLIS }
            .keys
            .sorted()

    /**
     * The new access of a photo whose original ToolMap reads, after the start-up check (§ 4.3, § 12): gone from the
     * gallery, or permission taken back by Android (only for a photo picked in the gallery). `null` when unchanged.
     */
    fun checkedAccess(
        photo: WaypointPhoto,
        originalExists: Boolean,
        permissionHeld: Boolean,
    ): GalleryAccess? =
        when {
            !photo.galleryAccess.readsOriginal -> null
            photo.galleryAccess == GalleryAccess.GRANTED && !permissionHeld -> GalleryAccess.LOST
            !originalExists -> GalleryAccess.GONE
            else -> null
        }

    /** The photos in the order of the strip, ranks renumbered from 0 with no gap. */
    fun renumbered(photos: List<WaypointPhoto>): List<WaypointPhoto> =
        photos.sortedWith(compareBy({ it.order }, { it.id })).mapIndexed { i, p ->
            if (p.order ==
                i
            ) {
                p
            } else {
                p.copy(order = i)
            }
        }

    /** The strip once [photoId] is moved to rank [to] (clamped); « Mettre en premier » is `to = 0`. */
    fun moved(
        photos: List<WaypointPhoto>,
        photoId: Long,
        to: Int,
    ): List<WaypointPhoto> {
        val ordered = renumbered(photos).toMutableList()
        val from = ordered.indexOfFirst { it.id == photoId }
        if (from < 0) return ordered
        val photo = ordered.removeAt(from)
        ordered.add(to.coerceIn(0, ordered.size), photo)
        return ordered.mapIndexed { i, p -> if (p.order == i) p else p.copy(order = i) }
    }

    /**
     * The name of [photo]'s image in a backup and in the private folder once restored (§ 11): the file it keeps, or, for
     * an original of the gallery, a UUID drawn from its row (the same at the backup and at the restore, the rows coming
     * back with the database) and the extension of its name.
     */
    fun backupName(photo: WaypointPhoto): String {
        photo.file?.let { return it }
        val ext =
            photo.galleryName
                ?.substringAfterLast('.', "")
                ?.lowercase()
                ?.let { if (it == "jpeg") "jpg" else it }
                ?.takeIf { it in BACKUP_EXTENSIONS } ?: "jpg"
        return java.util.UUID.nameUUIDFromBytes("toolmap-photo-${photo.id}".toByteArray()).toString() + "." + ext
    }

    private val BACKUP_EXTENSIONS = setOf("jpg", "png", "webp")

    /** Whether [photo] goes into a backup that covers the photos: an image ToolMap reads (§ 11). */
    fun backedUp(photo: WaypointPhoto): Boolean = photo.availability == PhotoAvailability.READABLE

    /**
     * [photo] after a restore (§ 11), or `null` when it stays as it is. [originalReadable]: its original of the gallery
     * can be read now; [sameGallery]: the gallery is the one of the backup ([galleryVersion][fr.toolmap.core.backup]
     * equal); [restoredFile]: the name of the image the backup brought back into the private folder, if any;
     * [fileExists]: the file it keeps is there.
     */
    fun afterRestore(
        photo: WaypointPhoto,
        originalReadable: Boolean,
        sameGallery: Boolean,
        restoredFile: String?,
        fileExists: Boolean,
    ): WaypointPhoto? {
        val uri = photo.galleryUri
        if (uri == null) {
            // An image ToolMap keeps (received, imported, restored): « Absente » when its file did not come back.
            return if (photo.file != null &&
                !fileExists
            ) {
                photo.copy(file = null, galleryAccess = GalleryAccess.NONE)
            } else {
                null
            }
        }
        val kept = photo.file?.takeIf { fileExists } ?: restoredFile
        return when {
            !sameGallery -> photo.copy(galleryUri = null, galleryAccess = GalleryAccess.NONE, file = kept)
            originalReadable -> null
            else -> photo.copy(galleryAccess = GalleryAccess.LOST, file = kept)
        }
    }
}
