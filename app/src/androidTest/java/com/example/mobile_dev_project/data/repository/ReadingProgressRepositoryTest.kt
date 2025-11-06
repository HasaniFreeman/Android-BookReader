package com.example.mobile_dev_project.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.runner.RunWith
import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.dao.ChapterDao
import com.example.mobile_dev_project.data.dao.ReadingProgressDao
import com.example.mobile_dev_project.data.database.BookReaderDatabase
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.entities.ReadingProgress
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

/**
 * Integration tests for ReadingProgressRepository
 * Tests repository methods using real DAO with in-memory database
 */
@RunWith(AndroidJUnit4::class)
class ReadingProgressRepositoryTest {

    private lateinit var database: BookReaderDatabase
    private lateinit var readingProgressDao: ReadingProgressDao
    private lateinit var bookDao: BookDao
    private lateinit var chapterDao: ChapterDao
    private lateinit var readingProgressRepository: ReadingProgressRepository

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BookReaderDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        readingProgressDao = database.readingProgressDao()
        bookDao = database.bookDao()
        chapterDao = database.chapterDao()
        readingProgressRepository = ReadingProgressRepository(readingProgressDao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun createTestBook(): Book {
        return Book(
            title = "Test Book",
            author = "Test Author",
            folderPath = "/test/path",
            sourceUrl = "https://example.com",
            dateAdded = "2024-01-01"
        )
    }

    private suspend fun createTestBookWithChapter(): Pair<Book, Chapter> {
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapter = Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html")
        chapterDao.insert(chapter)
        val insertedChapter = chapterDao.getChaptersForBook(insertedBook.bookId).first().first()
        return Pair(insertedBook, insertedChapter)
    }

    @Test
    fun insert_delegatesToDao() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress = ReadingProgress(bookId = book.bookId, chapterId = chapter.chapterId, scrollPosition = 100, lastUpdated = "2024-01-01")

        // When
        readingProgressRepository.insert(progress)

        // Then
        val result = readingProgressRepository.getProgressForBook(book.bookId).first()
        assertNotNull(result)
        assertEquals(100, result?.scrollPosition)
    }

    @Test
    fun update_delegatesToDao() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress = ReadingProgress(bookId = book.bookId, chapterId = chapter.chapterId, scrollPosition = 100, lastUpdated = "2024-01-01")
        readingProgressRepository.insert(progress)
        val insertedProgress = readingProgressRepository.getProgressForBook(book.bookId).first()!!

        // When
        val updatedProgress = insertedProgress.copy(scrollPosition = 200, lastUpdated = "2024-01-02")
        readingProgressRepository.update(updatedProgress)

        // Then
        val result = readingProgressRepository.getProgressForBook(book.bookId).first()
        assertEquals(200, result?.scrollPosition)
    }

    @Test
    fun delete_delegatesToDao() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress = ReadingProgress(bookId = book.bookId, chapterId = chapter.chapterId, scrollPosition = 100, lastUpdated = "2024-01-01")
        readingProgressRepository.insert(progress)
        val insertedProgress = readingProgressRepository.getProgressForBook(book.bookId).first()!!

        // When
        readingProgressRepository.delete(insertedProgress)

        // Then
        val result = readingProgressRepository.getProgressForBook(book.bookId).first()
        assertNull(result)
    }

    @Test
    fun deleteByBookId_delegatesToDao() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress = ReadingProgress(bookId = book.bookId, chapterId = chapter.chapterId, scrollPosition = 100, lastUpdated = "2024-01-01")
        readingProgressRepository.insert(progress)

        // When
        readingProgressRepository.deleteByBookId(book.bookId)

        // Then
        val result = readingProgressRepository.getProgressForBook(book.bookId).first()
        assertNull(result)
    }

    @Test
    fun getProgressForBook_delegatesToDao() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress = ReadingProgress(bookId = book.bookId, chapterId = chapter.chapterId, scrollPosition = 150, lastUpdated = "2024-01-01")
        readingProgressRepository.insert(progress)

        // When
        val result = readingProgressRepository.getProgressForBook(book.bookId).first()

        // Then
        assertNotNull(result)
        assertEquals(150, result?.scrollPosition)
    }

    @Test
    fun getAllProgress_delegatesToDao() = runTest {
        // Given
        val (book1, chapter1) = createTestBookWithChapter()
        val book2 = Book(title = "Book 2", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        bookDao.insert(book2)
        val insertedBook2 = bookDao.getAllBooks().first().first { it.bookId != book1.bookId }
        val chapter2 = Chapter(bookId = insertedBook2.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html")
        chapterDao.insert(chapter2)
        val insertedChapter2 = chapterDao.getChaptersForBook(insertedBook2.bookId).first().first()

        val progress1 = ReadingProgress(bookId = book1.bookId, chapterId = chapter1.chapterId, scrollPosition = 100, lastUpdated = "2024-01-01")
        val progress2 = ReadingProgress(bookId = insertedBook2.bookId, chapterId = insertedChapter2.chapterId, scrollPosition = 200, lastUpdated = "2024-01-02")
        readingProgressRepository.insert(progress1)
        readingProgressRepository.insert(progress2)

        // When
        val result = readingProgressRepository.getAllProgress().first()

        // Then
        assertEquals(2, result.size)
    }

    @Test
    fun updateScrollPosition_delegatesToDao() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress = ReadingProgress(bookId = book.bookId, chapterId = chapter.chapterId, scrollPosition = 100, lastUpdated = "2024-01-01")
        readingProgressRepository.insert(progress)

        // When
        readingProgressRepository.updateScrollPosition(book.bookId, 250, "2024-01-02")

        // Then
        val result = readingProgressRepository.getProgressForBook(book.bookId).first()
        assertNotNull(result)
        assertEquals(250, result?.scrollPosition)
        assertEquals("2024-01-02", result?.lastUpdated)
    }

    @Test
    fun updateCurrentChapter_delegatesToDao() = runTest {
        // Given
        val (book, chapter1) = createTestBookWithChapter()
        val chapter2 = Chapter(bookId = book.bookId, chapterNumber = 2, chapterTitle = "Chapter 2", htmlFilePath = "/path/ch2.html")
        chapterDao.insert(chapter2)
        val insertedChapter2 = chapterDao.getChaptersForBook(book.bookId).first().last()

        val progress = ReadingProgress(bookId = book.bookId, chapterId = chapter1.chapterId, scrollPosition = 100, lastUpdated = "2024-01-01")
        readingProgressRepository.insert(progress)

        // When
        readingProgressRepository.updateCurrentChapter(book.bookId, insertedChapter2.chapterId, 50, "2024-01-02")

        // Then
        val result = readingProgressRepository.getProgressForBook(book.bookId).first()
        assertNotNull(result)
        assertEquals(insertedChapter2.chapterId, result?.chapterId)
        assertEquals(50, result?.scrollPosition)
    }

    @Test
    fun getBooksInProgress_delegatesToDao() = runTest {
        // Given
        val (book1, chapter1) = createTestBookWithChapter()
        val book2 = Book(title = "Book 2", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        bookDao.insert(book2)
        val insertedBook2 = bookDao.getAllBooks().first().first { it.bookId != book1.bookId }
        val chapter2 = Chapter(bookId = insertedBook2.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html")
        chapterDao.insert(chapter2)
        val insertedChapter2 = chapterDao.getChaptersForBook(insertedBook2.bookId).first().first()

        val progress1 = ReadingProgress(bookId = book1.bookId, chapterId = chapter1.chapterId, scrollPosition = 100, lastUpdated = "2024-01-01")
        val progress2 = ReadingProgress(bookId = insertedBook2.bookId, chapterId = insertedChapter2.chapterId, scrollPosition = 200, lastUpdated = "2024-01-02")
        readingProgressRepository.insert(progress1)
        readingProgressRepository.insert(progress2)

        // When
        val result = readingProgressRepository.getBooksInProgress(10).first()

        // Then
        assertEquals(2, result.size)
        assertEquals(insertedBook2.bookId, result[0].bookId) // Most recent first
    }
}

