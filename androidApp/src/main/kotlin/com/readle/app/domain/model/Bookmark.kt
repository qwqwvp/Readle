package com.readle.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a bookmark within a comic book.
 */
@Serializable
data class Bookmark(
    val id: String,
    val bookId: String,
    val pageIndex: Int,
    val note: String? = null,
    val createdAt: Long,
)
