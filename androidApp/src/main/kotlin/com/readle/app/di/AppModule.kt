package com.readle.app.di

import com.readle.app.analysis.BubbleDetector
import com.readle.app.analysis.PanelDetector
import com.readle.app.domain.repository.ArchiveRepository
import com.readle.app.domain.repository.BookmarkRepository
import com.readle.app.domain.repository.ComicRepository
import com.readle.app.domain.repository.TranslationRepository
import com.readle.app.ui.details.DetailsViewModel
import com.readle.app.ui.import.ImportViewModel
import com.readle.app.ui.library.LibraryViewModel
import com.readle.app.ui.reader.ReaderViewModel
import com.readle.app.ui.settings.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/**
 * Core Koin module: Repository implementations, ViewModels, and detectors.
 */
val appModule = module {
    // Repository implementations (InMemory + file persistence)
    single<ComicRepository> { InMemoryComicRepository(androidContext()) }
    single<BookmarkRepository> { InMemoryBookmarkRepository(androidContext()) }
    single<ArchiveRepository> { com.readle.app.data.ArchiveProvider() }
    single<TranslationRepository> { InMemoryTranslationRepository() }

    // Detectors
    single { BubbleDetector() }
    single { PanelDetector() }

    // ViewModels
    viewModel { LibraryViewModel(get(), get()) }
    viewModel { SettingsViewModel() }
    viewModel { ImportViewModel(get(), get()) }
    @Suppress("UNCHECKED_CAST")
    viewModel { 
        ReaderViewModel(
            archiveRepo = get(),
            comicRepo = get(),
            bubbleDetector = get(),
            panelDetector = get(),
            translationRepo = get(),
            bookmarkRepo = get(),
        )
    }
    @Suppress("UNCHECKED_CAST")
    viewModel { 
        DetailsViewModel(
            bookId = get(),
            comicRepo = get(),
            archiveRepo = get(),
            bookmarkRepo = get(),
        )
    }
}
