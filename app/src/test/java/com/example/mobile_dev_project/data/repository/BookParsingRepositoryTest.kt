package com.example.mobile_dev_project.data.repository

import android.content.Context
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class BookParsingRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var mockContext: Context
    private lateinit var mockBookRepository: BookRepository
    private lateinit var mockChapterRepository: ChapterRepository
    private lateinit var mockFileRepository: FileRepository
    private lateinit var repository: BookParsingRepository

    @Before
    fun setup() {
        mockContext = mockk(relaxed = true)
        mockBookRepository = mockk(relaxed = true)
        mockChapterRepository = mockk(relaxed = true)
        mockFileRepository = mockk(relaxed = true)

        repository = BookParsingRepository(
            mockContext,
            mockBookRepository,
            mockChapterRepository,
            mockFileRepository
        )
    }

    @After
    fun teardown() {
        unmockkAll()
    }

    @Test
    fun `parseAndSaveBook returns null for nonexistent folder`() = runTest {
        val result = repository.parseAndSaveBook("/nonexistent/path", "https://example.com")

        assertNull(result)
    }

    @Test
    fun `parseAndSaveBook returns null when no HTML file found`() = runTest {
        val folder = tempFolder.newFolder("book")
        File(folder, "random.txt").createNewFile()

        val result = repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        assertNull(result)
    }

    @Test
    fun `parseAndSaveBook finds index html file`() = runTest {
        val folder = tempFolder.newFolder("book")
        val htmlFile = File(folder, "index.html")
        htmlFile.writeText("""
            <html>
            <head><title>Test Book</title></head>
            <body>
                <h1>Chapter 1</h1>
                <p>Content here</p>
            </body>
            </html>
        """.trimIndent())

        val bookFolder = tempFolder.newFolder("books", "test_book")
        every { mockFileRepository.createBookFolder(any()) } returns bookFolder
        coEvery { mockBookRepository.insert(any()) } just Runs
        coEvery { mockBookRepository.findBooksByTitle(any()) } returns flowOf(
            listOf(com.example.mobile_dev_project.data.entities.Book(
                bookId = 1,
                title = "Test Book",
                author = "Unknown Author",
                folderPath = bookFolder.absolutePath,
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-01"
            ))
        )
        coEvery { mockChapterRepository.insertAll(any()) } just Runs

        val result = repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        assertNotNull(result)
        coVerify { mockBookRepository.insert(any()) }
    }

    @Test
    fun `parseAndSaveBook finds pg pattern HTML file`() = runTest {
        val folder = tempFolder.newFolder("book")
        val htmlFile = File(folder, "pg12345-h.html")
        htmlFile.writeText("""
            <html>
            <head><title>Pride and Prejudice</title></head>
            <body><h1>Chapter I</h1><p>Content</p></body>
            </html>
        """.trimIndent())

        val bookFolder = tempFolder.newFolder("books", "pride_and_prejudice")
        every { mockFileRepository.createBookFolder(any()) } returns bookFolder
        coEvery { mockBookRepository.insert(any()) } just Runs
        coEvery { mockBookRepository.findBooksByTitle(any()) } returns flowOf(
            listOf(com.example.mobile_dev_project.data.entities.Book(
                bookId = 1,
                title = "Pride and Prejudice",
                author = "Unknown Author",
                folderPath = bookFolder.absolutePath,
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-01"
            ))
        )
        coEvery { mockChapterRepository.insertAll(any()) } just Runs

        val result = repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        assertNotNull(result)
    }

    @Test
    fun `parseAndSaveBook extracts title from title tag`() = runTest {
        val folder = tempFolder.newFolder("book")
        val htmlFile = File(folder, "index.html")
        htmlFile.writeText("""
            <html>
            <head><title>My Great Novel</title></head>
            <body><p>Content</p></body>
            </html>
        """.trimIndent())

        val bookFolder = tempFolder.newFolder("books", "my_great_novel")
        every { mockFileRepository.createBookFolder(any()) } returns bookFolder

        val capturedBook = slot<com.example.mobile_dev_project.data.entities.Book>()
        coEvery { mockBookRepository.insert(capture(capturedBook)) } just Runs
        coEvery { mockBookRepository.findBooksByTitle(any()) } returns flowOf(
            listOf(com.example.mobile_dev_project.data.entities.Book(
                bookId = 1,
                title = "My Great Novel",
                author = "Unknown Author",
                folderPath = bookFolder.absolutePath,
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-01"
            ))
        )
        coEvery { mockChapterRepository.insertAll(any()) } just Runs

        repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        assertEquals("My Great Novel", capturedBook.captured.title)
    }

    @Test
    fun `parseAndSaveBook cleans Gutenberg title format`() = runTest {
        val folder = tempFolder.newFolder("book")
        val htmlFile = File(folder, "index.html")
        htmlFile.writeText("""
            <html>
            <head><title>The Project Gutenberg eBook of Pride and Prejudice, by Jane Austen</title></head>
            <body><p>Content</p></body>
            </html>
        """.trimIndent())

        val bookFolder = tempFolder.newFolder("books", "pride_and_prejudice")
        every { mockFileRepository.createBookFolder(any()) } returns bookFolder

        val capturedBook = slot<com.example.mobile_dev_project.data.entities.Book>()
        coEvery { mockBookRepository.insert(capture(capturedBook)) } just Runs
        coEvery { mockBookRepository.findBooksByTitle(any()) } returns flowOf(
            listOf(com.example.mobile_dev_project.data.entities.Book(
                bookId = 1,
                title = "Pride and Prejudice",
                author = "Unknown Author",
                folderPath = bookFolder.absolutePath,
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-01"
            ))
        )
        coEvery { mockChapterRepository.insertAll(any()) } just Runs

        repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        assertEquals("Pride and Prejudice", capturedBook.captured.title)
    }

    @Test
    fun `parseAndSaveBook extracts author from meta tag`() = runTest {
        val folder = tempFolder.newFolder("book")
        val htmlFile = File(folder, "index.html")
        htmlFile.writeText("""
            <html>
            <head>
                <title>Test Book</title>
                <meta name="author" content="Jane Austen">
            </head>
            <body><p>Content</p></body>
            </html>
        """.trimIndent())

        val bookFolder = tempFolder.newFolder("books", "test_book")
        every { mockFileRepository.createBookFolder(any()) } returns bookFolder

        val capturedBook = slot<com.example.mobile_dev_project.data.entities.Book>()
        coEvery { mockBookRepository.insert(capture(capturedBook)) } just Runs
        coEvery { mockBookRepository.findBooksByTitle(any()) } returns flowOf(
            listOf(com.example.mobile_dev_project.data.entities.Book(
                bookId = 1,
                title = "Test Book",
                author = "Jane Austen",
                folderPath = bookFolder.absolutePath,
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-01"
            ))
        )
        coEvery { mockChapterRepository.insertAll(any()) } just Runs

        repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        assertEquals("Jane Austen", capturedBook.captured.author)
    }

    @Test
    fun `parseAndSaveBook uses Unknown Author as fallback`() = runTest {
        val folder = tempFolder.newFolder("book")
        val htmlFile = File(folder, "index.html")
        htmlFile.writeText("""
            <html>
            <head><title>Test Book</title></head>
            <body><p>Content</p></body>
            </html>
        """.trimIndent())

        val bookFolder = tempFolder.newFolder("books", "test_book")
        every { mockFileRepository.createBookFolder(any()) } returns bookFolder

        val capturedBook = slot<com.example.mobile_dev_project.data.entities.Book>()
        coEvery { mockBookRepository.insert(capture(capturedBook)) } just Runs
        coEvery { mockBookRepository.findBooksByTitle(any()) } returns flowOf(
            listOf(com.example.mobile_dev_project.data.entities.Book(
                bookId = 1,
                title = "Test Book",
                author = "Unknown Author",
                folderPath = bookFolder.absolutePath,
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-01"
            ))
        )
        coEvery { mockChapterRepository.insertAll(any()) } just Runs

        repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        assertEquals("Unknown Author", capturedBook.captured.author)
    }

    @Test
    fun `parseAndSaveBook creates book folder with sanitized name`() = runTest {
        val folder = tempFolder.newFolder("book")
        val htmlFile = File(folder, "index.html")
        htmlFile.writeText("""
            <html>
            <head><title>Book: With Special! Characters?</title></head>
            <body><p>Content</p></body>
            </html>
        """.trimIndent())

        val bookFolder = tempFolder.newFolder("books", "book_with_special_characters")
        every { mockFileRepository.createBookFolder(any()) } returns bookFolder
        coEvery { mockBookRepository.insert(any()) } just Runs
        coEvery { mockBookRepository.findBooksByTitle(any()) } returns flowOf(
            listOf(com.example.mobile_dev_project.data.entities.Book(
                bookId = 1,
                title = "Book: With Special! Characters?",
                author = "Unknown Author",
                folderPath = bookFolder.absolutePath,
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-01"
            ))
        )
        coEvery { mockChapterRepository.insertAll(any()) } just Runs

        repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        verify { mockFileRepository.createBookFolder(match { !it.contains(":") && !it.contains("!") && !it.contains("?") }) }
    }

    @Test
    fun `parseAndSaveBook extracts chapters with CHAPTER headers`() = runTest {
        val folder = tempFolder.newFolder("book")
        val htmlFile = File(folder, "index.html")
        htmlFile.writeText("""
            <html>
            <head><title>Test Book</title></head>
            <body>
                <h2>CHAPTER I</h2>
                <p>First chapter content</p>
                <h2>CHAPTER II</h2>
                <p>Second chapter content</p>
            </body>
            </html>
        """.trimIndent())

        val bookFolder = tempFolder.newFolder("books", "test_book")
        every { mockFileRepository.createBookFolder(any()) } returns bookFolder
        coEvery { mockBookRepository.insert(any()) } just Runs
        coEvery { mockBookRepository.findBooksByTitle(any()) } returns flowOf(
            listOf(com.example.mobile_dev_project.data.entities.Book(
                bookId = 1,
                title = "Test Book",
                author = "Unknown Author",
                folderPath = bookFolder.absolutePath,
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-01"
            ))
        )

        val capturedChapters = slot<List<com.example.mobile_dev_project.data.entities.Chapter>>()
        coEvery { mockChapterRepository.insertAll(capture(capturedChapters)) } just Runs

        repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        assertEquals(2, capturedChapters.captured.size)
    }

    @Test
    fun `parseAndSaveBook creates single chapter for book without chapters`() = runTest {
        val folder = tempFolder.newFolder("book")
        val htmlFile = File(folder, "index.html")
        htmlFile.writeText("""
            <html>
            <head><title>Test Book</title></head>
            <body><p>No chapters, just content</p></body>
            </html>
        """.trimIndent())

        val bookFolder = tempFolder.newFolder("books", "test_book")
        every { mockFileRepository.createBookFolder(any()) } returns bookFolder
        coEvery { mockBookRepository.insert(any()) } just Runs
        coEvery { mockBookRepository.findBooksByTitle(any()) } returns flowOf(
            listOf(com.example.mobile_dev_project.data.entities.Book(
                bookId = 1,
                title = "Test Book",
                author = "Unknown Author",
                folderPath = bookFolder.absolutePath,
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-01"
            ))
        )

        val capturedChapters = slot<List<com.example.mobile_dev_project.data.entities.Chapter>>()
        coEvery { mockChapterRepository.insertAll(capture(capturedChapters)) } just Runs

        repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        assertEquals(1, capturedChapters.captured.size)
        assertEquals("Full Text", capturedChapters.captured[0].chapterTitle)
    }

    @Test
    fun `parseAndSaveBook handles exception gracefully`() = runTest {
        val folder = tempFolder.newFolder("book")
        val htmlFile = File(folder, "index.html")
        htmlFile.writeText("""
            <html><head><title>Test</title></head><body><p>Content</p></body></html>
        """.trimIndent())

        every { mockFileRepository.createBookFolder(any()) } throws RuntimeException("Test error")

        val result = repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        assertNull(result)
    }

    @Test
    fun `parseAndSaveBook returns book ID after successful parsing`() = runTest {
        val folder = tempFolder.newFolder("book")
        val htmlFile = File(folder, "index.html")
        htmlFile.writeText("""
            <html>
            <head><title>Test Book</title></head>
            <body><p>Content</p></body>
            </html>
        """.trimIndent())

        val bookFolder = tempFolder.newFolder("books", "test_book")
        every { mockFileRepository.createBookFolder(any()) } returns bookFolder
        coEvery { mockBookRepository.insert(any()) } just Runs
        coEvery { mockBookRepository.findBooksByTitle(any()) } returns flowOf(
            listOf(com.example.mobile_dev_project.data.entities.Book(
                bookId = 42,
                title = "Test Book",
                author = "Unknown Author",
                folderPath = bookFolder.absolutePath,
                sourceUrl = "https://example.com",
                dateAdded = "2024-01-01"
            ))
        )
        coEvery { mockChapterRepository.insertAll(any()) } just Runs

        val result = repository.parseAndSaveBook(folder.absolutePath, "https://example.com")

        assertEquals(42, result)
    }
}