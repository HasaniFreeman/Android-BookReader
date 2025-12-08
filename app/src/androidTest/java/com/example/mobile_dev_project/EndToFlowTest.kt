package com.example.mobile_dev_project
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.database.BookReaderDatabase
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.entities.ReadingProgress
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.ReadingProgressRepository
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
class EndToEndFlowTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var database: BookReaderDatabase

    @Inject
    lateinit var bookRepository: BookRepository

    @Inject
    lateinit var chapterRepository: ChapterRepository

    @Inject
    lateinit var progressRepository: ReadingProgressRepository

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun completeBookAdditionAndReadingFlow() = runTest {
        val book = Book(
            bookId = 1,
            title = "The Great Gatsby",
            author = "F. Scott Fitzgerald",
            folderPath = "/books/gatsby",
            sourceUrl = "https://gutenberg.org/ebooks/64317",
            dateAdded = "2024-01-01 10:00:00"
        )
        bookRepository.insert(book)

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Chapter I", htmlFilePath = "/books/gatsby/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Chapter II", htmlFilePath = "/books/gatsby/ch2.html"),
            Chapter(chapterId = 3, bookId = 1, chapterNumber = 3, chapterTitle = "Chapter III", htmlFilePath = "/books/gatsby/ch3.html")
        )
        chapters.forEach { chapterRepository.insert(it) }

        val retrievedBook = bookRepository.getBookById(1).first()
        assertNotNull(retrievedBook)
        assertEquals("The Great Gatsby", retrievedBook?.title)

        val retrievedChapters = chapterRepository.getChaptersForBook(1).first()
        assertEquals(3, retrievedChapters.size)

        val progress = ReadingProgress(
            bookId = 1,
            chapterId = 1,
            scrollPosition = 0,
            lastUpdated = "2024-01-01 11:00:00"
        )
        progressRepository.insert(progress)

        progressRepository.updateScrollPosition(1, 500, "2024-01-01 12:00:00")

        val currentProgress = progressRepository.getProgressForBook(1).first()
        assertEquals(500, currentProgress?.scrollPosition)

        progressRepository.updateCurrentChapter(1, 2, 0, "2024-01-01 13:00:00")

        val updatedProgress = progressRepository.getProgressForBook(1).first()
        assertEquals(2, updatedProgress?.chapterId)
        assertEquals(0, updatedProgress?.scrollPosition)
    }

    @Test
    fun readingProgressPersistsAcrossSessions() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Author",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        bookRepository.insert(book)

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = "/path/ch1.html"
        )
        chapterRepository.insert(chapter)

        val progress = ReadingProgress(
            bookId = 1,
            chapterId = 1,
            scrollPosition = 1500,
            lastUpdated = "2024-01-01 10:00:00"
        )
        progressRepository.insert(progress)

        val retrievedProgress = progressRepository.getProgressForBook(1).first()
        assertEquals(1500, retrievedProgress?.scrollPosition)

        progressRepository.updateScrollPosition(1, 2500, "2024-01-01 12:00:00")

        val updatedProgress = progressRepository.getProgressForBook(1).first()
        assertEquals(2500, updatedProgress?.scrollPosition)
    }

    @Test
    fun multipleUsersReadingDifferentBooks() = runTest {
        val book1 = Book(bookId = 1, title = "Book 1", author = "Author 1", folderPath = "/b1", sourceUrl = "u1", dateAdded = "2024-01-01")
        val book2 = Book(bookId = 2, title = "Book 2", author = "Author 2", folderPath = "/b2", sourceUrl = "u2", dateAdded = "2024-01-01")
        val book3 = Book(bookId = 3, title = "Book 3", author = "Author 3", folderPath = "/b3", sourceUrl = "u3", dateAdded = "2024-01-01")

        bookRepository.insertAll(listOf(book1, book2, book3))

        val book1Chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "B1C1", htmlFilePath = "/b1/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "B1C2", htmlFilePath = "/b1/ch2.html")
        )
        val book2Chapters = listOf(
            Chapter(chapterId = 3, bookId = 2, chapterNumber = 1, chapterTitle = "B2C1", htmlFilePath = "/b2/ch1.html"),
            Chapter(chapterId = 4, bookId = 2, chapterNumber = 2, chapterTitle = "B2C2", htmlFilePath = "/b2/ch2.html")
        )
        val book3Chapters = listOf(
            Chapter(chapterId = 5, bookId = 3, chapterNumber = 1, chapterTitle = "B3C1", htmlFilePath = "/b3/ch1.html")
        )

        (book1Chapters + book2Chapters + book3Chapters).forEach { chapterRepository.insert(it) }

        val progress1 = ReadingProgress(bookId = 1, chapterId = 1, scrollPosition = 100, lastUpdated = "2024-01-01 10:00:00")
        val progress2 = ReadingProgress(bookId = 2, chapterId = 3, scrollPosition = 200, lastUpdated = "2024-01-02 10:00:00")
        val progress3 = ReadingProgress(bookId = 3, chapterId = 5, scrollPosition = 50, lastUpdated = "2024-01-03 10:00:00")

        progressRepository.insert(progress1)
        progressRepository.insert(progress2)
        progressRepository.insert(progress3)

        val booksInProgress = progressRepository.getBooksInProgress(10).first()
        assertEquals(3, booksInProgress.size)

        val book1Progress = progressRepository.getProgressForBook(1).first()
        assertEquals(100, book1Progress?.scrollPosition)

        val book2Progress = progressRepository.getProgressForBook(2).first()
        assertEquals(200, book2Progress?.scrollPosition)
    }

    @Test
    fun bookDeletionCascadesToChaptersAndProgress() = runTest {
        val book = Book(
            bookId = 1,
            title = "To Delete",
            author = "Author",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        bookRepository.insert(book)

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html")
        )
        chapters.forEach { chapterRepository.insert(it) }

        val progress = ReadingProgress(
            bookId = 1,
            chapterId = 1,
            scrollPosition = 500,
            lastUpdated = "2024-01-01 10:00:00"
        )
        progressRepository.insert(progress)

        bookRepository.delete(book)

        val deletedBook = bookRepository.getBookById(1).first()
        assertNull(deletedBook)

        val remainingChapters = chapterRepository.getChaptersForBook(1).first()
        assertEquals(0, remainingChapters.size)

        val remainingProgress = progressRepository.getProgressForBook(1).first()
        assertNull(remainingProgress)
    }

    @Test
    fun libraryViewShowsRecentlyAccessedBooks() = runTest {
        val books = listOf(
            Book(bookId = 1, title = "Old Book", author = "A", folderPath = "/b1", sourceUrl = "u1", dateAdded = "2024-01-01", dateLastAccessed = "2024-01-01 10:00:00"),
            Book(bookId = 2, title = "Recent Book", author = "B", folderPath = "/b2", sourceUrl = "u2", dateAdded = "2024-01-02", dateLastAccessed = "2024-01-05 10:00:00"),
            Book(bookId = 3, title = "Middle Book", author = "C", folderPath = "/b3", sourceUrl = "u3", dateAdded = "2024-01-03", dateLastAccessed = "2024-01-03 10:00:00")
        )
        bookRepository.insertAll(books)

        val recentBooks = bookRepository.getRecentlyAccessedBooks(3).first()
        assertEquals(3, recentBooks.size)
        assertEquals("Recent Book", recentBooks[0].title)
        assertEquals("Middle Book", recentBooks[1].title)
        assertEquals("Old Book", recentBooks[2].title)
    }

    @Test
    fun searchByAuthorAndTitle() = runTest {
        val books = listOf(
            Book(bookId = 1, title = "Harry Potter and the Stone", author = "Rowling", folderPath = "/b1", sourceUrl = "u1", dateAdded = "2024-01-01"),
            Book(bookId = 2, title = "Harry Dresden Files", author = "Butcher", folderPath = "/b2", sourceUrl = "u2", dateAdded = "2024-01-02"),
            Book(bookId = 3, title = "Lord of the Rings", author = "Tolkien", folderPath = "/b3", sourceUrl = "u3", dateAdded = "2024-01-03"),
            Book(bookId = 4, title = "The Hobbit", author = "Tolkien", folderPath = "/b4", sourceUrl = "u4", dateAdded = "2024-01-04")
        )
        bookRepository.insertAll(books)

        val harryBooks = bookRepository.findBooksByTitle("Harry").first()
        assertEquals(2, harryBooks.size)

        val tolkienBooks = bookRepository.getBooksByAuthor("Tolkien").first()
        assertEquals(2, tolkienBooks.size)
        assertEquals("The Hobbit", tolkienBooks[0].title)
        assertEquals("Lord of the Rings", tolkienBooks[1].title)
    }

    @Test
    fun resumeReadingFromLastPosition() = runTest {
        val book = Book(
            bookId = 1,
            title = "Resumable Book",
            author = "Author",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        bookRepository.insert(book)

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Chapter 2", htmlFilePath = "/path/ch2.html"),
            Chapter(chapterId = 3, bookId = 1, chapterNumber = 3, chapterTitle = "Chapter 3", htmlFilePath = "/path/ch3.html")
        )
        chapters.forEach { chapterRepository.insert(it) }

        val progress = ReadingProgress(
            bookId = 1,
            chapterId = 2,
            scrollPosition = 750,
            lastUpdated = "2024-01-01 10:00:00"
        )
        progressRepository.insert(progress)

        val resumeProgress = progressRepository.getProgressForBook(1).first()
        assertNotNull(resumeProgress)
        assertEquals(2, resumeProgress?.chapterId)
        assertEquals(750, resumeProgress?.scrollPosition)

        val resumeChapter = chapterRepository.getChapterById(resumeProgress!!.chapterId).first()
        assertEquals("Chapter 2", resumeChapter?.chapterTitle)
    }
}