package com.example.mobile_dev_project.data.entities

import org.junit.Assert.*
import org.junit.Test

class BookTest {

    @Test
    fun `book creation with all fields should work correctly`() {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Test Author",
            coverImagePath = "/path/to/cover.jpg",
            folderPath = "/path/to/book",
            sourceUrl = "https://example.com/book",
            dateAdded = "2025-01-01",
            dateLastAccessed = "2025-01-02"
        )

        assertEquals(1, book.bookId)
        assertEquals("Test Book", book.title)
        assertEquals("Test Author", book.author)
        assertEquals("/path/to/cover.jpg", book.coverImagePath)
        assertEquals("/path/to/book", book.folderPath)
        assertEquals("https://example.com/book", book.sourceUrl)
        assertEquals("2025-01-01", book.dateAdded)
        assertEquals("2025-01-02", book.dateLastAccessed)
    }

    @Test
    fun `book creation with minimal required fields should work correctly`() {
        val book = Book(
            title = "Test Book",
            author = "Test Author",
            folderPath = "/test/path",
            sourceUrl = "https://example.com/test",
            dateAdded = "2025-01-01"
        )

        // auto-generated ID
        assertEquals(0, book.bookId)
        assertEquals("Test Book", book.title)
        assertEquals("Test Author", book.author)

        // Optional field
        assertNull(book.coverImagePath)
        assertEquals("/test/path", book.folderPath)
        assertEquals("https://example.com/test", book.sourceUrl)
        assertEquals("2025-01-01", book.dateAdded)

        // Optional field
        assertNull(book.dateLastAccessed)
    }

    @Test
    fun `book with null optional fields should work correctly`() {
        val book = Book(
            bookId = 5,
            title = "Book",
            author = "Author",
            coverImagePath = null,
            folderPath = "/some/path",
            sourceUrl = "https://example.com/nocover",
            dateAdded = "2024-01-01",
            dateLastAccessed = null
        )

        assertNull(book.coverImagePath)
        assertNull(book.dateLastAccessed)
        assertNotNull(book.title)
        assertNotNull(book.author)
    }

    @Test
    fun `book copy should create new instance with updated fields`() {
        val originalBook = Book(
            bookId = 1,
            title = "Original Title",
            author = "Original Author",
            folderPath = "/original/path",
            sourceUrl = "https://example.com/original",
            dateAdded = "2025-01-01"
        )

        val updatedBook = originalBook.copy(
            title = "Updated Title",
            dateLastAccessed = "2025-01-02"
        )

        assertEquals(1, updatedBook.bookId)
        assertEquals("Updated Title", updatedBook.title)
        assertEquals("Original Author", updatedBook.author)
        assertEquals("2025-01-02", updatedBook.dateLastAccessed)
    }

    @Test
    fun `two books with same data should be equal`() {
        val book1 = Book(
            bookId = 1,
            title = "Same Book",
            author = "Same Author",
            folderPath = "/same/path",
            sourceUrl = "https://example.com/same",
            dateAdded = "2024-01-01"
        )

        val book2 = Book(
            bookId = 1,
            title = "Same Book",
            author = "Same Author",
            folderPath = "/same/path",
            sourceUrl = "https://example.com/same",
            dateAdded = "2024-01-01"
        )

        assertEquals(book1, book2)
        assertEquals(book1.hashCode(), book2.hashCode())
    }

    @Test
    fun `two books with different data should not be equal`() {
        val book1 = Book(
            bookId = 1,
            title = "Book One",
            author = "Author One",
            folderPath = "/path/one",
            sourceUrl = "https://example.com/one",
            dateAdded = "2024-01-01"
        )

        val book2 = Book(
            bookId = 2,
            title = "Book Two",
            author = "Author Two",
            folderPath = "/path/two",
            sourceUrl = "https://example.com/two",
            dateAdded = "2024-01-02"
        )

        assertNotEquals(book1, book2)
    }
}