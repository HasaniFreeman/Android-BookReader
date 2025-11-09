package com.example.mobile_dev_project.data.util

import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Unit tests for UnzipUtils
 * Tests the core unzipping functionality without Android dependencies
 */
class UnzipUtilsTest {

    private lateinit var testDir: File
    private lateinit var zipFile: File
    private lateinit var extractDir: File

    @Before
    fun setUp() {
        // Create temporary directory for tests
        testDir = File(System.getProperty("java.io.tmpdir"), "unzip_test_${System.currentTimeMillis()}")
        testDir.mkdirs()
        
        zipFile = File(testDir, "test.zip")
        extractDir = File(testDir, "extracted")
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
    fun unzip_singleFile_extractsCorrectly() {
        // Given: A ZIP file with a single text file
        val testContent = "Hello, World!"
        createTestZipFile(zipFile, mapOf("test.txt" to testContent))

        // When: Unzipping the file
        UnzipUtils.unzip(zipFile, extractDir.absolutePath)

        // Then: The file should be extracted with correct content
        val extractedFile = File(extractDir, "test.txt")
        assertTrue("Extracted file should exist", extractedFile.exists())
        assertEquals("File content should match", testContent, extractedFile.readText())
    }

    @Test
    fun unzip_multipleFiles_extractsAllFiles() {
        // Given: A ZIP file with multiple files
        val entries = mapOf(
            "file1.txt" to "Content 1",
            "file2.txt" to "Content 2",
            "file3.txt" to "Content 3"
        )
        createTestZipFile(zipFile, entries)

        // When: Unzipping the file
        UnzipUtils.unzip(zipFile, extractDir.absolutePath)

        // Then: All files should be extracted
        entries.forEach { (fileName, expectedContent) ->
            val extractedFile = File(extractDir, fileName)
            assertTrue("File $fileName should exist", extractedFile.exists())
            assertEquals("Content of $fileName should match", expectedContent, extractedFile.readText())
        }
    }

    @Test
    fun unzip_nestedDirectories_createsDirectoryStructure() {
        // Given: A ZIP file with nested directories
        val entries = mapOf(
            "folder1/file1.txt" to "File 1 content",
            "folder1/subfolder/file2.txt" to "File 2 content",
            "folder2/file3.txt" to "File 3 content"
        )
        createTestZipFile(zipFile, entries)

        // When: Unzipping the file
        UnzipUtils.unzip(zipFile, extractDir.absolutePath)

        // Then: Directory structure should be created
        val file1 = File(extractDir, "folder1/file1.txt")
        val file2 = File(extractDir, "folder1/subfolder/file2.txt")
        val file3 = File(extractDir, "folder2/file3.txt")

        assertTrue("Nested file 1 should exist", file1.exists())
        assertTrue("Deeply nested file 2 should exist", file2.exists())
        assertTrue("Nested file 3 should exist", file3.exists())
        assertEquals("File 1 content", file1.readText())
        assertEquals("File 2 content", file2.readText())
        assertEquals("File 3 content", file3.readText())
    }

    @Test
    fun unzip_emptyDirectories_createsDirectories() {
        // Given: A ZIP file with empty directories
        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            // Add an empty directory entry
            val entry = ZipEntry("emptyDir/")
            zos.putNextEntry(entry)
            zos.closeEntry()
        }

        // When: Unzipping the file
        UnzipUtils.unzip(zipFile, extractDir.absolutePath)

        // Then: Empty directory should be created
        val emptyDir = File(extractDir, "emptyDir")
        assertTrue("Empty directory should exist", emptyDir.exists())
        assertTrue("Should be a directory", emptyDir.isDirectory)
    }

    @Test
    fun unzip_destinationDirectory_createdIfNotExists() {
        // Given: A ZIP file and a non-existent destination directory
        val nonExistentDir = File(testDir, "new_extract_dir")
        assertFalse("Destination should not exist initially", nonExistentDir.exists())
        
        createTestZipFile(zipFile, mapOf("test.txt" to "content"))

        // When: Unzipping to non-existent directory
        UnzipUtils.unzip(zipFile, nonExistentDir.absolutePath)

        // Then: Directory should be created
        assertTrue("Destination directory should be created", nonExistentDir.exists())
        val extractedFile = File(nonExistentDir, "test.txt")
        assertTrue("File should be extracted", extractedFile.exists())
    }

    @Test
    fun unzip_largeFile_handlesCorrectly() {
        // Given: A ZIP file with a large file (simulate large content)
        val largeContent = "A".repeat(10000) // 10KB of data
        createTestZipFile(zipFile, mapOf("large.txt" to largeContent))

        // When: Unzipping the file
        UnzipUtils.unzip(zipFile, extractDir.absolutePath)

        // Then: Large file should be extracted correctly
        val extractedFile = File(extractDir, "large.txt")
        assertTrue("Large file should exist", extractedFile.exists())
        assertEquals("File size should match", largeContent.length, extractedFile.readText().length)
    }

    @Test
    fun unzip_specialCharactersInFilename_handlesCorrectly() {
        // Given: A ZIP file with special characters in filename
        val entries = mapOf(
            "file with spaces.txt" to "Content with spaces",
            "file-with-dashes.txt" to "Content with dashes",
            "file_with_underscores.txt" to "Content with underscores"
        )
        createTestZipFile(zipFile, entries)

        // When: Unzipping the file
        UnzipUtils.unzip(zipFile, extractDir.absolutePath)

        // Then: Files with special characters should be extracted
        entries.forEach { (fileName, expectedContent) ->
            val extractedFile = File(extractDir, fileName)
            assertTrue("File '$fileName' should exist", extractedFile.exists())
            assertEquals("Content should match", expectedContent, extractedFile.readText())
        }
    }

    @Test(expected = java.io.IOException::class)
    fun unzip_invalidZipFile_throwsIOException() {
        // Given: A file that is not a valid ZIP
        zipFile.writeText("This is not a ZIP file")

        // When/Then: Unzipping should throw IOException
        UnzipUtils.unzip(zipFile, extractDir.absolutePath)
    }

    @Test(expected = java.io.IOException::class)
    fun unzip_nonexistentZipFile_throwsIOException() {
        // Given: A non-existent ZIP file
        val nonExistentZip = File(testDir, "nonexistent.zip")

        // When/Then: Unzipping should throw IOException
        UnzipUtils.unzip(nonExistentZip, extractDir.absolutePath)
    }
}

