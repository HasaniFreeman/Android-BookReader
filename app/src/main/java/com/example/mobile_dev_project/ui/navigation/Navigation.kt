package com.example.mobile_dev_project.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
 *
 * Source: Week 4 Navigation lab, Material 3 Adaptive Navigation
 */
@Composable
fun BookReaderNavigation(
    windowSize: WindowWidthSizeClass = WindowWidthSizeClass.Compact,
    navController: NavHostController = rememberNavController(),
    onImmersiveModeChange: (Boolean) -> Unit = {}
) {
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
                        }
                    )
                }
                // Bottom Nav Bar - ONLY show if NOT in immersive mode
                if (!isInImmersiveMode) {
                    BookReaderBottomNavigation(
                        currentRoute = getBaseRoute(currentRoute),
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
                        currentRoute = getBaseRoute(currentRoute),
                        onNavigate = { route ->
                            // FIXED: Special handling for home navigation to clear back stack and reset immersive mode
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
                // Main Content
                Box(modifier = Modifier.weight(1f)) {
                    BookReaderNavHost(
                        navController = navController,
                        onImmersiveModeChange = { immersive ->
                            isInImmersiveMode = immersive // <-- Update local state
                            onImmersiveModeChange(immersive) // <-- Forward to Activity
                        }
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
                        currentRoute = getBaseRoute(currentRoute),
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
                            isInImmersiveMode = immersive // <-- Update local state
                            onImmersiveModeChange(immersive) // <-- Forward to Activity
                        }
                    )
                }
            }
        }
    }
}

/**
 * NavHost containing all screen destinations
 */
@Composable
private fun BookReaderNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onImmersiveModeChange: (Boolean) -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = BookReaderScreens.Home.route,
        modifier = modifier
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
                }
            )
        }

        // Download Screen
        composable(route = BookReaderScreens.Download.route) {
            DownloadScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // BOOK SELECTION SCREEN - SHOWS ONLY WHEN CLICKING TOC FROM HOME
        composable(route = BookReaderScreens.BookSelection.route) {
            BookSelectionScreen(
                onBookSelected = { bookId ->
                    navController.navigate(BookReaderScreens.TableOfContents.createRoute(bookId))
                }
            )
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
                onImmersiveModeChange = onImmersiveModeChange
            )
        }

        // SEARCH SCREEN
        composable(route = BookReaderScreens.Search.route) {
            SearchScreen(
                onNavigateToChapter = { chapterId ->
                    navController.navigate(BookReaderScreens.Reading.createRoute(chapterId))
                }
            )
        }

        // READING SCREEN PLACEHOLDER TO BE IMPLEMENTED
        composable(
            route = BookReaderScreens.Reading.route,
            arguments = listOf(navArgument("chapterId") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getInt("chapterId") ?: 1
            ReadingScreen(
                chapterId = chapterId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

/**
 * Helper function to get base route without parameters
 * Used for navigation highlighting
 */
private fun getBaseRoute(route: String): String {
    return when {
        route.startsWith("home_screen") -> "home_screen"
        route.startsWith("download_screen") -> "download_screen"
        route.startsWith("book_selection_screen") -> "book_selection_screen"
        route.startsWith("toc_screen") -> "toc_screen"
        route.startsWith("search_screen") -> "search_screen"
        route.startsWith("reading_screen") -> "reading_screen"
        else -> "home_screen"
    }
}