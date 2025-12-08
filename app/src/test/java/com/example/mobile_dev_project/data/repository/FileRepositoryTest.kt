package com.example.mobile_dev_project.data.repository


import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

private class FakeDownloadsDirectoryProvider(
    private val directory: File
) : com.example.mobile_dev_project.data.util.DownloadsDirectoryProvider {
    override fun getDownloadsDirectory(): File = directory
}

class FileRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var repository: FileRepository
    private lateinit var mockWebServer: MockWebServer

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        repository = FileRepository(FakeDownloadsDirectoryProvider(tempFolder.root))
    }

    @After
    fun teardown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `createFile creates file in specified directory`() {
        val file = repository.createFile("books", "test.txt")

        assertTrue(file.parentFile?.exists() == true)
        assertEquals("test.txt", file.name)
        assertTrue(file.absolutePath.contains("books"))
    }

    @Test
    fun `createFile creates directory if it does not exist`() {
        val file = repository.createFile("new_directory", "file.txt")

        assertTrue(file.parentFile?.exists() == true)
        assertTrue(file.parentFile?.isDirectory == true)
    }

    @Test
    fun `listDirectoryContents returns empty list for nonexistent directory`() {
        val contents = repository.listDirectoryContents("nonexistent")

        assertEquals(0, contents.size)
    }

    @Test
    fun `listDirectoryContents returns file names in directory`() {
        val dir = File(tempFolder.root, "test_dir")
        dir.mkdirs()
        File(dir, "file1.txt").createNewFile()
        File(dir, "file2.txt").createNewFile()
        File(dir, "file3.txt").createNewFile()

        val contents = repository.listDirectoryContents("test_dir")

        assertEquals(3, contents.size)
        assertTrue(contents.contains("file1.txt"))
        assertTrue(contents.contains("file2.txt"))
        assertTrue(contents.contains("file3.txt"))
    }

    @Test
    fun `downloadFile successfully downloads content`() {
        val fileContent = "Test file content"
        mockWebServer.enqueue(MockResponse().setBody(fileContent))

        val file = tempFolder.newFile("download.txt")
        val url = mockWebServer.url("/test.txt").toString()

        val (success, error) = repository.downloadFile(url, file)

        assertTrue(success)
        assertEquals("", error)
        assertTrue(file.exists())
        assertEquals(fileContent, file.readText())
    }

    @Test
    fun `downloadFile handles HTTP error`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(404))

        val file = tempFolder.newFile("download.txt")
        val url = mockWebServer.url("/notfound.txt").toString()

        val (success, error) = repository.downloadFile(url, file)

        assertFalse(success)
        assertTrue(error.contains("404"))
    }

    @Test
    fun `downloadFile handles network error`() {
        val file = tempFolder.newFile("download.txt")
        val invalidUrl = "http://invalid-host-that-does-not-exist.com/file.txt"

        val (success, error) = repository.downloadFile(invalidUrl, file)

        assertFalse(success)
        assertFalse(error.isEmpty())
    }

    @Test
    fun `downloadFile creates parent directories if needed`() {
        val fileContent = "Test content"
        mockWebServer.enqueue(MockResponse().setBody(fileContent))

        val nestedFile = File(tempFolder.root, "deep/nested/path/file.txt")
        val url = mockWebServer.url("/test.txt").toString()

        val (success, error) = repository.downloadFile(url, nestedFile)

        assertTrue(success)
        assertTrue(nestedFile.exists())
        assertTrue(nestedFile.parentFile?.exists() == true)
    }

    @Test
    fun `downloadFile handles redirects`() {
        val fileContent = "Final content"
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(302)
                .addHeader("Location", mockWebServer.url("/redirected.txt"))
        )
        mockWebServer.enqueue(MockResponse().setBody(fileContent))

        val file = tempFolder.newFile("download.txt")
        val url = mockWebServer.url("/original.txt").toString()

        val (success, error) = repository.downloadFile(url, file)

        assertTrue(success)
        assertEquals(fileContent, file.readText())
    }

    @Test
    fun `downloadFile handles large files`() {
        val largeContent = "x".repeat(10000)
        mockWebServer.enqueue(MockResponse().setBody(largeContent))

        val file = tempFolder.newFile("large.txt")
        val url = mockWebServer.url("/large.txt").toString()

        val (success, error) = repository.downloadFile(url, file)

        assertTrue(success)
        assertEquals(largeContent.length.toLong(), file.length())
    }

    @Test
    fun `deleteDirectoryContents removes all files in directory`() {
        val dir = File(tempFolder.root, "to_delete")
        dir.mkdirs()
        File(dir, "file1.txt").createNewFile()
        File(dir, "file2.txt").createNewFile()

        repository.deleteDirectoryContents("to_delete")

        val contents = repository.listDirectoryContents("to_delete")
        assertEquals(0, contents.size)
    }

    @Test
    fun `deleteDirectoryContents handles nonexistent directory`() {
        repository.deleteDirectoryContents("nonexistent")
    }

    @Test
    fun `createBookFolder creates folder with sanitized name`() {
        val folder = repository.createBookFolder("Pride & Prejudice: A Novel!")

        assertTrue(folder.exists())
        assertTrue(folder.isDirectory)
        assertFalse(folder.name.contains("&"))
        assertFalse(folder.name.contains(":"))
        assertFalse(folder.name.contains("!"))
    }

    @Test
    fun `createBookFolder sanitizes multiple special characters`() {
        val folder = repository.createBookFolder("Book @#$% Name *&^")

        assertTrue(folder.exists())
        assertTrue(folder.name.matches(Regex("[a-z0-9_]+")))
    }

    @Test
    fun `createBookFolder handles spaces`() {
        val folder = repository.createBookFolder("My Book Title")

        assertTrue(folder.exists())
        assertFalse(folder.name.contains(" "))
    }

    @Test
    fun `createBookFolder converts to lowercase`() {
        val folder = repository.createBookFolder("UPPERCASE Title")

        assertTrue(folder.exists())
        assertEquals(folder.name, folder.name.lowercase())
    }

    @Test
    fun `createBookFolder handles consecutive underscores`() {
        val folder = repository.createBookFolder("Book___With___Underscores")

        assertTrue(folder.exists())
        assertFalse(folder.name.contains("__"))
    }

    @Test
    fun `createBookFolder reuses existing folder`() {
        val folder1 = repository.createBookFolder("test_book")
        val folder2 = repository.createBookFolder("test_book")

        assertEquals(folder1.absolutePath, folder2.absolutePath)
        assertTrue(folder1.exists())
    }

    @Test
    fun `isBookDownloaded returns false when book not downloaded`() {
        val downloaded = repository.isBookDownloaded("nonexistent_book")

        assertFalse(downloaded)
    }

    @Test
    fun `isBookDownloaded returns true when book exists`() {
        val bookName = "test_book"
        val folder = repository.createBookFolder(bookName)
        val zipFile = File(folder, "${bookName.replace(" ", "_")}.zip")
        zipFile.writeText("fake zip content")

        val downloaded = repository.isBookDownloaded(bookName)

        assertTrue(downloaded)
    }

    @Test
    fun `isBookDownloaded returns false for empty zip file`() {
        val bookName = "empty_book"
        val folder = repository.createBookFolder(bookName)
        val zipFile = File(folder, "${bookName.replace(" ", "_")}.zip")
        zipFile.createNewFile()

        val downloaded = repository.isBookDownloaded(bookName)

        assertFalse(downloaded)
    }

    @Test
    fun `unzipBook extracts zip contents`() {
        val zipFile = createTestZipFile()

        val result = repository.unzipBook(zipFile, "extracted")

        assertTrue(result)
        val extractedDir = File(zipFile.parentFile, "extracted")
        assertTrue(extractedDir.exists())
        assertTrue(File(extractedDir, "test.txt").exists())
    }

    @Test
    fun `unzipBook creates destination directory`() {
        val zipFile = createTestZipFile()

        repository.unzipBook(zipFile, "new_folder")

        val extractedDir = File(zipFile.parentFile, "new_folder")
        assertTrue(extractedDir.exists())
        assertTrue(extractedDir.isDirectory)
    }

    @Test
    fun `unzipBook handles nested directories in zip`() {
        val zipFile = createTestZipWithNestedDirs()

        val result = repository.unzipBook(zipFile, "extracted")

        assertTrue(result)
        val extractedDir = File(zipFile.parentFile, "extracted")
        assertTrue(File(extractedDir, "subfolder/nested.txt").exists())
    }

    @Test
    fun `unzipBook returns false for nonexistent zip file`() {
        val fakeZip = File(tempFolder.root, "nonexistent.zip")

        val result = repository.unzipBook(fakeZip, "extracted")

        assertFalse(result)
    }

    @Test
    fun `listAllFilesRecursively lists all files`() {
        val dir = tempFolder.newFolder("test_dir")
        File(dir, "file1.txt").createNewFile()
        File(dir, "file2.txt").createNewFile()
        val subdir = File(dir, "subdir")
        subdir.mkdirs()
        File(subdir, "file3.txt").createNewFile()

        val files = repository.listAllFilesRecursively(dir)

        assertEquals(3, files.size)
        assertTrue(files.contains("file1.txt"))
        assertTrue(files.contains("file2.txt"))
        assertTrue(files.contains("subdir/file3.txt"))
    }

    @Test
    fun `listAllFilesRecursively returns empty list for empty directory`() {
        val dir = tempFolder.newFolder("empty_dir")

        val files = repository.listAllFilesRecursively(dir)

        assertEquals(0, files.size)
    }

    @Test
    fun `listAllFilesRecursively handles deeply nested directories`() {
        val dir = tempFolder.newFolder("root")
        File(dir, "level1/level2/level3/deep.txt").apply {
            parentFile.mkdirs()
            createNewFile()
        }

        val files = repository.listAllFilesRecursively(dir)

        assertEquals(1, files.size)
        assertTrue(files[0].contains("level1/level2/level3/deep.txt"))
    }

    @Test
    fun `getExtractedFolder returns folder when exists`() {
        val bookName = "test_book"
        val bookFolder = repository.createBookFolder(bookName)
        val extractedFolder = File(bookFolder, "extracted")
        extractedFolder.mkdirs()

        val result = repository.getExtractedFolder(bookName, "extracted")

        assertNotNull(result)
        assertEquals(extractedFolder.absolutePath, result?.absolutePath)
    }

    @Test
    fun `getExtractedFolder returns null when folder does not exist`() {
        val result = repository.getExtractedFolder("nonexistent_book")

        assertNull(result)
    }

    @Test
    fun `getExtractedFolder uses default folder name`() {
        val bookName = "test_book"
        val bookFolder = repository.createBookFolder(bookName)
        val extractedFolder = File(bookFolder, "extracted")
        extractedFolder.mkdirs()

        val result = repository.getExtractedFolder(bookName)

        assertNotNull(result)
        assertTrue(result?.name == "extracted")
    }

    private fun createTestZipFile(): File {
        val zipFile = tempFolder.newFile("test.zip")
        ZipOutputStream(zipFile.outputStream()).use { zip ->
            val entry = ZipEntry("test.txt")
            zip.putNextEntry(entry)
            zip.write("Test content".toByteArray())
            zip.closeEntry()
        }
        return zipFile
    }

    private fun createTestZipWithNestedDirs(): File {
        val zipFile = tempFolder.newFile("nested.zip")
        ZipOutputStream(zipFile.outputStream()).use { zip ->
            val dirEntry = ZipEntry("subfolder/")
            zip.putNextEntry(dirEntry)
            zip.closeEntry()

            val fileEntry = ZipEntry("subfolder/nested.txt")
            zip.putNextEntry(fileEntry)
            zip.write("Nested content".toByteArray())
            zip.closeEntry()
        }
        return zipFile
    }
}