package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.dao.FakeBookDao
import com.example.mobile_dev_project.data.entities.Book
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class BookRepositoryTest {

    private lateinit var fakeDao: FakeBookDao
    private lateinit var repository: BookRepository

    @Before
    fun setup() {
        fakeDao = FakeBookDao()
        repository = BookRepository(fakeDao)
    }

    @Test
    fun `insert book adds to repository`() = runTest {
        val book = Book(
            title = "Test Book",
            author = "Test Author",
            folderPath = "/test/path",
            sourceUrl = "https://example.com",
            dateAdded = "2024-01-01"
        )

        repository.insert(book)

        val allBooks = repository.allBooks.first()
        assertEquals(1, allBooks.size)
        assertEquals("Test Book", allBooks.first().title)
    }

    @Test
    fun `insertAll adds multiple books`() = runTest {
        val books = listOf(
            Book(title = "Book 1", author = "Author 1", folderPath = "/path1", sourceUrl = "url1", dateAdded = "2024-01-01"),
            Book(title = "Book 2", author = "Author 2", folderPath = "/path2", sourceUrl = "url2", dateAdded = "2024-01-02"),
            Book(title = "Book 3", author = "Author 3", folderPath = "/path3", sourceUrl = "url3", dateAdded = "2024-01-03")
        )

        repository.insertAll(books)

        val allBooks = repository.allBooks.first()
        assertEquals(3, allBooks.size)
    }

    @Test
    fun `update modifies existing book`() = runTest {
        val book = Book(
            bookId = 1,
            title = "Original",
            author = "Original Author",
            folderPath = "/original",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        repository.insert(book)

        val updated = book.copy(title = "Updated", author = "Updated Author")
        repository.update(updated)

        val retrieved = repository.getBookById(1).first()
        assertEquals("Updated", retrieved?.title)
        assertEquals("Updated Author", retrieved?.author)
    }

    @Test
    fun `delete removes book from repository`() = runTest {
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

        val allBooks = repository.allBooks.first()
        assertEquals(0, allBooks.size)
    }

    @Test
    fun `deleteByTitle removes matching book`() = runTest {
        val books = listOf(
            Book(title = "Delete Me", author = "Author 1", folderPath = "/path1", sourceUrl = "url1", dateAdded = "2024-01-01"),
            Book(title = "Keep Me", author = "Author 2", folderPath = "/path2", sourceUrl = "url2", dateAdded = "2024-01-02")
        )
        repository.insertAll(books)

        repository.deleteByTitle("Delete Me")

        val allBooks = repository.allBooks.first()
        assertEquals(1, allBooks.size)
        assertEquals("Keep Me", allBooks.first().title)
    }

    @Test
    fun `getBookById returns correct book`() = runTest {
        val book = Book(
            bookId = 5,
            title = "Find Me",
            author = "Author",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        repository.insert(book)

        val found = repository.getBookById(5).first()

        assertNotNull(found)
        assertEquals("Find Me", found?.title)
    }

    @Test
    fun `getBookById returns null when not found`() = runTest {
        val found = repository.getBookById(999).first()
        assertNull(found)
    }

    @Test
    fun `findBooksByTitle returns partial matches`() = runTest {
        val books = listOf(
            Book(title = "Pride and Prejudice", author = "Austen", folderPath = "/path1", sourceUrl = "url1", dateAdded = "2024-01-01"),
            Book(title = "Great Expectations", author = "Dickens", folderPath = "/path2", sourceUrl = "url2", dateAdded = "2024-01-02"),
            Book(title = "Sense and Sensibility", author = "Austen", folderPath = "/path3", sourceUrl = "url3", dateAdded = "2024-01-03")
        )
        repository.insertAll(books)

        val results = repository.findBooksByTitle("Pride").first()

        assertEquals(1, results.size)
        assertEquals("Pride and Prejudice", results.first().title)
    }

    @Test
    fun `findBooksByTitle is case insensitive`() = runTest {
        val book = Book(
            title = "The Great Gatsby",
            author = "Fitzgerald",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        repository.insert(book)

        val results = repository.findBooksByTitle("gatsby").first()

        assertEquals(1, results.size)
    }

    @Test
    fun `getBooksByAuthor returns books by author sorted by title`() = runTest {
        val books = listOf(
            Book(title = "Emma", author = "Jane Austen", folderPath = "/path1", sourceUrl = "url1", dateAdded = "2024-01-01"),
            Book(title = "1984", author = "George Orwell", folderPath = "/path2", sourceUrl = "url2", dateAdded = "2024-01-02"),
            Book(title = "Pride and Prejudice", author = "Jane Austen", folderPath = "/path3", sourceUrl = "url3", dateAdded = "2024-01-03")
        )
        repository.insertAll(books)

        val austenBooks = repository.getBooksByAuthor("Jane Austen").first()

        assertEquals(2, austenBooks.size)
        assertEquals("Emma", austenBooks[0].title)
        assertEquals("Pride and Prejudice", austenBooks[1].title)
    }

    @Test
    fun `getRecentlyAccessedBooks returns books ordered by access date`() = runTest {
        val books = listOf(
            Book(title = "Book 1", author = "A", folderPath = "/p1", sourceUrl = "u1", dateAdded = "2024-01-01", dateLastAccessed = "2024-01-05"),
            Book(title = "Book 2", author = "B", folderPath = "/p2", sourceUrl = "u2", dateAdded = "2024-01-02", dateLastAccessed = "2024-01-10"),
            Book(title = "Book 3", author = "C", folderPath = "/p3", sourceUrl = "u3", dateAdded = "2024-01-03", dateLastAccessed = null)
        )
        repository.insertAll(books)

        val recent = repository.getRecentlyAccessedBooks(5).first()

        assertEquals(2, recent.size)
        assertEquals("Book 2", recent[0].title)
        assertEquals("Book 1", recent[1].title)
    }

    @Test
    fun `getRecentlyAccessedBooks respects limit`() = runTest {
        val books = (1..5).map { i ->
            Book(
                title = "Book $i",
                author = "Author",
                folderPath = "/path$i",
                sourceUrl = "url$i",
                dateAdded = "2024-01-01",
                dateLastAccessed = "2024-01-0$i"
            )
        }
        repository.insertAll(books)

        val recent = repository.getRecentlyAccessedBooks(3).first()

        assertEquals(3, recent.size)
    }

    @Test
    fun `getRecentlyAddedBooks returns books ordered by date added`() = runTest {
        val books = listOf(
            Book(title = "Old", author = "A", folderPath = "/p1", sourceUrl = "u1", dateAdded = "2024-01-01"),
            Book(title = "New", author = "B", folderPath = "/p2", sourceUrl = "u2", dateAdded = "2024-01-10"),
            Book(title = "Middle", author = "C", folderPath = "/p3", sourceUrl = "u3", dateAdded = "2024-01-05")
        )
        repository.insertAll(books)

        val recent = repository.getRecentlyAddedBooks(5).first()

        assertEquals(3, recent.size)
        assertEquals("New", recent[0].title)
        assertEquals("Middle", recent[1].title)
        assertEquals("Old", recent[2].title)
    }

    @Test
    fun `getRecentlyAddedBooks respects limit`() = runTest {
        val books = (1..10).map { i ->
            Book(
                title = "Book $i",
                author = "Author",
                folderPath = "/path$i",
                sourceUrl = "url$i",
                dateAdded = "2024-01-0${i.toString().padStart(2, '0')}"
            )
        }
        repository.insertAll(books)

        val recent = repository.getRecentlyAddedBooks(5).first()

        assertEquals(5, recent.size)
    }

    @Test
    fun `allBooks returns all inserted books`() = runTest {
        val books = (1..3).map { i ->
            Book(
                title = "Book $i",
                author = "Author $i",
                folderPath = "/path$i",
                sourceUrl = "url$i",
                dateAdded = "2024-01-01"
            )
        }
        repository.insertAll(books)

        val all = repository.allBooks.first()

        assertEquals(3, all.size)
    }

    @Test
    fun `allBooks updates when books are added`() = runTest {
        val initial = repository.allBooks.first()
        assertEquals(0, initial.size)

        val book = Book(
            title = "New Book",
            author = "Author",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        repository.insert(book)

        val updated = repository.allBooks.first()
        assertEquals(1, updated.size)
    }
}