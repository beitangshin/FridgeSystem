package com.fridgesystem.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.fridgesystem.ui.food_detail.FoodDetailScreen
import com.fridgesystem.ui.food_detail.FoodDetailViewModel
import com.fridgesystem.ui.food_edit.FoodEditScreen
import com.fridgesystem.ui.food_edit.FoodEditViewModel
import com.fridgesystem.ui.fridge_detail.FridgeDetailScreen
import com.fridgesystem.ui.fridge_detail.FridgeDetailViewModel
import com.fridgesystem.ui.fridge_list.FridgeListScreen
import com.fridgesystem.ui.fridge_list.FridgeListViewModel
import com.fridgesystem.ui.stats.StatsScreen
import com.fridgesystem.ui.stats.StatsViewModel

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
                onAddFood = { fridgeId ->
                    navController.navigate("${AppDestinations.FoodEdit}/$fridgeId/-1")
                },
                onOpenFood = { foodId ->
                    navController.navigate("${AppDestinations.FoodDetail}/$foodId")
                },
                onOpenStats = { fridgeId ->
                    navController.navigate("${AppDestinations.Stats}/$fridgeId")
                }
            )
        }
        composable(
            route = "${AppDestinations.FoodEdit}/{fridgeId}/{foodId}",
            arguments = listOf(
                navArgument("fridgeId") { type = NavType.LongType },
                navArgument("foodId") { type = NavType.LongType }
            )
        ) {
            val viewModel: FoodEditViewModel = hiltViewModel()
            FoodEditScreen(
                viewModel = viewModel,
                onBack = navController::popBackStack,
                onSaved = { foodId ->
                    navController.popBackStack()
                    if (foodId > 0) {
                        navController.navigate("${AppDestinations.FoodDetail}/$foodId")
                    }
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
                    navController.navigate("${AppDestinations.FoodEdit}/${food.fridgeId}/${food.id}")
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
    }
}
