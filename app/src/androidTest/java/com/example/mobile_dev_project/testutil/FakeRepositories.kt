package com.example.mobile_dev_project.testutil

import android.content.Context
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.repository.*
import com.example.mobile_dev_project.ui.data_classes.SearchResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.io.File

/**
 * Complete Fake Repository implementations for UI testing
 * These replace real repositories to avoid Hilt and database dependencies
 */
class FakeBookRepository(
    initialBooks: List<Book> = emptyList()
) : BookRepository(FakeBookDao(initialBooks)) {

    private val books = MutableStateFlow(initialBooks)

    override val allBooks: Flow<List<Book>> = books

    override suspend fun insert(book: Book) {
        val current = books.value.toMutableList()
        current.removeAll { it.bookId == book.bookId }
        current.add(book)
        books.value = current.sortedBy { it.bookId }
    }

    override suspend fun insertAll(books: List<Book>) {
        this.books.value = books.sortedBy { it.bookId }
    }

    override suspend fun update(book: Book) {
        val current = books.value.toMutableList()
        val index = current.indexOfFirst { it.bookId == book.bookId }
        if (index != -1) {
            current[index] = book
            books.value = current
        }
    }

    override suspend fun delete(book: Book) {
        books.value = books.value.filterNot { it.bookId == book.bookId }
    }

    override fun getBookById(bookId: Int): Flow<Book?> {
        return books.map { list -> list.firstOrNull { it.bookId == bookId } }
    }

    override fun findBooksByTitle(searchQuery: String): Flow<List<Book>> {
        return books.map { list ->
            list.filter { it.title.contains(searchQuery, ignoreCase = true) }
        }
    }
}

class FakeChapterRepository(
    initialChapters: List<Chapter> = emptyList()
) : ChapterRepository(FakeChapterDao(initialChapters)) {

    private val chapters = MutableStateFlow(initialChapters)

    override suspend fun insert(chapter: Chapter) {
        val current = chapters.value.toMutableList()
        current.removeAll { it.chapterId == chapter.chapterId }
        current.add(chapter)
        chapters.value = current.sortedBy { it.chapterId }
    }

    override suspend fun insertAll(chapters: List<Chapter>) {
        this.chapters.value = chapters.sortedBy { it.chapterId }
    }

    override suspend fun update(chapter: Chapter) {
        val current = chapters.value.toMutableList()
        val index = current.indexOfFirst { it.chapterId == chapter.chapterId }
        if (index != -1) {
            current[index] = chapter
            chapters.value = current
        }
    }

    override suspend fun delete(chapter: Chapter) {
        chapters.value = chapters.value.filterNot { it.chapterId == chapter.chapterId }
    }

    override fun getChaptersForBook(bookId: Int): Flow<List<Chapter>> {
        return chapters.map { list ->
            list.filter { it.bookId == bookId }.sortedBy { it.chapterNumber }
        }
    }

    override fun getChapterById(chapterId: Int): Flow<Chapter?> {
        return chapters.map { list -> list.firstOrNull { it.chapterId == chapterId } }
    }
}

class FakeFileRepository(
    private val context: Context
) : FileRepository(context) {

    private val downloadedFiles = mutableMapOf<String, Boolean>()

    override fun downloadFile(url: String, file: File): Pair<Boolean, String> {
        // Simulate successful download
        downloadedFiles[url] = true
        return Pair(true, "")
    }

    override fun createBookFolder(bookName: String): File {
        val folder = File(context.cacheDir, "test_books/$bookName")
        folder.mkdirs()
        return folder
    }

    override fun unzipBook(zipFile: File, destinationFolderName: String): Boolean {
        // Simulate successful unzip
        return true
    }
}

class FakeBookParsingRepository(
    private val context: Context,
    private val bookRepository: BookRepository,
    private val chapterRepository: ChapterRepository,
    private val fileRepository: FileRepository
) : BookParsingRepository(context, bookRepository, chapterRepository, fileRepository) {

    private var nextBookId = 1000

    override suspend fun parseAndSaveBook(extractedFolderPath: String, sourceUrl: String): Int? {
        // Create a fake book
        val book = Book(
            bookId = 0,
            title = "Parsed Test Book",
            author = "Test Author",
            folderPath = extractedFolderPath,
            sourceUrl = sourceUrl,
            dateAdded = "2024-01-01",
            dateLastAccessed = null
        )
        bookRepository.insert(book)

        // Return fake book ID
        return nextBookId++
    }
}

class FakeSearchRepository(
    private val chapterRepository: ChapterRepository
) {
    suspend fun searchInBook(bookId: Int, query: String): List<SearchResult> {
        return emptyList()
    }
}

class FakeTtsRepository(
    private val context: Context
) {
    // Minimal TTS fake for testing
}