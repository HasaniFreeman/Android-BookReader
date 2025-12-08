package com.example.mobile_dev_project.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.database.BookReaderDatabase
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.entities.ReadingProgress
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
class ReadingProgressRepositoryIntegrationTest {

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

    private suspend fun setupBookWithChapters(bookId: Int): Pair<Book, List<Chapter>> {
        val book = Book(
            bookId = bookId,
            title = "Test Book $bookId",
            author = "Author",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        bookRepository.insert(book)

        val chapters = listOf(
            Chapter(chapterId = bookId * 10 + 1, bookId = bookId, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(chapterId = bookId * 10 + 2, bookId = bookId, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html"),
            Chapter(chapterId = bookId * 10 + 3, bookId = bookId, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path/ch3.html")
        )
        chapters.forEach { chapterRepository.insert(it) }

        return Pair(book, chapters)
    }

    @Test
    fun insertAndRetrieveProgress() = runTest {
        val (book, chapters) = setupBookWithChapters(1)

        val progress = ReadingProgress(
            bookId = 1,
            chapterId = chapters[0].chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 10:00:00"
        )
        progressRepository.insert(progress)

        val retrieved = progressRepository.getProgressForBook(1).first()
        assertNotNull(retrieved)
        assertEquals(100, retrieved?.scrollPosition)
        assertEquals(chapters[0].chapterId, retrieved?.chapterId)
    }

    @Test
    fun updateScrollPositionUpdatesOnlyScrollAndTime() = runTest {
        val (book, chapters) = setupBookWithChapters(1)

        val progress = ReadingProgress(
            bookId = 1,
            chapterId = chapters[0].chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 10:00:00"
        )
        progressRepository.insert(progress)

        progressRepository.updateScrollPosition(1, 500, "2024-01-01 12:00:00")

        val updated = progressRepository.getProgressForBook(1).first()
        assertEquals(500, updated?.scrollPosition)
        assertEquals(chapters[0].chapterId, updated?.chapterId)
        assertNotEquals("2024-01-01 10:00:00", updated?.lastUpdated)
    }

    @Test
    fun updateCurrentChapterUpdatesChapterAndScroll() = runTest {
        val (book, chapters) = setupBookWithChapters(1)

        val progress = ReadingProgress(
            bookId = 1,
            chapterId = chapters[0].chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 10:00:00"
        )
        progressRepository.insert(progress)

        progressRepository.updateCurrentChapter(1, chapters[1].chapterId, 50, "2024-01-01 13:00:00")

        val updated = progressRepository.getProgressForBook(1).first()
        assertEquals(chapters[1].chapterId, updated?.chapterId)
        assertEquals(50, updated?.scrollPosition)
    }

    @Test
    fun getBooksInProgressReturnsOrderedByLastUpdated() = runTest {
        setupBookWithChapters(1)
        setupBookWithChapters(2)
        setupBookWithChapters(3)

        val progress1 = ReadingProgress(bookId = 1, chapterId = 11, scrollPosition = 0, lastUpdated = "2024-01-01 10:00:00")
        val progress2 = ReadingProgress(bookId = 2, chapterId = 21, scrollPosition = 0, lastUpdated = "2024-01-03 10:00:00")
        val progress3 = ReadingProgress(bookId = 3, chapterId = 31, scrollPosition = 0, lastUpdated = "2024-01-02 10:00:00")

        progressRepository.insert(progress1)
        progressRepository.insert(progress2)
        progressRepository.insert(progress3)

        val inProgress = progressRepository.getBooksInProgress(10).first()
        assertEquals(3, inProgress.size)
        assertEquals(2, inProgress[0].bookId)
        assertEquals(3, inProgress[1].bookId)
        assertEquals(1, inProgress[2].bookId)
    }

    @Test
    fun getBooksInProgressRespectsLimit() = runTest {
        setupBookWithChapters(1)
        setupBookWithChapters(2)
        setupBookWithChapters(3)

        val progress1 = ReadingProgress(bookId = 1, chapterId = 11, scrollPosition = 0, lastUpdated = "2024-01-01 10:00:00")
        val progress2 = ReadingProgress(bookId = 2, chapterId = 21, scrollPosition = 0, lastUpdated = "2024-01-02 10:00:00")
        val progress3 = ReadingProgress(bookId = 3, chapterId = 31, scrollPosition = 0, lastUpdated = "2024-01-03 10:00:00")

        progressRepository.insert(progress1)
        progressRepository.insert(progress2)
        progressRepository.insert(progress3)

        val inProgress = progressRepository.getBooksInProgress(2).first()
        assertEquals(2, inProgress.size)
    }

    @Test
    fun deleteByBookIdRemovesProgress() = runTest {
        val (book, chapters) = setupBookWithChapters(1)

        val progress = ReadingProgress(
            bookId = 1,
            chapterId = chapters[0].chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 10:00:00"
        )
        progressRepository.insert(progress)

        progressRepository.deleteByBookId(1)

        val retrieved = progressRepository.getProgressForBook(1).first()
        assertNull(retrieved)
    }

    @Test
    fun foreignKeyConstraintDeletesProgressWhenBookDeleted() = runTest {
        val (book, chapters) = setupBookWithChapters(1)

        val progress = ReadingProgress(
            bookId = 1,
            chapterId = chapters[0].chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 10:00:00"
        )
        progressRepository.insert(progress)

        bookRepository.delete(book)

        val retrieved = progressRepository.getProgressForBook(1).first()
        assertNull(retrieved)
    }

    @Test
    fun foreignKeyConstraintDeletesProgressWhenChapterDeleted() = runTest {
        val (book, chapters) = setupBookWithChapters(1)

        val progress = ReadingProgress(
            bookId = 1,
            chapterId = chapters[0].chapterId,
            scrollPosition = 100,
            lastUpdated = "2024-01-01 10:00:00"
        )
        progressRepository.insert(progress)

        chapterRepository.delete(chapters[0])

        val retrieved = progressRepository.getProgressForBook(1).first()
        assertNull(retrieved)
    }

    @Test
    fun updateProgressMultipleTimes() = runTest {
        val (book, chapters) = setupBookWithChapters(1)

        val progress = ReadingProgress(
            bookId = 1,
            chapterId = chapters[0].chapterId,
            scrollPosition = 0,
            lastUpdated = "2024-01-01 10:00:00"
        )
        progressRepository.insert(progress)

        progressRepository.updateScrollPosition(1, 100, "2024-01-01 12:00:00")
        progressRepository.updateScrollPosition(1, 200, "2024-01-01 12:00:00")
        progressRepository.updateScrollPosition(1, 300, "2024-01-01 12:00:00")

        val retrieved = progressRepository.getProgressForBook(1).first()
        assertEquals(300, retrieved?.scrollPosition)
    }

    @Test
    fun progressForDifferentBooksIsIndependent() = runTest {
        setupBookWithChapters(1)
        setupBookWithChapters(2)

        val progress1 = ReadingProgress(bookId = 1, chapterId = 11, scrollPosition = 100, lastUpdated = "2024-01-01 10:00:00")
        val progress2 = ReadingProgress(bookId = 2, chapterId = 21, scrollPosition = 200, lastUpdated = "2024-01-01 10:00:00")

        progressRepository.insert(progress1)
        progressRepository.insert(progress2)

        progressRepository.updateScrollPosition(1, 500, "2024-01-01 12:00:00")

        val book1Progress = progressRepository.getProgressForBook(1).first()
        assertEquals(500, book1Progress?.scrollPosition)

        val book2Progress = progressRepository.getProgressForBook(2).first()
        assertEquals(200, book2Progress?.scrollPosition)
    }
}