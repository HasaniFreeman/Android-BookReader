package com.example.mobile_dev_project.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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

/**
 * Bottom Navigation Bar for compact screens
 */
@Composable
fun BookReaderBottomNavigation(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = dimensionResource(id = R.dimen.surface_elevation)
    ) {
        navigationDestinations.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onNavigate(destination.route) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = stringResource(id = destination.label)
                    )
                },
                label = {
                    Text(
                        text = stringResource(id = destination.label),
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

/**
 * Navigation Rail for medium screens
 */
@Composable
fun BookReaderNavigationRail(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        navigationDestinations.forEach { destination ->
            NavigationRailItem(
                selected = currentRoute == destination.route,
                onClick = { onNavigate(destination.route) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = stringResource(id = destination.label)
                    )
                },
                label = {
                    Text(
                        text = stringResource(id = destination.label),
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

/**
 * Navigation Drawer for large screen
 */
@Composable
fun BookReaderNavigationDrawer(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))
    // Reference: https://kotlinlang.org/api/compose-multiplatform/material3/androidx.compose.material3/-permanent-navigation-drawer.html
    PermanentNavigationDrawer(
        modifier = modifier,
        drawerContent = {
            PermanentDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerContentColor = MaterialTheme.colorScheme.onSurface
            ) {
                navigationDestinations.forEach { destination ->
                    NavigationDrawerItem(
                        selected = currentRoute == destination.route,
                        onClick = { onNavigate(destination.route) },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = stringResource(id = destination.label)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(id = destination.label),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) {
        // CONTENT TO BE PROVIDED BY THE CALLER
    }
}

/**
 * Determines which navigation type to use based on window size
 */
fun getNavigationType(windowSize: WindowWidthSizeClass): NavigationType {
    return when (windowSize) {
        WindowWidthSizeClass.Compact -> NavigationType.BOTTOM_NAVIGATION
        WindowWidthSizeClass.Medium -> NavigationType.NAVIGATION_RAIL
        WindowWidthSizeClass.Expanded -> NavigationType.NAVIGATION_DRAWER
        else -> NavigationType.BOTTOM_NAVIGATION
    }
}

enum class NavigationType {
    BOTTOM_NAVIGATION,
    NAVIGATION_RAIL,
    NAVIGATION_DRAWER
}
