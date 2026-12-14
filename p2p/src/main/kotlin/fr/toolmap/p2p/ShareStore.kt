package fr.toolmap.p2p

import fr.toolmap.core.p2p.GroupPoint
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.ShareState
import fr.toolmap.core.p2p.WireException
import fr.toolmap.core.problem.catchExpected
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.util.Base64

/**
 * The one file keeping the sharing settings and the group key between launches. Written atomically so that a kill in
 * the middle of a save leaves the previous version; a damaged file reads as "defaults, no group".
 */
class ShareStore(
    private val file: File,
) {
    fun read(): ShareState =
        catchExpected("share.store.read", IOException::class) { file.takeIf { it.isFile }?.readText(Charsets.UTF_8) }
            .getOrNull()
            ?.let(ShareState::fromJson)
            ?: ShareState()

    private val seqFile = File(file.parentFile, file.name.substringBeforeLast('.') + ".seq")

    /**
     * The last message number kept by [writeSeq], or `null` (P21.5 m). A missing file is the usual case before the
     * first [writeSeq]; a file that does not hold a number is damaged, which is reported.
     */
    fun readSeq(): Long? =
        catchExpected("share.store.read_seq", IOException::class) {
            seqFile.takeIf { it.isFile }?.readText()?.trim()?.toLong()
        }.getOrNull()

    /** Keeps the last message number used, so that the next process starts above it (P21.5 m). */
    fun writeSeq(seq: Long) {
        catchExpected("share.store.write_seq", IOException::class) {
            // Atomic like the others: a process killed while writing must not leave an empty number behind.
            writeAtomically(seqFile, seq.toString())
        }
    }

    private val pointsFile = File(file.parentFile, file.name.substringBeforeLast('.') + ".points.json")

    /**
     * The points of the group kept by [writePoints] (P27.2); none when the file is missing (no point kept) or damaged
     * (reported).
     */
    fun readPoints(): List<GroupPoint> =
        catchExpected("share.store.read_points", IOException::class) {
            if (pointsFile.isFile) {
                POINTS_JSON.decodeFromString(POINTS, pointsFile.readText(Charsets.UTF_8))
            } else {
                emptyList()
            }
        }.getOrDefault(emptyList())

    /** Keeps the points of the group, tombstones included, so that a new process gives them to the next links. */
    fun writePoints(points: List<GroupPoint>) {
        catchExpected("share.store.write_points", IOException::class) {
            if (points.isEmpty()) {
                pointsFile.delete()
            } else {
                writeAtomically(pointsFile, POINTS_JSON.encodeToString(POINTS, points))
            }
        }
    }

    private val outingsFile = File(file.parentFile, file.name.substringBeforeLast('.') + ".outings.json")

    /** The outings entrusted to a watcher (P41.8) kept by [writeOutings]; none when missing or damaged (reported). */
    fun readOutings(): List<Outing> =
        catchExpected(
            "share.store.read_outings",
            IOException::class,
            WireException::class,
            IllegalArgumentException::class,
        ) {
            if (outingsFile.isFile) {
                POINTS_JSON.decodeFromString(OUTINGS, outingsFile.readText(Charsets.UTF_8)).map {
                    Outing.fromBytes(Base64.getDecoder().decode(it))
                }
            } else {
                emptyList()
            }
        }.getOrDefault(emptyList())

    /** Keeps the outings, closed ones included until they are forgotten, for the next process (§ 4.5). */
    fun writeOutings(outings: List<Outing>) {
        catchExpected("share.store.write_outings", IOException::class) {
            if (outings.isEmpty()) {
                outingsFile.delete()
            } else {
                val encoded = outings.map { Base64.getEncoder().encodeToString(it.toBytes()) }
                writeAtomically(outingsFile, POINTS_JSON.encodeToString(OUTINGS, encoded))
            }
        }
    }

    fun write(state: ShareState) {
        writeAtomically(file, state.toJson())
    }

    /**
     * Writes [target] whole or not at all. Each write has its own temporary file: the controller writes the points from
     * several threads, and with one shared temporary name a write could rename the other's file or delete the target
     * (P36 review).
     */
    private fun writeAtomically(
        target: File,
        text: String,
    ) {
        val dir = checkNotNull(target.parentFile) { "no folder for ${target.name}" }
        dir.mkdirs()
        val temp = File.createTempFile(target.name, ".tmp", dir)
        try {
            temp.writeText(text, Charsets.UTF_8)
            if (!temp.renameTo(target)) {
                target.delete()
                check(temp.renameTo(target)) { "Cannot write ${target.name}" }
            }
        } finally {
            if (temp.exists()) temp.delete()
        }
    }

    private companion object {
        val POINTS = ListSerializer(GroupPoint.serializer())
        val POINTS_JSON = Json { ignoreUnknownKeys = true }
        val OUTINGS = ListSerializer(String.serializer())
    }
}
