package com.jellywave.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jellywave.presentation.ui.screen.MainScreen
import com.jellywave.presentation.ui.screen.auth.LoginScreen
import com.jellywave.presentation.ui.screen.auth.ServerSetupScreen
import com.jellywave.presentation.viewmodel.AuthViewModel

@Composable
fun JellyWaveNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = NavRoutes.SERVER_SETUP
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(NavRoutes.SERVER_SETUP) {
            val viewModel: AuthViewModel = hiltViewModel()
            ServerSetupScreen(
                onServerConnected = { serverUrl ->
                    val encoded = java.net.URLEncoder.encode(serverUrl, "UTF-8")
                    navController.navigate("${NavRoutes.LOGIN}/$encoded") {
                        popUpTo(NavRoutes.SERVER_SETUP) { inclusive = false }
                    }
                },
                viewModel = viewModel
            )
        }

        composable("${NavRoutes.LOGIN}/{serverUrl}") { backStackEntry ->
            val encoded = backStackEntry.arguments?.getString("serverUrl") ?: ""
            val serverUrl = java.net.URLDecoder.decode(encoded, "UTF-8")
            LoginScreen(
                serverUrl = serverUrl,
                onLoginSuccess = {
                    navController.navigate(NavRoutes.MAIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.MAIN) {
            MainScreen()
        }
    }
}
