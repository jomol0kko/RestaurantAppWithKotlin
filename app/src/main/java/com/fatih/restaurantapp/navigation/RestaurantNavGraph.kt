package com.fatih.restaurantapp.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.fatih.restaurantapp.ui.view.BasketScreen
import com.fatih.restaurantapp.ui.view.FoodCardListScreen
import com.fatih.restaurantapp.ui.view.FoodDetailScreen
import com.fatih.restaurantapp.ui.view.MealDetailScreen
import com.fatih.restaurantapp.ui.view.PaymentScreen
import com.fatih.restaurantapp.util.MealDetailStateManager

/**
 * Navigasyon route'ları için sabitler
 */
object NavigationRoutes {
    const val FOOD_LIST = "food_list"
    const val FOOD_DETAIL = "food_detail"
    const val MEAL_DETAIL = "meal_detail"
    const val BASKET = "basket"
    const val PAYMENT = "payment"

    fun foodDetailRoute(foodName: String) = "$FOOD_DETAIL/$foodName"
}

/**
 * Uygulama navigasyon grafiği
 * Tüm ekranlar arası geçişleri yönetir
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.RestaurantNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = NavigationRoutes.FOOD_LIST,
        modifier = modifier
    ) {
        // Ana yemek kategorileri listesi
        composable(NavigationRoutes.FOOD_LIST) {
            FoodCardListScreen(
                onFoodClick = { foodCategory ->
                    navController.navigate(
                        NavigationRoutes.foodDetailRoute(foodCategory.strCategory)
                    )
                }
            )
        }

        // Kategori detay sayfası
        composable("${NavigationRoutes.FOOD_DETAIL}/{foodName}") { backStackEntry ->
            val foodName = backStackEntry.arguments?.getString("foodName") ?: ""

            FoodDetailScreen(
                foodName = foodName,
                onBasketClick = {
                    navController.navigate(NavigationRoutes.BASKET)
                },
                onMealClick = { mealWithPrice ->
                    MealDetailStateManager.currentMeal = mealWithPrice
                    navController.navigate(NavigationRoutes.MEAL_DETAIL)
                },
                onBackClick = {
                    navController.popBackStack()
                },
                animatedVisibilityScope = this@composable
            )
        }

        // Yemek detay sayfası
        composable(NavigationRoutes.MEAL_DETAIL) {
            val currentMeal = MealDetailStateManager.currentMeal

            currentMeal?.let { mealWithPrice ->
                MealDetailScreen(
                    mealWithPrice = mealWithPrice,
                    animatedVisibilityScope = this@composable,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // Sepet sayfası
        composable(NavigationRoutes.BASKET) {
            BasketScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onPaymentClick = { navController.navigate(NavigationRoutes.PAYMENT) }
            )
        }

        composable(NavigationRoutes.PAYMENT){
            PaymentScreen(
                onBackClick = {navController.navigate(NavigationRoutes.FOOD_LIST)}
            )
        }
    }
}