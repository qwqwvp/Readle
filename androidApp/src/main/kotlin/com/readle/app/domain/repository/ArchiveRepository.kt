package com.readle.app.domain.repository

import java.io.File

/**
 * Repository for archive file operations.
 */
interface ArchiveRepository {
    suspend fun getPageBytes(bookId: String, pageIndex: Int): ByteArray?
    suspend fun getCoverBytes(bookId: String): ByteArray?
    suspend fun getPageCount(bookId: String): Int
    suspend fun extractBook(filePath: String, cacheDir: File): String  // returns bookId
    suspend fun deleteExtractedBook(bookId: String)
}
