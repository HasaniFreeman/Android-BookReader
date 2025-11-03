package com.example.mobile_dev_project.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.data.repository.ReadingProgressRepository
import com.example.mobile_dev_project.ui.data_classes.Book
import com.example.mobile_dev_project.ui.data_classes.Chapter
import com.example.mobile_dev_project.ui.data_classes.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@HiltViewModel
class BookReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val fileRepository: FileRepository,
    private val chapterRepository: ChapterRepository,
    private val readingProgressRepository: ReadingProgressRepository,
    private val bookParsingRepository: BookParsingRepository
) : ViewModel() {

    // For Home Screen (books list)
    var bookList by mutableStateOf(emptyList<Book>())

    // For Download Screen (url input & message)
    var urlInput by mutableStateOf("")
    var isDownloading by mutableStateOf(false)
    var downloadMessage by mutableStateOf("")
    
    // Test state for unzipping
    var isUnzipping by mutableStateOf(false)
    var unzipMessage by mutableStateOf("")

    // Chapters List for Table of Contents Screen
    private var chaptersList by mutableStateOf(emptyList<Chapter>())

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

    init {
        // Load sample books for milestone 1
        bookList = listOf(
            Book(1, "Pride and Prejudice", "Jane Austen", R.drawable.default_book, "2025-10-01"),
            Book(
                2,
                "The Great Gatsby",
                "F. Scott Fitzgerald",
                R.drawable.default_book,
                "2025-09-28"
            ),
            Book(3, "To Kill a Mockingbird", "Harper Lee", R.drawable.default_book, "2025-09-25")
        )

        fun lipsum(n: Int) = List(n) {
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " +
                    "Praesent volutpat, sapien in interdum sagittis, justo quam feugiat risus, " +
                    "ac feugiat augue erat id augue. Suspendisse potenti.\n"
        }.joinToString("\n")

        // Sample Chapters for milestone 1
        chaptersList = listOf(
            // Pride and Prejudice chapters
            Chapter(1, 1, 1, "Chapter 1: Price and Prejudice 1", content = lipsum(20)),
            Chapter(2, 1, 2, "Chapter 2: Price and Prejudice 2", content = lipsum(18)),
            Chapter(3, 1, 3, "Chapter 3: Price and Prejudice 3", content = lipsum(24)),
            Chapter(4, 1, 4, "Chapter 4: Price and Prejudice 4", content = lipsum(16)),
            Chapter(5, 1, 5, "Chapter 5: Price and Prejudice 5", content = lipsum(22)),
            // The Great Gatsby chapters
            Chapter(6, 2, 1, "Chapter 1: Gatsby 1", content = lipsum(20)),
            Chapter(7, 2, 2, "Chapter 2: Gatsby 2", content = lipsum(18)),
            Chapter(8, 2, 3, "Chapter 3: Gatsby 3", content = lipsum(24)),
            Chapter(9, 2, 4, "Chapter 4: Gatsby 4", content = lipsum(16)),
            // To Kill a Mockingbird chapters
            Chapter(10, 3, 1, "Chapter 1: Bird 1", content = lipsum(20)),
            Chapter(11, 3, 2, "Chapter 2: Bird 2", content = lipsum(18)),
            Chapter(12, 3, 3, "Chapter 3: Bird 3", content = lipsum(24))
        )
    }

    fun updateUrlInput(newUrl: String) {
        urlInput = newUrl
    }

    fun downloadBook() {
        if (urlInput.isNotBlank()) {
            isDownloading = true
            downloadMessage = "Starting download..."

            // Launch in background thread to avoid blocking UI
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    // Create a book folder and download the ZIP
                    val bookFolder = fileRepository.createBookFolder("Downloaded_Book")
                    val zipFileName = "book_${System.currentTimeMillis()}.zip"
                    val destinationFile = File(bookFolder, zipFileName)

                    // Download the file
                    val success = fileRepository.downloadFile(urlInput, destinationFile)

                    // Update UI on main thread
                    withContext(Dispatchers.Main) {
                        if (success) {
                            downloadMessage = "Download complete! Saved to: ${destinationFile.absolutePath}"
                        } else {
                            downloadMessage = "Download failed. Please check the URL."
                        }
                        isDownloading = false
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        downloadMessage = "Error: ${e.message}"
                        isDownloading = false
                    }
                }
            }
        } else {
            downloadMessage = "Please enter a valid URL"
        }
    }

    fun clearMessage() {
        downloadMessage = ""
    }

    // Useful methods for Table of Contents
    fun getChaptersForBook(bookId: Int): List<Chapter> {
        return chaptersList.filter { it.bookId == bookId }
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

    fun getChapterById(chapterId: Int): Chapter? {
        return chaptersList.find { it.id == chapterId }
    }

    fun getChapterIndexInBook(bookId: Int, chapterId: Int): Int {
        return getChaptersForBook(bookId).indexOfFirst { it.id == chapterId }.coerceAtLeast(0)
    }

    fun getChapterContent(chapterId: Int): String {
        return getChapterById(chapterId)?.content ?: ""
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
        val query = searchQuery.lowercase()
        val results = mutableListOf<SearchResult>()

        selectedBookId?.let { bookId ->
            val chapters = getChaptersForBook(bookId)
            chapters.forEach { chapter ->
                if (chapter.title.lowercase().contains(query)) {
                    results.add(
                        SearchResult(
                            chapterId = chapter.id,
                            chapterTitle = chapter.title,
                            snippet = "...${chapter.title}...",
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

    // Get a book by ID
    fun getBookById(bookId: Int): Book? {
        return bookList.find { it.id == bookId }
    }
    
    /**
     * TEST FUNCTION: Test unzipping a downloaded ZIP file.
     * Call this after downloading a book to test the unzip functionality.
     * 
     * Usage:
     * - First download a ZIP file using downloadBook()
     * - Then call this function with the book folder name
     */
    fun testUnzipBook(bookFolderName: String = "Downloaded_Book") {
        isUnzipping = true
        unzipMessage = "Starting unzip test..."
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Get the book folder
                val bookFolder = fileRepository.createBookFolder(bookFolderName)
                
                // Find any ZIP file in the book folder
                val zipFiles = bookFolder.listFiles { _, name -> name.endsWith(".zip", ignoreCase = true) }
                
                if (zipFiles.isNullOrEmpty()) {
                    withContext(Dispatchers.Main) {
                        unzipMessage = "ERROR: No ZIP file found in $bookFolderName folder. Please download a ZIP file first!"
                        isUnzipping = false
                    }
                    return@launch
                }
                
                // Use the first ZIP file found
                val zipFile = zipFiles.first()
                unzipMessage = "Found ZIP: ${zipFile.name} (${zipFile.length() / 1024} KB)"
                
                // Test unzip to a folder called "extracted"
                val success = fileRepository.unzipBook(zipFile, "extracted")
                
                // Check what was extracted
                val extractedFolder = File(bookFolder, "extracted")
                
                // Get all files recursively for verification
                val allExtractedFiles = fileRepository.listAllFilesRecursively(extractedFolder)
                
                withContext(Dispatchers.Main) {
                    if (success && allExtractedFiles.isNotEmpty()) {
                        val fileList = allExtractedFiles.take(15).joinToString("\n") { "  - $it" }
                        val moreFiles = if (allExtractedFiles.size > 15) "\n  ... and ${allExtractedFiles.size - 15} more files" else ""
                        unzipMessage = "SUCCESS! Extracted ${allExtractedFiles.size} file(s):\n$fileList$moreFiles\n\nLocation: ${extractedFolder.absolutePath}"
                    } else {
                        unzipMessage = "ERROR: Unzip failed or extracted folder is empty. Check logcat for details."
                    }
                    isUnzipping = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    unzipMessage = "ERROR: ${e.message}\n${e.stackTrace.take(3).joinToString("\n")}"
                    isUnzipping = false
                }
                e.printStackTrace()
            }
        }
    }
}
