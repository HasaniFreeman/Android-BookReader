package com.example.mobile_dev_project.ui.screens.reading

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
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
class ReadingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context by lazy { InstrumentationRegistry.getInstrumentation().targetContext }

    @Test
    fun readingScreen_displaysCorrectly() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Test Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Test Chapter",
            htmlFilePath = "/test.html"
        )

        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = listOf(chapter)
        )

        val ttsViewModel = TestViewModelFactory.createTtsViewModel(
            context = context,
            chapters = listOf(chapter)
        )

        composeTestRule.setContent {
            ReadingScreen(
                chapterId = 1,
                onNavigateBack = {},
                onImmersiveModeChange = {},
                vm = viewModel,
                ttsViewModel = ttsViewModel
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("readingRoot").assertExists()
    }
}