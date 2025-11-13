package com.example.mobile_dev_project.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mobile_dev_project.ui.components.*
import com.example.mobile_dev_project.ui.screens.home.HomeScreen
import com.example.mobile_dev_project.ui.screens.download.DownloadScreen
import com.example.mobile_dev_project.ui.screens.tableofcontents.TableOfContentsScreen
import com.example.mobile_dev_project.ui.screens.search.SearchScreen
import com.example.mobile_dev_project.ui.screens.reading.ReadingScreen
import com.example.mobile_dev_project.ui.screens.bookselection.BookSelectionScreen
import com.example.mobile_dev_project.ui.viewmodel.BookReaderViewModel
import com.example.mobile_dev_project.ui.viewmodel.SearchViewModel

// Routes as sealed class - from Week 4 Navigation standards
sealed class BookReaderScreens(val route: String) {
    object Home : BookReaderScreens("home_screen")
    object Download : BookReaderScreens("download_screen")
    object BookSelection : BookReaderScreens("book_selection_screen")
    object TableOfContents : BookReaderScreens("toc_screen/{bookId}") {
        fun createRoute(bookId: Int) = "toc_screen/$bookId"
    }
    object Search : BookReaderScreens("search_screen")
    object Reading : BookReaderScreens("reading_screen/{chapterId}") {
        fun createRoute(chapterId: Int) = "reading_screen/$chapterId"
    }
}

/**
 * Main navigation setup with adaptive navigation support
 * Milestone 1 Requirements:
 * - Adaptive navigation based on screen size
 * - Navigation between all 5+ screens
 * - Integrated SearchViewModel for search functionality
 *
 * Source: Week 4 Navigation lab, Material 3 Adaptive Navigation
 */
@Composable
fun BookReaderNavigation(
    windowSize: WindowWidthSizeClass = WindowWidthSizeClass.Compact,
    navController: NavHostController = rememberNavController(),
    onImmersiveModeChange: (Boolean) -> Unit = {},
    viewModelOverride: BookReaderViewModel? = null,
) {
    val viewModel: BookReaderViewModel = viewModelOverride ?: hiltViewModel()
    // Get current route for navigation highlighting
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route ?: BookReaderScreens.Home.route

    // Track immersive mode state to hide/show navigation
    var isInImmersiveMode by remember { mutableStateOf(false) }

    // Determine navigation type based on window size
    val navigationType = getNavigationType(windowSize)

    when (navigationType) {
        NavigationType.BOTTOM_NAVIGATION -> {
            // Compact Screen for Bottom Navigation
            Column(modifier = Modifier.fillMaxSize()) {
                // Main content
                Box(modifier = Modifier.weight(1f)) {
                    BookReaderNavHost(
                        navController = navController,
                        onImmersiveModeChange = { immersive ->
                            isInImmersiveMode = immersive
                            onImmersiveModeChange(immersive)
                        },
                        viewModel = viewModel
                    )
                }
                // Bottom Nav Bar - ONLY show if NOT in immersive mode
                if (!isInImmersiveMode) {
                    BookReaderBottomNavigation(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            if (route == BookReaderScreens.Home.route) {
                                navController.navigate(route) {
                                    popUpTo(0) {
                                        inclusive = false
                                    }
                                    launchSingleTop = true
                                }
                                // Reset immersive mode when going to home
                                onImmersiveModeChange(false)
                                isInImmersiveMode = false
                            } else {
                                navController.navigate(route) {
                                    // This pops up back to start destination, I don't want a large call stack
                                    popUpTo(BookReaderScreens.Home.route) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }

        NavigationType.NAVIGATION_RAIL -> {
            // Navigation Rail for Medium Screens
            Row(modifier = Modifier.fillMaxSize()) {
                // Navigation Rail - ONLY show if NOT in immersive mode
                if (!isInImmersiveMode) {
                    BookReaderNavigationRail(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            if (route == BookReaderScreens.Home.route) {
                                // For home navigation, clear everything and reset immersive mode
                                navController.navigate(route) {
                                    popUpTo(0) {
                                        inclusive = false
                                    }
                                    launchSingleTop = true
                                }
                                // Reset immersive mode when going to home
                                onImmersiveModeChange(false)
                                isInImmersiveMode = false
                            } else {
                                navController.navigate(route) {
                                    popUpTo(BookReaderScreens.Home.route) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
                // Main Content
                Box(modifier = Modifier.weight(1f)) {
                    BookReaderNavHost(
                        navController = navController,
                        onImmersiveModeChange = { immersive ->
                            isInImmersiveMode = immersive
                            onImmersiveModeChange(immersive)
                        },
                        viewModel = viewModel
                    )
                }
            }
        }

        NavigationType.NAVIGATION_DRAWER -> {
            //  Navigation Drawer for large screens
            Row(modifier = Modifier.fillMaxSize()) {
                // Navigation Drawer - ONLY show if NOT in immersive mode
                if (!isInImmersiveMode) {
                    BookReaderNavigationDrawer(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            if (route == BookReaderScreens.Home.route) {
                                // For home navigation, clear everything and reset immersive mode
                                navController.navigate(route) {
                                    popUpTo(0) { // Clear entire back stack
                                        inclusive = false
                                    }
                                    launchSingleTop = true
                                }
                                // Reset immersive mode when going to home
                                onImmersiveModeChange(false)
                                isInImmersiveMode = false
                            } else {
                                navController.navigate(route) {
                                    popUpTo(BookReaderScreens.Home.route) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
                // Main content next to the drawer
                Box(modifier = Modifier.weight(1f)) {
                    BookReaderNavHost(
                        navController = navController,
                        onImmersiveModeChange = { immersive ->
                            isInImmersiveMode = immersive
                            onImmersiveModeChange(immersive)
                        },
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

/**
 * NavHost containing all screen destinations
 *
 * Navigation behavior:
 * - SearchViewModel manages search state independently
 * - Search results navigate to Reading screen
 * - Back from Reading returns to previous screen (Search or TOC)
 * - Prevents navigation stack issues by using proper popUpTo behavior
 */
@Composable
private fun BookReaderNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onImmersiveModeChange: (Boolean) -> Unit = {},
    viewModel: BookReaderViewModel
) {
    // Inject SearchViewModel for search functionality
    val searchViewModel: SearchViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = BookReaderScreens.Home.route,
        modifier = modifier,
    ) {
        // Home Screen
        composable(route = BookReaderScreens.Home.route) {
            HomeScreen(
                onNavigateToDownload = {
                    navController.navigate(BookReaderScreens.Download.route)
                },
                onBookClick = { bookId ->
                    // Navigate to Table of Contents when book is clicked from Home
                    navController.navigate(BookReaderScreens.TableOfContents.createRoute(bookId))
                    viewModel.selectedBook(bookId)
                    // Set the selected book context for search
                    searchViewModel.setSelectedBook(bookId)
                },
                viewModel = viewModel
            )
        }

        // Download Screen
        composable(route = BookReaderScreens.Download.route) {
            DownloadScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // BOOK SELECTION SCREEN - SHOWS ONLY WHEN CLICKING TOC FROM HOME
        composable(route = BookReaderScreens.BookSelection.route) {
            val selectedBookId = viewModel.selectedBookId

            if (selectedBookId != null) {
                LaunchedEffect(Unit) {
                    navController.navigate(BookReaderScreens.TableOfContents.createRoute(selectedBookId)) {
                        popUpTo(BookReaderScreens.Home.route)
                    }
                }
            } else {
                BookSelectionScreen(
                    onBookSelected = { bookId ->
                        navController.navigate(BookReaderScreens.TableOfContents.createRoute(bookId)) {
                            popUpTo(BookReaderScreens.Home.route)
                        }
                        viewModel.selectedBook(bookId)
                        // Set the selected book context for search
                        searchViewModel.setSelectedBook(bookId)
                    },
                    viewModel = viewModel,
                )
            }
        }

        // TABLE OF CONTENT SCREEN
        composable(
            route = BookReaderScreens.TableOfContents.route,
            arguments = listOf(navArgument("bookId") { type = NavType.IntType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getInt("bookId") ?: 1
            TableOfContentsScreen(
                bookId = bookId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToReading = { chapterId ->
                    navController.navigate(BookReaderScreens.Reading.createRoute(chapterId))
                },
                onImmersiveModeChange = onImmersiveModeChange,
                tocViewModel = viewModel
            )
        }

        // SEARCH SCREEN
        // Uses SearchViewModel for managing search state and results
        composable(route = BookReaderScreens.Search.route) {
            SearchScreen(
                searchViewModel = searchViewModel,
                onNavigateToChapter = { chapterId ->
                    // Navigate to reading screen, allowing back to return to search
                    navController.navigate(BookReaderScreens.Reading.createRoute(chapterId))
                }
            )
        }

        // Reading Screen
        composable(
            route = BookReaderScreens.Reading.route,
            arguments = listOf(navArgument("chapterId") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getInt("chapterId") ?: 1
            ReadingScreen(
                chapterId = chapterId,
                onNavigateBack = { navController.popBackStack() },
                onImmersiveModeChange = onImmersiveModeChange,
                vm = viewModel
            )
        }
    }
}

/*
Sources:
- Android Jetpack Navigation Compose: https://developer.android.com/jetpack/compose/navigation
- Passing arguments with Compose navigation: https://developer.android.com/jetpack/compose/navigation#arguments
- Navigation UI patterns: https://developer.android.com/jetpack/compose/navigation#navhost
*/
