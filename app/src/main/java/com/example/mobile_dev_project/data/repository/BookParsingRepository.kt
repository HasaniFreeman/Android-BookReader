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

    /**
     * Main Entry point of the repository, parses an extracted book folder
     *
     * @param extractedFolderPath Path to our extracted book folder
     * @param bookFolderPath Path where our processed chapters should be saved
     * @return ParsedBook with all the extraction information, null if the parsing fails
     */
    // We specify that this function is suspended, used by Kotlin Coroutines, this allows us to run this function asynchronously without blocking the thread
    // withContext switches the context by suspending the current dispatcher and switching to Dispatchers.IO
    // We do this because this function waits for the result of an external source hence I/O
    // This makes sure the main thread is still free
    // Reference: https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/with-context.html
    suspend fun parseBook(extractedFolderPath: String, bookFolderPath: String): ParsedBook? = withContext(Dispatchers.IO) {
        try {
            // Android logging utility, used for debugging to Logcat
            // We use this with the constant TAG defined earlier to know what operations are happening
            // Debugging using log reference: https://stackoverflow.com/questions/44158802/log-e-with-kotlin
            Log.d(TAG, "Starting to parse book from: $extractedFolderPath")

            // Creates a File object that represents the directory path given to the function
            val extractedFolder = File(extractedFolderPath)


            // Checks if the file object exists or is a directory if not exits the context with null and logs an error
            if (!extractedFolder.exists() || !extractedFolderPath.isDirectory) {
                Log.e(TAG, "Extracted folder does not exist: $extractedFolderPath")
                return@withContext null
            }

            // Finds the main HTML file of the book
            // Depemnding on where you download from it's either index.html or pg*.html
            val mainHtmlFile = findMainHtmlFile(extractedFolder)

            // If mainHtmlFile is null, logs an error, exits the context
            if (mainHtmlFile == null) {
                Log.e(TAG, "Could not find main HTML file in : $extractedFolderPath")
                return@withContext null
            }

            Log.d(TAG, "Found main HTML file: ${mainHtmlFile.name}")

            // If HTML file is found start parsing the document using jsoup
            val doc = Jsoup.parse(mainHtmlFile, "UTF-8")

            // Extracts the book metadata
            val title = extractTitle(doc)
            val author = extractAuthor(doc)

            Log.d(TAG, "Extracted metadata: Title: $title, Author: $author")

            // Finds and copy the cover image if any
            val coverImagePath = findAndCopyCoverImage(extractedFolder, bookFolderPath)

            // Extracts the chapters
            val chapters = extractChapters(doc, bookFolderPath)

            Log.d(TAG, "Succesfully parsed ${chapters.size} chapterts")

            // Create a Parsed Book Object if the book was succesfully parsed
            ParsedBook(
                title = title,
                author = author,
                chapters = chapters,
                coverImagePath = coverImagePath
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing book ${e.message}", e)
            null
        }
    }


    /**
     * Helper method to find the main HTML file from the extracted folder
     * Looks for either index.html or pg*.html patterns
     */
    private fun findMainHtmlFile(folder: File): File? {
        // Tries to find index.html first
        val indexFile = File(folder, "index.html")
        if (indexFile.exists()) {
            return indexFile
        }

        // If it doesn't exist and the if statement isn't entered
        // Usually project gutenberg files that contains the data is in a .html file or .htm with a pg pattern
        val htmlFiles = folder.listFiles { file ->
            file.extension.equals("html", ignoreCase = true) || file.extension.equals("htm", ignoreCase = true)
        }


        // Returns the first HTML file found, prioritizes if it starts with pg*-.h.html
        return htmlFiles?.firstOrNull { it.name.matches(Regex("pg\\d+-h\\.html")) }
            ?: htmlFiles?.firstOrNull()
    }


    /**
     * Helper method, extracts a book title from the HTML document
     * Tried to make this method look for multiple things to try and find a title
     */
    private fun extractTitle(doc: Document): String {
        // Firstly look for a <title> tag
        val titleTag = doc.select("title").first()?.text()

        // If it's not null
        if (!titleTag.isNullOrBlank()) {


            // Cleans up the title, if our book contains Project Gutenberk eBook of
            // Use of regex symbols
            // Reference: https://stackoverflow.com/questions/32788353/regex-with-all-special-symbols
            val cleanedTitle = titleTag
                .replace(Regex("The Project Gutenberg eBook of ", RegexOption.IGNORE_CASE), "")
                .replace(Regex(", by.*", RegexOption.IGNORE_CASE), "")
                .trim()


            if (cleanedTitle.isNotBlank()) {
                return cleanedTitle
            }

        }

        // Secondly, looks for an <h1> tag
        val h1Title = doc.select("h1").first()?.text()
        if (!h1Title.isNullOrBlank()) {
            return h1Title.trim()
        }

        // Thirdly look for a meta tag
        val metaTitle = doc.select("meta[name=title]").attr("content")
        if (metaTitle.isNotBlank()) {
            return metaTitle.trim()
        }

        // Default fallback if all 3 do not find something
        return "Unknown title"

    }

    /**
     * Helper method to extract the author name from the HTML document
     * Multiple ways to try and find the author
     */
    private fun extractAuthor(doc: Document): String {
        // Firstly looks for the meta author tag
        val metaAuthor = doc.select("meta[name=author]").attr("content")
        if (metaAuthor.isNotBlank()) {
            return metaAuthor
        }

        // Secondly, looks for [Author Name] pattern in h1/or h2 usually
        val titleText = doc.select("title").first()?.text() ?: ""
        val byMatch = Regex("by\\s+([^,\\n]+)", RegexOption.IGNORE_CASE).find(titleText)
        if (byMatch != null) {
            return byMatch.groupValues[1].trim()
        }

        // If both don't find soething returns a default fallback
        return "Unknown Author"
    }

    /**
     *
     */


}
