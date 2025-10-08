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

    init {
        // Load sample books for milestone 1
        bookList = listOf(
            Book(1, "Pride and Prejudice", "Jane Austen", R.drawable.default_book, "2025-10-01"),
            Book(2, "The Great Gatsby", "F. Scott Fitzgerald", R.drawable.default_book, "2025-09-28"),
            Book(3, "To Kill a Mockingbird", "Harper Lee", R.drawable.default_book, "2025-09-25")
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
}
