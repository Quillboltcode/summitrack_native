package com.example.summittrack.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.summittrack.presentation.hike_detail.HikeDetailScreen
import com.example.summittrack.presentation.hike_entry.HikeEntryScreen
import com.example.summittrack.presentation.hike_list.HikeListScreen
import com.example.summittrack.presentation.observation_entry.ObservationEntryScreen
import com.example.summittrack.presentation.settings.SettingsScreen

sealed class Screen(val route: String) {
    object HikeList : Screen("hike_list")
    object HikeDetail : Screen("hike_detail/{hikeId}") {
        fun createRoute(hikeId: Int) = "hike_detail/$hikeId"
    }

    object HikeEntry : Screen("hike_entry") {
        const val hikeIdArg = "hikeId"
        val routeWithArgs = "$route?$hikeIdArg={$hikeIdArg}"
        
        fun createAddRoute(): String = route
        fun createEditRoute(hikeId: Int): String = "$route?$hikeIdArg=$hikeId"
    }

    object ObservationEntry : Screen("observation_entry/{hikeId}") {
        fun createRoute(hikeId: Int) = "observation_entry/$hikeId"
    }

    object Settings : Screen("settings")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.HikeList.route) {
        composable(Screen.HikeList.route) {
            HikeListScreen(
                onHikeClick = { hikeId ->
                    navController.navigate(Screen.HikeDetail.createRoute(hikeId))
                },
                onAddHikeClick = {
                    navController.navigate(Screen.HikeEntry.createAddRoute())
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        composable(
            route = Screen.HikeDetail.route,
            arguments = listOf(navArgument("hikeId") { type = NavType.IntType })
        ) {
            HikeDetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { hikeId ->
                    navController.navigate(Screen.HikeEntry.createEditRoute(hikeId))
                },
                onAddObservationClick = {
                    navController.navigate(Screen.ObservationEntry.createRoute(it))
                }
            )
        }
        
        composable(
            route = Screen.HikeEntry.routeWithArgs,
            arguments = listOf(
                navArgument(Screen.HikeEntry.hikeIdArg) {
                    type = NavType.IntType
                    defaultValue = -1 
                }
            )
        ) {
            HikeEntryScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.ObservationEntry.route,
            arguments = listOf(navArgument("hikeId") { type = NavType.IntType })
        ) {
            ObservationEntryScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Settings.route) {
            SettingsScreen()
        }
    }
}
