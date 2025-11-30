package com.example.mobile_dev_project.data.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.runner.RunWith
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
 * Unit tests for ReadingProgressDao
 * Tests all CRUD operations and queries using in-memory database
 */
@RunWith(AndroidJUnit4::class)
class ReadingProgressDaoTest {

    private lateinit var database: BookReaderDatabase
    private lateinit var readingProgressDao: ReadingProgressDao
    private lateinit var bookDao: BookDao
    private lateinit var chapterDao: ChapterDao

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
        val chapter = Chapter(
            bookId = insertedBook.bookId,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = "/path/ch1.html"
        )
        chapterDao.insert(chapter)
        val insertedChapter = chapterDao.getChaptersForBook(insertedBook.bookId).first().first()
        return Pair(insertedBook, insertedChapter)
    }

    @Test
    fun insert_progressInsertsCorrectly() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress = ReadingProgress(
            bookId = book.bookId,
            chapterId = chapter.chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 12:00:00"
        )

        // When
        readingProgressDao.insert(progress)

        // Then
        val result = readingProgressDao.getProgressForBook(book.bookId).first()
        assertNotNull(result)
        assertEquals(book.bookId, result?.bookId)
        assertEquals(chapter.chapterId, result?.chapterId)
        assertEquals(100, result?.scrollPosition)
        assertEquals("2024-01-01 12:00:00", result?.lastUpdated)
        assertTrue(result?.progressId ?: 0 > 0)
    }

    @Test
    fun update_progressUpdatesCorrectly() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress = ReadingProgress(
            bookId = book.bookId,
            chapterId = chapter.chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 12:00:00"
        )
        readingProgressDao.insert(progress)
        val insertedProgress = readingProgressDao.getProgressForBook(book.bookId).first()!!

        // When
        val updatedProgress = insertedProgress.copy(scrollPosition = 200, lastUpdated = "2024-01-01 13:00:00")
        readingProgressDao.update(updatedProgress)

        // Then
        val result = readingProgressDao.getProgressForBook(book.bookId).first()
        assertNotNull(result)
        assertEquals(200, result?.scrollPosition)
        assertEquals("2024-01-01 13:00:00", result?.lastUpdated)
    }

    @Test
    fun delete_progressDeletesCorrectly() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress = ReadingProgress(
            bookId = book.bookId,
            chapterId = chapter.chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 12:00:00"
        )
        readingProgressDao.insert(progress)
        val insertedProgress = readingProgressDao.getProgressForBook(book.bookId).first()!!

        // When
        readingProgressDao.delete(insertedProgress)

        // Then
        val result = readingProgressDao.getProgressForBook(book.bookId).first()
        assertNull(result)
    }

    @Test
    fun deleteByBookId_deletesProgressForBook() = runTest {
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
        readingProgressDao.insert(progress1)
        readingProgressDao.insert(progress2)

        // When
        readingProgressDao.deleteByBookId(book1.bookId)

        // Then
        val result1 = readingProgressDao.getProgressForBook(book1.bookId).first()
        val result2 = readingProgressDao.getProgressForBook(insertedBook2.bookId).first()
        assertNull(result1)
        assertNotNull(result2)
    }

    @Test
    fun getProgressForBook_returnsCorrectProgress() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress = ReadingProgress(
            bookId = book.bookId,
            chapterId = chapter.chapterId,
            scrollPosition = 150,
            lastUpdated = "2024-01-01 12:00:00"
        )
        readingProgressDao.insert(progress)

        // When
        val result = readingProgressDao.getProgressForBook(book.bookId).first()

        // Then
        assertNotNull(result)
        assertEquals(book.bookId, result?.bookId)
        assertEquals(chapter.chapterId, result?.chapterId)
        assertEquals(150, result?.scrollPosition)
    }

    @Test
    fun getProgressForBook_withNoProgress_returnsNull() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()

        // When
        val result = readingProgressDao.getProgressForBook(insertedBook.bookId).first()

        // Then
        assertNull(result)
    }

    @Test
    fun getAllProgress_returnsAllProgress() = runTest {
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
        readingProgressDao.insert(progress1)
        readingProgressDao.insert(progress2)

        // When
        val result = readingProgressDao.getAllProgress().first()

        // Then
        assertEquals(2, result.size)
    }

    @Test
    fun updateScrollPosition_updatesScrollPositionAndTimestamp() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress = ReadingProgress(
            bookId = book.bookId,
            chapterId = chapter.chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 12:00:00"
        )
        readingProgressDao.insert(progress)

        // When
        readingProgressDao.updateScrollPosition(book.bookId, 250, "2024-01-01 13:00:00")

        // Then
        val result = readingProgressDao.getProgressForBook(book.bookId).first()
        assertNotNull(result)
        assertEquals(250, result?.scrollPosition)
        assertEquals("2024-01-01 13:00:00", result?.lastUpdated)
        // Chapter ID should remain unchanged
        assertEquals(chapter.chapterId, result?.chapterId)
    }

    @Test
    fun updateCurrentChapter_updatesChapterScrollPositionAndTimestamp() = runTest {
        // Given
        val (book, chapter1) = createTestBookWithChapter()
        val chapter2 = Chapter(bookId = book.bookId, chapterNumber = 2, chapterTitle = "Chapter 2", htmlFilePath = "/path/ch2.html")
        chapterDao.insert(chapter2)
        val insertedChapter2 = chapterDao.getChaptersForBook(book.bookId).first().last()

        val progress = ReadingProgress(
            bookId = book.bookId,
            chapterId = chapter1.chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 12:00:00"
        )
        readingProgressDao.insert(progress)

        // When
        readingProgressDao.updateCurrentChapter(book.bookId, insertedChapter2.chapterId, 50, "2024-01-01 14:00:00")

        // Then
        val result = readingProgressDao.getProgressForBook(book.bookId).first()
        assertNotNull(result)
        assertEquals(insertedChapter2.chapterId, result?.chapterId)
        assertEquals(50, result?.scrollPosition)
        assertEquals("2024-01-01 14:00:00", result?.lastUpdated)
    }

    @Test
    fun getBooksInProgress_returnsProgressOrderedByLastUpdated() = runTest {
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
        readingProgressDao.insert(progress1)
        readingProgressDao.insert(progress2)

        // When
        val result = readingProgressDao.getBooksInProgress(10).first()

        // Then
        assertEquals(2, result.size)
        assertEquals(insertedBook2.bookId, result[0].bookId) // Most recently updated first
        assertEquals(book1.bookId, result[1].bookId)
    }

    @Test
    fun getBooksInProgress_withLimit_respectsLimit() = runTest {
        // Given
        val books = (1..5).map { i ->
            Book(title = "Book $i", author = "Author", folderPath = "/path$i", sourceUrl = "https://example.com", dateAdded = "2024-01-0$i")
        }
        bookDao.insertAll(books)
        val insertedBooks = bookDao.getAllBooks().first()

        insertedBooks.forEachIndexed { index, book ->
            val chapter = Chapter(bookId = book.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html")
            chapterDao.insert(chapter)
            val insertedChapter = chapterDao.getChaptersForBook(book.bookId).first().first()
            val progress = ReadingProgress(bookId = book.bookId, chapterId = insertedChapter.chapterId, scrollPosition = 100, lastUpdated = "2024-01-0${index + 1}")
            readingProgressDao.insert(progress)
        }

        // When
        val result = readingProgressDao.getBooksInProgress(3).first()

        // Then
        assertEquals(3, result.size)
    }

    @Test
    fun insert_withConflict_replacesExistingProgress() = runTest {
        // Given
        val (book, chapter) = createTestBookWithChapter()
        val progress1 = ReadingProgress(bookId = book.bookId, chapterId = chapter.chapterId, scrollPosition = 100, lastUpdated = "2024-01-01")
        readingProgressDao.insert(progress1)
        val insertedProgress = readingProgressDao.getProgressForBook(book.bookId).first()!!

        // When
        val progress2 = insertedProgress.copy(scrollPosition = 200, lastUpdated = "2024-01-02")
        readingProgressDao.insert(progress2)

        // Then
        val result = readingProgressDao.getProgressForBook(book.bookId).first()
        assertNotNull(result)
        assertEquals(200, result?.scrollPosition)
        assertEquals(1, readingProgressDao.getAllProgress().first().size) // Should still be 1, not 2
    }
}

