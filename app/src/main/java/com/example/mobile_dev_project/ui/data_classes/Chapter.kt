package com.example.mobile_dev_project.ui.data_classes

/**
 * Data class representing a chapter within a book
 * Used for Table of Contents functionality
 * 
 * @param id Unique identifier for the chapter
 * @param bookId ID of the book this chapter belongs to
 * @param chapterNumber The chapter number (1, 2, 3, etc.)
 * @param title The chapter's title
 * @param content The chapter's content (empty for now, will be implemented in future milestones)
 */
// at some point we should delete this because it is in the room entity.
data class Chapter(
    val id: Int,
    val bookId: Int,
    val chapterNumber: Int,
    val title: String,
    // For now the content will be empty - TO BE IMPLEMENTED IN FUTURE MILESTONES
    val content: String = ""
)