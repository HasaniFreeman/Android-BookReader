package com.example.mobile_dev_project.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import com.example.mobile_dev_project.ui.viewmodel.Book

@Composable
fun HomeScreen(
    onNavigateToDownload: () -> Unit,
    homeViewModel: BookReaderViewModel = viewModel()
) {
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
                .padding(bottom = dimensionResource(id = R.dimen.padding_large)),
            contentScale = ContentScale.Fit
        )

        // App Description - using Text composable
        Text(
            text = stringResource(id = R.string.app_description),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_large))
        )

        // Bookshelf Section
        Text(
            text = stringResource(id = R.string.my_bookshelf),
            modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_medium))
        )

        // Book List - using LazyRow for horizontal scrolling as taught in Week 3
        if (homeViewModel.bookList.isEmpty()) {
            Text(
                text = stringResource(id = R.string.no_books_message),
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_large))
            ) {
                items(homeViewModel.bookList) { book ->
                    BookCard(book = book)
                }
            }
        }

        // Add New Book Button - using Button composable from Week 2 labs
        Button(
            onClick = onNavigateToDownload,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(id = R.dimen.padding_medium))
        ) {
            Text(text = stringResource(id = R.string.add_new_book))
        }
    }
}

@Composable
fun BookCard(book: Book) {
    Card(
        modifier = Modifier
            .width(dimensionResource(id = R.dimen.book_card_width))
            .height(dimensionResource(id = R.dimen.book_card_height))
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_small)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Book Cover Image
            Image(
                painter = painterResource(id = book.coverImageRes),
                contentDescription = book.title,
                modifier = Modifier
                    .size(dimensionResource(id = R.dimen.book_cover_size))
                    .padding(bottom = dimensionResource(id = R.dimen.padding_small)),
                contentScale = ContentScale.Crop
            )

            // Book Title
            Text(
                text = book.title,
                textAlign = TextAlign.Center,
                maxLines = 2
            )

            // Last Accessed Date
            Text(
                text = stringResource(id = R.string.last_accessed, book.lastAccessedDate),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(
        onNavigateToDownload = { }
    )
}
