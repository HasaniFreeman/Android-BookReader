package com.example.mobile_dev_project.data.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.database.BookReaderDatabase
import com.example.mobile_dev_project.data.entities.Book
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith

/**
 * Instrumented tests for BookDao
 * Tests all CRUD operations and queries using in-memory database
 */
@RunWith(AndroidJUnit4::class)
class BookDaoTest {

    private lateinit var database: BookReaderDatabase
    private lateinit var bookDao: BookDao

    @Before
    fun setup() {
        // Create in-memory database for testing
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BookReaderDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        bookDao = database.bookDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insert_book_insertsCorrectly() = runTest {
        // Given
        val book = Book(
            title = "Test Book",
            author = "Test Author",
            folderPath = "/test/path",
            sourceUrl = "https://example.com",
            dateAdded = "2024-01-01"
        )

        // When
        bookDao.insert(book)

        // Then
        val allBooks = bookDao.getAllBooks().first()
        assertEquals(1, allBooks.size)
        assertEquals("Test Book", allBooks[0].title)
        assertEquals("Test Author", allBooks[0].author)
        assertTrue(allBooks[0].bookId > 0) // Auto-generated ID should be positive
    }

    @Test
    fun insertAll_insertsMultipleBooks() = runTest {
        // Given
        val books = listOf(
            Book(title = "Book 1", author = "Author 1", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01"),
            Book(title = "Book 2", author = "Author 2", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02"),
            Book(title = "Book 3", author = "Author 3", folderPath = "/path3", sourceUrl = "https://example.com", dateAdded = "2024-01-03")
        )

        // When
        bookDao.insertAll(books)

        // Then
        val allBooks = bookDao.getAllBooks().first()
        assertEquals(3, allBooks.size)
    }

    @Test
    fun update_bookUpdatesCorrectly() = runTest {
        // Given
        val book = Book(title = "Original Title", author = "Author", folderPath = "/path", sourceUrl = "https://example.com", dateAdded = "2024-01-01")
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()

        // When
        val updatedBook = insertedBook.copy(title = "Updated Title", author = "Updated Author")
        bookDao.update(updatedBook)

        // Then
        val result = bookDao.getBookById(insertedBook.bookId).first()
        assertNotNull(result)
        assertEquals("Updated Title", result?.title)
        assertEquals("Updated Author", result?.author)
        assertEquals(insertedBook.bookId, result?.bookId)
    }

    @Test
    fun delete_bookDeletesCorrectly() = runTest {
        // Given
        val book = Book(title = "To Delete", author = "Author", folderPath = "/path", sourceUrl = "https://example.com", dateAdded = "2024-01-01")
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()

        // When
        bookDao.delete(insertedBook)

        // Then
        val allBooks = bookDao.getAllBooks().first()
        assertEquals(0, allBooks.size)
    }

    @Test
    fun deleteByTitle_deletesMatchingBooks() = runTest {
        // Given
        val book1 = Book(title = "Same Title", author = "Author 1", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01")
        val book2 = Book(title = "Different Title", author = "Author 2", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        val book3 = Book(title = "Same Title", author = "Author 3", folderPath = "/path3", sourceUrl = "https://example.com", dateAdded = "2024-01-03")
        bookDao.insertAll(listOf(book1, book2, book3))

        // When
        bookDao.deleteByTitle("Same Title")

        // Then
        val allBooks = bookDao.getAllBooks().first()
        assertEquals(1, allBooks.size)
        assertEquals("Different Title", allBooks[0].title)
    }

    @Test
    fun getAllBooks_returnsAllBooks() = runTest {
        // Given
        val books = listOf(
            Book(title = "Book 1", author = "Author", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01"),
            Book(title = "Book 2", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02")
        )
        bookDao.insertAll(books)

        // When
        val result = bookDao.getAllBooks().first()

        // Then
        assertEquals(2, result.size)
    }

    @Test
    fun getBookById_returnsCorrectBook() = runTest {
        // Given
        val book = Book(title = "Test Book", author = "Author", folderPath = "/path", sourceUrl = "https://example.com", dateAdded = "2024-01-01")
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()

        // When
        val result = bookDao.getBookById(insertedBook.bookId).first()

        // Then
        assertNotNull(result)
        assertEquals("Test Book", result?.title)
        assertEquals(insertedBook.bookId, result?.bookId)
    }

    @Test
    fun getBookById_withNonExistentId_returnsNull() = runTest {
        // When
        val result = bookDao.getBookById(999).first()

        // Then
        assertNull(result)
    }

    @Test
    fun findBooksByTitle_returnsMatchingBooks() = runTest {
        // Given
        val books = listOf(
            Book(title = "The Great Gatsby", author = "Author", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01"),
            Book(title = "Great Expectations", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02"),
            Book(title = "Pride and Prejudice", author = "Author", folderPath = "/path3", sourceUrl = "https://example.com", dateAdded = "2024-01-03")
        )
        bookDao.insertAll(books)

        // When
        val result = bookDao.findBooksByTitle("Great").first()

        // Then
        assertEquals(2, result.size)
        assertTrue(result.all { it.title.contains("Great", ignoreCase = true) })
    }

    @Test
    fun findBooksByTitle_withNoMatches_returnsEmpty() = runTest {
        // Given
        val book = Book(title = "Test Book", author = "Author", folderPath = "/path", sourceUrl = "https://example.com", dateAdded = "2024-01-01")
        bookDao.insert(book)

        // When
        val result = bookDao.findBooksByTitle("NonExistent").first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun getBooksByAuthor_returnsMatchingBooks() = runTest {
        // Given
        val books = listOf(
            Book(title = "Book 1", author = "Jane Austen", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01"),
            Book(title = "Book 2", author = "Jane Austen", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02"),
            Book(title = "Book 3", author = "Charles Dickens", folderPath = "/path3", sourceUrl = "https://example.com", dateAdded = "2024-01-03")
        )
        bookDao.insertAll(books)

        // When
        val result = bookDao.getBooksByAuthor("Jane Austen").first()

        // Then
        assertEquals(2, result.size)
        assertTrue(result.all { it.author == "Jane Austen" })
        // Check ordering by title
        assertEquals("Book 1", result[0].title)
        assertEquals("Book 2", result[1].title)
    }

    @Test
    fun getRecentlyAccessedBooks_returnsBooksOrderedByLastAccessed() = runTest {
        // Given
        val books = listOf(
            Book(title = "Book 1", author = "Author", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01", dateLastAccessed = "2024-01-05"),
            Book(title = "Book 2", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02", dateLastAccessed = "2024-01-06"),
            Book(title = "Book 3", author = "Author", folderPath = "/path3", sourceUrl = "https://example.com", dateAdded = "2024-01-03", dateLastAccessed = null)
        )
        bookDao.insertAll(books)

        // When
        val result = bookDao.getRecentlyAccessedBooks(10).first()

        // Then
        assertEquals(2, result.size) // Only books with dateLastAccessed
        assertEquals("Book 2", result[0].title) // Most recent first
        assertEquals("Book 1", result[1].title)
    }

    @Test
    fun getRecentlyAccessedBooks_withLimit_respectsLimit() = runTest {
        // Given
        val books = (1..5).map { i ->
            Book(
                title = "Book $i",
                author = "Author",
                folderPath = "/path$i",
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-0$i",
                dateLastAccessed = "2024-01-0$i"
            )
        }
        bookDao.insertAll(books)

        // When
        val result = bookDao.getRecentlyAccessedBooks(3).first()

        // Then
        assertEquals(3, result.size)
    }

    @Test
    fun getRecentlyAddedBooks_returnsBooksOrderedByDateAdded() = runTest {
        // Given
        val books = listOf(
            Book(title = "Book 1", author = "Author", folderPath = "/path1", sourceUrl = "https://example.com", dateAdded = "2024-01-01"),
            Book(title = "Book 2", author = "Author", folderPath = "/path2", sourceUrl = "https://example.com", dateAdded = "2024-01-02"),
            Book(title = "Book 3", author = "Author", folderPath = "/path3", sourceUrl = "https://example.com", dateAdded = "2024-01-03")
        )
        bookDao.insertAll(books)

        // When
        val result = bookDao.getRecentlyAddedBooks(10).first()

        // Then
        assertEquals(3, result.size)
        assertEquals("Book 3", result[0].title) // Most recent first
        assertEquals("Book 2", result[1].title)
        assertEquals("Book 1", result[2].title)
    }

    @Test
    fun getRecentlyAddedBooks_withLimit_respectsLimit() = runTest {
        // Given
        val books = (1..5).map { i ->
            Book(
                title = "Book $i",
                author = "Author",
                folderPath = "/path$i",
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-0$i"
            )
        }
        bookDao.insertAll(books)

        // When
        val result = bookDao.getRecentlyAddedBooks(2).first()

        // Then
        assertEquals(2, result.size)
    }

    @Test
    fun insert_withConflict_replacesExistingBook() = runTest {
        // Given
        val book = Book(title = "Test Book", author = "Author", folderPath = "/path", sourceUrl = "https://example.com", dateAdded = "2024-01-01")
        bookDao.insert(book)
        val insertedBook = bookDao.getAllBooks().first().first()

        // When - Insert with same ID (should replace)
        val updatedBook = insertedBook.copy(title = "Updated Title")
        bookDao.insert(updatedBook)

        // Then
        val result = bookDao.getBookById(insertedBook.bookId).first()
        assertNotNull(result)
        assertEquals("Updated Title", result?.title)
        assertEquals(1, bookDao.getAllBooks().first().size) // Should still be 1, not 2
    }
}

