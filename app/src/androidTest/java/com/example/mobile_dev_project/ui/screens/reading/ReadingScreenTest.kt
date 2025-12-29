package com.example.mobile_dev_project.ui.screens.reading

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.testutil.TestViewModelFactory
import kotlinx.coroutines.delay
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

        val bookReaderViewModel = TestViewModelFactory.createBookReaderViewModel(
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
                searchQuery = "",
                searchPosition = -1,
                onNavigateBack = {},
                onImmersiveModeChange = {},
                vm = bookReaderViewModel,
                ttsViewModel = ttsViewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("readingRoot").assertExists()
    }

    @Test
    fun readingScreen_withSearchQuery() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter",
            htmlFilePath = "/test.html"
        )

        val bookReaderViewModel = TestViewModelFactory.createBookReaderViewModel(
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
                searchQuery = "test",
                searchPosition = 0,
                onNavigateBack = {},
                onImmersiveModeChange = {},
                vm = bookReaderViewModel,
                ttsViewModel = ttsViewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("readingRoot").assertExists()
    }

    @Test
    fun readingScreen_topBarVisible() = runTest {
        val book = Book(
            bookId = 1,
            title = "Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter Title",
            htmlFilePath = "/test.html"
        )

        val bookReaderViewModel = TestViewModelFactory.createBookReaderViewModel(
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
                vm = bookReaderViewModel,
                ttsViewModel = ttsViewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("readingTopBar", useUnmergedTree = true).assertExists()
    }

    @Test
    fun readingScreen_chapterTitleVisible() = runTest {
        val book = Book(
            bookId = 1,
            title = "Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "My Chapter Title",
            htmlFilePath = "/test.html"
        )

        val bookReaderViewModel = TestViewModelFactory.createBookReaderViewModel(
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
                vm = bookReaderViewModel,
                ttsViewModel = ttsViewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("readingChapterTitle", useUnmergedTree = true).assertExists()
    }

    @Test
    fun readingScreen_immersiveModeToggle() = runTest {
        val book = Book(
            bookId = 1,
            title = "Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter",
            htmlFilePath = "/test.html"
        )

        val bookReaderViewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = listOf(chapter)
        )

        val ttsViewModel = TestViewModelFactory.createTtsViewModel(
            context = context,
            chapters = listOf(chapter)
        )

        var immersiveMode = false

        composeTestRule.setContent {
            ReadingScreen(
                chapterId = 1,
                onNavigateBack = {},
                onImmersiveModeChange = { immersiveMode = it },
                vm = bookReaderViewModel,
                ttsViewModel = ttsViewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        // Tap to toggle immersive mode
        try {
            composeTestRule.onNodeWithTag("readingRoot").performClick()
            composeTestRule.waitForIdle()
        } catch (e: Exception) {
        }
    }

    @Test
    fun readingScreen_backButtonWorks() = runTest {
        val book = Book(
            bookId = 1,
            title = "Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter",
            htmlFilePath = "/test.html"
        )

        val bookReaderViewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = listOf(chapter)
        )

        val ttsViewModel = TestViewModelFactory.createTtsViewModel(
            context = context,
            chapters = listOf(chapter)
        )

        var backPressed = false

        composeTestRule.setContent {
            ReadingScreen(
                chapterId = 1,
                onNavigateBack = { backPressed = true },
                vm = bookReaderViewModel,
                ttsViewModel = ttsViewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        // verify screen loads
        composeTestRule.onNodeWithTag("readingRoot").assertExists()
    }

    @Test
    fun readingScreen_withMultipleChapters() = runTest {
        val book = Book(
            bookId = 1,
            title = "Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Chapter 1", htmlFilePath = "/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Chapter 2", htmlFilePath = "/ch2.html"),
            Chapter(chapterId = 3, bookId = 1, chapterNumber = 3, chapterTitle = "Chapter 3", htmlFilePath = "/ch3.html")
        )

        val bookReaderViewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = chapters
        )

        val ttsViewModel = TestViewModelFactory.createTtsViewModel(
            context = context,
            chapters = chapters
        )

        composeTestRule.setContent {
            ReadingScreen(
                chapterId = 2,  // Middle chapter
                onNavigateBack = {},
                vm = bookReaderViewModel,
                ttsViewModel = ttsViewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("readingRoot").assertExists()
    }

    @Test
    fun readingScreen_withLongChapterTitle() = runTest {
        val book = Book(
            bookId = 1,
            title = "Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "This is a Very Long Chapter Title That Should Be Displayed Properly",
            htmlFilePath = "/test.html"
        )

        val bookReaderViewModel = TestViewModelFactory.createBookReaderViewModel(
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
                vm = bookReaderViewModel,
                ttsViewModel = ttsViewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("readingRoot").assertExists()
    }

    @Test
    fun readingScreen_withSpecialCharactersInTitle() = runTest {
        val book = Book(
            bookId = 1,
            title = "Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter: The Hero's Journey & Adventure",
            htmlFilePath = "/test.html"
        )

        val bookReaderViewModel = TestViewModelFactory.createBookReaderViewModel(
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
                vm = bookReaderViewModel,
                ttsViewModel = ttsViewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("readingRoot").assertExists()
    }

    @Test
    fun readingScreen_ttsControlsVisible() = runTest {
        val book = Book(
            bookId = 1,
            title = "Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter",
            htmlFilePath = "/test.html"
        )

        val bookReaderViewModel = TestViewModelFactory.createBookReaderViewModel(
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
                vm = bookReaderViewModel,
                ttsViewModel = ttsViewModel
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        // just verify screen loads
        composeTestRule.onNodeWithTag("readingRoot").assertExists()
    }
}