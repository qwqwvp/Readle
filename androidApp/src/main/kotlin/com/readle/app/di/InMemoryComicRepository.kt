package com.readle.app.di

import com.readle.app.domain.model.ArchiveFormat
import com.readle.app.domain.model.Bookmark
import com.readle.app.domain.model.ComicBook
import com.readle.app.domain.model.ReadingProgress
import com.readle.app.domain.model.ReadingState
import com.readle.app.domain.repository.ComicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map as flowMap
import kotlinx.coroutines.flow.Flow as KFlow

/**
 * In-memory implementation of ComicRepository for MVP.
 * Room-based implementation is in LocalComicRepository (disabled until KSP fix).
 */
class InMemoryComicRepository : ComicRepository {

    private val _books = MutableStateFlow<List<ComicBook>>(emptyList())
    private val _progresses = mutableMapOf<String, ReadingProgress>()

    override suspend fun getBook(id: String): ComicBook? {
        return _books.value.find { it.id == id }
    }

    override fun getAllBooks(): KFlow<List<ComicBook>> {
        return _books.asStateFlow()
    }

    override fun searchBooks(query: String): KFlow<List<ComicBook>> {
        return _books.asStateFlow().flowMap { books ->
            books.filter { book ->
                book.title.contains(query, ignoreCase = true) ||
                book.series?.contains(query, ignoreCase = true) == true
            }
        }
    }

    override fun getFavorites(): KFlow<List<ComicBook>> {
        return _books.asStateFlow().flowMap { books ->
            books.filter { it.isFavorite }
        }
    }

    override suspend fun saveBook(book: ComicBook) {
        val current = _books.value.toMutableList()
        val index = current.indexOfFirst { it.id == book.id }
        if (index >= 0) {
            current[index] = book
        } else {
            current.add(book)
        }
        _books.value = current
    }

    override suspend fun deleteBook(id: String) {
        _books.value = _books.value.filter { it.id != id }
        _progresses.remove(id)
    }

    override suspend fun toggleFavorite(id: String) {
        _books.value = _books.value.map { book ->
            if (book.id == id) book.copy(isFavorite = !book.isFavorite) else book
        }
    }

    override suspend fun updateProgress(progress: ReadingProgress) {
        _progresses[progress.bookId] = progress
        _books.value = _books.value.map { book ->
            if (book.id == progress.bookId) {
                book.copy(progress = progress)
            } else {
                book
            }
        }
    }

    override fun getProgress(bookId: String): KFlow<ReadingProgress?> {
        return kotlinx.coroutines.flow.flow {
            emit(_progresses[bookId])
        }
    }

    /**
     * Helper for testing — add a book directly.
     */
    fun addBook(book: ComicBook) {
        val current = _books.value.toMutableList()
        current.add(book)
        _books.value = current
    }

    /**
     * Helper for testing — clear all books.
     */
    fun clear() {
        _books.value = emptyList()
        _progresses.clear()
    }
}
