package com.fatih.restaurantapp.dependencyinjection

import android.content.Context
import androidx.room.Room
import com.fatih.restaurantapp.db.AppDatabase
import com.fatih.restaurantapp.db.BasketMealDao
import com.fatih.restaurantapp.repository.FoodRepository
import com.fatih.restaurantapp.repository.FoodRepositoryImp
import com.fatih.restaurantapp.service.FoodApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

    @Singleton
    @Provides
    fun provideFoodRepository(api : FoodApiService, dao: BasketMealDao): FoodRepository{
        return FoodRepositoryImp(api, dao)
    }

    @Singleton
    @Provides
    fun provideFoodApi(): FoodApiService {
        return Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(BASE_URL)
            .build()
            .create(FoodApiService::class.java)
    }

    @Singleton
    @Provides
    fun provideFoodDb(@ApplicationContext applicationContext: Context): AppDatabase {
        return Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "meal"
        ).build()
    }

    @Singleton
    @Provides
    fun provideFoodDao(database: AppDatabase): BasketMealDao {
        return database.mealDao()
    }
}