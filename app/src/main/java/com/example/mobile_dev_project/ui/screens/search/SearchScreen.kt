package com.example.mobile_dev_project.ui.screens.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import com.example.mobile_dev_project.ui.data_classes.SearchResult

/**
 * Search screen
 * -Contains a TextField for searching content within a currently displayed book
 * - Displays the search results
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchViewModel: BookReaderViewModel = viewModel(),
    onNavigateToChapter: (chapterId: Int) -> Unit = {}
) {
    // Triggers focus on an specific element
    //Reference for focus requester: https://developer.android.com/develop/ui/compose/touch-input/focus/change-focus-behavior#:~:text=kt-,Request%20keyboard%20focus%20with%20FocusRequester,it%20%7D%2C%20modifier%20=%20Modifier.
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.search_title),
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(dimensionResource(id = R.dimen.padding_medium))
        ) {
            // Search a TextField
            // Contains a TextField that allows a user to search for content
            // Within the currently displayed book
            OutlinedTextField(
                value = searchViewModel.searchQuery,
                onValueChange = { searchViewModel.updateSearchQuery(it) },
                label = {
                    Text(
                        text = stringResource(id = R.string.search_title),
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.search_placeholder),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(id = R.string.search_button),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchViewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchViewModel.clearSearch() }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = stringResource(id = R.string.clear_search),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            //Search button
            Button(
                onClick = { searchViewModel.performSearch() },
                enabled = searchViewModel.searchQuery.isNotBlank() && !searchViewModel.isSearching,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (searchViewModel.isSearching) {
                    // Reference for Circular Progress Indicator
                    CircularProgressIndicator(
                        modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size)),
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.padding_small)))

                    Text(
                        text = stringResource(id = R.string.searching),
                        style = MaterialTheme.typography.labelLarge
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size))
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.padding_small)))
                    Text(
                        text = stringResource(id = R.string.search_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Search results
            if (searchViewModel.searchQuery.isNotEmpty() && !searchViewModel.isSearching) {
                if (searchViewModel.searchResults.isEmpty()) {
                    // No results message is search resutls is empty
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor =  MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(id = R.dimen.padding_large)),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_large)),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))
                            Text(
                                text = stringResource(id = R.string.no_results),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    // Result count
                    Text(
                        text = stringResource(
                            id = R.string.search_results,
                            searchViewModel.searchResults.size
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Results List
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(searchViewModel.searchResults) { result ->
                            SearchResultItem(
                                result = result,
                                onResultClick = {
                                    // When you click on the item of a search result
                                    // it navigates to the chapter containing the result
                                    onNavigateToChapter(result.chapterId)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual search result item composable
 * Uses cards
 */
@Composable
fun SearchResultItem(
    result: SearchResult,
    onResultClick: () -> Unit
) {
    Card(
        onClick = onResultClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(id = R.dimen.surface_elevation)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(id = R.dimen.search_results_height))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Chapter title here
                Text(
                    text = result.chapterTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))

                // Search snippet
                Text(
                    text = result.snippet,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.padding_small)))

            // Position badge
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
                tonalElevation = dimensionResource(id = R.dimen.surface_elevation)
            ) {
                Text(
                    text = result.position.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(id = R.dimen.padding_small),
                        vertical = dimensionResource(id = R.dimen.padding_small)
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SearchScreenPreview() {
    AppTheme {
        SearchScreen()
    }
}

