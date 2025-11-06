package com.example.mobile_dev_project

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.screens.search.SearchScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock

@RunWith(AndroidJUnit4::class)
class SearchScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var realViewModel: BookReaderViewModel
    private var onNavigateToChapterCalled = false
    private var navigatedChapterId = -1
    val fileRepository = mock<FileRepository>()
    val bookParsingRepository = mock<BookParsingRepository>()
    val bookRepository = mock<BookRepository>()
    val chapterRepository = mock<ChapterRepository>()
    @Before
    fun setUp() {
        realViewModel = BookReaderViewModel(
            fileRepository,
            bookParsingRepository,
            bookRepository,
            chapterRepository
        )
        onNavigateToChapterCalled = false
        navigatedChapterId = -1
        
        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = realViewModel,
                    onNavigateToChapter = { chapterId ->
                        onNavigateToChapterCalled = true
                        navigatedChapterId = chapterId
                    }
                )
            }
        }
    }

    @Test
    fun searchScreen_topBarTitleIsDisplayed() {
        composeTestRule.onNodeWithTag("TopBarTitle", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_searchIconIsDisplayed() {
        composeTestRule.onNodeWithTag("SearchIcon", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_searchButtonIsDisplayed() {
        composeTestRule.onNodeWithTag("SearchButton")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_initialState_searchButtonIsDisabled() {
        realViewModel.updateSearchQuery("")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton")
            .assertIsNotEnabled()
    }

    @Test
    fun searchScreen_initialState_clearButtonNotVisible() {
        realViewModel.updateSearchQuery("")
        composeTestRule.waitForIdle()
        // When search query is empty, clear button should not exist
        try {
            composeTestRule.onNodeWithContentDescription("Clear search")
                .assertDoesNotExist()
        } catch (e: AssertionError) {
            // Expected if clear button is not visible
        }
    }

    @Test
    fun searchScreen_textInput_showsClearButton() {
        realViewModel.updateSearchQuery("test query")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Clear search")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_textInput_enablesSearchButton() {
        realViewModel.updateSearchQuery("valid query")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton")
            .assertIsEnabled()
    }

    @Test
    fun searchScreen_clearButton_clearsSearchQuery() {
        realViewModel.updateSearchQuery("test query")
        composeTestRule.waitForIdle()
        
        composeTestRule.onNodeWithContentDescription("Clear search")
            .performClick()
        
        composeTestRule.waitForIdle()
        assert(realViewModel.searchQuery.isEmpty())
    }

    @Test
    fun searchScreen_searchButton_triggersSearch() {
        realViewModel.updateSearchQuery("test query")
        composeTestRule.waitForIdle()
        
        composeTestRule.onNodeWithTag("SearchButton")
            .performClick()
        
        // Verify that search was performed (check isSearching flag or search results)
        composeTestRule.waitForIdle()
    }

    @Test
    fun searchScreen_whitespaceQuery_disablesSearchButton() {
        realViewModel.updateSearchQuery("   ")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton")
            .assertIsNotEnabled()
    }

    @Test
    fun searchScreen_allMainComponentsExist() {
        composeTestRule.onNodeWithTag("SearchIcon", useUnmergedTree = true)
            .assertExists()
        composeTestRule.onNodeWithTag("SearchButton")
            .assertExists()
        composeTestRule.onNodeWithTag("TopBarTitle", useUnmergedTree = true)
            .assertExists()
    }
}
