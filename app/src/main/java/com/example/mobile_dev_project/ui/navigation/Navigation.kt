package com.example.mobile_dev_project.ui.navigation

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

    NavHost(
        navController = navController,
        startDestination = BookReaderScreens.Home.route
    ) {
        composable(route = BookReaderScreens.Home.route) {
            HomeScreen(
                onNavigateToDownload = {
                    navController.navigate(BookReaderScreens.Download.route)
                }
            )
        }

        composable(route = BookReaderScreens.Download.route) {
            DownloadScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
