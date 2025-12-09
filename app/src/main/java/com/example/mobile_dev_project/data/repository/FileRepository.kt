package com.example.mobile_dev_project.data.repository

import android.content.Context
import android.os.Environment
import android.util.Log
import com.example.mobile_dev_project.data.util.UnzipUtils
import com.example.mobile_dev_project.data.util.DownloadsDirectoryProvider
import com.example.mobile_dev_project.data.util.AndroidDownloadsDirectoryProvider
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream

/**
 * Repository for handling file system operations for books.
 * Manages folder creation and ZIP file downloads.
 *
 * Follows Mr. Carlton's FileRepository pattern from Week-11 example code.
 */
open class FileRepository(
    private val downloadsDirectoryProvider: DownloadsDirectoryProvider
) {
    constructor(context: Context) : this(AndroidDownloadsDirectoryProvider(context))

    companion object {
        private const val TAG = "FileRepository"
    }

    private fun downloadsRoot(): File {
        val root = downloadsDirectoryProvider.getDownloadsDirectory()
        if (!root.exists()) {
            root.mkdirs()
        }
        return root
    }

    /**
     * Create a file in a specified directory within app-specific storage.
     * Creates the directory if it doesn't exist.
     *
     * @param directoryName Name of the directory (e.g., "books")
     * @param fileName Name of the file (e.g., "pride_and_prejudice.zip")
     * @return File object pointing to the created/existing file
     */
    fun createFile(directoryName: String, fileName: String): File {
        val folder = File(downloadsRoot(), directoryName) // this is how the teacher does it, will confirm with him in person
        if (!folder.exists()) folder.mkdirs()
        return File(folder, fileName)
    }

    /**
     * List all files in a directory.
     *
     * @param directoryName Name of the directory to list
     * @return List of file names in the directory, or empty list if directory doesn't exist
     */
    fun listDirectoryContents(directoryName: String): List<String> {
        val folder = File(downloadsRoot(), directoryName)
        return folder.listFiles()?.map { it.name } ?: emptyList()
    }

    /**
     * Download a file from a URL and save it to the specified File location.
     * Uses OkHttp for network request.
     *
     * @param url The URL to download from
     * @param file The destination File where the download will be saved
     * @return Pair<Boolean, String> where Boolean is success status and String is error message (empty if success)
     */
    open fun downloadFile(url: String, file: File): Pair<Boolean, String> {
        return try {
            Log.d(TAG, "Starting download from: $url")
            Log.d(TAG, "Destination file: ${file.absolutePath}")
            
            // Configure OkHttp client with timeouts and redirect handling
            val client = OkHttpClient.Builder()
                .followRedirects(true)
                .followSslRedirects(true)
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            
            val request = Request.Builder()
                .url(url)
                .addHeader("User-Agent", "Mozilla/5.0 (Android; Mobile) rv:1.0")
                .build()
            
            Log.d(TAG, "Making request to: ${request.url}")
            val response = client.newCall(request).execute()
            
            // Log if URL was redirected
            if (response.request.url.toString() != url) {
                Log.d(TAG, "Request was redirected to: ${response.request.url}")
            }

            Log.d(TAG, "Response code: ${response.code}, message: ${response.message}")

            if (!response.isSuccessful) {
                val errorMsg = "HTTP ${response.code}: ${response.message}"
                Log.e(TAG, "Download failed: $errorMsg")
                return Pair(false, errorMsg)
            }
            
            if (response.body == null) {
                Log.e(TAG, "Download failed: Response body is null")
                return Pair(false, "Response body is null")
            }

            // Ensure parent directory exists
            file.parentFile?.mkdirs()
            
            response.body!!.byteStream().use { inputStream ->
                FileOutputStream(file).use { outputStream ->
                    copyStream(inputStream, outputStream)
                }
            }
            
            // Verify file was actually written and has content
            if (!file.exists()) {
                val errorMsg = "File was not created at ${file.absolutePath}"
                Log.e(TAG, "Download failed: $errorMsg")
                return Pair(false, errorMsg)
            }
            
            val fileSize = file.length()
            if (fileSize == 0L) {
                val errorMsg = "File was created but is empty"
                Log.e(TAG, "Download failed: $errorMsg")
                return Pair(false, errorMsg)
            }
            
            Log.d(TAG, "Download successful: ${fileSize} bytes written to ${file.absolutePath}")
            Pair(true, "")
        } catch (e: IOException) {
            var errorMsg = "IO Error: ${e.message ?: e.javaClass.simpleName}"
            
            // Provide more helpful messages for common network errors
            when {
                e.message?.contains("Unable to resolve host", ignoreCase = true) == true -> {
                    errorMsg = "Cannot connect to the internet or DNS is not working.\n\n" +
                            "Please check:\n" +
                            "1. Your emulator/device has internet access\n" +
                            "2. Try restarting the emulator\n" +
                            "3. Check your computer's internet connection\n" +
                            "4. Try using a physical device if emulator network is not working"
                    Log.e(TAG, "Network/DNS error: ${e.message}", e)
                }
                e.message?.contains("timeout", ignoreCase = true) == true -> {
                    errorMsg = "Connection timeout. The server took too long to respond.\n\nPlease try again."
                    Log.e(TAG, "Timeout error: ${e.message}", e)
                }
                e.message?.contains("failed to connect", ignoreCase = true) == true -> {
                    errorMsg = "Failed to connect to server. Please check your internet connection."
                    Log.e(TAG, "Connection failed: ${e.message}", e)
                }
                else -> {
                    Log.e(TAG, "IO Error: ${e.message}", e)
                }
            }
            
            Pair(false, errorMsg)
        } catch (e: Exception) {
            val errorMsg = "Unexpected error: ${e.message ?: e.javaClass.simpleName}"
            Log.e(TAG, "Download failed: $errorMsg", e)
            Pair(false, errorMsg)
        }
    }

    /**
     * Helper function to copy data from InputStream to FileOutputStream.
     *
     * @param input Source input stream
     * @param output Destination output stream
     */
    private fun copyStream(input: InputStream, output: FileOutputStream) {
        val buffer = ByteArray(1024)
        var length: Int
        while (input.read(buffer).also { length = it } > 0) {
            output.write(buffer, 0, length)
        }
    }

    /**
     * Delete all files in a directory.
     *
     * @param directoryName Name of the directory to clear
     */
    fun deleteDirectoryContents(directoryName: String) {
        val folder = File(downloadsRoot(), directoryName)
        folder.listFiles()?.forEach { it.delete() }
    }

    /**
     * Create a dedicated folder for a book within the "books" directory.
     * Each book gets its own subfolder to keep files organized.
     *
     * @param bookName Name of the book (will be sanitized for folder name)
     * @return File object pointing to the book's folder
     */
    open fun createBookFolder(bookName: String): File {
        val sanitizedName = bookName
            .lowercase()
            .replace(Regex("[^a-z0-9_]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')

        val bookFolder = File(File(downloadsRoot(), "books"), sanitizedName)
        if (!bookFolder.exists()) bookFolder.mkdirs()
        return bookFolder
    }

    /**
     * Check if a book ZIP file already exists.
     *
     * @param bookName Name of the book
     * @return true if the ZIP file exists and has content, false otherwise
     */
    fun isBookDownloaded(bookName: String): Boolean {
        val bookFolder = createBookFolder(bookName)
        val zipFile = File(bookFolder, "${bookName.replace(" ", "_")}.zip")
        return zipFile.exists() && zipFile.length() > 0
    }

    /**
     * TEST FUNCTION: Unzip a downloaded ZIP file to a destination folder.
     * Use this to test the UnzipUtils functionality.
     *
     * @param zipFile The ZIP file to extract
     * @param destinationFolderName Name of the folder to extract to (inside the book's folder)
     * @return true if unzip succeeded, false if failed
     */
    open fun unzipBook(zipFile: File, destinationFolderName: String): Boolean {
        return try {
            // Get the book's folder (parent of zipFile)
            val bookFolder = zipFile.parentFile
            if (bookFolder == null || !zipFile.exists()) {
                return false
            }

            // Create destination folder inside the book's folder
            val destFolder = File(bookFolder, destinationFolderName)
            val destPath = destFolder.absolutePath

            // Call UnzipUtils to extract
            UnzipUtils.unzip(zipFile, destPath)

            // Return true if destination folder exists and has files
            destFolder.exists() && destFolder.listFiles()?.isNotEmpty() == true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * VERIFICATION FUNCTION: Recursively list all files in a directory.
     * Use this to verify extracted files.
     *
     * @param directory The directory to list files from
     * @return List of all file paths (relative to the directory)
     */
    fun listAllFilesRecursively(directory: File): List<String> {
        val fileList = mutableListOf<String>()
        
        fun traverseDir(dir: File, basePath: String = "") {
            val files = dir.listFiles() ?: return
            for (file in files) {
                val relativePath = if (basePath.isEmpty()) file.name else "$basePath/${file.name}"
                if (file.isDirectory) {
                    traverseDir(file, relativePath)
                } else {
                    fileList.add(relativePath)
                }
            }
        }
        
        traverseDir(directory)
        return fileList
    }

    /**
     * Get the extracted folder path for a book.
     * Use this to access the extracted files location.
     *
     * @param bookName Name of the book
     * @param extractedFolderName Name of the extracted folder (default: "extracted")
     * @return File object pointing to the extracted folder, or null if it doesn't exist
     */
    fun getExtractedFolder(bookName: String, extractedFolderName: String = "extracted"): File? {
        val bookFolder = createBookFolder(bookName)
        val extractedFolder = File(bookFolder, extractedFolderName)
        return if (extractedFolder.exists()) extractedFolder else null
    }
}
