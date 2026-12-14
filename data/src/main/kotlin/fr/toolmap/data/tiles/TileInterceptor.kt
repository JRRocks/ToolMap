package fr.toolmap.data.tiles

import fr.toolmap.core.datalayer.DataLayers
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.ElevationMask
import fr.toolmap.core.elevation.MaskRaster
import fr.toolmap.core.layers.BlendRecipe
import fr.toolmap.core.layers.LayerElevation
import fr.toolmap.core.layers.StyleSources
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.source.LevelDef
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.source.UpdateDelay
import fr.toolmap.core.tiles.ScalingPolicy
import fr.toolmap.core.tiles.TileRecipe
import fr.toolmap.core.tiles.TileResolver
import fr.toolmap.core.tiles.TileUrlBuilder
import fr.toolmap.core.tiles.TileUrlException
import fr.toolmap.data.datasets.DataTileRenderer
import fr.toolmap.data.datasets.DataTiles
import fr.toolmap.data.relief.AndroidPng
import fr.toolmap.data.relief.DemReliefSampler
import fr.toolmap.data.relief.ReliefTiles
import fr.toolmap.data.relief.SunParam
import fr.toolmap.data.relief.ViewParam
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Application interceptor installed on MapLibre's HTTP client (`HttpRequestUtil.setOkHttpClient`).
 *
 * For a request to [TileHost.HOST] (`/<sourceId>/<z>/<x>/<y>`), the [TileResolver] first says where the tile comes
 * from (ADR-031): the map's own tile, the tile of the map a multi-zoom level shows, or tiles of another zoom to
 * enlarge or shrink (a forced zoom, a zoom missing from the map, below its first zoom). Each real tile is then:
 * 1. answered from the [TileStore] without any network access (unless it is older than the source's
 *    `update-delay`, or its map is in [ForcedRefresh]: then it is fetched again, and still served if the server
 *    fails);
 * 2. in [OfflineMode] a miss is "no tile" (MapLibre treats a 404 as "no tile here");
 * 3. otherwise fetched from the real URL built from the AQX definition ([TileUrlBuilder]), sent with the configured
 *    Referer / User-Agent / headers / cookie, and stored when it is really an image.
 * A tile made of other tiles is drawn by the [TileComposer] and never stored.
 *
 * Every other request (style, glyphs...) goes through untouched. Synthetic answers: 400 malformed URL,
 * 404 unknown source / zoom out of range / offline miss / empty tile, 502 unusable server answer,
 * 504 network failure. Not honoured yet: [LevelDef.insecure], [LevelDef.clearColor], virtual levels.
 */
class TileInterceptor(
    private val sources: SourceLookup,
    private val store: TileStore,
    private val stats: TileStats,
    private val offline: OfflineMode,
    private val defaultUserAgent: String = DEFAULT_USER_AGENT,
    private val clock: () -> Long = System::currentTimeMillis,
    private val forcedRefresh: ForcedRefresh = ForcedRefresh(),
    private val scaling: () -> ScalingPolicy = { ScalingPolicy() },
    private val composer: TileComposer = BitmapTileComposer(),
    private val masker: ElevationMasker = BitmapElevationMasker(),
    private val blender: TileBlender = BitmapTileBlender(),
    private val demSourceId: String = DEM_SOURCE_ID,
    private val log: ((String) -> Unit)? = null,
    /** The size an image announces ([ImageBounds.of] in the app); by default nothing is known of it. */
    private val imageSize: (ByteArray) -> Pair<Int, Int>? = { null },
    /** Draws the tiles of the data layers (P41.12, ADR-171); by default they have none. */
    private val dataTiles: DataTileRenderer = DataTiles(),
    /** The sun and view layers (P41.4.4, P41.5.2), computed here from the elevations. */
    private val relief: ReliefTiles = ReliefTiles(encode = AndroidPng::encode),
) : Interceptor {
    private val rotation = ConcurrentHashMap<String, AtomicInteger>()
    private val gates = ConcurrentHashMap<String, RecentFirstGate>()
    private val resolver = TileResolver(sources::find)

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != TileHost.HOST) return chain.proceed(request)
        return try {
            tile(chain, request)
        } catch (e: RuntimeException) {
            // MapLibre asks for its tiles on OkHttp's own threads, where anything that is not an IOException stops
            // the app: what a server answers must never do that (P36 audit). The tile fails, the bug is reported.
            Problems.report("tiles.intercept", e)
            reply(request, HTTP_BAD_GATEWAY, "tile error")
        }
    }

    private fun tile(
        chain: Interceptor.Chain,
        request: Request,
    ): Response {
        // MapLibre cancels the tiles it no longer needs: a cancelled call waiting in the dispatcher costs nothing.
        chain.throwIfCanceled()

        val key =
            parse(request.url) ?: run {
                stats.record(TileOutcome.REJECTED, error = "malformed tile url ${request.url}")
                return reply(request, 400, "malformed tile url")
            }
        if (key.sourceId == ReliefTiles.SHADOW_SOURCE_ID || key.sourceId == ReliefTiles.VIEW_SOURCE_ID) {
            return reliefTile(chain, request, key)
        }
        val source =
            sources.find(key.sourceId) ?: run {
                stats.record(TileOutcome.REJECTED, key.z, error = "unknown source ${key.sourceId}")
                return reply(request, 404, "unknown source")
            }
        val query = request.url.encodedQuery
        BlendRecipe.parse(query)?.let { return blended(chain, request, key, it) }
        return layerTile(chain, request, key, source, ElevationMask.parse(query), StyleSources.dataParamsOf(query))
    }

    /** The tile of [source] in its elevation band [mask] (`null`: none), as a plain layer shows it. */
    private fun layerTile(
        chain: Interceptor.Chain,
        request: Request,
        key: TileKey,
        source: TileSource,
        mask: ElevationMask?,
        dataParams: String? = null,
    ): Response =
        if (mask != null && !mask.isWholeAt(key.z)) {
            masked(chain, request, key, source, mask, dataParams)
        } else {
            plain(chain, request, key, source, dataParams)
        }

    /**
     * A tile of a blended layer (P26): the tile of each layer of the [recipe] drawn at this zoom, read as that layer
     * shows it (store, offline mode, server, band), then drawn together by the [blender]. Without the layer's own tile
     * there is nothing to blend: no tile (the layers under it show through). Never stored.
     */
    private fun blended(
        chain: Interceptor.Chain,
        request: Request,
        key: TileKey,
        recipe: BlendRecipe,
    ): Response {
        val start = System.nanoTime()
        var failure: Response? = null
        val layers =
            recipe.partsAt(key.z).mapNotNull { part ->
                chain.throwIfCanceled()
                val source = sources.find(part.sourceId) ?: return@mapNotNull null
                val bytes =
                    layerTile(
                        chain,
                        request,
                        key.copy(sourceId = part.sourceId),
                        source,
                        LayerElevation.maskOf(part),
                        part.dataParams,
                    )
                        .use { response ->
                            if (response.isSuccessful) {
                                response.body?.bytes()?.takeIf { it.isNotEmpty() }
                            } else {
                                if (response.code != HTTP_NOT_FOUND && failure == null) {
                                    failure = reply(request, response.code, response.message)
                                }
                                null
                            }
                        }
                part to bytes
            }
        val fetched = System.nanoTime()
        if (layers.lastOrNull()?.first?.sourceId != key.sourceId || layers.last().second == null) {
            return failure ?: reply(request, HTTP_NOT_FOUND, "nothing to blend")
        }
        chain.throwIfCanceled()
        val image = blender.blend(layers) ?: return reply(request, HTTP_NOT_FOUND, "undecodable tile")
        log?.invoke(
            "blend z=${key.z} parts=${layers.size} fetch_ms=${millis(fetched - start)} " +
                "total_ms=${millis(System.nanoTime() - start)}",
        )
        stats.record(TileOutcome.COMPOSED, key.z)
        return ok(request, image, COMPOSED_CONTENT_TYPE)
    }

    /** The tile of [source] as its map draws it, before any elevation band. */
    private fun plain(
        chain: Interceptor.Chain,
        request: Request,
        key: TileKey,
        source: TileSource,
        dataParams: String? = null,
    ): Response {
        DataLayers.dataSetOf(source)?.let { return dataTile(request, key, source, it, dataParams) }
        return when (val recipe = resolver.resolve(source, key.z, key.x, key.y, scaling())) {
            TileRecipe.None -> {
                stats.record(TileOutcome.OUT_OF_RANGE, key.z)
                reply(request, 404, "zoom outside source levels")
            }

            is TileRecipe.Direct -> {
                serve(chain, request, recipe, request.tag(BulkFetch::class.java))
            }

            else -> {
                compose(chain, request, key, recipe)
            }
        }
    }

    /**
     * A tile of a data layer (P41.12, ADR-171): drawn by [dataTiles] from the data on the device, in or out of the
     * offline mode, never stored. Nothing to draw: no tile (the map under it shows through).
     */
    private fun dataTile(
        request: Request,
        key: TileKey,
        source: TileSource,
        set: DataSet,
        dataParams: String?,
    ): Response {
        if (source.levelFor(key.z) == null) {
            stats.record(TileOutcome.OUT_OF_RANGE, key.z)
            return reply(request, HTTP_NOT_FOUND, "zoom outside source levels")
        }
        val image =
            dataTiles.render(set, key.z, key.x, key.y, DataParams.parse(dataParams))
                ?: return reply(request, HTTP_NOT_FOUND, "no data here")
        stats.record(TileOutcome.COMPOSED, key.z)
        return ok(request, image, COMPOSED_CONTENT_TYPE)
    }

    /**
     * A tile of a layer drawn in an elevation band (P20). The elevation tile under it (`terrarium`, at most zoom
     * [DemWindow.MAX_DEM_ZOOM], read like any tile: store, offline mode, server) says whether the band covers none of
     * it (no tile: nothing to read), all of it (the plain tile, untouched) or part of it (the plain tile cut out along
     * the contour, never stored). Without the elevations (offline and not stored), the layer shows nothing here.
     */
    private fun masked(
        chain: Interceptor.Chain,
        request: Request,
        key: TileKey,
        source: TileSource,
        mask: ElevationMask,
        dataParams: String? = null,
    ): Response {
        val start = System.nanoTime()
        val demSource = sources.find(demSourceId) ?: return plain(chain, request, key, source, dataParams)
        val window = DemWindow.of(key.z, key.x, key.y)
        var failure: Response? = null
        val dem =
            masker.dem("${window.demZ}/${window.demX}/${window.demY}", isCancelled = { chain.call().isCanceled() }) {
                val leaf = resolver.resolve(demSource, window.demZ, window.demX, window.demY, ScalingPolicy.OFF)
                if (leaf !is TileRecipe.Direct) {
                    null
                } else {
                    serve(chain, request, leaf).use { response ->
                        if (response.isSuccessful) {
                            response.body?.bytes()?.takeIf { it.isNotEmpty() }
                        } else {
                            if (response.code !=
                                HTTP_NOT_FOUND
                            ) {
                                failure = reply(request, response.code, response.message)
                            }
                            null
                        }
                    }
                }
            } ?: return failure ?: reply(request, HTTP_NOT_FOUND, "no elevation here")
        val demReady = System.nanoTime()
        val (low, high) = MaskRaster.range(dem.elevations, dem.size, window)
        val coverage = mask.coverage(low, high)
        if (coverage == ElevationMask.Coverage.NONE) {
            stats.record(TileOutcome.MASKED, key.z)
            log?.invoke("mask z=${key.z} coverage=none dem_ms=${millis(demReady - start)}")
            return reply(request, HTTP_NOT_FOUND, "outside the elevation band")
        }
        chain.throwIfCanceled()
        val tile = plain(chain, request, key, source, dataParams)
        if (coverage == ElevationMask.Coverage.ALL || !tile.isSuccessful) {
            log?.invoke(
                "mask z=${key.z} coverage=${coverage.name.lowercase()} total_ms=${millis(System.nanoTime() - start)}",
            )
            return tile
        }
        val bytes = tile.use { it.body?.bytes() }?.takeIf { it.isNotEmpty() }
        val tileReady = System.nanoTime()
        chain.throwIfCanceled()
        val image = bytes?.let { masker.mask(it, dem, window, mask) }
        val demMs = millis(demReady - start)
        val tileMs = millis(tileReady - demReady)
        log?.invoke(
            "mask z=${key.z} coverage=part dem_ms=$demMs tile_ms=$tileMs total_ms=${millis(System.nanoTime() - start)}",
        )
        if (image == null) return reply(request, HTTP_NOT_FOUND, "undecodable tile")
        stats.record(TileOutcome.MASKED, key.z)
        return ok(request, image, COMPOSED_CONTENT_TYPE)
    }

    /**
     * A tile of the sun or view layer (spec § 6.2, § 7.1): computed from the elevation tiles (`terrarium`), each read
     * like any tile (store, offline mode, server) and decoded once into the masker's memory. Never stored.
     */
    private fun reliefTile(
        chain: Interceptor.Chain,
        request: Request,
        key: TileKey,
    ): Response {
        val start = System.nanoTime()
        val demSource = sources.find(demSourceId) ?: return reply(request, HTTP_NOT_FOUND, "no elevation source")
        val sampler =
            DemReliefSampler(masker, isCancelled = { chain.call().isCanceled() }) { z, x, y ->
                chain.throwIfCanceled()
                val leaf = resolver.resolve(demSource, z, x, y, ScalingPolicy.OFF)
                if (leaf !is TileRecipe.Direct) {
                    null
                } else {
                    serve(chain, request, leaf).use { response ->
                        if (response.isSuccessful) response.body?.bytes()?.takeIf { it.isNotEmpty() } else null
                    }
                }
            }
        val result =
            if (key.sourceId == ReliefTiles.SHADOW_SOURCE_ID) {
                val sun =
                    SunParam.parse(request.url.queryParameter("sun")) ?: return reply(request, 400, "malformed sun")
                relief.shadow(key.z, key.x, key.y, sun, sampler)
            } else {
                val param = ViewParam.parse(request.url) ?: return reply(request, 400, "malformed view")
                relief.view(key.z, key.x, key.y, param, sampler)
            }
        log?.invoke("relief ${key.sourceId} z=${key.z} total_ms=${millis(System.nanoTime() - start)}")
        return when (result) {
            is ReliefTiles.Result.Png -> {
                stats.record(TileOutcome.COMPOSED, key.z)
                ok(request, result.bytes, COMPOSED_CONTENT_TYPE)
            }

            ReliefTiles.Result.Empty -> {
                reply(request, HTTP_NOT_FOUND, "nothing to draw")
            }

            ReliefTiles.Result.Missing -> {
                reply(request, HTTP_NOT_FOUND, "elevations missing")
            }
        }
    }

    private fun millis(nanos: Long): String = "%.1f".format(java.util.Locale.ROOT, nanos / 1_000_000.0)

    /**
     * A call MapLibre cancelled (its tile left the screen) stops here, before more tiles are read, decoded, cut out,
     * blended or composed for nothing (P36 review); the store and the gate already stop a download, not this work.
     */
    private fun Interceptor.Chain.throwIfCanceled() {
        if (call().isCanceled()) throw IOException("Canceled")
    }

    /** A tile built from other tiles: each one is read like a tile of its own map, then they are drawn together. */
    private fun compose(
        chain: Interceptor.Chain,
        request: Request,
        key: TileKey,
        recipe: TileRecipe,
    ): Response {
        var failure: Response? = null
        val image =
            composer.compose(recipe) { leaf ->
                chain.throwIfCanceled()
                serve(chain, request, leaf).use { response ->
                    if (response.isSuccessful) {
                        response.body?.bytes()?.takeIf { it.isNotEmpty() }
                    } else {
                        if (response.code != HTTP_NOT_FOUND &&
                            failure == null
                        ) {
                            failure = reply(request, response.code, response.message)
                        }
                        null
                    }
                }
            }
        if (image != null) {
            stats.record(TileOutcome.COMPOSED, key.z)
            return ok(request, image, COMPOSED_CONTENT_TYPE)
        }
        // Nothing to draw: a server or network failure is reported as such (MapLibre retries it), otherwise no tile.
        return failure ?: reply(request, HTTP_NOT_FOUND, "no tile to compose")
    }

    /** One real tile: [leaf] of its own map, from the store or the server. */
    private fun serve(
        chain: Interceptor.Chain,
        request: Request,
        leaf: TileRecipe.Direct,
        bulk: BulkFetch? = null,
    ): Response {
        val source = leaf.source
        val level = leaf.level
        val key = TileKey(source.id, leaf.tile.z, leaf.tile.x, leaf.tile.y)

        // A zone download has just checked that the tile is not stored (ADR-058): no second look, and no writing here.
        val stored = if (bulk != null) null else store.get(key)
        // AQX <update-delay>: an expired tile is fetched again, but kept as a fallback if the server fails.
        // A map the user asked to refresh this session counts as expired, once per tile.
        val forceNow = bulk == null && forcedRefresh.shouldRefresh(key)
        val stale = stored != null && (forceNow || stored.isStale(clock(), UpdateDelay.toMillis(level.updateDelay)))
        if (stored != null && (!stale || offline.isOffline())) {
            stats.record(TileOutcome.STORE_HIT, key.z)
            return ok(request, stored.bytes, stored.contentType)
        }
        if (offline.isOffline() || level.isLocalOnly) {
            // Local-only sources (imported .mbtiles) have no server to ask: a miss is simply "no tile here".
            stats.record(TileOutcome.OFFLINE_MISS, key.z)
            return reply(request, 404, "offline: tile not stored")
        }

        val index = rotation.getOrPut(source.id) { AtomicInteger() }.getAndIncrement()
        val realUrl =
            try {
                TileUrlBuilder(source).build(level, key.z, key.x, key.y, index)
            } catch (e: TileUrlException) {
                // The URL template comes from the map's definition (an imported or typed AQX): its fault, not a bug.
                Problems.expected("tiles.url.build", e, "source" to source.id, "z" to key.z)
                stats.record(TileOutcome.REJECTED, key.z, error = e.message)
                return reply(request, 502, "bad url template")
            }
        val outgoing =
            buildRequest(realUrl, level) ?: run {
                stats.record(TileOutcome.REJECTED, key.z, url = realUrl, error = "invalid request for $realUrl")
                return reply(request, 502, "invalid tile request")
            }
        val response = download(chain, request, outgoing, key, source.id, level, bulk, stored)
        if (stored != null && !response.isSuccessful) {
            response.close()
            stats.record(TileOutcome.STORE_HIT, key.z)
            return ok(request, stored.bytes, stored.contentType)
        }
        return response
    }

    private fun download(
        chain: Interceptor.Chain,
        original: Request,
        outgoing: Request,
        key: TileKey,
        sourceId: String,
        level: LevelDef,
        bulk: BulkFetch?,
        stored: StoredTile?,
    ): Response {
        val url = outgoing.url.toString()
        // AQX <max-threads>: at most N simultaneous downloads per source (tile servers' usage policies). The newest
        // request goes first, and a cancelled one leaves the queue without a request (ADR-058).
        val gate = gates.getOrPut("$sourceId#${level.maxThreads}") { RecentFirstGate(level.maxThreads) }
        when (gate.acquire(TimeUnit.SECONDS.toNanos(GATE_TIMEOUT_SECONDS)) { chain.call().isCanceled() }) {
            RecentFirstGate.Outcome.ACQUIRED -> {
                Unit
            }

            RecentFirstGate.Outcome.CANCELLED -> {
                throw IOException("Canceled")
            }

            RecentFirstGate.Outcome.TIMED_OUT -> {
                stats.record(TileOutcome.NETWORK_ERROR, key.z, url, error = "too many simultaneous downloads")
                return reply(original, 504, "busy")
            }
        }
        try {
            // Several displayed tiles may share one real tile (a forced or completed zoom, ADR-031): one of them may
            // have stored it while this one waited for its turn. Read the store again before asking the server
            // (P36 review: a z18 screen of a z16 map asked the same tile up to 16 times).
            if (bulk == null) {
                val fresh = store.get(key)
                if (fresh != null && (stored == null || fresh.storedAtMillis > stored.storedAtMillis)) {
                    stats.record(TileOutcome.STORE_HIT, key.z)
                    return ok(original, fresh.bytes, fresh.contentType)
                }
            }
            val response =
                try {
                    chain.proceed(outgoing)
                } catch (e: IOException) {
                    if (chain.call().isCanceled()) throw e
                    return networkFailure(original, key, url, e)
                }
            if (!response.isSuccessful) {
                stats.record(TileOutcome.HTTP_ERROR, key.z, url, httpCode = response.code)
                return response
            }
            val read =
                try {
                    // Read up to a size no tile has: the answer may be compressed, and a megabyte sent by the server
                    // can be a gigabyte once OkHttp has inflated it (P36 audit).
                    val source = response.body?.source()
                    when {
                        source == null -> ByteArray(0)
                        source.request(MAX_TILE_BYTES + 1) -> null
                        else -> source.readByteArray()
                    }
                } catch (e: IOException) {
                    if (chain.call().isCanceled()) throw e
                    return networkFailure(original, key, url, e)
                } finally {
                    response.close()
                }
            val declared = response.header("Content-Type")
            val bytes = read ?: ByteArray(0)
            return when {
                read == null || isHugeImage(bytes) -> {
                    stats.record(TileOutcome.REJECTED, key.z, url, response.code, "tile too large")
                    reply(original, HTTP_BAD_GATEWAY, "server answer is not an image")
                }

                bytes.isEmpty() -> {
                    stats.record(TileOutcome.HTTP_ERROR, key.z, url, httpCode = response.code, error = "empty tile")
                    reply(original, 404, "empty tile")
                }

                !isTileContentType(declared) -> {
                    stats.record(TileOutcome.REJECTED, key.z, url, response.code, "not an image: $declared")
                    reply(original, HTTP_BAD_GATEWAY, "server answer is not an image")
                }

                else -> {
                    // Kept and given back with a plain media type: the header of the server, with its parameters and
                    // whatever characters it holds, is not one OkHttp accepts in an answer.
                    val contentType = plainMediaType(declared) ?: MbTilesFile.contentTypeOf(bytes)
                    val tile = StoredTile(bytes, contentType ?: DEFAULT_CONTENT_TYPE)
                    if (bulk != null) bulk.sink(key, tile) else store.put(key, tile)
                    stats.record(TileOutcome.NETWORK_OK, key.z, url, httpCode = response.code)
                    ok(original, bytes, contentType)
                }
            }
        } finally {
            gate.release()
        }
    }

    private fun networkFailure(
        original: Request,
        key: TileKey,
        url: String,
        e: IOException,
    ): Response {
        stats.record(TileOutcome.NETWORK_ERROR, key.z, url, error = "${e.javaClass.simpleName}: ${e.message}")
        return reply(original, 504, "network error")
    }

    private fun buildRequest(
        url: String,
        level: LevelDef,
    ): Request? {
        val httpUrl = url.toHttpUrlOrNull() ?: return null
        return try {
            Request
                .Builder()
                .url(httpUrl)
                .get()
                .header("User-Agent", level.userAgent ?: defaultUserAgent)
                .header("Accept", "image/*,*/*;q=0.8")
                .apply {
                    level.referer?.let { header("Referer", it) }
                    level.headers.forEach { (name, value) -> header(name, value) }
                    level.cookie?.let { header("Cookie", it) }
                }.build()
        } catch (e: IllegalArgumentException) {
            // An illegal character in a header name or value of the map's definition (imported or typed). OkHttp's
            // message ends with the value itself (a key, maybe): only the part before it is logged.
            Problems.expected("tiles.request.headers", IllegalArgumentException(e.message?.substringBefore(": ")))
            null
        }
    }

    private fun parse(url: HttpUrl): TileKey? {
        val segments = url.pathSegments
        if (segments.size != SEGMENTS) return null
        val z = segments[1].toIntOrNull() ?: return null
        val x = segments[2].toIntOrNull() ?: return null
        val y = segments[3].toIntOrNull() ?: return null
        if (segments[0].isEmpty() || z !in 0..MAX_ZOOM || x < 0 || y < 0) return null
        return TileKey(segments[0], z, x, y)
    }

    /** `type/subtype` in plain characters, without the parameters; `null` when the header is not that. */
    private fun plainMediaType(header: String?): String? =
        header?.substringBefore(';')?.trim()?.lowercase(java.util.Locale.ROOT)?.takeIf(MEDIA_TYPE::matches)

    /** An image whose sides, read from its first bytes, are far beyond a tile's: decoding it would take gigabytes. */
    private fun isHugeImage(bytes: ByteArray): Boolean =
        imageSize(bytes)?.let { (width, height) -> width > MAX_TILE_SIDE || height > MAX_TILE_SIDE } ?: false

    private fun isTileContentType(contentType: String?): Boolean {
        val type = contentType?.substringBefore(';')?.trim()?.lowercase() ?: return true
        return type.startsWith("image/") || type == "application/octet-stream"
    }

    private fun ok(
        request: Request,
        bytes: ByteArray,
        contentType: String?,
    ): Response =
        Response
            .Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            // Also for a tile stored with the header of its server as it came (before 0.4.219).
            .header("Content-Type", plainMediaType(contentType) ?: DEFAULT_CONTENT_TYPE)
            .body(bytes.toResponseBody((plainMediaType(contentType) ?: DEFAULT_CONTENT_TYPE).toMediaTypeOrNull()))
            .build()

    private fun reply(
        request: Request,
        code: Int,
        message: String,
    ): Response =
        Response
            .Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(message)
            .body(ByteArray(0).toResponseBody(null))
            .build()

    companion object {
        const val DEFAULT_USER_AGENT = "ToolMap/0.1 (+https://github.com/JRRocks/ToolMap)"
        private const val DEFAULT_CONTENT_TYPE = "application/octet-stream"
        private const val SEGMENTS = 4
        private const val MAX_ZOOM = 30
        private const val GATE_TIMEOUT_SECONDS = 30L
        private const val HTTP_NOT_FOUND = 404
        private const val HTTP_BAD_GATEWAY = 502

        /** More than any tile weighs (the largest ones, 512 px photos, are a few hundred kilobytes). */
        private const val MAX_TILE_BYTES = 4L * 1024 * 1024

        /** More than any tile measures (256 or 512 px, 1024 at most). */
        private const val MAX_TILE_SIDE = 4096
        private val MEDIA_TYPE = Regex("[a-z0-9!#&^_.+-]+/[a-z0-9!#&^_.+-]+")
        private const val COMPOSED_CONTENT_TYPE = "image/png"

        /** The elevation map the bands of the layers are read from (`builtin-sources.aqx`). */
        const val DEM_SOURCE_ID = LayerElevation.DEM_SOURCE_ID
    }
}
