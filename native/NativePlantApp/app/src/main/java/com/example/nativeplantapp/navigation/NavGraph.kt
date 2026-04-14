package com.example.nativeplantapp.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nativeplantapp.presentation.plantDetails.PlantDetailsScreen
import com.example.nativeplantapp.presentation.plantlist.PlantListScreen
import com.example.nativeplantapp.presentation.plantlist.PlantListViewModel
import com.example.nativeplantapp.presentation.upsert.UpsertPlantScreen

@Composable
fun NavGraph(
    globalSnackbarHostState: SnackbarHostState,
    viewModel: PlantListViewModel = hiltViewModel()) {

    val navController = rememberNavController()

    NavHost(navController, startDestination = "plantList"){
        composable("plantList") {
            PlantListScreen(
                viewModel = viewModel,
                globalSnackbarHostState = globalSnackbarHostState,
                onAdd = { navController.navigate("upsert") },
                onSelectPlant = { plant ->
                    navController.navigate("details/${plant.localId}")
                }
            )
        }

        composable(
            route = "upsert?plantId={plantId}",
            arguments = listOf(navArgument("plantId") {
                type = NavType.StringType
                nullable = true
            })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getString("plantId")

            UpsertPlantScreen(
                plantId = plantId,
                globalSnackbarHostState = globalSnackbarHostState,
                onSave = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "details/{plantId}",
            arguments = listOf(navArgument("plantId") { type = NavType.StringType })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getString("plantId") ?: return@composable

            PlantDetailsScreen(
                plantId = plantId,
                globalSnackbarHostState = globalSnackbarHostState,
                onEdit = { id -> navController.navigate("upsert?plantId=${id}") },
                onDelete = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}