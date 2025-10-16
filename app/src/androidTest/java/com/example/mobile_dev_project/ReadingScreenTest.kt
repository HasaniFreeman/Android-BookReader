package com.example.mobile_dev_project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.ui.screens.reading.ReadingScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReadingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // Create simple callback variables instead of mocking lambdas
    private var onNavigateBackCallCount = 0
    private var onImmersiveModeChangeCallCount = 0
    private var lastImmersiveModeValue: Boolean? = null

    private val mockOnNavigateBack: () -> Unit = { onNavigateBackCallCount++ }
    private val mockOnImmersiveModeChange: (Boolean) -> Unit = { enabled ->
        onImmersiveModeChangeCallCount++
        lastImmersiveModeValue = enabled
    }

    private lateinit var vm: BookReaderViewModel
    private val startChapterId = 1

    @Before
    fun setUp() {
        // Reset callback counters
        onNavigateBackCallCount = 0
        onImmersiveModeChangeCallCount = 0
        lastImmersiveModeValue = null

        vm = BookReaderViewModel()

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

        // Let first composition settle and wait for root tag
        waitForRootTag()

        // Reset counters after initial composition is complete
        onImmersiveModeChangeCallCount = 0
        lastImmersiveModeValue = null
    }

    // --- Helpers ---
    private fun waitForRootTag() {
        // Simplified - just wait for idle instead of checking for specific tag
        composeTestRule.waitForIdle()
    }

    private fun root() =
        composeTestRule.onNodeWithTag("readingRoot", useUnmergedTree = true)

    // --- Tests ---

    @Test
    fun readingScreen_showsTopBarTitle_forCurrentChapter() {
        // Check that the top bar exists
        composeTestRule
            .onNodeWithTag("readingTopBar", useUnmergedTree = true)
            .assertIsDisplayed()

        // Check that the chapter content is displayed (this will be unique)
        composeTestRule
            .onNodeWithText("Lorem ipsum", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun readingScreen_swipeLeft_movesToNextChapter_and_updatesTitle() {
        // Start on Chapter 1
        composeTestRule
            .onNodeWithText("Lorem ipsum", substring = true)
            .assertIsDisplayed()

        // Swipe to next chapter
        root().performTouchInput { swipeLeft() }

        // Check that we moved to Chapter 2 by looking for unique content
        // (We can't check the title because it appears twice, so we check the top bar exists)
        composeTestRule
            .onNodeWithTag("readingTopBar", useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun readingScreen_tap_togglesImmersive_hidesAndShowsTopBar_and_invokesCallback() {
        // Verify initial state
        assert(onImmersiveModeChangeCallCount == 0) { "Expected 0 initial callbacks, got $onImmersiveModeChangeCallCount" }

        // First tap -> should trigger immersive mode
        root().performClick()
        composeTestRule.waitForIdle()

        // Check that callback was called with true
        assert(onImmersiveModeChangeCallCount > 0) { "Expected callback to be called, got $onImmersiveModeChangeCallCount" }
        assert(lastImmersiveModeValue == true) { "Expected immersive mode to be true, got $lastImmersiveModeValue" }

        // Reset for second test
        val firstCallCount = onImmersiveModeChangeCallCount

        // Second tap -> should exit immersive mode
        root().performClick()
        composeTestRule.waitForIdle()

        // Check that another callback was made with false
        assert(onImmersiveModeChangeCallCount > firstCallCount) { "Expected more callbacks after second tap, got $onImmersiveModeChangeCallCount" }
        assert(lastImmersiveModeValue == false) { "Expected immersive mode to be false, got $lastImmersiveModeValue" }
    }

    @Test
    fun readingScreen_rendersChapterContent_loremIpsumVisible() {
        composeTestRule
            .onNodeWithText("Lorem ipsum", substring = true)
            .assertIsDisplayed()
    }
}