package com.example.mobile_dev_project.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.mobile_dev_project.R

/**
 * Adaptive Navigation
 * Adapts our navigation based on the screen size
 * - Compact : Bottom Navigation Bar
 * - Medium: Navigation Rail
 * - Expanded: Navigation Drawer
 *
 * Source: Material 3 Adaptive Nav documentation and code labs on navigation
 */

// Navigation destinations
sealed class NavigationDestination(
    val route: String,
    val icon: ImageVector,
    val label: Int
) {
    object Home : NavigationDestination(
        route = "home_screen",
        icon = Icons.Filled.Home,
        label = R.string.home_tab
    )

    object Download : NavigationDestination(
        route = "download_scren",
        icon = Icons.Filled.Add,
        label = R.string.download_tab
    )

    object TableOfContents : NavigationDestination(
        route = "toc_screen",
        icon = Icons.Filled.MenuBook,
        label = R.string.toc_tab
    )

    object Search : NavigationDestination(
        route = "search_screen",
        icon = Icons.Filled.Search,
        label = R.string.search_tab
    )
}

// List of all navigation destinations
val navigationDestinations = listOf(
    NavigationDestination.Home,
    NavigationDestination.Download,
    NavigationDestination.TableOfContents,
    NavigationDestination.Search
)

