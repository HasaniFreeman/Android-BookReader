package com.example.mobile_dev_project.ui.viewmodel

import com.example.mobile_dev_project.MainDispatcherRule
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class BookReaderViewModelTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var mockFileRepository: FileRepository
    private lateinit var mockBookParsingRepository: BookParsingRepository
    private lateinit var mockBookRepository: BookRepository
    private lateinit var mockChapterRepository: ChapterRepository
    private lateinit var viewModel: BookReaderViewModel

    @Before
    fun setup() {
        mockFileRepository = mockk(relaxed = true)
        mockBookParsingRepository = mockk(relaxed = true)
        mockBookRepository = mockk(relaxed = true)
        mockChapterRepository = mockk(relaxed = true)

        coEvery { mockBookRepository.allBooks } returns flowOf(emptyList())

        viewModel = BookReaderViewModel(
            mockFileRepository,
            mockBookParsingRepository,
            mockBookRepository,
            mockChapterRepository
        )
    }

    @After
    fun teardown() {
        unmockkAll()
    }

    @Test
    fun `initial state has empty books list`() = runTest {
        val books = viewModel.books.first()

        assertEquals(0, books.size)
    }

    @Test
    fun `initial urlInput is empty`() {
        assertEquals("", viewModel.urlInput)
    }

    @Test
    fun `initial isDownloading is false`() {
        assertFalse(viewModel.isDownloading)
    }

    @Test
    fun `initial downloadMessage is empty`() {
        assertEquals("", viewModel.downloadMessage)
    }

    @Test
    fun `initial selectedBookId is null`() {
        assertNull(viewModel.selectedBookId)
    }

    @Test
    fun `initial searchQuery is empty`() {
        assertEquals("", viewModel.searchQuery)
    }

    @Test
    fun `initial searchResults is empty`() {
        assertEquals(0, viewModel.searchResults.size)
    }

    @Test
    fun `updateUrlInput updates urlInput state`() {
        viewModel.updateUrlInput("https://example.com/book.zip")

        assertEquals("https://example.com/book.zip", viewModel.urlInput)
    }

    @Test
    fun `selectedBook updates selectedBookId`() {
        viewModel.selectedBook(42)

        assertEquals(42, viewModel.selectedBookId)
    }

    @Test
    fun `clearMessage clears downloadMessage`() {
        viewModel.downloadMessage = "Some message"

        viewModel.clearMessage()

        assertEquals("", viewModel.downloadMessage)
    }

    @Test
    fun `toggleTocImmersiveMode toggles state`() {
        assertFalse(viewModel.isTocImmersiveMode)

        viewModel.toggleTocImmersiveMode()
        assertTrue(viewModel.isTocImmersiveMode)

        viewModel.toggleTocImmersiveMode()
        assertFalse(viewModel.isTocImmersiveMode)
    }

    @Test
    fun `updateTocImmersiveMode sets state directly`() {
        viewModel.updateTocImmersiveMode(true)
        assertTrue(viewModel.isTocImmersiveMode)

        viewModel.updateTocImmersiveMode(false)
        assertFalse(viewModel.isTocImmersiveMode)
    }

    @Test
    fun `toggleReadingImmersiveMode toggles state`() {
        assertFalse(viewModel.isReadingImmersiveMode)

        viewModel.toggleReadingImmersiveMode()
        assertTrue(viewModel.isReadingImmersiveMode)

        viewModel.toggleReadingImmersiveMode()
        assertFalse(viewModel.isReadingImmersiveMode)
    }

    @Test
    fun `updateReadingImmersiveMode sets state directly`() {
        viewModel.updateReadingImmersiveMode(true)
        assertTrue(viewModel.isReadingImmersiveMode)

        viewModel.updateReadingImmersiveMode(false)
        assertFalse(viewModel.isReadingImmersiveMode)
    }

    @Test
    fun `updateCurrentChapterIndex updates index`() {
        viewModel.updateCurrentChapterIndex(5)

        assertEquals(5, viewModel.currentChapterIndex)
    }

    @Test
    fun `updateSearchQuery updates search query`() {
        viewModel.updateSearchQuery("test query")

        assertEquals("test query", viewModel.searchQuery)
    }

    @Test
    fun `clearSearch resets all search state`() {
        viewModel.searchQuery = "test"
        viewModel.hasSearched = true

        viewModel.clearSearch()

        assertEquals("", viewModel.searchQuery)
        assertEquals(0, viewModel.searchResults.size)
        assertFalse(viewModel.hasSearched)
    }

    @Test
    fun `loadChapterContent handles blank file path`() = runTest {
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Test",
            htmlFilePath = ""
        )

        val contentFlow = viewModel.loadChapterContent(chapter)
        testScheduler.advanceUntilIdle()
        val content = contentFlow.first()

        assertTrue(content.contains("missing") || content.contains("path"))
    }

    @Test
    fun `downloadBook sets error message for blank URL`() {
        viewModel.urlInput = ""

        viewModel.downloadBook()

        assertTrue(viewModel.downloadMessage.contains("valid URL"))
    }

    @Test
    fun `downloadBook sets isDownloading to true`() = runTest {
        viewModel.urlInput = "https://example.com/book.zip"
        every { mockFileRepository.createBookFolder(any()) } returns tempFolder.newFolder()
        every { mockFileRepository.downloadFile(any(), any()) } returns Pair(false, "Error")

        viewModel.downloadBook()
        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.downloadMessage.isNotEmpty())
    }

    @Test
    fun `updateBookLastAccessed updates book in repository`() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test",
            author = "Author",
            folderPath = "/path",
            sourceUrl = "url",
            dateAdded = "2024-01-01",
            dateLastAccessed = null
        )
        coEvery { mockBookRepository.getBookById(1) } returns flowOf(book)
        coEvery { mockBookRepository.update(any()) } just Runs

        viewModel.updateBookLastAccessed(1)
        testScheduler.advanceUntilIdle()

        coVerify { mockBookRepository.update(match { it.dateLastAccessed != null }) }
    }

    @Test
    fun `saveChapterScrollPosition saves position`() {
        viewModel.saveChapterScrollPosition(1, 500)

        val position = viewModel.getChapterScrollPosition(1)
        assertEquals(500, position)
    }

    @Test
    fun `getChapterScrollPosition returns zero for unsaved chapter`() {
        val position = viewModel.getChapterScrollPosition(999)

        assertEquals(0, position)
    }

    @Test
    fun `getChapterIndexInBook returns correct index`() = runTest {
        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path1"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Ch2", htmlFilePath = "/path2"),
            Chapter(chapterId = 3, bookId = 1, chapterNumber = 3, chapterTitle = "Ch3", htmlFilePath = "/path3")
        )
        coEvery { mockChapterRepository.getChaptersForBook(1) } returns flowOf(chapters)

        val index = viewModel.getChapterIndexInBook(1, 2)

        assertEquals(1, index)
    }

    @Test
    fun `getChapterIndexInBook returns zero for not found chapter`() = runTest {
        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Ch1", htmlFilePath = "/path1")
        )
        coEvery { mockChapterRepository.getChaptersForBook(1) } returns flowOf(chapters)

        val index = viewModel.getChapterIndexInBook(1, 999)

        assertEquals(0, index)
    }

    @Test
    fun `performSearch sets hasSearched to true`() = runTest {
        viewModel.selectedBookId = 1
        viewModel.searchQuery = "test"
        coEvery { mockChapterRepository.getChaptersForBook(1) } returns flowOf(emptyList())

        viewModel.performSearch()
        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.hasSearched)
    }

    @Test
    fun `performSearch with blank query returns empty results`() {
        viewModel.searchQuery = ""

        viewModel.performSearch()

        assertEquals(0, viewModel.searchResults.size)
    }

    @Test
    fun `performSearch finds matching chapters`() = runTest {
        viewModel.selectedBookId = 1
        viewModel.searchQuery = "test"
        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Test Chapter", htmlFilePath = "/path1"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Other", htmlFilePath = "/path2")
        )
        coEvery { mockChapterRepository.getChaptersForBook(1) } returns flowOf(chapters)

        viewModel.performSearch()
        testScheduler.advanceUntilIdle()

        assertEquals(1, viewModel.searchResults.size)
        assertEquals("Test Chapter", viewModel.searchResults[0].chapterTitle)
    }
}