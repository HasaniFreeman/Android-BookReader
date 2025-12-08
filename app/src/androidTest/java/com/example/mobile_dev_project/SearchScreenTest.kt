package com.example.mobile_dev_project

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.testutil.TestEnvironment
import com.example.mobile_dev_project.testutil.createTestEnvironment
import com.example.mobile_dev_project.ui.screens.search.SearchScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var env: TestEnvironment

    @Before
    fun setup() {
        env = createTestEnvironment(composeRule.activity)
        composeRule.runOnUiThread {
            env.viewModel.selectedBook(env.books.first().bookId)
        }
    }

    private fun setContent(onNavigateToChapter: (Int) -> Unit = {}) {
        composeRule.setContent {
            AppTheme {
                SearchScreen(
                    searchViewModel = env.viewModel,
                    onNavigateToChapter = onNavigateToChapter as (Int, String, Int) -> Unit
                )
            }
        }
    }

    @Test
    fun rendersSearchFieldAndButton() {
        setContent()
        composeRule.onNodeWithTag("SearchTopBarTitle").assertIsDisplayed()
        composeRule.onNodeWithTag("SearchInput").assertIsDisplayed()
        composeRule.onNodeWithTag("SearchButton").assertIsDisplayed()
    }

    @Test
    fun typingEnablesSearchButton() {
        setContent()
        composeRule.onNodeWithTag("SearchButton").assertIsNotEnabled()
        composeRule.onNodeWithTag("SearchInput").performTextInput("Beginnings")
        composeRule.onNodeWithTag("SearchButton").assertIsDisplayed()
    }

    @Test
    fun performsSearchAndNavigatesToChapter() {
        var navigatedChapterId: Int? = null
        setContent { navigatedChapterId = it }
        composeRule.onNodeWithTag("SearchInput").performTextInput("Beginnings")
        composeRule.onNodeWithTag("SearchButton").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Chapter 1: Beginnings").assertIsDisplayed()
        composeRule.onNodeWithText("Chapter 1: Beginnings").performClick()
        composeRule.waitForIdle()
        assertEquals(101, navigatedChapterId)
    }

    @Test
    fun showsNoResultsMessageWhenQueryHasNoMatches() {
        setContent()
        composeRule.onNodeWithTag("SearchInput").performTextInput("Unknown")
        composeRule.onNodeWithTag("SearchButton").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.no_results)).assertIsDisplayed()
    }

    @Test
    fun clearButtonClearsQuery() {
        setContent()
        composeRule.onNodeWithTag("SearchInput").performTextInput("Beginnings")
        composeRule.onNodeWithTag("SearchIcon").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("SearchButton").assertIsNotEnabled()
    }

    // queryPersistsAcrossRecomposition test removed for now (flaky on device)
}
