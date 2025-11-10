package com.example.mobile_dev_project.testutil

import android.content.Context
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Holds a configured [BookReaderViewModel] and sample data for UI instrumentation tests.
 */
data class TestEnvironment(
    val context: Context,
    val books: List<Book>,
    val chapters: List<Chapter>,
    val viewModel: BookReaderViewModel,
    val fileRepository: FileRepository
)

private fun createHtmlChapterFile(context: Context, name: String, content: String): File {
    val dir = File(context.cacheDir, "test_chapters").apply { mkdirs() }
    return File(dir, name).apply { writeText(content) }
}

private fun defaultSampleBooks(context: Context, chapterDir: File): List<Book> {
    val folder = chapterDir.absolutePath
    return listOf(
        Book(
            bookId = 1,
            title = "Pride and Prejudice",
            author = "Jane Austen",
            coverImagePath = null,
            folderPath = folder,
            sourceUrl = "https://example.com/pride",
            dateAdded = "2025-11-05",
            dateLastAccessed = "2025-11-06"
        ),
        Book(
            bookId = 2,
            title = "The Great Gatsby",
            author = "F. Scott Fitzgerald",
            coverImagePath = null,
            folderPath = folder,
            sourceUrl = "https://example.com/gatsby",
            dateAdded = "2025-11-04",
            dateLastAccessed = "2025-11-05"
        )
    )
}

private fun defaultSampleChapters(htmlFile1: File, htmlFile2: File): List<Chapter> = listOf(
    Chapter(
        chapterId = 101,
        bookId = 1,
        chapterNumber = 1,
        chapterTitle = "Chapter 1: Beginnings",
        htmlFilePath = htmlFile1.absolutePath
    ),
    Chapter(
        chapterId = 102,
        bookId = 1,
        chapterNumber = 2,
        chapterTitle = "Chapter 2: Developments",
        htmlFilePath = htmlFile2.absolutePath
    ),
    Chapter(
        chapterId = 201,
        bookId = 2,
        chapterNumber = 1,
        chapterTitle = "Gatsby Chapter 1",
        htmlFilePath = htmlFile1.absolutePath
    )
)

fun createTestEnvironment(
    context: Context,
    booksOverride: List<Book>? = null,
    chaptersOverride: List<Chapter>? = null,
    fileRepositoryProvider: (Context) -> FileRepository = { FileRepository(it) }
): TestEnvironment {
    val htmlFile1 = createHtmlChapterFile(
        context,
        "chapter_1.html",
        """
            <html><body><h1>Chapter One</h1><p>Lorem ipsum dolor sit amet.</p></body></html>
        """.trimIndent()
    )
    val htmlFile2 = createHtmlChapterFile(
        context,
        "chapter_2.html",
        """
            <html><body><h1>Chapter Two</h1><p>Second chapter content here.</p></body></html>
        """.trimIndent()
    )
    val defaultBooks = defaultSampleBooks(context, htmlFile1.parentFile ?: context.filesDir)
    val books = booksOverride ?: defaultBooks
    val defaultChapters = defaultSampleChapters(htmlFile1, htmlFile2)
    val chapters = chaptersOverride ?: defaultChapters

    val bookDao = FakeBookDao(books)
    val chapterDao = FakeChapterDao(chapters)

    val bookRepository = BookRepository(bookDao)
    val chapterRepository = ChapterRepository(chapterDao)
    val fileRepository = fileRepositoryProvider(context)

    val initialMaxId = books.maxOfOrNull { it.bookId } ?: 1000
    var nextBookId = initialMaxId + 1

    val parsingRepository = object : BookParsingRepository(context, bookRepository, chapterRepository, fileRepository) {
        override suspend fun parseAndSaveBook(extractedFolderPath: String, sourceUrl: String): Int? {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val newBook = Book(
                bookId = nextBookId++,
                title = "Parsed Book",
                author = "Test Author",
                folderPath = extractedFolderPath,
                sourceUrl = sourceUrl,
                dateAdded = date,
                dateLastAccessed = date
            )
            bookRepository.insert(newBook)
            return newBook.bookId
        }
    }

    val viewModel = BookReaderViewModel(
        fileRepository = fileRepository,
        bookParsingRepository = parsingRepository,
        bookRepository = bookRepository,
        chapterRepository = chapterRepository
    )

    return TestEnvironment(
        context = context,
        books = books,
        chapters = chapters,
        viewModel = viewModel,
        fileRepository = fileRepository
    )
}
