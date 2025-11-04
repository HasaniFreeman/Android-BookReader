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

            // Gets the cover image path from the extracted folder copies it to the book folder we just created
            val coverImagePath = findAndCopyCoverImage(extractedFolder, bookFolder.absolutePath)

            // Extracts the chapters and save the HTML file to the newly created book folder
            val chaptersData = extractAndSaveChapters(doc, bookFolder.absolutePath)


            Log.d(TAG, "Succesfully parsed ${chapters.size} chapters")

            // Create a Parsed Book Object if the book was succesfully parsed
            val parsedBook = ParsedBook(
                title = title,
                author = author,
                chapters = chapters,
                coverImagePath = coverImagePath
            )
            return@withContext parsedBook;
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
     * Helper method extracts the chapters from the HTML document
     * Identifies the possible chapter boundaries and savves them each in a separate HTML file
     */
    private fun extractChapters(doc: Document, bookFolderPath: String): List<ParsedChapter> {
        // Creates a mutable list of parsed chapters that can change

        // Finds the chapters folder if it doesn't exist create one using mkdir
        val chapters = mutableListOf<ParsedChapter>()
        val chaptersFolder = File(bookFolderPath, "chapters")
        if (!chaptersFolder.exists()) {
            chaptersFolder.mkdirs()
        }

        val chapterHeaders = doc.select("h1, h2, h3").filter { header ->
            val text = header.text();

            // Matches roman numeral is a helper method that takes into consideration what if the chapters are numbered by roman numbers
            text.contains("chapter", ignoreCase = true) || text.contains("CHAPTER", ignoreCase = false) || matchesRomanNumeral(text)
        }

        if (chapterHeaders.isEmpty()) {
            Log.w(TAG, "No chapter headers found, book only as a single chapter then")
            // If no chapters are found saves the entire book into one chapter
            val singleChapter = createSingleChapter(doc, bookFolderPath)
            if (singleChapter != null) {
                chapters.add(singleChapter)
            }
            return chapters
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

                // Saves the chapter as a separate HTML file
                val fileName = "chapter_$chapterNumber.html"
                val chapterFile = File(chaptersFolder, fileName)
                val htmlContent = buildChapterHtml(chapterTitle, chapterContent)
                chapterFile.writeText(htmlContent)

                // Adds a ParsedChapter object to chapters mutable list
                chapters.add(
                    ParsedChapter(
                        chapterNumber = chapterNumber,
                        title = chapterTitle,
                        htmlFilePath = chapterFile.absolutePath
                    )
                )

                Log.d(TAG, "Saved Chapter $chapterNumber: $chapterTitle")
            } catch (e: Exception) {
                Log.e(TAG, "Error processing chapter ${index + 1}: ${e.message}")
            }
        }
        return chapters
    }

    /**
     * Helper method creates a single chapter from the entire document body
     * We do this if a book has no chapters
     */
    private fun createSingleChapter(doc: Document, bookFolderPath: String): ParsedChapter? {
        try {
            val chaptersFolder = File(bookFolderPath, "chapters")

            // If the folder doesn't exit create one
            if (!chaptersFolder.exists()) {
                chaptersFolder.mkdirs()
            }

            // Gets the doucment boyd, name the file the chapter file, get the html content and write it to chapter file
            val body = doc.body()
            val fileName = "chapter_1.html"
            val chapterFile = File(chaptersFolder, fileName)
            val htmlContent = buildChapterHtml("Full Text", body.html())
            chapterFile.writeText(htmlContent)

            // Created a Parsed Chapter Object
            val parsedChapter = ParsedChapter(
                chapterNumber = 1,
                title = "Full Text",
                htmlFilePath = chapterFile.absolutePath
            )


            return parsedChapter
        } catch (e: Exception) {
            Log.e(TAG, "Error creating the single chapter: ${e.message}")
            return null
        }
    }
    /**
     * Collects the HTML content between 2 chapter headers
     */
    private fun collectChapterContent(startHeader: Element, endHeader: Element?): String {
        // String builder reference: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/-string-builder/
        val content = StringBuilder()

        // Gets the net element
        var currentElement = startHeader.nextElementSibling()

        while (currentElement != null && currentElement != endHeader) {
            content.append(currentElement.outerHtml())
            currentElement = currentElement.nextElementSibling()
        }

        return content.toString()
    }

    /**
     * Builds a complete HTML document for a chapter
     */
    private fun buildChapterHtml(title: String, content: String): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>$title</title>
                <style>
                    body {
                        font-family: Georgia, serif;
                        line-height: 1.6;
                        max-width: 800px;
                        margin: 0 auto;
                        padding: 20px;
                    }
                    h1, h2, h3 {
                        color: #333;
                    }
                    p {
                        margin-bottom: 1em;
                    }
                </style>
            </head>
            <body>
                <h1>$title</h1>
                $content
            </body>
            </html>
        """.trimIndent()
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
     * Helper method to find and copy the cover image from our extracted folder to the book folder
     * Returns the path to the copied cover image, null if it isn't found
     */
    private fun findAndCopyCoverImage(extractedFolder: File, bookFolderPath: String): String? {
        try {
            // Common cover page names, at the moment the unzipping was not done so I'm assumign certain values
            val coverPatterns = listOf(
                "cover.jpg", "cover.jpeg", "cover.png",
                "cover-image.jpg", "cover-image.jpeg", "cover-image.png",
                "cover-thumb.jpg", "cover-medium.jpg"
            )

            // Searches in the extracted folder and its subfolders
            val imageFolders = listOf(extractedFolder, File(extractedFolder, "images"))

            // For loop goes through them
            for (folder in imageFolders) {
                // Checks if it exists if it doesn't just continue
                if (!folder.exists()) {
                    continue
                }

                // Goes through our common cover image patterns
                for (pattern in coverPatterns) {
                    // Gets the file
                    val imageFile = File(folder, pattern)

                    // If it exists copies the image to the book folder
                    if (imageFile.exists()) {
                        val destFile = File(bookFolderPath, "cover.${imageFile.extension}")
                        imageFile.copyTo(destFile, overwrite = true)

                        Log.d(TAG, "Found and copied the cover image: ${imageFile.name}")
                        return destFile.absolutePath
                    }
                }
            }

            // If not standard copies just look for any .jog, .jpeg or ,png files in the images folder
            val imagesFolder = File(extractedFolder, "images")


            // If it exists go through goes in the folder for each file find the first one with the below extensions
            if (imagesFolder.exists()) {
                val firstImage = imagesFolder.listFiles { file ->
                    file.extension.lowercase() in listOf("jpg", "jpeg", "png")
                }?.firstOrNull()

                // If it's not null copies it to our directory
                if (firstImage != null) {
                    val destFile = File(bookFolderPath, "cover.${firstImage.extension}")
                    firstImage.copyTo(destFile, overwrite = true)


                    Log.d(TAG, "Using first image found as cover: ${firstImage.name}")
                    return destFile.absolutePath
                }
            }

            // If none of the above work that means no cover image was found
            Log.w(TAG, "No cover image found in: ${extractedFolder.absolutePath}")
            return null
        } catch (e: Exception) {
            Log.e(TAG, "Error finding/copying cover image: ${e.message}")
            return null
        }
    }
}
