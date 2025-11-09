package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.dao.ChapterDao
import com.example.mobile_dev_project.data.entities.Chapter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ChapterRepositoryTest {

    private lateinit var fakeChapterDao: FakeChapterDao
    private lateinit var repository: ChapterRepository

    @Before
    fun setUp() {
        fakeChapterDao = FakeChapterDao()
        repository = ChapterRepository(fakeChapterDao)
    }

    @Test
    fun insertAndFetch_returnsChaptersOrderedByNumber() = runTest {
        repository.insert(testChapter(number = 2))
        repository.insert(testChapter(number = 1))

        val chapters = repository.getChaptersForBook(bookId = 1).first()
        assertEquals(listOf(1, 2), chapters.map { it.chapterNumber })
    }

    @Test
    fun update_changesStoredChapter() = runTest {
        repository.insert(testChapter(number = 1, title = "Original"))
        val stored = repository.getChaptersForBook(1).first().first()

        repository.update(stored.copy(chapterTitle = "Updated"))

        val updated = repository.getChapterById(stored.chapterId).first()
        assertNotNull(updated)
        assertEquals("Updated", updated?.chapterTitle)
    }

    @Test
    fun delete_removesChapterFromRepository() = runTest {
        repository.insert(testChapter(number = 1))
        val stored = repository.getChaptersForBook(1).first().first()

        repository.delete(stored)

        val chapters = repository.getChaptersForBook(1).first()
        assertTrue(chapters.isEmpty())
    }

    @Test
    fun deleteChaptersByBookId_onlyClearsTargetBook() = runTest {
        repository.insert(testChapter(bookId = 1, number = 1))
        repository.insert(testChapter(bookId = 2, number = 1))

        repository.deleteChaptersByBookId(1)

        val book1 = repository.getChaptersForBook(1).first()
        val book2 = repository.getChaptersForBook(2).first()

        assertTrue(book1.isEmpty())
        assertEquals(1, book2.size)
    }

    @Test
    fun getChapterByNumber_returnsCorrectChapter() = runTest {
        repository.insert(testChapter(number = 3))
        repository.insert(testChapter(number = 4))

        val chapter = repository.getChapterByNumber(1, 4).first()
        assertNotNull(chapter)
        assertEquals(4, chapter?.chapterNumber)
    }

    @Test
    fun getChapterCount_countsOnlyMatchingBook() = runTest {
        repository.insert(testChapter(number = 1))
        repository.insert(testChapter(number = 2))
        repository.insert(testChapter(bookId = 2, number = 1))

        val count = repository.getChapterCount(1).first()
        assertEquals(2, count)
    }

    @Test
    fun getFirstAndLastChapter_returnExpectedEntries() = runTest {
        repository.insert(testChapter(number = 5))
        repository.insert(testChapter(number = 1))
        repository.insert(testChapter(number = 3))

        val first = repository.getFirstChapter(1).first()
        val last = repository.getLastChapter(1).first()

        assertEquals(1, first?.chapterNumber)
        assertEquals(5, last?.chapterNumber)
    }

    @Test
    fun getChapterById_returnsNullWhenNotFound() = runTest {
        val chapter = repository.getChapterById(999).first()
        assertNull(chapter)
    }

    private fun testChapter(
        bookId: Int = 1,
        number: Int,
        title: String = "Chapter $number",
        path: String = "/path/ch$number.html"
    ): Chapter = Chapter(
        bookId = bookId,
        chapterNumber = number,
        chapterTitle = title,
        htmlFilePath = path
    )

    private class FakeChapterDao : ChapterDao {
        private val chapters = mutableListOf<Chapter>()
        private val chaptersFlow = MutableStateFlow<List<Chapter>>(emptyList())
        private var nextId = 1

        override suspend fun insert(chapter: Chapter) {
            val entity = ensureId(chapter)
            replace(entity)
        }

        override suspend fun insertAll(chapters: List<Chapter>) {
            chapters.forEach { insert(it) }
        }

        override suspend fun update(chapter: Chapter) {
            replace(chapter)
        }

        override suspend fun delete(chapter: Chapter) {
            chapters.removeAll { it.chapterId == chapter.chapterId }
            emit()
        }

        override suspend fun deleteChaptersByBookId(bookId: Int) {
            chapters.removeAll { it.bookId == bookId }
            emit()
        }

        override fun getChaptersForBook(bookId: Int): Flow<List<Chapter>> = chaptersFlow.map { list ->
            list.filter { it.bookId == bookId }.sortedBy { it.chapterNumber }
        }

        override fun getChapterById(chapterId: Int): Flow<Chapter?> = chaptersFlow.map { list ->
            list.firstOrNull { it.chapterId == chapterId }
        }

        override fun getChapterByNumber(bookId: Int, chapterNumber: Int): Flow<Chapter?> = chaptersFlow.map { list ->
            list.firstOrNull { it.bookId == bookId && it.chapterNumber == chapterNumber }
        }

        override fun getChapterCount(bookId: Int): Flow<Int> = chaptersFlow.map { list ->
            list.count { it.bookId == bookId }
        }

        override fun getFirstChapter(bookId: Int): Flow<Chapter?> = getChaptersForBook(bookId).map { it.firstOrNull() }

        override fun getLastChapter(bookId: Int): Flow<Chapter?> = getChaptersForBook(bookId).map { it.lastOrNull() }

        private fun ensureId(chapter: Chapter): Chapter {
            if (chapter.chapterId != 0) return chapter
            val newId = nextId++
            return chapter.copy(chapterId = newId)
        }

        private fun replace(entity: Chapter) {
            chapters.removeAll { it.chapterId == entity.chapterId }
            chapters.add(entity)
            emit()
        }

        private fun emit() {
            chaptersFlow.value = chapters.sortedWith(compareBy({ it.bookId }, { it.chapterNumber }))
        }
    }
}

