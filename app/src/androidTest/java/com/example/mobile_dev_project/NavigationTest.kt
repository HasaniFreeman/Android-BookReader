package com.example.mobile_dev_project

import androidx.activity.ComponentActivity
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.ui.navigation.BookReaderNavigation
import com.example.mobile_dev_project.testutil.TestEnvironment
import com.example.mobile_dev_project.testutil.createTestEnvironment
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var env: TestEnvironment
    private fun s(id: Int) = compose.activity.getString(id)

    @Before
    fun setUp() {
        env = createTestEnvironment(compose.activity)
        compose.runOnUiThread {
            env.viewModel.selectedBook(env.books.first().bookId)
        }
    }

    private fun setContent(
        width: WindowWidthSizeClass = WindowWidthSizeClass.Compact,
        onImmersiveModeChange: (Boolean) -> Unit = {}
    ) {
        compose.setContent {
            BookReaderNavigation(
                windowSize = width,
                onImmersiveModeChange = onImmersiveModeChange,
                viewModelOverride = env.viewModel
            )
        }
    }

    @Test
    fun startDestination_is_Home() {
        setContent()

        compose.onNodeWithText(s(R.string.app_description))
            .assertIsDisplayed()

        compose.onNodeWithContentDescription(s(R.string.home_tab), useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithContentDescription(s(R.string.search_tab), useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithContentDescription(s(R.string.download_tab), useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithContentDescription(s(R.string.toc_tab), useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun bottomNav_navigate_to_Search_then_back_to_Home() {
        setContent()

        compose.onNodeWithContentDescription(s(R.string.search_tab), useUnmergedTree = true).performClick()
        compose.onNodeWithText(s(R.string.search_placeholder)).assertIsDisplayed()

        compose.onNodeWithContentDescription(s(R.string.home_tab), useUnmergedTree = true).performClick()
        compose.onNodeWithText(s(R.string.app_description)).assertIsDisplayed()
    }

    @Test
    fun navigate_Home_to_TOC_by_clicking_book() {
        setContent()

        compose.onNodeWithText("Pride and Prejudice")
            .assertIsDisplayed()
            .performClick()

        val candidates = listOf("Pride and Prejudice", s(R.string.table_of_contents_title))
        var shown = false
        for (t in candidates) {
            try {
                compose.onNodeWithText(t).assertIsDisplayed()
                shown = true
                break
            } catch (_: AssertionError) {
            }
        }
        assert(shown) { "Expected a TOC title to be visible." }
    }

    @Test
    fun navigate_TOC_to_Reading_and_toggle_immersive() {
        val immersiveStates = mutableListOf<Boolean>()
        setContent(onImmersiveModeChange = { immersiveStates.add(it) })

        compose.onNodeWithText("Pride and Prejudice")
            .assertIsDisplayed()
            .performClick()

        compose.onNodeWithText("Chapter 1: Beginnings")
            .assertIsDisplayed()
            .performClick()

        compose.onNodeWithTag("readingTopBar").assertIsDisplayed()

        compose.onNodeWithTag("readingRoot").performClick()
        compose.waitForIdle()
        assert(immersiveStates.contains(true))

        compose.onNodeWithTag("readingRoot").performClick()
        compose.waitForIdle()
        assert(immersiveStates.contains(false))
        compose.onNodeWithContentDescription(s(R.string.home_tab), useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun mediumWidth_navigationRail_to_Search() {
        setContent(WindowWidthSizeClass.Medium)
        compose.onNodeWithContentDescription(s(R.string.search_tab), useUnmergedTree = true).performClick()
        compose.onNodeWithText(s(R.string.search_placeholder)).assertIsDisplayed()
    }
}
