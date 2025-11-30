package com.example.mobile_dev_project.fake

import android.content.Context
import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.dao.ChapterDao
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.io.File

/**
 * Fake FileRepository - uses mockk for Context
 */
open class FakeFileRepository : FileRepository(createMockContext()) {
    var shouldDownloadSucceed = true
    var shouldUnzipSucceed = true
    var downloadErrorMessage = "Download failed"

    var downloadFileCalled = false
    var unzipBookCalled = false
    var createBookFolderCalled = false

    override fun createBookFolder(bookName: String): File {
        createBookFolderCalled = true
        return File("/fake/books/$bookName")
    }

    override fun downloadFile(url: String, file: File): Pair<Boolean, String> {
        downloadFileCalled = true
        return if (shouldDownloadSucceed) {
            Pair(true, "")
        } else {
            Pair(false, downloadErrorMessage)
        }
    }

    override fun unzipBook(zipFile: File, destinationFolderName: String): Boolean {
        unzipBookCalled = true
        return shouldUnzipSucceed
    }
}

/**
 * Fake BookParsingRepository
 */
open class FakeBookParsingRepository(
    bookRepository: BookRepository,
    chapterRepository: ChapterRepository,
    fileRepository: FileRepository
) : BookParsingRepository(
    createMockContext(),
    bookRepository,
    chapterRepository,
    fileRepository
) {

    var shouldParseSucceed = true
    var returnBookId: Int? = 1
    var parseAndSaveBookCalled = false

    override suspend fun parseAndSaveBook(extractedFolderPath: String, sourceUrl: String): Int? {
        parseAndSaveBookCalled = true
        return if (shouldParseSucceed) returnBookId else null
    }
}

/**
 * Fake BookRepository
 */
class FakeBookRepository : BookRepository(FakeBookDao()) {
    private val booksFlow = MutableStateFlow<List<Book>>(emptyList())

    override val allBooks: Flow<List<Book>> = booksFlow

    override suspend fun insert(book: Book) {
        val currentBooks = booksFlow.value.toMutableList()
        val newBook = if (book.bookId == 0) {
            val maxId = currentBooks.maxOfOrNull { it.bookId } ?: 0
            book.copy(bookId = maxId + 1)
        } else {
            book
        }
        currentBooks.add(newBook)
        booksFlow.value = currentBooks
    }

    override suspend fun update(book: Book) {
        val currentBooks = booksFlow.value.toMutableList()
        val index = currentBooks.indexOfFirst { it.bookId == book.bookId }
        if (index != -1) {
            currentBooks[index] = book
            booksFlow.value = currentBooks
        }
    }

    override fun getBookById(bookId: Int): Flow<Book?> {
        return booksFlow.map { books -> books.firstOrNull { it.bookId == bookId } }
    }

    override fun findBooksByTitle(searchQuery: String): Flow<List<Book>> {
        return booksFlow.map { books ->
            books.filter { it.title.contains(searchQuery, ignoreCase = true) }
        }
    }
}

class FakeChapterRepository : ChapterRepository(FakeChapterDao()) {
    private val chaptersFlow = MutableStateFlow<List<Chapter>>(emptyList())

    override suspend fun insert(chapter: Chapter) {
        val currentChapters = chaptersFlow.value.toMutableList()
        val newChapter = if (chapter.chapterId == 0) {
            val maxId = currentChapters.maxOfOrNull { it.chapterId } ?: 0
            chapter.copy(chapterId = maxId + 1)
        } else {
            chapter
        }
        currentChapters.add(newChapter)
        chaptersFlow.value = currentChapters
    }

    override suspend fun insertAll(chapters: List<Chapter>) {
        chapters.forEach { insert(it) }
    }

    override fun getChaptersForBook(bookId: Int): Flow<List<Chapter>> {
        return chaptersFlow.map { chapters ->
            chapters.filter { it.bookId == bookId }.sortedBy { it.chapterNumber }
        }
    }

    override fun getChapterById(chapterId: Int): Flow<Chapter?> {
        return chaptersFlow.map { chapters ->
            chapters.firstOrNull { it.chapterId == chapterId }
        }
    }

    fun addTestChapters(chapters: List<Chapter>) {
        chaptersFlow.value = chapters
    }
}

// Helper function to create mock Context
private fun createMockContext(): Context {
    val mockContext = mockk<Context>(relaxed = true)
    every { mockContext.getExternalFilesDir(any()) } returns File("/fake")
    return mockContext
}

// Fake DAOs
private class FakeBookDao : BookDao {
    override suspend fun insert(book: Book) {}
    override suspend fun insertAll(books: List<Book>) {}
    override suspend fun update(book: Book) {}
    override suspend fun delete(book: Book) {}
    override suspend fun deleteByTitle(title: String) {}
    override fun getAllBooks(): Flow<List<Book>> = MutableStateFlow(emptyList())
    override fun getBookById(bookId: Int): Flow<Book?> = MutableStateFlow(null)
    override fun findBooksByTitle(searchQuery: String): Flow<List<Book>> = MutableStateFlow(emptyList())
    override fun getBooksByAuthor(author: String): Flow<List<Book>> = MutableStateFlow(emptyList())
    override fun getRecentlyAccessedBooks(limit: Int): Flow<List<Book>> = MutableStateFlow(emptyList())
    override fun getRecentlyAddedBooks(limit: Int): Flow<List<Book>> = MutableStateFlow(emptyList())
}

private class FakeChapterDao : ChapterDao {
    override suspend fun insert(chapter: Chapter) {}
    override suspend fun insertAll(chapters: List<Chapter>) {}
    override suspend fun update(chapter: Chapter) {}
    override suspend fun delete(chapter: Chapter) {}
    override suspend fun deleteChaptersByBookId(bookId: Int) {}
    override fun getChaptersForBook(bookId: Int): Flow<List<Chapter>> = MutableStateFlow(emptyList())
    override fun getChapterById(chapterId: Int): Flow<Chapter?> = MutableStateFlow(null)
    override fun getChapterByNumber(bookId: Int, chapterNumber: Int): Flow<Chapter?> = MutableStateFlow(null)
    override fun getChapterCount(bookId: Int): Flow<Int> = MutableStateFlow(0)
    override fun getFirstChapter(bookId: Int): Flow<Chapter?> = MutableStateFlow(null)
    override fun getLastChapter(bookId: Int): Flow<Chapter?> = MutableStateFlow(null)
}