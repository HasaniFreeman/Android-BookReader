package com.example.mobile_dev_project

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.testutil.TestEnvironment
import com.example.mobile_dev_project.testutil.createTestEnvironment
import com.example.mobile_dev_project.ui.screens.tableofcontents.TableOfContentsScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TableOfContentsScreenTest {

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

    private fun setContent(
        environment: TestEnvironment,
        onNavigateBack: () -> Unit = {},
        onNavigateToReading: (Int) -> Unit = {},
        onImmersiveModeChange: (Boolean) -> Unit = {}
    ) {
        composeRule.setContent {
            AppTheme {
                TableOfContentsScreen(
                    bookId = environment.books.firstOrNull()?.bookId ?: 0,
                    onNavigateBack = onNavigateBack,
                    onNavigateToReading = onNavigateToReading,
                    onImmersiveModeChange = onImmersiveModeChange,
                    tocViewModel = environment.viewModel
                )
            }
        }
    }

    @Test
    fun rendersBookTitleAndChapters() {
        setContent(env)
        composeRule.onNodeWithText(env.books.first().title).assertIsDisplayed()
        composeRule.onNodeWithText(env.chapters.first { it.bookId == env.books.first().bookId }.chapterTitle).assertIsDisplayed()
    }

    @Test
    fun tappingChapterInvokesCallback() {
        var selectedChapter: Int? = null
        setContent(env, onNavigateToReading = { selectedChapter = it })
        val chapter = env.chapters.first { it.bookId == env.books.first().bookId }
        composeRule.onNodeWithText(chapter.chapterTitle).performClick()
        composeRule.waitForIdle()
        assertEquals(chapter.chapterId, selectedChapter)
    }

    @Test
    fun backButtonTriggersCallback() {
        var backCalled = false
        setContent(env, onNavigateBack = { backCalled = true })
        composeRule.onNodeWithContentDescription(composeRule.activity.getString(R.string.navigate_back)).performClick()
        composeRule.waitForIdle()
        assertTrue(backCalled)
    }

    @Test
    fun immersiveModeTogglesHidesTopBar() {
        val states = mutableListOf<Boolean>()
        setContent(env, onImmersiveModeChange = { states.add(it) })
        composeRule.onNodeWithContentDescription(composeRule.activity.getString(R.string.navigate_back)).assertIsDisplayed()
        composeRule.runOnUiThread { env.viewModel.toggleTocImmersiveMode() }
        composeRule.waitForIdle()
        assertTrue(states.contains(true))
        composeRule.onAllNodesWithContentDescription(composeRule.activity.getString(R.string.navigate_back)).assertCountEquals(0)
    }

    @Test
    fun immersiveModeExitRestoresTopBar() {
        val states = mutableListOf<Boolean>()
        setContent(env, onImmersiveModeChange = { states.add(it) })
        composeRule.runOnUiThread {
            env.viewModel.toggleTocImmersiveMode()
            env.viewModel.toggleTocImmersiveMode()
        }
        composeRule.waitForIdle()
        assertTrue(states.contains(false))
        composeRule.onNodeWithContentDescription(composeRule.activity.getString(R.string.navigate_back)).assertIsDisplayed()
    }

    @Test
    fun showsEmptyStateWhenNoChapters() {
        val emptyEnv = createTestEnvironment(
            context = composeRule.activity,
            booksOverride = env.books,
            chaptersOverride = emptyList()
        )
        composeRule.runOnUiThread {
            emptyEnv.viewModel.selectedBook(emptyEnv.books.first().bookId)
        }
        setContent(emptyEnv)
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.no_chapters_message)).assertIsDisplayed()
    }
}
