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
    object Reading : BookReaderScreens("reading_screen/{chapterId}?searchQuery={searchQuery}&searchPosition={searchPosition}") {
        fun createRoute(chapterId: Int, searchQuery: String? = null, searchPosition: Int = -1) =
            "reading_screen/$chapterId?searchQuery=${searchQuery ?: ""}&searchPosition=$searchPosition"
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
            // Navigation Drawer for Large Screens
            Row(modifier = Modifier.fillMaxSize()) {
                if (!isInImmersiveMode) {
                    BookReaderNavigationDrawer(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            if (route == BookReaderScreens.Home.route) {
                                navController.navigate(route) {
                                    popUpTo(0) {
                                        inclusive = false
                                    }
                                    launchSingleTop = true
                                }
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
 * NavHost containing all the screens
 */
@Composable
fun BookReaderNavHost(
    navController: NavHostController,
    onImmersiveModeChange: (Boolean) -> Unit,
    viewModel: BookReaderViewModel,
) {
    val searchViewModel: SearchViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = BookReaderScreens.Home.route
    ) {
        composable(BookReaderScreens.Home.route) {
            HomeScreen(
                onNavigateToDownload = { navController.navigate(BookReaderScreens.Download.route) },
                onBookClick = { bookId ->
                    searchViewModel.setSelectedBook(bookId)
                    navController.navigate(BookReaderScreens.TableOfContents.createRoute(bookId))
                },
                viewModel = viewModel
            )
        }

        composable(BookReaderScreens.Download.route) {
            DownloadScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable(BookReaderScreens.BookSelection.route) {
            BookSelectionScreen(
                onBookSelected = { bookId ->
                    searchViewModel.setSelectedBook(bookId)
                    navController.navigate(BookReaderScreens.TableOfContents.createRoute(bookId))
                },
                viewModel = viewModel
            )
        }

        composable(
            route = BookReaderScreens.TableOfContents.route,
            arguments = listOf(navArgument("bookId") { type = NavType.IntType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getInt("bookId") ?: 0
            TableOfContentsScreen(
                bookId = bookId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToReading = { chapterId ->
                    navController.navigate(BookReaderScreens.Reading.createRoute(chapterId))
                },
                tocViewModel = viewModel,
                onImmersiveModeChange = onImmersiveModeChange
            )
        }

        composable(BookReaderScreens.Search.route) {
            SearchScreen(
                searchViewModel = searchViewModel,
                onNavigateToChapter = { chapterId, searchQuery, searchPosition ->
                    navController.navigate(
                        BookReaderScreens.Reading.createRoute(chapterId, searchQuery, searchPosition)
                    )
                }
            )
        }

        composable(
            route = BookReaderScreens.Reading.route,
            arguments = listOf(
                navArgument("chapterId") { type = NavType.IntType },
                navArgument("searchQuery") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("searchPosition") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getInt("chapterId") ?: 1
            val searchQuery = backStackEntry.arguments?.getString("searchQuery") ?: ""
            val searchPosition = backStackEntry.arguments?.getInt("searchPosition") ?: -1

            ReadingScreen(
                chapterId = chapterId,
                searchQuery = searchQuery,
                searchPosition = searchPosition,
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