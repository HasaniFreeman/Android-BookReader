package com.example.mobile_dev_project.ui.screens.tableofcontents

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.testutil.TestViewModelFactory
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TableOfContentsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context by lazy { InstrumentationRegistry.getInstrumentation().targetContext }

    @Test
    fun tocScreen_displaysCorrectly() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Test Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapters = listOf(
            Chapter(
                chapterId = 1,
                bookId = 1,
                chapterNumber = 1,
                chapterTitle = "Chapter One",
                htmlFilePath = "/ch1.html"
            )
        )

        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = chapters
        )

        composeTestRule.setContent {
            TableOfContentsScreen(
                bookId = 1,
                onNavigateBack = {},
                onNavigateToReading = {},
                tocViewModel = viewModel,
                onImmersiveModeChange = {}
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Test Book").assertIsDisplayed()
    }

    @Test
    fun tocScreen_displaysAllChapters() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapters = listOf(
            Chapter(
                chapterId = 1,
                bookId = 1,
                chapterNumber = 1,
                chapterTitle = "Chapter One",
                htmlFilePath = "/ch1.html"
            ),
            Chapter(
                chapterId = 2,
                bookId = 1,
                chapterNumber = 2,
                chapterTitle = "Chapter Two",
                htmlFilePath = "/ch2.html"
            )
        )

        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = chapters
        )

        composeTestRule.setContent {
            TableOfContentsScreen(
                bookId = 1,
                onNavigateBack = {},
                onNavigateToReading = {},
                tocViewModel = viewModel,
                onImmersiveModeChange = {}
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Chapter One").assertIsDisplayed()
        composeTestRule.onNodeWithText("Chapter Two").assertIsDisplayed()
    }

    @Test
    fun tocScreen_clickChapterNavigatesToReading() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapters = listOf(
            Chapter(
                chapterId = 2,
                bookId = 1,
                chapterNumber = 1,
                chapterTitle = "Chapter Two",
                htmlFilePath = "/ch2.html"
            )
        )

        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = chapters
        )

        var navigatedChapterId = -1

        composeTestRule.setContent {
            TableOfContentsScreen(
                bookId = 1,
                onNavigateBack = {},
                onNavigateToReading = { navigatedChapterId = it },
                tocViewModel = viewModel,
                onImmersiveModeChange = {}
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Chapter Two").performClick()
        composeTestRule.waitForIdle()

        assert(navigatedChapterId == 2)
    }
}