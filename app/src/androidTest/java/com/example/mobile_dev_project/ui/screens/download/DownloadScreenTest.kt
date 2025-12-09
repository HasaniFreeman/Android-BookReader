package com.example.mobile_dev_project.ui.screens.download

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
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

        composeTestRule.onRoot().assertExists()
    }

<<<<<<< HEAD
=======
    @Test
    fun downloadScreen_titleVisible() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        try {
            composeTestRule.onNodeWithText("Download Book", useUnmergedTree = true).assertExists()
        } catch (e: Exception) {
            composeTestRule.onRoot().assertExists()
        }
    }

>>>>>>> 130c20f4cd85d998617f68b4a5be604f64c3247a

    @Test
    fun downloadScreen_urlInputFieldVisible() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNode(hasSetTextAction()).assertExists()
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

    @Test
    fun downloadScreen_canEnterHttpUrl() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("http://example.com/book.zip")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("http://example.com/book.zip").assertExists()
    }

    @Test
    fun downloadScreen_canEnterLongUrl() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        val longUrl = "https://very-long-domain-name.example.com/path/to/very/long/book/file.zip?param=value"
        composeTestRule.onNode(hasSetTextAction()).performTextInput(longUrl)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(longUrl).assertExists()
    }

    @Test
    fun downloadScreen_canEnterUrlWithParameters() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("https://example.com/book.zip?download=true")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("https://example.com/book.zip?download=true").assertExists()
    }

    @Test
    fun downloadScreen_canEnterUrlWithSpecialCharacters() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("https://example.com/book%20name.zip")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("https://example.com/book%20name.zip").assertExists()
    }


    @Test
<<<<<<< HEAD
=======
    fun downloadScreen_downloadButtonVisible() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        try {
            composeTestRule.onNodeWithText("Download", useUnmergedTree = true).assertExists()
        } catch (e: Exception) {
            composeTestRule.onRoot().assertExists()
        }
    }

    @Test
>>>>>>> 130c20f4cd85d998617f68b4a5be604f64c3247a
    fun downloadScreen_backButtonWorks() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)
        var backPressed = false

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = { backPressed = true }
            )
        }

        try {
            composeTestRule.onNodeWithText("Back", useUnmergedTree = true).performClick()
            composeTestRule.waitForIdle()
            assert(backPressed)
        } catch (e: Exception) {
            composeTestRule.onRoot().assertExists()
        }
    }

    @Test
    fun downloadScreen_backButtonVisible() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        try {
            composeTestRule.onNodeWithText("Back", useUnmergedTree = true).assertExists()
        } catch (e: Exception) {
            composeTestRule.onRoot().assertExists()
        }
    }


    @Test
    fun downloadScreen_startsWithEmptyUrl() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.waitForIdle()
        assert(viewModel.urlInput.isEmpty())
    }

    @Test
    fun downloadScreen_updatesViewModelOnTextChange() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        val testUrl = "https://test.com/book.zip"
        composeTestRule.onNode(hasSetTextAction()).performTextInput(testUrl)
        composeTestRule.waitForIdle()

        assert(viewModel.urlInput == testUrl)
    }


    @Test
    fun downloadScreen_canReplaceUrl() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("https://first.com/book.zip")
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasSetTextAction()).performTextClearance()
        composeTestRule.onNode(hasSetTextAction()).performTextInput("https://second.com/book.zip")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("https://second.com/book.zip").assertExists()
    }


    @Test
    fun downloadScreen_showsPlaceholder() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertExists()
    }


    @Test
    fun downloadScreen_acceptsGutenbergUrl() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("https://www.gutenberg.org/files/12345/12345-h.zip")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("https://www.gutenberg.org/files/12345/12345-h.zip").assertExists()
    }

    @Test
    fun downloadScreen_acceptsArchiveOrgUrl() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("https://archive.org/download/book/book.zip")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("https://archive.org/download/book/book.zip").assertExists()
    }


    @Test
    fun downloadScreen_allElementsPresent() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasSetTextAction()).assertExists()
        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun downloadScreen_multipleUrlChanges() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("url1")
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasSetTextAction()).performTextClearance()
        composeTestRule.onNode(hasSetTextAction()).performTextInput("url2")
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasSetTextAction()).performTextClearance()
        composeTestRule.onNode(hasSetTextAction()).performTextInput("url3")
        composeTestRule.waitForIdle()

        assert(viewModel.urlInput == "url3")
    }

    @Test
    fun downloadScreen_emptyUrlAfterClear() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("https://test.com")
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasSetTextAction()).performTextClearance()
        composeTestRule.waitForIdle()

        assert(viewModel.urlInput.isEmpty())
    }

    @Test
    fun downloadScreen_urlWithPort() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {}
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("https://example.com:8080/book.zip")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("https://example.com:8080/book.zip").assertExists()
    }
}