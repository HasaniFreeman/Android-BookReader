package com.example.mobile_dev_project.data.repository

import android.util.Log
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.ui.data_classes.SearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * SearchRepository handles searching through book content
 * Uses indexOf to locate all occurrences of search terms within chapter text
 */
class SearchRepository @Inject constructor(
    private val chapterRepository: ChapterRepository,
    private val fileRepository: FileRepository
) {
    companion object {
        private const val TAG = "SearchRepository"
        private const val CHARS_BEFORE = 60
        private const val CHARS_AFTER = 140
    }

    /**
     * Search for a query string within all chapters of a book
     * Returns context-rich snippets with surrounding text
     *
     * @param bookId The ID of the book to search
     * @param query The search term to find
     * @return List of SearchResult containing all matches with context
     */
    suspend fun searchInBook(bookId: Int, query: String): List<SearchResult> =
        withContext(Dispatchers.IO) {
            if (query.isBlank()) {
                return@withContext emptyList()
            }

            val results = mutableListOf<SearchResult>()
            val searchTerm = query.lowercase()

            try {
                // Get all chapters for the book
                val chapters = chapterRepository.getChaptersForBook(bookId).first()

                Log.d(TAG, "Searching in ${chapters.size} chapters for: $query")

                // Search through each chapter
                chapters.forEach { chapter ->
                    val chapterResults = searchInChapter(chapter, searchTerm)
                    results.addAll(chapterResults)
                }

                Log.d(TAG, "Found ${results.size} total matches")
            } catch (e: Exception) {
                Log.e(TAG, "Error during search: ${e.message}", e)
            }

            return@withContext results
        }

    /**
     * Search within a single chapter's content
     * Uses indexOf to find all occurrences
     *
     * @param chapter The chapter to search
     * @param searchTerm The lowercase search term
     * @return List of SearchResult for all matches in this chapter
     */
    private suspend fun searchInChapter(
        chapter: Chapter,
        searchTerm: String
    ): List<SearchResult> {
        val results = mutableListOf<SearchResult>()

        try {
            // Load chapter content from HTML file
            val htmlContent = loadChapterContent(chapter.htmlFilePath)
            if (htmlContent.isBlank()) {
                return results
            }

            // Strip HTML tags and get plain text
            val plainText = stripHtmlTags(htmlContent)
            val lowerText = plainText.lowercase()

            // Use indexOf to find all occurrences
            var currentIndex = 0
            var matchCount = 0

            while (currentIndex < lowerText.length) {
                val foundIndex = lowerText.indexOf(searchTerm, currentIndex)

                if (foundIndex == -1) {
                    break // No more matches found
                }

                // Extract context snippet (60 chars before + 140 chars after)
                val snippet = extractSnippet(plainText, foundIndex, searchTerm.length)

                matchCount++
                results.add(
                    SearchResult(
                        chapterId = chapter.chapterId,
                        chapterTitle = chapter.chapterTitle,
                        snippet = snippet,
                        position = foundIndex // Store character position in text
                    )
                )

                // Move past this match to find the next one
                currentIndex = foundIndex + searchTerm.length
            }

            if (matchCount > 0) {
                Log.d(TAG, "Found $matchCount matches in chapter: ${chapter.chapterTitle}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error searching chapter ${chapter.chapterId}: ${e.message}", e)
        }

        return results
    }

    /**
     * Load chapter content from HTML file
     *
     * @param htmlFilePath Path to the chapter's HTML file
     * @return The HTML content as a string
     */
    private fun loadChapterContent(htmlFilePath: String): String {
        return try {
            val file = File(htmlFilePath)
            if (file.exists()) {
                file.readText(Charsets.UTF_8)
            } else {
                Log.e(TAG, "HTML file not found: $htmlFilePath")
                ""
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading HTML file: ${e.message}", e)
            ""
        }
    }

    /**
     * Strip HTML tags from content to get plain text
     * Removes <style>, <script>, and all HTML tags
     *
     * @param html The HTML content
     * @return Plain text content
     */
    private fun stripHtmlTags(html: String): String {
        var text = html

        // Remove <style> and <script> tags and their content
        text = text.replace(Regex("<style[^>]*>.*?</style>", RegexOption.DOT_MATCHES_ALL), "")
        text = text.replace(Regex("<script[^>]*>.*?</script>", RegexOption.DOT_MATCHES_ALL), "")

        // Remove all HTML tags
        text = text.replace(Regex("<[^>]+>"), " ")

        // Replace HTML entities
        text = text.replace("&nbsp;", " ")
        text = text.replace("&amp;", "&")
        text = text.replace("&lt;", "<")
        text = text.replace("&gt;", ">")
        text = text.replace("&quot;", "\"")

        // Normalize whitespace
        text = text.replace(Regex("\\s+"), " ")

        return text.trim()
    }

    /**
     * Extract a context-rich snippet around the match
     * Returns 60 characters before and 140 characters after the match
     *
     * @param text The full text
     * @param matchIndex The index where the match starts
     * @param matchLength The length of the matched term
     * @return The snippet with context
     */
    private fun extractSnippet(text: String, matchIndex: Int, matchLength: Int): String {
        // Calculate start and end positions with padding
        val startIndex = maxOf(0, matchIndex - CHARS_BEFORE)
        val endIndex = minOf(text.length, matchIndex + matchLength + CHARS_AFTER)

        // Extract the snippet
        var snippet = text.substring(startIndex, endIndex).trim()

        // Add ellipsis to indicate truncation
        if (startIndex > 0) {
            snippet = "... $snippet"
        }
        if (endIndex < text.length) {
            snippet = "$snippet ..."
        }

        return snippet
    }
}
/*
Sources:
- String search with indexOf: https://kotlinlang.org/api/latest/jvm/stdlib/kotlin.text/index-of.html
- Regex for cleaning/extracting HTML: https://developer.android.com/reference/java/util/regex/Pattern
- Kotlin snippeting logic: https://stackoverflow.com/questions/4380736/how-to-extract-a-part-of-a-string-in-kotlin
- Clean code for substrings and ellipsis: https://stackoverflow.com/q/3707057
*/
