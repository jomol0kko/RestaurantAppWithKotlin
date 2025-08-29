package com.fatih.restaurantapp.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface BasketMealDao {
    @Query("SELECT * FROM basketMeal")
    suspend fun getAll(): List<BasketMeal>

    @Insert
    suspend fun insert(meal: BasketMeal)

    //Update queryler için bir dönüş tipi belirtmek gerekir.
    @Query("UPDATE basketMeal SET quantity = :quantity WHERE uid = :uid")
    suspend fun updateQuantity(uid: Int, quantity: Int): Int

    @Query("SELECT * FROM basketMeal WHERE meal_idMeal = :mealId LIMIT 1")
    suspend fun getMealById(mealId: String): BasketMeal?
    @Delete
    suspend fun delete(meal: BasketMeal)

    @Query("DELETE FROM basketMeal WHERE uid = :uid")
    suspend fun deleteById(uid: Int)

    @Query("DELETE FROM basketMeal")
    suspend fun deleteAll()


}