package com.example.mobile_dev_project.data.util

import java.io.File

/**
 * Interface for providing the downloads directory.
 * Allows for dependency injection and testing.
 */
interface DownloadsDirectoryProvider {
    fun getDownloadsDirectory(): File
}




