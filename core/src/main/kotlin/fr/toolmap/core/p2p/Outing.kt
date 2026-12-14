package fr.toolmap.core.p2p

import fr.toolmap.core.geo.LonLat

/** What the walker says of the outing (docs/specs/sortie.md § 4.5). */
enum class WalkerState(
    val code: Int,
) {
    ONGOING(0),
    FINISHED(1),
    CANCELLED(2),
    ;

    companion object {
        fun of(code: Int) = entries.firstOrNull { it.code == code } ?: ONGOING
    }
}

/** What the watcher says of the outing. */
enum class WatcherState(
    val code: Int,
) {
    NONE(0),
    RANG(1),
    HANDLING(2),
    FINISHED(3),
    DECLINED(4),
    ;

    companion object {
        fun of(code: Int) = entries.firstOrNull { it.code == code } ?: NONE
    }
}

/** Whether the watcher's alarm is exact (`setAlarmClock`) or approximate (no exact-alarm permission). */
enum class AlarmKind(
    val code: Int,
) {
    NONE(0),
    EXACT(1),
    APPROXIMATE(2),
    ;

    companion object {
        fun of(code: Int) = entries.firstOrNull { it.code == code } ?: NONE
    }
}

/** The drawn way of an outing: none, the objective of « Aller vers », or a line packed by [GroupShape.packTrack]. */
sealed interface OutingWay {
    data object None : OutingWay

    data class Target(
        val at: LonLat,
    ) : OutingWay

    class Line(
        val packed: ByteArray,
    ) : OutingWay {
        fun segments(): List<List<LonLat>> = GroupShape.unpackTrack(packed)

        override fun equals(other: Any?) = other is Line && packed.contentEquals(other.packed)

        override fun hashCode() = packed.contentHashCode()
    }
}

/**
 * An outing entrusted to a watcher (P41.8, docs/specs/sortie.md § 4.5): frame `OUTING` (17), kept on the coordination
 * server like a point of the group. Two authors: the walker writes the first half and raises [walkerRev], the watcher
 * the second half and raises [watcherRev]; [merge] takes each half at its highest revision.
 */
data class Outing(
    /** Chosen at random by the walker. */
    val id: Long,
    val walker: Long,
    val watcher: Long,
    val walkerRev: Long,
    val createdSec: Long,
    val startSec: Long,
    val returnSec: Long,
    val marginMin: Int,
    val walkerState: WalkerState = WalkerState.ONGOING,
    /** Choice 11 A: the other members ring 15 min after the watcher unless someone answered. */
    val warnGroup: Boolean = true,
    val startLat: Double,
    val startLon: Double,
    /** `TrackActivity.ordinal + 1`, 0 when none. */
    val activity: Int = 0,
    /** 0 when not said. */
    val persons: Int = 0,
    val wayText: String = "",
    val way: OutingWay = OutingWay.None,
    val rescueText: String = "",
    /** The name of the start, read from the walker's nearest waypoint (`StartPlace`); empty when none. */
    val startName: String = "",
    val watcherRev: Long = 0,
    /** Epoch seconds the watcher's alarm is set for, 0 while it is not. */
    val alarmSec: Long = 0,
    val alarmKind: AlarmKind = AlarmKind.NONE,
    val watcherState: WatcherState = WatcherState.NONE,
    val watcherStateSec: Long = 0,
) {
    /** Finished (by either side) or cancelled: final, kept 24 h then forgotten. */
    val closed: Boolean
        get() =
            walkerState != WalkerState.ONGOING || watcherState == WatcherState.FINISHED

    /** The second at which the alarm rings: return time plus the margin. */
    val alarmDueSec: Long get() = returnSec + marginMin * 60L

    /** When every phone and the server forget it: 24 h after [closedAtSec], or 7 days after an alarm that rang. */
    fun forgetAtSec(closedAtSec: Long?): Long? =
        when {
            closedAtSec != null -> {
                closedAtSec + CLOSED_KEEP_S
            }

            watcherState == WatcherState.RANG || watcherState == WatcherState.HANDLING -> {
                (watcherStateSec.takeIf { it > 0 } ?: alarmDueSec) + RANG_KEEP_S
            }

            else -> {
                null
            }
        }

    internal fun write(w: ByteWriter) {
        w.u64(id).u64(walker).u64(watcher).u32(walkerRev)
        w.u32(createdSec).u32(startSec).u32(returnSec).u16(marginMin.coerceIn(0, 0xFFFF))
        w.u8(walkerState.code).u8(if (warnGroup) FLAG_WARN_GROUP else 0)
        w.i32(Math.round(startLat * COORD_SCALE).toInt()).i32(Math.round(startLon * COORD_SCALE).toInt())
        w.u8(activity.coerceIn(0, 0xFF)).u8(persons.coerceIn(0, 0xFF))
        w.longStr(wayText, MAX_WAY_TEXT)
        when (val way = way) {
            OutingWay.None -> {
                w.u8(WAY_NONE)
            }

            is OutingWay.Target -> {
                w.u8(WAY_POINT).i32(Math.round(way.at.lat * COORD_SCALE).toInt())
                    .i32(Math.round(way.at.lon * COORD_SCALE).toInt())
            }

            is OutingWay.Line -> {
                w.u8(WAY_LINE).u16(way.packed.size).bytes(way.packed)
            }
        }
        w.longStr(rescueText, MAX_RESCUE_TEXT)
        w.longStr(startName, MAX_START_NAME)
        w.u32(watcherRev).u32(alarmSec).u8(alarmKind.code).u8(watcherState.code).u32(watcherStateSec)
    }

    /** The outing alone, as the frame carries it, to keep it between launches ([fromBytes] reads it back). */
    fun toBytes(): ByteArray = ByteWriter().also(::write).toByteArray()

    companion object {
        /** Reads what [toBytes] wrote; throws [WireException] on damaged bytes. */
        fun fromBytes(bytes: ByteArray): Outing = read(ByteReader(bytes))

        const val MAX_WAY_TEXT = 500
        const val MAX_RESCUE_TEXT = 300
        const val MAX_START_NAME = 60
        const val CLOSED_KEEP_S = 24 * 3600L
        const val RANG_KEEP_S = 7 * 24 * 3600L
        private const val COORD_SCALE = 1e7
        private const val FLAG_WARN_GROUP = 1
        private const val WAY_NONE = 0
        private const val WAY_POINT = 1
        private const val WAY_LINE = 2

        internal fun read(r: ByteReader): Outing {
            val id = r.u64()
            val walker = r.u64()
            val watcher = r.u64()
            val walkerRev = r.u32()
            val created = r.u32()
            val start = r.u32()
            val ret = r.u32()
            val margin = r.u16()
            val walkerState = WalkerState.of(r.u8())
            // Unknown bits are left for later versions.
            val warn = r.u8() and FLAG_WARN_GROUP != 0
            val lat = r.i32() / COORD_SCALE
            val lon = r.i32() / COORD_SCALE
            if (lat !in -90.0..90.0 || lon !in -180.0..180.0) throw WireException("start out of range")
            val activity = r.u8()
            val persons = r.u8()
            val wayText = r.longStr()
            val way =
                when (r.u8()) {
                    WAY_POINT -> {
                        val pLat = r.i32() / COORD_SCALE
                        val pLon = r.i32() / COORD_SCALE
                        if (pLat !in -90.0..90.0 || pLon !in -180.0..180.0) throw WireException("target out of range")
                        OutingWay.Target(LonLat(pLon, pLat))
                    }

                    WAY_LINE -> {
                        OutingWay.Line(r.bytes(r.u16()))
                    }

                    else -> {
                        OutingWay.None
                    }
                }
            val rescue = r.longStr()
            val startName = r.longStr()
            return Outing(
                id = id,
                walker = walker,
                watcher = watcher,
                walkerRev = walkerRev,
                createdSec = created,
                startSec = start,
                returnSec = ret,
                marginMin = margin,
                walkerState = walkerState,
                warnGroup = warn,
                startLat = lat,
                startLon = lon,
                activity = activity,
                persons = persons,
                wayText = wayText,
                way = way,
                rescueText = rescue,
                startName = startName,
                watcherRev = r.u32(),
                alarmSec = r.u32(),
                alarmKind = AlarmKind.of(r.u8()),
                watcherState = WatcherState.of(r.u8()),
                watcherStateSec = r.u32(),
            )
        }

        /**
         * The two copies of one outing made one: each half at its highest revision; a final state (finished,
         * cancelled) is never undone by a copy that has not seen it.
         */
        fun merge(
            a: Outing,
            b: Outing,
        ): Outing {
            require(a.id == b.id) { "not the same outing" }
            val walkerHalf =
                when {
                    a.walkerState != WalkerState.ONGOING && b.walkerState == WalkerState.ONGOING -> a
                    b.walkerState != WalkerState.ONGOING && a.walkerState == WalkerState.ONGOING -> b
                    b.walkerRev > a.walkerRev -> b
                    else -> a
                }
            val watcherHalf =
                when {
                    a.watcherState == WatcherState.FINISHED && b.watcherState != WatcherState.FINISHED -> a
                    b.watcherState == WatcherState.FINISHED && a.watcherState != WatcherState.FINISHED -> b
                    b.watcherRev > a.watcherRev -> b
                    else -> a
                }
            return walkerHalf.copy(
                watcherRev = watcherHalf.watcherRev,
                alarmSec = watcherHalf.alarmSec,
                alarmKind = watcherHalf.alarmKind,
                watcherState = watcherHalf.watcherState,
                watcherStateSec = watcherHalf.watcherStateSec,
            )
        }
    }
}
