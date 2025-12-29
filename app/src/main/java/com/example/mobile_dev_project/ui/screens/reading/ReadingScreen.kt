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
import com.example.mobile_dev_project.ui.viewmodel.TtsViewModel
import com.example.mobile_dev_project.ui.tts.TtsControlBar
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.util.Log
import java.io.File

/**
 * Reading Screen - Displays book chapters with:
 * - WebView for HTML content rendering
 * - Scroll position persistence
 * - Search term highlighting
 * - Immersive mode support
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen(
    chapterId: Int,
    searchQuery: String = "",
    searchPosition: Int = -1,
    onNavigateBack: () -> Unit,
    onImmersiveModeChange: (Boolean) -> Unit = {},
    vm: BookReaderViewModel = hiltViewModel(),
    ttsViewModel: TtsViewModel = hiltViewModel()
) {

    val TAG = "ReadingScreen"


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
            kotlinx.coroutines.flow.MutableStateFlow(emptyList())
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

    // Prepare TTS when chapter changes
    LaunchedEffect(chapterId) {
        ttsViewModel.prepare(chapterId)
    }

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
                )
            }
        },
        bottomBar = {
            if (!isImmersive) {
                TtsControlBar(
                    viewModel = ttsViewModel,
                    modifier = Modifier.fillMaxWidth()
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
                        val contentStateFlow = remember(ch.chapterId) {
                            vm.loadChapterContent(ch)
                        }

                        val contentState = contentStateFlow.collectAsStateWithLifecycle()

                        // Store WebView reference for scroll management
                        var webViewRef: WebView? = remember { null }

                        // Get saved scroll position
                        val savedScrollPosition = vm.getChapterScrollPosition(ch.chapterId)

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(dimensionResource(id = R.dimen.padding_medium)),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = ch.chapterTitle ?: stringResource(R.string.untitled_chapter),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("readingChapterTitle")
                            )

                            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))

                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { context ->
                                    WebView(context).apply {
                                        settings.javaScriptEnabled = true
                                        settings.allowFileAccess = true
                                        settings.allowContentAccess = true
                                        settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

                                        webViewClient = object : android.webkit.WebViewClient() {
                                            override fun onPageFinished(view: WebView?, url: String?) {
                                                super.onPageFinished(view, url)

                                                // Inject highlighting script
                                                injectHighlightScript()

                                                // Restore scroll position after page loads
                                                view?.postDelayed({
                                                    if (searchPosition > 0 && searchQuery.isNotEmpty()) {
                                                        // Highlight the search term and scroll to it
                                                        Log.d(TAG, "Highlighting: '$searchQuery' at position $searchPosition")
                                                        view.evaluateJavascript(
                                                            "javascript:highlightSearchTerm('$searchQuery', ${searchPosition})"
                                                        ) { result ->
                                                            Log.d(TAG, "Highlight result: $result")
                                                        }
                                                    } else if (savedScrollPosition > 0) {
                                                        // Just restore scroll position
                                                        Log.d(TAG, "Restoring scroll position: $savedScrollPosition")
                                                        view.scrollTo(0, savedScrollPosition)
                                                    }
                                                }, 300) // Delay to ensure layout is complete
                                            }
                                        }

                                        // Track scroll changes to save position
                                        setOnScrollChangeListener { _, _, scrollY, _, _ ->
                                            vm.saveChapterScrollPosition(ch.chapterId, scrollY)
                                            Log.d(TAG, "Saved scroll position: $scrollY for chapter ${ch.chapterId}")
                                        }

                                        webViewRef = this
                                    }
                                },
                                update = { webView ->
                                    val file = File(ch.htmlFilePath)
                                    if (file.exists()) {
                                        Log.d(TAG, "Loading chapter from: ${ch.htmlFilePath}")
                                        webView.loadUrl("file://${ch.htmlFilePath}")
                                    } else {
                                        Log.e(TAG, "Chapter file not found: ${ch.htmlFilePath}")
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

/**
 * Extension function to inject the search highlighting JavaScript into WebView
 */
fun WebView.injectHighlightScript() {
    // JavaScript for highlighting search terms
    val highlightScript = """
        javascript:(function() {
            // Store reference to currently highlighted elements
            var highlightedElements = [];
            var currentHighlightIndex = 0;

            window.highlightSearchTerm = function(searchQuery, occurrenceIndex) {
                clearHighlights();
                
                if (!searchQuery || searchQuery.trim().length === 0) {
                    console.log("Search query is empty");
                    return false;
                }
                
                try {
                    var walker = document.createTreeWalker(
                        document.body,
                        NodeFilter.SHOW_TEXT,
                        null,
                        false
                    );
                    
                    var nodesToHighlight = [];
                    var currentNode;
                    
                    while (currentNode = walker.nextNode()) {
                        var text = currentNode.nodeValue;
                        if (text && text.toLowerCase().includes(searchQuery.toLowerCase())) {
                            nodesToHighlight.push(currentNode);
                        }
                    }
                    
                    if (nodesToHighlight.length === 0) {
                        console.log("No matches found for: " + searchQuery);
                        return false;
                    }
                    
                    highlightedElements = [];
                    var highlightIndex = 0;
                    
                    nodesToHighlight.forEach(function(node) {
                        var text = node.nodeValue;
                        var searchLower = searchQuery.toLowerCase();
                        var textLower = text.toLowerCase();
                        var startIndex = 0;
                        
                        while ((startIndex = textLower.indexOf(searchLower, startIndex)) !== -1) {
                            var before = text.substring(0, startIndex);
                            var match = text.substring(startIndex, startIndex + searchQuery.length);
                            var after = text.substring(startIndex + searchQuery.length);
                            
                            var span = document.createElement('span');
                            span.style.backgroundColor = '#FFFF00';
                            span.style.color = '#000000';
                            span.style.fontWeight = 'bold';
                            span.className = 'search-highlight';
                            span.textContent = match;
                            
                            highlightedElements.push({
                                element: span,
                                text: match,
                                index: highlightIndex
                            });
                            
                            var parent = node.parentNode;
                            var beforeNode = document.createTextNode(before);
                            var afterNode = document.createTextNode(after);
                            
                            parent.insertBefore(beforeNode, node);
                            parent.insertBefore(span, node);
                            parent.insertBefore(afterNode, node);
                            parent.removeChild(node);
                            
                            startIndex += searchQuery.length;
                            highlightIndex++;
                        }
                    });
                    
                    if (highlightedElements.length > 0) {
                        currentHighlightIndex = Math.min(occurrenceIndex, highlightedElements.length - 1);
                        var targetElement = highlightedElements[currentHighlightIndex].element;
                        targetElement.scrollIntoView({ behavior: 'smooth', block: 'center' });
                    }
                    
                    console.log("Highlighted " + highlightedElements.length + " occurrences");
                    return true;
                } catch (e) {
                    console.error("Error in highlightSearchTerm: " + e.message);
                    return false;
                }
            };
            
            window.clearHighlights = function() {
                var marks = document.querySelectorAll('.search-highlight');
                marks.forEach(function(mark) {
                    var parent = mark.parentNode;
                    var text = mark.textContent;
                    var textNode = document.createTextNode(text);
                    parent.replaceChild(textNode, mark);
                });
                highlightedElements = [];
                currentHighlightIndex = 0;
            };
        })();
    """.trimIndent()

    evaluateJavascript(highlightScript, null)
}

/*
Sources:
- Android WebView documentation: https://developer.android.com/reference/android/webkit/WebView
- JavaScript injection into WebView: https://developer.android.com/guide/webapps/webview
- Text highlighting: https://developer.mozilla.org/en-US/docs/Web/HTML/Element/mark
- WebView scroll position: https://developer.android.com/reference/android/webkit/WebView#scrollTo(int,%20int)
- Compose + AndroidView: https://developer.android.com/jetpack/compose/ui-views/interoperability
*/
// Resources for js part:
// https://developer.mozilla.org/en-US/docs/Glossary/IIFE
// https://developer.mozilla.org/en-US/docs/Web/API/Document/createTreeWalker
// https://developer.mozilla.org/en-US/docs/Web/API/NodeFilter
// https://javascript.info/dom-nodes
// https://javascript.info/modifying-document
// https://developer.mozilla.org/en-US/docs/Web/API/Node/replaceChild
// https://developer.mozilla.org/en-US/docs/Web/API/Element/scrollIntoView
