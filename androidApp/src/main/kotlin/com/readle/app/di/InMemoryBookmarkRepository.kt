package com.readle.app.di

import android.content.Context
import com.readle.app.domain.model.Bookmark
import com.readle.app.domain.repository.BookmarkRepository
import com.readle.app.util.FileStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map as flowMap

/**
 * In-memory implementation of BookmarkRepository with file-based persistence.
 */
class InMemoryBookmarkRepository(
    private val context: Context,
) : BookmarkRepository {

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())

    init {
        // Load persisted bookmarks on startup
        try {
            val saved = FileStorage.loadBookmarks(context)
            if (saved.isNotEmpty()) {
                _bookmarks.value = saved
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveToDisk() {
        try {
            FileStorage.saveBookmarks(context, _bookmarks.value)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getBookmarks(bookId: String): Flow<List<Bookmark>> {
        return _bookmarks.asStateFlow().flowMap { bookmarks ->
            bookmarks.filter { it.bookId == bookId }
        }
    }

    override suspend fun insertBookmark(bookmark: Bookmark) {
        val current = _bookmarks.value.toMutableList()
        current.add(bookmark)
        _bookmarks.value = current
        saveToDisk()
    }

    override suspend fun deleteBookmark(bookmark: Bookmark) {
        _bookmarks.value = _bookmarks.value.filter { it.id != bookmark.id }
        saveToDisk()
    }
}
