package fr.toolmap.data.datasets

import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.network.AntennaSite
import fr.toolmap.core.network.CoverageScan
import fr.toolmap.core.network.CoverageTile
import fr.toolmap.core.network.LevelTileCodec
import fr.toolmap.core.network.LevelTileFormatException
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefSampler
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.LocalDate

/**
 * The levels computed by the « Calculé » mode (P41.12.4, spec § 4.4), kept in `datasets/reseau/12/<x>/<y>.niv`
 * ([LevelTileCodec]), with the date of the file of the ANFR they come from (`date.txt`): « Mettre à jour » and the age
 * of the data (P41.12.6) read it.
 */
class NetworkLevelStore(
    dir: File,
) {
    private val root = File(dir, FOLDER)

    private fun fileOf(
        x: Int,
        y: Int,
    ) = File(root, "${CoverageScan.ZOOM}/$x/$y$SUFFIX")

    fun has(
        x: Int,
        y: Int,
    ): Boolean = fileOf(x, y).isFile

    /** The tile ([x], [y]), `null` when it was not computed or does not read (then reported and forgotten). */
    fun get(
        x: Int,
        y: Int,
    ): CoverageTile? {
        val file = fileOf(x, y)
        if (!file.isFile) return null
        return try {
            LevelTileCodec.decode(x, y, file.readBytes())
        } catch (e: IOException) {
            Problems.expected("network.levels.read", e)
            null
        } catch (e: LevelTileFormatException) {
            Problems.report("network.levels.format", e)
            file.delete()
            null
        }
    }

    /** Keeps [tile], written whole or not at all. @throws IOException */
    fun put(tile: CoverageTile) {
        val file = fileOf(tile.x, tile.y)
        file.parentFile?.mkdirs()
        val part = File(file.parentFile, file.name + ".part")
        part.writeBytes(LevelTileCodec.encode(tile))
        try {
            // Not File.renameTo: on Windows (the unit tests of a workstation) it refuses to replace an existing file.
            Files.move(
                part.toPath(),
                file.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        } catch (e: IOException) {
            part.delete()
            throw IOException("level tile not moved into place", e)
        }
    }

    /** The date of the file of the ANFR of the levels kept, `null` before any computation. */
    fun fileDate(): LocalDate? =
        File(root, DATE).takeIf { it.isFile }?.readText()?.trim()?.let {
            try {
                LocalDate.parse(it)
            } catch (e: java.time.format.DateTimeParseException) {
                Problems.expected("network.levels.date", e)
                null
            }
        }

    /** @throws IOException */
    fun setFileDate(date: LocalDate) {
        root.mkdirs()
        File(root, DATE).writeText(date.toString())
    }

    fun bytes(): Long = root.walkTopDown().filter { it.isFile }.sumOf { it.length() }

    /**
     * Forgets the tiles written before [before] that [keep] does not hold (spec § 3.3, choix par défaut): computed out
     * of a saved zone, levels are a cache, like the quiet zones; those of a removed zone go after the same delay, so
     * that « Annuler » of the removal finds them. Returns how many were forgotten.
     */
    fun purge(
        before: Long,
        keep: (x: Int, y: Int) -> Boolean,
    ): Int {
        var forgotten = 0
        for (column in File(root, "${CoverageScan.ZOOM}").listFiles().orEmpty()) {
            val x = column.name.toIntOrNull() ?: continue
            for (file in column.listFiles().orEmpty()) {
                val y = file.name.removeSuffix(SUFFIX).takeIf { file.name.endsWith(SUFFIX) }?.toIntOrNull() ?: continue
                if (file.lastModified() < before && !keep(x, y) && file.delete()) forgotten++
            }
        }
        return forgotten
    }

    private companion object {
        const val FOLDER = "reseau"
        const val DATE = "date.txt"
        const val SUFFIX = ".niv"
    }
}

/**
 * The computation of the « Calculé » mode over a zone (P41.12.4): the tiles of [CoverageScan.ZOOM] that cover it, from
 * the antennas around it ([sites], up to [CoverageScan.MARGIN_M]) and the relief of [relief], kept in [store].
 */
class NetworkCompute(
    private val sites: (LonLatBox) -> List<AntennaSite>,
    private val relief: () -> ReliefSampler,
    private val store: NetworkLevelStore,
) {
    /** What a computation did: tiles computed, sites read. */
    data class Outcome(
        val tiles: Int,
        val sites: Int,
    )

    /**
     * Computes the tiles of [box] not yet kept (all of them when [again]), with the antennas of the file of [fileDate];
     * [progress] is told each tile done out of all. Stops between two tiles when [isCancelled]. @throws IOException
     */
    fun compute(
        box: LonLatBox,
        fileDate: LocalDate,
        today: LocalDate,
        again: Boolean = false,
        isCancelled: () -> Boolean = { false },
        progress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ): Outcome {
        val (xs, ys) = CoverageScan.tilesOf(box)
        val wanted = xs.flatMap { x -> ys.map { y -> x to y } }.filter { (x, y) -> again || !store.has(x, y) }
        if (wanted.isEmpty()) return Outcome(0, 0)
        val around = sites(CoverageScan.sitesBox(box))
        val grid = ReliefGrid(relief())
        wanted.forEachIndexed { i, (x, y) ->
            if (isCancelled()) return Outcome(i, around.size)
            store.put(CoverageScan.scan(grid, around, x, y, today))
            progress(i + 1, wanted.size)
        }
        store.setFileDate(fileDate)
        return Outcome(wanted.size, around.size)
    }
}
