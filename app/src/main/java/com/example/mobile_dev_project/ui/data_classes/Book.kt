package com.example.mobile_dev_project.ui.data_classes

/**
 * Data class representing a book in the user's library
 * 
 * @param id Unique identifier for the book
 * @param title The book's title
 * @param author The book's author
 * @param coverImageRes Resource ID for the book's cover image
 * @param lastAccessedDate Date when the book was last accessed (formatted as string)
 */
// at some point we should delete this because it is in the room entity.
data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val coverImageRes: Int,
    val lastAccessedDate: String
)