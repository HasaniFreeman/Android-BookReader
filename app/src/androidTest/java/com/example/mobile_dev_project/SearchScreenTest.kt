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

}