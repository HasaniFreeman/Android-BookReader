package com.example.mobile_dev_project

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.screens.download.DownloadScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock

@RunWith(AndroidJUnit4::class)
class DownloadScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var onNavigateBackCalled = false
    private lateinit var viewModel: BookReaderViewModel
    val fileRepository = mock<FileRepository>()
    val bookParsingRepository = mock<BookParsingRepository>()
    val bookRepository = mock<BookRepository>()
    val chapterRepository = mock<ChapterRepository>()

    @Before
    fun setUp() {
        onNavigateBackCalled = false
        viewModel = BookReaderViewModel(
            fileRepository,
            bookParsingRepository,
            bookRepository,
            chapterRepository
        )

        composeTestRule.setContent {
            AppTheme {
                DownloadScreen(
                    viewModel = viewModel,
                    onNavigateBack = { onNavigateBackCalled = true }
                )
            }
        }
    }

    @Test
    fun downloadScreen_headingIsDisplayed() {
        composeTestRule.onNodeWithText("Download Book")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_urlInputFieldIsDisplayed() {
        composeTestRule.onNodeWithText("Enter Book ZIP URL", substring = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_downloadButtonIsDisplayed() {
        composeTestRule.onNodeWithText("Download", substring = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadButton_isDisabled_whenUrlInputIsEmpty() {
        // Initial state: URL input is empty, button should be disabled
        viewModel.updateUrlInput("")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Download")
            .assertIsNotEnabled()
    }

    @Test
    fun downloadButton_isEnabled_whenUrlInputHasText() {
        // Enter text in URL field
        viewModel.updateUrlInput("https://example.com/book.zip")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Download")
            .assertIsEnabled()
    }

    @Test
    fun urlInputField_acceptsTextInput() {
        val testUrl = "https://www.example.com/book.zip"
        
        // Update the view model directly (simulating user input)
        viewModel.updateUrlInput(testUrl)
        
        composeTestRule.waitForIdle()
        
        // Verify the button is now enabled
        composeTestRule.onNodeWithText("Download")
            .assertIsEnabled()
    }

    @Test
    fun downloadButton_clickWhenEmpty_doesNotTriggerDownload() {
        viewModel.updateUrlInput("")
        composeTestRule.waitForIdle()

        val downloadButton = composeTestRule.onNodeWithText("Download")
        downloadButton.assertIsNotEnabled()
    }

    @Test
    fun downloadScreen_progressIndicator_showsWhenDownloading() {
        viewModel.updateUrlInput("https://example.com/book.zip")
        composeTestRule.waitForIdle()

        // Simulate download starting
        viewModel.isDownloading = true
        composeTestRule.waitForIdle()

        // Button text should change to "Downloading..."
        composeTestRule.onNodeWithText("Downloading...", substring = true)
            .assertExists()
    }

    @Test
    fun downloadScreen_statusMessageDisplays() {
        viewModel.updateUrlInput("https://example.com/book.zip")
        composeTestRule.waitForIdle()

        // Simulate message
        viewModel.downloadMessage = "Download complete!"
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Download complete!")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun backButton_clickTriggersNavigation() {
        composeTestRule.onNodeWithText("Back", substring = true)
            .performClick()

        composeTestRule.waitForIdle()
        assert(onNavigateBackCalled) { "Expected back navigation to be triggered" }
    }

    @Test
    fun downloadScreen_allMainComponentsExist() {
        composeTestRule.onNodeWithText("Download Book")
            .assertExists()

        composeTestRule.onNodeWithText("Enter Book ZIP URL", substring = true)
            .assertExists()

        composeTestRule.onNodeWithText("Download", substring = true)
            .assertExists()

        composeTestRule.onNodeWithText("Back", substring = true)
            .assertExists()
    }
}
