package fr.toolmap.photos

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.hardware.GeomagneticField
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.toolmap.R
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.track.BearingQuality
import fr.toolmap.core.track.GalleryAccess
import fr.toolmap.core.track.PhotoExif
import fr.toolmap.core.track.PhotoSource
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.core.track.WaypointPhotos
import fr.toolmap.data.photos.AndroidPhotoMedia
import fr.toolmap.data.photos.CameraCapture
import fr.toolmap.data.photos.PhotoInfo
import fr.toolmap.data.photos.PhotoInfoReader
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.map.UiMessage
import fr.toolmap.tracks.TrackSharing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * The photos of the waypoints on the screens (P41.14.2, `docs/specs/waypoint-photos.md` § 6, § 7): picked in the
 * gallery (ToolMap keeps the right to read them, never a copy), ordered, removed (never from the gallery), relinked.
 */
@HiltViewModel
class PhotosViewModel
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val repository: TrackRepository,
        private val media: AndroidPhotoMedia,
    ) : ViewModel() {
        private val reader = PhotoInfoReader(context.contentResolver)
        private val capture = CameraCapture(context)

        /** What the camera is writing into, for which waypoint; kept across a rotation of the screen. */
        private var captureFor: Pair<Long, CaptureTarget>? = null

        /** The photos waiting for « Direction de la photo » (§ 5), the first one on screen. */
        private val directionQueue = MutableStateFlow<List<Long>>(emptyList())

        /** The photo « Direction de la photo » is open for, or `null`. */
        val direction: StateFlow<WaypointPhoto?> =
            directionQueue
                .map { queue -> queue.firstOrNull()?.let { repository.photo(it) } }
                .flowOn(Dispatchers.IO)
                .stateIn(viewModelScope, SharingStarted.Eagerly, null)

        private val mutableMessages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)
        val messages: SharedFlow<UiMessage> = mutableMessages.asSharedFlow()

        /** Number of photos of each waypoint that has some (badge of the map and of the list, § 8). */
        val counts: StateFlow<Map<Long, Int>> =
            repository.photoCounts.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

        fun photos(waypointId: Long): Flow<List<WaypointPhoto>> = repository.observePhotos(waypointId)

        /** The photos picked in the gallery (10 at most), joined at the end of the strip of [waypointId]. */
        fun addFromGallery(
            waypointId: Long,
            uris: List<Uri>,
        ) {
            if (uris.isEmpty()) return
            viewModelScope.launch(Dispatchers.IO) {
                var unreadable = false
                for (uri in uris) {
                    val info = reader.read(uri)
                    if (info == null || !WaypointPhotos.acceptsSize(info.exif.widthPx, info.exif.heightPx)) {
                        // Said on screen (« Cette image n'a pas pu être lue. ») and in the log.
                        Problems.expected(
                            "photos.add.unreadable",
                            IllegalArgumentException("image not joined"),
                            "read" to (info != null),
                        )
                        unreadable = true
                        continue
                    }
                    keepRight(uri)
                    val id = repository.addPhoto(fromGallery(waypointId, uri, info))
                    if (id == null) {
                        // The strip is full (20): the « Ajouter » tile is gone, only a race gets here.
                        media.releaseGrant(uri.toString())
                        Problems.expected("photos.add.full", IllegalStateException("strip full"))
                        break
                    }
                }
                if (unreadable) mutableMessages.tryEmit(UiMessage(R.string.photo_unreadable))
            }
        }

        /**
         * « Choisir de nouveau dans la galerie… » (§ 4.3, § 11): [photo] is linked to [uri]; it keeps its bearing, its
         * place and its date when the new photo does not give them.
         */
        fun relink(
            photo: WaypointPhoto,
            uri: Uri,
        ) {
            viewModelScope.launch(Dispatchers.IO) {
                val info = reader.read(uri)
                if (info == null || !WaypointPhotos.acceptsSize(info.exif.widthPx, info.exif.heightPx)) {
                    mutableMessages.tryEmit(UiMessage(R.string.photo_unreadable))
                    return@launch
                }
                keepRight(uri)
                if (photo.galleryAccess == GalleryAccess.GRANTED) photo.galleryUri?.let { media.releaseGrant(it) }
                val linked = fromGallery(photo.waypointId, uri, info)
                repository.updatePhoto(
                    photo.copy(
                        galleryUri = linked.galleryUri,
                        galleryName = linked.galleryName,
                        galleryAccess = GalleryAccess.GRANTED,
                        widthPx = linked.widthPx,
                        heightPx = linked.heightPx,
                        bytes = linked.bytes,
                        takenAtMillis = photo.takenAtMillis ?: linked.takenAtMillis,
                        originLat = photo.originLat ?: linked.originLat,
                        originLon = photo.originLon ?: linked.originLon,
                        bearingDeg = photo.bearingDeg ?: linked.bearingDeg,
                        bearingQuality = if (photo.bearingDeg != null) photo.bearingQuality else linked.bearingQuality,
                        fovDeg = linked.fovDeg ?: photo.fovDeg,
                    ),
                )
                PhotoImages.clear()
            }
        }

        /**
         * The address the phone's camera writes the photo of [waypointId] into (§ 5, point 2): a new entry of the album
         * « ToolMap », or, once the camera of this phone has failed to write such an entry, a file of ToolMap (§ 14).
         * `null` when the gallery refuses.
         */
        fun prepareCapture(waypointId: Long): Uri? {
            captureFor?.let { (_, old) -> discard(old) }
            // The camera writes into a file of ToolMap, poured into the album afterwards: a camera app may not write
            // into an album entry ToolMap holds pending (`IS_PENDING`, refused by Android to any other app, seen on the
            // camera of the emulator), so none is handed to it.
            val target =
                capture.newCacheFile()?.let { file ->
                    CaptureTarget(FileProvider.getUriForFile(context, TrackSharing.authority(context), file), file)
                }
            if (target == null) {
                mutableMessages.tryEmit(UiMessage(R.string.photo_camera_empty))
                return null
            }
            captureFor = waypointId to target
            return target.uri
        }

        /**
         * The camera came back ([taken]: a photo was taken). The photo is joined to its waypoint, then « Direction de
         * la photo » opens for it; for the waypoint being created ([PhotoHost.NEW]) it waits in [onNew] until the
         * waypoint is saved. [fix] is the last position, for the place of the shot when the photo does not say it. A
         * camera that wrote the file but answered « cancelled » still gives its photo.
         */
        fun finishCapture(
            taken: Boolean,
            fix: PhotoFix?,
            onNew: (Uri) -> Unit,
        ) {
            val (waypointId, target) = captureFor ?: return
            captureFor = null
            val written = target.file.isFile && target.file.length() > 0L
            if (!written) {
                discard(target)
                if (taken) {
                    // A camera app that does not honour EXTRA_OUTPUT (§ 14).
                    Problems.expected("photos.capture.empty", IllegalStateException("camera wrote no photo"))
                    mutableMessages.tryEmit(UiMessage(R.string.photo_camera_empty))
                }
                return
            }
            if (!taken) Problems.expected("photos.capture.cancelled", IllegalStateException("photo written, cancelled"))
            if (waypointId == PhotoHost.NEW) {
                // Kept in the file of ToolMap until « Enregistrer »: « Annuler » leaves nothing in the album.
                onNew(target.uri)
                return
            }
            viewModelScope.launch(Dispatchers.IO) { publishAndAdd(waypointId, target.file, fix) }
        }

        // Pours a photo of the camera into the album, then joins it to [waypointId].
        private suspend fun publishAndAdd(
            waypointId: Long,
            file: File,
            fix: PhotoFix?,
        ) {
            val uri = capture.publish(file)
            if (uri == null) {
                // The album refused the photo (no room, gallery refusing): said, the file is gone.
                Problems.expected("photos.capture.publish", IllegalStateException("photo not published"))
                mutableMessages.tryEmit(UiMessage(R.string.photo_camera_empty))
                return
            }
            addCaptured(waypointId, uri, fix)
        }

        /** The camera permission was refused (§ 5, point 1). */
        fun cameraRefused() {
            Problems.expected("photos.camera.denied", SecurityException("camera permission refused"))
            mutableMessages.tryEmit(UiMessage(R.string.photo_camera_denied))
        }

        /** No camera app on the phone. */
        fun cameraMissing(error: Throwable) {
            Problems.expected("photos.camera.missing", error)
            captureFor?.let { (_, target) -> discard(target) }
            captureFor = null
            mutableMessages.tryEmit(UiMessage(R.string.photo_camera_empty))
        }

        /**
         * Photos taken with the camera for the waypoint being created ([uris]: links to the files of ToolMap), now saved
         * as [waypointId]: poured into the album, then joined.
         */
        fun addCapturedToNew(
            waypointId: Long,
            uris: List<Uri>,
            fix: PhotoFix?,
        ) {
            if (uris.isEmpty()) return
            viewModelScope.launch(Dispatchers.IO) {
                for (uri in uris) {
                    val file = capture.cacheFile(uri.lastPathSegment)
                    if (file == null) {
                        // The file went (cache cleared while the dialog was open): said, nothing to join.
                        Problems.expected("photos.capture.lost", IllegalStateException("camera file gone"))
                        mutableMessages.tryEmit(UiMessage(R.string.photo_camera_empty))
                        continue
                    }
                    publishAndAdd(waypointId, file, fix)
                }
            }
        }

        /** The waypoint being created was given up: the photos taken for it go, nothing reaches the album. */
        fun discardCapturedForNew(uris: List<Uri>) {
            for (uri in uris) {
                val file = capture.cacheFile(uri.lastPathSegment) ?: continue
                if (!file.delete()) Problems.expected("photos.capture.cache", java.io.IOException("camera file kept"))
            }
        }

        /** « Garder la direction » (§ 5): the bearing, aimed with the phone, kept by ToolMap only. */
        fun keepDirection(
            photo: WaypointPhoto,
            bearingDeg: Double,
            quality: BearingQuality,
        ) {
            nextDirection(photo.id)
            viewModelScope.launch(Dispatchers.IO) {
                repository.updatePhoto(
                    photo.copy(bearingDeg = PhotoExif.normalized(bearingDeg), bearingQuality = quality),
                )
            }
        }

        /** « Régler la direction » of the viewer (§ 5): the screen, set by hand at the bearing the photo has. */
        fun openDirection(photo: WaypointPhoto) {
            directionQueue.value = listOf(photo.id) + directionQueue.value.filterNot { it == photo.id }
        }

        /** ✕ or Back: the photo stays without a bearing. */
        fun closeDirection(photo: WaypointPhoto) = nextDirection(photo.id)

        private fun nextDirection(photoId: Long) {
            directionQueue.value = directionQueue.value.filterNot { it == photoId }
        }

        private suspend fun addCaptured(
            waypointId: Long,
            uri: Uri,
            fix: PhotoFix?,
        ) {
            val info = reader.read(uri)
            val photo =
                if (info == null) {
                    // Written but not readable as an image: kept, its figures unknown.
                    WaypointPhoto(
                        waypointId = waypointId,
                        order = 0,
                        galleryUri = uri.toString(),
                        galleryAccess = GalleryAccess.OWNED,
                        takenAtMillis = System.currentTimeMillis(),
                        source = PhotoSource.PHONE_CAMERA,
                    )
                } else {
                    val read = fromGallery(waypointId, uri, info)
                    val origin = fix?.takeIf { read.originLat == null && it.usable }
                    read.copy(
                        galleryAccess = GalleryAccess.OWNED,
                        source = PhotoSource.PHONE_CAMERA,
                        takenAtMillis = read.takenAtMillis ?: System.currentTimeMillis(),
                        originLat = read.originLat ?: origin?.lat,
                        originLon = read.originLon ?: origin?.lon,
                    )
                }
            val id = repository.addPhoto(photo)
            if (id == null) {
                // The strip is full (20) or the waypoint is gone: the photo stays in the gallery.
                Problems.expected("photos.capture.full", IllegalStateException("photo not joined"))
                return
            }
            // A photo whose EXIF gives a bearing opens the screen on it (« Lue dans la photo », the cone fixed).
            directionQueue.value = directionQueue.value + id
        }

        private fun discard(target: CaptureTarget) {
            if (target.file.exists() && !target.file.delete()) {
                Problems.expected("photos.capture.cache", java.io.IOException("camera file kept"))
            }
        }

        fun moveFirst(photoId: Long) {
            viewModelScope.launch(Dispatchers.IO) { repository.movePhoto(photoId, 0) }
        }

        fun remove(photoId: Long) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.removePhoto(photoId)
                PhotoImages.clear()
            }
        }

        /**
         * Checks the originals of [photos] when they are shown (§ 4.3): one that left the gallery becomes `GONE`, and a
         * `GONE` one that came back (from the gallery's bin) is read again.
         */
        fun verify(photos: List<WaypointPhoto>) {
            val toCheck =
                photos.filter {
                    it.galleryUri != null &&
                        (it.galleryAccess.readsOriginal || it.galleryAccess == GalleryAccess.GONE)
                }
            if (toCheck.isEmpty()) return
            viewModelScope.launch(Dispatchers.IO) {
                for (photo in toCheck) {
                    val uri = photo.galleryUri ?: continue
                    val exists = media.originalExists(uri)
                    val access =
                        when {
                            photo.galleryAccess.readsOriginal && !exists -> {
                                GalleryAccess.GONE
                            }

                            photo.galleryAccess == GalleryAccess.GONE && exists -> {
                                if (photo.source ==
                                    PhotoSource.PHONE_CAMERA
                                ) {
                                    GalleryAccess.OWNED
                                } else {
                                    GalleryAccess.GRANTED
                                }
                            }

                            else -> {
                                null
                            }
                        } ?: continue
                    repository.updatePhoto(photo.copy(galleryAccess = access))
                }
            }
        }

        /** « Ouvrir dans la galerie » : the gallery reads the original itself, even one ToolMap no longer reads. */
        fun openInGallery(
            activity: Context,
            photo: WaypointPhoto,
        ) {
            val uri = photo.galleryUri ?: return
            val intent =
                Intent(Intent.ACTION_VIEW)
                    .setDataAndType(Uri.parse(uri), "image/*")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            catchExpected("photos.gallery.open", ActivityNotFoundException::class, SecurityException::class) {
                // No gallery app, or the link refused by its provider.
                activity.startActivity(intent)
            }
        }

        /** « Partager cette photo » : the original (or the image ToolMap keeps) in Android's share sheet. */
        fun share(
            activity: Context,
            photo: WaypointPhoto,
        ) {
            val uri =
                PhotoImages.source(context, photo)?.let { source ->
                    if (source.scheme == "file") {
                        FileProvider.getUriForFile(
                            context,
                            TrackSharing.authority(context),
                            File(requireNotNull(source.path)),
                        )
                    } else {
                        source
                    }
                } ?: return
            val send =
                Intent(Intent.ACTION_SEND)
                    .setType("image/*")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            catchExpected("photos.share", ActivityNotFoundException::class, SecurityException::class) {
                // No app to share to, or a provider refusing the link.
                activity.startActivity(Intent.createChooser(send, activity.getString(R.string.photo_share)))
            }
        }

        private fun keepRight(uri: Uri) {
            catchExpected("photos.grant.take", SecurityException::class) {
                // A picker that gives no persistable right: the photo is read this time, then « Dans la galerie ».
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        private fun fromGallery(
            waypointId: Long,
            uri: Uri,
            info: PhotoInfo,
        ): WaypointPhoto {
            val exif = info.exif
            val bearing =
                exif.bearingDeg?.let {
                    val lat = exif.lat
                    val lon = exif.lon
                    if (exif.bearingMagnetic && lat != null && lon != null) trueBearing(it, lat, lon) else it
                }
            return WaypointPhoto(
                waypointId = waypointId,
                order = 0,
                galleryUri = uri.toString(),
                galleryName = info.displayName,
                galleryAccess = GalleryAccess.GRANTED,
                widthPx = exif.widthPx,
                heightPx = exif.heightPx,
                bytes = info.bytes,
                takenAtMillis = exif.takenAtMillis,
                originLat = exif.lat,
                originLon = exif.lon,
                bearingDeg = bearing,
                bearingQuality = bearing?.let { BearingQuality.FROM_EXIF },
                fovDeg = PhotoExif.fieldOfView(exif.focal35mm, exif.widthPx, exif.heightPx),
                source = PhotoSource.GALLERY,
            )
        }

        private fun trueBearing(
            magnetic: Double,
            lat: Double,
            lon: Double,
        ): Double {
            val field = GeomagneticField(lat.toFloat(), lon.toFloat(), 0f, System.currentTimeMillis())
            return PhotoExif.normalized(magnetic + field.declination)
        }
    }

/** What the camera writes into: a file of ToolMap ([file]) shared by [uri], poured into the album afterwards (§ 14). */
class CaptureTarget(
    val uri: Uri,
    val file: File,
)

/** The last position of the phone when a photo was taken (§ 5): its place when the photo does not say it. */
data class PhotoFix(
    val lat: Double,
    val lon: Double,
    val accuracyMeters: Float,
    val ageMillis: Long,
) {
    /** Less than 30 s old and better than 50 m (§ 5). */
    val usable: Boolean get() = ageMillis in 0..MAX_AGE_MILLIS && accuracyMeters in 0f..MAX_ACCURACY_METERS

    companion object {
        const val MAX_AGE_MILLIS = 30_000L
        const val MAX_ACCURACY_METERS = 50f
    }
}
