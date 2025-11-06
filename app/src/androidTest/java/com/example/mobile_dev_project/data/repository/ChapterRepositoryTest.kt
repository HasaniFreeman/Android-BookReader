package com.example.mobile_dev_project.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.runner.RunWith
import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.dao.ChapterDao
import com.example.mobile_dev_project.data.database.BookReaderDatabase
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

/**
 * Integration tests for ChapterRepository
 * Tests repository methods using real DAO with in-memory database
 */
@RunWith(AndroidJUnit4::class)
class ChapterRepositoryTest {

    private lateinit var database: BookReaderDatabase
    private lateinit var chapterDao: ChapterDao
    private lateinit var bookDao: BookDao
    private lateinit var chapterRepository: ChapterRepository

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BookReaderDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        chapterDao = database.chapterDao()
        bookDao = database.bookDao()
        chapterRepository = ChapterRepository(chapterDao)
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

    @Test
    fun insert_delegatesToDao() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapter = Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html")

        // When
        chapterRepository.insert(chapter)

        // Then
        val result = chapterRepository.getChaptersForBook(insertedBook.bookId).first()
        assertEquals(1, result.size)
        assertEquals("Chapter 1", result[0].chapterTitle)
    }

    @Test
    fun insertAll_delegatesToDao() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html")
        )

        // When
        chapterRepository.insertAll(chapters)

        // Then
        val result = chapterRepository.getChaptersForBook(insertedBook.bookId).first()
        assertEquals(2, result.size)
    }

    @Test
    fun update_delegatesToDao() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapter = Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Original", htmlFilePath = "/path/ch1.html")
        chapterRepository.insert(chapter)
        val insertedChapter = chapterRepository.getChaptersForBook(insertedBook.bookId).first().first()

        // When
        val updatedChapter = insertedChapter.copy(chapterTitle = "Updated")
        chapterRepository.update(updatedChapter)

        // Then
        val result = chapterRepository.getChapterById(insertedChapter.chapterId).first()
        assertEquals("Updated", result?.chapterTitle)
    }

    @Test
    fun delete_delegatesToDao() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapter = Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "To Delete", htmlFilePath = "/path/ch1.html")
        chapterRepository.insert(chapter)
        val insertedChapter = chapterRepository.getChaptersForBook(insertedBook.bookId).first().first()

        // When
        chapterRepository.delete(insertedChapter)

        // Then
        val result = chapterRepository.getChaptersForBook(insertedBook.bookId).first()
        assertEquals(0, result.size)
    }

    @Test
    fun deleteChaptersByBookId_delegatesToDao() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html")
        )
        chapterRepository.insertAll(chapters)

        // When
        chapterRepository.deleteChaptersByBookId(insertedBook.bookId)

        // Then
        val result = chapterRepository.getChaptersForBook(insertedBook.bookId).first()
        assertEquals(0, result.size)
    }

    @Test
    fun getChaptersForBook_delegatesToDao() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html")
        )
        chapterRepository.insertAll(chapters)

        // When
        val result = chapterRepository.getChaptersForBook(insertedBook.bookId).first()

        // Then
        assertEquals(2, result.size)
        assertEquals(1, result[0].chapterNumber) // Should be ordered
        assertEquals(2, result[1].chapterNumber)
    }

    @Test
    fun getChapterById_delegatesToDao() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapter = Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html")
        chapterRepository.insert(chapter)
        val insertedChapter = chapterRepository.getChaptersForBook(insertedBook.bookId).first().first()

        // When
        val result = chapterRepository.getChapterById(insertedChapter.chapterId).first()

        // Then
        assertNotNull(result)
        assertEquals("Chapter 1", result?.chapterTitle)
    }

    @Test
    fun getChapterByNumber_delegatesToDao() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html")
        )
        chapterRepository.insertAll(chapters)

        // When
        val result = chapterRepository.getChapterByNumber(insertedBook.bookId, 2).first()

        // Then
        assertNotNull(result)
        assertEquals(2, result?.chapterNumber)
        assertEquals("Ch2", result?.chapterTitle)
    }

    @Test
    fun getChapterCount_delegatesToDao() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path/ch3.html")
        )
        chapterRepository.insertAll(chapters)

        // When
        val count = chapterRepository.getChapterCount(insertedBook.bookId).first()

        // Then
        assertEquals(3, count)
    }

    @Test
    fun getFirstChapter_delegatesToDao() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path/ch3.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html")
        )
        chapterRepository.insertAll(chapters)

        // When
        val result = chapterRepository.getFirstChapter(insertedBook.bookId).first()

        // Then
        assertNotNull(result)
        assertEquals(1, result?.chapterNumber)
    }

    @Test
    fun getLastChapter_delegatesToDao() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 5, chapterTitle = "Ch5", htmlFilePath = "/path/ch5.html")
        )
        chapterRepository.insertAll(chapters)

        // When
        val result = chapterRepository.getLastChapter(insertedBook.bookId).first()

        // Then
        assertNotNull(result)
        assertEquals(5, result?.chapterNumber)
    }
}

