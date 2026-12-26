package com.readle.app.ui.import

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.readle.app.domain.model.ArchiveFormat
import com.readle.app.domain.model.ComicBook
import com.readle.app.domain.repository.ArchiveRepository
import com.readle.app.domain.repository.ComicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.security.MessageDigest

/**
 * ViewModel for the Import screen.
 * Manages file import and import progress.
 */
class ImportViewModel(
    private val archiveRepo: ArchiveRepository,
    private val comicRepo: ComicRepository,
) : ViewModel() {

    // Use persistent storage (not cleared with cache)
    private val booksDir = java.io.File("/data/data/com.readle.app/files/books")

    sealed class ImportState {
        object Idle : ImportState()
        data class InProgress(val progress: Float) : ImportState()
        object Complete : ImportState()
        data class Error(val message: String) : ImportState()
    }

    private val _importState = MutableStateFlow<ImportState>(ImportState.Idle)
    val importState: StateFlow<ImportState> = _importState.asStateFlow()

    private val _importedBooks = MutableStateFlow<List<ComicBook>>(emptyList())
    val importedBooks: StateFlow<List<ComicBook>> = _importedBooks.asStateFlow()

    fun importFile(filePath: String) {
        viewModelScope.launch {
            _importState.value = ImportState.InProgress(0.2f)
            try {
                val file = File(filePath)
                val format = ArchiveFormat.fromExtension(file.name)
                val bookId = computeBookId(filePath)

                // Extract book
                val extractedBookId = archiveRepo.extractBook(filePath, booksDir)

                _importState.value = ImportState.InProgress(0.6f)

                // Get page count and cover
                val pageCount = archiveRepo.getPageCount(extractedBookId)
                val coverBytes = archiveRepo.getCoverBytes(extractedBookId)

                // Create ComicBook and save to repository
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
                _importedBooks.value = _importedBooks.value + book

                _importState.value = ImportState.Complete
            } catch (e: Exception) {
                e.printStackTrace()
                _importState.value = ImportState.Error(e.message ?: "Import failed")
            }
        }
    }

    fun resetState() {
        _importState.value = ImportState.Idle
    }

    private fun computeBookId(filePath: String): String {
        val hash = java.security.MessageDigest.getInstance("SHA-256")
            .digest(filePath.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    private fun computeHash(data: ByteArray): String {
        val hash = MessageDigest.getInstance("SHA-256").digest(data)
        return hash.joinToString("") { "%02x".format(it) }
    }
}
