package com.example.mobile_dev_project.ui.screens.download

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel

@OptIn(ExperimentalMaterial3Api::class) // Something compose told me to add for TopAppBar
@Composable
fun DownloadScreen(
    onNavigateBack: () -> Unit,
    downloadViewModel: BookReaderViewModel = viewModel()
) {
    // Scaffold with TopAppBar for back navigation - Week 4 Navigation lab
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.download_screen_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.navigate_back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            // Instructions text
            Text(
                text = stringResource(id = R.string.download_instructions),
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_medium))
            )

            // URL Input Field - using OutlinedTextField from Week 2 labs
            OutlinedTextField(
                value = downloadViewModel.urlInput,
                onValueChange = { downloadViewModel.updateUrlInput(it) },
                label = { Text(stringResource(id = R.string.url_input_label)) },
                placeholder = { Text(stringResource(id = R.string.url_input_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Download Button - using Button composable from Week 2 labs
            Button(
                onClick = { downloadViewModel.downloadBook() },
                enabled = !downloadViewModel.isDownloading && downloadViewModel.urlInput.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (downloadViewModel.isDownloading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(dimensionResource(id = R.dimen.progress_indicator_size))
                    )
                } else {
                    Text(stringResource(id = R.string.download_button))
                }
            }

            // Download Status Message
            if (downloadViewModel.downloadMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = downloadViewModel.downloadMessage,
                        modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
                    )
                }

                // Clear message after delay
                LaunchedEffect(downloadViewModel.downloadMessage) {
                    delay(3000)
                    downloadViewModel.clearMessage()
                }
            }

            // Helper text
            Text(
                text = stringResource(id = R.string.download_help_text),
                modifier = Modifier.padding(top = dimensionResource(id = R.dimen.padding_large))
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DownloadScreenPreview() {
    DownloadScreen(
        onNavigateBack = { }
    )
}
