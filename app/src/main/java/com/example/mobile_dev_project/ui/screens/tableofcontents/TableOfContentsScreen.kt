package com.example.mobile_dev_project.ui.screens.tableofcontents

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.material3.AlertDialogDefaults.containerColor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel

/**
 * Table of Contents Screen FOR MILESTONE 1
 * - Lists chapters of the selected book
 * - Allows navigation to Reading screen
 * - Implements immersive mode toggle on tap
 * - FIXED: Updates book's last accessed date when clicked
 *
 * Source: Week 4 Navigation lab, Material 3 documentation
 * Immersive mode reference: https://developer.android.com/develop/ui/views/layout/immersive
 * Last accessed date reference: https://developer.android.com/reference/java/text/SimpleDateFormat
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableOfContentsScreen(
    bookId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToReading: (chapterId: Int) -> Unit,
    tocViewModel: BookReaderViewModel,
    //pass immersive callback in your navigation host, this makes nav bar disappear
    onImmersiveModeChange: (Boolean) -> Unit
) {
    // Sets the selected book
    LaunchedEffect(bookId) {
        tocViewModel.selectedBook(bookId)
        // FIXED: Update the book's last accessed date when TOC is opened
        tocViewModel.updateBookLastAccessed(bookId)
    }

    // Collect chapters from StateFlow
    val chaptersStateFlow = remember(bookId) {
        tocViewModel.getChaptersForBook(bookId)
    }

    val chapters by chaptersStateFlow.collectAsStateWithLifecycle()

    // Collect book from StateFlow
    val bookStateFlow = remember(bookId) {
        tocViewModel.getBookById(bookId)
    }

    val book by bookStateFlow.collectAsStateWithLifecycle()

    // Immersive mode state
    val isImmersive = tocViewModel.isTocImmersiveMode

    // When Compose thinks immersive changes, notify activity to update compat controller
    LaunchedEffect(isImmersive) {
        onImmersiveModeChange(isImmersive)
    }

    Scaffold(
        topBar = {
            // Hide top bar in immersive mode - Milestone 1 Requirement III
            if (!isImmersive) {
                TopAppBar(
                    // Title if null defaults to just Table of Contents, should be 1 line only
                    title = {
                        Text(
                            text = book?.title
                                ?: stringResource(id = R.string.table_of_contents_title),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        // Sets the color to the main surface color of my theme
                        containerColor = MaterialTheme.colorScheme.surface,
                        // Anything on top of surfaces like text icons, on a surface colored background
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    navigationIcon = {
                        // Navigates back on Click
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = stringResource(id = R.string.navigate_back),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        // Box should handle tap for immersive mode
        // When tapped app should enter immersive mode
        Box(
            modifier = Modifier
                .fillMaxSize()
                // If not immersive applys the padding from Scaffold otherwise applies empty padding values
                // to compensate for the hidden system bars for the box to fill the entire screen
                .padding(if (!isImmersive) paddingValues else PaddingValues())
                .clickable {
                    // Toggles immersive mode on tap
                    tocViewModel.toggleTocImmersiveMode()
                }
        ) {
            if (chapters.isEmpty()) {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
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
                        text = stringResource(id = R.string.no_chapters_message),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Chapter list with Lazy Column
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(dimensionResource(id = R.dimen.padding_medium)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
                ) {
                    items(chapters, key = { it.chapterId }) { chapter ->
                        ChapterItem(
                            chapter = chapter,
                            onChapterClick = {
                                // Navigates to reading screen where the chapter is tapped
                                // FIXED: Update book last accessed date when chapter is clicked
                                tocViewModel.updateBookLastAccessed(bookId)
                                onNavigateToReading(chapter.chapterId)
                            }
                        )
                    }
                }
            }

            // Immersive mode hint, to show when not in immersive mode
            if (!isImmersive && chapters.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(dimensionResource(id = R.dimen.padding_medium))
                ) {
                    Text(
                        text = stringResource(id = R.string.immersive_mode_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(id = R.dimen.padding_medium),
                            vertical = dimensionResource(id = R.dimen.padding_small)
                        )
                    )
                }
            }
        }
    }
}

/**
 * Individual chapter item in table of contents
 * Uses Card with Surface
 * Source: Material 3 Card documentation
 */

@Composable
fun ChapterItem(
    chapter: Chapter,
    onChapterClick: () -> Unit
) {
    Card(
        onClick = onChapterClick,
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
            // Chapter number badge in emphasis
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small,
                tonalElevation = dimensionResource(id = R.dimen.surface_elevation)
            ) {
                Text(
                    text = chapter.chapterNumber.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(id = R.dimen.padding_medium),
                        vertical = dimensionResource(id = R.dimen.padding_small)
                    )
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.padding_medium)))

            // Chapter title
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = chapter.chapterTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = stringResource(id = R.string.tap_to_read),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
