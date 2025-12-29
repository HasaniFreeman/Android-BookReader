package com.example.mobile_dev_project.ui.screens.bookselection

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import java.io.File

/**
 * Book Selection Screen
 * When using clicks TOC from navigation without selecting a book
 * Displays list of all books to choose from before showing Table of Contents
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookSelectionScreen(
    onBookSelected: (Int) -> Unit,
    viewModel: BookReaderViewModel
) {
    // Collect books from StateFlow
    val booksState = viewModel.books.collectAsStateWithLifecycle()
    val books = booksState.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.select_book_title),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        if (books.isEmpty()) {
            // Empty state
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(dimensionResource(id = R.dimen.padding_large)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_large)),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))
                Text(
                    text = stringResource(id = R.string.no_books_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // If not empty show the book list
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(dimensionResource(id = R.dimen.padding_medium))
            ) {
                Text(
                    text = stringResource(id = R.string.select_book_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_medium))
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(books, key = { it.bookId }) { book ->
                        BookSelectionItem(
                            book = book,
                            onClick = { onBookSelected(book.bookId) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual book list in the selection list
 * Uses Cards
 */
@Composable
fun BookSelectionItem(
    book: Book,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    
    // Load cover image from file path using Coil, with fallback to default drawable
    val imageModel = if (!book.coverImagePath.isNullOrBlank()) {
        // Load from file path if available
        ImageRequest.Builder(context)
            .data(File(book.coverImagePath))
            .crossfade(true)
            .error(R.drawable.default_book)
            .placeholder(R.drawable.default_book)
            .build()
    } else {
        // Fallback to default drawable if no cover image path
        ImageRequest.Builder(context)
            .data(R.drawable.default_book)
            .build()
    }
    
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(id = R.dimen.surface_elevation)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(id = R.dimen.chapter_item_height))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail for the book using Coil
            AsyncImage(
                model = imageModel,
                contentDescription = book.title,
                modifier = Modifier
                    .size(dimensionResource(id = R.dimen.book_cover_size))
                    .padding(end = dimensionResource(id = R.dimen.padding_medium)),
                contentScale = ContentScale.Crop
            )

            // INFO ABOUT THE BOOK
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}





