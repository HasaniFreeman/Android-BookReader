package com.example.mobile_dev_project.ui.screens.download

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobile_dev_project.testutil.TestViewModelFactory
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DownloadScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context by lazy { InstrumentationRegistry.getInstrumentation().targetContext }

    @Test
    fun downloadScreen_displaysCorrectly() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNodeWithText("Download Book").assertIsDisplayed()
    }

    @Test
    fun downloadScreen_canEnterUrl() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("https://example.com/book.zip")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("https://example.com/book.zip").assertExists()
    }
}