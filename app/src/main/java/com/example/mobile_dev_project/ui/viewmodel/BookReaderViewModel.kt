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
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.ui.data_classes.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import com.example.mobile_dev_project.data.entities.ReadingProgress
import kotlinx.coroutines.flow.firstOrNull
import java.time.Instant


@HiltViewModel
class BookReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val fileRepository: FileRepository,
    private val chapterRepository: ChapterRepository,
    private val readingProgressRepository: ReadingProgressRepository,
    private val bookParsingRepository: BookParsingRepository
) : ViewModel() {

    // Observe the books from the database using Flow
    var bookList: Flow<List<Book>> = bookRepository.allBooks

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

                    val downloadSuccess = fileRepository.downloadFile(urlInput, destinationFile)

                    if (!downloadSuccess) {
                        withContext(Dispatchers.Main) {
                            downloadMessage = "ERROR: Download failed. Please check the URL."
                            isDownloading = false
                        }
                        return@launch
                    }

                    withContext(Dispatchers.Main) {
                        downloadMessage = "Step 1/4: ✓ Download complete (${destinationFile.length() / 1024} KB)"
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

                    // STEP 3: PARSE
                    withContext(Dispatchers.Main) {
                        downloadMessage += "\nStep 3/4: Parsing book content..."
                    }

                    val parsedBook = bookParsingRepository.parseBook(
                        extractedFolder.absolutePath,
                        bookFolder.absolutePath
                    )

                    if (parsedBook == null) {
                        withContext(Dispatchers.Main) {
                            downloadMessage += "\nERROR: Parsing failed"
                            isDownloading = false
                        }
                        return@launch
                    }

                    withContext(Dispatchers.Main) {
                        downloadMessage += "\nStep 3/4: ✓ Parsed ${parsedBook.chapters.size} chapters"
                    }

                    // STEP 4: SAVE TO DATABASE
                    withContext(Dispatchers.Main) {
                        downloadMessage += "\nStep 4/4: Saving to database..."
                    }

                    // Create Book entity with current timestamp
                    val book = Book(
                        title = parsedBook.title,
                        author = parsedBook.author,
                        coverImagePath = parsedBook.coverImagePath,
                        dateAdded = System.currentTimeMillis().toString(),
                        dateLastAccessed = System.currentTimeMillis().toString(),
                        folderPath = bookFolder.absolutePath,
                        sourceUrl = urlInput
                    )

                    // Insert book and get the generated ID
                    bookRepository.insert(book)

                    // Get the inserted book to retrieve its ID
                    val insertedBook = bookRepository.getBookById(book.bookId)
                    var bookId = 0
                    insertedBook.collect { foundBook ->
                        if (foundBook != null) {
                            bookId = foundBook.bookId
                        }
                    }

                    // Convert ParsedChapters to Chapter entities and insert
                    val chapters = parsedBook.chapters.map { parsedChapter ->
                        Chapter(
                            bookId = bookId,
                            chapterNumber = parsedChapter.chapterNumber,
                            chapterTitle = parsedChapter.title,
                            htmlFilePath = parsedChapter.htmlFilePath
                        )
                    }

                    chapterRepository.insertAll(chapters)

                    // Create initial reading progress
                    val readingProgress = ReadingProgress(
                        bookId = bookId,
                        chapterId = chapters.firstOrNull()?.chapterId ?: 0,
                        scrollPosition = 0,
                        lastUpdated = System.currentTimeMillis().toString()
                    )
                    readingProgressRepository.insert(readingProgress)

                    withContext(Dispatchers.Main) {
                        downloadMessage += "\nStep 4/4: ✓ Saved to database\n\n✓ SUCCESS! Book added to library"
                        isDownloading = false
                        urlInput = "" // Clear the URL input
                    }

                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        downloadMessage = "ERROR: ${e.message}\n${e.stackTraceToString().take(200)}"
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
        return chaptersList.find { it.chapterId == chapterId }
    }

    fun getChapterIndexInBook(bookId: Int, chapterId: Int): Int {
        return getChaptersForBook(bookId).indexOfFirst { it.chapterId == chapterId }.coerceAtLeast(0)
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

        selectedBookId?.let { bookId ->
            val chapters = getChaptersForBook(bookId)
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

    // Get a book by ID
    suspend fun getBookById(bookId: Int): Book? {
        return bookList.firstOrNull()?.find { it.bookId == bookId }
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
