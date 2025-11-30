package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.dao.ReadingProgressDao
import com.example.mobile_dev_project.data.entities.ReadingProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class ReadingProgressRepositoryTest {

    private lateinit var fakeDao: FakeReadingProgressDao
    private lateinit var repository: ReadingProgressRepository

    @Before
    fun setUp() {
        fakeDao = FakeReadingProgressDao()
        repository = ReadingProgressRepository(fakeDao)
    }

    @Test
    fun insert_and_getProgressForBook_returnsLatestProgress() = runTest {
        val progress = progress(bookId = 1, chapterId = 10)
        repository.insert(progress)

        val stored = repository.getProgressForBook(1).first()
        assertNotNull(stored)
        assertEquals(10, stored?.chapterId)
    }

    @Test
    fun update_overwritesExistingProgress() = runTest {
        repository.insert(progress(bookId = 1, scrollPosition = 100, lastUpdated = "2024-01-01"))
        val existing = repository.getProgressForBook(1).first()!!

        repository.update(existing.copy(scrollPosition = 200, lastUpdated = "2024-01-02"))

        val updated = repository.getProgressForBook(1).first()
        assertEquals(200, updated?.scrollPosition)
        assertEquals("2024-01-02", updated?.lastUpdated)
    }

    @Test
    fun delete_removesProgress() = runTest {
        repository.insert(progress(bookId = 1))
        val stored = repository.getProgressForBook(1).first()!!

        repository.delete(stored)

        val remaining = repository.getProgressForBook(1).first()
        assertNull(remaining)
    }

    @Test
    fun deleteByBookId_onlyRemovesTargetBook() = runTest {
        repository.insert(progress(bookId = 1))
        repository.insert(progress(bookId = 2))

        repository.deleteByBookId(1)

        assertNull(repository.getProgressForBook(1).first())
        assertNotNull(repository.getProgressForBook(2).first())
    }

    @Test
    fun updateScrollPosition_updatesFields() = runTest {
        repository.insert(progress(bookId = 1, scrollPosition = 0, lastUpdated = "2024-01-01"))

        repository.updateScrollPosition(bookId = 1, scrollPosition = 250, lastUpdated = "2024-01-02")

        val stored = repository.getProgressForBook(1).first()
        assertEquals(250, stored?.scrollPosition)
        assertEquals("2024-01-02", stored?.lastUpdated)
    }

    @Test
    fun updateCurrentChapter_movesToNewChapterAndScroll() = runTest {
        repository.insert(progress(bookId = 1, chapterId = 1, scrollPosition = 0, lastUpdated = "2024-01-01"))

        repository.updateCurrentChapter(bookId = 1, chapterId = 2, scrollPosition = 50, lastUpdated = "2024-01-02")

        val stored = repository.getProgressForBook(1).first()
        assertEquals(2, stored?.chapterId)
        assertEquals(50, stored?.scrollPosition)
        assertEquals("2024-01-02", stored?.lastUpdated)
    }

    @Test
    fun getAllProgress_returnsAllEntries() = runTest {
        repository.insert(progress(bookId = 1))
        repository.insert(progress(bookId = 2))

        val all = repository.getAllProgress().first()
        assertEquals(2, all.size)
    }

    @Test
    fun getBooksInProgress_returnsSortedByLastUpdated() = runTest {
        repository.insert(progress(bookId = 1, lastUpdated = "2024-01-01"))
        repository.insert(progress(bookId = 2, lastUpdated = "2024-02-01"))

        val result = repository.getBooksInProgress(limit = 2).first()
        assertEquals(listOf(2, 1), result.map { it.bookId })
    }

    private fun progress(
        progressId: Int = 0,
        bookId: Int,
        chapterId: Int = 1,
        scrollPosition: Int = 0,
        lastUpdated: String = "2024-01-01"
    ): ReadingProgress = ReadingProgress(
        progressId = progressId,
        bookId = bookId,
        chapterId = chapterId,
        scrollPosition = scrollPosition,
        lastUpdated = lastUpdated
    )

    private class FakeReadingProgressDao : ReadingProgressDao {
        private val items = mutableListOf<ReadingProgress>()
        private val progresses = MutableStateFlow<List<ReadingProgress>>(emptyList())
        private var nextId = 1

        override suspend fun insert(progress: ReadingProgress) {
            val entity = ensureId(progress)
            replace(entity)
        }

        override suspend fun update(progress: ReadingProgress) {
            replace(progress)
        }

        override suspend fun delete(progress: ReadingProgress) {
            items.removeAll { it.progressId == progress.progressId }
            emit()
        }

        override suspend fun deleteByBookId(bookId: Int) {
            items.removeAll { it.bookId == bookId }
            emit()
        }

        override fun getProgressForBook(bookId: Int): Flow<ReadingProgress?> = progresses.map { list ->
            list.firstOrNull { it.bookId == bookId }
        }

        override fun getAllProgress(): Flow<List<ReadingProgress>> = progresses

        override suspend fun updateScrollPosition(bookId: Int, scrollPosition: Int, lastUpdated: String) {
            val current = items.firstOrNull { it.bookId == bookId } ?: return
            replace(current.copy(scrollPosition = scrollPosition, lastUpdated = lastUpdated))
        }

        override suspend fun updateCurrentChapter(bookId: Int, chapterId: Int, scrollPosition: Int, lastUpdated: String) {
            val current = items.firstOrNull { it.bookId == bookId } ?: return
            replace(current.copy(chapterId = chapterId, scrollPosition = scrollPosition, lastUpdated = lastUpdated))
        }

        override fun getBooksInProgress(limit: Int): Flow<List<ReadingProgress>> = progresses.map { list ->
            list.sortedByDescending { it.lastUpdated }.take(limit)
        }

        private fun ensureId(progress: ReadingProgress): ReadingProgress {
            if (progress.progressId != 0) return progress
            val newId = nextId++
            return progress.copy(progressId = newId)
        }

        private fun replace(entity: ReadingProgress) {
            items.removeAll { it.progressId == entity.progressId }
            items.add(entity)
            emit()
        }

        private fun emit() {
            progresses.value = items.sortedByDescending { it.lastUpdated }
        }
    }
}

