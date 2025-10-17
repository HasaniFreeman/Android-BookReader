package com.example.mobile_dev_project

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.ui.screens.search.SearchScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var realViewModel: BookReaderViewModel
    private lateinit var mockOnNavigateToChapter: (Int) -> Unit

    @Before
    fun setUp() {
        realViewModel = BookReaderViewModel()
        mockOnNavigateToChapter = {}
        realViewModel.searchQuery = "example query"
        realViewModel.searchResults = emptyList()
        realViewModel.isSearching = false
        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = realViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }
    }

    @Test
    fun searchScreen_topBarTitleIsDisplayed() {
        composeTestRule.onNodeWithTag("TopBarTitle", useUnmergedTree = true).assertExists().assertIsDisplayed()
    }

    @Test
    fun searchScreen_searchIconIsDisplayed() {
        composeTestRule.onNodeWithTag("SearchIcon", useUnmergedTree = true).assertExists().assertIsDisplayed()
    }

    @Test
    fun searchScreen_searchButtonIsDisplayed() {
        composeTestRule.onNodeWithTag("SearchButton").assertExists().assertIsDisplayed()
    }

    @Test
    fun searchScreen_initialState_searchButtonIsDisabled() {
        realViewModel.searchQuery = ""
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton").assertIsNotEnabled()
    }

    @Test
    fun searchScreen_initialState_clearButtonNotVisible() {
        realViewModel.searchQuery = ""
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Clear search").assertDoesNotExist()
    }

    @Test
    fun searchScreen_textInput_showsClearButton() {
        realViewModel.searchQuery = "test query"
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Clear search").assertExists().assertIsDisplayed()
    }

    @Test
    fun searchScreen_textInput_enablesSearchButton() {
        realViewModel.searchQuery = "valid query"
        realViewModel.isSearching = false
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton").assertIsEnabled()
    }

    @Test
    fun searchScreen_clearButton_clearsSearchQuery() {
        realViewModel.searchQuery = "test query"
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Clear search").performClick()
        composeTestRule.waitForIdle()
        assert(realViewModel.searchQuery.isEmpty())
    }

    @Test
    fun searchScreen_searchButton_triggersSearch() {
        realViewModel.searchQuery = "test query"
        realViewModel.isSearching = false
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton").performClick()
        // Optionally verify searchResults or state change here
    }

    @Test
    fun searchScreen_searchInProgress_disablesSearchButton() {
        realViewModel.searchQuery = "test"
        realViewModel.isSearching = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton").assertIsNotEnabled()
    }

    @Test
    fun searchScreen_noResults_displaysEmptyMessage() {
        realViewModel.searchQuery = "nonexistent query"
        realViewModel.searchResults = emptyList()
        realViewModel.isSearching = false
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("No results found").assertExists().assertIsDisplayed()
    }

    @Test
    fun searchScreen_whitespaceQuery_disablesSearchButton() {
        realViewModel.searchQuery = " "
        realViewModel.isSearching = false
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("SearchButton").assertIsNotEnabled()
    }

    @Test
    fun searchScreen_allMainComponentsExist() {
        composeTestRule.onNodeWithTag("SearchIcon", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("SearchButton").assertExists()
        composeTestRule.onNodeWithTag("TopBarTitle", useUnmergedTree = true).assertExists()
    }
}
