package com.example.mobile_dev_project

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.screens.home.HomeScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var onNavigateToDownloadCalled = false
    private var onBookClickCalled = false
    private var lastClickedBookId = -1
    private lateinit var viewModel: BookReaderViewModel
    val fileRepository = mock<FileRepository>()
    val bookParsingRepository = mock<BookParsingRepository>()
    val bookRepository = mock<BookRepository>()
    val chapterRepository = mock<ChapterRepository>()

    @Before
    fun setUp() {
        onNavigateToDownloadCalled = false
        onBookClickCalled = false
        lastClickedBookId = -1
        viewModel = BookReaderViewModel(
            fileRepository,
            bookParsingRepository,
            bookRepository,
            chapterRepository
        )

        composeTestRule.setContent {
            AppTheme {
                HomeScreen(
                    onNavigateToDownload = { onNavigateToDownloadCalled = true },
                    onBookClick = { bookId ->
                        onBookClickCalled = true
                        lastClickedBookId = bookId
                    },
                    viewModel = viewModel
                )
            }
        }
    }

    @Test
    fun homeScreen_appLogoIsDisplayed() {
        composeTestRule.onNodeWithTag("app_logo")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_welcomeTextIsDisplayed() {
        composeTestRule.onNodeWithText("Welcome", substring = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_bookshelfTitleIsDisplayed() {
        composeTestRule.onNodeWithText("My Bookshelf")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_addNewBookButtonIsDisplayed() {
        composeTestRule.onNodeWithTag("add_new_book_button")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_booksListIsDisplayed() {
        composeTestRule.onNodeWithTag("books_list")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_sampleBooksAreDisplayed() {
        // Check if books are displayed from the ViewModel
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun addNewBookButton_clickTriggersNavigation() {
        composeTestRule.onNodeWithTag("add_new_book_button")
            .performClick()
        
        composeTestRule.waitForIdle()
        assert(onNavigateToDownloadCalled) { "Expected navigation callback to be triggered" }
    }

    @Test
    fun bookCard_clickTriggersBookNavigation() {
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .performClick()
        
        composeTestRule.waitForIdle()
        assert(onBookClickCalled) { "Expected book click callback to be triggered" }
        assert(lastClickedBookId > 0) { "Expected valid book ID" }
    }

    @Test
    fun homeScreen_allMainComponentsExist() {
        // Logo
        composeTestRule.onNodeWithTag("app_logo")
            .assertExists()

        // Description
        composeTestRule.onNodeWithText("Welcome", substring = true)
            .assertExists()

        // Bookshelf title
        composeTestRule.onNodeWithText("My Bookshelf")
            .assertExists()

        // Books list
        composeTestRule.onNodeWithTag("books_list")
            .assertExists()

        // Add new book button
        composeTestRule.onNodeWithTag("add_new_book_button")
            .assertExists()
    }
}
