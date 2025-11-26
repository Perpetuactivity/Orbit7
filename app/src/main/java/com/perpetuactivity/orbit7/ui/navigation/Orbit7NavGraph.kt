package com.perpetuactivity.orbit7.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.perpetuactivity.orbit7.ui.screens.home.HomeScreen
import com.perpetuactivity.orbit7.ui.screens.schedule.ScheduleScreen
import com.perpetuactivity.orbit7.ui.screens.settings.SettingsScreen
import com.perpetuactivity.orbit7.ui.screens.addroutine.AddRoutineScreen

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
                onNavigateToSchedule = { navController.navigate("schedule") },
                onNavigateToAddRoutine = { navController.navigate("add_routine") },
                onNavigateToEditRoutine = { routineId -> navController.navigate("add_routine?routineId=$routineId") }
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
        composable(
            route = "add_routine?routineId={routineId}",
            arguments = listOf(navArgument("routineId") { 
                type = NavType.IntType 
                defaultValue = -1 
            })
        ) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getInt("routineId")
            AddRoutineScreen(
                routineId = routineId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
