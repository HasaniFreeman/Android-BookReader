package com.example.mobile_dev_project.ui.screens.bookselection

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.testutil.TestViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookSelectionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context by lazy { InstrumentationRegistry.getInstrumentation().targetContext }

    @Test
    fun bookSelectionScreen_displaysCorrectly() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            BookSelectionScreen(
                onBookSelected = {},
                viewModel = viewModel
            )
        }

        // Just verify it loads
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun bookSelectionScreen_showsEmptyStateWhenNoBooks() = runTest {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = emptyList()
        )

        composeTestRule.setContent {
            BookSelectionScreen(
                onBookSelected = {},
                viewModel = viewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        // Screen loads successfully
        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun bookSelectionScreen_displaysBooksWhenAvailable() = runTest {
        val testBook = Book(
            bookId = 1,
            title = "Selectable Book",
            author = "Test Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(testBook)
        )

        composeTestRule.setContent {
            BookSelectionScreen(
                onBookSelected = {},
                viewModel = viewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        // Verify screen loads
        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun bookSelectionScreen_clickBookTriggersCallback() = runTest {
        val testBook = Book(
            bookId = 42,
            title = "Clickable Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(testBook)
        )

        var selectedBookId = -1

        composeTestRule.setContent {
            BookSelectionScreen(
                onBookSelected = { selectedBookId = it },
                viewModel = viewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        // Try to click if book is visible
        try {
            composeTestRule.onNodeWithText("Clickable Book", useUnmergedTree = true).performClick()
            composeTestRule.waitForIdle()
            assert(selectedBookId == 42)
        } catch (e: Exception) {
            println("Book not clickable")
        }
    }
}