package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.dao.FakeChapterDao
import com.example.mobile_dev_project.data.entities.Chapter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ChapterRepositoryTest {

    private lateinit var fakeDao: FakeChapterDao
    private lateinit var repository: ChapterRepository

    @Before
    fun setup() {
        fakeDao = FakeChapterDao()
        repository = ChapterRepository(fakeDao)
    }

    @Test
    fun `insert chapter adds to repository`() = runTest {
        val chapter = Chapter(
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = "/path/chapter1.html"
        )

        repository.insert(chapter)

        val chapters = repository.getChaptersForBook(1).first()
        assertEquals(1, chapters.size)
        assertEquals("Chapter 1", chapters.first().chapterTitle)
    }

    @Test
    fun `insertAll adds multiple chapters`() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path1.html"),
            Chapter(bookId = 1, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path2.html"),
            Chapter(bookId = 1, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path3.html")
        )

        repository.insertAll(chapters)

        val retrieved = repository.getChaptersForBook(1).first()
        assertEquals(3, retrieved.size)
    }

    @Test
    fun `update modifies existing chapter`() = runTest {
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Original",
            htmlFilePath = "/original.html"
        )
        repository.insert(chapter)

        val updated = chapter.copy(chapterTitle = "Updated", htmlFilePath = "/updated.html")
        repository.update(updated)

        val retrieved = repository.getChapterById(1).first()
        assertEquals("Updated", retrieved?.chapterTitle)
        assertEquals("/updated.html", retrieved?.htmlFilePath)
    }

    @Test
    fun `delete removes chapter from repository`() = runTest {
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "To Delete",
            htmlFilePath = "/path.html"
        )
        repository.insert(chapter)

        repository.delete(chapter)

        val retrieved = repository.getChapterById(1).first()
        assertNull(retrieved)
    }

    @Test
    fun `deleteChaptersByBookId removes all chapters for book`() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1, chapterNumber = 1, chapterTitle = "Book1 Ch1", htmlFilePath = "/path1.html"),
            Chapter(bookId = 1, chapterNumber = 2, chapterTitle = "Book1 Ch2", htmlFilePath = "/path2.html"),
            Chapter(bookId = 2, chapterNumber = 1, chapterTitle = "Book2 Ch1", htmlFilePath = "/path3.html")
        )
        repository.insertAll(chapters)

        repository.deleteChaptersByBookId(1)

        val book1Chapters = repository.getChaptersForBook(1).first()
        val book2Chapters = repository.getChaptersForBook(2).first()
        assertEquals(0, book1Chapters.size)
        assertEquals(1, book2Chapters.size)
    }

    @Test
    fun `getChaptersForBook returns chapters in order`() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path3.html"),
            Chapter(bookId = 1, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path1.html"),
            Chapter(bookId = 1, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path2.html")
        )
        repository.insertAll(chapters)

        val retrieved = repository.getChaptersForBook(1).first()

        assertEquals(3, retrieved.size)
        assertEquals(1, retrieved[0].chapterNumber)
        assertEquals(2, retrieved[1].chapterNumber)
        assertEquals(3, retrieved[2].chapterNumber)
    }

    @Test
    fun `getChaptersForBook returns only chapters for specified book`() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1, chapterNumber = 1, chapterTitle = "Book1", htmlFilePath = "/path1.html"),
            Chapter(bookId = 2, chapterNumber = 1, chapterTitle = "Book2", htmlFilePath = "/path2.html")
        )
        repository.insertAll(chapters)

        val book1Chapters = repository.getChaptersForBook(1).first()
        val book2Chapters = repository.getChaptersForBook(2).first()

        assertEquals(1, book1Chapters.size)
        assertEquals(1, book2Chapters.size)
        assertEquals("Book1", book1Chapters.first().chapterTitle)
        assertEquals("Book2", book2Chapters.first().chapterTitle)
    }

    @Test
    fun `getChapterById returns correct chapter`() = runTest {
        val chapter = Chapter(
            chapterId = 5,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Find Me",
            htmlFilePath = "/path.html"
        )
        repository.insert(chapter)

        val found = repository.getChapterById(5).first()

        assertNotNull(found)
        assertEquals("Find Me", found?.chapterTitle)
    }

    @Test
    fun `getChapterById returns null when not found`() = runTest {
        val found = repository.getChapterById(999).first()
        assertNull(found)
    }

    @Test
    fun `getChapterByNumber returns correct chapter`() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path1.html"),
            Chapter(bookId = 1, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path2.html"),
            Chapter(bookId = 1, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path3.html")
        )
        repository.insertAll(chapters)

        val found = repository.getChapterByNumber(bookId = 1, chapterNumber = 2).first()

        assertNotNull(found)
        assertEquals("Ch2", found?.chapterTitle)
        assertEquals(2, found?.chapterNumber)
    }

    @Test
    fun `getChapterByNumber returns null when not found`() = runTest {
        val found = repository.getChapterByNumber(bookId = 1, chapterNumber = 99).first()
        assertNull(found)
    }

    @Test
    fun `getChapterCount returns correct count`() = runTest {
        val chapters = (1..7).map { i ->
            Chapter(
                bookId = 1,
                chapterNumber = i,
                chapterTitle = "Chapter $i",
                htmlFilePath = "/path$i.html"
            )
        }
        repository.insertAll(chapters)

        val count = repository.getChapterCount(1).first()

        assertEquals(7, count)
    }

    @Test
    fun `getChapterCount returns zero when no chapters`() = runTest {
        val count = repository.getChapterCount(1).first()
        assertEquals(0, count)
    }

    @Test
    fun `getFirstChapter returns chapter with lowest number`() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path3.html"),
            Chapter(bookId = 1, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path1.html"),
            Chapter(bookId = 1, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path2.html")
        )
        repository.insertAll(chapters)

        val first = repository.getFirstChapter(1).first()

        assertNotNull(first)
        assertEquals(1, first?.chapterNumber)
        assertEquals("Ch1", first?.chapterTitle)
    }

    @Test
    fun `getFirstChapter returns null when no chapters`() = runTest {
        val first = repository.getFirstChapter(1).first()
        assertNull(first)
    }

    @Test
    fun `getLastChapter returns chapter with highest number`() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path1.html"),
            Chapter(bookId = 1, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path3.html"),
            Chapter(bookId = 1, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path2.html")
        )
        repository.insertAll(chapters)

        val last = repository.getLastChapter(1).first()

        assertNotNull(last)
        assertEquals(3, last?.chapterNumber)
        assertEquals("Ch3", last?.chapterTitle)
    }

    @Test
    fun `getLastChapter returns null when no chapters`() = runTest {
        val last = repository.getLastChapter(1).first()
        assertNull(last)
    }

    @Test
    fun `multiple books can have chapters with same chapter numbers`() = runTest {
        val chapters = listOf(
            Chapter(bookId = 1, chapterNumber = 1, chapterTitle = "Book1 Ch1", htmlFilePath = "/path1.html"),
            Chapter(bookId = 2, chapterNumber = 1, chapterTitle = "Book2 Ch1", htmlFilePath = "/path2.html")
        )
        repository.insertAll(chapters)

        val book1Ch1 = repository.getChapterByNumber(1, 1).first()
        val book2Ch1 = repository.getChapterByNumber(2, 1).first()

        assertNotNull(book1Ch1)
        assertNotNull(book2Ch1)
        assertEquals("Book1 Ch1", book1Ch1?.chapterTitle)
        assertEquals("Book2 Ch1", book2Ch1?.chapterTitle)
    }
}