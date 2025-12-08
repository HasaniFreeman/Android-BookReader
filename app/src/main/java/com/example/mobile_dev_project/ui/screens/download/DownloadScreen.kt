package com.example.mobile_dev_project.ui.screens.download

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mobile_dev_project.R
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
            stringResource(R.string.download_screen_title),
            style = MaterialTheme.typography.headlineSmall
        )

        // URL Input TextField
        TextField(
            value = viewModel.urlInput,
            onValueChange = { viewModel.updateUrlInput(it) },
            label = { Text(stringResource(R.string.url_input_label_zip)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.isDownloading,
            placeholder = { Text(stringResource(R.string.url_input_placeholder_example)) }
        )

        // Download Button
        Button(
            onClick = { viewModel.downloadBook() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.isDownloading
        ) {
            Text(if (viewModel.isDownloading) stringResource(R.string.downloading) else stringResource(R.string.download_button))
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
            Text(stringResource(R.string.back))
        }
    }
 }
