package fr.toolmap.data.tutorial

import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.tutorial.TutorialAssets
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Downloads the illustrations of the tutorial one at a time, in the order of the steps (P41.17.4,
 * `docs/specs/first-launch.md` § 3.4), into [dir] (`cacheDir/tuto`), and deletes them when the tutorial ends.
 * A network failure or a truncated file is expected (the step goes without its picture); a file of the right size
 * whose SHA-256 is wrong is a publication bug, reported, and the file deleted.
 */
class TutorialDownloader(
    client: OkHttpClient,
    private val dir: File,
    private val urlOf: (TutorialAssets.Asset) -> String = { TutorialAssets.url(it) },
) {
    private val client =
        client
            .newBuilder()
            .callTimeout(TutorialAssets.TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

    /** The file of [asset] once it is downloaded and checked, or `null` (the step goes without its picture). */
    fun fetch(asset: TutorialAssets.Asset): File? {
        val target = File(dir, asset.name)
        if (target.isFile && TutorialAssets.check(target.readBytes(), asset) == TutorialAssets.Check.OK) return target
        val bytes =
            catchExpected("tutorial.download", IOException::class) {
                val request = Request.Builder().url(urlOf(asset)).build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                    response.body?.bytes() ?: throw IOException("no body")
                }
            }.getOrNull() ?: return null
        return when (TutorialAssets.check(bytes, asset)) {
            TutorialAssets.Check.OK -> {
                catchExpected("tutorial.download.write", IOException::class) {
                    dir.mkdirs()
                    target.writeBytes(bytes)
                    target
                }.getOrNull()
            }

            TutorialAssets.Check.TRUNCATED -> {
                Problems.expected(
                    "tutorial.download",
                    IOException("truncated"),
                    "size" to bytes.size,
                    "expected" to asset.size,
                )
                null
            }

            TutorialAssets.Check.WRONG_HASH -> {
                Problems.unexpected("tutorial.asset", "wrong SHA-256", "file" to asset.name)
                target.delete()
                null
            }
        }
    }

    /** Every file of [queue], in its order; the ones that could not be had are left out. */
    fun fetchAll(queue: List<TutorialAssets.Asset>): Map<String, File> =
        queue.mapNotNull { asset -> fetch(asset)?.let { asset.name to it } }.toMap()

    /** Deletes the folder: at « Terminer », « Passer le tuto », and at any start that does not show the tutorial. */
    fun clear() = clear(dir)

    companion object {
        /** The folder of the illustrations, in the app's cache. */
        fun folder(cacheDir: File): File = File(cacheDir, "tuto")

        /** Deletes [dir] and what it holds; nothing to do when it is not there. */
        fun clear(dir: File) {
            if (dir.exists() && !dir.deleteRecursively()) {
                Problems.expected("tutorial.clear", IOException("not deleted"))
            }
        }
    }
}
