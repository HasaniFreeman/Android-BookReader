package com.example.mobile_dev_project.data.repository

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.io.File
import javax.inject.Inject

/**
 * BookParsingRepository is used to parse HTML files using Jsoup
 * It will handle the extraction of book metadata, chapters, and cover images
 */
class BookParsingRepository @Inject constructor(
    private val context: Context
) {
    // Companion Object, used to created a class-level string constant
    // Contains the name of the class, in this case BookParsingRepository
    companion object {
        private const val TAG = "BookParsingRepository"
    }

    /**
     * Data class that holds our parsed book information
     */
    data class ParsedBook(
        val title: String,
        val author: String,
        val chapters: List<ParsedChapter>,
        val coverImagePath: String?
    )

    /**
     * Data class that holds our parsed chapter information
     */
    data class parsedChapter(
        val chapterNumber: Int,
        val title: String,
        val htmlFilePath: String
    )
}
