package com.readle.app.domain.repository

import com.readle.app.domain.model.ComicBook
import com.readle.app.domain.model.ReadingProgress
import kotlinx.coroutines.flow.Flow

/**
 * Repository for comic book data operations.
 */
interface ComicRepository {
    suspend fun getBook(id: String): ComicBook?
    fun getAllBooks(): Flow<List<ComicBook>>
    fun searchBooks(query: String): Flow<List<ComicBook>>
    fun getFavorites(): Flow<List<ComicBook>>
    suspend fun saveBook(book: ComicBook)
    suspend fun deleteBook(id: String)
    suspend fun renameBook(id: String, newTitle: String)
    suspend fun toggleFavorite(id: String)
    suspend fun updateProgress(progress: ReadingProgress)
    fun getProgress(bookId: String): Flow<ReadingProgress?>
}
