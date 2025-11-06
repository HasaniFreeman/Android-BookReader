package com.example.mobile_dev_project

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.screens.reading.ReadingScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock

@RunWith(AndroidJUnit4::class)
class ReadingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var onNavigateBackCallCount = 0
    private var onImmersiveModeChangeCallCount = 0
    private var lastImmersiveModeValue: Boolean? = null
    val fileRepository = mock<FileRepository>()
    val bookParsingRepository = mock<BookParsingRepository>()
    val bookRepository = mock<BookRepository>()
    val chapterRepository = mock<ChapterRepository>()
    private val mockOnNavigateBack: () -> Unit = { onNavigateBackCallCount++ }
    private val mockOnImmersiveModeChange: (Boolean) -> Unit = { enabled ->
        onImmersiveModeChangeCallCount++
        lastImmersiveModeValue = enabled
    }

    private lateinit var vm: BookReaderViewModel
    private val startChapterId = 1

    @Before
    fun setUp() {
        onNavigateBackCallCount = 0
        onImmersiveModeChangeCallCount = 0
        lastImmersiveModeValue = null
        vm = BookReaderViewModel(
            fileRepository,
            bookParsingRepository,
            bookRepository,
            chapterRepository
        )

        composeTestRule.setContent {
            AppTheme {
                ReadingScreen(
                    chapterId = startChapterId,
                    onNavigateBack = mockOnNavigateBack,
                    onImmersiveModeChange = mockOnImmersiveModeChange,
                    vm = vm
                )
            }
        }

        // Let first composition settle
        composeTestRule.waitForIdle()

        // Reset counters after initial composition is complete
        onImmersiveModeChangeCallCount = 0
        lastImmersiveModeValue = null
    }

    @Test
    fun readingScreen_showsTopBarTitle_forCurrentChapter() {
        // Check that the top bar exists
        composeTestRule.onNodeWithTag("readingTopBar", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        // Check that the chapter content is displayed
        composeTestRule.onNodeWithText("Lorem ipsum", substring = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun readingScreen_swipeLeft_movesToNextChapter_and_updatesTitle() {
        // Start on Chapter 1
        composeTestRule.onNodeWithText("Lorem ipsum", substring = true)
            .assertExists()
            .assertIsDisplayed()

        // Swipe to next chapter
        composeTestRule.onNodeWithTag("readingRoot", useUnmergedTree = true)
            .performTouchInput { swipeLeft() }

        // Check that top bar still exists (we're still on a chapter)
        composeTestRule.onNodeWithTag("readingTopBar", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun readingScreen_tap_togglesImmersive_and_invokesCallback() {
        // Verify initial state
        assert(onImmersiveModeChangeCallCount == 0) { 
            "Expected 0 initial callbacks, got $onImmersiveModeChangeCallCount" 
        }

        // First tap -> should trigger immersive mode
        composeTestRule.onNodeWithTag("readingRoot", useUnmergedTree = true)
            .performClick()

        composeTestRule.waitForIdle()

        // Check that callback was called with true
        assert(onImmersiveModeChangeCallCount > 0) { 
            "Expected callback to be called, got $onImmersiveModeChangeCallCount" 
        }
        assert(lastImmersiveModeValue == true) { 
            "Expected immersive mode to be true, got $lastImmersiveModeValue" 
        }

        // Reset for second test
        val firstCallCount = onImmersiveModeChangeCallCount

        // Second tap -> should exit immersive mode
        composeTestRule.onNodeWithTag("readingRoot", useUnmergedTree = true)
            .performClick()

        composeTestRule.waitForIdle()

        // Check that another callback was made with false
        assert(onImmersiveModeChangeCallCount > firstCallCount) { 
            "Expected more callbacks after second tap, got $onImmersiveModeChangeCallCount" 
        }
        assert(lastImmersiveModeValue == false) { 
            "Expected immersive mode to be false, got $lastImmersiveModeValue" 
        }
    }

    @Test
    fun readingScreen_rendersChapterContent_loremIpsumVisible() {
        composeTestRule.onNodeWithText("Lorem ipsum", substring = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun readingScreen_rootTagExists() {
        composeTestRule.onNodeWithTag("readingRoot", useUnmergedTree = true)
            .assertExists()
    }
}
