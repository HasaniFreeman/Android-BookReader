package com.example.mobile_dev_project.ui.screens.bookselection

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.ui.screens.bookselection.BookSelectionScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class BookSelectionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var onBookSelectedCalled = false
    private var selectedBookId = -1
    private lateinit var viewModel: BookReaderViewModel

    // Mocked repositories
    private val fileRepository = mock<FileRepository>()
    private val bookParsingRepository = mock<BookParsingRepository>()
    private val bookRepository = mock<BookRepository>()
    private val chapterRepository = mock<ChapterRepository>()

    // Sample test books
    private val testBooks = listOf(
        Book(
            bookId = 1,
            title = "Pride and Prejudice",
            author = "Jane Austen",
            coverImagePath = null,
            folderPath = "/books/pride_and_prejudice",
            sourceUrl = "https://example.com/pride",
            dateAdded = "2025-11-05 21:00:00"
        ),
        Book(
            bookId = 2,
            title = "The Great Gatsby",
            author = "F. Scott Fitzgerald",
            coverImagePath = null,
            folderPath = "/books/great_gatsby",
            sourceUrl = "https://example.com/gatsby",
            dateAdded = "2025-11-05 21:05:00"
        )
    )

    @Before
    fun setUp() {
        onBookSelectedCalled = false
        selectedBookId = -1

        // Mock repository to return Flow of test books
        whenever(bookRepository.allBooks).thenReturn(flowOf(testBooks))

        // Initialize ViewModel with mocks
        viewModel = BookReaderViewModel(
            fileRepository,
            bookParsingRepository,
            bookRepository,
            chapterRepository
        )

        // Set Compose content
        composeTestRule.setContent {
            AppTheme {
                BookSelectionScreen(
                    onBookSelected = { bookId ->
                        onBookSelectedCalled = true
                        selectedBookId = bookId
                    },
                    viewModel = viewModel
                )
            }
        }
    }

    @Test
    fun bookSelectionScreen_titleIsDisplayed() {
        composeTestRule.onNodeWithText("Select a Book")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun bookSelectionScreen_selectionInstructions() {
        composeTestRule.onNodeWithText("SELECT A BOOK TO VIEW TABLE OF CONTENTS", substring = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun bookSelectionScreen_booksAreDisplayed() {
        for (book in testBooks) {
            composeTestRule.onNodeWithText(book.title)
                .assertExists()
                .assertIsDisplayed()
        }
    }

    @Test
    fun bookCard_clickTriggersSelection() {
        val book = testBooks.first()
        composeTestRule.onNodeWithText(book.title)
            .performClick()

        composeTestRule.waitForIdle()
        assert(onBookSelectedCalled) { "Expected book selection callback to be triggered" }
        assert(selectedBookId == book.bookId) { "Expected selected book ID to match clicked book" }
    }

    @Test
    fun bookSelectionScreen_multipleBooks_allClickable() {
        val firstBook = testBooks[0]
        val secondBook = testBooks[1]

        // Click first book
        composeTestRule.onNodeWithText(firstBook.title)
            .performClick()
        composeTestRule.waitForIdle()
        assert(onBookSelectedCalled)
        assert(selectedBookId == firstBook.bookId)

        // Reset callback
        onBookSelectedCalled = false
        selectedBookId = -1

        // Click second book
        composeTestRule.onNodeWithText(secondBook.title)
            .performClick()
        composeTestRule.waitForIdle()
        assert(onBookSelectedCalled)
        assert(selectedBookId == secondBook.bookId)
    }

    @Test
    fun bookSelectionScreen_allMainComponentsExist() {
        // Title
        composeTestRule.onNodeWithText("Select a Book")
            .assertExists()
        // Instructions
        composeTestRule.onNodeWithText("SELECT A BOOK TO VIEW TABLE OF CONTENTS", substring = true)
            .assertExists()
        // Books
        for (book in testBooks) {
            composeTestRule.onNodeWithText(book.title)
                .assertExists()
        }
    }

    @Test
    fun bookCard_displaysBookInfo() {
        for (book in testBooks) {
            composeTestRule.onNodeWithText(book.title)
                .assertExists()
                .assertIsDisplayed()

            composeTestRule.onNodeWithText(book.author)
                .assertExists()
                .assertIsDisplayed()
        }
    }
}
