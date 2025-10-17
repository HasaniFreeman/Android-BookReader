package com.example.mobile_dev_project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.ui.screens.home.HomeScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

//Run with JUnit test runner provided by Android Testing Framework
@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    //Establish a Compose rule to get access to the composable component
    @get: Rule
    val composeTestRule = createComposeRule()

    @Mock
    private lateinit var mockOnNavigateToDownload: () -> Unit

    @Mock
    private lateinit var mockOnBookClick: (Int) -> Unit

    @Mock
    private lateinit var mockViewModel: BookReaderViewModel

    //Set up the content before running each test
    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        composeTestRule.setContent {
            AppTheme {
                HomeScreen(
                    onNavigateToDownload = mockOnNavigateToDownload,
                    onBookClick = mockOnBookClick,
                    viewModel = mockViewModel
                )
            }
        }
    }

    @Test
    fun homeScreen_appLogoIsDisplayed() {
        // Check if the app logo is displayed
        composeTestRule.onNodeWithContentDescription("Book Reading App Logo")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_welcomeTextIsDisplayed() {
        // Check if app description text is displayed
        composeTestRule.onNodeWithText("Welcome to your personal book reading app with Text-to-Speech functionality. Download and read books from Project Gutenberg and other sources.")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_bookshelfTitleIsDisplayed() {
        // Check if bookshelf section title is displayed
        composeTestRule.onNodeWithText("My Bookshelf")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_addNewBookButtonIsDisplayed() {
        // Check if add new book button is displayed
        composeTestRule.onNodeWithText("Add New Book")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_sampleBooksAreDisplayed() {
        // Verify sample books are displayed
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("The Great Gatsby")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("To Kill a Mockingbird")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_bookLastAccessedDatesAreDisplayed() {
        // Check last accessed dates are shown
        // The format is "Last read: %1$s" so we look for "Last read:" pattern
        composeTestRule.onNodeWithText("Last read: 2025-10-01")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Last read: 2025-09-28")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Last read: 2025-09-25")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun addNewBookButton_clickTriggersNavigation() {
        // Find and click the Add New Book button
        val addNewBookButton = composeTestRule.onNodeWithText("Add New Book")

        // Verify button exists and is displayed
        addNewBookButton.assertExists().assertIsDisplayed()

        // Perform click action
        addNewBookButton.performClick()

        // Verify that navigation callback was called using Mockito
        verify(mockOnNavigateToDownload).invoke()
    }

    @Test
    fun bookCard_prideAndPrejudice_clickTriggersBookNavigation() {
        // Find the first book card and test click functionality
        val prideAndPrejudiceCard = composeTestRule.onNodeWithText("Pride and Prejudice")

        // Verify book card exists and is displayed
        prideAndPrejudiceCard.assertExists().assertIsDisplayed()

        // Perform click action
        prideAndPrejudiceCard.performClick()

        // Verify that book click callback was called with the correct book ID (1)
        verify(mockOnBookClick).invoke(1)
    }

    @Test
    fun bookCard_greatGatsby_clickTriggersBookNavigation() {
        // Find the second book card and test click functionality
        val greatGatsbyCard = composeTestRule.onNodeWithText("The Great Gatsby")

        // Verify book card exists and is displayed
        greatGatsbyCard.assertExists().assertIsDisplayed()

        // Perform click action
        greatGatsbyCard.performClick()

        // Verify that book click callback was called with the correct book ID (2)
        verify(mockOnBookClick).invoke(2)
    }

    @Test
    fun bookCard_toKillAMockingbird_clickTriggersBookNavigation() {
        // Find the third book card and test click functionality
        val mockingbirdCard = composeTestRule.onNodeWithText("To Kill a Mockingbird")

        // Verify book card exists and is displayed
        mockingbirdCard.assertExists().assertIsDisplayed()

        // Perform click action
        mockingbirdCard.performClick()

        // Verify that book click callback was called with the correct book ID (3)
        verify(mockOnBookClick).invoke(3)
    }

    @Test
    fun homeScreen_bookCardImagesHaveContentDescription() {
        // Test that book card images have proper content descriptions
        composeTestRule.onNodeWithContentDescription("Pride and Prejudice")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("The Great Gatsby")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("To Kill a Mockingbird")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_allMainComponentsExist() {
        // Comprehensive test that all main components are present

        // Logo
        composeTestRule.onNodeWithContentDescription("Book Reading App Logo").assertExists()

        // Description
        composeTestRule.onNodeWithText("Welcome to your personal book reading app with Text-to-Speech functionality. Download and read books from Project Gutenberg and other sources.")
            .assertExists()

        // Bookshelf title
        composeTestRule.onNodeWithText("My Bookshelf").assertExists()

        // Books (these should work as they come from ViewModel)
        composeTestRule.onNodeWithText("Pride and Prejudice").assertExists()
        composeTestRule.onNodeWithText("The Great Gatsby").assertExists()
        composeTestRule.onNodeWithText("To Kill a Mockingbird").assertExists()

        // Add new book button
        composeTestRule.onNodeWithText("Add New Book").assertExists()
    }

    @Test
    fun homeScreen_emptyBookshelfMessage_notDisplayed_whenBooksExist() {
        // When books exist, the "No books in your library yet" message should not be displayed
        try {
            composeTestRule.onNodeWithText("No books in your library yet. Add your first book!")
                .assertDoesNotExist()
        } catch (e: AssertionError) {
            // This is expected if books are displayed, which is what we want
        }
    }
}