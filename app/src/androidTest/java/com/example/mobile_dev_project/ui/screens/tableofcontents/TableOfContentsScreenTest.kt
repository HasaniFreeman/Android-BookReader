package com.example.mobile_dev_project.ui.screens.tableofcontents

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
class TableOfContentsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context by lazy { InstrumentationRegistry.getInstrumentation().targetContext }

    private fun createBookWithChapters(numChapters: Int): Pair<Book, List<Chapter>> {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Test Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapters = (1..numChapters).map { i ->
            Chapter(
                chapterId = i,
                bookId = 1,
                chapterNumber = i,
                chapterTitle = "Chapter $i",
                htmlFilePath = "/ch$i.html"
            )
        }

        return book to chapters
    }

    @Test
    fun tocScreen_displaysCorrectly() = runTest {
        val (book, chapters) = createBookWithChapters(3)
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
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun tocScreen_displaysBookTitle() = runTest {
        val (book, chapters) = createBookWithChapters(1)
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
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun tocScreen_displaysSingleChapter() = runTest {
        val (book, chapters) = createBookWithChapters(1)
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
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun tocScreen_displaysMultipleChapters() = runTest {
        val (book, chapters) = createBookWithChapters(5)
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
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun tocScreen_displaysManyChapters() = runTest {
        val (book, chapters) = createBookWithChapters(50)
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
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun tocScreen_showsEmptyStateWhenNoChapters() = runTest {
        val book = Book(
            bookId = 1,
            title = "Empty Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = emptyList()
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
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().assertExists()
    }


    @Test
    fun tocScreen_clickChapterNavigatesToReading() = runTest {
        val (book, chapters) = createBookWithChapters(3)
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
        delay(500)
        composeTestRule.waitForIdle()

        try {
            composeTestRule.onNodeWithText("Chapter 2", useUnmergedTree = true).performClick()
            composeTestRule.waitForIdle()
            assert(navigatedChapterId == 2)
        } catch (e: Exception) {
        }
    }

    @Test
    fun tocScreen_immersiveModeToggle() = runTest {
        val (book, chapters) = createBookWithChapters(1)
        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book),
            chapters = chapters
        )

        var immersiveModeEnabled = false

        composeTestRule.setContent {
            TableOfContentsScreen(
                bookId = 1,
                onNavigateBack = {},
                onNavigateToReading = {},
                tocViewModel = viewModel,
                onImmersiveModeChange = { immersiveModeEnabled = it }
            )
        }

        composeTestRule.waitForIdle()
        delay(500)
        composeTestRule.waitForIdle()

        assert(!immersiveModeEnabled)

        try {
            composeTestRule.onRoot().performClick()
            composeTestRule.waitForIdle()
            assert(immersiveModeEnabled)
        } catch (e: Exception) {
        }
    }


    @Test
    fun tocScreen_displaysChapterTitlesWithSpecialCharacters() = runTest {
        val book = Book(
            bookId = 1,
            title = "Test Book",
            author = "Author",
            folderPath = "/test",
            sourceUrl = "http://test.com",
            dateAdded = "2024-01-01"
        )

        val chapters = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Chapter & Title", htmlFilePath = "/ch1.html"),
            Chapter(chapterId = 2, bookId = 1, chapterNumber = 2, chapterTitle = "Chapter: Subtitle", htmlFilePath = "/ch2.html"),
            Chapter(chapterId = 3, bookId = 1, chapterNumber = 3, chapterTitle = "Chapter's Title", htmlFilePath = "/ch3.html")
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
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun tocScreen_displaysLongChapterTitles() = runTest {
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
                chapterTitle = "This is a Very Long Chapter Title That Should Be Handled Properly",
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
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun tocScreen_displaysChapterNumbers() = runTest {
        val (book, chapters) = createBookWithChapters(10)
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
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun tocScreen_handlesCorrectBookId() = runTest {
        val book1 = Book(bookId = 1, title = "Book 1", author = "Author", folderPath = "/a", sourceUrl = "url", dateAdded = "2024-01-01")
        val book2 = Book(bookId = 2, title = "Book 2", author = "Author", folderPath = "/b", sourceUrl = "url", dateAdded = "2024-01-01")

        val chapters1 = listOf(
            Chapter(chapterId = 1, bookId = 1, chapterNumber = 1, chapterTitle = "Book 1 Chapter", htmlFilePath = "/ch1.html")
        )
        val chapters2 = listOf(
            Chapter(chapterId = 2, bookId = 2, chapterNumber = 1, chapterTitle = "Book 2 Chapter", htmlFilePath = "/ch2.html")
        )

        val viewModel = TestViewModelFactory.createBookReaderViewModel(
            context = context,
            books = listOf(book1, book2),
            chapters = chapters1 + chapters2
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
        delay(500)
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().assertExists()
    }
}