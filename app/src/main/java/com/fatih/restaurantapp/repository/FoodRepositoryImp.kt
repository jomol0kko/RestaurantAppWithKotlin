package com.fatih.restaurantapp.repository

import com.fatih.restaurantapp.db.BasketMeal
import com.fatih.restaurantapp.db.BasketMealDao
import com.fatih.restaurantapp.model.FoodCategory
import com.fatih.restaurantapp.model.Meal
import com.fatih.restaurantapp.model.MealWithPrice
import com.fatih.restaurantapp.service.FoodApiService
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FoodRepositoryImp @Inject constructor(
    private val apiService: FoodApiService,
    private val basketMealDao: BasketMealDao
): FoodRepository {

    // Kategorileri getir
    override suspend fun getCategories(): Result<List<FoodCategory>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getCategories()
                if (response.isSuccessful) {
                    val categories = response.body()?.categories ?: emptyList()
                    Result.success(categories)
                } else {
                    Result.failure(Exception("API Hatası: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    // Kategoriye göre yemekleri getir
    override suspend fun getMealsByCategory(category: String): Result<List<MealWithPrice>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getMealsByCategory(category)
                if (response.isSuccessful) {
                    val meals = response.body()?.meals ?: emptyList()
                    // Her yemeğe rastgele fiyat ekliyoruz
                    val mealsWithPrice = meals.map { meal ->
                        MealWithPrice(
                            meal = meal,
                            price = generateRandomPrice(),
                            currency = "₺"
                        )
                    }
                    Result.success(mealsWithPrice)
                } else {
                    Result.failure(Exception("API Hatası: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    // Sepete yemek ekle(db)
    override suspend fun insertToBasket(
        meal: Meal,
        price: Double,
        currency: String
    ): Result<BasketMeal> {
        return withContext(Dispatchers.IO) {
            try {
                val basketMeal = BasketMeal(meal = meal, price = price, currency = currency)
                val existingMeal = basketMealDao.getMealById(meal.idMeal)
                if(existingMeal == null){
                    basketMealDao.insert(basketMeal)
                } else {
                    increaseMealQuantity(existingMeal)
                }
                Result.success(basketMeal)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    // Sepetteki yemekleri al(db)
    override suspend fun getMealsByBasket(): Result<List<BasketMeal>> {
        return withContext(Dispatchers.IO) {
            try {
                val meals = basketMealDao.getAll()
                Result.success(meals)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    // Sepetten yemek çıkar(db)
    override suspend fun removeMealFromBasket(meal: BasketMeal): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                basketMealDao.delete(meal)
                Result.success(Unit) // delete işlemi void olduğu için Unit döndürmeli!!
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    // Sepetteki yemeğin miktar update
    override suspend fun updateMealQuantity(basketMeal: BasketMeal, quantity: Int): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                if (quantity == 0) {
                    basketMealDao.delete(basketMeal)
                } else {
                    basketMealDao.updateQuantity(basketMeal.uid, quantity)
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun increaseMealQuantity(basketMeal: BasketMeal): Result<Unit> {
        return updateMealQuantity(basketMeal, quantity = basketMeal.quantity + 1)
    }

    override suspend fun decreaseMealQuantity(basketMeal: BasketMeal): Result<Unit> {
        return updateMealQuantity(basketMeal, quantity = basketMeal.quantity - 1)
    }

    override suspend fun deleteAllMealByBasket(): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                basketMealDao.deleteAll()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // Rastgele fiyat üret
    private fun generateRandomPrice(): Double {
        return (150..360).random().toDouble()
    }
}