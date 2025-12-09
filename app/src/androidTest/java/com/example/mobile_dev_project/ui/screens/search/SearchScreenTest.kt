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

    // ========== BASIC DISPLAY TESTS ==========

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
    fun searchScreen_topBarDisplaysTitle() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNodeWithTag("TopBarTitle", useUnmergedTree = true).assertExists()
    }

    // ========== TEXT FIELD TESTS ==========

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
    fun searchScreen_searchFieldStartsEmpty() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.waitForIdle()
        assert(viewModel.searchQuery.isEmpty())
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
    fun searchScreen_canEnterMultipleWords() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("multiple word query")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("multiple word query").assertExists()
    }

    @Test
    fun searchScreen_canEnterSpecialCharacters() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("test & query")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("test & query").assertExists()
    }

    @Test
    fun searchScreen_canEnterLongQuery() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        val longQuery = "This is a very long search query that contains many words"
        composeTestRule.onNode(hasSetTextAction()).performTextInput(longQuery)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(longQuery).assertExists()
    }

    // ========== BUTTON TESTS ==========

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
    fun searchScreen_searchButtonEnabledWithSingleCharacter() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("a")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton").assertIsEnabled()
    }

    // ========== CLEAR BUTTON TESTS ==========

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
    fun searchScreen_clearButtonNotVisibleWhenEmpty() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchIcon", useUnmergedTree = true).assertDoesNotExist()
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
    fun searchScreen_clearButtonResetsSearchButton() {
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

        composeTestRule.onNodeWithTag("SearchIcon", useUnmergedTree = true).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton").assertIsNotEnabled()
    }

    // ========== SEARCH WITH DATA TESTS ==========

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

    @Test
    fun searchScreen_withMultipleChapters() = runTest {
        val book = Book(
            bookId = 1,
            title = "Multi Chapter Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Chapter 2", htmlFilePath = "/ch2.html"),
            Chapter(chapterId = 3, bookId = 1, chapterNumber = 3, chapterTitle = "Chapter 3", htmlFilePath = "/ch3.html")
        )

        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = chapters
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

    // ========== ICON TESTS ==========

    @Test
    fun searchScreen_searchIconVisible() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNodeWithContentDescription("Search", useUnmergedTree = true).assertExists()
    }

    // ========== TEXT REPLACEMENT TESTS ==========

    @Test
    fun searchScreen_canReplaceText() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("first")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("SearchIcon", useUnmergedTree = true).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasSetTextAction()).performTextInput("second")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("second").assertExists()
    }

    // ========== EDGE CASE TESTS ==========

    @Test
    fun searchScreen_handlesWhitespace() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("   ")
        composeTestRule.waitForIdle()

        // Whitespace-only should keep button disabled
        composeTestRule.onNodeWithTag("SearchButton").assertIsNotEnabled()
    }

    @Test
    fun searchScreen_handlesNumbers() {
        val viewModel = TestViewModelFactory.createBookReaderViewModel(context)

        composeTestRule.setContent {
            SearchScreen(
                searchViewModel = viewModel,
                onNavigateToChapter = { _, _, _ -> }
            )
        }

        composeTestRule.onNode(hasSetTextAction()).performTextInput("12345")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("12345").assertExists()
        composeTestRule.onNodeWithTag("SearchButton").assertIsEnabled()
    }
}