package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.dao.FakeReadingProgressDao
import com.example.mobile_dev_project.data.entities.ReadingProgress
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ReadingProgressRepositoryTest {

    private lateinit var fakeDao: FakeReadingProgressDao
    private lateinit var repository: ReadingProgressRepository

    @Before
    fun setup() {
        fakeDao = FakeReadingProgressDao()
        repository = ReadingProgressRepository(fakeDao)
    }

    @Test
    fun `insert progress adds to repository`() = runTest {
        val progress = ReadingProgress(
            bookId = 1,
            chapterId = 1,
            scrollPosition = 500,
            lastUpdated = "2024-01-01T10:00:00"
        )

        repository.insert(progress)

        val retrieved = repository.getProgressForBook(1).first()
        assertNotNull(retrieved)
        assertEquals(500, retrieved?.scrollPosition)
    }

    @Test
    fun `update modifies existing progress`() = runTest {
        val progress = ReadingProgress(
            progressId = 1,
            bookId = 1,
            chapterId = 1,
            scrollPosition = 100,
            lastUpdated = "2024-01-01T10:00:00"
        )
        repository.insert(progress)

        val updated = progress.copy(scrollPosition = 500, lastUpdated = "2024-01-01T11:00:00")
        repository.update(updated)

        val retrieved = repository.getProgressForBook(1).first()
        assertEquals(500, retrieved?.scrollPosition)
        assertEquals("2024-01-01T11:00:00", retrieved?.lastUpdated)
    }

    @Test
    fun `delete removes progress from repository`() = runTest {
        val progress = ReadingProgress(
            bookId = 1,
            chapterId = 1,
            scrollPosition = 100,
            lastUpdated = "2024-01-01T10:00:00"
        )
        repository.insert(progress)

        repository.delete(progress)

        val retrieved = repository.getProgressForBook(1).first()
        assertNull(retrieved)
    }

    @Test
    fun `deleteByBookId removes progress for book`() = runTest {
        val progress1 = ReadingProgress(bookId = 1, chapterId = 1, scrollPosition = 100, lastUpdated = "2024-01-01")
        val progress2 = ReadingProgress(bookId = 2, chapterId = 2, scrollPosition = 200, lastUpdated = "2024-01-01")
        repository.insert(progress1)
        repository.insert(progress2)

        repository.deleteByBookId(1)

        val book1Progress = repository.getProgressForBook(1).first()
        val book2Progress = repository.getProgressForBook(2).first()
        assertNull(book1Progress)
        assertNotNull(book2Progress)
    }

    @Test
    fun `getProgressForBook returns correct progress`() = runTest {
        val progress = ReadingProgress(
            bookId = 5,
            chapterId = 3,
            scrollPosition = 750,
            lastUpdated = "2024-01-01T10:00:00"
        )
        repository.insert(progress)

        val found = repository.getProgressForBook(5).first()

        assertNotNull(found)
        assertEquals(3, found?.chapterId)
        assertEquals(750, found?.scrollPosition)
    }

    @Test
    fun `getProgressForBook returns null when not found`() = runTest {
        val found = repository.getProgressForBook(999).first()
        assertNull(found)
    }

    @Test
    fun `getAllProgress returns all progress records`() = runTest {
        val progressList = listOf(
            ReadingProgress(bookId = 1, chapterId = 1, scrollPosition = 100, lastUpdated = "2024-01-01"),
            ReadingProgress(bookId = 2, chapterId = 2, scrollPosition = 200, lastUpdated = "2024-01-02"),
            ReadingProgress(bookId = 3, chapterId = 3, scrollPosition = 300, lastUpdated = "2024-01-03")
        )
        progressList.forEach { repository.insert(it) }

        val all = repository.getAllProgress().first()

        assertEquals(3, all.size)
    }

    @Test
    fun `updateScrollPosition updates scroll and time only`() = runTest {
        val progress = ReadingProgress(
            bookId = 1,
            chapterId = 1,
            scrollPosition = 100,
            lastUpdated = "2024-01-01T10:00:00"
        )
        repository.insert(progress)

        repository.updateScrollPosition(
            bookId = 1,
            scrollPosition = 750,
            lastUpdated = "2024-01-01T11:30:00"
        )

        val retrieved = repository.getProgressForBook(1).first()
        assertEquals(750, retrieved?.scrollPosition)
        assertEquals("2024-01-01T11:30:00", retrieved?.lastUpdated)
        assertEquals(1, retrieved?.chapterId)
    }

    @Test
    fun `updateCurrentChapter updates chapter and scroll`() = runTest {
        val progress = ReadingProgress(
            bookId = 1,
            chapterId = 1,
            scrollPosition = 5000,
            lastUpdated = "2024-01-01T10:00:00"
        )
        repository.insert(progress)

        repository.updateCurrentChapter(
            bookId = 1,
            chapterId = 2,
            scrollPosition = 0,
            lastUpdated = "2024-01-01T11:00:00"
        )

        val retrieved = repository.getProgressForBook(1).first()
        assertEquals(2, retrieved?.chapterId)
        assertEquals(0, retrieved?.scrollPosition)
        assertEquals("2024-01-01T11:00:00", retrieved?.lastUpdated)
    }

    @Test
    fun `getBooksInProgress returns ordered by last updated`() = runTest {
        val progressList = listOf(
            ReadingProgress(bookId = 1, chapterId = 1, scrollPosition = 100, lastUpdated = "2024-01-01T08:00:00"),
            ReadingProgress(bookId = 2, chapterId = 2, scrollPosition = 200, lastUpdated = "2024-01-01T12:00:00"),
            ReadingProgress(bookId = 3, chapterId = 3, scrollPosition = 300, lastUpdated = "2024-01-01T10:00:00")
        )
        progressList.forEach { repository.insert(it) }

        val inProgress = repository.getBooksInProgress(10).first()

        assertEquals(3, inProgress.size)
        assertEquals(2, inProgress[0].bookId)
        assertEquals(3, inProgress[1].bookId)
        assertEquals(1, inProgress[2].bookId)
    }

    @Test
    fun `getBooksInProgress respects limit`() = runTest {
        val progressList = (1..5).map { i ->
            ReadingProgress(
                bookId = i,
                chapterId = i,
                scrollPosition = i * 100,
                lastUpdated = "2024-01-0${i}T10:00:00"
            )
        }
        progressList.forEach { repository.insert(it) }

        val inProgress = repository.getBooksInProgress(3).first()

        assertEquals(3, inProgress.size)
    }

    @Test
    fun `progress with zero scroll position is valid`() = runTest {
        val progress = ReadingProgress(
            bookId = 1,
            chapterId = 1,
            scrollPosition = 0,
            lastUpdated = "2024-01-01T10:00:00"
        )
        repository.insert(progress)

        val retrieved = repository.getProgressForBook(1).first()
        assertEquals(0, retrieved?.scrollPosition)
    }

    @Test
    fun `progress can be updated multiple times`() = runTest {
        val progress = ReadingProgress(
            progressId = 1,
            bookId = 1,
            chapterId = 1,
            scrollPosition = 0,
            lastUpdated = "2024-01-01T10:00:00"
        )
        repository.insert(progress)

        repository.updateScrollPosition(1, 100, "2024-01-01T10:05:00")
        repository.updateScrollPosition(1, 250, "2024-01-01T10:10:00")
        repository.updateScrollPosition(1, 500, "2024-01-01T10:15:00")

        val retrieved = repository.getProgressForBook(1).first()
        assertEquals(500, retrieved?.scrollPosition)
        assertEquals("2024-01-01T10:15:00", retrieved?.lastUpdated)
    }

    @Test
    fun `moving to next chapter resets scroll position`() = runTest {
        val progress = ReadingProgress(
            bookId = 1,
            chapterId = 1,
            scrollPosition = 5000,
            lastUpdated = "2024-01-01T10:00:00"
        )
        repository.insert(progress)

        repository.updateCurrentChapter(
            bookId = 1,
            chapterId = 2,
            scrollPosition = 0,
            lastUpdated = "2024-01-01T10:30:00"
        )

        val retrieved = repository.getProgressForBook(1).first()
        assertEquals(2, retrieved?.chapterId)
        assertEquals(0, retrieved?.scrollPosition)
    }

    @Test
    fun `each book can have only one active progress`() = runTest {
        val progress = ReadingProgress(
            bookId = 1,
            chapterId = 1,
            scrollPosition = 100,
            lastUpdated = "2024-01-01T10:00:00"
        )
        repository.insert(progress)

        val retrieved = repository.getProgressForBook(1).first()
        val all = repository.getAllProgress().first()

        assertNotNull(retrieved)
        assertEquals(1, all.size)
    }
}