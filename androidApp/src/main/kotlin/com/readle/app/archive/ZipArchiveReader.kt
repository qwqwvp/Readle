package com.readle.app.archive

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

/**
 * Reader for CBZ/ZIP comic archives.
 */
class ZipArchiveReader {

    private val IMAGE_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp", "bmp", "gif")

    /**
     * Lists page file names from the archive, sorted by natural order.
     */
    fun listPages(filePath: String): List<String> {
        val zipFile = ZipFile(File(filePath))
        return try {
            val entries = zipFile.entries().asSequence()
                .filter { !it.isDirectory }
                .map { it.name }
                .filter { IMAGE_EXTENSIONS.contains(it.substringAfterLast('.', "").lowercase()) }
                .sortedWith(naturalOrderComparator())
                .toList()
            entries
        } finally {
            zipFile.close()
        }
    }

    /**
     * Extracts a page from the archive by index.
     */
    fun getPageBytes(filePath: String, pageIndex: Int): ByteArray? {
        val pages = listPages(filePath)
        if (pageIndex < 0 || pageIndex >= pages.size) return null

        val zipFile = ZipFile(File(filePath))
        return try {
            val entry = zipFile.getEntry(pages[pageIndex])
            zipFile.getInputStream(entry).use { it.readBytes() }
        } finally {
            zipFile.close()
        }
    }

    /**
     * Extracts ComicInfo.xml metadata from the archive if present.
     */
    fun getComicInfoXml(filePath: String): Map<String, String> {
        val zipFile = ZipFile(File(filePath))
        return try {
            val comicInfoEntry = zipFile.entries().asSequence()
                .find { it.name.equals("ComicInfo.xml", ignoreCase = true) }

            if (comicInfoEntry != null) {
                val xmlText = zipFile.getInputStream(comicInfoEntry).use { it.readBytes().toString(Charsets.UTF_8) }
                ComicInfoXmlParser().parse(xmlText)
            } else {
                emptyMap()
            }
        } finally {
            zipFile.close()
        }
    }

    /**
     * Returns the cover page (first page) file name.
     */
    fun getCoverPage(filePath: String): String? {
        return listPages(filePath).firstOrNull()
    }

    /**
     * Natural order comparator for file names (1.png, 2.png, 10.png, not 1,10,2).
     */
    private fun naturalOrderComparator(): Comparator<String> = Comparator { a, b ->
        val aParts = a.split(Regex("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)"))
        val bParts = b.split(Regex("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)"))

        val maxLen = maxOf(aParts.size, bParts.size)
        for (i in 0 until maxLen) {
            val aPart = if (i < aParts.size) aParts[i] else ""
            val bPart = if (i < bParts.size) bParts[i] else ""

            val aNum = aPart.toLongOrNull()
            val bNum = bPart.toLongOrNull()

            when {
                aNum != null && bNum != null -> {
                    val cmp = aNum.compareTo(bNum)
                    if (cmp != 0) return@Comparator cmp
                }
                aNum != null -> return@Comparator -1
                bNum != null -> return@Comparator 1
                else -> {
                    val cmp = aPart.compareTo(bPart, ignoreCase = true)
                    if (cmp != 0) return@Comparator cmp
                }
            }
        }
        0
    }
}
