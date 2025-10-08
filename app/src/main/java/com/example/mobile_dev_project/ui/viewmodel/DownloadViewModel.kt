package com.example.mobile_dev_project.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class DownloadViewModel : ViewModel() {
    // State for URL input - using mutableStateOf as taught in Week 5
    var urlInput by mutableStateOf("")

    var isDownloading by mutableStateOf(false)

    var downloadMessage by mutableStateOf("")

    fun updateUrlInput(newUrl: String) {
        urlInput = newUrl
    }

    fun downloadBook() {
        // For Milestone 1, just show placeholder functionality
        if (urlInput.isNotBlank()) {
            isDownloading = true
            downloadMessage = "Downloading will be done in future milestones, for nwo just imagine it downloads"
            // Reset downloading state after showing message
            isDownloading = false
        } else {
            downloadMessage = "Please enter a valid URL"
        }
    }

    fun clearMessage() {
        downloadMessage = ""
    }
}

