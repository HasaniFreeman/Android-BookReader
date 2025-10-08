package com.example.mobile_dev_project.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mobile_dev_project.R

data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val coverImageRes: Int,
    val lastAccessedDate: String
)

class HomeViewModel : ViewModel() {
    // State for the book list - using mutableStateOf as taught in Week 5
    var bookList by mutableStateOf<List<Book>>(emptyList())

    init {
        // Initialize with placeholder books for Milestone 1
        loadPlaceholderBooks()
    }

    private fun loadPlaceholderBooks() {
        // Placeholder books for display - will be replaced with actual data later
        bookList = listOf(
            Book(1, "Pride and Prejudice", "Jane Austen",
                R.drawable.default_book, "2024-10-01"),
            Book(2, "The Great Gatsby", "F. Scott Fitzgerald",
                R.drawable.default_book, "2024-09-28"),
            Book(3, "To Kill a Mockingbird", "Harper Lee",
                R.drawable.default_book, "2024-09-25")
        )
    }
}
