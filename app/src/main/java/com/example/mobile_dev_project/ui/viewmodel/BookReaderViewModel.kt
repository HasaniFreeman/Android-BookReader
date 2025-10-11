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
        private set

    var searchResults by mutableStateOf<List<SearchResult>>(emptyList())
        private set

    var isSearching by mutableStateOf(false)
        private set

    // Immersive mode state for TOC screen
    var isTocImmersiveMode by mutableStateOf(false)
        private set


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

        // Sample Chapters for milestone 1
        chaptersList = listOf(
            // Pride and Prejudice chapters
            Chapter(1, 1, 1, "Chapter 1: Price and Prejudice 1"),
            Chapter(2, 1, 2, "Chapter 2: Price and Prejudice 2"),
            Chapter(3, 1, 3, "Chapter 3: Price and Prejudice 3"),
            Chapter(4, 1, 4, "Chapter 4: Price and Prejudice 4"),
            Chapter(5, 1, 5, "Chapter 5: Price and Prejudice 5"),

            // The Great Gatsby chapters
            Chapter(6, 2, 1, "Chapter 1: Gatsby 1"),
            Chapter(7, 2, 2, "Chapter 2: Gatsby 2"),
            Chapter(8, 2, 3, "Chapter 3: Gatsby 3"),
            Chapter(9, 2, 4, "Chapter 4: Gatsby 4"),

            // To Kill a Mockingbird chapters
            Chapter(10, 3, 1, "Chapter 1: Bird 1"),
            Chapter(11, 3, 2, "Chapter 2: Bird 2"),
            Chapter(12, 3, 3, "Chapter 3: Bird 3")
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

    fun setTocImmersiveMode(enabled: Boolean) {
        isTocImmersiveMode = enabled
    }

    // Useful methods for Search
    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun performSearch() {
        if (searchQuery.isNotBlank()) {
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
