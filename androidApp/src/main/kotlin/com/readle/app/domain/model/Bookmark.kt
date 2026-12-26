package com.readle.app.domain.model

/**
 * Represents a bookmark within a comic book.
 */
data class Bookmark(
    val id: String,
    val bookId: String,
    val pageIndex: Int,
    val note: String? = null,
    val createdAt: Long,
)
