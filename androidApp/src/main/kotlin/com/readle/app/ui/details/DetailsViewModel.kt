package com.readle.app.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.readle.app.domain.model.ComicBook
import com.readle.app.domain.model.ReadingProgress
import com.readle.app.domain.repository.ArchiveRepository
import com.readle.app.domain.repository.BookmarkRepository
import com.readle.app.domain.repository.ComicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Book Details screen.
 */
class DetailsViewModel(
    private val bookId: String,
    private val comicRepo: ComicRepository,
    private val archiveRepo: ArchiveRepository,
    private val bookmarkRepo: BookmarkRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DetailsState())
    val state: StateFlow<DetailsState> = _state.asStateFlow()

    private var _currentBook: ComicBook? = null

    init {
        loadBook()
    }

    fun loadBook() {
        viewModelScope.launch {
            comicRepo.getBook(bookId)?.let { book ->
                _currentBook = book
                _state.update {
                    it.copy(
                        book = book,
                        totalPages = book.pageCount,
                        currentPage = book.progress?.currentPage ?: 0,
                        readPercentage = book.progress?.readPercentage ?: 0f,
                        isFavorite = book.isFavorite,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun getBook(): ComicBook? = _currentBook
    fun getTotalPages(): Int = _state.value.totalPages
    fun getCurrentPage(): Int = _state.value.currentPage
    fun getReadPercentage(): Float = _state.value.readPercentage
    fun isFavorite(): Boolean = _state.value.isFavorite

    fun toggleFavorite() {
        _currentBook?.let { book ->
            viewModelScope.launch {
                comicRepo.toggleFavorite(book.id)
                _currentBook = comicRepo.getBook(book.id)
                _state.update { it.copy(isFavorite = it.isFavorite.not()) }
            }
        }
    }

    fun updateProgress(page: Int) {
        _currentBook?.let { book ->
            val readPercentage = if (book.pageCount > 0) page.toFloat() / book.pageCount else 0f
            val rp = ReadingProgress(
                bookId = book.id,
                currentPage = page,
                totalPages = book.pageCount,
                readPercentage = readPercentage,
                lastReadAt = System.currentTimeMillis(),
            )
            viewModelScope.launch {
                comicRepo.updateProgress(rp)
                _currentBook = comicRepo.getBook(book.id)
                _state.update {
                    it.copy(
                        currentPage = page,
                        readPercentage = readPercentage
                    )
                }
            }
        }
    }
}

data class DetailsState(
    val book: ComicBook? = null,
    val totalPages: Int = 0,
    val currentPage: Int = 0,
    val readPercentage: Float = 0f,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = true,
)
