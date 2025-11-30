package com.example.mobile_dev_project

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.dao.ChapterDao
import com.example.mobile_dev_project.data.database.BookReaderDatabase
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class BookParsingRepositoryTest {

    private lateinit var context: Context
    private lateinit var database: BookReaderDatabase
    private lateinit var bookDao: BookDao
    private lateinit var chapterDao: ChapterDao
    private lateinit var bookRepository: BookRepository
    private lateinit var chapterRepository: ChapterRepository
    private lateinit var fileRepository: FileRepository
    private lateinit var bookParsingRepository: BookParsingRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()

        database = Room.inMemoryDatabaseBuilder(
            context,
            BookReaderDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        bookDao = database.bookDao()
        chapterDao = database.chapterDao()

        bookRepository = BookRepository(bookDao)
        chapterRepository = ChapterRepository(chapterDao)
        fileRepository = FileRepository(context)

        bookParsingRepository = BookParsingRepository(
            context,
            bookRepository,
            chapterRepository,
            fileRepository
        )
    }

    @After
    fun cleanup() {
        database.clearAllTables()
        database.close()
        // Remove test files
        val testDir = File(context.getExternalFilesDir(null), "test_books")
        testDir.deleteRecursively()
    }

    /**
     * Test that parsing a valid HTML book inserts the book and chapters correctly
     */
    @Test
    fun parseAndSaveBookInsertsBookAndChaptersCorrectly() = runBlocking {
        val testFolder = createMockExtractedBook()

        val bookId = bookParsingRepository.parseAndSaveBook(
            testFolder.absolutePath,
            "https://test.com/book.zip"
        )

        assertNotNull("Book ID should not be null", bookId)

        val books = bookRepository.allBooks.first()
        assertTrue("Books list should not be empty", books.isNotEmpty())
        val insertedBook = books.firstOrNull { it.bookId == bookId }
        assertNotNull("Inserted book should be present", insertedBook)
        assertEquals("Book title mismatch", "Test Book by Test Author", insertedBook!!.title)
        assertEquals("Book author mismatch", "Test Author", insertedBook.author)

        val chapters = chapterRepository.getChaptersForBook(bookId!!).first()
        assertTrue("Chapters list should not be empty", chapters.isNotEmpty())
        assertEquals("First chapter title mismatch", "Chapter I", chapters[0].chapterTitle)
        assertEquals("Second chapter title mismatch", "Chapter II", chapters[1].chapterTitle)
    }

    /**
     * Test that parsing an empty folder returns null
     */
    @Test
    fun parseAndSaveBookWithEmptyFolderReturnsNull() = runBlocking {
        val emptyFolder = File(context.getExternalFilesDir(null), "test_books/empty")
        emptyFolder.mkdirs()

        val bookId = bookParsingRepository.parseAndSaveBook(
            emptyFolder.absolutePath,
            "https://test.com/book.zip"
        )

        assertNull("Book ID should be null for empty folder", bookId)
    }

    /**
     * Test that parsing a book extracts the metadata correctly
     */
    @Test
    fun parseAndSaveBookExtractsMetadata() = runBlocking {
        val testFolder = createMockExtractedBook()

        val bookId = bookParsingRepository.parseAndSaveBook(
            testFolder.absolutePath,
            "https://test.com/book.zip"
        )

        val book = bookRepository.getBookById(bookId!!).first()
        assertNotNull("Book should be found by ID", book)
        assertEquals("Book title mismatch", "Test Book by Test Author", book!!.title)
        assertEquals("Book author mismatch", "Test Author", book.author)
        assertEquals("Source URL mismatch", "https://test.com/book.zip", book.sourceUrl)
    }

    /**
     * Test that chapters folder is created
     */
    @Test
    fun parseAndSaveBookCreatesChaptersFolder() = runBlocking {
        val testFolder = createMockExtractedBook()

        bookParsingRepository.parseAndSaveBook(
            testFolder.absolutePath,
            "https://test.com/book.zip"
        )

        val booksDir = File(context.getExternalFilesDir(null), "Download/books")
        val expectedFolderName = "test_book_by_test_author"
        val chaptersFolder = File(booksDir, "$expectedFolderName/chapters")
        assertTrue("Chapters folder should exist", chaptersFolder.exists())
        assertTrue("Chapters folder should contain files", chaptersFolder.listFiles()?.isNotEmpty() == true)
    }

    /**
     * Test single chapter book (no chapter headers)
     */
    @Test
    fun parseAndSaveBookSingleChapter() = runBlocking {
        val testFolder = File(context.getExternalFilesDir(null), "test_books/single_chapter")
        testFolder.mkdirs()
        val htmlFile = File(testFolder, "index.html")
        htmlFile.writeText("<html><body><p>Full book content without chapters</p></body></html>")

        val bookId = bookParsingRepository.parseAndSaveBook(
            testFolder.absolutePath,
            "https://test.com/book.zip"
        )

        val chapters = chapterRepository.getChaptersForBook(bookId!!).first()
        assertEquals("Should create exactly 1 chapter", 1, chapters.size)
        assertEquals("Chapter title should be 'Full Text'", "Full Text", chapters[0].chapterTitle)
    }

    /**
     * Helper function to create a mock extracted book folder with HTML and chapters
     */
    private fun createMockExtractedBook(): File {
        val testDir = File(context.getExternalFilesDir(null), "test_books/mock_book")
        testDir.deleteRecursively()
        testDir.mkdirs()

        // Create simple HTML with title, author, and 2 chapters
        val htmlContent = """
            <!DOCTYPE html>
            <html>
            <head><title>Test Book by Test Author</title></head>
            <body>
                <h1>CHAPTER I</h1><p>Content of chapter I</p>
                <h1>CHAPTER II</h1><p>Content of chapter II</p>
            </body>
            </html>
        """.trimIndent()

        val htmlFile = File(testDir, "index.html")
        htmlFile.writeText(htmlContent)

        // Create mock images folder
        val imagesFolder = File(testDir, "images")
        imagesFolder.mkdirs()

        return testDir
    }
}
