package com.example.mobile_dev_project.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.ui.screens.home.HomeScreen
import com.example.mobile_dev_project.ui.screens.download.DownloadScreen

// Routes as sealed class - from Week 4 Navigation standards
sealed class BookReaderScreens(val route: String) {
    object Home : BookReaderScreens("home_screen")
    object Download : BookReaderScreens("download_screen")
}

@Composable
fun BookReaderNavigation(
    navController: NavHostController = rememberNavController()
) {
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
