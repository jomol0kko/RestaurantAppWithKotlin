package com.fatih.restaurantapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fatih.restaurantapp.model.MealWithPrice
import com.fatih.restaurantapp.repository.FoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FoodDetailUiState(
    val meals: List<MealWithPrice> = emptyList(),
    val selectedCategory: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

@HiltViewModel
class FoodDetailViewModel @Inject constructor(
    private val repository: FoodRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(FoodDetailUiState())
    val uiState: StateFlow<FoodDetailUiState> = _uiState.asStateFlow()

    fun loadMealsByCategory(categoryName: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true, errorMessage = null, selectedCategory = categoryName
            )

            try {
                repository.getMealsByCategory(categoryName).onSuccess { mealWithPrices ->
                        _uiState.value = _uiState.value.copy(
                            meals = mealWithPrices, isLoading = false, errorMessage = null
                        )
                        //Debug log
                        println("ViewModel: ${mealWithPrices.size} meal loaded for $categoryName")
                    }

                    .onFailure { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Bilinmeyen hata oluştu",
                            meals = emptyList()
                        )

                        //Debug log
                        println("ViewModel Error: ${error.message}")
                        error.printStackTrace()
                    }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Beklenmeyen hata: ${e.message}",
                    meals = emptyList()
                )

                println("ViewModel Exception: ${e.message}")
                e.printStackTrace()
            }

        }
    }

    fun addToBasket(mealWithPrice: MealWithPrice) {
        viewModelScope.launch {
            try {
                val result = repository.insertToBasket(
                    meal = mealWithPrice.meal,
                    price = mealWithPrice.price,
                    currency = mealWithPrice.currency ?: "₺"
                )

                result.fold(onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Sepete eklendi: ${mealWithPrice.meal.strMeal}"
                    )
                    println("Sepete eklendi: ${mealWithPrice.meal.strMeal}")
                }, onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Sepet hatası: ${error.message}"
                    )
                    println("Sepet hatası: ${error.message}")
                })
            } catch (e: Exception) {
                println("Beklenmeyen hata: ${e.message}")
            }
        }
    }

    // Retry
    fun onRetry() {
        val currentCategory = _uiState.value.selectedCategory
        if (currentCategory.isNotEmpty()) {
            loadMealsByCategory(currentCategory)
        }
    }
}