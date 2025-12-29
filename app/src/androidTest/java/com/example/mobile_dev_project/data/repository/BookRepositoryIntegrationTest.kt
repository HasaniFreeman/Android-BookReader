package com.example.mobile_dev_project.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.database.BookReaderDatabase
import com.example.mobile_dev_project.data.entities.Book
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class BookRepositoryIntegrationTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var database: BookReaderDatabase

    @Inject
    lateinit var repository: BookRepository

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertAndRetrieveBook() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Test Author",
            folderPath = "/test/path",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        repository.insert(book)

        val retrieved = repository.getBookById(1).first()
        assertNotNull(retrieved)
        assertEquals("Test Book", retrieved?.title)
        assertEquals("Test Author", retrieved?.author)
    }

    @Test
    fun insertMultipleBooksAndRetrieveAll() = runTest {
        val books = listOf(
            Book(bookId = 1, title = "Book 1", author = "Author 1", folderPath = "/path1", sourceUrl = "url1", dateAdded = "2024-01-01"),
            Book(bookId = 2, title = "Book 2", author = "Author 2", folderPath = "/path2", sourceUrl = "url2", dateAdded = "2024-01-02"),
            Book(bookId = 3, title = "Book 3", author = "Author 3", folderPath = "/path3", sourceUrl = "url3", dateAdded = "2024-01-03")
        )

        repository.insertAll(books)

        val allBooks = repository.allBooks.first()
        assertEquals(3, allBooks.size)
    }

    @Test
    fun updateBookAndVerifyChanges() = runTest {
        val book = Book(
            bookId = 1,
            title = "Original Title",
            author = "Original Author",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        repository.insert(book)

        val updatedBook = book.copy(title = "Updated Title", author = "Updated Author")
        repository.update(updatedBook)

        val retrieved = repository.getBookById(1).first()
        assertEquals("Updated Title", retrieved?.title)
        assertEquals("Updated Author", retrieved?.author)
    }

    @Test
    fun deleteBookRemovesFromDatabase() = runTest {
        val book = Book(
            bookId = 1,
            title = "To Delete",
            author = "Author",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        repository.insert(book)

        repository.delete(book)

        val retrieved = repository.getBookById(1).first()
        assertNull(retrieved)
    }

    @Test
    fun findBooksByTitleFindsMatches() = runTest {
        val books = listOf(
            Book(bookId = 1, title = "Harry Potter", author = "Rowling", folderPath = "/path1", sourceUrl = "url1", dateAdded = "2024-01-01"),
            Book(bookId = 2, title = "Lord of the Rings", author = "Tolkien", folderPath = "/path2", sourceUrl = "url2", dateAdded = "2024-01-02"),
            Book(bookId = 3, title = "Harry Dresden", author = "Butcher", folderPath = "/path3", sourceUrl = "url3", dateAdded = "2024-01-03")
        )
        repository.insertAll(books)

        val results = repository.findBooksByTitle("Harry").first()
        assertEquals(2, results.size)
        assertTrue(results.any { it.title == "Harry Potter" })
        assertTrue(results.any { it.title == "Harry Dresden" })
    }

    @Test
    fun getBooksByAuthorReturnsCorrectBooks() = runTest {
        val books = listOf(
            Book(bookId = 1, title = "Book 1", author = "Tolkien", folderPath = "/path1", sourceUrl = "url1", dateAdded = "2024-01-01"),
            Book(bookId = 2, title = "Book 2", author = "Rowling", folderPath = "/path2", sourceUrl = "url2", dateAdded = "2024-01-02"),
            Book(bookId = 3, title = "Book 3", author = "Tolkien", folderPath = "/path3", sourceUrl = "url3", dateAdded = "2024-01-03")
        )
        repository.insertAll(books)

        val tolkienBooks = repository.getBooksByAuthor("Tolkien").first()
        assertEquals(2, tolkienBooks.size)
        assertTrue(tolkienBooks.all { it.author == "Tolkien" })
    }

    @Test
    fun getRecentlyAccessedBooksReturnsInCorrectOrder() = runTest {
        val books = listOf(
            Book(bookId = 1, title = "Book 1", author = "A", folderPath = "/p1", sourceUrl = "u1", dateAdded = "2024-01-01", dateLastAccessed = "2024-01-01 10:00:00"),
            Book(bookId = 2, title = "Book 2", author = "B", folderPath = "/p2", sourceUrl = "u2", dateAdded = "2024-01-02", dateLastAccessed = "2024-01-03 10:00:00"),
            Book(bookId = 3, title = "Book 3", author = "C", folderPath = "/p3", sourceUrl = "u3", dateAdded = "2024-01-03", dateLastAccessed = "2024-01-02 10:00:00")
        )
        repository.insertAll(books)

        val recentBooks = repository.getRecentlyAccessedBooks(3).first()
        assertEquals(3, recentBooks.size)
        assertEquals(2, recentBooks[0].bookId)
        assertEquals(3, recentBooks[1].bookId)
        assertEquals(1, recentBooks[2].bookId)
    }

    @Test
    fun getRecentlyAddedBooksReturnsInCorrectOrder() = runTest {
        val books = listOf(
            Book(bookId = 1, title = "Book 1", author = "A", folderPath = "/p1", sourceUrl = "u1", dateAdded = "2024-01-01 10:00:00"),
            Book(bookId = 2, title = "Book 2", author = "B", folderPath = "/p2", sourceUrl = "u2", dateAdded = "2024-01-03 10:00:00"),
            Book(bookId = 3, title = "Book 3", author = "C", folderPath = "/p3", sourceUrl = "u3", dateAdded = "2024-01-02 10:00:00")
        )
        repository.insertAll(books)

        val recentBooks = repository.getRecentlyAddedBooks(3).first()
        assertEquals(3, recentBooks.size)
        assertEquals(2, recentBooks[0].bookId)
        assertEquals(3, recentBooks[1].bookId)
        assertEquals(1, recentBooks[2].bookId)
    }

    @Test
    fun realtimeFlowUpdatesWhenDataChanges() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test",
            author = "Author",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        repository.insert(book)

        var booksCount = repository.allBooks.first().size
        assertEquals(1, booksCount)

        repository.delete(book)

        booksCount = repository.allBooks.first().size
        assertEquals(0, booksCount)
    }
}