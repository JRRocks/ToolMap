package fr.toolmap.core.download

import fr.toolmap.core.geo.Bounds
import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.tiles.DownloadArea
import fr.toolmap.core.tiles.TileMath
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.cos

/** Serializable form of a [DownloadArea], stored with the download job so it can resume after a restart. */
@Serializable
sealed interface ZoneShape {
    @Serializable
    data class Rectangle(
        val west: Double,
        val south: Double,
        val east: Double,
        val north: Double,
    ) : ZoneShape

    @Serializable
    data class Polygon(
        val points: List<Point>,
    ) : ZoneShape

    @Serializable
    data class Corridor(
        val points: List<Point>,
        val radiusMeters: Double,
    ) : ZoneShape

    @Serializable
    data class Point(
        val lon: Double,
        val lat: Double,
    )

    fun toArea(): DownloadArea =
        when (this) {
            is Rectangle -> DownloadArea.Rectangle(Bounds(west, south, east, north))
            is Polygon -> DownloadArea.Polygon(points.map { LonLat(it.lon, it.lat) })
            is Corridor -> DownloadArea.Corridor(points.map { LonLat(it.lon, it.lat) }, radiusMeters)
        }

    companion object {
        fun of(area: DownloadArea): ZoneShape =
            when (area) {
                is DownloadArea.Rectangle -> {
                    Rectangle(area.bounds.minX, area.bounds.minY, area.bounds.maxX, area.bounds.maxY)
                }

                is DownloadArea.Polygon -> {
                    Polygon(area.ring.map { Point(it.lon, it.lat) })
                }

                is DownloadArea.Corridor -> {
                    Corridor(area.path.map { Point(it.lon, it.lat) }, area.radiusMeters)
                }
            }
    }
}

/** Zoom bounds one source is limited to in a download (a layer's display range); `null` = unbounded. */
@Serializable
data class ZoomLimit(
    val min: Int? = null,
    val max: Int? = null,
) {
    operator fun contains(zoom: Int): Boolean = (min == null || zoom >= min) && (max == null || zoom <= max)
}

/**
 * More tiles of one source around the zone (P41.4.6, spec relief-soleil-vue § 9): at each zoom of [metersPerZoom], the
 * box of the zone grown by that many meters on each side. [key] names the row of « Enregistrer une zone » it comes from,
 * so that two rows can read the same source (« Altitudes (pour IGN Pentes) » and « Altitudes (soleil, vue) »); a tile
 * the zone itself already asks for is fetched and counted once, for the zone.
 */
@Serializable
data class ZoneMargin(
    val key: String,
    val sourceId: String,
    val metersPerZoom: Map<Int, Double>,
) {
    /** The area fetched at [zoom], or `null` when this margin asks nothing there. */
    fun areaAt(
        shape: ZoneShape,
        zoom: Int,
    ): DownloadArea? =
        metersPerZoom[zoom]?.let {
            DownloadArea.Rectangle(ZoneBox.grown(ZoneBox.of(shape.toArea()), it))
        }
}

/** Boxes around a download area, in degrees (west <= east). */
object ZoneBox {
    private const val METERS_PER_DEGREE_LAT = 111_132.0
    private const val METERS_PER_DEGREE_LON = 111_320.0

    fun of(area: DownloadArea): Bounds =
        when (area) {
            is DownloadArea.Rectangle -> {
                area.bounds
            }

            is DownloadArea.Polygon -> {
                Bounds(
                    area.ring.minOf {
                        it.lon
                    },
                    area.ring.minOf { it.lat },
                    area.ring.maxOf { it.lon },
                    area.ring.maxOf { it.lat },
                )
            }

            is DownloadArea.Corridor -> {
                val path =
                    Bounds(
                        area.path.minOf {
                            it.lon
                        },
                        area.path.minOf { it.lat },
                        area.path.maxOf { it.lon },
                        area.path.maxOf { it.lat },
                    )
                grown(path, area.radiusMeters)
            }
        }

    /** [box] grown by [meters] on each side, as `tools/relief/zone_tiles.py` grows it. */
    fun grown(
        box: Bounds,
        meters: Double,
    ): Bounds {
        val middle = Math.toRadians((box.minY + box.maxY) / 2)
        val dLat = meters / METERS_PER_DEGREE_LAT
        val dLon = meters / (METERS_PER_DEGREE_LON * cos(middle))
        return Bounds(
            (box.minX - dLon).coerceAtLeast(-180.0),
            (box.minY - dLat).coerceAtLeast(-TileMath.MAX_LATITUDE),
            (box.maxX + dLon).coerceAtMost(180.0),
            (box.maxY + dLat).coerceAtMost(TileMath.MAX_LATITUDE),
        )
    }
}

/**
 * One zone download: which [sourceIds] to fetch over the [shape], for the tile zooms [minZoom]..[maxZoom]
 * (each source only gets the zooms it declares).
 */
@Serializable
data class ZoneRequest(
    val id: String,
    val name: String,
    val sourceIds: List<String>,
    val minZoom: Int,
    val maxZoom: Int,
    val shape: ZoneShape,
    val createdAtMillis: Long = 0L,
    /** Per-source zoom limits (layer display ranges), when the user chose to respect them. */
    val zoomLimits: Map<String, ZoomLimit> = emptyMap(),
    /**
     * The data sets kept with the zone (`DataSet.key`, P41.13.3, spec § 6): their data over the zone stays on the
     * phone as long as the zone, instead of being forgotten after a few days.
     */
    val dataSets: List<String> = emptyList(),
    /** More tiles around the zone (P41.4.6): the elevation tiles of « Soleil et vue ». */
    val margins: List<ZoneMargin> = emptyList(),
    /** With the network kept ([dataSets]): its ARCEP maps rather than its computation (P41.12.6, spec § 6). */
    val networkArcep: Boolean = false,
) {
    init {
        require(sourceIds.isNotEmpty() || margins.isNotEmpty()) { "no source selected" }
        require(minZoom in 0..MAX_ZOOM && maxZoom in minZoom..MAX_ZOOM) { "invalid zoom range $minZoom..$maxZoom" }
    }

    val zooms: IntRange get() = minZoom..maxZoom

    companion object {
        const val MAX_ZOOM = 22
    }
}

/** Where a zone download stands; written to disk by the downloader so the screen and the notification agree. */
@Serializable
enum class ZoneStatus { QUEUED, RUNNING, PAUSED, INTERRUPTED, DONE, FAILED }

/** Counters of a zone download. All values are tile counts except [bytes]. */
@Serializable
data class ZoneProgress(
    val total: Long = 0,
    /** Downloaded now. */
    val downloaded: Long = 0,
    /** Already stored before the job reached them. */
    val alreadyStored: Long = 0,
    /** The server has no tile there (HTTP 404 / empty): normal at the edge of a map's coverage. */
    val missing: Long = 0,
    val failed: Long = 0,
    val bytes: Long = 0,
) {
    val processed: Long get() = downloaded + alreadyStored + missing + failed
    val fraction: Float get() = if (total == 0L) 1f else (processed.toFloat() / total).coerceIn(0f, 1f)
}

/**
 * « Calcul du réseau mobile », the step of a zone after its tiles (P41.12.6, spec § 6): the network computed (or its
 * ARCEP maps fetched) over the zone, [done] steps out of [total].
 */
@Serializable
data class NetworkStep(
    val state: State = State.WAITING,
    val done: Int = 0,
    val total: Int = 0,
    /** What could not be fetched when it [State.FAILED]: `antennas` or `arcep`, `null` for any other cause. */
    val missing: String? = null,
) {
    @Serializable
    enum class State { WAITING, RUNNING, DONE, FAILED }
}

/** A job as persisted: the request, its status and the last progress. */
@Serializable
data class ZoneJob(
    val request: ZoneRequest,
    val status: ZoneStatus = ZoneStatus.QUEUED,
    val progress: ZoneProgress = ZoneProgress(),
    val message: String? = null,
    val updatedAtMillis: Long = 0L,
    /** The network step, when the zone keeps the network (`null` otherwise). */
    val network: NetworkStep? = null,
)

object ZoneJobCodec {
    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun encode(job: ZoneJob): String = json.encodeToString(ZoneJob.serializer(), job)

    /** `null` for a damaged file: the app wrote it itself, so that is a bug or a damaged disk. */
    fun decodeOrNull(text: String): ZoneJob? =
        catchReported("download.zone_job.decode") { json.decodeFromString(ZoneJob.serializer(), text) }.getOrNull()
}
