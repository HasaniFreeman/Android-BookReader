package com.example.mobile_dev_project.ui.screens.reading

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel

/**
 * Reading Screen - PLACEHOLDER
 * This is a placeholder screen that needs to be implemented by HASANI
 * For now, it just shows a message that the screen is under development
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen(
    chapterId: Int,
    onNavigateBack: () -> Unit ,
    vm: BookReaderViewModel = viewModel()
) {

    // -- Context from chapterId --
    val chapter = remember(chapterId) { vm.getChapterById(chapterId) }
    val effectiveBookId = chapter?.bookId

// Keep VM in sync with selected book (for consistency with TOC/Search)
    LaunchedEffect(effectiveBookId) {
        effectiveBookId?.let { if (vm.selectedBookId != it) vm.selectedBook(it) }
    }

// Chapters of the active book + starting index for pager
    val chapters = remember(effectiveBookId) { effectiveBookId?.let { vm.getChaptersForBook(it) }.orEmpty() }
    val startIndex = remember(effectiveBookId, chapterId) {
        if (effectiveBookId == null) 0 else vm.getChapterIndexInBook(effectiveBookId, chapterId)
    }

    // -- Horizontal chapter paging --
    val pagerState = rememberPagerState(
        initialPage = startIndex,
        pageCount = { chapters.size }
    )
// Source (HorizontalPager): https://developer.android.com/develop/ui/compose/layouts/pager  :contentReference[oaicite:5]{index=5}

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize()
    ) { page ->
        val ch = chapters[page]
        LaunchedEffect(page) { vm.updateCurrentChapterIndex(page) }
        val scrollState = rememberScrollState() // Source: https://developer.android.com/reference/kotlin/androidx/compose/foundation/package-summary#verticalScroll  :contentReference[oaicite:6]{index=6}
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_medium))
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = ch.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))
            Text(
                text = vm.getChapterContent(ch.id),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
            )
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_large)))
        }
// Source (nested scrolling & scroll): https://developer.android.com/develop/ui/compose/touch-input/pointer-input/scroll  :contentReference[oaicite:7]{index=7}

    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.reading_title),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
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
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(dimensionResource(id = R.dimen.padding_large)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Reading Screen",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))
            Text(
                text = "TO BE IMPLEMENTED BY HASANI",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))
            Text(
                text = "Chapter ID: $chapterId",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ReadingScreenPreview() {
    AppTheme {
        ReadingScreen(
            chapterId = 1,
            onNavigateBack = { }
        )
    }
}
