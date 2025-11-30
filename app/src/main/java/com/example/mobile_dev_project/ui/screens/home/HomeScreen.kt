package com.example.mobile_dev_project.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.data.entities.Book
import java.io.File

@Composable
fun HomeScreen(
    onNavigateToDownload: () -> Unit,
    // Navigates to toc screen when a book is clicked
    onBookClick: (Int) -> Unit = {},
    viewModel: BookReaderViewModel
) {
    val books by viewModel.books.collectAsState()
    val isDownloading = viewModel.isDownloading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(id = R.dimen.padding_medium)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Logo - using Image composable from Week 2-3 labs
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = stringResource(id = R.string.app_logo_description),
            modifier = Modifier
                .size(dimensionResource(id = R.dimen.logo_size))
                .padding(bottom = dimensionResource(id = R.dimen.padding_large))
                .testTag("app_logo"),
            contentScale = ContentScale.Fit
        )

        // App Description - using Text composable with theme typography
        Text(
            text = stringResource(id = R.string.app_description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_large))
        )

        // Bookshelf Section
        Text(
            text = stringResource(id = R.string.my_bookshelf),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_medium))
        )

        // Book List - using LazyRow for horizontal scrolling as taught in Week 3
        if (books.isEmpty()) {
            Text(
                text = stringResource(id = R.string.no_books_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                modifier = Modifier
                    .padding(bottom = dimensionResource(id = R.dimen.padding_large))
                    .testTag("books_list")
            ) {
                items(books) { book ->
                    BookCard(
                        book = book,
                        onClick = {
                            onBookClick(book.bookId)
                        },
                    )
                }
            }
        }

        // Add New Book Button - using Button composable with theme colors
        Button(
            onClick = onNavigateToDownload,
            enabled = !isDownloading,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(id = R.dimen.padding_medium))
                .testTag("add_new_book_button")
        ) {
            Text(
                text = stringResource(id = R.string.add_new_book),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun BookCard(
    book: Book,
    onClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val imageModel = if (!book.coverImagePath.isNullOrBlank()) {
        ImageRequest.Builder(context)
            .data(File(book.coverImagePath))
            .crossfade(true)
            .build()
    } else {
        ImageRequest.Builder(context)
            .data(R.drawable.default_book)
            .build()
    }

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .width(dimensionResource(id = R.dimen.book_card_width))
            .height(dimensionResource(id = R.dimen.book_card_height))
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_small)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Book Cover Image
            AsyncImage(
                model = imageModel,
                contentDescription = book.title,
                placeholder = painterResource(id = R.drawable.default_book),
                error = painterResource(id = R.drawable.default_book),
                modifier = Modifier
                    .size(dimensionResource(id = R.dimen.book_cover_size))
                    .padding(bottom = dimensionResource(id = R.dimen.padding_small)),
                contentScale = ContentScale.Crop
            )

            // Book Title
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2
            )

            // Last Accessed Date
            Text(
                text = stringResource(
                    id = R.string.last_accessed,
                    book.dateLastAccessed ?: "N/A"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

