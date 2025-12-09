package com.example.mobile_dev_project.testutil

import android.content.Context
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.repository.SearchRepository
import com.example.mobile_dev_project.data.repository.TtsRepository
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import com.example.mobile_dev_project.ui.viewmodel.SearchViewModel
import com.example.mobile_dev_project.ui.viewmodel.TtsViewModel

/**
 * Factory to create ViewModels with Fake dependencies for testing
 * This eliminates the need for Hilt in UI tests
 */
object TestViewModelFactory {
<<<<<<< HEAD
=======

    /**
     * Create a BookReaderViewModel with fake repositories
     */
>>>>>>> 130c20f4cd85d998617f68b4a5be604f64c3247a
    fun createBookReaderViewModel(
        context: Context,
        books: List<Book> = emptyList(),
        chapters: List<Chapter> = emptyList()
    ): BookReaderViewModel {
        // Create fake repositories
        val bookRepository = FakeBookRepository(books)
        val chapterRepository = FakeChapterRepository(chapters)
        val fileRepository = FakeFileRepository(context)
        val bookParsingRepository = FakeBookParsingRepository(
            context,
            bookRepository,
            chapterRepository,
            fileRepository
        )

<<<<<<< HEAD
=======
        // Create ViewModel with fake dependencies
>>>>>>> 130c20f4cd85d998617f68b4a5be604f64c3247a
        return BookReaderViewModel(
            fileRepository = fileRepository,
            bookParsingRepository = bookParsingRepository,
            bookRepository = bookRepository,
<<<<<<< HEAD
            chapterRepository = chapterRepository,
            context = context
        )
    }

=======
            chapterRepository = chapterRepository
        )
    }

    /**
     * Create a SearchViewModel with fake repositories
     */
>>>>>>> 130c20f4cd85d998617f68b4a5be604f64c3247a
    fun createSearchViewModel(
        context: Context,
        books: List<Book> = emptyList(),
        chapters: List<Chapter> = emptyList()
    ): SearchViewModel {
        val bookRepository = FakeBookRepository(books)
        val chapterRepository = FakeChapterRepository(chapters)
        val fileRepository = FakeFileRepository(context)

        // SearchViewModel needs SearchRepository
        val searchRepository = SearchRepository(
            chapterRepository = chapterRepository,
            fileRepository = fileRepository
        )

        return SearchViewModel(searchRepository)
    }

<<<<<<< HEAD
=======
    /**
     * Create a TtsViewModel with fake repository
     */
>>>>>>> 130c20f4cd85d998617f68b4a5be604f64c3247a
    fun createTtsViewModel(
        context: Context,
        chapters: List<Chapter> = emptyList()
    ): TtsViewModel {
        val chapterRepository = FakeChapterRepository(chapters)

        // TtsViewModel needs TtsRepository
        val ttsRepository = TtsRepository(
            context = context,
            chapterRepository = chapterRepository
        )

        return TtsViewModel(ttsRepository)
    }
}