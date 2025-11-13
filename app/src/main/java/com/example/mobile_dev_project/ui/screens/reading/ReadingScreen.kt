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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import androidx.compose.ui.viewinterop.AndroidView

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
    vm: BookReaderViewModel = hiltViewModel()
) {

    // Get chapter by ID from StateFlow
    val chapterStateFlow = remember(chapterId) {
        vm.getChapterById(chapterId)
    }
    val chapter by chapterStateFlow.collectAsStateWithLifecycle()
    val effectiveBookId = chapter?.bookId

    // Keep VM in sync with selected book (for consistency with TOC/Search)
    LaunchedEffect(effectiveBookId) {
        effectiveBookId?.let { if (vm.selectedBookId != it) vm.selectedBook(it) }
    }

    // Chapters of the active book + starting index for pager
    val chaptersStateFlow = remember(effectiveBookId) {
        if (effectiveBookId != null) {
            vm.getChaptersForBook(effectiveBookId)
        } else {
            kotlinx.coroutines.flow.MutableStateFlow(emptyList<com.example.mobile_dev_project.data.entities.Chapter>())
        }
    }
    val chapters by chaptersStateFlow.collectAsStateWithLifecycle()

    // Calculate the target index for the chapter we want to show
    val targetIndex = remember(chapterId, chapters) {
        if (chapters.isNotEmpty()) {
            chapters.indexOfFirst { it.chapterId == chapterId }.coerceAtLeast(0)
        } else {
            0
        }
    }

    // Horizontal pager state - always create with default page 0
    // We'll scroll to the correct page once chapters load
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { chapters.size }
    )

    // Scroll to correct page once chapters are loaded
    LaunchedEffect(targetIndex, chapters.size) {
        if (chapters.isNotEmpty() && targetIndex < chapters.size) {
            // Only scroll if we're not already on the correct page
            if (pagerState.currentPage != targetIndex) {
                pagerState.animateScrollToPage(targetIndex)
            }
        }
    }

    // Immersive mode flag
    val isImmersive = vm.isReadingImmersiveMode

    // Notify Activity when immersive state changes
    LaunchedEffect(isImmersive) { onImmersiveModeChange(isImmersive) }

    // Handle system back
    BackHandler { onNavigateBack() }

    Scaffold(
        topBar = {
            if (!isImmersive) {
                TopAppBar(
                    modifier = Modifier.testTag("readingTopBar"),
                    title = {
                        val currentTitle = chapters.getOrNull(pagerState.currentPage)?.chapterTitle
                            ?: stringResource(id = R.string.reading_title)
                        Text(
                            text = currentTitle,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            modifier = Modifier.testTag("readingTopBarTitle")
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
                    val ch = chapters.getOrNull(page)
                    if (ch != null) {
                        LaunchedEffect(page) { vm.updateCurrentChapterIndex(page) }

                        // Load chapter content from HTML file
                        // Use chapterId as key instead of chapter object to avoid reference issues
                        val contentStateFlow = remember(ch.chapterId) {
                            vm.loadChapterContent(ch)
                        }
                        val contentState = contentStateFlow.collectAsStateWithLifecycle()
                        val content = contentState.value

                        // Scrollable content for chapter text
                        val savedScrollPosition = vm.getChapterScrollPosition(ch.chapterId)
                        val scrollState = rememberScrollState()

                        LaunchedEffect(ch.chapterId, savedScrollPosition) {
                            if (savedScrollPosition > 0) {
                                scrollState.scrollTo(savedScrollPosition)
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(dimensionResource(id = R.dimen.padding_medium))
                                .verticalScroll(scrollState),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = ch.chapterTitle ?: "Untitled Chapter",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("readingChapterTitle")
                            )
                            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { context ->
                                    android.webkit.WebView(context).apply {
                                        settings.javaScriptEnabled = false
                                        settings.allowFileAccess = true
                                        settings.allowContentAccess = true

                                        val savedY = vm.getChapterScrollPosition(ch.chapterId)
                                        webViewClient = object : android.webkit.WebViewClient() {
                                            override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                                                // Delay scroll restore until layout pass is complete
                                                view?.postDelayed({
                                                    view.scrollTo(0, savedY)
                                                }, 100)
                                            }
                                        }

                                        setOnScrollChangeListener { _, _, scrollY, _, _ ->
                                            vm.saveChapterScrollPosition(ch.chapterId, scrollY)
                                        }
                                    }
                                },
                                update = { webView ->
                                    val file = java.io.File(ch.htmlFilePath)
                                    if (file.exists()) {
                                        webView.loadUrl("file://${ch.htmlFilePath}")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
/*
Sources:
- Android WebView documentation: https://developer.android.com/reference/android/webkit/WebView
- JavaScript injection into WebView: https://developer.android.com/guide/webapps/webview
- Text highlighting using <mark>: https://developer.mozilla.org/en-US/docs/Web/HTML/Element/mark
- Scrolling to highlighted text with JS: https://stackoverflow.com/questions/15076464/scroll-to-specific-element-using-javascript
- Compose + AndroidView: https://developer.android.com/jetpack/compose/ui-views/interoperability
*/


