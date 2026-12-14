package fr.toolmap.data.photos

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.UUID

/**
 * Writing an image ToolMap keeps itself in its private folder (§ 12): a temporary file, then a rename; the name is a
 * UUID and the image's extension, so it says nothing of the waypoint nor of the photo.
 */
object PhotoFiles {
    private val EXTENSIONS = setOf("jpg", "png", "webp")

    // A quantifier, not literal braces: `\{36\}` matched no name, and no image was ever deleted or saved (P41.14.5).
    private val SAFE_NAME = Regex("""[0-9a-f-]{36}\.(jpg|png|webp)(\.tmp)?""")

    /** Whether [name] is one of the names [write] gives (no path, no other extension), or its temporary file. */
    fun isSafeName(name: String): Boolean = SAFE_NAME.matches(name)

    /**
     * Copies [source] into [folder] under a new name with [extension] (`jpg`, `png` or `webp`). The temporary file is
     * deleted if anything fails. Returns the name and the number of bytes written.
     */
    fun write(
        folder: File,
        extension: String,
        source: InputStream,
    ): Pair<String, Long> {
        require(extension in EXTENSIONS) { "unsupported photo extension" }
        if (!folder.isDirectory && !folder.mkdirs()) throw IOException("photo folder not created")
        val name = "${UUID.randomUUID()}.$extension"
        val temp = File(folder, "$name.tmp")
        try {
            val bytes = temp.outputStream().use { source.copyTo(it) }
            if (!temp.renameTo(File(folder, name))) throw IOException("photo file not renamed")
            return name to bytes
        } finally {
            if (temp.exists()) temp.delete()
        }
    }
}
