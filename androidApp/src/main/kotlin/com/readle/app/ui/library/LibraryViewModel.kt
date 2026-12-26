package com.readle.app.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.readle.app.domain.model.ArchiveFormat
import com.readle.app.domain.model.ComicBook
import com.readle.app.domain.model.ReadingProgress
import com.readle.app.domain.repository.ArchiveRepository
import com.readle.app.domain.repository.ComicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.security.MessageDigest

/**
 * ViewModel for the Library screen.
 * Manages books list, favorites, search, and import.
 */
class LibraryViewModel(
    private val comicRepo: ComicRepository,
    private val archiveRepo: ArchiveRepository,
) : ViewModel() {

    private val _allBooks = MutableStateFlow<List<ComicBook>>(emptyList())
    private val _favorites = MutableStateFlow<List<ComicBook>>(emptyList())
    private val _searchResults = MutableStateFlow<List<ComicBook>>(emptyList())
    private val _isLoading = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")

    val allBooks: StateFlow<List<ComicBook>> = _allBooks.asStateFlow()
    val favorites: StateFlow<List<ComicBook>> = _favorites.asStateFlow()
    val searchResults: StateFlow<List<ComicBook>> = _searchResults.asStateFlow()
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadBooks()
    }

    private fun loadBooks() {
        viewModelScope.launch {
            comicRepo.getAllBooks().collect { books ->
                _allBooks.value = books
            }
        }
        viewModelScope.launch {
            comicRepo.getFavorites().collect { favs ->
                _favorites.value = favs
            }
        }
    }

    fun search(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            comicRepo.searchBooks(query).collect { results ->
                _searchResults.value = results
            }
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            comicRepo.toggleFavorite(id)
        }
    }

    fun deleteBook(id: String) {
        viewModelScope.launch {
            comicRepo.deleteBook(id)
        }
    }

    fun renameBook(id: String, newTitle: String) {
        viewModelScope.launch {
            comicRepo.renameBook(id, newTitle)
        }
    }

    /**
     * Import a comic file (CBZ/CBR/images).
     * @param uriPath Path to the file (from file picker)
     */
    fun importFile(uriPath: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val file = File(uriPath)
                if (!file.exists()) {
                    _isLoading.value = false
                    return@launch
                }

                val format = ArchiveFormat.fromExtension(file.name)
                val bookId = computeId(file.absolutePath)

                // Extract pages to persistent storage (filesDir, not cache)
                val booksDir = File("/data/data/com.readle.app/files/books")
                val extractedBookId = archiveRepo.extractBook(file.absolutePath, booksDir)

                // Get page count
                val pageCount = archiveRepo.getPageCount(extractedBookId)
                val coverBytes = archiveRepo.getCoverBytes(extractedBookId)

                val book = ComicBook(
                    id = extractedBookId,
                    title = file.nameWithoutExtension,
                    filePath = file.absolutePath,
                    format = format,
                    coverPath = coverBytes?.let {
                        val coverDir = File(booksDir, extractedBookId)
                        coverDir.mkdirs()
                        val coverFile = File(coverDir, "cover.png")
                        coverFile.writeBytes(it)
                        coverFile.absolutePath
                    },
                    pageCount = pageCount,
                    series = null,
                    volume = null,
                    issue = null,
                    arc = null,
                    characters = emptyList(),
                    synopsis = null,
                    language = null,
                    tags = emptyList(),
                    publisher = null,
                    year = null,
                    writer = null,
                    genre = null,
                    originalTitle = null,
                    lastReadAt = null,
                    progress = null,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    isFavorite = false,
                    fileSize = file.length(),
                    checksum = computeHash(file.readBytes()),
                    cfKind = null,
                    cfWebtoon = false,
                    cfDirection = null,
                    cfProvenance = emptyMap(),
                )

                comicRepo.saveBook(book)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun computeId(path: String): String {
        return path.hashCode().toString(16)
    }

    private fun computeHash(data: ByteArray): String {
        val hash = MessageDigest.getInstance("SHA-256").digest(data)
        return hash.joinToString("") { "%02x".format(it) }
    }
}
