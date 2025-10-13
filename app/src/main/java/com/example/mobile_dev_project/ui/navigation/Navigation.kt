package com.example.mobile_dev_project.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.ui.screens.home.HomeScreen
import com.example.mobile_dev_project.ui.screens.download.DownloadScreen
import com.example.mobile_dev_project.ui.screens.tableofcontents.TableOfContentsScreen
import com.example.mobile_dev_project.ui.screens.search.SearchScreen
import com.example.mobile_dev_project.ui.screens.reading.ReadingScreen
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.mobile_dev_project.ui.components.NavigationType
import com.example.mobile_dev_project.ui.components.getNavigationType

// Routes as sealed class - from Week 4 Navigation standards
sealed class BookReaderScreens(val route: String) {
    object Home : BookReaderScreens("home_screen")
    object Download : BookReaderScreens("download_screen")
    object TableOfContents : BookReaderScreens("toc_screen/{bookId}") {
        fun createRoute(bookId: Int) = "toc_screen/$bookId"
    }
    object Search : BookReaderScreens("search_screen")
    object Reading : BookReaderScreens("reading_screen/{chapterId}") {
        fun createRoute(chapterId: Int) = "reading_screen/$chapterId"
    }
}


/**
 * Add navigation based on screen size
 * Navigate between screens
 */
@Composable
fun BookReaderNavigation(
    navController: NavHostController = rememberNavController(),
    windowSize: WindowWidthSizeClass = WindowWidthSizeClass.Compact

) {
    // Get the current route for navigation highlighting
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route ?: BookReaderScreens.Home.route

    // Get navigation type based on the window size
    val navigationType = getNavigationType(windowSize)

    when (navigationType) {
        NavigationType.BOTTOM_NAVIGATION -> {
            // Compact Screen for bottom navigation
            Column(modifier = Modifier.fillMaxSize()) {
                // Main content in a box
                Box(modifier = Modifier.weight(1f)) {
                    BookReaderNavHost(navController = navController)
                }

            }

        }

    }
}

/**
 * custom nav host for our book reader containing all the destinations
 */
@Composable
private fun BookReaderNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = BookReaderScreens.Home.route,
        modifier = modifier
    ) {
        // HOME SCREEN
        composable(route = BookReaderScreens.Home.route) {
            HomeScreen(
                onNavigateToDownload = {
                    navController.navigate(BookReaderScreens.Download.route)
                },
                onBookClick = { bookId ->
                    // Navigates to table of content when a book is clicked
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

        // TABLE OF CONTENTS SCREEN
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
                }
            )
        }

        // SEARCH SCREEN IMPLEMENTATION
        composable(route = BookReaderScreens.Search.route) {
            SearchScreen(
                onNavigateToChapter = { chapterId ->
                    navController.navigate(BookReaderScreens.Reading.createRoute(chapterId))
                }
            )
        }

        // Reading Screen PLACEHOLDER TO BE IMPLEMENTED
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
