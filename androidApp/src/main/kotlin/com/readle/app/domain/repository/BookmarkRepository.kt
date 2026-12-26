package com.readle.app.domain.repository

import com.readle.app.domain.model.Bookmark
import kotlinx.coroutines.flow.Flow

/**
 * Repository for bookmark operations.
 */
interface BookmarkRepository {
    fun getBookmarks(bookId: String): Flow<List<Bookmark>>
    suspend fun insertBookmark(bookmark: Bookmark)
    suspend fun deleteBookmark(bookmark: Bookmark)
}
