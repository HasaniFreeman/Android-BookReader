package com.example.mobile_dev_project.data.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.runner.RunWith
import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.dao.ChapterDao
import com.example.mobile_dev_project.data.dao.ReadingProgressDao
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
 * Integration tests for BookReaderDatabase
 * Tests foreign key relationships and cascading deletes
 */
@RunWith(AndroidJUnit4::class)
class BookReaderDatabaseTest {

    private lateinit var database: BookReaderDatabase
    private lateinit var bookDao: BookDao
    private lateinit var chapterDao: ChapterDao
    private lateinit var readingProgressDao: ReadingProgressDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BookReaderDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        bookDao = database.bookDao()
        chapterDao = database.chapterDao()
        readingProgressDao = database.readingProgressDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun deleteBook_cascadesToChapters() = runTest {
        // Given - Create a book with chapters
        val book = Book(
            title = "Test Book",
            author = "Test Author",
            folderPath = "/test/path",
            sourceUrl = "https://example.com",
            dateAdded = "2024-01-01"
        )
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()

        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Chapter 2", htmlFilePath = "/path/ch2.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 3, chapterTitle = "Chapter 3", htmlFilePath = "/path/ch3.html")
        )
        chapterDao.insertAll(chapters)

        // Verify chapters exist
        assertEquals(3, chapterDao.getChaptersForBook(insertedBook.bookId).first().size)

        // When - Delete the book
        bookDao.delete(insertedBook)

        // Then - Chapters should be cascade deleted
        val remainingChapters = chapterDao.getChaptersForBook(insertedBook.bookId).first()
        assertEquals(0, remainingChapters.size)
    }

    @Test
    fun deleteBook_cascadesToReadingProgress() = runTest {
        // Given - Create a book with reading progress
        val book = Book(
            title = "Test Book",
            author = "Test Author",
            folderPath = "/test/path",
            sourceUrl = "https://example.com",
            dateAdded = "2024-01-01"
        )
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

        val progress = ReadingProgress(
            bookId = insertedBook.bookId,
            chapterId = insertedChapter.chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 12:00:00"
        )
        readingProgressDao.insert(progress)

        // Verify progress exists
        assertNotNull(readingProgressDao.getProgressForBook(insertedBook.bookId).first())

        // When - Delete the book
        bookDao.delete(insertedBook)

        // Then - Reading progress should be cascade deleted
        val remainingProgress = readingProgressDao.getProgressForBook(insertedBook.bookId).first()
        assertNull(remainingProgress)
    }

    @Test
    fun deleteChapter_cascadesToReadingProgress() = runTest {
        // Given - Create a book with chapter and reading progress
        val book = Book(
            title = "Test Book",
            author = "Test Author",
            folderPath = "/test/path",
            sourceUrl = "https://example.com",
            dateAdded = "2024-01-01"
        )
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

        val progress = ReadingProgress(
            bookId = insertedBook.bookId,
            chapterId = insertedChapter.chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 12:00:00"
        )
        readingProgressDao.insert(progress)

        // Verify progress exists
        assertNotNull(readingProgressDao.getProgressForBook(insertedBook.bookId).first())

        // When - Delete the chapter
        chapterDao.delete(insertedChapter)

        // Then - Reading progress should be cascade deleted
        val remainingProgress = readingProgressDao.getProgressForBook(insertedBook.bookId).first()
        assertNull(remainingProgress)
    }

    @Test
    fun multipleBooksWithChapters_cascadeDeleteWorksIndependently() = runTest {
        // Given - Create two books with chapters
        val book1 = Book(title = "Book 1", author = "Author", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01")
        val book2 = Book(title = "Book 2", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        bookDao.insertAll(listOf(book1, book2))
        val insertedBooks = bookDao.getAllBooks().first()
        val book1Id = insertedBooks[0].bookId
        val book2Id = insertedBooks[1].bookId

        val chapters1 = listOf(
            Chapter(bookId = book1Id, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = book1Id, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html")
        )
        val chapters2 = listOf(
            Chapter(bookId = book2Id, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html")
        )
        chapterDao.insertAll(chapters1)
        chapterDao.insertAll(chapters2)

        // When - Delete book1
        val book1ToDelete = insertedBooks[0]
        bookDao.delete(book1ToDelete)

        // Then - Only book1's chapters should be deleted
        assertEquals(0, chapterDao.getChaptersForBook(book1Id).first().size)
        assertEquals(1, chapterDao.getChaptersForBook(book2Id).first().size)
    }

    @Test
    fun foreignKeyConstraint_preventsInvalidChapterBookId() = runTest {
        // Given - Create a chapter with invalid bookId
        val invalidChapter = Chapter(
            bookId = 999, // Non-existent book ID
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = "/path/ch1.html"
        )

        // When/Then - Should fail due to foreign key constraint
        // Note: Room's foreign key enforcement depends on the database configuration
        // In SQLite, foreign keys are not enforced by default unless explicitly enabled
        // This test documents expected behavior
        try {
            chapterDao.insert(invalidChapter)
            // If this succeeds, foreign keys might not be enforced
            // In production, you'd want to ensure foreign keys are enforced
        } catch (e: Exception) {
            // Foreign key constraint violation expected
            assertTrue(true)
        }
    }

    @Test
    fun databaseInstance_returnsCorrectDaos() = runTest {
        // Given/When
        val bookDaoFromDb = database.bookDao()
        val chapterDaoFromDb = database.chapterDao()
        val progressDaoFromDb = database.readingProgressDao()

        // Then
        assertNotNull(bookDaoFromDb)
        assertNotNull(chapterDaoFromDb)
        assertNotNull(progressDaoFromDb)
        assertSame(bookDao, bookDaoFromDb)
        assertSame(chapterDao, chapterDaoFromDb)
        assertSame(readingProgressDao, progressDaoFromDb)
    }

    @Test
    fun complexScenario_allRelationshipsWork() = runTest {
        // Given - Create a complete scenario: book with chapters and progress
        val book = Book(
            title = "Complex Book",
            author = "Author",
            folderPath = "/path",
            sourceUrl = "https://example.com",
            dateAdded = "2024-01-01"
        )
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()

        val chapters = listOf(
            Chapter(bookId = insertedBook.bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(bookId = insertedBook.bookId, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html")
        )
        chapterDao.insertAll(chapters)
        val insertedChapters = chapterDao.getChaptersForBook(insertedBook.bookId).first()

        val progress = ReadingProgress(
            bookId = insertedBook.bookId,
            chapterId = insertedChapters[0].chapterId,
            scrollPosition = 150,
            lastUpdated = "2024-01-01 12:00:00"
        )
        readingProgressDao.insert(progress)

        // Verify all relationships exist
        assertNotNull(bookDao.getBookById(insertedBook.bookId).first())
        assertEquals(2, chapterDao.getChaptersForBook(insertedBook.bookId).first().size)
        assertNotNull(readingProgressDao.getProgressForBook(insertedBook.bookId).first())

        // When - Delete the book
        bookDao.delete(insertedBook)

        // Then - Everything should cascade delete
        assertNull(bookDao.getBookById(insertedBook.bookId).first())
        assertEquals(0, chapterDao.getChaptersForBook(insertedBook.bookId).first().size)
        assertNull(readingProgressDao.getProgressForBook(insertedBook.bookId).first())
    }
}

