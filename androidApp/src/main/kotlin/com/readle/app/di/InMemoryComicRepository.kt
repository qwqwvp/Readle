package com.readle.app.di

import android.content.Context
import com.readle.app.domain.model.ArchiveFormat
import com.readle.app.domain.model.Bookmark
import com.readle.app.domain.model.ComicBook
import com.readle.app.domain.model.ReadingProgress
import com.readle.app.domain.model.ReadingState
import com.readle.app.domain.repository.ComicRepository
import com.readle.app.util.FileStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map as flowMap
import kotlinx.coroutines.flow.Flow as KFlow

/**
 * In-memory implementation of ComicRepository with file-based persistence.
 * Books, progress, and favorites are saved to disk and reloaded on restart.
 */
class InMemoryComicRepository(
    private val context: Context,
) : ComicRepository {

    private val _books = MutableStateFlow<List<ComicBook>>(emptyList())
    private val _progresses = MutableStateFlow<Map<String, ReadingProgress>>(emptyMap())

    init {
        // Load persisted data on startup
        loadFromDisk()
    }

    private fun loadFromDisk() {
        try {
            val savedBooks = FileStorage.loadBooks(context)
            if (savedBooks.isNotEmpty()) {
                _books.value = savedBooks
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        try {
            val savedProgress = FileStorage.loadProgress(context)
            if (savedProgress.isNotEmpty()) {
                _progresses.value = savedProgress
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveToDisk() {
        try {
            FileStorage.saveBooks(context, _books.value)
            FileStorage.saveProgress(context, _progresses.value)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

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
        saveToDisk()
    }

    override suspend fun deleteBook(id: String) {
        _books.value = _books.value.filter { it.id != id }
        _progresses.value = _progresses.value - id
        saveToDisk()
    }

    override suspend fun renameBook(id: String, newTitle: String) {
        _books.value = _books.value.map { book ->
            if (book.id == id) book.copy(title = newTitle, updatedAt = System.currentTimeMillis()) else book
        }
        saveToDisk()
    }

    override suspend fun toggleFavorite(id: String) {
        _books.value = _books.value.map { book ->
            if (book.id == id) book.copy(isFavorite = !book.isFavorite) else book
        }
        saveToDisk()
    }

    override suspend fun updateProgress(progress: ReadingProgress) {
        _progresses.value = _progresses.value + (progress.bookId to progress)
        _books.value = _books.value.map { book ->
            if (book.id == progress.bookId) {
                book.copy(progress = progress)
            } else {
                book
            }
        }
        saveToDisk()
    }

    override fun getProgress(bookId: String): KFlow<ReadingProgress?> {
        return kotlinx.coroutines.flow.flow {
            emit(_progresses.value[bookId])
        }
    }

    /**
     * Helper for testing — add a book directly.
     */
    fun addBook(book: ComicBook) {
        val current = _books.value.toMutableList()
        current.add(book)
        _books.value = current
        saveToDisk()
    }

    /**
     * Helper for testing — clear all books.
     */
    fun clear() {
        _books.value = emptyList()
        _progresses.value = emptyMap()
        saveToDisk()
    }
}
