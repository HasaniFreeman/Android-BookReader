package com.example.mobile_dev_project.data.util

import android.content.Context
import java.io.File

/**
 * Android implementation of DownloadsDirectoryProvider.
 * Uses app-specific external storage for downloads.
 */
class AndroidDownloadsDirectoryProvider(
    private val context: Context
) : DownloadsDirectoryProvider {
    override fun getDownloadsDirectory(): File {
        // Use app-specific external storage directory
        return context.getExternalFilesDir(null) ?: context.filesDir
    }
}




