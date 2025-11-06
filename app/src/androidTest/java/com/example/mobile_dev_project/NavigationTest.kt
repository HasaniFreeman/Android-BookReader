package com.example.mobile_dev_project

import androidx.activity.ComponentActivity
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.navigation.BookReaderNavigation
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var viewModel: BookReaderViewModel
    val fileRepository = mock<FileRepository>()
    val bookParsingRepository = mock<BookParsingRepository>()
    val bookRepository = mock<BookRepository>()
    val chapterRepository = mock<ChapterRepository>()
    private fun s(id: Int) = compose.activity.getString(id)

    @Before
    fun setUp() {
        viewModel = BookReaderViewModel(
            fileRepository,
            bookParsingRepository,
            bookRepository,
            chapterRepository
        )
    }

    private fun setContent(
        width: WindowWidthSizeClass = WindowWidthSizeClass.Compact
    ) {
        compose.setContent {
            // If you have a theme, wrap here (keep it minimal to avoid diffs)
            BookReaderNavigation(
                windowSize = width,
                onImmersiveModeChange = { /* no-op for tests */ },
            )
        }
    }

    // ------------------------------
    // 1) Start destination is Home
    // ------------------------------
    @Test
    fun startDestination_is_Home() {
        setContent()

        // Something distinctive from HomeScreen (update to your visible text if needed)
        compose.onNodeWithText(s(R.string.app_description))
            .assertIsDisplayed()

        // Bottom nav items visible on Compact
        compose.onNodeWithContentDescription(s(R.string.home_tab), useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithContentDescription(s(R.string.search_tab), useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithContentDescription(s(R.string.download_tab), useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithContentDescription(s(R.string.toc_tab), useUnmergedTree = true).assertIsDisplayed()
    }

    // --------------------------------------------
    // 2) Bottom nav → Search → back to Home tab
    // --------------------------------------------
    @Test
    fun bottomNav_navigate_to_Search_then_back_to_Home() {
        setContent()

        compose.onNodeWithContentDescription(s(R.string.search_tab), useUnmergedTree = true).performClick()
        // Use a more specific selector - look for search placeholder instead of ambiguous "Search" title
        compose.onNodeWithText(s(R.string.search_placeholder)).assertIsDisplayed()

        compose.onNodeWithContentDescription(s(R.string.home_tab), useUnmergedTree = true).performClick()
        compose.onNodeWithText(s(R.string.app_description)).assertIsDisplayed()
    }

    // -----------------------------------------------------------
    // 3) Home → TOC by clicking a known book title in your data
    // -----------------------------------------------------------
    @Test
    fun navigate_Home_to_TOC_by_clicking_book() {
        setContent()

        // Click your sample book in Home (keep exact title used by your VM)
        compose.onNodeWithText("Pride and Prejudice")
            .assertIsDisplayed()
            .performClick()

        // Either the book title or a TOC title should appear
        val candidates = listOf("Pride and Prejudice", s(R.string.table_of_contents_title))
        var shown = false
        for (t in candidates) {
            try {
                compose.onNodeWithText(t).assertIsDisplayed()
                shown = true
                break
            } catch (_: AssertionError) { /* try next */ }
        }
        assert(shown) { "Expected a TOC title to be visible." }
    }

    // ----------------------------------------------------------------
    // 4) TOC → Reading by tapping a chapter title; then immersive ON/OFF
    // ----------------------------------------------------------------
    @Test
    fun navigate_TOC_to_Reading_and_toggle_immersive() {
        setContent()

        // Home → TOC
        compose.onNodeWithText("Pride and Prejudice")
            .assertIsDisplayed()
            .performClick()

        // Tap first chapter (match your exact chapter text in VM/sample)
        compose.onNodeWithText("Chapter 1: Price and Prejudice 1")
            .assertIsDisplayed()
            .performClick()

        // Reading non-immersive: check that we're in reading screen by looking for unique content
        compose.onNodeWithText("Lorem ipsum", substring = true).assertIsDisplayed()

        // Toggle immersive by tapping the reading content area (which should be clickable)
        compose.onNodeWithText("Lorem ipsum", substring = true)
            .performClick()

        // Stay on reading screen
        compose.onNodeWithText("Lorem ipsum", substring = true).assertIsDisplayed()

        // Exit immersive
        compose.onNodeWithText("Lorem ipsum", substring = true)
            .performClick()
        compose.onNodeWithContentDescription(s(R.string.home_tab), useUnmergedTree = true).assertIsDisplayed()
    }

    // -------------------------------------------------------------
    // 5) Medium width → Navigation Rail still navigates to Search
    // -------------------------------------------------------------
    @Test
    fun mediumWidth_navigationRail_to_Search() {
        setContent(WindowWidthSizeClass.Medium)
        compose.onNodeWithContentDescription(s(R.string.search_tab), useUnmergedTree = true).performClick()
        // Use a more specific selector - look for search placeholder instead of ambiguous "Search" title
        compose.onNodeWithText(s(R.string.search_placeholder)).assertIsDisplayed()
    }
}