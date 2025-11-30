package com.example.mobile_dev_project

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.testutil.TestEnvironment
import com.example.mobile_dev_project.testutil.createTestEnvironment
import com.example.mobile_dev_project.ui.screens.reading.ReadingScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReadingScreenTest {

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
        chapterId: Int,
        onImmersiveModeChange: (Boolean) -> Unit = {},
        onNavigateBack: () -> Unit = {}
    ) {
        composeRule.setContent {
            AppTheme {
                ReadingScreen(
                    chapterId = chapterId,
                    onNavigateBack = onNavigateBack,
                    onImmersiveModeChange = onImmersiveModeChange,
                    vm = environment.viewModel
                )
            }
        }
    }

    @Test
    fun rendersChapterTitleAndTopBar() {
        val chapter = env.chapters.first { it.bookId == env.books.first().bookId }
        setContent(env, chapter.chapterId)
        composeRule.onNodeWithTag("readingTopBar").assertIsDisplayed()
        composeRule.onNodeWithTag("readingTopBarTitle").assertIsDisplayed()
        composeRule.onNodeWithTag("readingChapterTitle").assertIsDisplayed()
    }

    @Test
    fun immersiveModeTogglesVisibility() {
        val chapter = env.chapters.first { it.bookId == env.books.first().bookId }
        val states = mutableListOf<Boolean>()
        setContent(env, chapter.chapterId, onImmersiveModeChange = { states.add(it) })
        composeRule.onNodeWithTag("readingRoot").performClick()
        composeRule.waitForIdle()
        assertTrue(states.contains(true))
        composeRule.onNodeWithTag("readingRoot").performClick()
        composeRule.waitForIdle()
        assertTrue(states.contains(false))
        composeRule.onNodeWithTag("readingTopBar").assertIsDisplayed()
    }

    @Test
    fun horizontalSwipeChangesChapter() {
        val chapter = env.chapters.first { it.bookId == env.books.first().bookId }
        setContent(env, chapter.chapterId)
        composeRule.onNodeWithTag("readingRoot").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        assertEquals(1, env.viewModel.currentChapterIndex)
        composeRule.onNodeWithTag("readingRoot").performTouchInput { swipeRight() }
        composeRule.waitForIdle()
        assertEquals(0, env.viewModel.currentChapterIndex)
    }

    @Test
    fun lastKnownScrollPositionRestored() {
        val chapter = env.chapters.first { it.bookId == env.books.first().bookId }
        composeRule.runOnUiThread {
            env.viewModel.saveChapterScrollPosition(chapter.chapterId, 200)
        }
        setContent(env, chapter.chapterId)
        composeRule.waitForIdle()
        assertEquals(200, env.viewModel.getChapterScrollPosition(chapter.chapterId))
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
        setContent(emptyEnv, chapterId = 0)
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.no_chapters_message)).assertIsDisplayed()
    }
}
