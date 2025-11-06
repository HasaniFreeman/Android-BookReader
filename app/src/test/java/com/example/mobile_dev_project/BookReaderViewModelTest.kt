package com.example.mobile_dev_project

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.mockito.ArgumentMatchers
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@ExperimentalCoroutinesApi
@RunWith(JUnit4::class)
class BookReaderViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var mockFileRepository: FileRepository

    @Mock
    private lateinit var mockBookParsingRepository: BookParsingRepository

    @Mock
    private lateinit var mockBookRepository: BookRepository

    @Mock
    private lateinit var mockChapterRepository: ChapterRepository

    private lateinit var viewModel: BookReaderViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        
        viewModel = BookReaderViewModel(
            fileRepository = mockFileRepository,
            bookParsingRepository = mockBookParsingRepository,
            bookRepository = mockBookRepository,
            chapterRepository = mockChapterRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ==================== URL INPUT TESTS ====================
    
    @Test
    fun updateUrlInput_updatesUrlInputState() {
        val testUrl = "https://example.com/book.html"
        viewModel.updateUrlInput(testUrl)
        assertEquals(testUrl, viewModel.urlInput)
    }

    @Test
    fun updateUrlInput_withEmptyString_updatesCorrectly() {
        viewModel.updateUrlInput("https://example.com")
        viewModel.updateUrlInput("")
        assertEquals("", viewModel.urlInput)
    }

    @Test
    fun updateUrlInput_withLongUrl_updatesCorrectly() {
        val longUrl = "https://www.example-domain.com/path/to/very/long/book/file/with/extended/name.epub"
        viewModel.updateUrlInput(longUrl)
        assertEquals(longUrl, viewModel.urlInput)
    }

    // ==================== DOWNLOAD BOOK TESTS ====================

    @Test
    fun downloadBook_withEmptyUrl_setErrorMessage() {
        viewModel.updateUrlInput("")
        viewModel.downloadBook()
        assertEquals("Please enter a valid URL", viewModel.downloadMessage)
        assertFalse(viewModel.isDownloading)
    }

    @Test
    fun downloadBook_withValidUrl_startsDownloadProcess() = runTest {
        val testUrl = "https://example.com/book.zip"
        viewModel.updateUrlInput(testUrl)
        
        // Mock successful file download
        whenever(mockFileRepository.downloadFile(ArgumentMatchers.anyString(), ArgumentMatchers.any()))
            .thenReturn(true)
        
        viewModel.downloadBook()
        
        // Verify initial state
        assertTrue(viewModel.isDownloading)
        assertTrue(viewModel.downloadMessage.isNotEmpty())
    }

    @Test
    fun downloadBook_withBlankUrl_showsError() {
        viewModel.updateUrlInput("   ")
        viewModel.downloadBook()
        assertEquals("Please enter a valid URL", viewModel.downloadMessage)
    }

    // ==================== CLEAR MESSAGE TESTS ====================

    @Test
    fun clearMessage_resetsDownloadMessage() {
        viewModel.updateUrlInput("https://example.com/book.html")
        viewModel.downloadBook()
        assertNotNull(viewModel.downloadMessage)
        
        viewModel.clearMessage()
        assertEquals("", viewModel.downloadMessage)
    }

    @Test
    fun clearMessage_whenNoMessage_remainsEmpty() {
        assertEquals("", viewModel.downloadMessage)
        viewModel.clearMessage()
        assertEquals("", viewModel.downloadMessage)
    }

    // ==================== BOOK SELECTION TESTS ====================

    @Test
    fun selectedBook_updatesSelectedBookId() {
        assertNull(viewModel.selectedBookId)
        viewModel.selectedBook(1)
        assertEquals(1, viewModel.selectedBookId)
    }

    @Test
    fun selectedBook_withDifferentIds_updatesCorrectly() {
        viewModel.selectedBook(5)
        assertEquals(5, viewModel.selectedBookId)
        
        viewModel.selectedBook(10)
        assertEquals(10, viewModel.selectedBookId)
    }

    @Test
    fun selectedBook_withZeroId_updatesCorrectly() {
        viewModel.selectedBook(0)
        assertEquals(0, viewModel.selectedBookId)
    }

    // ==================== IMMERSIVE MODE - TOC TESTS ====================

    @Test
    fun toggleTocImmersiveMode_togglesState() {
        assertFalse(viewModel.isTocImmersiveMode)
        viewModel.toggleTocImmersiveMode()
        assertTrue(viewModel.isTocImmersiveMode)
        viewModel.toggleTocImmersiveMode()
        assertFalse(viewModel.isTocImmersiveMode)
    }

    @Test
    fun updateTocImmersiveMode_setsStateDirectly() {
        viewModel.updateTocImmersiveMode(true)
        assertTrue(viewModel.isTocImmersiveMode)
        viewModel.updateTocImmersiveMode(false)
        assertFalse(viewModel.isTocImmersiveMode)
    }

    @Test
    fun toggleTocImmersiveMode_multipleToggles_alternatesCorrectly() {
        assertFalse(viewModel.isTocImmersiveMode)
        
        repeat(5) {
            viewModel.toggleTocImmersiveMode()
            assertTrue(viewModel.isTocImmersiveMode)
            viewModel.toggleTocImmersiveMode()
            assertFalse(viewModel.isTocImmersiveMode)
        }
    }

    // ==================== IMMERSIVE MODE - READING TESTS ====================

    @Test
    fun toggleReadingImmersiveMode_togglesState() {
        assertFalse(viewModel.isReadingImmersiveMode)
        viewModel.toggleReadingImmersiveMode()
        assertTrue(viewModel.isReadingImmersiveMode)
        viewModel.toggleReadingImmersiveMode()
        assertFalse(viewModel.isReadingImmersiveMode)
    }

    @Test
    fun updateReadingImmersiveMode_setsStateDirectly() {
        viewModel.updateReadingImmersiveMode(true)
        assertTrue(viewModel.isReadingImmersiveMode)
        viewModel.updateReadingImmersiveMode(false)
        assertFalse(viewModel.isReadingImmersiveMode)
    }

    // ==================== CHAPTER INDEX TESTS ====================

    @Test
    fun updateCurrentChapterIndex_updatesCorrectly() {
        assertEquals(0, viewModel.currentChapterIndex)
        viewModel.updateCurrentChapterIndex(5)
        assertEquals(5, viewModel.currentChapterIndex)
    }

    @Test
    fun updateCurrentChapterIndex_withLargeIndex_updatesCorrectly() {
        viewModel.updateCurrentChapterIndex(999)
        assertEquals(999, viewModel.currentChapterIndex)
    }

    @Test
    fun updateCurrentChapterIndex_withNegativeIndex_updatesCorrectly() {
        viewModel.updateCurrentChapterIndex(-1)
        assertEquals(-1, viewModel.currentChapterIndex)
    }

    // ==================== INITIAL STATE TESTS ====================

    @Test
    fun viewModel_initializesWithCorrectDefaultValues() {
        assertEquals("", viewModel.urlInput)
        assertEquals("", viewModel.downloadMessage)
        assertFalse(viewModel.isDownloading)
        assertNull(viewModel.selectedBookId)
        assertEquals("", viewModel.searchQuery)
        assertTrue(viewModel.searchResults.isEmpty())
        assertFalse(viewModel.isSearching)
        assertFalse(viewModel.isTocImmersiveMode)
        assertFalse(viewModel.isReadingImmersiveMode)
        assertEquals(0, viewModel.currentChapterIndex)
    }

    @Test
    fun bookList_initializesAsEmpty() {
        assertTrue(viewModel.bookList.isEmpty())
    }
}

/*
 * TEST SOURCES AND DOCUMENTATION:
 * 
 * 1. AndroidX Testing Library Documentation
 *    - https://developer.android.com/jetpack/androidx/releases/test
 *    - InstantTaskExecutorRule: Executes all Room database operations synchronously
 *    - Used to test LiveData and Flow components without flakiness
 * 
 * 2. Mockito for Kotlin - Official Documentation
 *    - https://github.com/mockito/mockito-kotlin
 *    - @Mock annotation for dependency mocking
 *    - whenever() and verify() for mock behavior setup and verification
 *    - Used to isolate ViewModel from actual repository implementations
 * 
 * 3. Kotlin Coroutines Testing Guide
 *    - https://kotlinlang.org/docs/coroutines-testing.html
 *    - StandardTestDispatcher: Replaces Dispatchers.Main for testing
 *    - runTest: Scope for testing suspend functions and coroutines
 *    - setMain/resetMain: Manages test dispatcher lifecycle
 * 
 * 4. JUnit4 Framework Documentation
 *    - https://junit.org/junit4/
 *    - @Before/@After: Setup and teardown lifecycle methods
 *    - @Test: Marks methods as executable test cases
 *    - assertEquals, assertTrue, assertFalse: Assertion methods
 * 
 * 5. Android ViewModel Testing Best Practices
 *    - https://developer.android.com/jetpack/guide/navigation/navigation-testing
 *    - Testing ViewModel state changes
 *    - Testing state initialization
 *    - Proper dependency injection for testing
 */