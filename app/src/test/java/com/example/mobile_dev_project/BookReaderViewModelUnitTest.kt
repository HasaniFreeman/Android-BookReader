package com.example.mobile_dev_project

import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit Tests for BookReaderViewModel
 *
 * Tests cover (FOR NOW) :
 * - Chapter data retrieval
 * - Search functionality
 * - Immersive mode state
 * - Book selection
 *
 */
class BookReaderViewModelTest {

    private lateinit var viewModel: BookReaderViewModel

    @Before
    fun setup() {
        viewModel = BookReaderViewModel()
    }

    // TEST VIEW MODEL INITIALIZES WITH THE SAMPLE BOOKS
    fun viewModel_initializes_withSampleBooks() {
        val books = viewModel.bookList
        assertEquals(3, books.size)
        assertEquals("Pride and Prejudice", books[0].title)
        assertEquals("The Great Gatsby", books[1].title)
        assertEquals("To Kill a Mockingbird", books[2].title)
    }

    // GETS THE CHAPTERS FOR A SPECIFIC BOOK
    @Test
    fun getChaptersForBook_returnsCorrectChapters() {
        val chapters = viewModel.getChaptersForBook(1)
        assertEquals(5, chapters.size)
        assertTrue(chapters.all { it.bookId == 1 })
    }

    // GETS CHAPTERS FOR A BOOK WITH NO CHAPTER
    @Test
    fun getChaptersForBook_withInvalidBookId_returnsEmpty() {
        val chapters = viewModel.getChaptersForBook(999)
        assertTrue(chapters.isEmpty())
    }

    // CHAPTERS ARE NUMBERED CORRECTLY
    @Test
    fun chapters_areNumberedSequentially() {
        val chapters = viewModel.getChaptersForBook(1)
        chapters.forEachIndexed { index, chapter ->
            assertEquals(index + 1, chapter.chapterNumber)
        }
    }

    // SELECTING A BOOK UPDATES THE SELECTED BOOK ID
    @Test
    fun selectedBook_updatesSelectedBookId() {
        assertNull(viewModel.selectedBookId)
        viewModel.selectedBook(1)
        assertEquals(1, viewModel.selectedBookId)
    }

    // SEARCH QUERY UPDATES AS INTENDED
    @Test
    fun updateSearchQuery_updatesQuery() {
        assertEquals("", viewModel.searchQuery)
        viewModel.updateSearchQuery("test query")
        assertEquals("test query", viewModel.searchQuery)
    }

    // SEARCH WITH EMPTY QUERIES RETURN NOTHING
    @Test
    fun performSearch_withEmptyQuery_returnsNoResults() {
        viewModel.updateSearchQuery("")
        viewModel.performSearch()
        assertTrue(viewModel.searchResults.isEmpty())
    }

    // SEARCH WITH VALID QUERY RETURNS A RESULT
    @Test
    fun performSearch_withValidQuery_returnsResults() {
        viewModel.selectedBook(1)
        viewModel.updateSearchQuery("chapter")
        viewModel.performSearch()
        assertTrue(viewModel.searchResults.isNotEmpty())
    }

    // SEARCH RESULT CONTAINS CHAPTER INTO
    @Test
    fun searchResults_containChapterInformation() {
        viewModel.selectedBook(1)
        viewModel.updateSearchQuery("truth")
        viewModel.performSearch()

        if (viewModel.searchResults.isNotEmpty()) {
            val result = viewModel.searchResults[0]
            assertNotNull(result.chapterId)
            assertNotNull(result.chapterTitle)
            assertNotNull(result.snippet)
        }
    }

    // CLEAR SEARCH RESETS THE QUERY AND RESULTS
    @Test
    fun clearSearch_resetsQueryAndResults() {
        viewModel.updateSearchQuery("test")
        viewModel.performSearch()
        viewModel.clearSearch()

        assertEquals("", viewModel.searchQuery)
        assertTrue(viewModel.searchResults.isEmpty())
    }

    // TOGGLING IMMERSIVE MODE CHANGES ITS STATE
    @Test
    fun toggleTocImmersiveMode_changesState() {
        assertFalse(viewModel.isTocImmersiveMode)
        viewModel.toggleTocImmersiveMode()
        assertTrue(viewModel.isTocImmersiveMode)
        viewModel.toggleTocImmersiveMode()
        assertFalse(viewModel.isTocImmersiveMode)
    }

    // GET BOOK BY ID RETURNS CORRECT BOOK
    @Test
    fun getBookById_returnsCorrectBook() {
        val book = viewModel.getBookById(1)
        assertNotNull(book)
        assertEquals("Pride and Prejudice", book?.title)
        assertEquals("Jane Austen", book?.author)
    }

    // Test: Get book by invalid ID returns null
    @Test
    fun getBookById_withInvalidId_returnsNull() {
        val book = viewModel.getBookById(999)
        assertNull(book)
    }

    // DOWNLOAD BOOK UPDATES CORRECTLY
    @Test
    fun downloadBook_withValidUrl_updatesMessage() {
        viewModel.updateUrlInput("https://example.com/book.html")
        viewModel.downloadBook()
        assertTrue(viewModel.downloadMessage.isNotEmpty())
    }

    // DOWNLOADING WITH ERROR URL RETURNS AN ERROR
    @Test
    fun downloadBook_withEmptyUrl_showsError() {
        viewModel.updateUrlInput("")
        viewModel.downloadBook()
        assertEquals("Please enter a valid URL", viewModel.downloadMessage)
    }

    // CLEAR MESSAGE RESETS THE DOWNLOAD URL
    @Test
    fun clearMessage_resetsDownloadMessage() {
        viewModel.updateUrlInput("https://example.com/book.html")
        viewModel.downloadBook()
        viewModel.clearMessage()
        assertEquals("", viewModel.downloadMessage)
    }
}