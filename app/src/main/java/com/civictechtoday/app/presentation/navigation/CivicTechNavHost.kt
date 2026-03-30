package com.civictechtoday.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.civictechtoday.app.media.PlaybackController
import com.civictechtoday.app.presentation.home.HomeScreen
import com.civictechtoday.app.presentation.browse.BrowseScreen
import com.civictechtoday.app.presentation.queue.QueueScreen
import com.civictechtoday.app.presentation.settings.SettingsScreen
import com.civictechtoday.app.presentation.player.AudioPlayerScreen
import com.civictechtoday.app.presentation.video.VideoPlayerScreen
import androidx.compose.material3.MaterialTheme

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Filled.Home)
    object Browse : Screen("browse", "Browse", Icons.Filled.Search)
    object AudioPlayer : Screen("audio_player", "Player", Icons.Filled.PlayArrow)
    object VideoPlayer : Screen("video_player", "Video", Icons.Filled.PlayArrow)
    object Queue : Screen("queue", "Queue", Icons.Filled.List)
    object Settings : Screen("settings", "Settings", Icons.Filled.Settings)
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Browse,
    Screen.Queue,
    Screen.Settings
)

@Composable
fun CivicTechNavHost(playbackController: PlaybackController) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = selected,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onContentClick = { item ->
                        if (item.isAudioContent) {
                            navController.navigate(Screen.AudioPlayer.route)
                        } else {
                            navController.navigate(Screen.VideoPlayer.route)
                        }
                    }
                )
            }
            composable(Screen.Browse.route) {
                BrowseScreen(
                    onContentClick = { item ->
                        if (item.isAudioContent) {
                            navController.navigate(Screen.AudioPlayer.route)
                        } else {
                            navController.navigate(Screen.VideoPlayer.route)
                        }
                    }
                )
            }
            composable(Screen.AudioPlayer.route) {
                AudioPlayerScreen(
                    playbackController = playbackController,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.VideoPlayer.route) {
                VideoPlayerScreen(
                    playbackController = playbackController,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Queue.route) {
                QueueScreen()
            }
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
        }
    }
}
