package com.example.mobile_dev_project.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.ui.data_classes.SearchResult
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import com.example.mobile_dev_project.R

@HiltViewModel
class BookReaderViewModel @Inject constructor(
    private val fileRepository: FileRepository,
    private val bookParsingRepository: BookParsingRepository,
    private val bookRepository: BookRepository,
    private val chapterRepository: ChapterRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    // Expose all books as StateFlow from repository
    val books: StateFlow<List<Book>> = bookRepository.allBooks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    // For Download Screen (url input & message)
    var urlInput by mutableStateOf("")
    var isDownloading by mutableStateOf(false)
    var downloadMessage by mutableStateOf("")

    // For Unzip testing functionality
    var isUnzipping by mutableStateOf(false)
    var unzipMessage by mutableStateOf("")

    // Currently selected book
    var selectedBookId by mutableStateOf<Int?>(null)

    // Search query and results for search screen
    var searchQuery by mutableStateOf("")
    var searchResults by mutableStateOf(emptyList<SearchResult>())
    var isSearching by mutableStateOf(false)
    var hasSearched by mutableStateOf(false)

    // Immersive mode state for TOC screen
    var isTocImmersiveMode by mutableStateOf(false)

    // Reading Screen support
    var isReadingImmersiveMode by mutableStateOf(false)
    var currentChapterIndex by mutableStateOf(0)

    // Cache for chapter content (chapterId -> content)
    private val chapterContentCache = mutableStateMapOf<Int, String>()

    // Cache for chapter scroll positions (chapterId -> scrollPosition)
    // Reference: https://developer.android.com/guide/topics/ui/look-and-feel/themes/material
    private val chapterScrollPositionCache = mutableStateMapOf<Int, Int>()

    companion object {
        private const val TAG = "BookReaderViewModel"
    }

    // Get chapters for a specific book as StateFlow
    fun getChaptersForBook(bookId: Int): StateFlow<List<Chapter>> {
        return chapterRepository.getChaptersForBook(bookId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = emptyList()
            )
    }

    // Get a specific book by ID as StateFlow
    fun getBookById(bookId: Int): StateFlow<Book?> {
        return bookRepository.getBookById(bookId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = null
            )
    }

    // Get a specific chapter by ID as StateFlow
    fun getChapterById(chapterId: Int): StateFlow<Chapter?> {
        return chapterRepository.getChapterById(chapterId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = null
            )
    }

    // Load chapter content from HTML file path
    // FIXED: Improved HTML parsing to remove <style>, <script>, and HTML comments
    fun loadChapterContent(chapter: Chapter): StateFlow<String> {
        val chapterId = chapter.chapterId
        Log.d(TAG, "Loading content for chapter ID: $chapterId, title: ${chapter.chapterTitle}")

        // Return cached content if available
        chapterContentCache[chapterId]?.let { cachedContent ->
            Log.d(TAG, "Returning cached content for chapter $chapterId")
            return flowOf(cachedContent).stateIn(
                scope = viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = cachedContent
            )
        }

        // Check if file path is valid
        val filePath = chapter.htmlFilePath
        if (filePath.isNullOrBlank()) {
            val errorMsg = "Chapter file path is missing for chapter $chapterId"
            Log.e(TAG, errorMsg)
            chapterContentCache[chapterId] = errorMsg
            return flowOf(errorMsg).stateIn(
                scope = viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = errorMsg
            )
        }

        Log.d(TAG, "Loading chapter content from: $filePath")

        // Load content from file in background
        val contentFlow = flow {
            val content = withContext(Dispatchers.IO) {
                try {
                    val file = File(filePath)
                    if (!file.exists()) {
                        "Chapter file not found at: $filePath"
                    } else if (!file.isFile) {
                        "Chapter path is not a file: $filePath"
                    } else if (!file.canRead()) {
                        "Cannot read chapter file: $filePath"
                    } else {
                        // Read HTML file and extract text content
                        var htmlContent = file.readText(charset = Charsets.UTF_8)

                        // FIXED: Remove <style> blocks completely (includes content inside)
                        // This prevents CSS from appearing in the text
                        // Reference: https://stackoverflow.com/questions/1732348/regex-match-open-tags-except-xhtml-self-contained-tags
                        htmlContent = htmlContent.replace(Regex("<style[^>]*>.*?</style>", RegexOption.DOT_MATCHES_ALL), "")

                        // FIXED: Remove <script> blocks completely
                        htmlContent = htmlContent.replace(Regex("<script[^>]*>.*?</script>", RegexOption.DOT_MATCHES_ALL), "")

                        // Remove HTML comments
                        htmlContent = htmlContent.replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")

                        // Remove all HTML tags
                        htmlContent = htmlContent.replace(Regex("<[^>]+>"), "")

                        // Decode HTML entities
                        htmlContent = htmlContent
                            .replace(Regex("&amp;"), "&")
                            .replace(Regex("&lt;"), "<")
                            .replace(Regex("&gt;"), ">")
                            .replace(Regex("&quot;"), "\"")
                            .replace(Regex("&apos;"), "'")
                            .replace(Regex("&nbsp;"), " ")
                            .replace(Regex("&#\\d+;"), " ")

                        // Clean up excessive whitespace
                        htmlContent = htmlContent.replace(Regex("\\s+"), " ")
                        htmlContent.trim()
                    }
                } catch (e: java.io.FileNotFoundException) {
                    val errorMsg = "File not found: ${e.message}"
                    Log.e(TAG, errorMsg, e)
                    errorMsg
                } catch (e: java.io.IOException) {
                    val errorMsg = "IO Error reading file: ${e.message}"
                    Log.e(TAG, errorMsg, e)
                    errorMsg
                } catch (e: SecurityException) {
                    val errorMsg = "Permission denied: ${e.message}"
                    Log.e(TAG, errorMsg, e)
                    errorMsg
                } catch (e: Exception) {
                    val errorMsg = "Error loading chapter: ${e.javaClass.simpleName} - ${e.message}"
                    Log.e(TAG, errorMsg, e)
                    errorMsg
                }
            }

            // Cache the content
            chapterContentCache[chapterId] = content
            Log.d(TAG, "Successfully loaded and cached content for chapter $chapterId (${content.length} chars)")
            emit(content)
        }

        return contentFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = context.getString(R.string.loading_placeholder)
        )
    }

    fun updateUrlInput(newUrl: String) {
        urlInput = newUrl
    }

    fun downloadBook() {
        if (urlInput.isNotBlank()) {
            isDownloading = true
            downloadMessage = context.getString(R.string.download_starting)
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    // STEP 1: DOWNLOAD
                    withContext(Dispatchers.Main) {
                        downloadMessage = context.getString(R.string.download_step_1)
                    }

                    val bookName = "Downloaded_Book_${System.currentTimeMillis()}"
                    val bookFolder = fileRepository.createBookFolder(bookName)
                    val zipFileName = "book.zip"
                    val destinationFile = File(bookFolder, zipFileName)
                    val (downloadSuccess, errorMessage) = fileRepository.downloadFile(
                        urlInput,
                        destinationFile
                    )

                    if (!downloadSuccess) {
                        withContext(Dispatchers.Main) {
                            downloadMessage = context.getString(R.string.download_error_failed, errorMessage)
                            isDownloading = false
                        }
                        return@launch
                    }

                    withContext(Dispatchers.Main) {
                        downloadMessage = context.getString(R.string.download_step_1_complete, (destinationFile.length() / 1024).toInt())
                    }

                    // STEP 2: UNZIP
                    withContext(Dispatchers.Main) {
                        downloadMessage += "\n${context.getString(R.string.download_step_2)}"
                    }

                    val unzipSuccess = fileRepository.unzipBook(destinationFile, "extracted")
                    if (!unzipSuccess) {
                        withContext(Dispatchers.Main) {
                            downloadMessage += "\n${context.getString(R.string.download_error_unzip_failed)}"
                            isDownloading = false
                        }
                        return@launch
                    }

                    val extractedFolder = File(bookFolder, "extracted")
                    withContext(Dispatchers.Main) {
                        downloadMessage += "\n${context.getString(R.string.download_step_2_complete)}"
                    }

                    // STEP 3: PARSE AND SAVE TO DATABASE
                    withContext(Dispatchers.Main) {
                        downloadMessage += "\n${context.getString(R.string.download_step_3)}"
                    }

                    // Use parseAndSaveBook which handles parsing and saving
                    val bookId = bookParsingRepository.parseAndSaveBook(
                        extractedFolder.absolutePath,
                        urlInput
                    )

                    if (bookId == null) {
                        withContext(Dispatchers.Main) {
                            downloadMessage += "\n${context.getString(R.string.download_error_parsing_failed)}"
                            isDownloading = false
                        }
                        return@launch
                    }

                    withContext(Dispatchers.Main) {
                        downloadMessage += "\n${context.getString(R.string.download_step_3_complete, bookId)}"
                    }

                    withContext(Dispatchers.Main) {
                        downloadMessage += "\n${context.getString(R.string.download_step_4_complete)}\n\n${context.getString(R.string.download_success)}"
                        isDownloading = false
                        urlInput = "" // Clear the URL input
                    }

                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        downloadMessage = context.getString(
                            R.string.download_error_generic,
                            e.message ?: "Unknown error"
                        )
                        isDownloading = false
                    }

                    e.printStackTrace()
                }
            }
        } else {
            downloadMessage = context.getString(R.string.download_error_invalid_url)
        }
    }

    fun clearMessage() {
        downloadMessage = ""
    }

    fun selectedBook(bookId: Int) {
        selectedBookId = bookId
    }

    // FIXED: New function to update book's last accessed date when clicked
    // This updates the book record in the database with the current date
    // Reference: https://developer.android.com/reference/java/text/SimpleDateFormat
    fun updateBookLastAccessed(bookId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val book = bookRepository.getBookById(bookId).first()
                if (book != null) {
                    val currentDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                    val updatedBook = book.copy(dateLastAccessed = currentDate)
                    bookRepository.update(updatedBook)
                    Log.d(TAG, "Updated book $bookId last accessed date to $currentDate")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error updating book last accessed date: ${e.message}", e)
            }
        }
    }

    fun toggleTocImmersiveMode() {
        isTocImmersiveMode = !isTocImmersiveMode
    }

    fun updateTocImmersiveMode(enabled: Boolean) {
        isTocImmersiveMode = enabled
    }

    // These functions for book reader
    fun toggleReadingImmersiveMode() {
        isReadingImmersiveMode = !isReadingImmersiveMode
    }

    fun updateReadingImmersiveMode(enabled: Boolean) {
        isReadingImmersiveMode = enabled
    }

    fun updateCurrentChapterIndex(index: Int) {
        currentChapterIndex = index
    }

    // FIXED: New functions to handle chapter scroll position persistence
    // Reference: https://developer.android.com/jetpack/compose/gestures
    fun saveChapterScrollPosition(chapterId: Int, scrollPosition: Int) {
        chapterScrollPositionCache[chapterId] = scrollPosition
        Log.d(TAG, "Saved scroll position $scrollPosition for chapter $chapterId")
    }

    fun getChapterScrollPosition(chapterId: Int): Int {
        return chapterScrollPositionCache[chapterId] ?: 0
    }

    // Get chapter index in book's chapter list (synchronous version - use with caution)
    // Note: This is a suspend function that should be called from a coroutine context
    suspend fun getChapterIndexInBook(bookId: Int, chapterId: Int): Int {
        val chapters = chapterRepository.getChaptersForBook(bookId).first()
        return chapters.indexOfFirst { it.chapterId == chapterId }.coerceAtLeast(0)
    }

    // Useful methods for Search
    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun performSearch() {
        if (searchQuery.isBlank()) {
            searchResults = emptyList()
            return
        }

        isSearching = true
        hasSearched = true
        val query = searchQuery.lowercase()
        val results = mutableListOf<SearchResult>()
        viewModelScope.launch {
            selectedBookId?.let { bookId ->
                val chapters = chapterRepository.getChaptersForBook(bookId).first()
                chapters.forEach { chapter ->
                    if (chapter.chapterTitle.lowercase().contains(query)) {
                        results.add(
                            SearchResult(
                                chapterId = chapter.chapterId,
                                chapterTitle = chapter.chapterTitle,
                                snippet = "...${chapter.chapterTitle}...",
                                position = chapter.chapterNumber
                            )
                        )
                    }
                }
                searchResults = results
                isSearching = false
            }
        }
    }

    fun clearSearch() {
        searchQuery = ""
        searchResults = emptyList()
        hasSearched = false
    }

    // Test function for unzipping downloaded books
    fun testUnzipBook() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    isUnzipping = true
                    unzipMessage = context.getString(R.string.unzip_searching)
                }

                // Find the first ZIP file in the downloads folder
                val tempFile = fileRepository.createFile("books", "temp")
                val downloadsFolder = tempFile.parentFile ?: return@launch
                val zipFiles = downloadsFolder.walkTopDown()
                    .filter { it.isFile && it.extension.equals("zip", ignoreCase = true) }
                    .toList()

                if (zipFiles.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        unzipMessage = context.getString(R.string.unzip_no_files_found)
                        isUnzipping = false
                    }
                    return@launch
                }

                val zipFile = zipFiles.first()
                withContext(Dispatchers.Main) {
                    unzipMessage = context.getString(R.string.unzip_found_zipping, zipFile.name)
                }

                val success = fileRepository.unzipBook(zipFile, "extracted")
                withContext(Dispatchers.Main) {
                    if (success) {
                        val extractedFolder = File(zipFile.parentFile, "extracted")
                        val fileCount = extractedFolder.walkTopDown().count { it.isFile }
                        unzipMessage = context.getString(R.string.unzip_success, zipFile.name) + "\n${context.getString(R.string.files_extracted, fileCount)}"
                    } else {
                        unzipMessage = context.getString(R.string.unzip_failed, zipFile.name)
                    }
                    isUnzipping = false
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    unzipMessage = context.getString(R.string.unzip_error, e.message ?: "Unknown error")
                    isUnzipping = false
                }

                e.printStackTrace()
            }
        }
    }
}
/*
Sources:
- ViewModel architecture: https://developer.android.com/topic/libraries/architecture/viewmodel
- MutableStateMap for caching: https://kotlinlang.org/docs/reference/mutable-map.html
- Kotlin coroutines for background operations: https://developer.android.com/kotlin/coroutines
- Saving and restoring scroll position: https://developer.android.com/guide/topics/ui/look-and-feel/themes/material
- MutableStateMapOf: https://stackoverflow.com/questions/75604668/initialize-mutablestatemapof-variable-with-a-for-loop-in-kotlin
*/

