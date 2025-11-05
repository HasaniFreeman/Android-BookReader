package com.example.mobile_dev_project.data.repository

import android.content.Context
import android.util.Log
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * BookParsingRepository is used to parse HTML files using Jsoup
 * It will handle the extraction of book metadata, chapters, and cover images
 */
class BookParsingRepository @Inject constructor(
    private val context: Context,
    private val bookRepository: BookRepository,
    private val chapterRepository: ChapterRepository,
    private val fileRepository: FileRepository
) {
    // Companion Object, used to created a class-level string constant
    // Contains the name of the class, in this case BookParsingRepository
    companion object {
        private const val TAG = "BookParsingRepository"
    }

    /**
     * Main Entry point of the repository, parses an extracted book folder and saves to database
     *
     * @param extractedFolderPath Path to our extracted book folder
     * @param sourceURL Original URL the book was downloaded from
     * @return Book ID of inserted book or null if parsing/saving fails
     */
    // We specify that this function is suspended, used by Kotlin Coroutines, this allows us to run this function asynchronously without blocking the thread
    // withContext switches the context by suspending the current dispatcher and switching to Dispatchers.IO
    // We do this because this function waits for the result of an external source hence I/O
    // This makes sure the main thread is still free
    // Reference: https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/with-context.html
    suspend fun parseAndSaveBook(extractedFolderPath: String, sourceUrl: String): Int? = withContext(Dispatchers.IO){
        try {
            // Android logging utility, used for debugging to Logcat
            // We use this with the constant TAG defined earlier to know what operations are happening
            // Debugging using log reference: https://stackoverflow.com/questions/44158802/log-e-with-kotlin
            Log.d(TAG, "Starting to parse book from: $extractedFolderPath")

            // Creates a File object that represents the directory path given to the function
            val extractedFolder = File(extractedFolderPath)


            // Checks if the file object exists or is a directory if not exits the context with null and logs an error
            if (!extractedFolder.exists() || !extractedFolder.isDirectory) {
                Log.e(TAG, "Extracted folder does not exist: $extractedFolderPath")
                return@withContext null
            }

            // Finds the main HTML file of the book
            // Depending on where you download from it's either index.html or pg*.html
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

            // Creates a new book folder using a cleaned up title
            val cleanTitle = title
                .lowercase()
                .replace(Regex("[^a-z0-9_]"), "_")
                .replace(Regex("_+"), "_")
                .trim('_')
                .take(50)

            val bookFolder = fileRepository.createBookFolder(cleanTitle)

            Log.d(TAG, "Created book folder at: ${bookFolder.absolutePath}")

            // Create images subfolder inside the book folder to store all book images
            val imagesFolder = File(bookFolder, "images")
            if (!imagesFolder.exists()) {
                imagesFolder.mkdirs()
                Log.d(TAG, "Created images folder at: ${imagesFolder.absolutePath}")
            }

            // Copy all images from the extracted folder to our new images subfolder
            // This ensures all inline images in chapters are available
            copyAllImages(extractedFolder, imagesFolder)

            // Gets the cover image path from the images folder we just populated
            // Check for common cover image names in the images folder
            val coverImagePath = File(imagesFolder, "cover.jpg").let { coverFile ->
                if (coverFile.exists()) coverFile.absolutePath else null
            } ?: File(imagesFolder, "cover.png").let { coverFile ->
                if (coverFile.exists()) coverFile.absolutePath else null
            } ?: File(imagesFolder, "cover.jpeg").let { coverFile ->
                if (coverFile.exists()) coverFile.absolutePath else null
            }

            // Extracts the chapters and save the HTML file to the newly created book folder
            // Also passes the images folder path so chapter HTML can reference images correctly
            val chapterData = extractAndSaveChapters(doc, bookFolder.absolutePath, imagesFolder.absolutePath)

            Log.d(TAG, "Successfully parsed ${chapterData.size} chapters")

            // Insert the Book into the database
            val currentDate = getCurrentDateString()
            val book = Book(
                // Auto-Generated by Room
                bookId = 0,
                title = title,
                author = author,
                coverImagePath = coverImagePath,
                folderPath = bookFolder.absolutePath,
                sourceUrl = sourceUrl,
                dateAdded = currentDate,
                dateLastAccessed = null
            )

            bookRepository.insert(book)
            Log.d(TAG, "Inserted book into database: $title")

            // Retrieve the inserted books ID
            // This delay ensures the insert completes
            kotlinx.coroutines.delay(100)
            val insertedBook = bookRepository.findBooksByTitle(title).first().firstOrNull()

            if (insertedBook == null) {
                Log.e(TAG, "Failed to retrieve inserted book from the database")
                return@withContext null
            }

            val bookId = insertedBook.bookId
            Log.d(TAG, "Retrieved book ID: $bookId")

            // Creates Chapter entity and inserts it into the database
            val chapters = chapterData.mapIndexed { index, (chapterTitle, htmlPath) ->
                Chapter(
                    chapterId = 0,
                    bookId = bookId,
                    chapterNumber = index + 1,
                    chapterTitle = chapterTitle,
                    htmlFilePath = htmlPath
                )
            }

            chapterRepository.insertAll(chapters)
            Log.d(TAG, "Inserted ${chapters.size} chapters into the database")

            //Returns the book ID
            bookId
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing and saving book ${e.message}", e)
            e.printStackTrace()
            null
        }
    }

    /**
     * Helper method to copy all image files from the extracted folder to the book's images folder
     * This ensures all inline images referenced in chapters are available for display
     * Looks for multiple common images folder names
     *
     * @param extractedFolder The original extracted book folder
     * @param destImagesFolder The destination images folder in the book directory
     */
    private fun copyAllImages(extractedFolder: File, destImagesFolder: File) {
        try {
            // Common image file extensions to look for
            val imageExtensions = listOf("jpg", "jpeg", "png", "gif", "bmp", "webp")

            // Common subfolder image names
            val sourceFolders = listOf(
                extractedFolder,
                File(extractedFolder, "images"),
                File(extractedFolder, "Images"),
                File(extractedFolder, "img")
            )

            var copiedCount = 0

            // Iterate through each possible source folder
            for (sourceFolder in sourceFolders) {
                if (!sourceFolder.exists() || !sourceFolder.isDirectory) continue

                // Find all the images in the current folder
                sourceFolder.listFiles { file ->
                    file.isFile && file.extension.lowercase() in imageExtensions
                }?.forEach { imageFile ->
                    try {
                        // Copy each image to the destination folder
                        val destFile = File(destImagesFolder, imageFile.name)
                        imageFile.copyTo(destFile, overwrite = true)
                        copiedCount++
                        Log.d(TAG, "Copied image: ${imageFile.name}")
                    } catch (e: Exception) {
                        Log.e(TAG, "Error copying image ${imageFile.name}: ${e.message}")
                    }
                }
            }

            Log.d(TAG, "Total images copied: $copiedCount")
        } catch (e: Exception) {
            Log.e(TAG, "Error copying images: ${e.message}")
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


            // Cleans up the title, if our book contains Project Gutenberg eBook of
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

        // If both don't find something returns a default fallback
        return "Unknown Author"
    }

    /**
     * Helper method extracts the chapters from the HTML document
     * Saves them as separate HTML files
     * Returns a list of chapter title, and html file path pairs
     *
     * @param doc The parsed HTML document
     * @param bookFolderPath Path to the book's folder
     * @param imagesFolderPath Path to the images folder for updating image references
     */
    private fun extractAndSaveChapters(doc: Document, bookFolderPath: String, imagesFolderPath: String): List<Pair<String, String>> {

        // Reference https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/
        val chapterData = mutableListOf<Pair<String, String>>()
        val chaptersFolder = File(bookFolderPath, "chapters")
        if (!chaptersFolder.exists()) {
            chaptersFolder.mkdirs()
        }

        val chapterHeaders = doc.select("h1, h2, h3").filter { header ->
            val text = header.text()

            // Matches roman numeral is a helper method that takes into consideration what if the chapters are numbered by roman numbers
            text.contains("chapter", ignoreCase = true) || text.contains("CHAPTER", ignoreCase = false) || matchesRomanNumeral(text)
        }

        if (chapterHeaders.isEmpty()) {
            Log.w(TAG, "No chapter headers found, book only as a single chapter then")
            // If no chapters are found saves the entire book into one chapter
            val singleChapterData = createSingleChapter(doc, bookFolderPath, imagesFolderPath)
            if (singleChapterData != null) {
                chapterData.add(singleChapterData)
            }
            return chapterData
        }


        // Process each chapter into a parsed chapter
        chapterHeaders.forEachIndexed { index, header ->
            try {
                // We get the chapter number by doing index + 1, reason being it starts at 0
                val chapterNumber = index + 1

                // Helper method will get the chapter title cleaned up
                val chapterTitle = cleanChapterTitle(header.text())

                // Collect the content between this header and the next available chapter header
                val chapterContent = collectChapterContent(header, chapterHeaders.getOrNull(index + 1))

                // Saves the chapter as a separate HTML file with updated image paths
                val fileName = "chapter_$chapterNumber.html"
                val chapterFile = File(chaptersFolder, fileName)
                val htmlContent = buildChapterHtml(chapterTitle, chapterContent, imagesFolderPath)
                chapterFile.writeText(htmlContent)

                chapterData.add(Pair(chapterTitle, chapterFile.absolutePath))

                Log.d(TAG, "Saved Chapter $chapterNumber: $chapterTitle")
            } catch (e: Exception) {
                Log.e(TAG, "Error processing chapter ${index + 1}: ${e.message}")
            }
        }
        return chapterData
    }

    /**
     * Helper method creates a single chapter from the entire document body
     * We do this if a book has no chapters
     *
     * @param doc The parsed HTML document
     * @param bookFolderPath Path to the book's folder
     * @param imagesFolderPath Path to the images folder for updating image references
     */
    private fun createSingleChapter(doc: Document, bookFolderPath: String, imagesFolderPath: String): Pair<String, String>?{
        return try {
            val chaptersFolder = File(bookFolderPath, "chapters")
            if (!chaptersFolder.exists()) chaptersFolder.mkdirs()

            val body = doc.body()
            val fileName = "chapter_1.html"
            val chapterFile = File(chaptersFolder, fileName)
            val htmlContent = buildChapterHtml("Full Text", body.html(), imagesFolderPath)
            chapterFile.writeText(htmlContent)

            Pair("Full Text", chapterFile.absolutePath)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating single chapter: ${e.message}")
            null
        }
    }

    /**
     * Collects the HTML content between 2 chapter headers
     * Tries to handle book structure generically
     *
     * @param startHeader The header element marking the start of the chapter
     * @param endHeader The header element marking the start of the next chapter (or null if last chapter)
     * @return String containing the HTML content of the chapter
     */
    private fun collectChapterContent(startHeader: Element, endHeader: Element?): String {
        val content = StringBuilder()

        // Check if header is inside a chapter/section div by examining the parent element
        var parentDiv = startHeader.parent()
        var isInsideChapterDiv = false

        // Check if parent is a div with class containing "chapter" or "section"
        if (parentDiv != null && parentDiv.tagName() == "div") {
            val parentClass = parentDiv.className().lowercase()
            if (parentClass.contains("chapter") || parentClass.contains("section")) {
                isInsideChapterDiv = true
            }
        }

        // Determine starting point based on structure
        var currentElement: Element? = if (isInsideChapterDiv) {
            // If header is in a chapter div, include everything in that div after the header
            // This gets sibling elements within the same chapter div
            startHeader.nextElementSibling()
        } else {
            // Otherwise skip the header's parent div if it exists and start from the next element
            // This handles books where headers are in separate divs from content
            if (parentDiv != null && parentDiv.tagName() == "div") {
                parentDiv.nextElementSibling()
            } else {
                startHeader.nextElementSibling()
            }
        }

        // Collect all elements until we hit the next chapter header
        while (currentElement != null) {
            // Stop if we've reached the end header
            if (currentElement == endHeader) {
                break
            }

            // Stop if this element contains the end header
            if (endHeader != null && currentElement.select("h1, h2, h3").contains(endHeader)) {
                break
            }

            // If we're inside a chapter div, stop at the end of that div
            // This prevents collecting content from the next chapter
            if (isInsideChapterDiv && currentElement == parentDiv?.nextElementSibling()) {
                break
            }

            // Add this element's HTML to our content
            content.append(currentElement.outerHtml())
            currentElement = currentElement.nextElementSibling()
        }

        return content.toString()
    }

    /**
     * Builds a complete HTML document for a chapter
     * Updates image paths to correctly reference the images folder
     *
     * @param title The chapter title
     * @param content The chapter HTML content
     * @param imagesFolderPath Path to the images folder for fixing image src attributes
     */
    private fun buildChapterHtml(title: String, content: String, imagesFolderPath: String): String {
        val updatedContent = updateImagePaths(content, imagesFolderPath)

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>$title</title>
            </head>
            <body>
                $updatedContent
            </body>
            </html>
        """.trimIndent()
    }

    /**
     * Updates image src paths in HTML content to point to images folder
     * Uses relative paths since chapter HTML files are stored in book_folder/chapters/
     * and images are in book_folder/images/
     *
     * @param htmlContent The HTML content containing images
     * @param imagesFolderPath Absolute path to the images folder (not used, kept for compatibility)
     * @return Updated HTML content with corrected relative image paths
     */
    private fun updateImagePaths(htmlContent: String, imagesFolderPath: String): String {
        val doc = Jsoup.parse(htmlContent)
        val images = doc.select("img")

        images.forEach { img ->
            val src = img.attr("src")
            if (src.isNotEmpty()) {
                // Extract just the filename from the path (handles relative and absolute paths)
                val fileName = File(src).name
                // Use relative path: ../images/filename.jpg
                // Chapter files are in chapters/ folder, images are in images/ folder (both siblings)
                img.attr("src", "../images/$fileName")
            }
        }

        return doc.body().html()
    }

    /**
     * Cleans up a chapter title
     */
    private fun cleanChapterTitle(title: String): String {
        return title
            .replace(Regex("^CHAPTER\\s+", RegexOption.IGNORE_CASE), "Chapter ")
            .trim()
    }

    /**
     * Helper method checks if a text contains Roman numeral numbers
     */
    private fun matchesRomanNumeral(text: String): Boolean {
        // Reference: https://stackoverflow.com/questions/267399/how-do-you-match-only-valid-roman-numerals-with-a-regular-expression
        val romanPattern = Regex("^(M{0,3})(CM|CD|D?C{0,3})(XC|XL|L?X{0,3})(IX|IV|V?I{0,3})$")
        return text.split(" ").any { word ->
            romanPattern.matches(word.trim().uppercase())
        }
    }


    /**
     * Gets the current date as a formatted string
     */
    private fun getCurrentDateString(): String {
        // Simple date format reference: https://developer.android.com/reference/android/icu/text/SimpleDateFormat
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }
}