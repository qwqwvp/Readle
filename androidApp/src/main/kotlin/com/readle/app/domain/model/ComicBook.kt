package com.readle.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Represents a comic/manga/manhwa book in the library.
 */
@Serializable
data class ComicBook(
    val id: String,
    val title: String,
    val filePath: String,
    val format: ArchiveFormat,
    val coverPath: String? = null,
    val pageCount: Int = 0,
    val series: String? = null,
    val volume: Int? = null,
    val issue: String? = null,
    val arc: String? = null,
    val characters: List<String> = emptyList(),
    val synopsis: String? = null,
    val language: String? = null,
    val tags: List<String> = emptyList(),
    val publisher: String? = null,
    val year: Int? = null,
    val writer: String? = null,
    val genre: String? = null,
    val originalTitle: String? = null,
    val lastReadAt: Long? = null,
    val progress: ReadingProgress? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val isFavorite: Boolean = false,
    val fileSize: Long,
    val checksum: String,
    val cfKind: String? = null,
    val cfWebtoon: Boolean = false,
    val cfDirection: Boolean? = null,
    val cfProvenance: Map<String, String> = emptyMap(),
    val cfManualFields: Set<String> = emptySet(),
) {
    val isManga: Boolean get() = cfKind == "manga" || cfDirection == true
    val isWebtoon: Boolean get() = cfWebtoon
    val readPercentage: Float
        get() = progress?.readPercentage ?: 0f
}

@Serializable
enum class ArchiveFormat {
    CBZ, CBR, ZIP, IMAGE, PDF, UNKNOWN;

    companion object {
        fun fromExtension(fileName: String): ArchiveFormat {
            val ext = fileName.substringAfterLast('.', "").lowercase()
            return when (ext) {
                "cbz", "zip" -> CBZ
                "cbr" -> CBR
                "jpg", "jpeg", "png", "webp", "gif", "bmp", "avif" -> IMAGE
                "pdf" -> PDF
                else -> UNKNOWN
            }
        }
    }
}
