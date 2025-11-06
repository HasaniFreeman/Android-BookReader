package com.example.mobile_dev_project.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.runner.RunWith
import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.database.BookReaderDatabase
import com.example.mobile_dev_project.data.entities.Book
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

/**
 * Integration tests for BookRepository
 * Tests repository methods using real DAO with in-memory database
 */
@RunWith(AndroidJUnit4::class)
class BookRepositoryTest {

    private lateinit var database: BookReaderDatabase
    private lateinit var bookDao: BookDao
    private lateinit var bookRepository: BookRepository

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BookReaderDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        bookDao = database.bookDao()
        bookRepository = BookRepository(bookDao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun allBooks_flow_emitsAllBooks() = runTest {
        // Given
        val books = listOf(
            Book(title = "Book 1", author = "Author", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01"),
            Book(title = "Book 2", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        )
        bookDao.insertAll(books)

        // When
        val result = bookRepository.allBooks.first()

        // Then
        assertEquals(2, result.size)
    }

    @Test
    fun insert_delegatesToDao() = runTest {
        // Given
        val book = Book(title = "Test Book", author = "Author", folderPath = "/path", sourceUrl = "https://example.com", dateAdded = "2024-01-01")

        // When
        bookRepository.insert(book)

        // Then
        val result = bookRepository.allBooks.first()
        assertEquals(1, result.size)
        assertEquals("Test Book", result[0].title)
    }

    @Test
    fun insertAll_delegatesToDao() = runTest {
        // Given
        val books = listOf(
            Book(title = "Book 1", author = "Author", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01"),
            Book(title = "Book 2", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        )

        // When
        bookRepository.insertAll(books)

        // Then
        val result = bookRepository.allBooks.first()
        assertEquals(2, result.size)
    }

    @Test
    fun update_delegatesToDao() = runTest {
        // Given
        val book = Book(title = "Original", author = "Author", folderPath = "/path", sourceUrl = "https://example.com", dateAdded = "2024-01-01")
        bookRepository.insert(book)
        val insertedBook = bookRepository.allBooks.first().first()

        // When
        val updatedBook = insertedBook.copy(title = "Updated")
        bookRepository.update(updatedBook)

        // Then
        val result = bookRepository.getBookById(insertedBook.bookId).first()
        assertEquals("Updated", result?.title)
    }

    @Test
    fun delete_delegatesToDao() = runTest {
        // Given
        val book = Book(title = "To Delete", author = "Author", folderPath = "/path", sourceUrl = "https://example.com", dateAdded = "2024-01-01")
        bookRepository.insert(book)
        val insertedBook = bookRepository.allBooks.first().first()

        // When
        bookRepository.delete(insertedBook)

        // Then
        val result = bookRepository.allBooks.first()
        assertEquals(0, result.size)
    }

    @Test
    fun deleteByTitle_delegatesToDao() = runTest {
        // Given
        val books = listOf(
            Book(title = "Same Title", author = "Author", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01"),
            Book(title = "Different", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        )
        bookRepository.insertAll(books)

        // When
        bookRepository.deleteByTitle("Same Title")

        // Then
        val result = bookRepository.allBooks.first()
        assertEquals(1, result.size)
        assertEquals("Different", result[0].title)
    }

    @Test
    fun getBookById_delegatesToDao() = runTest {
        // Given
        val book = Book(title = "Test Book", author = "Author", folderPath = "/path", sourceUrl = "https://example.com", dateAdded = "2024-01-01")
        bookRepository.insert(book)
        val insertedBook = bookRepository.allBooks.first().first()

        // When
        val result = bookRepository.getBookById(insertedBook.bookId).first()

        // Then
        assertNotNull(result)
        assertEquals("Test Book", result?.title)
    }

    @Test
    fun findBooksByTitle_delegatesToDao() = runTest {
        // Given
        val books = listOf(
            Book(title = "The Great Gatsby", author = "Author", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01"),
            Book(title = "Great Expectations", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        )
        bookRepository.insertAll(books)

        // When
        val result = bookRepository.findBooksByTitle("Great").first()

        // Then
        assertEquals(2, result.size)
    }

    @Test
    fun getBooksByAuthor_delegatesToDao() = runTest {
        // Given
        val books = listOf(
            Book(title = "Book 1", author = "Jane Austen", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01"),
            Book(title = "Book 2", author = "Jane Austen", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        )
        bookRepository.insertAll(books)

        // When
        val result = bookRepository.getBooksByAuthor("Jane Austen").first()

        // Then
        assertEquals(2, result.size)
        assertTrue(result.all { it.author == "Jane Austen" })
    }

    @Test
    fun getRecentlyAccessedBooks_delegatesToDao() = runTest {
        // Given
        val books = listOf(
            Book(title = "Book 1", author = "Author", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01", dateLastAccessed = "2024-01-05"),
            Book(title = "Book 2", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02", dateLastAccessed = null)
        )
        bookRepository.insertAll(books)

        // When
        val result = bookRepository.getRecentlyAccessedBooks(10).first()

        // Then
        assertEquals(1, result.size)
        assertEquals("Book 1", result[0].title)
    }

    @Test
    fun getRecentlyAddedBooks_delegatesToDao() = runTest {
        // Given
        val books = listOf(
            Book(title = "Book 1", author = "Author", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01"),
            Book(title = "Book 2", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        )
        bookRepository.insertAll(books)

        // When
        val result = bookRepository.getRecentlyAddedBooks(10).first()

        // Then
        assertEquals(2, result.size)
        assertEquals("Book 2", result[0].title) // Most recent first
    }
}

