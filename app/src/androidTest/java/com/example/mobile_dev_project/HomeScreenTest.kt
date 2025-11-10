package com.example.mobile_dev_project

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.testutil.TestEnvironment
import com.example.mobile_dev_project.testutil.createTestEnvironment
import com.example.mobile_dev_project.ui.screens.home.HomeScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var env: TestEnvironment

    @Before
    fun setup() {
        env = createTestEnvironment(composeRule.activity)
    }

    private fun setContent(environment: TestEnvironment, onNavigateToDownload: () -> Unit = {}, onBookClick: (Int) -> Unit = {}) {
        composeRule.setContent {
            AppTheme {
                HomeScreen(
                    onNavigateToDownload = onNavigateToDownload,
                    onBookClick = onBookClick,
                    viewModel = environment.viewModel
                )
            }
        }
    }

    @Test
    fun rendersCoreUiElements() {
        setContent(env)
        composeRule.onNodeWithTag("app_logo").assertIsDisplayed()
        composeRule.onNodeWithText("My Bookshelf").assertIsDisplayed()
        composeRule.onNodeWithTag("add_new_book_button").assertIsDisplayed()
    }

    @Test
    fun displaysBookDetailsForEachItem() {
        setContent(env)
        env.books.forEach { book ->
            composeRule.onNodeWithText(book.title).assertIsDisplayed()
            book.dateLastAccessed?.let { date ->
                composeRule.onNodeWithText("Last read: $date").assertIsDisplayed()
            }
        }
    }

    @Test
    fun navigateCallbacksAreInvoked() {
        var downloadClicked = false
        var selectedBookId: Int? = null
        setContent(env,
            onNavigateToDownload = { downloadClicked = true },
            onBookClick = { selectedBookId = it }
        )

        composeRule.onNodeWithTag("add_new_book_button").performClick()
        composeRule.waitForIdle()
        assertTrue(downloadClicked)

        composeRule.onNodeWithText(env.books.first().title).performClick()
        composeRule.waitForIdle()
        assertEquals(env.books.first().bookId, selectedBookId)
    }

    @Test
    fun showsEmptyStateWhenNoBooks() {
        val emptyEnv = createTestEnvironment(
            context = composeRule.activity,
            booksOverride = emptyList(),
            chaptersOverride = emptyList()
        )
        setContent(emptyEnv)
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.no_books_message)).assertIsDisplayed()
    }

    @Test
    fun bookListVisibleAfterSelectingBook() {
        var selectedId: Int? = null
        setContent(env) { selectedId = it }
        val title = env.books.first().title
        composeRule.onNodeWithText(title).performClick()
        composeRule.waitForIdle()
        assertEquals(env.books.first().bookId, selectedId)
        composeRule.onNodeWithText(title).assertIsDisplayed()
    }

    @Test
    fun addButtonDisabledWhileDownloading() {
        composeRule.runOnUiThread { env.viewModel.isDownloading = true }
        setContent(env)
        composeRule.onNodeWithTag("add_new_book_button").assertIsNotEnabled()
        composeRule.runOnUiThread { env.viewModel.isDownloading = false }
    }
}
