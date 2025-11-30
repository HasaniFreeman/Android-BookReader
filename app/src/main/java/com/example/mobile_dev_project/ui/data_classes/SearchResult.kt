package com.example.mobile_dev_project.ui.data_classes

/**
 * Data class representing a search result within a book
 * Used for search functionality
 * 
 * @param chapterId ID of the chapter where the match was found
 * @param chapterTitle Title of the chapter containing the match
 * @param snippet A snippet of text showing the search match context
 * @param position Position of the match within the chapter
 */
// at some point we should delete this because it is in the room entity.
data class SearchResult(
    val chapterId: Int,
    val chapterTitle: String,
    val snippet: String,
    val position: Int
)