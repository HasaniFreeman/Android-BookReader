package com.example.mobile_dev_project

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.testutil.TestEnvironment
import com.example.mobile_dev_project.testutil.createTestEnvironment
import com.example.mobile_dev_project.ui.screens.bookselection.BookSelectionScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookSelectionScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var env: TestEnvironment

    @Before
    fun setUp() {
        env = createTestEnvironment(composeRule.activity)
    }

    private fun setContent(environment: TestEnvironment, onBookSelected: (Int) -> Unit = {}) {
        composeRule.setContent {
            AppTheme {
                BookSelectionScreen(
                    onBookSelected = onBookSelected,
                    viewModel = environment.viewModel
                )
            }
        }
    }

    @Test
    fun rendersHeaderAndInstructions() {
        setContent(env)
        composeRule.onNodeWithText("Select a Book").assertIsDisplayed()
        composeRule.onNodeWithText("SELECT A BOOK TO VIEW TABLE OF CONTENTS").assertIsDisplayed()
    }

    @Test
    fun listsAvailableBooksWithAuthors() {
        setContent(env)
        env.books.forEach { book ->
            composeRule.onNodeWithText(book.title).assertIsDisplayed()
            composeRule.onNodeWithText(book.author).assertIsDisplayed()
        }
    }

    @Test
    fun selectionCallbackReceivesBookId() {
        var selectedId: Int? = null
        setContent(env) { selectedId = it }
        composeRule.onNodeWithText(env.books.first().title).performClick()
        composeRule.waitForIdle()
        assertEquals(env.books.first().bookId, selectedId)
    }

    @Test
    fun noEmptyMessageWhenBooksExist() {
        setContent(env)
        composeRule.onAllNodesWithText(composeRule.activity.getString(R.string.no_books_message)).assertCountEquals(0)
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
    fun bookListVisibleAfterSelectingItem() {
        var selectedId: Int? = null
        setContent(env) { selectedId = it }
        val firstTitle = env.books.first().title
        composeRule.onNodeWithText(firstTitle).performClick()
        composeRule.waitForIdle()
        assertEquals(env.books.first().bookId, selectedId)
        composeRule.onNodeWithText(firstTitle).assertIsDisplayed()
    }
}
