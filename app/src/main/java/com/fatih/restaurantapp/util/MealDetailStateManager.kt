package com.fatih.restaurantapp.util

import com.fatih.restaurantapp.model.MealWithPrice

object MealDetailStateManager {
    var currentMeal: MealWithPrice? = null
        set(value) {
            field = value
        }
        get() = field
}