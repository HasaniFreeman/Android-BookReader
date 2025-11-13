package com.example.mobile_dev_project.ui.data_classes

/**
 * Data class representing a single search result
 * 
 * @param chapterId The ID of the chapter containing the match
 * @param chapterTitle The title of the chapter
 * @param snippet Context-rich snippet showing text around the match
 * @param position The character position of the match in the chapter text
 */
data class SearchResult(
    val chapterId: Int,
    val chapterTitle: String,
    val snippet: String,
    val position: Int
)
