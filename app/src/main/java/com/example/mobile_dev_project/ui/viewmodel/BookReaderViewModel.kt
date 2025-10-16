package com.example.mobile_dev_project.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mobile_dev_project.R

// Data class for books
data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val coverImageRes: Int,
    val lastAccessedDate: String
)

// Data class for Chapter in Table of Contents
data class Chapter(
    val id: Int,
    val bookId: Int,
    val chapterNumber: Int,
    val title: String,
    // For now the content will be empty TO BO BE IMPLEMENTED IN FUTURE MILESTONES
    val content: String = ""
)

// Data class for search results
data class SearchResult(
    val chapterId: Int,
    val chapterTitle: String,
    val snippet: String,
    val position: Int
)

class BookReaderViewModel : ViewModel() {
    // For Home Screen (books list)
    var bookList by mutableStateOf<List<Book>>(emptyList())
        private set

    // For Download Screen (url input & message)
    var urlInput by mutableStateOf("")
        private set

    var isDownloading by mutableStateOf(false)
        private set

    var downloadMessage by mutableStateOf("")
        private set

    // Chapters List for Table of Contents Screen
    private var chaptersList by mutableStateOf<List<Chapter>>(emptyList())

    // Currently selected book
    var selectedBookId by mutableStateOf<Int?>(null)

    // Search query and results for search screen
    var searchQuery by mutableStateOf("")

    var searchResults by mutableStateOf<List<SearchResult>>(emptyList())

    var isSearching by mutableStateOf(false)

    // Immersive mode state for TOC screen
    var isTocImmersiveMode by mutableStateOf(false)


    // Reading Screen support
    // These fields are NEW and were not in the original file.

    // Immersive mode state for Reading screen (NEW)
    var isReadingImmersiveMode by mutableStateOf(false)

    // Track which chapter is currently open in Reading screen (NEW)
    var currentChapterIndex by mutableStateOf(0)

    init {
        // Load sample books for milestone 1
        bookList = listOf(
            Book(1, "Pride and Prejudice", "Jane Austen", R.drawable.default_book, "2025-10-01"),
            Book(
                2,
                "The Great Gatsby",
                "F. Scott Fitzgerald",
                R.drawable.default_book,
                "2025-09-28"
            ),
            Book(3, "To Kill a Mockingbird", "Harper Lee", R.drawable.default_book, "2025-09-25")
        )


        // Generate placeholder (Lorem Ipsum) content for Reading view.
        // This function simply creates repeated lines of sample text so that
        // vertical scrolling can be demonstrated in Milestone 1.
        // Source (Kotlin List generation): https://kotlinlang.org/api/latest/jvm/stdlib/kotlin.collections/-list/#kotlin.collections.List(kotlin.Int,kotlin.Function1)
        // Source (joinToString):            https://kotlinlang.org/api/latest/jvm/stdlib/kotlin.text/join-to-string.html
        // Example reference (lorem idea):    https://www.baeldung.com/kotlin/generate-random-strings#lorem-ipsum-sample

        fun lipsum(n: Int) = List(n) {
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " +
                    "Praesent volutpat, sapien in interdum sagittis, justo quam feugiat risus, " +
                    "ac feugiat augue erat id augue. Suspendisse potenti.\n"
        }.joinToString("\n")

        // Sample Chapters for milestone 1

        chaptersList = listOf(
            // Pride and Prejudice chapters
            Chapter(1, 1, 1, "Chapter 1: Price and Prejudice 1", content = lipsum(20)),
            Chapter(2, 1, 2, "Chapter 2: Price and Prejudice 2", content = lipsum(18)),
            Chapter(3, 1, 3, "Chapter 3: Price and Prejudice 3", content = lipsum(24)),
            Chapter(4, 1, 4, "Chapter 4: Price and Prejudice 4", content = lipsum(16)),
            Chapter(5, 1, 5, "Chapter 5: Price and Prejudice 5", content = lipsum(22)),

            // The Great Gatsby chapters
            Chapter(6, 2, 1, "Chapter 1: Gatsby 1", content = lipsum(20)),
            Chapter(7, 2, 2, "Chapter 2: Gatsby 2", content = lipsum(18)),
            Chapter(8, 2, 3, "Chapter 3: Gatsby 3", content = lipsum(24)),
            Chapter(9, 2, 4, "Chapter 4: Gatsby 4", content = lipsum(16)),

            // To Kill a Mockingbird chapters
            Chapter(10, 3, 1, "Chapter 1: Bird 1", content = lipsum(20)),
            Chapter(11, 3, 2, "Chapter 2: Bird 2", content = lipsum(18)),
            Chapter(12, 3, 3, "Chapter 3: Bird 3", content = lipsum(24))
        )
    }

    fun updateUrlInput(newUrl: String) {
        urlInput = newUrl
    }

    fun downloadBook() {
        if (urlInput.isNotBlank()) {
            isDownloading = true
            downloadMessage = "Download functionality will be implemented in future milestones"
            isDownloading = false
        } else {
            downloadMessage = "Please enter a valid URL"
        }
    }

    fun clearMessage() {
        downloadMessage = ""
    }

    // Useful methods for Table of Contents
    fun getChaptersForBook(bookId: Int): List<Chapter> {
        return chaptersList.filter { it.bookId == bookId }
    }

    fun selectedBook(bookId: Int) {
        selectedBookId = bookId
    }

    fun toggleTocImmersiveMode() {
        isTocImmersiveMode = !isTocImmersiveMode
    }

    fun updateTocImmersiveMode(enabled: Boolean) {
        isTocImmersiveMode = enabled
    }


    // These functions for book reader
    // They are used by ReadingScreen for paging, content, and immersive mode.


    fun toggleReadingImmersiveMode() {
        isReadingImmersiveMode = !isReadingImmersiveMode
    }

    fun updateReadingImmersiveMode(enabled: Boolean) {
        isReadingImmersiveMode = enabled
    }

    fun updateCurrentChapterIndex(index: Int) {
        currentChapterIndex = index
    }

    fun getChapterById(chapterId: Int): Chapter? {
        return chaptersList.find { it.id == chapterId }
    }

    fun getChapterIndexInBook(bookId: Int, chapterId: Int): Int {
        return getChaptersForBook(bookId).indexOfFirst { it.id == chapterId }.coerceAtLeast(0)
    }

    fun getChapterContent(chapterId: Int): String {
        return getChapterById(chapterId)?.content ?: ""
    }

    // Useful methods for Search

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun performSearch() {
        if (searchQuery.isBlank()) {
            searchResults = emptyList()
            return
        }

        isSearching = true

        // In milestone 1 we have to mock the search results
        // Future milestones this method will search actual book contents from a databse I suppose
        val query = searchQuery.lowercase()
        val results = mutableListOf<SearchResult>()

        selectedBookId?.let { bookId ->
            val chapters = getChaptersForBook(bookId)
            chapters.forEach { chapter ->
                // Mock Search, checks if the query appears in the chapter title
                if (chapter.title.lowercase().contains(query)) {
                    results.add(
                        SearchResult(
                            chapterId = chapter.id,
                            chapterTitle = chapter.title,
                            snippet = "...${chapter.title}...",
                            position = chapter.chapterNumber
                        )
                    )
                }
            }
        }

        searchResults = results
        isSearching = false
    }

    fun clearSearch() {
        searchQuery = ""
        searchResults = emptyList()
    }

    // Get a book by ID
    fun getBookById(bookId: Int): Book? {
        return bookList.find { it.id == bookId}
    }
}
