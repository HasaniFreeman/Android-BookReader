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
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.SearchViewModel
import com.example.mobile_dev_project.ui.data_classes.SearchResult
import androidx.compose.ui.platform.testTag

/**
 * Search screen
 * - Contains a TextField for searching content within a currently displayed book
 * - Displays the search results with context-rich snippets
 * - Uses SearchViewModel for architectural consistency
 * - FIXED: Now passes search query and position when navigating to reading screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel = hiltViewModel(),
    onNavigateToChapter: (chapterId: Int, searchQuery: String, searchPosition: Int) -> Unit = { _, _, _ -> }
) {
    // Triggers focus on the search field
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
            // Search TextField
            OutlinedTextField(
                value = searchViewModel.searchQuery,
                onValueChange = { searchViewModel.updateSearchQuery(it) },
                label = {
                    Text(
                        text = stringResource(id = R.string.search_title),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("TopBarTitle")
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
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("SearchIcon")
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

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))

            // Search button
            Button(
                onClick = { searchViewModel.performSearch() },
                enabled = searchViewModel.searchQuery.isNotBlank() && !searchViewModel.isSearching,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("SearchButton")
            ) {
                if (searchViewModel.isSearching) {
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

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))

            // Only show results section if search has been performed
            if (searchViewModel.hasSearched && !searchViewModel.isSearching) {
                if (searchViewModel.searchResults.isEmpty()) {
                    // No results message - only shown after a search is performed
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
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
                    // Results List - show result count
                    Text(
                        text = "Found ${searchViewModel.searchResults.size} result(s)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_small))
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(searchViewModel.searchResults) { result ->
                            SearchResultItem(
                                result = result,
                                searchQuery = searchViewModel.searchQuery,
                                onResultClick = {
                                    // FIXED: Pass search query and position when navigating
                                    onNavigateToChapter(
                                        result.chapterId,
                                        searchViewModel.searchQuery,
                                        result.position
                                    )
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
 * Displays chapter title and context snippet
 * FIXED: Now passes search info for highlighting when clicked
 */
@Composable
fun SearchResultItem(
    result: SearchResult,
    searchQuery: String = "",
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
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Chapter title
                Text(
                    text = result.chapterTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))

                // Search snippet with context - shows actual text surrounding the match
                Text(
                    text = result.snippet,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))

                // Show search term found
                if (searchQuery.isNotEmpty()) {
                    Text(
                        text = "\"$searchQuery\" found at position ${result.position}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.padding_small)))

            // Position indicator badge
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
                tonalElevation = dimensionResource(id = R.dimen.surface_elevation)
            ) {
                Text(
                    text = "Pos: ${result.position}",
                    style = MaterialTheme.typography.labelSmall,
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

/*
Sources:
- Compose basics and OutlinedTextField: https://developer.android.com/jetpack/compose/text
- Compose LazyColumn: https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/package-summary
- Compose Button, Snackbar patterns: https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary
- UI logic for conditional display: https://developer.android.com/jetpack/compose/lists
*/