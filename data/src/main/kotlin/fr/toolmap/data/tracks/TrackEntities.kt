package fr.toolmap.data.tracks

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A folder of the library. Deleting it deletes what is inside (the user is asked first). */
@Entity(
    tableName = "folders",
    foreignKeys =
        [
            ForeignKey(
                FolderEntity::class,
                parentColumns = ["id"],
                childColumns = ["parentId"],
                onDelete = ForeignKey.CASCADE,
            ),
        ],
    indices = [Index("parentId")],
)
data class FolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val parentId: Long? = null,
    val name: String,
    val visible: Boolean = true,
    val createdAt: Long,
    /** XML namespace prefixes the raw extensions of the folder's items rely on (top-level import folders only). */
    val namespacesJson: String? = null,
    /** Zoom down to which the icons of its waypoints keep their full size (2026-12-18); `null`: the parent's. */
    val waypointFullSizeZoom: Int? = null,
)

/**
 * A track. Its points live in [TrackChunkEntity] rows; what a list needs (size, bounds, distance, climb, dates) is
 * kept here so that showing the library never decodes a point.
 */
@Entity(
    tableName = "tracks",
    foreignKeys =
        [
            ForeignKey(
                FolderEntity::class,
                parentColumns = ["id"],
                childColumns = ["folderId"],
                onDelete = ForeignKey.CASCADE,
            ),
        ],
    indices = [Index("folderId")],
)
data class TrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val folderId: Long? = null,
    val name: String? = null,
    val cmt: String? = null,
    val desc: String? = null,
    val src: String? = null,
    val number: Int? = null,
    val type: String? = null,
    val linksJson: String? = null,
    val extrasJson: String? = null,
    val colorArgb: Int,
    val widthDp: Float,
    val dashed: Boolean = false,
    val arrows: Boolean = false,
    val visible: Boolean = true,
    val createdAt: Long,
    /** Format of the file it came from (`GPX`, `KML`...), or `null` when drawn or recorded in the app. */
    val format: String? = null,
    val pointCount: Int,
    val segmentCount: Int,
    val minLat: Double,
    val minLon: Double,
    val maxLat: Double,
    val maxLon: Double,
    val distanceMeters: Double,
    val ascentMeters: Double? = null,
    val descentMeters: Double? = null,
    val startTimeMillis: Long? = null,
    val endTimeMillis: Long? = null,
)

/**
 * A run of consecutive points of one segment of a track, in [fr.toolmap.core.track.PointCodec] form. Chunks are small
 * enough (a few hundred kilobytes at most) to stay under Android's 2 MB cursor window, and a recorder can append
 * chunks to a track without rewriting it.
 */
@Entity(
    tableName = "track_chunks",
    primaryKeys = ["trackId", "segment", "chunk"],
    foreignKeys =
        [
            ForeignKey(
                TrackEntity::class,
                parentColumns = ["id"],
                childColumns = ["trackId"],
                onDelete = ForeignKey.CASCADE,
            ),
        ],
)
class TrackChunkEntity(
    val trackId: Long,
    val segment: Int,
    val chunk: Int,
    val pointCount: Int,
    val data: ByteArray,
)

/** A route: its few points (with names) are kept as JSON. */
@Entity(
    tableName = "routes",
    foreignKeys =
        [
            ForeignKey(
                FolderEntity::class,
                parentColumns = ["id"],
                childColumns = ["folderId"],
                onDelete = ForeignKey.CASCADE,
            ),
        ],
    indices = [Index("folderId")],
)
data class RouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val folderId: Long? = null,
    val name: String? = null,
    val cmt: String? = null,
    val desc: String? = null,
    val src: String? = null,
    val number: Int? = null,
    val type: String? = null,
    val linksJson: String? = null,
    val extrasJson: String? = null,
    val colorArgb: Int,
    val widthDp: Float,
    val dashed: Boolean = false,
    val arrows: Boolean = false,
    val visible: Boolean = true,
    val createdAt: Long,
    val format: String? = null,
    val pointCount: Int,
    val minLat: Double,
    val minLon: Double,
    val maxLat: Double,
    val maxLon: Double,
    val distanceMeters: Double,
    val pointsJson: String,
)

@Entity(
    tableName = "waypoints",
    foreignKeys =
        [
            ForeignKey(
                FolderEntity::class,
                parentColumns = ["id"],
                childColumns = ["folderId"],
                onDelete = ForeignKey.CASCADE,
            ),
        ],
    indices = [Index("folderId")],
)
data class WaypointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val folderId: Long? = null,
    val name: String? = null,
    val cmt: String? = null,
    val desc: String? = null,
    val src: String? = null,
    val lat: Double,
    val lon: Double,
    val ele: Double? = null,
    val timeMillis: Long? = null,
    val sym: String? = null,
    val type: String? = null,
    val linksJson: String? = null,
    val extrasJson: String? = null,
    val visible: Boolean = true,
    val createdAt: Long,
    val format: String? = null,
    /** A colour of its own for the disc (2026-12-17); `null`: the colour of its icon. */
    val colorArgb: Int? = null,
    /** Zoom down to which the icon keeps its full size (2026-12-18, `IconZoom`); `null`: the folder's. */
    val fullSizeZoom: Int? = null,
)

/**
 * A photo of a waypoint (P41.14, `docs/specs/waypoint-photos.md` § 3): the link to the original in the gallery and what
 * ToolMap knows of it; [file] names an image of the private `photos/` folder only when there is no readable original.
 * Enums are stored by name ([fr.toolmap.core.track.GalleryAccess], [fr.toolmap.core.track.BearingQuality],
 * [fr.toolmap.core.track.PhotoSource]).
 */
@Entity(
    tableName = "waypoint_photos",
    foreignKeys =
        [
            ForeignKey(
                WaypointEntity::class,
                parentColumns = ["id"],
                childColumns = ["waypointId"],
                onDelete = ForeignKey.CASCADE,
            ),
        ],
    indices = [Index("waypointId")],
)
data class WaypointPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val waypointId: Long,
    val rank: Int,
    val galleryUri: String? = null,
    val galleryName: String? = null,
    val galleryAccess: String,
    val file: String? = null,
    val widthPx: Int,
    val heightPx: Int,
    val bytes: Long,
    val takenAtMillis: Long? = null,
    val originLat: Double? = null,
    val originLon: Double? = null,
    val bearingDeg: Double? = null,
    val bearingQuality: String? = null,
    val fovDeg: Double? = null,
    val source: String,
)
