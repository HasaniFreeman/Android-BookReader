package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.fake.FakeChapterRepository
import com.example.mobile_dev_project.fake.FakeFileRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

class SearchRepositoryTest {

    private lateinit var chapterRepository: FakeChapterRepository
    private lateinit var fileRepository: FakeFileRepository
    private lateinit var searchRepository: SearchRepository
    private lateinit var testHtmlFile: File

    @Before
    fun setup() {
        chapterRepository = FakeChapterRepository()
        fileRepository = FakeFileRepository()
        searchRepository = SearchRepository(chapterRepository, fileRepository)

        // Create a temporary HTML file for testing
        testHtmlFile = File.createTempFile("test_chapter", ".html")
        testHtmlFile.writeText("""
            <html>
            <head><title>Test Chapter</title></head>
            <body>
                <h1>Chapter One</h1>
                <p>The quick brown fox jumps over the lazy dog.</p>
                <p>The fox is very clever and quick.</p>
                <p>Another paragraph about something else entirely.</p>
            </body>
            </html>
        """.trimIndent())
    }

    @Test
    fun searchInBook_withBlankQuery_returnsEmptyList() = runTest {
        // Arrange
        val bookId = 1

        // Act
        val results = searchRepository.searchInBook(bookId, "")

        // Assert
        assertTrue(results.isEmpty())
    }

    @Test
    fun searchInBook_withValidQuery_findsMatches() = runTest {
        // Arrange
        val bookId = 1
        val chapter = Chapter(
            chapterId = 1,
            bookId = bookId,
            chapterNumber = 1,
            chapterTitle = "Test Chapter",
            htmlFilePath = testHtmlFile.absolutePath
        )
        chapterRepository.addTestChapters(listOf(chapter))

        // Act
        val results = searchRepository.searchInBook(bookId, "fox")

        // Assert
        assertEquals(2, results.size) // Should find "fox" twice
        assertTrue(results.all { it.chapterId == 1 })
        assertTrue(results.all { it.snippet.contains("fox", ignoreCase = true) })
    }

    @Test
    fun searchInBook_caseInsensitive_findsMatches() = runTest {
        // Arrange
        val bookId = 1
        val chapter = Chapter(
            chapterId = 1,
            bookId = bookId,
            chapterNumber = 1,
            chapterTitle = "Test Chapter",
            htmlFilePath = testHtmlFile.absolutePath
        )
        chapterRepository.addTestChapters(listOf(chapter))

        // Act
        val results = searchRepository.searchInBook(bookId, "FOX")

        // Assert
        assertEquals(2, results.size)
    }

    @Test
    fun searchInBook_withMultipleChapters_searchesAll() = runTest {
        // Arrange
        val bookId = 1
        val chapter1File = File.createTempFile("chapter1", ".html")
        chapter1File.writeText("<html><body><p>The cat sat on the mat.</p></body></html>")

        val chapter2File = File.createTempFile("chapter2", ".html")
        chapter2File.writeText("<html><body><p>The cat chased the mouse.</p></body></html>")

        val chapters = listOf(
            Chapter(1, bookId, 1, "Chapter 1", chapter1File.absolutePath),
            Chapter(2, bookId, 2, "Chapter 2", chapter2File.absolutePath)
        )
        chapterRepository.addTestChapters(chapters)

        // Act
        val results = searchRepository.searchInBook(bookId, "cat")

        // Assert
        assertEquals(2, results.size)
        assertEquals(1, results.count { it.chapterId == 1 })
        assertEquals(1, results.count { it.chapterId == 2 })

        // Cleanup
        chapter1File.delete()
        chapter2File.delete()
    }

    @Test
    fun searchInBook_noMatches_returnsEmptyList() = runTest {
        // Arrange
        val bookId = 1
        val chapter = Chapter(
            chapterId = 1,
            bookId = bookId,
            chapterNumber = 1,
            chapterTitle = "Test Chapter",
            htmlFilePath = testHtmlFile.absolutePath
        )
        chapterRepository.addTestChapters(listOf(chapter))

        // Act
        val results = searchRepository.searchInBook(bookId, "elephant")

        // Assert
        assertTrue(results.isEmpty())
    }

    @Test
    fun searchInBook_stripsHtmlTags_searchesPlainText() = runTest {
        // Arrange
        val bookId = 1
        val chapter = Chapter(
            chapterId = 1,
            bookId = bookId,
            chapterNumber = 1,
            chapterTitle = "Test Chapter",
            htmlFilePath = testHtmlFile.absolutePath
        )
        chapterRepository.addTestChapters(listOf(chapter))

        // Act - search for text that exists in plain text but is in HTML tags
        val results = searchRepository.searchInBook(bookId, "quick")

        // Assert
        assertEquals(2, results.size)
        // Verify snippets don't contain HTML tags
        results.forEach { result ->
            assertFalse(result.snippet.contains("<"))
            assertFalse(result.snippet.contains(">"))
        }
    }

    @Test
    fun searchInBook_includesContextInSnippet() = runTest {
        // Arrange
        val bookId = 1
        val chapter = Chapter(
            chapterId = 1,
            bookId = bookId,
            chapterNumber = 1,
            chapterTitle = "Test Chapter",
            htmlFilePath = testHtmlFile.absolutePath
        )
        chapterRepository.addTestChapters(listOf(chapter))

        // Act
        val results = searchRepository.searchInBook(bookId, "fox")

        // Assert
        assertTrue(results.isNotEmpty())
        // Verify snippet includes surrounding context
        val firstResult = results[0]
        assertTrue(firstResult.snippet.length > "fox".length)
    }
}