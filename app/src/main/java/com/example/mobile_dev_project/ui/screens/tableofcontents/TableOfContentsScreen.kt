package com.example.mobile_dev_project.ui.screens.tableofcontents

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import com.example.mobile_dev_project.ui.viewmodel.Chapter


/**
 * Table of Contents Screen FOR MILESTONE 1
 * - Lists chapters of the selected book
 * - Allows navigation to Reading screen (HAS TO BE IMPLEMENTED)
 * - Implements immersive mode toggle on tap
 *
 * Source: Week 4 Navigation lab, Material 3 documentation
 * Immersive mode reference: https://developer.android.com/develop/ui/views/layout/immersive
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableOfContentScreen(
    bookId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToReading: (chapterId: Int) -> Unit,
    tocViewModel: BookReaderViewModel = viewModel()
) {
    // Sets the selected book
    LaunchedEffect(bookId) {
        tocViewModel.selectedBook(bookId)
    }

    val chapters = remember(bookId) {
        tocViewModel.getChaptersForBook(bookId)
    }

    val book = remember(bookId) {
        tocViewModel.getBookById(bookId)
    }

    // Immersive mode state
    val isImmersive = tocViewModel.isTocImmersiveMode




}
