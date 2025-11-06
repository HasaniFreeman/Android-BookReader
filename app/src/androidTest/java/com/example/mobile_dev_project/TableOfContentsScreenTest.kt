package com.example.mobile_dev_project

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.runner.AndroidJUnit4
import com.example.mobile_dev_project.ui.screens.tableofcontents.TableOfContentsScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

@RunWith(AndroidJUnit4::class)
class TableOfContentsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Mock
    private lateinit var mockOnNavigateBack: () -> Unit

    @Mock
    private lateinit var mockOnNavigateToReading: (Int) -> Unit

    @Mock
    private lateinit var mockOnImmersiveModeChange: (Boolean) -> Unit

    private lateinit var viewModel: BookReaderViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)

        // View model has sample data in it just use its instance here
        viewModel = BookReaderViewModel()

        composeTestRule.setContent {
            AppTheme {
                TableOfContentsScreen(
                    bookId = 1,  // Pride and Prejudice
                    onNavigateBack = mockOnNavigateBack,
                    onNavigateToReading = mockOnNavigateToReading,
                    onImmersiveModeChange = mockOnImmersiveModeChange,
                    tocViewModel = viewModel
                )
            }
        }
    }

    // Initial state
    @Test
    fun tableOfContentsScreen_backButtonIsDisplayed() {
        composeTestRule.onNodeWithContentDescription("Navigate Back")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun tableOfContentsScreen_bookTitleIsDisplayed() {
        // ViewModel has Pride and Prejudice as book ID 1
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun tableOfContentsScreen_allMainComponentsExist() {
        // Book title
        composeTestRule.onNodeWithText("Pride and Prejudice").assertExists()

        // Back button
        composeTestRule.onNodeWithContentDescription("Navigate Back").assertExists()
    }

    // Navigation tests
    @Test
    fun tableOfContentsScreen_backButton_triggersNavigation() {
        composeTestRule.onNodeWithContentDescription("Navigate Back")
            .performClick()

        verify(mockOnNavigateBack).invoke()
    }


    // Navigate Chapter Test
    @Test
    fun tableOfContentsScreen_chaptersAreDisplayed() {
        // Pride and Prejudice has 5 chapters in the ViewModel
        composeTestRule.onNodeWithText("Chapter 1: Price and Prejudice 1")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Chapter 2: Price and Prejudice 2")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun tableOfContentsScreen_chapterNumbers_areDisplayed() {
        // Chapter number badges should be visible
        composeTestRule.onNodeWithText("1")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("2")
            .assertExists()
            .assertIsDisplayed()
    }


    // Chapter navigation test
    @Test
    fun tableOfContentsScreen_chapterClick_triggersNavigation() {
        // Click on first chapter
        composeTestRule.onNodeWithText("Chapter 1: Price and Prejudice 1")
            .performClick()

        // Should navigate to chapter with ID 1
        verify(mockOnNavigateToReading).invoke(1)
    }

    @Test
    fun tableOfContentsScreen_differentChapterClick_navigatesToCorrectChapter() {
        // Click on third chapter
        composeTestRule.onNodeWithText("Chapter 3: Price and Prejudice 3")
            .performClick()

        // Should navigate to chapter with ID 3
        verify(mockOnNavigateToReading).invoke(3)
    }

    // Scrolling
    @Test
    fun tableOfContentsScreen_allChapters_canBeScrolled() {
        // Pride and Prejudice has 5 chapters
        // All should exist
        composeTestRule.onNodeWithText("Chapter 1: Price and Prejudice 1").assertExists()
        composeTestRule.onNodeWithText("Chapter 2: Price and Prejudice 2").assertExists()
        composeTestRule.onNodeWithText("Chapter 3: Price and Prejudice 3").assertExists()
        composeTestRule.onNodeWithText("Chapter 4: Price and Prejudice 4").assertExists()
        composeTestRule.onNodeWithText("Chapter 5: Price and Prejudice 5").assertExists()
    }

    // Use flow tests
    @Test
    fun tableOfContentsScreen_completeFlow_viewAndNavigate() {
        // Verify book title
        composeTestRule.onNodeWithText("Pride and Prejudice").assertExists()

        // Verify chapters
        composeTestRule.onNodeWithText("Chapter 1: Price and Prejudice 1").assertExists()

        // Verify Click on chapter
        composeTestRule.onNodeWithText("Chapter 2: Price and Prejudice 2")
            .performClick()

        // Verify navigation was triggered
        verify(mockOnNavigateToReading).invoke(2)
    }

    @Test
    fun tableOfContentsScreen_backNavigation_works() {
        // Verify on screen
        composeTestRule.onNodeWithText("Pride and Prejudice").assertExists()

        // Click back button
        composeTestRule.onNodeWithContentDescription("Navigate Back")
            .performClick()

        // Verify callback was invoked
        verify(mockOnNavigateBack).invoke()
    }
}