package com.example.mobile_dev_project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.ui.screens.download.DownloadScreen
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
class DownloadScreenTest {

    //Establish a Compose rule to get access to the composable component
    @get: Rule
    val composeTestRule = createComposeRule()

    @Mock
    private lateinit var mockOnNavigateBack: () -> Unit

    private lateinit var viewModel: BookReaderViewModel

    //Set up the content before running each test
    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        viewModel = BookReaderViewModel()

        composeTestRule.setContent {
            AppTheme {
                DownloadScreen(
                    onNavigateBack = mockOnNavigateBack,
                    downloadViewModel = viewModel
                )
            }
        }
    }

    @Test
    fun downloadScreen_backButtonIsDisplayed() {
        // Check if back navigation icon is displayed
        composeTestRule.onNodeWithContentDescription("Navigate Back")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_instructionsTextIsDisplayed() {
        // Check if instructions text is displayed
        composeTestRule.onNodeWithText("Enter the URL of an HTML-formatted book to download it to your library:")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_urlInputFieldIsDisplayed() {
        // Check if URL input field is displayed using test tag
        composeTestRule.onNodeWithTag("url_input_field")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_urlInputLabelIsDisplayed() {
        // Check if URL input label is displayed
        composeTestRule.onNodeWithText("Book URL")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_downloadButtonIsDisplayed() {
        // Check if download button is displayed using test tag
        composeTestRule.onNodeWithTag("download_button")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadScreen_helpTextIsDisplayed() {
        // Check if help text is displayed
        composeTestRule.onNodeWithText("Supported formats: HTML books from Project Gutenberg and similar sources")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun downloadButton_isDisabled_whenUrlInputIsEmpty() {
        // Initially, the URL input should be empty and button should be disabled
        val downloadButton = composeTestRule.onNodeWithTag("download_button")

        // Verify button exists but is disabled
        downloadButton.assertExists()
            .assertIsDisplayed()
            .assertIsNotEnabled()
    }

    @Test
    fun downloadButton_isEnabled_whenUrlInputHasText() {
        // Enter text in the URL field using test tag
        val urlInputField = composeTestRule.onNodeWithTag("url_input_field")
        urlInputField.performTextInput("https://example.com/book.epub")

        // Now the download button should be enabled
        val downloadButton = composeTestRule.onNodeWithTag("download_button")
        downloadButton.assertExists()
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun urlInputField_acceptsTextInput() {
        val testUrl = "https://www.gutenberg.org/files/1342/1342-0.txt"

        // Find the URL input field using test tag and enter text
        val urlInputField = composeTestRule.onNodeWithTag("url_input_field")
        urlInputField.assertExists()
            .assertIsDisplayed()

        // Perform text input
        urlInputField.performTextInput(testUrl)
    }

    @Test
    fun downloadButton_clickTriggers_downloadMessage() {
        // Enter a URL to enable the button using test tag
        val urlInputField = composeTestRule.onNodeWithTag("url_input_field")
        urlInputField.performTextInput("https://example.com/book.pdf")

        // Click the download button using test tag
        val downloadButton = composeTestRule.onNodeWithTag("download_button")
        downloadButton.performClick()

        // Verify download message appears
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Download functionality will be implemented in future milestones")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun backButton_clickTriggersNavigation() {
        // Find the back navigation button
        val backButton = composeTestRule.onNodeWithContentDescription("Navigate Back")

        // Verify button exists and is displayed
        backButton.assertExists()
            .assertIsDisplayed()

        // Perform click action
        backButton.performClick()

        // Verify that navigation callback was called using Mockito
        verify(mockOnNavigateBack).invoke()
    }

    @Test
    fun downloadScreen_handlesLongUrls() {
        // Test with a very long URL to ensure the input field handles it properly
        val longUrl = "https://www.example-very-long-domain-name.com/path/to/very/long/book/file/with/extended/name/book-with-very-long-title.epub"

        val urlInputField = composeTestRule.onNodeWithTag("url_input_field")
        urlInputField.performTextInput(longUrl)

        // Button should be enabled with long URL
        val downloadButton = composeTestRule.onNodeWithTag("download_button")
        downloadButton.assertIsEnabled()
    }

}
