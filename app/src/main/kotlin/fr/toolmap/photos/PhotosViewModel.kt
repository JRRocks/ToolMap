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
import fr.toolmap.data.photos.PhotoInfo
import fr.toolmap.data.photos.PhotoInfoReader
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.map.UiMessage
import fr.toolmap.tracks.TrackSharing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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
