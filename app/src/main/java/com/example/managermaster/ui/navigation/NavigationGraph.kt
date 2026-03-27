package com.example.managermaster.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.managermaster.data.DatabaseViewModel
import com.example.managermaster.ui.screen.*

@Composable
fun NavigationGraph(
    navController: NavHostController,
    viewModel: DatabaseViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Records.route,
        modifier = modifier
    ) {
        composable(Screen.Records.route) {
            RecordsScreen(viewModel = viewModel, navController = navController)
        }

        composable(Screen.Services.route) {
            ServicesScreen(viewModel = viewModel, navController = navController)
        }

        composable(Screen.Profile.route) {
            ProfileScreen()
        }


        // Для редактирования записи (с параметром id)
        composable(
            route = "${Screen.AddRecord.route}/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val cardId = backStackEntry.arguments?.getInt("id") ?: -1
            AddRecordScreen(
                navController = navController,
                viewModel = viewModel,
                cardId = cardId
            )
        }
        // Для добавления новой записи (без параметра)
        composable(Screen.AddRecord.route) {
            AddRecordScreen(
                navController = navController,
                viewModel = viewModel,
                cardId = -1
            )
        }
        composable(Screen.AddService.route) {
            AddServiceScreen(navController, viewModel)
        }
    }
}