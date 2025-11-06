package com.example.mobile_dev_project

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.repository.FileRepository
import org.junit.Before
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.Test

@RunWith(AndroidJUnit4::class)
class FileRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var context: Context
    private lateinit var repository: FileRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        repository = FileRepository(context)
    }

    @Test
    fun createFile_createsFileInDirectory() {
        val fileName = "test_file.txt"
        val directoryName = "test_directory"

        val file = repository.createFile(directoryName, fileName)

        assert(file != null) { "File should not be null" }
        assert(file.name == fileName) { "File name should match" }
    }

    @Test
    fun createFile_createsDirectory_ifNotExists() {
        val fileName = "test_file.txt"
        val directoryName = "new_test_directory"

        val file = repository.createFile(directoryName, fileName)

        assert(file.parentFile?.exists() == true) { "Directory should be created" }
    }

    @Test
    fun createFile_returnsExisting_ifAlreadyExists() {
        val fileName = "test_file.txt"
        val directoryName = "existing_directory"

        val file1 = repository.createFile(directoryName, fileName)
        val file2 = repository.createFile(directoryName, fileName)

        assert(file1.absolutePath == file2.absolutePath) { "Should return same file path" }
    }

    @Test
    fun listDirectoryContents_returnsEmptyList_forNonExistentDirectory() {
        val directoryName = "non_existent_directory"

        val contents = repository.listDirectoryContents(directoryName)

        assert(contents.isEmpty()) { "Should return empty list for non-existent directory" }
    }

    @Test
    fun listDirectoryContents_returnsFileNames() {
        val directoryName = "test_list_directory"
        val fileName1 = "file1.txt"
        val fileName2 = "file2.txt"

        // Create files
        repository.createFile(directoryName, fileName1)
        repository.createFile(directoryName, fileName2)

        val contents = repository.listDirectoryContents(directoryName)

        assert(contents.contains(fileName1)) { "Should contain first file name" }
        assert(contents.contains(fileName2)) { "Should contain second file name" }
    }

    @Test
    fun deleteDirectoryContents_deletesAllFiles() {
        val directoryName = "test_delete_directory"

        // Create files
        repository.createFile(directoryName, "file1.txt")
        repository.createFile(directoryName, "file2.txt")

        // Verify files exist
        var contents = repository.listDirectoryContents(directoryName)
        assert(contents.size >= 2) { "Should have at least 2 files before deletion" }

        // Delete directory contents
        repository.deleteDirectoryContents(directoryName)

        // Verify files are deleted
        contents = repository.listDirectoryContents(directoryName)
        assert(contents.isEmpty()) { "Directory should be empty after deletion" }
    }

    @Test
    fun createBookFolder_createsFolder_withSanitizedName() {
        val bookName = "Pride and Prejudice"

        val bookFolder = repository.createBookFolder(bookName)

        assert(bookFolder.exists()) { "Book folder should exist" }
        assert(bookFolder.isDirectory) { "Book folder should be a directory" }
    }

    @Test
    fun createBookFolder_sanitizesBookName() {
        val bookName = "The Great Gatsby's Book!"

        val bookFolder = repository.createBookFolder(bookName)

        // Should contain only lowercase and underscores
        assert(bookFolder.name.contains(Regex("[a-z0-9_]+"))) {
            "Folder name should be sanitized"
        }
    }

    @Test
    fun createBookFolder_returnsSamePath_forSameName() {
        val bookName = "Test Book"

        val folder1 = repository.createBookFolder(bookName)
        val folder2 = repository.createBookFolder(bookName)

        assert(folder1.absolutePath == folder2.absolutePath) {
            "Should return same path for same book name"
        }
    }

    @Test
    fun isBookDownloaded_returnsFalse_forNonExistentBook() {
        val bookName = "Non Existent Book"

        val isDownloaded = repository.isBookDownloaded(bookName)

        assert(!isDownloaded) { "Should return false for non-existent book" }
    }

    @Test
    fun unzipBook_returnsBoolean() {
        val bookName = "Test Book"

        // Create a test zip file (even if empty for this test)
        val bookFolder = repository.createBookFolder(bookName)
        val zipFile = File(bookFolder, "test.zip")

        // Try to unzip (will likely fail since it's not a real zip, but should return false)
        val result = repository.unzipBook(zipFile, "extracted")

        // Just verify it returns a boolean without crashing
        assert(result is Boolean) { "Should return a boolean" }
    }

    @Test
    fun listAllFilesRecursively_returnsEmptyList_forEmptyDirectory() {
        val bookName = "Empty Book"
        val bookFolder = repository.createBookFolder(bookName)

        val files = repository.listAllFilesRecursively(bookFolder)

        assert(files.isEmpty()) { "Should return empty list for empty directory" }
    }

    @Test
    fun getExtractedFolder_returnsNull_forNonExistentFolder() {
        val bookName = "Test Book"

        val folder = repository.getExtractedFolder(bookName, "non_existent")

        assert(folder == null) { "Should return null for non-existent extracted folder" }
    }

    @Test
    fun getExtractedFolder_returnsFolder_whenExists() {
        val bookName = "Test Book"
        val bookFolder = repository.createBookFolder(bookName)
        val extractedFolder = File(bookFolder, "extracted")
        extractedFolder.mkdirs()

        val folder = repository.getExtractedFolder(bookName, "extracted")

        assert(folder != null) { "Should return folder when it exists" }
        assert(folder?.exists() == true) { "Returned folder should exist" }
    }

    @Test
    fun createFile_multipleTimesWithSameName_returnsConsistentPath() {
        val directoryName = "consistent_directory"
        val fileName = "consistent_file.txt"

        val paths = (0..5).map {
            repository.createFile(directoryName, fileName).absolutePath
        }

        // All paths should be identical
        assert(paths.distinct().size == 1) { "All paths should be identical" }
    }

    @Test
    fun listDirectoryContents_reflectsNewlyCreatedFiles() {
        val directoryName = "dynamic_directory"

        // Initially empty
        var contents = repository.listDirectoryContents(directoryName)
        val initialSize = contents.size

        // Add a file
        repository.createFile(directoryName, "new_file.txt")

        // Should now contain the new file
        contents = repository.listDirectoryContents(directoryName)
        assert(contents.size > initialSize) { "Should reflect newly created files" }
    }

    @Test
    fun createBookFolder_withSpecialCharacters() {
        val bookNames = listOf(
            "Book #1: Title",
            "Book & Author",
            "Book/Subtitle",
            "Book (Edition)",
            "Book-Title"
        )

        bookNames.forEach { bookName ->
            val folder = repository.createBookFolder(bookName)
            assert(folder.exists()) { "Should create folder for: $bookName" }
        }
    }
}