package com.fatih.restaurantapp.model

data class MealWithPrice(
    val meal: Meal,
    val price: Double,
    val currency: String
)