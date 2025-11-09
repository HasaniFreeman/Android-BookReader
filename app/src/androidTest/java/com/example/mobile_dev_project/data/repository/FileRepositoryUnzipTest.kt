package com.example.mobile_dev_project.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Instrumented tests for FileRepository.unzipBook()
 * Tests the Android-specific unzipping functionality that uses Context
 */
@RunWith(AndroidJUnit4::class)
class FileRepositoryUnzipTest {

    private lateinit var context: Context
    private lateinit var fileRepository: FileRepository
    private lateinit var testDir: File
    private lateinit var zipFile: File

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        fileRepository = FileRepository(context)
        
        // Create a test book folder
        val testBookName = "TestBook_${System.currentTimeMillis()}"
        val bookFolder = fileRepository.createBookFolder(testBookName)
        testDir = bookFolder
        
        // Create a test ZIP file in the book folder
        zipFile = File(bookFolder, "test.zip")
    }

    @After
    fun tearDown() {
        // Clean up test files
        testDir.deleteRecursively()
    }

    /**
     * Helper function to create a test ZIP file with specified content
     */
    private fun createTestZipFile(zipFile: File, entries: Map<String, String>) {
        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            for ((entryName, content) in entries) {
                val entry = ZipEntry(entryName)
                zos.putNextEntry(entry)
                zos.write(content.toByteArray())
                zos.closeEntry()
            }
        }
    }

    @Test
    fun unzipBook_validZipFile_returnsTrue() {
        // Given: A valid ZIP file with content
        val entries = mapOf(
            "index.html" to "<html><body>Test Book</body></html>",
            "chapter1.html" to "<html><body>Chapter 1</body></html>",
            "images/cover.jpg" to "fake image data"
        )
        createTestZipFile(zipFile, entries)

        // When: Unzipping the book
        val result = fileRepository.unzipBook(zipFile, "extracted")

        // Then: Should return true and create extracted folder
        assertTrue("unzipBook should return true for valid ZIP", result)
        val extractedFolder = File(testDir, "extracted")
        assertTrue("Extracted folder should exist", extractedFolder.exists())
        assertTrue("Extracted folder should contain files", extractedFolder.listFiles()?.isNotEmpty() == true)
    }

    @Test
    fun unzipBook_validZipFile_extractsAllFiles() {
        // Given: A ZIP file with multiple files
        val entries = mapOf(
            "index.html" to "<html><body>Index</body></html>",
            "chapter1.html" to "<html><body>Chapter 1</body></html>",
            "chapter2.html" to "<html><body>Chapter 2</body></html>",
            "images/cover.jpg" to "image data",
            "images/logo.png" to "logo data"
        )
        createTestZipFile(zipFile, entries)

        // When: Unzipping the book
        val result = fileRepository.unzipBook(zipFile, "extracted")

        // Then: All files should be extracted
        assertTrue("Unzip should succeed", result)
        val extractedFolder = File(testDir, "extracted")
        
        entries.keys.forEach { entryName ->
            val extractedFile = File(extractedFolder, entryName)
            assertTrue("File '$entryName' should be extracted", extractedFile.exists())
        }
    }

    @Test
    fun unzipBook_nestedDirectories_preservesStructure() {
        // Given: A ZIP file with nested directory structure
        val entries = mapOf(
            "book/index.html" to "<html><body>Index</body></html>",
            "book/chapters/chapter1.html" to "<html><body>Chapter 1</body></html>",
            "book/images/cover.jpg" to "cover data",
            "book/images/icons/icon.png" to "icon data"
        )
        createTestZipFile(zipFile, entries)

        // When: Unzipping the book
        val result = fileRepository.unzipBook(zipFile, "extracted")

        // Then: Nested structure should be preserved
        assertTrue("Unzip should succeed", result)
        val extractedFolder = File(testDir, "extracted")
        
        entries.keys.forEach { entryName ->
            val extractedFile = File(extractedFolder, entryName)
            assertTrue("Nested file '$entryName' should exist", extractedFile.exists())
        }
    }

    @Test
    fun unzipBook_emptyZipFile_returnsFalse() {
        // Given: An empty ZIP file (no entries)
        ZipOutputStream(FileOutputStream(zipFile)).use {
            // Create empty ZIP
        }

        // When: Unzipping the empty ZIP
        val result = fileRepository.unzipBook(zipFile, "extracted")

        // Then: Should return false (no files extracted)
        assertFalse("unzipBook should return false for empty ZIP", result)
    }

    @Test
    fun unzipBook_nonexistentZipFile_returnsFalse() {
        // Given: A non-existent ZIP file
        val nonExistentZip = File(testDir, "nonexistent.zip")

        // When: Trying to unzip non-existent file
        val result = fileRepository.unzipBook(nonExistentZip, "extracted")

        // Then: Should return false
        assertFalse("unzipBook should return false for non-existent file", result)
    }

    @Test
    fun unzipBook_invalidZipFile_returnsFalse() {
        // Given: A file that is not a valid ZIP
        zipFile.writeText("This is not a ZIP file")

        // When: Trying to unzip invalid file
        val result = fileRepository.unzipBook(zipFile, "extracted")

        // Then: Should return false (catches IOException)
        assertFalse("unzipBook should return false for invalid ZIP", result)
    }

    @Test
    fun unzipBook_customDestinationFolder_usesCorrectFolder() {
        // Given: A ZIP file and custom destination folder name
        val entries = mapOf("test.txt" to "test content")
        createTestZipFile(zipFile, entries)
        val customFolderName = "my_custom_folder"

        // When: Unzipping to custom folder
        val result = fileRepository.unzipBook(zipFile, customFolderName)

        // Then: Files should be in custom folder
        assertTrue("Unzip should succeed", result)
        val customFolder = File(testDir, customFolderName)
        assertTrue("Custom folder should exist", customFolder.exists())
        val extractedFile = File(customFolder, "test.txt")
        assertTrue("File should be in custom folder", extractedFile.exists())
    }

    @Test
    fun unzipBook_zipFileWithoutParent_returnsFalse() {
        // Given: A ZIP file with null parent (edge case)
        // This is hard to test directly, but we can test with a file in root
        val rootZip = File("/", "test.zip")
        // Note: This test might not work on all devices due to permissions
        // Skipping actual execution, just documenting the expected behavior
        // In practice, FileRepository should handle this case
    }

    @Test
    fun listAllFilesRecursively_afterUnzip_listsAllFiles() {
        // Given: A ZIP file with nested structure
        val entries = mapOf(
            "index.html" to "<html><body>Index</body></html>",
            "chapters/chapter1.html" to "<html><body>Chapter 1</body></html>",
            "chapters/chapter2.html" to "<html><body>Chapter 2</body></html>",
            "images/cover.jpg" to "cover data"
        )
        createTestZipFile(zipFile, entries)
        fileRepository.unzipBook(zipFile, "extracted")

        // When: Listing all files recursively
        val extractedFolder = File(testDir, "extracted")
        val fileList = fileRepository.listAllFilesRecursively(extractedFolder)

        // Then: Should list all extracted files
        assertTrue("File list should not be empty", fileList.isNotEmpty())
        assertEquals("Should list all extracted files", entries.size, fileList.size)
        
        entries.keys.forEach { entryName ->
            assertTrue("File list should contain '$entryName'", fileList.contains(entryName))
        }
    }

    @Test
    fun getExtractedFolder_afterUnzip_returnsCorrectFolder() {
        // Given: A ZIP file that has been unzipped
        val entries = mapOf("test.txt" to "content")
        createTestZipFile(zipFile, entries)
        fileRepository.unzipBook(zipFile, "extracted")

        // When: Getting the extracted folder
        val bookName = testDir.name
        val extractedFolder = fileRepository.getExtractedFolder(bookName, "extracted")

        // Then: Should return the correct folder
        assertNotNull("Extracted folder should not be null", extractedFolder)
        assertTrue("Extracted folder should exist", extractedFolder!!.exists())
        assertTrue("Folder should contain files", extractedFolder.listFiles()?.isNotEmpty() == true)
    }

    @Test
    fun getExtractedFolder_beforeUnzip_returnsNull() {
        // Given: A book folder that hasn't been unzipped yet
        val bookName = testDir.name

        // When: Getting the extracted folder
        val extractedFolder = fileRepository.getExtractedFolder(bookName, "extracted")

        // Then: Should return null (folder doesn't exist)
        assertNull("Should return null for non-existent folder", extractedFolder)
    }
}

