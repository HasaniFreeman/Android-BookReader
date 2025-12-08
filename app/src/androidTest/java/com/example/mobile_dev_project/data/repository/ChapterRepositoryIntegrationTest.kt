package com.example.mobile_dev_project.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.database.BookReaderDatabase
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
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
class ChapterRepositoryIntegrationTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var database: BookReaderDatabase

    @Inject
    lateinit var bookRepository: BookRepository

    @Inject
    lateinit var chapterRepository: ChapterRepository

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @After
    fun teardown() {
        database.close()
    }

    private suspend fun insertTestBook(bookId: Int): Book {
        val book = Book(
            bookId = bookId,
            title = "Test Book $bookId",
            author = "Author",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01"
        )
        bookRepository.insert(book)
        return book
    }

    @Test
    fun insertAndRetrieveChapter() = runTest {
        insertTestBook(1)

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = "/path/ch1.html"
        )
        chapterRepository.insert(chapter)

        val retrieved = chapterRepository.getChapterById(1).first()
        assertNotNull(retrieved)
        assertEquals("Chapter 1", retrieved?.chapterTitle)
        assertEquals(1, retrieved?.chapterNumber)
    }

    @Test
    fun getChaptersForBookReturnsOrderedChapters() = runTest {
        insertTestBook(1)

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 3, chapterTitle = "Chapter 3", htmlFilePath = "/path/ch3.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html"),
            Chapter(chapterId = 3, bookId = 1, chapterNumber = 2, chapterTitle = "Chapter 2", htmlFilePath = "/path/ch2.html")
        )
        chapters.forEach { chapterRepository.insert(it) }

        val retrieved = chapterRepository.getChaptersForBook(1).first()
        assertEquals(3, retrieved.size)
        assertEquals(1, retrieved[0].chapterNumber)
        assertEquals(2, retrieved[1].chapterNumber)
        assertEquals(3, retrieved[2].chapterNumber)
    }

    @Test
    fun getChapterByNumberReturnsCorrectChapter() = runTest {
        insertTestBook(1)

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/path/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Chapter 2", htmlFilePath = "/path/ch2.html"),
            Chapter(chapterId = 3, bookId = 1, chapterNumber = 3, chapterTitle = "Chapter 3", htmlFilePath = "/path/ch3.html")
        )
        chapters.forEach { chapterRepository.insert(it) }

        val chapter = chapterRepository.getChapterByNumber(1, 2).first()
        assertNotNull(chapter)
        assertEquals("Chapter 2", chapter?.chapterTitle)
        assertEquals(2, chapter?.chapterNumber)
    }

    @Test
    fun getFirstAndLastChapter() = runTest {
        insertTestBook(1)

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "First", htmlFilePath = "/path/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Middle", htmlFilePath = "/path/ch2.html"),
            Chapter(chapterId = 3, bookId = 1, chapterNumber = 3, chapterTitle = "Last", htmlFilePath = "/path/ch3.html")
        )
        chapters.forEach { chapterRepository.insert(it) }

        val firstChapter = chapterRepository.getFirstChapter(1).first()
        assertEquals("First", firstChapter?.chapterTitle)

        val lastChapter = chapterRepository.getLastChapter(1).first()
        assertEquals("Last", lastChapter?.chapterTitle)
    }

    @Test
    fun getChapterCountReturnsCorrectCount() = runTest {
        insertTestBook(1)

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html"),
            Chapter(chapterId = 3, bookId = 1, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path/ch3.html")
        )
        chapters.forEach { chapterRepository.insert(it) }

        val count = chapterRepository.getChapterCount(1).first()
        assertEquals(3, count)
    }

    @Test
    fun deleteChaptersByBookIdRemovesAllChapters() = runTest {
        insertTestBook(1)

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html")
        )
        chapters.forEach { chapterRepository.insert(it) }

        chapterRepository.deleteChaptersByBookId(1)

        val remaining = chapterRepository.getChaptersForBook(1).first()
        assertEquals(0, remaining.size)
    }

    @Test
    fun updateChapterModifiesData() = runTest {
        insertTestBook(1)

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Original Title",
            htmlFilePath = "/path/ch1.html"
        )
        chapterRepository.insert(chapter)

        val updatedChapter = chapter.copy(chapterTitle = "Updated Title")
        chapterRepository.update(updatedChapter)

        val retrieved = chapterRepository.getChapterById(1).first()
        assertEquals("Updated Title", retrieved?.chapterTitle)
    }

    @Test
    fun foreignKeyConstraintDeletesChaptersWhenBookDeleted() = runTest {
        val book = insertTestBook(1)

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path/ch2.html")
        )
        chapters.forEach { chapterRepository.insert(it) }

        bookRepository.delete(book)

        val remainingChapters = chapterRepository.getChaptersForBook(1).first()
        assertEquals(0, remainingChapters.size)
    }

    @Test
    fun multipleBooksDifferentChapters() = runTest {
        insertTestBook(1)
        insertTestBook(2)

        val book1Chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Book1 Ch1", htmlFilePath = "/path/b1ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Book1 Ch2", htmlFilePath = "/path/b1ch2.html")
        )
        val book2Chapters = listOf(
            Chapter(chapterId = 3, bookId = 2, chapterNumber = 1, chapterTitle = "Book2 Ch1", htmlFilePath = "/path/b2ch1.html"),
            Chapter(chapterId = 4, bookId = 2, chapterNumber = 2, chapterTitle = "Book2 Ch2", htmlFilePath = "/path/b2ch2.html"),
            Chapter(chapterId = 5, bookId = 2, chapterNumber = 3, chapterTitle = "Book2 Ch3", htmlFilePath = "/path/b2ch3.html")
        )

        (book1Chapters + book2Chapters).forEach { chapterRepository.insert(it) }

        val book1Retrieved = chapterRepository.getChaptersForBook(1).first()
        assertEquals(2, book1Retrieved.size)

        val book2Retrieved = chapterRepository.getChaptersForBook(2).first()
        assertEquals(3, book2Retrieved.size)
    }
}