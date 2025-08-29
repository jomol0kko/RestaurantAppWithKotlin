package com.fatih.restaurantapp.repository

import com.fatih.restaurantapp.db.BasketMeal
import com.fatih.restaurantapp.db.BasketMealDao
import com.fatih.restaurantapp.model.FoodCategory
import com.fatih.restaurantapp.model.Meal
import com.fatih.restaurantapp.model.MealWithPrice

interface FoodRepository{
    // Kategoriye göre yemekleri getir
    suspend fun getCategories(): Result<List<FoodCategory>>
    suspend fun getMealsByCategory(category: String): Result<List<MealWithPrice>>
    suspend fun insertToBasket(meal: Meal, price: Double, currency: String): Result<BasketMeal>
    suspend fun getMealsByBasket(): Result<List<BasketMeal>>
    suspend fun removeMealFromBasket(meal: BasketMeal): Result<Unit>
    suspend fun updateMealQuantity(basketMeal: BasketMeal, quantity: Int): Result<Unit>
    suspend fun increaseMealQuantity(basketMeal: BasketMeal): Result<Unit>
    suspend fun decreaseMealQuantity(basketMeal: BasketMeal): Result<Unit>
    suspend fun deleteAllMealByBasket(): Result<Unit>
}