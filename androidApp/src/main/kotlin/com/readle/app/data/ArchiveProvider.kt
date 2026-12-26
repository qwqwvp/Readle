package com.readle.app.data

import com.readle.app.domain.model.ArchiveFormat
import com.readle.app.domain.model.ArchiveFormat.CBZ
import com.readle.app.domain.model.ArchiveFormat.CBR
import com.readle.app.domain.model.ArchiveFormat.IMAGE
import com.readle.app.domain.model.ArchiveFormat.PDF
import com.readle.app.domain.model.ComicBook
import com.readle.app.domain.repository.ArchiveRepository
import com.readle.app.archive.CbrArchiveReader
import com.readle.app.archive.PdfArchiveReader
import com.readle.app.archive.ZipArchiveReader
import java.io.File
import java.security.MessageDigest

/**
 * Archive repository implementation that handles CBZ, CBR, PDF, and individual image files.
 */
class ArchiveProvider : ArchiveRepository {

    private val zipReader = ZipArchiveReader()
    private val cbrReader = CbrArchiveReader()
    private val pdfReader = PdfArchiveReader()

    // Mapping bookId → BookDirectory (booksDir is passed via extractBook)
    private val bookDirectories = mutableMapOf<String, BookDirectory>()
    private var currentBooksDir: java.io.File? = null

    /**
     * Sets the books directory and discovers existing books.
     * Call this once after app startup with the booksDir path.
     */
    fun setBooksDir(booksDir: File) {
        this.currentBooksDir = booksDir
        discoverBooks()
    }

    private fun discoverBooks() {
        val booksDir = currentBooksDir ?: return
        if (!booksDir.exists() || !booksDir.isDirectory) return

        booksDir.listFiles()?.forEach { bookSubDir ->
            if (!bookSubDir.isDirectory) return@forEach

            // Find the archive file (any file that's not cover.png or metadata.json)
            val archiveFile = bookSubDir.listFiles()?.find { file ->
                !file.isDirectory &&
                    file.name != "cover.png" &&
                    file.name != "metadata.json"
            }

            if (archiveFile != null && archiveFile.exists()) {
                val bookId = bookSubDir.name
                val format = ArchiveFormat.fromExtension(archiveFile.name)
                val coverPath = File(bookSubDir, "cover.png").takeIf { it.exists() }?.absolutePath

                bookDirectories[bookId] = BookDirectory(
                    dir = bookSubDir,
                    filePath = archiveFile.absolutePath,
                    coverPath = coverPath
                )
            }
        }
    }

    override suspend fun getPageBytes(bookId: String, pageIndex: Int): ByteArray? {
        val bookDir = getBookDirectory(bookId)
        val filePath = bookDir.filePath
        val format = ArchiveFormat.fromExtension(filePath)

        return when (format) {
            CBZ -> zipReader.getPageBytes(filePath, pageIndex)
            CBR -> cbrReader.getPageBytes(filePath, pageIndex)
            PDF -> pdfReader.getPageBytes(filePath, pageIndex)
            IMAGE -> {
                // Single image file
                if (pageIndex == 0) {
                    File(filePath).readBytes()
                } else {
                    null
                }
            }
            else -> null
        }
    }

    override suspend fun getCoverBytes(bookId: String): ByteArray? {
        val bookDir = getBookDirectory(bookId)
        val coverPath = bookDir.coverPath
        return if (!coverPath.isNullOrEmpty() && File(coverPath).exists()) {
            File(coverPath).readBytes()
        } else {
            val filePath = bookDir.filePath
            val format = ArchiveFormat.fromExtension(filePath)
            when (format) {
                CBZ -> zipReader.getPageBytes(filePath, 0)
                CBR -> cbrReader.getPageBytes(filePath, 0)
                PDF -> pdfReader.getCoverPageBytes(filePath)
                IMAGE -> File(filePath).readBytes()
                else -> null
            }
        }
    }

    override suspend fun getPageCount(bookId: String): Int {
        val bookDir = getBookDirectory(bookId)
        val filePath = bookDir.filePath
        val format = ArchiveFormat.fromExtension(filePath)

        return when (format) {
            CBZ -> zipReader.listPages(filePath).size
            CBR -> cbrReader.listPages(filePath).size
            PDF -> pdfReader.getPageCount(filePath)
            IMAGE -> 1
            else -> 0
        }
    }

    override suspend fun extractBook(filePath: String, booksDir: File): String {
        currentBooksDir = booksDir
        // Auto-discover if map is empty (e.g., after process death)
        if (bookDirectories.isEmpty()) {
            discoverBooks()
        }
        val bookId = computeBookId(filePath)
        val bookDir = File(booksDir, bookId)
        bookDir.mkdirs()

        // Copy original file
        val originalFile = File(filePath)
        val destFile = File(bookDir, originalFile.name)
        originalFile.copyTo(destFile, overwrite = true)

        // Use the copied file path for all operations
        val copiedFilePath = destFile.absolutePath

        // Extract pages and cover
        val format = ArchiveFormat.fromExtension(copiedFilePath)
        val coverPath = when (format) {
            CBZ -> {
                val firstPage = zipReader.getCoverPage(copiedFilePath)
                if (firstPage != null) {
                    val pageBytes = zipReader.getPageBytes(copiedFilePath, 0)
                    if (pageBytes != null) {
                        val coverFile = File(bookDir, "cover.png")
                        coverFile.writeBytes(pageBytes)
                        coverFile.absolutePath
                    } else null
                } else null
            }
            CBR -> {
                val firstPage = cbrReader.getCoverPage(copiedFilePath)
                if (firstPage != null) {
                    val pageBytes = cbrReader.getPageBytes(copiedFilePath, 0)
                    if (pageBytes != null) {
                        val coverFile = File(bookDir, "cover.png")
                        coverFile.writeBytes(pageBytes)
                        coverFile.absolutePath
                    } else null
                } else null
            }
            IMAGE -> copiedFilePath
            PDF -> {
                val coverBytes = pdfReader.getCoverPageBytes(copiedFilePath)
                if (coverBytes != null) {
                    val coverFile = File(bookDir, "cover.png")
                    coverFile.writeBytes(coverBytes)
                    coverFile.absolutePath
                } else null
            }
            else -> null
        }

        // Extract ComicInfo.xml metadata
        val metadata = when (format) {
            CBZ -> zipReader.getComicInfoXml(copiedFilePath)
            CBR -> cbrReader.getComicInfoXml(copiedFilePath)
            else -> emptyMap()
        }

        // Save metadata as JSON
        val metadataFile = File(bookDir, "metadata.json")
        metadataFile.writeText(
            metadata.entries.joinToString(",") { "\"${it.key}\":\"${it.value}\"" }
        )

        // Save book directory mapping
        bookDirectories[bookId] = BookDirectory(bookDir, copiedFilePath, coverPath)

        return bookId
    }

    override suspend fun deleteExtractedBook(bookId: String) {
        val bookDir = bookDirectories[bookId]?.dir ?: return
        deleteDirectory(bookDir)
        bookDirectories.remove(bookId)
    }

    private fun deleteDirectory(dir: File) {
        if (dir.isDirectory) {
            dir.listFiles()?.forEach { file -> deleteDirectory(file) }
        }
        dir.delete()
    }

    private fun getBookDirectory(bookId: String): BookDirectory {
        return bookDirectories[bookId] ?: throw IllegalArgumentException("Book not found: $bookId")
    }

    /**
     * Lists all extracted book IDs for cleanup.
     */
    fun getAllBookIds(): Set<String> {
        return bookDirectories.keys
    }

    private fun computeBookId(filePath: String): String {
        val hash = java.security.MessageDigest.getInstance("SHA-256")
            .digest(filePath.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    data class BookDirectory(
        val dir: File,
        val filePath: String,
        val coverPath: String?,
    )
}
