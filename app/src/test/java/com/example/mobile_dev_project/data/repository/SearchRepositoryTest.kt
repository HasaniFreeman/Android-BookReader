package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.dao.FakeChapterDao
import com.example.mobile_dev_project.data.entities.Chapter
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SearchRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var fakeChapterDao: FakeChapterDao
    private lateinit var chapterRepository: ChapterRepository
    private lateinit var fileRepository: FileRepository
    private lateinit var searchRepository: SearchRepository

    @Before
    fun setup() {
        fakeChapterDao = FakeChapterDao()
        chapterRepository = ChapterRepository(fakeChapterDao)
        fileRepository = mockk(relaxed = true)
        searchRepository = SearchRepository(chapterRepository, fileRepository)
    }

    private suspend fun createTestChapter(
        chapterId: Int,
        bookId: Int,
        chapterNumber: Int,
        title: String,
        content: String
    ): Chapter {
        val chapterFile = tempFolder.newFile("chapter_$chapterId.html")
        chapterFile.writeText("""
            <!DOCTYPE html>
            <html>
            <head><title>$title</title></head>
            <body>
                <h1>$title</h1>
                <p>$content</p>
            </body>
            </html>
        """.trimIndent())

        val chapter = Chapter(
            chapterId = chapterId,
            bookId = bookId,
            chapterNumber = chapterNumber,
            chapterTitle = title,
            htmlFilePath = chapterFile.absolutePath
        )
        chapterRepository.insert(chapter)
        return chapter
    }

    @Test
    fun `searchInBook finds single match`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = "The quick brown fox jumps over the lazy dog."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "fox")

        assertEquals(1, results.size)
        assertTrue(results[0].snippet.contains("fox", ignoreCase = true))
        assertEquals(1, results[0].chapterId)
    }

    @Test
    fun `searchInBook finds multiple matches in same chapter`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = "The cat sat on the mat. The cat was happy. Another cat appeared."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "cat")

        assertEquals(3, results.size)
        results.forEach { result ->
            assertTrue(result.snippet.contains("cat", ignoreCase = true))
        }
    }

    @Test
    fun `searchInBook finds matches across multiple chapters`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = "The hero begins the journey."
        )
        createTestChapter(
            chapterId = 2,
            bookId = 1,
            chapterNumber = 2,
            title = "Chapter 2",
            content = "The hero faces challenges."
        )
        createTestChapter(
            chapterId = 3,
            bookId = 1,
            chapterNumber = 3,
            title = "Chapter 3",
            content = "The hero succeeds."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "hero")

        assertEquals(3, results.size)
        assertEquals(1, results[0].chapterId)
        assertEquals(2, results[1].chapterId)
        assertEquals(3, results[2].chapterId)
    }

    @Test
    fun `searchInBook is case insensitive`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = "HELLO world, Hello again, hello there."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "hello")

        assertEquals(3, results.size)
    }

    @Test
    fun `searchInBook returns empty list for blank query`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = "Some content here."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "")

        assertEquals(0, results.size)
    }

    @Test
    fun `searchInBook returns empty list for whitespace query`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = "Some content here."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "   ")

        assertEquals(0, results.size)
    }

    @Test
    fun `searchInBook returns empty list when no matches found`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = "The quick brown fox."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "elephant")

        assertEquals(0, results.size)
    }

    @Test
    fun `searchInBook handles book with no chapters`() = runTest {
        val results = searchRepository.searchInBook(bookId = 999, query = "test")

        assertEquals(0, results.size)
    }

    @Test
    fun `searchInBook snippet contains context before match`() = runTest {
        val longContent = "a".repeat(100) + " searchterm " + "b".repeat(100)
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = longContent
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "searchterm")

        assertEquals(1, results.size)
        assertTrue(results[0].snippet.startsWith("..."))
        assertTrue(results[0].snippet.contains("searchterm"))
    }

    @Test
    fun `searchInBook snippet contains context after match`() = runTest {
        val longContent = "a".repeat(100) + " searchterm " + "b".repeat(200)
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = longContent
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "searchterm")

        assertEquals(1, results.size)
        assertTrue(results[0].snippet.endsWith("..."))
        assertTrue(results[0].snippet.contains("searchterm"))
    }

    @Test
    fun `searchInBook handles HTML entities`() = runTest {
        val chapterFile = tempFolder.newFile("chapter_1.html")
        chapterFile.writeText("""
            <html><body>
            <p>Testing &amp; searching &lt;tags&gt; with &quot;quotes&quot;</p>
            </body></html>
        """.trimIndent())

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = chapterFile.absolutePath
        )
        chapterRepository.insert(chapter)

        val results = searchRepository.searchInBook(bookId = 1, query = "searching")

        assertEquals(1, results.size)
        assertTrue(results[0].snippet.contains("searching"))
    }

    @Test
    fun `searchInBook strips HTML tags from content`() = runTest {
        val chapterFile = tempFolder.newFile("chapter_1.html")
        chapterFile.writeText("""
            <html><body>
            <p><strong>Bold</strong> and <em>italic</em> text with <a href="#">links</a></p>
            </body></html>
        """.trimIndent())

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = chapterFile.absolutePath
        )
        chapterRepository.insert(chapter)

        val results = searchRepository.searchInBook(bookId = 1, query = "italic")

        assertEquals(1, results.size)
        assertFalse(results[0].snippet.contains("<em>"))
        assertFalse(results[0].snippet.contains("</em>"))
    }

    @Test
    fun `searchInBook handles partial word matches`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = "The developer is developing software for development."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "develop")

        assertEquals(3, results.size)
    }

    @Test
    fun `searchInBook returns results with correct chapter titles`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Introduction",
            content = "The story begins here."
        )
        createTestChapter(
            chapterId = 2,
            bookId = 1,
            chapterNumber = 2,
            title = "The Journey",
            content = "The story continues."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "story")

        assertEquals(2, results.size)
        assertEquals("Introduction", results[0].chapterTitle)
        assertEquals("The Journey", results[1].chapterTitle)
    }

    @Test
    fun `searchInBook handles missing HTML file gracefully`() = runTest {
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = "/nonexistent/path/chapter.html"
        )
        chapterRepository.insert(chapter)

        val results = searchRepository.searchInBook(bookId = 1, query = "test")

        assertEquals(0, results.size)
    }

    @Test
    fun `searchInBook returns position of matches`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = "First word and second word and third word."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "word")

        assertEquals(3, results.size)
        assertTrue(results[0].position < results[1].position)
        assertTrue(results[1].position < results[2].position)
    }

    @Test
    fun `searchInBook handles special characters in query`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            content = "The price is $50.00 for this item."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "$50")

        assertEquals(1, results.size)
        assertTrue(results[0].snippet.contains("$50"))
    }

    @Test
    fun `searchInBook only searches in specified book`() = runTest {
        createTestChapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            title = "Book 1 Chapter",
            content = "Content for book one with keyword test."
        )
        createTestChapter(
            chapterId = 2,
            bookId = 2,
            chapterNumber = 1,
            title = "Book 2 Chapter",
            content = "Content for book two with keyword test."
        )

        val results = searchRepository.searchInBook(bookId = 1, query = "test")

        assertEquals(1, results.size)
        assertEquals(1, results[0].chapterId)
    }
}