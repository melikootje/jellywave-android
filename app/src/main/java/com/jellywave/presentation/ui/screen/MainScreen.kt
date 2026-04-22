package com.jellywave.presentation.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jellywave.presentation.navigation.NavRoutes
import com.jellywave.presentation.ui.screen.home.HomeScreen
import com.jellywave.presentation.ui.screen.library.LibraryScreen
import com.jellywave.presentation.ui.screen.player.MiniPlayer
import com.jellywave.presentation.ui.screen.player.PlayerScreen
import com.jellywave.presentation.viewmodel.PlayerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val bottomNavController = rememberNavController()
    val playerState by playerViewModel.uiState.collectAsState()
    val queueState by playerViewModel.queueState.collectAsState()

    val tabs = listOf(
        Triple("Home", Icons.Filled.Home, NavRoutes.HOME),
        Triple("Library", Icons.Filled.LibraryMusic, NavRoutes.LIBRARY),
        Triple("Search", Icons.Filled.Search, NavRoutes.SEARCH),
        Triple("Discovery", Icons.Filled.Explore, NavRoutes.DISCOVERY),
        Triple("Profile", Icons.Filled.Person, NavRoutes.PROFILE)
    )

    val currentBackStack by bottomNavController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            Column {
                AnimatedVisibility(
                    visible = queueState.currentItem != null,
                    enter = slideInVertically { it },
                    exit = slideOutVertically { it }
                ) {
                    MiniPlayer(
                        playerViewModel = playerViewModel,
                        onExpandPlayer = { bottomNavController.navigate(NavRoutes.PLAYER) }
                    )
                }
                NavigationBar {
                    tabs.forEach { (label, icon, route) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                bottomNavController.navigate(route) {
                                    popUpTo(NavRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = NavRoutes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(NavRoutes.HOME) { HomeScreen() }
            composable(NavRoutes.LIBRARY) { LibraryScreen() }
            composable(NavRoutes.SEARCH) { LibraryScreen() }
            composable(NavRoutes.DISCOVERY) { HomeScreen() }
            composable(NavRoutes.PROFILE) { HomeScreen() }
            composable(NavRoutes.PLAYER) {
                PlayerScreen(
                    onDismiss = { bottomNavController.popBackStack() },
                    playerViewModel = playerViewModel
                )
            }
        }
    }
}
