package com.readle.app.di

import com.readle.app.domain.model.Bookmark
import com.readle.app.domain.repository.BookmarkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map as flowMap

/**
 * In-memory implementation of BookmarkRepository for MVP.
 */
class InMemoryBookmarkRepository : BookmarkRepository {

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())

    override fun getBookmarks(bookId: String): Flow<List<Bookmark>> {
        return _bookmarks.asStateFlow().flowMap { bookmarks ->
            bookmarks.filter { it.bookId == bookId }
        }
    }

    override suspend fun insertBookmark(bookmark: Bookmark) {
        val current = _bookmarks.value.toMutableList()
        current.add(bookmark)
        _bookmarks.value = current
    }

    override suspend fun deleteBookmark(bookmark: Bookmark) {
        _bookmarks.value = _bookmarks.value.filter { it.id != bookmark.id }
    }
}
