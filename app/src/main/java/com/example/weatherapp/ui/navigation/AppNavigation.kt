package com.example.weatherapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatherapp.ui.home.HomeScreen
import com.example.weatherapp.ui.home.HomeViewModel
import com.example.weatherapp.ui.search.SearchScreen

object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
}

object NavResultKeys {
    const val CITY_NAME = "city_name"
    const val CITY_LAT = "city_lat"
    const val CITY_LON = "city_lon"
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel? = null
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) { backStackEntry ->
            if (homeViewModel != null) {
                HomeScreen(
                    backStackEntry = backStackEntry,
                    onSearchClick = { navController.navigate(Routes.SEARCH) },
                    providedViewModel = homeViewModel
                )
            } else {
                HomeScreen(
                    backStackEntry = backStackEntry,
                    onSearchClick = { navController.navigate(Routes.SEARCH) }
                )
            }
        }
        composable(Routes.SEARCH) {
            SearchScreen(navController = navController)
        }
    }
}
