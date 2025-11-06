package com.example.mobile_dev_project

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.ui.screens.bookselection.BookSelectionScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import org.mockito.kotlin.mock


@RunWith(AndroidJUnit4::class)
class BookSelectionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var onBookSelectedCalled = false
    private var selectedBookId = -1
    private lateinit var viewModel: BookReaderViewModel
    val fileRepository = mock<FileRepository>()
    val bookParsingRepository = mock<BookParsingRepository>()
    val bookRepository = mock<BookRepository>()
    val chapterRepository = mock<ChapterRepository>()

    @Before
    fun setUp() {
        onBookSelectedCalled = false
        selectedBookId = -1
        viewModel = BookReaderViewModel(
            fileRepository,
            bookParsingRepository,
            bookRepository,
            chapterRepository
        )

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
    fun bookSelectionScreen_booksAreDisplayed() {
        // Check that at least one book is displayed
        composeTestRule.onNodeWithText("Pride and Prejudice")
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
    fun bookCard_clickTriggersSelection() {
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .performClick()

        composeTestRule.waitForIdle()
        assert(onBookSelectedCalled) { "Expected book selection callback to be triggered" }
        assert(selectedBookId > 0) { "Expected valid book ID" }
    }

    @Test
    fun bookSelectionScreen_multipleBooks_allClickable() {
        // Verify Pride and Prejudice is displayed and clickable
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()
        assert(onBookSelectedCalled) { "Expected first book selection to work" }

        val firstBookId = selectedBookId

        // Reset and test another book if it exists
        onBookSelectedCalled = false
        selectedBookId = -1

        composeTestRule.onNodeWithText("The Great Gatsby")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()
        assert(onBookSelectedCalled) { "Expected second book selection to work" }
        assert(selectedBookId != firstBookId) { "Expected different book ID for second selection" }
    }

    @Test
    fun bookSelectionScreen_allMainComponentsExist() {
        // Title
        composeTestRule.onNodeWithText("Select a Book")
            .assertExists()

        // Selection instructions
        composeTestRule.onNodeWithText("SELECT A BOOK", substring = true)
            .assertExists()

        // At least one book
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .assertExists()
    }

    @Test
    fun bookCard_displaysBookInfo() {
        // Check that book cards display title and author
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .assertExists()
            .assertIsDisplayed()
    }
}
