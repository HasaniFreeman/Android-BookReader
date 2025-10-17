package com.example.mobile_dev_project.ui.screens.reading

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
// imports to add
import androidx.compose.ui.platform.testTag

/**
 * Reading Screen - PLACEHOLDER
 * This is a placeholder screen that needs to be implemented by HASANI
 * For now, it just shows a message that the screen is under development
 *
 * (Updated: added chapter paging and immersive mode support)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen(
    chapterId: Int,
    onNavigateBack: () -> Unit,
    onImmersiveModeChange: (Boolean) -> Unit = {},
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
    val chapters = remember(effectiveBookId) {
        effectiveBookId?.let { vm.getChaptersForBook(it) }.orEmpty()
    }
    val startIndex = remember(effectiveBookId, chapterId) {
        if (effectiveBookId == null) 0 else vm.getChapterIndexInBook(effectiveBookId, chapterId)
    }

    // Horizontal pager state
    val pagerState = rememberPagerState(
        initialPage = startIndex,
        pageCount = { chapters.size }
    )
    // Source (HorizontalPager): https://developer.android.com/develop/ui/compose/layouts/pager  :contentReference[oaicite:5]{index=5}

    // Immersive mode flag
    val isImmersive = vm.isReadingImmersiveMode

    // Notify Activity when immersive state changes
    LaunchedEffect(isImmersive) { onImmersiveModeChange(isImmersive) }

    // Handle system back
    BackHandler { onNavigateBack() } // Source: https://foso.github.io/Jetpack-Compose-Playground/activity/backhandler/  :contentReference[oaicite:12]{index=12}

    Scaffold(
        topBar = {
            if (!isImmersive) {
                TopAppBar(
                    modifier = Modifier.testTag("readingTopBar"),
                    title = {
                        val currentTitle = chapters.getOrNull(pagerState.currentPage)?.title
                            ?: stringResource(id = R.string.reading_title)
                        Text(
                            text = currentTitle,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                    // No navigation icon required for Reading (accessed via TOC)
                )
            }
        }
    ) { paddingValues ->

        // Root container with tap gesture for immersive toggle
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (!isImmersive) paddingValues else PaddingValues())
                .pointerInput(isImmersive) {
                    detectTapGestures(onTap = {
                        vm.toggleReadingImmersiveMode()

                    })

                }
                .testTag("readingRoot")

        ) {
            if (chapters.isEmpty()) {
                // Empty state placeholder
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(id = R.dimen.padding_large)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.no_chapters_message),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Pager for chapters
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val ch = chapters[page]
                    LaunchedEffect(page) { vm.updateCurrentChapterIndex(page) }

                    // Scrollable content for chapter text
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
            }
        }
        // Source (pointer input / detectTapGestures): https://developer.android.com/develop/ui/compose/touch-input/pointer-input  :contentReference[oaicite:8]{index=8}
    }
    // Source (edge-to-edge / immersive visuals): https://developer.android.com/develop/ui/views/layout/edge-to-edge  :contentReference[oaicite:9]{index=9}
}
