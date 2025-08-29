package com.fatih.restaurantapp.db

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fatih.restaurantapp.model.Meal

@Entity(tableName = "basketMeal")
data class BasketMeal(
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    @Embedded(prefix = "meal_") val meal: Meal,
    @ColumnInfo(name = "price") val price: Double,
    @ColumnInfo(name = "currency") val currency: String?,
    @ColumnInfo(name = "quantity") val quantity: Int = 1
)
