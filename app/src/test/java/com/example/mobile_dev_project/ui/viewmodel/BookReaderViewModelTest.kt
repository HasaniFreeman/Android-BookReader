package com.example.mobile_dev_project.ui.viewmodel

import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.fake.FakeBookParsingRepository
import com.example.mobile_dev_project.fake.FakeBookRepository
import com.example.mobile_dev_project.fake.FakeChapterRepository
import com.example.mobile_dev_project.fake.FakeFileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import java.io.File

/**
 * Comprehensive unit tests for BookReaderViewModel
 * Uses fake repositories to test ViewModel in isolation
 * Target: ~100% coverage
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BookReaderViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var fakeFileRepository: FakeFileRepository
    private lateinit var fakeBookParsingRepository: FakeBookParsingRepository
    private lateinit var fakeBookRepository: FakeBookRepository
    private lateinit var fakeChapterRepository: FakeChapterRepository
    private lateinit var viewModel: BookReaderViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        fakeFileRepository = FakeFileRepository()
        fakeBookRepository = FakeBookRepository()
        fakeChapterRepository = FakeChapterRepository()
        fakeBookParsingRepository = FakeBookParsingRepository(
            fakeBookRepository,
            fakeChapterRepository,
            fakeFileRepository
        )

        viewModel = BookReaderViewModel(
            fakeFileRepository,
            fakeBookParsingRepository,
            fakeBookRepository,
            fakeChapterRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // URL INPUT
    @Test
    fun `updateUrlInput updates state correctly`() {
        viewModel.updateUrlInput("https://example.com/book.zip")
        assertEquals("https://example.com/book.zip", viewModel.urlInput)
    }

    @Test
    fun `updateUrlInput with empty string clears input`() {
        viewModel.updateUrlInput("test")
        viewModel.updateUrlInput("")
        assertEquals("", viewModel.urlInput)
    }

    // Download Flow Test
    @Test
    fun `downloadBook with blank URL shows error`() {
        viewModel.urlInput = ""
        viewModel.downloadBook()

        assertEquals("Please enter a valid URL", viewModel.downloadMessage)
        assertFalse(viewModel.isDownloading)
    }


    // Messages
    @Test
    fun `clearMessage clears downloadMessage`() {
        viewModel.downloadMessage = "Test message"
        viewModel.clearMessage()
        assertEquals("", viewModel.downloadMessage)
    }

    // Book Selection
    @Test
    fun `selectedBook updates selectedBookId`() {
        viewModel.selectedBook(42)
        assertEquals(42, viewModel.selectedBookId)
    }

    @Test
    fun `selectedBook can set to different values`() {
        viewModel.selectedBook(1)
        assertEquals(1, viewModel.selectedBookId)
        viewModel.selectedBook(99)
        assertEquals(99, viewModel.selectedBookId)
    }


    @Test
    fun `updateBookLastAccessed handles non-existent book`() = runTest {
        viewModel.updateBookLastAccessed(999)
        advanceUntilIdle()

        val book = fakeBookRepository.getBookById(999).first()
        assertNull(book)
    }

    // Immersive Mode
    @Test
    fun `toggleTocImmersiveMode toggles state`() {
        assertFalse(viewModel.isTocImmersiveMode)
        viewModel.toggleTocImmersiveMode()
        assertTrue(viewModel.isTocImmersiveMode)
        viewModel.toggleTocImmersiveMode()
        assertFalse(viewModel.isTocImmersiveMode)
    }

    @Test
    fun `updateTocImmersiveMode sets specific state`() {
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
    fun `updateReadingImmersiveMode sets specific state`() {
        viewModel.updateReadingImmersiveMode(true)
        assertTrue(viewModel.isReadingImmersiveMode)
        viewModel.updateReadingImmersiveMode(false)
        assertFalse(viewModel.isReadingImmersiveMode)
    }

    // Chapter Navigation
    @Test
    fun `updateCurrentChapterIndex updates state`() {
        viewModel.updateCurrentChapterIndex(5)
        assertEquals(5, viewModel.currentChapterIndex)
    }

    @Test
    fun `updateCurrentChapterIndex with zero`() {
        viewModel.updateCurrentChapterIndex(10)
        viewModel.updateCurrentChapterIndex(0)
        assertEquals(0, viewModel.currentChapterIndex)
    }

    // Scroll Position
    @Test
    fun `saveChapterScrollPosition stores position`() {
        viewModel.saveChapterScrollPosition(1, 500)
        assertEquals(500, viewModel.getChapterScrollPosition(1))
    }

    @Test
    fun `getChapterScrollPosition returns zero for unsaved chapter`() {
        assertEquals(0, viewModel.getChapterScrollPosition(999))
    }

    @Test
    fun `saveChapterScrollPosition overwrites previous position`() {
        viewModel.saveChapterScrollPosition(1, 100)
        viewModel.saveChapterScrollPosition(1, 200)
        assertEquals(200, viewModel.getChapterScrollPosition(1))
    }

    // Chapter Loading
    @Test
    fun `loadChapterContent returns error for blank file path`() = runTest {
        val chapter = Chapter(1, 1, 1, "Test", "   ")
        val contentFlow = viewModel.loadChapterContent(chapter)
        advanceUntilIdle()

        val content = contentFlow.first()
        assertTrue(content.contains("file path is missing"))
    }


    // Search Tests
    @Test
    fun `updateSearchQuery updates state`() {
        viewModel.updateSearchQuery("test query")
        assertEquals("test query", viewModel.searchQuery)
    }

    @Test
    fun `performSearch with blank query returns empty results`() {
        viewModel.searchQuery = ""
        viewModel.performSearch()
        assertTrue(viewModel.searchResults.isEmpty())
        assertFalse(viewModel.isSearching)
    }

    @Test
    fun `performSearch with no selected book does nothing`() = runTest {
        viewModel.selectedBookId = null
        viewModel.searchQuery = "test"
        viewModel.performSearch()
        advanceUntilIdle()
        assertTrue(viewModel.searchResults.isEmpty())
    }

    @Test
    fun `performSearch finds matching chapters`() = runTest {
        viewModel.selectedBookId = 1
        fakeChapterRepository.addTestChapters(listOf(
            Chapter(1, 1, 1, "Introduction", "/path1.html"),
            Chapter(2, 1, 2, "The Story", "/path2.html"),
            Chapter(3, 1, 3, "Introduction to Coding", "/path3.html")
        ))

        viewModel.searchQuery = "introduction"
        viewModel.performSearch()
        advanceUntilIdle()

        assertEquals(2, viewModel.searchResults.size)
        assertFalse(viewModel.isSearching)
    }

    @Test
    fun `performSearch is case insensitive`() = runTest {
        viewModel.selectedBookId = 1
        fakeChapterRepository.addTestChapters(listOf(
            Chapter(1, 1, 1, "UPPERCASE", "/path1.html"),
            Chapter(2, 1, 2, "lowercase", "/path2.html")
        ))

        viewModel.searchQuery = "CASE"
        viewModel.performSearch()
        advanceUntilIdle()

        assertEquals(2, viewModel.searchResults.size)
    }

    @Test
    fun `clearSearch resets search state`() {
        viewModel.searchQuery = "test"
        viewModel.clearSearch()
        assertEquals("", viewModel.searchQuery)
        assertTrue(viewModel.searchResults.isEmpty())
    }

    // Repository Tests
    @Test
    fun `getChaptersForBook returns correct flow`() = runTest {
        fakeChapterRepository.addTestChapters(listOf(
            Chapter(1, 1, 1, "Chapter 1", "/path1.html"),
            Chapter(2, 1, 2, "Chapter 2", "/path2.html")
        ))

        val chaptersFlow = viewModel.getChaptersForBook(1)
        val chapters = chaptersFlow.first()

        assertEquals(2, chapters.size)
        assertEquals("Chapter 1", chapters[0].chapterTitle)
    }


    @Test
    fun `getChapterById returns correct flow`() = runTest {
        val testChapter = Chapter(1, 1, 1, "Test Chapter", "/path.html")
        fakeChapterRepository.insert(testChapter)

        val chapterFlow = viewModel.getChapterById(1)
        val chapter = chapterFlow.first()

        assertNotNull(chapter)
        assertEquals("Test Chapter", chapter?.chapterTitle)
    }

    @Test
    fun `getChapterIndexInBook returns correct index`() = runTest {
        fakeChapterRepository.addTestChapters(listOf(
            Chapter(1, 1, 1, "Chapter 1", "/path1.html"),
            Chapter(2, 1, 2, "Chapter 2", "/path2.html"),
            Chapter(3, 1, 3, "Chapter 3", "/path3.html")
        ))

        val index = viewModel.getChapterIndexInBook(1, 2)
        assertEquals(1, index)
    }

    @Test
    fun `getChapterIndexInBook returns zero for non-existent chapter`() = runTest {
        fakeChapterRepository.addTestChapters(listOf(
            Chapter(1, 1, 1, "Chapter 1", "/path1.html")
        ))

        val index = viewModel.getChapterIndexInBook(1, 999)
        assertEquals(0, index)
    }

    @Test
    fun `books StateFlow emits repository data`() = runTest {
        val testBook = Book(1, "Book 1", "Author", null, "/path", "url", "2024-01-01", null)
        fakeBookRepository.insert(testBook)

        val books = viewModel.books.first()
        assertEquals(1, books.size)
    }

}