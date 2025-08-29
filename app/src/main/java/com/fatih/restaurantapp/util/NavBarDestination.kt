package com.fatih.restaurantapp.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import com.fatih.restaurantapp.navigation.NavigationRoutes

enum class BottomNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String
) {
    CATEGORIES(NavigationRoutes.FOOD_LIST, "Categories", Icons.Default.AddCircle, "Categories"),
    BASKET(NavigationRoutes.BASKET, "Basket", Icons.Default.ShoppingCart, "Basket")
}
