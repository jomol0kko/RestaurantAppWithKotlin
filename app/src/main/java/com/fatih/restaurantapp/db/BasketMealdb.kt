package com.fatih.restaurantapp.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [BasketMeal::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mealDao(): BasketMealDao
}