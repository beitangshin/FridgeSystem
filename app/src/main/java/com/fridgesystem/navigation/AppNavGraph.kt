package com.fridgesystem.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.fridgesystem.ui.compartment_detail.CompartmentDetailScreen
import com.fridgesystem.ui.compartment_detail.CompartmentDetailViewModel
import com.fridgesystem.ui.food_detail.FoodDetailScreen
import com.fridgesystem.ui.food_detail.FoodDetailViewModel
import com.fridgesystem.ui.food_edit.FoodEditScreen
import com.fridgesystem.ui.food_edit.FoodEditViewModel
import com.fridgesystem.ui.fridge_detail.FridgeDetailScreen
import com.fridgesystem.ui.fridge_detail.FridgeDetailViewModel
import com.fridgesystem.ui.fridge_list.FridgeListScreen
import com.fridgesystem.ui.fridge_list.FridgeListViewModel
import com.fridgesystem.ui.remote_debug.RemoteDebugScreen
import com.fridgesystem.ui.remote_debug.RemoteDebugViewModel
import com.fridgesystem.ui.stats.StatsScreen
import com.fridgesystem.ui.stats.StatsViewModel
import com.fridgesystem.ui.vocabulary.VocabularyScreen
import com.fridgesystem.ui.vocabulary.VocabularyViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppDestinations.FridgeList,
        modifier = modifier
    ) {
        composable(AppDestinations.FridgeList) {
            val viewModel: FridgeListViewModel = hiltViewModel()
            FridgeListScreen(
                viewModel = viewModel,
                onOpenFood = { foodId ->
                    navController.navigate("${AppDestinations.FoodDetail}/$foodId")
                },
                onOpenVocabulary = {
                    navController.navigate(AppDestinations.Vocabulary)
                },
                onOpenRemoteDebug = {
                    navController.navigate(AppDestinations.RemoteDebug)
                },
                onOpenFridge = { fridgeId ->
                    navController.navigate("${AppDestinations.FridgeDetail}/$fridgeId")
                }
            )
        }
        composable(
            route = "${AppDestinations.FridgeDetail}/{fridgeId}",
            arguments = listOf(navArgument("fridgeId") { type = NavType.LongType })
        ) {
            val viewModel: FridgeDetailViewModel = hiltViewModel()
            FridgeDetailScreen(
                viewModel = viewModel,
                onBack = navController::popBackStack,
                onOpenCompartment = { fridgeId, compartmentId ->
                    navController.navigate("${AppDestinations.CompartmentDetail}/$fridgeId/$compartmentId")
                },
                onOpenStats = { fridgeId ->
                    navController.navigate("${AppDestinations.Stats}/$fridgeId")
                }
            )
        }
        composable(
            route = "${AppDestinations.CompartmentDetail}/{fridgeId}/{compartmentId}",
            arguments = listOf(
                navArgument("fridgeId") { type = NavType.LongType },
                navArgument("compartmentId") { type = NavType.LongType }
            )
        ) {
            val viewModel: CompartmentDetailViewModel = hiltViewModel()
            CompartmentDetailScreen(
                viewModel = viewModel,
                onBack = navController::popBackStack,
                onAddFood = { fridgeId, compartmentId ->
                    navController.navigate("${AppDestinations.FoodEdit}/$fridgeId/-1/$compartmentId")
                },
                onOpenFood = { foodId ->
                    navController.navigate("${AppDestinations.FoodDetail}/$foodId")
                }
            )
        }
        composable(
            route = "${AppDestinations.FoodEdit}/{fridgeId}/{foodId}/{compartmentId}",
            arguments = listOf(
                navArgument("fridgeId") { type = NavType.LongType },
                navArgument("foodId") { type = NavType.LongType },
                navArgument("compartmentId") { type = NavType.LongType }
            )
        ) {
            val viewModel: FoodEditViewModel = hiltViewModel()
            FoodEditScreen(
                viewModel = viewModel,
                onBack = navController::popBackStack,
                onSaved = { _ ->
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = "${AppDestinations.FoodDetail}/{foodId}",
            arguments = listOf(navArgument("foodId") { type = NavType.LongType })
        ) {
            val viewModel: FoodDetailViewModel = hiltViewModel()
            FoodDetailScreen(
                viewModel = viewModel,
                onBack = navController::popBackStack,
                onEdit = { food ->
                    navController.navigate("${AppDestinations.FoodEdit}/${food.fridgeId}/${food.id}/${food.compartmentId}")
                }
            )
        }
        composable(
            route = "${AppDestinations.Stats}/{fridgeId}",
            arguments = listOf(navArgument("fridgeId") { type = NavType.LongType })
        ) {
            val viewModel: StatsViewModel = hiltViewModel()
            StatsScreen(
                viewModel = viewModel,
                onBack = navController::popBackStack
            )
        }
        composable(AppDestinations.Vocabulary) {
            val viewModel: VocabularyViewModel = hiltViewModel()
            VocabularyScreen(
                viewModel = viewModel,
                onBack = navController::popBackStack
            )
        }
        composable(AppDestinations.RemoteDebug) {
            val viewModel: RemoteDebugViewModel = hiltViewModel()
            RemoteDebugScreen(
                viewModel = viewModel,
                onBack = navController::popBackStack
            )
        }
    }
}
