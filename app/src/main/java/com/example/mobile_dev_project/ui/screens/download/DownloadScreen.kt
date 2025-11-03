package com.example.mobile_dev_project.ui.screens.download

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel

@Composable
fun DownloadScreen(
    viewModel: BookReaderViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
)
 {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Download Book",
            style = MaterialTheme.typography.headlineSmall
        )

        // URL Input TextField
        TextField(
            value = viewModel.urlInput,
            onValueChange = { viewModel.updateUrlInput(it) },
            label = { Text("Enter Book ZIP URL") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.isDownloading,
            placeholder = { Text("https://example.com/book.zip") }
        )

        // Download Button
        Button(
            onClick = { viewModel.downloadBook() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.isDownloading
        ) {
            Text(if (viewModel.isDownloading) "Downloading..." else "Download")
        }

        // Status Message
        if (viewModel.downloadMessage.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (viewModel.downloadMessage.contains("complete", ignoreCase = true))
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    viewModel.downloadMessage,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Progress Indicator (if downloading)
        if (viewModel.isDownloading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        
        // TEST: Unzip Button (for testing unzip functionality)
        Divider(modifier = Modifier.padding(vertical = 8.dp))
        Text(
            "TEST: Unzip Downloaded File",
            style = MaterialTheme.typography.titleSmall
        )
        Button(
            onClick = { viewModel.testUnzipBook() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.isDownloading && !viewModel.isUnzipping,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text(if (viewModel.isUnzipping) "Unzipping..." else "Test Unzip")
        }
        
        // Unzip Status Message
        if (viewModel.unzipMessage.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (viewModel.unzipMessage.contains("SUCCESS", ignoreCase = true))
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    viewModel.unzipMessage,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        
        if (viewModel.isUnzipping) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        
        // Back Button
        Button(
            onClick = onNavigateBack,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            enabled = !viewModel.isDownloading && !viewModel.isUnzipping
        ) {
            Text("Back")
        }
    }
 }
