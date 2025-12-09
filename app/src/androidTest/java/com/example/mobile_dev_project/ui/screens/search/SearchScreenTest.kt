package com.example.mobile_dev_project.ui.screens.search

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.testutil.TestViewModelFactory
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context by lazy { InstrumentationRegistry.getInstrumentation().targetContext }

    @Test
    fun searchScreen_displaysCorrectly() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("TopBarTitle", useUnmergedTree = true).assertExists()
    }

    @Test
    fun searchScreen_searchFieldIsVisible() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).assertIsDisplayed()
    }

    @Test
    fun searchScreen_searchButtonIsVisible() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNodeWithTag("SearchButton").assertIsDisplayed()
    }

    @Test
    fun searchScreen_canEnterText() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("test query")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("test query").assertExists()
    }

    @Test
    fun searchScreen_clearButtonAppearsWhenTextEntered() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("test")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchIcon", useUnmergedTree = true).assertExists()
    }

    @Test
    fun searchScreen_clearButtonClearsText() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("test query")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchIcon", useUnmergedTree = true).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("test query").assertDoesNotExist()
    }

    @Test
    fun searchScreen_searchButtonDisabledWhenNoText() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNodeWithTag("SearchButton").assertIsNotEnabled()
    }

    @Test
    fun searchScreen_searchButtonEnabledWithText() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("test")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton").assertIsEnabled()
    }

    @Test
    fun searchScreen_withBooksAndChapters() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Test Chapter",
            htmlFilePath = "/test.html"
        )

        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = listOf(chapter)
        )

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("TopBarTitle", useUnmergedTree = true).assertExists()
    }

    @Test
    fun searchScreen_performsSearch() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Test Chapter",
            htmlFilePath = "/test.html"
        )

        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = listOf(chapter)
        )

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("test")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton").performClick()
        composeTestRule.waitForIdle()
    }
}