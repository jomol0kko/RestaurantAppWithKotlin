package com.fatih.restaurantapp.service

import com.fatih.restaurantapp.model.CategoriesResponse
import com.fatih.restaurantapp.model.MealsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface FoodApiService {
    // Kategoriye göre yemekleri getirir
    @GET("filter.php")
    suspend fun getMealsByCategory(@Query("c") category: String): Response<MealsResponse>

    @GET("categories.php")
    suspend fun getCategories(): Response<CategoriesResponse>
}