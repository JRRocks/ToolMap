package fr.toolmap.core.zone

import kotlinx.serialization.Serializable

/** What a zone condition names (spec P41, § 6.1, Q10 answer a): countries, massifs of the bulletins, a Croquis zone. */
@Serializable
enum class ZoneKind(
    val code: Char,
) {
    /** Countries, by their ISO 3166 alpha-3 code (« CHE »). */
    COUNTRY('c'),

    /** Massifs of the avalanche bulletins, by their EAWS region (« FR-03 »). */
    MASSIF('m'),

    /** One zone drawn with the Forme tool of Croquis, kept as a copy in the condition. */
    FORM('f'),
    ;

    companion object {
        fun of(code: Char): ZoneKind? = entries.firstOrNull { it.code == code }
    }
}

/**
 * The zone a layer is drawn in, or out of (P41.2, spec § 6, `LayerConfig.displayZone`): [ids] of countries or massifs
 * (several possible), or the id of one Croquis zone with a copy of its contour ([form]): a zone deleted from Croquis,
 * or given away with a favorite, keeps its effect. [inside]: « Seulement en … » (true) or « Partout sauf en … ».
 * [name]: the name of a Croquis zone when it was chosen (« Croquis du 8 déc. · zone 1 »), kept with its copy.
 */
@Serializable
data class ZoneCondition(
    val kind: ZoneKind,
    val ids: List<String>,
    val inside: Boolean = true,
    val form: ZoneForm? = null,
    val name: String? = null,
) {
    /** What the tile URL carries (§ 4.2): the form's id with the version of its copy, so a new contour is a new URL. */
    fun ref(): ZoneRef =
        ZoneRef(
            kind,
            if (kind == ZoneKind.FORM) ids.map { "$it${ZoneRef.VERSION_MARK}${form?.version.orEmpty()}" } else ids,
            inside,
        )
}

/**
 * The contour of a Croquis zone, copied into the condition: [rings] of points in millionths of a degree (longitude,
 * latitude, longitude… without a closing point), read by the even-odd rule.
 */
@Serializable
data class ZoneForm(
    val rings: List<List<Int>>,
) {
    /** A short hash of the points: what tells two copies of the same zone apart in the URL. */
    val version: String
        get() = Integer.toHexString(rings.hashCode())

    fun shape(): ZoneShape = ZoneShape(rings.map { it.toIntArray() })
}

/**
 * A zone condition as the tile URL carries it (spec § 4.2): `zone=c:FRA,in`, `zone=c:CHE,ITA,out`, `zone=m:FR-03,in`,
 * `zone=f:<id>.<version>,in`. The tile interceptor finds the contours behind [keys].
 */
data class ZoneRef(
    val kind: ZoneKind,
    val keys: List<String>,
    val inside: Boolean,
) {
    fun query(): String = "${kind.code}:${keys.joinToString(",")},${if (inside) IN else OUT}"

    companion object {
        const val VERSION_MARK = '.'
        private const val IN = "in"
        private const val OUT = "out"
        private const val MAX_KEY = 64

        /** The zone of a `zone=` value, or `null` when it is malformed (the tile is then drawn whole, § 4.2). */
        fun parse(value: String): ZoneRef? {
            if (value.length < 2 || value[1] != ':') return null
            val kind = ZoneKind.of(value[0]) ?: return null
            val parts = value.substring(2).split(',')
            if (parts.size < 2) return null
            val inside =
                when (parts.last()) {
                    IN -> true
                    OUT -> false
                    else -> return null
                }
            val keys = parts.dropLast(1)
            if (keys.any { !valid(kind, it) }) return null
            if (kind == ZoneKind.FORM && keys.size != 1) return null
            return ZoneRef(kind, keys, inside)
        }

        private fun valid(
            kind: ZoneKind,
            key: String,
        ): Boolean {
            if (key.isEmpty() || key.length > MAX_KEY) return false
            return when (kind) {
                ZoneKind.COUNTRY -> {
                    key.length == COUNTRY_CODE && key.all { it in 'A'..'Z' }
                }

                ZoneKind.MASSIF -> {
                    key.all { it in 'A'..'Z' || it in '0'..'9' || it == '-' }
                }

                ZoneKind.FORM -> {
                    val mark = key.lastIndexOf(VERSION_MARK)
                    mark > 0 && mark < key.length - 1 &&
                        key.substring(0, mark).all { it.isAsciiLetterOrDigit() || it == '-' || it == '_' } &&
                        key.substring(mark + 1).all { it in '0'..'9' || it in 'a'..'f' }
                }
            }
        }

        private const val COUNTRY_CODE = 3

        private fun Char.isAsciiLetterOrDigit(): Boolean = this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'
    }
}

/**
 * The contours of the Croquis zones the layers name in their tile URLs, by id and version (P41.2): filled wherever a
 * layer's URL is built ([remember]), read by the tile interceptor. The copies of the conditions are the source.
 */
object ZoneForms {
    private val shapes = java.util.concurrent.ConcurrentHashMap<String, ZoneShape>()
    private const val MAX_FORMS = 256

    /** Keeps the contour of [zone] when it is a Croquis zone. */
    fun remember(zone: ZoneCondition) {
        val form = zone.form ?: return
        if (zone.kind != ZoneKind.FORM) return
        // A few zones, a few versions of each as they are redrawn: start again past a bound.
        if (shapes.size > MAX_FORMS) shapes.clear()
        for (key in zone.ref().keys) shapes.computeIfAbsent(key) { form.shape() }
    }

    /** The contour named [key] (`<id>.<version>`), or `null` when no layer here has it. */
    fun shape(key: String): ZoneShape? = shapes[key]
}
