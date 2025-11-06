package com.example.mobile_dev_project

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.screens.tableofcontents.TableOfContentsScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock

@RunWith(AndroidJUnit4::class)
class TableOfContentsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var onNavigateBackCalled = false
    private var onNavigateToReadingCalled = false
    private var onImmersiveModeChangeCalled = false
    private var lastChapterId = -1
    private lateinit var viewModel: BookReaderViewModel
    val fileRepository = mock<FileRepository>()
    val bookParsingRepository = mock<BookParsingRepository>()
    val bookRepository = mock<BookRepository>()
    val chapterRepository = mock<ChapterRepository>()
    @Before
    fun setUp() {
        onNavigateBackCalled = false
        onNavigateToReadingCalled = false
        onImmersiveModeChangeCalled = false
        lastChapterId = -1
        viewModel = BookReaderViewModel(
            fileRepository,
            bookParsingRepository,
            bookRepository,
            chapterRepository
        )

        composeTestRule.setContent {
            AppTheme {
                TableOfContentsScreen(
                    bookId = 1,
                    onNavigateBack = { onNavigateBackCalled = true },
                    onNavigateToReading = { chapterId ->
                        onNavigateToReadingCalled = true
                        lastChapterId = chapterId
                    },
                    tocViewModel = viewModel,
                    onImmersiveModeChange = { onImmersiveModeChangeCalled = true }
                )
            }
        }
    }

    @Test
    fun tableOfContentsScreen_backButtonIsDisplayed() {
        composeTestRule.onNodeWithContentDescription("Navigate Back")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun tableOfContentsScreen_bookTitleIsDisplayed() {
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun tableOfContentsScreen_allMainComponentsExist() {
        // Book title
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .assertExists()

        // Back button
        composeTestRule.onNodeWithContentDescription("Navigate Back")
            .assertExists()
    }

    @Test
    fun tableOfContentsScreen_backButton_triggersNavigation() {
        composeTestRule.onNodeWithContentDescription("Navigate Back")
            .performClick()

        composeTestRule.waitForIdle()
        assert(onNavigateBackCalled) { "Expected back navigation to be triggered" }
    }

    @Test
    fun tableOfContentsScreen_chaptersAreDisplayed() {
        composeTestRule.onNodeWithText("Chapter 1", substring = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun tableOfContentsScreen_chapterNumbers_areDisplayed() {
        // Chapter number badges should be visible
        composeTestRule.onNodeWithText("1")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun tableOfContentsScreen_chapterClick_triggersNavigation() {
        composeTestRule.onNodeWithText("Chapter 1", substring = true)
            .performClick()

        composeTestRule.waitForIdle()
        assert(onNavigateToReadingCalled) { "Expected chapter navigation to be triggered" }
        assert(lastChapterId > 0) { "Expected valid chapter ID" }
    }

    @Test
    fun tableOfContentsScreen_completeFlow_viewAndNavigate() {
        // Verify book title
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .assertExists()

        // Verify chapters exist
        composeTestRule.onNodeWithText("Chapter 1", substring = true)
            .assertExists()

        // Click on chapter
        composeTestRule.onNodeWithText("Chapter 1", substring = true)
            .performClick()

        // Verify navigation was triggered
        composeTestRule.waitForIdle()
        assert(onNavigateToReadingCalled) { "Expected navigation to reading screen" }
    }

    @Test
    fun tableOfContentsScreen_backNavigation_works() {
        // Verify on screen
        composeTestRule.onNodeWithText("Pride and Prejudice")
            .assertExists()

        // Click back button
        composeTestRule.onNodeWithContentDescription("Navigate Back")
            .performClick()

        // Verify callback was invoked
        composeTestRule.waitForIdle()
        assert(onNavigateBackCalled) { "Expected back navigation to be triggered" }
    }
}
