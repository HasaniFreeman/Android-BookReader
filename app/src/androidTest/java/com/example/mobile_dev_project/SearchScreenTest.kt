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
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@RunWith(AndroidJUnit4::class)
class SearchScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Mock
    private lateinit var mockOnNavigateToChapter: (Int) -> Unit

    @Mock
    private lateinit var mockViewModel: BookReaderViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)

        // Setup default mock behavior
        `when`(mockViewModel.searchQuery).thenReturn("")
        `when`(mockViewModel.searchResults).thenReturn(emptyList())
        `when`(mockViewModel.isSearching).thenReturn(false)

        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = mockViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }
    }
    // Initial ui state tests
    @Test
    fun searchScreen_topBarTitleIsDisplayed() {
        composeTestRule.onNodeWithText("Search")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_searchIconIsDisplayed() {
        composeTestRule.onNodeWithContentDescription("Search")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_searchButtonIsDisplayed() {
        composeTestRule.onNodeWithText("Search")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_initialState_searchButtonIsDisabled() {
        // When query is empty, button should be disabled
        `when`(mockViewModel.searchQuery).thenReturn("")

        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = mockViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }

        composeTestRule.onNode(
            hasText("Search") and hasClickAction()
        ).assertIsNotEnabled()
    }

    @Test
    fun searchScreen_initialState_clearButtonNotVisible() {
        `when`(mockViewModel.searchQuery).thenReturn("")

        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = mockViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Clear search")
            .assertDoesNotExist()
    }

    // Text input functionality
    @Test
    fun searchScreen_textInput_showsClearButton() {
        `when`(mockViewModel.searchQuery).thenReturn("test query")

        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = mockViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Clear search")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_textInput_enablesSearchButton() {
        `when`(mockViewModel.searchQuery).thenReturn("valid query")
        `when`(mockViewModel.isSearching).thenReturn(false)

        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = mockViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }

        composeTestRule.onNode(
            hasText("Search") and hasClickAction()
        ).assertIsEnabled()
    }

    @Test
    fun searchScreen_clearButton_clearsSearchQuery() {
        `when`(mockViewModel.searchQuery).thenReturn("test query")

        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = mockViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Clear search")
            .performClick()

        verify(mockViewModel).clearSearch()
    }

    // Search execution tests
    @Test
    fun searchScreen_searchButton_triggersSearch() {
        `when`(mockViewModel.searchQuery).thenReturn("test query")
        `when`(mockViewModel.isSearching).thenReturn(false)

        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = mockViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }

        composeTestRule.onNode(
            hasText("Search") and hasClickAction()
        ).performClick()

        verify(mockViewModel).performSearch()
    }

    @Test
    fun searchScreen_searchInProgress_showsLoadingIndicator() {
        `when`(mockViewModel.searchQuery).thenReturn("test")
        `when`(mockViewModel.isSearching).thenReturn(true)

        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = mockViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }

        composeTestRule.onNodeWithText("Searching...")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_searchInProgress_disablesSearchButton() {
        `when`(mockViewModel.searchQuery).thenReturn("test")
        `when`(mockViewModel.isSearching).thenReturn(true)

        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = mockViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }

        composeTestRule.onNode(
            hasText("Searching...") and hasClickAction()
        ).assertIsNotEnabled()
    }

    // Search results display tests
    @Test
    fun searchScreen_noResults_displaysEmptyMessage() {
        `when`(mockViewModel.searchQuery).thenReturn("nonexistent query")
        `when`(mockViewModel.searchResults).thenReturn(emptyList())
        `when`(mockViewModel.isSearching).thenReturn(false)

        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = mockViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }

        composeTestRule.onNodeWithText("No results found")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_whitespaceQuery_disablesSearchButton() {
        `when`(mockViewModel.searchQuery).thenReturn("   ")
        `when`(mockViewModel.isSearching).thenReturn(false)

        composeTestRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = mockViewModel,
                    onNavigateToChapter = mockOnNavigateToChapter
                )
            }
        }

        composeTestRule.onNode(
            hasText("Search") and hasClickAction()
        ).assertIsNotEnabled()
    }

    @Test
    fun searchScreen_allMainComponentsExist() {
        composeTestRule.onNodeWithText("Search").assertExists()
        composeTestRule.onNodeWithContentDescription("Search").assertExists()
        composeTestRule.onNode(hasText("Search") and hasClickAction()).assertExists()
    }
}