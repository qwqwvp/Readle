package com.readle.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Tracks reading progress for a book.
 */
@Serializable
data class ReadingProgress(
    val bookId: String,
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val readPercentage: Float = 0f,
    val lastReadAt: Long = System.currentTimeMillis(),
    val totalReadTimeMs: Long = 0,
) {
    val state: ReadingState
        get() = when {
            currentPage == 0 && totalPages > 0 -> ReadingState.UNREAD
            readPercentage >= 0.95f -> ReadingState.DONE
            else -> ReadingState.READING
        }
}

enum class ReadingState {
    UNREAD, READING, DONE
}
