package com.example.mobile_dev_project.data.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.runner.RunWith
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
 * Unit tests for ChapterDao
 * Tests all CRUD operations and queries using in-memory database
 */
@RunWith(AndroidJUnit4::class)
class ChapterDaoTest {

    private lateinit var database: BookReaderDatabase
    private lateinit var chapterDao: ChapterDao
    private lateinit var bookDao: BookDao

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
    fun insert_chapterInsertsCorrectly() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapter = Chapter(
            bookId = insertedBook.bookId,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = "/path/chapter1.html"
        )

        // When
        chapterDao.insert(chapter)

        // Then
        val chapters = chapterDao.getChaptersForBook(insertedBook.bookId).first()
        assertEquals(1, chapters.size)
        assertEquals("Chapter 1", chapters[0].chapterTitle)
        assertEquals(1, chapters[0].chapterNumber)
        assertTrue(chapters[0].chapterId > 0)
    }

    @Test
    fun insertAll_insertsMultipleChapters() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Chapter 2", htmlFilePath = "/path/ch2.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 3, chapterTitle = "Chapter 3", htmlFilePath = "/path/ch3.html")
        )

        // When
        chapterDao.insertAll(chapters)

        // Then
        val result = chapterDao.getChaptersForBook(insertedBook.bookId).first()
        assertEquals(3, result.size)
    }

    @Test
    fun update_chapterUpdatesCorrectly() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapter = Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Original Title", htmlFilePath = "/path/ch1.html")
        chapterDao.insert(chapter)
        val insertedChapter = chapterDao.getChaptersForBook(insertedBook.bookId).first().first()

        // When
        val updatedChapter = insertedChapter.copy(chapterTitle = "Updated Title")
        chapterDao.update(updatedChapter)

        // Then
        val result = chapterDao.getChapterById(insertedChapter.chapterId).first()
        assertNotNull(result)
        assertEquals("Updated Title", result?.chapterTitle)
        assertEquals(insertedChapter.chapterId, result?.chapterId)
    }

    @Test
    fun delete_chapterDeletesCorrectly() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapter = Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html")
        chapterDao.insert(chapter)
        val insertedChapter = chapterDao.getChaptersForBook(insertedBook.bookId).first().first()

        // When
        chapterDao.delete(insertedChapter)

        // Then
        val chapters = chapterDao.getChaptersForBook(insertedBook.bookId).first()
        assertEquals(0, chapters.size)
    }

    @Test
    fun deleteChaptersByBookId_deletesAllChaptersForBook() = runTest {
        // Given
        val book1 = createTestBook()
        val book2 = Book(title = "Book 2", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        bookDao.insertAll(listOf(book1, book2))
        val insertedBooks = bookDao.getAllBooks().first()
        val book1Id = insertedBooks[0].bookId
        val book2Id = insertedBooks[1].bookId

        val chapters = listOf(
            Chapter(bookId = book1Id, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = book1Id, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html"),
            Chapter(bookId = book2Id, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html")
        )
        chapterDao.insertAll(chapters)

        // When
        chapterDao.deleteChaptersByBookId(book1Id)

        // Then
        val book1Chapters = chapterDao.getChaptersForBook(book1Id).first()
        val book2Chapters = chapterDao.getChaptersForBook(book2Id).first()
        assertEquals(0, book1Chapters.size)
        assertEquals(1, book2Chapters.size) // Book 2's chapter should remain
    }

    @Test
    fun getChaptersForBook_returnsChaptersOrderedByChapterNumber() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 3, chapterTitle = "Chapter 3", htmlFilePath = "/path/ch3.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Chapter 2", htmlFilePath = "/path/ch2.html")
        )
        chapterDao.insertAll(chapters)

        // When
        val result = chapterDao.getChaptersForBook(insertedBook.bookId).first()

        // Then
        assertEquals(3, result.size)
        assertEquals(1, result[0].chapterNumber)
        assertEquals(2, result[1].chapterNumber)
        assertEquals(3, result[2].chapterNumber)
    }

    @Test
    fun getChapterById_returnsCorrectChapter() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapter = Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html")
        chapterDao.insert(chapter)
        val insertedChapter = chapterDao.getChaptersForBook(insertedBook.bookId).first().first()

        // When
        val result = chapterDao.getChapterById(insertedChapter.chapterId).first()

        // Then
        assertNotNull(result)
        assertEquals("Chapter 1", result?.chapterTitle)
        assertEquals(insertedChapter.chapterId, result?.chapterId)
    }

    @Test
    fun getChapterById_withNonExistentId_returnsNull() = runTest {
        // When
        val result = chapterDao.getChapterById(999).first()

        // Then
        assertNull(result)
    }

    @Test
    fun getChapterByNumber_returnsCorrectChapter() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Chapter 2", htmlFilePath = "/path/ch2.html")
        )
        chapterDao.insertAll(chapters)

        // When
        val result = chapterDao.getChapterByNumber(insertedBook.bookId, 2).first()

        // Then
        assertNotNull(result)
        assertEquals(2, result?.chapterNumber)
        assertEquals("Chapter 2", result?.chapterTitle)
    }

    @Test
    fun getChapterByNumber_withNonExistentNumber_returnsNull() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()

        // When
        val result = chapterDao.getChapterByNumber(insertedBook.bookId, 999).first()

        // Then
        assertNull(result)
    }

    @Test
    fun getChapterCount_returnsCorrectCount() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path/ch3.html")
        )
        chapterDao.insertAll(chapters)

        // When
        val count = chapterDao.getChapterCount(insertedBook.bookId).first()

        // Then
        assertEquals(3, count)
    }

    @Test
    fun getChapterCount_withNoChapters_returnsZero() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()

        // When
        val count = chapterDao.getChapterCount(insertedBook.bookId).first()

        // Then
        assertEquals(0, count)
    }

    @Test
    fun getFirstChapter_returnsFirstChapterByNumber() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 5, chapterTitle = "Ch5", htmlFilePath = "/path/ch5.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path/ch3.html")
        )
        chapterDao.insertAll(chapters)

        // When
        val result = chapterDao.getFirstChapter(insertedBook.bookId).first()

        // Then
        assertNotNull(result)
        assertEquals(1, result?.chapterNumber)
        assertEquals("Ch1", result?.chapterTitle)
    }

    @Test
    fun getFirstChapter_withNoChapters_returnsNull() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()

        // When
        val result = chapterDao.getFirstChapter(insertedBook.bookId).first()

        // Then
        assertNull(result)
    }

    @Test
    fun getLastChapter_returnsLastChapterByNumber() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 5, chapterTitle = "Ch5", htmlFilePath = "/path/ch5.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html")
        )
        chapterDao.insertAll(chapters)

        // When
        val result = chapterDao.getLastChapter(insertedBook.bookId).first()

        // Then
        assertNotNull(result)
        assertEquals(5, result?.chapterNumber)
        assertEquals("Ch5", result?.chapterTitle)
    }

    @Test
    fun getLastChapter_withNoChapters_returnsNull() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()

        // When
        val result = chapterDao.getLastChapter(insertedBook.bookId).first()

        // Then
        assertNull(result)
    }

    @Test
    fun insert_withConflict_replacesExistingChapter() = runTest {
        // Given
        val book = createTestBook()
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()
        val chapter = Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Original", htmlFilePath = "/path/ch1.html")
        chapterDao.insert(chapter)
        val insertedChapter = chapterDao.getChaptersForBook(insertedBook.bookId).first().first()

        // When
        val updatedChapter = insertedChapter.copy(chapterTitle = "Updated")
        chapterDao.insert(updatedChapter)

        // Then
        val result = chapterDao.getChapterById(insertedChapter.chapterId).first()
        assertNotNull(result)
        assertEquals("Updated", result?.chapterTitle)
        assertEquals(1, chapterDao.getChaptersForBook(insertedBook.bookId).first().size)
    }
}

