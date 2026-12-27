package com.readle.app.ui.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.readle.app.analysis.BubbleDetector
import com.readle.app.analysis.PanelDetector
import com.readle.app.domain.model.Bubble
import com.readle.app.domain.model.Bookmark
import com.readle.app.domain.model.ComicBook
import com.readle.app.domain.model.Panel
import com.readle.app.domain.model.ReaderMode
import com.readle.app.domain.model.ReadingProgress
import com.readle.app.domain.repository.ArchiveRepository
import com.readle.app.domain.repository.BookmarkRepository
import com.readle.app.domain.repository.ComicRepository
import com.readle.app.domain.repository.TranslationRepository
import com.readle.app.util.ImageUtils
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * ViewModel for the Reader screen.
 * Manages page loading, reading mode, bubbles, bookmarks, and progress.
 */
class ReaderViewModel(
    private val archiveRepo: ArchiveRepository,
    private val comicRepo: ComicRepository,
    private val bubbleDetector: BubbleDetector,
    private val panelDetector: PanelDetector,
    private val translationRepo: TranslationRepository,
    private val bookmarkRepo: BookmarkRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ReaderState())
    val state: StateFlow<ReaderState> = _state.asStateFlow()

    private val _progress = MutableStateFlow<ReadingProgress?>(null)
    val progress: StateFlow<ReadingProgress?> = _progress.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks: StateFlow<List<Bookmark>> = _bookmarks.asStateFlow()

    private var _currentBook: ComicBook? = null
    private var _totalPages = 0
    private var _currentPage = 0
    private var _rtl = false
    private var _bookId: String = ""

    fun setBookId(bookId: String) {
        _bookId = bookId
    }

    init {
        loadBook()
    }

    fun loadBook() {
        if (_bookId.isEmpty()) return
        viewModelScope.launch {
            comicRepo.getBook(_bookId)?.let { book ->
                _currentBook = book
                _totalPages = book.pageCount
                _rtl = book.isManga
                _currentPage = book.progress?.currentPage ?: 0
                _progress.value = book.progress ?: ReadingProgress(_bookId, _currentPage, _totalPages)
                _state.update { it.copy(mode = if (book.isWebtoon) ReaderMode.SCROLL else ReaderMode.SINGLE) }
                loadPage(_currentPage)
                loadBookmarks()
            }
        }
    }

    private fun loadBookmarks() {
        viewModelScope.launch {
            bookmarkRepo.getBookmarks(_bookId).collect { bms ->
                _bookmarks.value = bms
            }
        }
    }

    /**
     * Load a single page and detect bubbles and panels.
     */
    fun loadPage(index: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val bytes = archiveRepo.getPageBytes(_bookId, index) ?: return@launch
                val bitmap = ImageUtils.bytesToBitmap(bytes)
                
                val bubbles = if (bitmap != null) {
                    bubbleDetector.detectBubbles(bitmap, _rtl)
                } else emptyList()
                
                val panels = if (bitmap != null) {
                    panelDetector.detectPanels(bitmap)
                } else emptyList()
                
                bitmap?.recycle()

                _state.update {
                    it.copy(
                        pages = it.pages + mapOf(index to PageData(bytes, bubbles, panels)),
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Pre-load a range of pages in parallel.
     */
    fun loadPages(startIndex: Int, count: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val deferreds = (startIndex until startIndex + count).map { index ->
                async {
                    if (!_state.value.pages.containsKey(index)) {
                        loadPage(index)
                    }
                }
            }
            deferreds.forEach { it.await() }
            _state.update { it.copy(isLoading = false) }
        }
    }

    fun setMode(mode: ReaderMode) {
        _state.update { it.copy(mode = mode) }
        when (mode) {
            ReaderMode.SCROLL -> {
                // Load ALL pages for scroll mode
                loadAllPages()
            }
            ReaderMode.SPREAD -> {
                // Preload next page for spread mode
                if (_currentPage < _totalPages - 1) {
                    loadPage(_currentPage + 1)
                }
            }
            else -> {}
        }
    }

    private fun loadAllPages() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val allIndices = (0 until _totalPages).toList()
            val deferreds = allIndices.map { index ->
                async {
                    if (!_state.value.pages.containsKey(index)) {
                        loadPage(index)
                    }
                }
            }
            deferreds.forEach { it.await() }
            _state.update { it.copy(isLoading = false) }
        }
    }

    fun nextPage() {
        if (_currentPage < _totalPages - 1) {
            _currentPage++
            updateProgress()
            loadPage(_currentPage)
            // Preload next page for spread mode
            if (_state.value.mode == ReaderMode.SPREAD && _currentPage < _totalPages - 1) {
                loadPage(_currentPage + 1)
            }
        }
    }

    fun previousPage() {
        if (_currentPage > 0) {
            _currentPage--
            updateProgress()
            loadPage(_currentPage)
            // Preload next page for spread mode
            if (_state.value.mode == ReaderMode.SPREAD && _currentPage < _totalPages - 1) {
                loadPage(_currentPage + 1)
            }
        }
    }

    fun translateBubble(bubble: Bubble) {
        viewModelScope.launch {
            val pageData = _state.value.pages[_currentPage]
            val imageBytes = pageData?.bytes ?: return@launch
            
            // Crop bubble region from page image
            val bubbleImageBytes = try {
                val bitmap = ImageUtils.bytesToBitmap(imageBytes)
                if (bitmap != null) {
                    ImageUtils.cropBubble(
                        bitmap,
                        bubble.x, bubble.y, bubble.width, bubble.height
                    )
                } else imageBytes
            } catch (e: Exception) {
                imageBytes
            }
            
            val bubbleKey = "book:$_bookId:page:${_currentPage}:bubble:${bubble.bubbleIndex}"
            val translation = translationRepo.translateBubble(
                imageBytes = bubbleImageBytes,
                context = mapOf(
                    "text" to bubble.text,
                    "targetLang" to "ru"
                ) as Map<String, String>,
                bubbleKey = bubbleKey
            )
            // Update bubble in state
            _state.update { currentState ->
                val currentPageData = currentState.pages[_currentPage] ?: return@update currentState
                val newBubbles = currentPageData.bubbles.map { b ->
                    if (b == bubble) b.copy(translation = translation.translatedText) else b
                }
                val newPages = currentState.pages + mapOf(
                    _currentPage to currentPageData.copy(bubbles = newBubbles)
                )
                currentState.copy(pages = newPages)
            }
        }
    }

    fun toggleBookmark(pageIndex: Int, note: String?) {
        viewModelScope.launch {
            val existing = _bookmarks.value.find { it.pageIndex == pageIndex }
            if (existing != null) {
                bookmarkRepo.deleteBookmark(existing)
            } else {
                bookmarkRepo.insertBookmark(
                    Bookmark(
                        id = UUID.randomUUID().toString(),
                        bookId = _bookId,
                        pageIndex = pageIndex,
                        note = note,
                        createdAt = System.currentTimeMillis(),
                    )
                )
            }
        }
    }

    fun isBookmarked(pageIndex: Int): Boolean {
        return _bookmarks.value.any { it.pageIndex == pageIndex }
    }

    private fun updateProgress() {
        val readPercentage = if (_totalPages > 0) ((_currentPage + 1) / _totalPages.toFloat()).coerceAtMost(1f) else 0f
        val rp = ReadingProgress(
            bookId = _bookId,
            currentPage = _currentPage,
            totalPages = _totalPages,
            readPercentage = readPercentage,
            lastReadAt = System.currentTimeMillis(),
        )
        _progress.value = rp
        viewModelScope.launch {
            comicRepo.updateProgress(rp)
        }
    }

    /**
     * Get page data by index.
     */
    fun getPage(index: Int): PageData? {
        return _state.value.pages[index]
    }

    fun getTotalPages(): Int = _totalPages
    fun getCurrentPage(): Int = _currentPage
    fun getBook(): ComicBook? = _currentBook
}

/**
 * Reader state flow.
 */
data class ReaderState(
    val pages: Map<Int, PageData> = emptyMap(),
    val mode: ReaderMode = ReaderMode.SINGLE,
    val isLoading: Boolean = false,
)

/**
 * Page data with bytes, bubbles, and panels.
 */
data class PageData(
    val bytes: ByteArray,
    val bubbles: List<Bubble> = emptyList(),
    val panels: List<Panel> = emptyList(),
)
