package fr.toolmap.data.avalanche

import fr.toolmap.core.avalanche.BulletinRead
import fr.toolmap.core.avalanche.BulletinReader
import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** Bulletins and counters shared by the P41 battery around the bulletin cache (2026-12-20). */
internal object BulletinFixtures {
    /**
     * A bulletin of [massif] valid from 8 to 9 Dec. 2026 (16:00, French time); [tag] goes in its name (`MASSIF`) so that a
     * test knows which file a parse read; [filler] makes it as big as wanted.
     */
    fun xml(
        massif: Int,
        risk: Int = 3,
        tag: String = "M$massif",
        filler: String = "",
    ): ByteArray =
        """<?xml version="1.0" encoding="UTF-8"?>
        <BULLETINS_NEIGE_AVALANCHE ID="$massif" MASSIF="$tag" DATEBULLETIN="2026-12-08T16:00:00"
           DATEVALIDITE="2026-12-09T16:00:00"><CARTOUCHERISQUE><RISQUE RISQUE1="$risk" RISQUEMAXI="$risk"/>
           <RESUME>$filler</RESUME></CARTOUCHERISQUE></BULLETINS_NEIGE_AVALANCHE>""".toByteArray()
}

/** A reader that counts its parses, in all and by the massif name each bulletin read carries. */
internal class CountingReader : (ByteArray) -> BulletinRead {
    val total = AtomicInteger()
    val byTag = ConcurrentHashMap<String, AtomicInteger>()

    /** Called with the bytes before each parse (a test deletes or changes a file there). */
    @Volatile
    var before: (ByteArray) -> Unit = {}

    override fun invoke(bytes: ByteArray): BulletinRead {
        before(bytes)
        total.incrementAndGet()
        val read = BulletinReader.read(bytes)
        if (read is BulletinRead.Read) {
            byTag.computeIfAbsent(read.bulletin.massifName) {
                AtomicInteger()
            }.incrementAndGet()
        }
        return read
    }
}

/** Catches every problem reported while installed, from any thread. */
internal class ProblemCatcher : AutoCloseable {
    private val previous = Problems.sink
    val all: MutableList<Problem> = Collections.synchronizedList(ArrayList())

    init {
        Problems.sink = Problems.Sink { all.add(it) }
    }

    fun bugs(): List<Problem> = synchronized(all) { all.filter { !it.expected } }

    fun expected(): List<Problem> = synchronized(all) { all.filter { it.expected } }

    override fun close() {
        Problems.sink = previous
    }
}
