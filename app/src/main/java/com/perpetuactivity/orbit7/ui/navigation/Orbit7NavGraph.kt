package com.perpetuactivity.orbit7.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.perpetuactivity.orbit7.ui.screens.home.HomeScreen
import com.perpetuactivity.orbit7.ui.screens.schedule.ScheduleScreen
import com.perpetuactivity.orbit7.ui.screens.settings.SettingsScreen

@Composable
fun Orbit7NavGraph(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            HomeScreen(
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToSchedule = { navController.navigate("schedule") }
            )
        }
        composable("settings") {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("schedule") {
            ScheduleScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
