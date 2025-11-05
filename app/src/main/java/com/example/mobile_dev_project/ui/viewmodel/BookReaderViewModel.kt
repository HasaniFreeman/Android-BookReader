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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log
import java.io.File
import javax.inject.Inject
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository


@HiltViewModel
class BookReaderViewModel @Inject constructor(
    private val fileRepository: FileRepository,
    private val bookParsingRepository: BookParsingRepository,
    private val bookRepository: BookRepository,
    private val chapterRepository: ChapterRepository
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

    // Immersive mode state for TOC screen
    var isTocImmersiveMode by mutableStateOf(false)

    // Reading Screen support
    var isReadingImmersiveMode by mutableStateOf(false)
    var currentChapterIndex by mutableStateOf(0)

    // Cache for chapter content (chapterId -> content)
    private val chapterContentCache = mutableStateMapOf<Int, String>()
    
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
                        val htmlContent = file.readText(charset = Charsets.UTF_8)
                        // Simple HTML to plain text extraction (can be improved)
                        htmlContent
                            .replace(Regex("<[^>]+>"), "") // Remove HTML tags
                            .replace(Regex("&nbsp;"), " ")
                            .replace(Regex("&amp;"), "&")
                            .replace(Regex("&lt;"), "<")
                            .replace(Regex("&gt;"), ">")
                            .replace(Regex("&quot;"), "\"")
                            .replace(Regex("&#39;"), "'")
                            .trim()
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
            initialValue = "Loading..."
        )
    }

    init {
        // Load sample books for milestone 1
//        bookList = listOf(
//            Book(1, "Pride and Prejudice", "Jane Austen", R.drawable.default_book, "2025-10-01"),
//            Book(
//                2,
//                "The Great Gatsby",
//                "F. Scott Fitzgerald",
//                R.drawable.default_book,
//                "2025-09-28"
//            ),
//            Book(3, "To Kill a Mockingbird", "Harper Lee", R.drawable.default_book, "2025-09-25")
//        )
//
//        fun lipsum(n: Int) = List(n) {
//            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " +
//                    "Praesent volutpat, sapien in interdum sagittis, justo quam feugiat risus, " +
//                    "ac feugiat augue erat id augue. Suspendisse potenti.\n"
//        }.joinToString("\n")
//
//        // Sample Chapters for milestone 1
//        chaptersList = listOf(
//            // Pride and Prejudice chapters
//            Chapter(1, 1, 1, "Chapter 1: Price and Prejudice 1", content = lipsum(20)),
//            Chapter(2, 1, 2, "Chapter 2: Price and Prejudice 2", content = lipsum(18)),
//            Chapter(3, 1, 3, "Chapter 3: Price and Prejudice 3", content = lipsum(24)),
//            Chapter(4, 1, 4, "Chapter 4: Price and Prejudice 4", content = lipsum(16)),
//            Chapter(5, 1, 5, "Chapter 5: Price and Prejudice 5", content = lipsum(22)),
//            // The Great Gatsby chapters
//            Chapter(6, 2, 1, "Chapter 1: Gatsby 1", content = lipsum(20)),
//            Chapter(7, 2, 2, "Chapter 2: Gatsby 2", content = lipsum(18)),
//            Chapter(8, 2, 3, "Chapter 3: Gatsby 3", content = lipsum(24)),
//            Chapter(9, 2, 4, "Chapter 4: Gatsby 4", content = lipsum(16)),
//            // To Kill a Mockingbird chapters
//            Chapter(10, 3, 1, "Chapter 1: Bird 1", content = lipsum(20)),
//            Chapter(11, 3, 2, "Chapter 2: Bird 2", content = lipsum(18)),
//            Chapter(12, 3, 3, "Chapter 3: Bird 3", content = lipsum(24))
//        )
//    }

        fun updateUrlInput(newUrl: String) {
            urlInput = newUrl
        }

        fun downloadBook() {
            if (urlInput.isNotBlank()) {
                isDownloading = true
                downloadMessage = "Starting download..."


                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        // STEP 1: DOWNLOAD
                        withContext(Dispatchers.Main) {
                            downloadMessage = "Step 1/4: Downloading book..."
                        }

                        val bookName = "Downloaded_Book_${System.currentTimeMillis()}"
                        val bookFolder = fileRepository.createBookFolder(bookName)
                        val zipFileName = "book.zip"
                        val destinationFile = File(bookFolder, zipFileName)

                        val (downloadSuccess, errorMessage) = fileRepository.downloadFile(urlInput, destinationFile)

                        if (!downloadSuccess) {
                            withContext(Dispatchers.Main) {
                                downloadMessage = "ERROR: Download failed.\nReason: $errorMessage\n\nPlease check the URL and try again."
                                isDownloading = false
                            }
                            return@launch
                        }

                        withContext(Dispatchers.Main) {
                            downloadMessage =
                                "Step 1/4: ✓ Download complete (${destinationFile.length() / 1024} KB)"
                        }

                        // STEP 2: UNZIP
                        withContext(Dispatchers.Main) {
                            downloadMessage += "\nStep 2/4: Unzipping files..."
                        }

                        val unzipSuccess = fileRepository.unzipBook(destinationFile, "extracted")

                        if (!unzipSuccess) {
                            withContext(Dispatchers.Main) {
                                downloadMessage += "\nERROR: Unzip failed"
                                isDownloading = false
                            }
                            return@launch
                        }

                        val extractedFolder = File(bookFolder, "extracted")
                        withContext(Dispatchers.Main) {
                            downloadMessage += "\nStep 2/4: ✓ Unzip complete"
                        }

                        // STEP 3: PARSE AND SAVE TO DATABASE
                        withContext(Dispatchers.Main) {
                            downloadMessage += "\nStep 3/4: Parsing book content and saving to database..."
                        }

                        // Use parseAndSaveBook which handles parsing and saving
                        val bookId = bookParsingRepository.parseAndSaveBook(
                            extractedFolder.absolutePath,
                            urlInput
                        )

                        if (bookId == null) {
                            withContext(Dispatchers.Main) {
                                downloadMessage += "\nERROR: Parsing and saving failed"
                                isDownloading = false
                            }
                            return@launch
                        }

                        withContext(Dispatchers.Main) {
                            downloadMessage += "\nStep 3/4: ✓ Parsed and saved book to database (ID: $bookId)"
                        }

                        withContext(Dispatchers.Main) {
                            downloadMessage += "\nStep 4/4: ✓ Complete!\n\n✓ SUCCESS! Book added to library"
                            isDownloading = false
                            urlInput = "" // Clear the URL input
                        }

                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            downloadMessage =
                                "ERROR: ${e.message}\n${e.stackTraceToString().take(200)}"
                            isDownloading = false
                        }
                        e.printStackTrace()
                    }
                }
            } else {
                downloadMessage = "Please enter a valid URL"
            }
        }


        fun clearMessage() {
            downloadMessage = ""
        }


        fun selectedBook(bookId: Int) {
            selectedBookId = bookId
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

    // Get chapter index in book's chapter list (synchronous version - use with caution)
    // Note: This is a suspend function that should be called from a coroutine context
    suspend fun getChapterIndexInBook(bookId: Int, chapterId: Int): Int {
        val chapters = chapterRepository.getChaptersForBook(bookId).first()
        return chapters.indexOfFirst { it.chapterId == chapterId }.coerceAtLeast(0)
    }

//    fun getChapterContent(chapterId: Int): String {
//        return getChapterById(chapterId)?.content ?: ""
//    }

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
            }
            searchResults = results
            isSearching = false
        }

        fun clearSearch() {
            searchQuery = ""
            searchResults = emptyList()
        }

    // Test function for unzipping downloaded books
    fun testUnzipBook() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    isUnzipping = true
                    unzipMessage = "Searching for downloaded ZIP files..."
                }

                // Find the first ZIP file in the downloads folder
                val tempFile = fileRepository.createFile("books", "temp")
                val downloadsFolder = tempFile.parentFile ?: return@launch
                val zipFiles = downloadsFolder.walkTopDown()
                    .filter { it.isFile && it.extension.equals("zip", ignoreCase = true) }
                    .toList()

                if (zipFiles.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        unzipMessage = "ERROR: No ZIP files found in downloads folder"
                        isUnzipping = false
                    }
                    return@launch
                }

                val zipFile = zipFiles.first()
                withContext(Dispatchers.Main) {
                    unzipMessage = "Found ZIP: ${zipFile.name}\nUnzipping..."
                }

                val success = fileRepository.unzipBook(zipFile, "extracted")

                withContext(Dispatchers.Main) {
                    if (success) {
                        val extractedFolder = File(zipFile.parentFile, "extracted")
                        val fileCount = extractedFolder.walkTopDown().count { it.isFile }
                        unzipMessage = "SUCCESS: Unzipped ${zipFile.name}\nFiles extracted: $fileCount"
                    } else {
                        unzipMessage = "ERROR: Failed to unzip ${zipFile.name}"
                    }
                    isUnzipping = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    unzipMessage = "ERROR: ${e.message}"
                    isUnzipping = false
                }
                e.printStackTrace()
            }
        }
    }
}
